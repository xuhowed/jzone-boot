import request from '@/utils/request'

export const pageUser    = (params) => request.get('/sys/user/page', { params })
export const getUserById = (id)     => request.get(`/sys/user/${id}`)
export const addUser     = (data)   => request.post('/sys/user', data)
export const editUser    = (id, data) => request.put(`/sys/user/${id}`, data)
export const deleteUser  = (id)     => request.delete(`/sys/user/${id}`)
export const resetPassword = (data) => request.put('/sys/user/reset-password', data)
export const assignRole = (data) => request.put('/sys/user/assign-role', data)
