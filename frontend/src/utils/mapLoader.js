/**
 * 高德地图 JS API 加载器
 */
const API_KEY = 'e3e10ca4b07f67b8d68cc6b8f9f8fb8d'
const SECURITY_JS_CODE = '322ab7c242d28b608f5e64f45b63a681'

export function loadAMap() {
    return new Promise((resolve, reject) => {
        if (window.AMap) {
            resolve(window.AMap)
            return
        }

        // 必须在加载脚本前配置安全密钥
        window._AMapSecurityConfig = {
            securityJsCode: SECURITY_JS_CODE,
        }

        const script = document.createElement('script')
        script.type = 'text/javascript'
        script.src = `https://webapi.amap.com/maps?v=2.0&key=${API_KEY}`
        script.onerror = (e) => {
            console.error('AMap Script Error:', e)
            reject(e)
        }
        script.onload = () => {
            if (window.AMap) {
                resolve(window.AMap)
            } else {
                reject(new Error('window.AMap is undefined after load'))
            }
        }
        document.head.appendChild(script)
    })
}
