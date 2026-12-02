import request from '@/utils/request'

export const pageRole = (params) => request.get('/sys/role/page', { params })
export const listRole = () => request.get('/sys/role/list')
export const getRoleById = (id) => request.get(`/sys/role/${id}`)
export const addRole = (data) => request.post('/sys/role', data)
export const editRole = (id, data) => request.put(`/sys/role/${id}`, data)
export const deleteRole = (id) => request.delete(`/sys/role/${id}`)
export const assignMenu = (data) => request.put('/sys/role/assign-menu', data)
export const getRoleMenuIds = (id) => request.get(`/sys/role/${id}/menu-ids`)
