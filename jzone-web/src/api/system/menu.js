import request from '@/utils/request'

export const getMenuTree = () => request.get('/sys/menu/tree')
export const getRouters = () => request.get('/sys/menu/routers')
export const addMenu = (data) => request.post('/sys/menu', data)
export const editMenu = (id, data) => request.put(`/sys/menu/${id}`, data)
export const deleteMenu = (id) => request.delete(`/sys/menu/${id}`)
