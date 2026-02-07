package com.bishe.emergency.integration;

import com.bishe.emergency.domain.dto.RequestAuditDTO;
import com.bishe.emergency.domain.dto.RequestCreateDTO;
import com.bishe.emergency.domain.entity.*;
import com.bishe.emergency.mapper.*;
import com.bishe.emergency.service.AllocationService;
import com.bishe.emergency.service.DeliveryService;
import com.bishe.emergency.service.RequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class MultiWarehouseDeliveryIntegrationTest {

    @Autowired
    private RequestService requestService;

    @Autowired
    private AllocationService allocationService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private RequestMapper requestMapper;

    @Autowired
    private AllocationMapper allocationMapper;

    @Autowired
    private DeliveryMapper deliveryMapper;

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private WarehouseMapper warehouseMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Test
    public void testMultiWarehouseDeliveryFlow() {
        Long requesterId = userMapper.findByUsername("requester").getId();
        Long auditorId = userMapper.findByUsername("auditor").getId();
        Long operatorId = userMapper.findByUsername("wh").getId();

        Location requesterLoc = createLocation("TestRequester", 0.0, 0.0);
        Location whLoc1 = createLocation("TestWH1", 0.0, 0.01);
        Location whLoc2 = createLocation("TestWH2", 0.0, 0.10);

        Warehouse wh1 = createWarehouse("TestWarehouse1", whLoc1);
        Warehouse wh2 = createWarehouse("TestWarehouse2", whLoc2);

        ItemCategory category = new ItemCategory();
        category.setName("TestCategory");
        category.setParentId(null);
        category.setSortOrder(0);
        itemMapper.insertCategory(category);

        Item item = new Item();
        item.setCategoryId(category.getId());
        item.setName("TestItem");
        item.setUnit("box");
        item.setSpec("test");
        item.setSafetyStock(0);
        item.setRemark("integration");
        item.setStatus(1);
        itemMapper.insert(item);

        ItemBatch batch = new ItemBatch();
        batch.setItemId(item.getId());
        batch.setBatchNo("TEST-BATCH-" + System.currentTimeMillis());
        batch.setProductionDate(LocalDate.now().minusDays(1));
        batch.setExpireDate(LocalDate.now().plusDays(30));
        batch.setSupplier("test");
        batch.setUnitCost(BigDecimal.valueOf(1.23));
        itemMapper.insertBatch(batch);

        Stock stock1 = new Stock();
        stock1.setWarehouseId(wh1.getId());
        stock1.setItemBatchId(batch.getId());
        stock1.setQtyAvailable(3);
        stock1.setQtyReserved(0);
        stockMapper.insert(stock1);

        Stock stock2 = new Stock();
        stock2.setWarehouseId(wh2.getId());
        stock2.setItemBatchId(batch.getId());
        stock2.setQtyAvailable(7);
        stock2.setQtyReserved(0);
        stockMapper.insert(stock2);

        RequestCreateDTO createDTO = new RequestCreateDTO();
        createDTO.setRequesterLocationId(requesterLoc.getId());
        createDTO.setPriority(1);
        createDTO.setNote("Multi-warehouse integration test");

        RequestCreateDTO.RequestItemDTO itemDTO = new RequestCreateDTO.RequestItemDTO();
        itemDTO.setItemId(item.getId());
        itemDTO.setQtyRequested(10);
        createDTO.setItems(Collections.singletonList(itemDTO));

        Long requestId = requestService.createDraft(createDTO, requesterId);
        requestService.submit(requestId, requesterId);

        RequestAuditDTO auditDTO = new RequestAuditDTO();
        auditDTO.setRequestId(requestId);
        auditDTO.setAction("APPROVE");
        auditDTO.setComment("approve");
        requestService.audit(auditDTO, auditorId);

        allocationService.allocate(requestId);
        allocationService.confirm(requestId, operatorId);

        Allocation allocation = allocationMapper.findActiveByRequestId(requestId);
        assertNotNull(allocation);
        List<AllocationItem> allocItems = allocationMapper.findItemsByAllocationId(allocation.getId());
        assertFalse(allocItems.isEmpty());

        Map<Long, Integer> qtyByWarehouse = new HashMap<>();
        for (AllocationItem ai : allocItems) {
            qtyByWarehouse.merge(ai.getWarehouseId(), ai.getQtyAllocated(), Integer::sum);
        }
        int wh1Qty = qtyByWarehouse.getOrDefault(wh1.getId(), 0);
        int wh2Qty = qtyByWarehouse.getOrDefault(wh2.getId(), 0);
        assertEquals(10, wh1Qty + wh2Qty);

        Stock stock1AfterConfirm = stockMapper.findByWarehouseAndBatch(wh1.getId(), batch.getId());
        Stock stock2AfterConfirm = stockMapper.findByWarehouseAndBatch(wh2.getId(), batch.getId());
        assertEquals(wh1Qty, stock1AfterConfirm.getQtyReserved());
        assertEquals(wh2Qty, stock2AfterConfirm.getQtyReserved());

        deliveryService.createFromRequest(requestId);
        List<DeliveryTask> tasks = deliveryMapper.findByRequestIdList(requestId);
        assertEquals(2, tasks.size());

        DeliveryTask task1 = tasks.stream()
                .filter(t -> t.getWarehouseId().equals(wh1.getId()))
                .findFirst()
                .orElseThrow();
        DeliveryTask task2 = tasks.stream()
                .filter(t -> t.getWarehouseId().equals(wh2.getId()))
                .findFirst()
                .orElseThrow();

        deliveryService.start(task1.getId(), operatorId);

        Stock stock1AfterStart = stockMapper.findByWarehouseAndBatch(wh1.getId(), batch.getId());
        Stock stock2AfterStart = stockMapper.findByWarehouseAndBatch(wh2.getId(), batch.getId());
        assertEquals(0, stock1AfterStart.getQtyReserved());
        assertEquals(wh2Qty, stock2AfterStart.getQtyReserved());

        Request requestAfterStart = requestMapper.findById(requestId);
        assertEquals("DELIVERING", requestAfterStart.getStatus());

        deliveryService.finish(task1.getId(), operatorId);
        Request requestAfterFinish1 = requestMapper.findById(requestId);
        assertEquals("DELIVERING", requestAfterFinish1.getStatus());

        deliveryService.start(task2.getId(), operatorId);
        deliveryService.finish(task2.getId(), operatorId);
        Request requestAfterFinish2 = requestMapper.findById(requestId);
        assertEquals("DELIVERED", requestAfterFinish2.getStatus());

        deliveryService.sign(task1.getId(), "sign-1", requesterId);
        RequestItem itemAfterSign1 = requestMapper.findItemEntitiesByRequestId(requestId).get(0);
        assertEquals(wh1Qty, itemAfterSign1.getQtyDelivered());
        Request requestAfterSign1 = requestMapper.findById(requestId);
        assertEquals("DELIVERED", requestAfterSign1.getStatus());

        deliveryService.sign(task2.getId(), "sign-2", requesterId);
        RequestItem itemAfterSign2 = requestMapper.findItemEntitiesByRequestId(requestId).get(0);
        assertEquals(wh1Qty + wh2Qty, itemAfterSign2.getQtyDelivered());
        Request requestAfterSign2 = requestMapper.findById(requestId);
        assertEquals("CLOSED", requestAfterSign2.getStatus());
    }

    private Location createLocation(String name, double lat, double lon) {
        Location location = new Location();
        location.setName(name);
        location.setType("OTHER");
        location.setAddress("test");
        location.setLatitude(BigDecimal.valueOf(lat));
        location.setLongitude(BigDecimal.valueOf(lon));
        warehouseMapper.insertLocation(location);
        return location;
    }

    private Warehouse createWarehouse(String name, Location location) {
        Warehouse warehouse = new Warehouse();
        warehouse.setName(name);
        warehouse.setLocationId(location.getId());
        warehouse.setContactName("tester");
        warehouse.setContactPhone("10086");
        warehouse.setStatus(1);
        warehouseMapper.insert(warehouse);
        return warehouse;
    }
}