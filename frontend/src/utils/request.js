import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 15000
})

// 请求拦截器
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    response => {
        const res = response.data
        const ok = String(res.code) === '200'
        if (!ok) {
            const trace = res.traceId ? ` [TraceId: ${res.traceId}]` : ''
            ElMessage.error((res.message || '请求失败') + trace)
            return Promise.reject(new Error(res.message))
        }
        return res
    },
    error => {
        const status = error.response?.status
        const data = error.response?.data

        if (status === 401) {
            const trace = data?.traceId ? ` [TraceId: ${data.traceId}]` : ''
            ElMessage.error('登录已过期，请重新登录' + trace)
            localStorage.removeItem('token')
            router.push('/login')
        } else if (status === 403) {
            const trace = data?.traceId ? ` [TraceId: ${data.traceId}]` : ''
            ElMessage.error('无权限访问' + trace)
        } else {
            const trace = data?.traceId ? ` [TraceId: ${data.traceId}]` : ''
            ElMessage.error((data?.message || '网络请求失败') + trace)
        }

        return Promise.reject(error)
    }
)

export default request
