import request from '@/utils/request'

export const pageDictType = (params) => request.get('/sys/dict/type/page', { params })
export const addDictType = (data) => request.post('/sys/dict/type', data)
export const editDictType = (id, data) => request.put(`/sys/dict/type/${id}`, data)
export const deleteDictType = (id) => request.delete(`/sys/dict/type/${id}`)

export const listDictItems = (dictType) => request.get('/sys/dict/item/list', { params: { dictType } })
export const addDictItem = (data) => request.post('/sys/dict/item', data)
export const editDictItem = (id, data) => request.put(`/sys/dict/item/${id}`, data)
export const deleteDictItem = (id) => request.delete(`/sys/dict/item/${id}`)

export const listDictData = (dictType) => request.get(`/sys/dict/item/${dictType}`)
export const refreshDictCache = (dictType) => request.delete(`/sys/dict/cache/${dictType}`)
