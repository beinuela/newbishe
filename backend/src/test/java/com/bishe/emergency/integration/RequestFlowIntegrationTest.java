package com.bishe.emergency.integration;

import com.bishe.emergency.domain.dto.RequestAuditDTO;
import com.bishe.emergency.domain.dto.RequestCreateDTO;
import com.bishe.emergency.domain.entity.SysUser;
import com.bishe.emergency.mapper.ItemMapper;
import com.bishe.emergency.mapper.LocationMapper;
import com.bishe.emergency.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional // Rollback after each test method? No, we need state persistence across steps?
// Ideally integration test should be one big test method or use @Rollback(false) if ordered.
// But Spring Test Context caches context.
// Let's use one big test method to ensure flow continuity without relying on DB state persistence across methods if Transactional rolls back.
public class RequestFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private LocationMapper locationMapper;

    @Test
    @Order(1)
    public void testFullRequestLifecycle() throws Exception {
        // 1. Prepare Data
        // Find valid IDs
        Long requesterId = userMapper.findByUsername("requester").getId();
        Long auditorId = userMapper.findByUsername("auditor").getId();
        Long warehouseUserId = userMapper.findByUsername("wh").getId();
        Long courierId = userMapper.findByUsername("courier").getId();
        
        Long itemId = itemMapper.findAll(null, null).get(0).getId(); // Get first item
        Long locationId = locationMapper.findAll().get(0).getId(); // Get first location

        // ==========================================
        // Step 1: Requester creates a draft request
        // ==========================================
        RequestCreateDTO createDTO = new RequestCreateDTO();
        createDTO.setRequesterLocationId(locationId);
        createDTO.setPriority(2);
        createDTO.setNote("Integration Test Request");
        
        RequestCreateDTO.RequestItemDTO itemDTO = new RequestCreateDTO.RequestItemDTO();
        itemDTO.setItemId(itemId);
        itemDTO.setQtyRequested(10);
        createDTO.setItems(Collections.singletonList(itemDTO));

        String createJson = objectMapper.writeValueAsString(createDTO);

        MvcResult createResult = mockMvc.perform(post("/api/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createJson)
                .with(user("requester").roles("REQUESTER")))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        Long requestId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("data").asLong();

        System.out.println("Created Request ID: " + requestId);

        // ==========================================
        // Step 2: Requester submits the request
        // ==========================================
        mockMvc.perform(post("/api/requests/" + requestId + "/submit")
                .with(user("requester").roles("REQUESTER")))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // Verify status
        mockMvc.perform(get("/api/requests/" + requestId)
                .with(user("requester").roles("REQUESTER")))
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));

        // ==========================================
        // Step 3: Auditor approves the request
        // ==========================================
        RequestAuditDTO auditDTO = new RequestAuditDTO();
        auditDTO.setRequestId(requestId);
        auditDTO.setAction("APPROVE");
        auditDTO.setComment("Approved by Integration Test");

        mockMvc.perform(post("/api/requests/audit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(auditDTO))
                .with(user("auditor").roles("AUDITOR")))
                .andDo(print())
                .andExpect(status().isOk());

        // Verify status
        mockMvc.perform(get("/api/requests/" + requestId)
                .with(user("requester").roles("REQUESTER")))
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // ==========================================
        // Step 4: Warehouse allocates stock
        // ==========================================
        mockMvc.perform(post("/api/allocations/requests/" + requestId + "/allocate")
                .with(user("wh").roles("WAREHOUSE")))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requestId").value(requestId));

        // Verify status
        mockMvc.perform(get("/api/requests/" + requestId)
                .with(user("requester").roles("REQUESTER")))
                .andExpect(jsonPath("$.data.status").value("ALLOCATED"));

        // ==========================================
        // Step 5: Warehouse confirms allocation
        // ==========================================
        mockMvc.perform(post("/api/allocations/requests/" + requestId + "/confirm")
                .with(user("wh").roles("WAREHOUSE")))
                .andDo(print())
                .andExpect(status().isOk());

        // Verify status
        mockMvc.perform(get("/api/requests/" + requestId)
                .with(user("requester").roles("REQUESTER")))
                .andExpect(jsonPath("$.data.status").value("PICKING"));

        // ==========================================
        // Step 6: Warehouse creates delivery task
        // ==========================================
        MvcResult deliveryCreateResult = mockMvc.perform(post("/api/deliveries")
                .param("requestId", String.valueOf(requestId))
                .with(user("wh").roles("WAREHOUSE")))
                .andDo(print())
                .andExpect(status().isOk())
                .andReturn();

        Long taskId = objectMapper.readTree(deliveryCreateResult.getResponse().getContentAsString())
                .get("data").asLong();
        System.out.println("Created Delivery Task ID: " + taskId);

        // ==========================================
        // Step 7: Warehouse assigns courier
        // ==========================================
        mockMvc.perform(post("/api/deliveries/" + taskId + "/assign")
                .param("courierId", String.valueOf(courierId))
                .with(user("wh").roles("WAREHOUSE")))
                .andDo(print())
                .andExpect(status().isOk());

        // ==========================================
        // Step 8: Courier starts delivery
        // ==========================================
        mockMvc.perform(post("/api/deliveries/" + taskId + "/start")
                .with(user("courier").roles("COURIER")))
                .andDo(print())
                .andExpect(status().isOk());

        // Verify request status
        mockMvc.perform(get("/api/requests/" + requestId)
                .with(user("requester").roles("REQUESTER")))
                .andExpect(jsonPath("$.data.status").value("DELIVERING"));

        // ==========================================
        // Step 9: Courier finishes delivery
        // ==========================================
        mockMvc.perform(post("/api/deliveries/" + taskId + "/finish")
                .with(user("courier").roles("COURIER")))
                .andDo(print())
                .andExpect(status().isOk());

        // Verify request status
        mockMvc.perform(get("/api/requests/" + requestId)
                .with(user("requester").roles("REQUESTER")))
                .andExpect(jsonPath("$.data.status").value("DELIVERED"));

        // ==========================================
        // Step 10: Requester signs
        // ==========================================
        mockMvc.perform(post("/api/deliveries/" + taskId + "/sign")
                .param("signRemark", "Received in good condition")
                .with(user("requester").roles("REQUESTER")))
                .andDo(print())
                .andExpect(status().isOk());

        // Verify final status (Assuming sign updates request to SIGNED or similar, wait, DeliveryController calls sign)
        // Let's check DeliveryServiceImpl.sign logic again.
        // It updates delivery task to SIGNED. Does it update Request?
        // Reading DeliveryServiceImpl again...
    }

    private static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor user(String username) {
        return org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(username);
    }
}