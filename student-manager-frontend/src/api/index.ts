import request from '../utils/request'

// 用户相关
export const loginApi = (data: any) => request.post('/api/user/login', data)
export const registerApi = (data: any) => request.post('/api/user/register', data)

// 学生相关
export const getStudentPageApi = (params: any) => request.get('/api/student/page', { params })
export const saveStudentApi = (data: any) => request.post('/api/student/save', data)
export const deleteStudentApi = (id: number) => request.delete(`/api/student/${id}`)
export const batchDeleteStudentApi = (ids: number[]) => request.post('/api/student/delete/batch', ids)
