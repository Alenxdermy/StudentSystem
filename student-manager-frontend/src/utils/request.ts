import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 5000
})

// 请求拦截器
request.interceptors.request.use(config => {
    const userStr = localStorage.getItem('user')
    if (userStr) {
        const user = JSON.parse(userStr)
        config.headers['Authorization'] = user.token
    }
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截器
request.interceptors.response.use(response => {
    let res = response.data
    // 如果是返回文件
    if (response.config.responseType === 'blob') {
        return res
    }
    // 兼容服务端返回的字符串数据
    if (typeof res === 'string') {
        res = res ? JSON.parse(res) : res
    }
    // 权限验证
    if (res.code === 401) {
        ElMessage.error(res.message || '未登录或登录已过期')
        router.push('/login')
    } else if (res.code !== 200) {
        ElMessage.error(res.message || '系统异常')
        return Promise.reject(res)
    }
    return res
}, error => {
    console.log('err' + error)
    ElMessage.error(error.message || '网络错误，请稍后再试')
    return Promise.reject(error)
})

export default request
