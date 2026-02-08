import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getSystemDicts } from '../api/business'

const toMap = (list = []) => {
    const map = {}
    list.forEach(item => {
        map[item.code] = item
    })
    return map
}

export const useDictStore = defineStore('dict', () => {
    const loaded = ref(false)
    const requestStatus = ref([])
    const deliveryStatus = ref([])
    const warningStatus = ref([])
    const warningType = ref([])

    const requestStatusMap = ref({})
    const deliveryStatusMap = ref({})
    const warningStatusMap = ref({})
    const warningTypeMap = ref({})

    async function loadDicts(force = false) {
        if (loaded.value && !force) return
        const res = await getSystemDicts()
        requestStatus.value = res.data?.requestStatus || []
        deliveryStatus.value = res.data?.deliveryStatus || []
        warningStatus.value = res.data?.warningStatus || []
        warningType.value = res.data?.warningType || []

        requestStatusMap.value = toMap(requestStatus.value)
        deliveryStatusMap.value = toMap(deliveryStatus.value)
        warningStatusMap.value = toMap(warningStatus.value)
        warningTypeMap.value = toMap(warningType.value)
        loaded.value = true
    }

    const getRequestStatusLabel = (code) => requestStatusMap.value[code]?.label || code
    const getRequestStatusTagType = (code) => requestStatusMap.value[code]?.tagType || 'info'

    const getDeliveryStatusLabel = (code) => deliveryStatusMap.value[code]?.label || code
    const getDeliveryStatusTagType = (code) => deliveryStatusMap.value[code]?.tagType || 'info'

    const getWarningStatusLabel = (code) => warningStatusMap.value[code]?.label || code
    const getWarningStatusTagType = (code) => warningStatusMap.value[code]?.tagType || 'info'

    const getWarningTypeLabel = (code) => warningTypeMap.value[code]?.label || code
    const getWarningTypeTagType = (code) => warningTypeMap.value[code]?.tagType || 'info'

    return {
        loaded,
        requestStatus,
        deliveryStatus,
        warningStatus,
        warningType,
        loadDicts,
        getRequestStatusLabel,
        getRequestStatusTagType,
        getDeliveryStatusLabel,
        getDeliveryStatusTagType,
        getWarningStatusLabel,
        getWarningStatusTagType,
        getWarningTypeLabel,
        getWarningTypeTagType
    }
})
