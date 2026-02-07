import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getMe } from '../api/auth'

export const useUserStore = defineStore('user', () => {
    const token = ref(localStorage.getItem('token') || '')
    const userId = ref(null)
    const username = ref('')
    const realName = ref('')
    const roles = ref([])

    const isLoggedIn = computed(() => !!token.value)

    const isAdmin = computed(() => roles.value.includes('ADMIN'))
    const isAuditor = computed(() => roles.value.includes('AUDITOR'))
    const isWarehouse = computed(() => roles.value.includes('WAREHOUSE'))
    const isCourier = computed(() => roles.value.includes('COURIER'))
    const isRequester = computed(() => roles.value.includes('REQUESTER'))

    async function doLogin(credentials) {
        const res = await login(credentials)
        token.value = res.data.token
        userId.value = res.data.userId
        username.value = res.data.username
        realName.value = res.data.realName
        roles.value = res.data.roles

        localStorage.setItem('token', token.value)
        return res
    }

    async function fetchUserInfo() {
        if (!token.value) throw new Error('No token')
        const res = await getMe()
        userId.value = res.data.id
        username.value = res.data.username
        realName.value = res.data.realName
        roles.value = res.data.roles
    }

    function logout() {
        token.value = ''
        userId.value = null
        username.value = ''
        realName.value = ''
        roles.value = []
        localStorage.removeItem('token')
    }

    return {
        token,
        userId,
        username,
        realName,
        roles,
        isLoggedIn,
        isAdmin,
        isAuditor,
        isWarehouse,
        isCourier,
        isRequester,
        doLogin,
        fetchUserInfo,
        logout
    }
})
