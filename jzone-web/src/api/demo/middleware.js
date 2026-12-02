import request from '@/utils/request'

export const listMiddlewareConsoles = () => request.get('/demo/middleware/consoles')

export const sendMqMessage = (data) => request.post('/demo/middleware/rocketmq/send', data, { timeout: 15000 })
export const listMqMessages = () => request.get('/demo/middleware/rocketmq/messages')
export const clearMqMessages = () => request.delete('/demo/middleware/rocketmq/messages')

export const uploadMinioFile = (formData) => request.post('/demo/middleware/minio/upload', formData, {
  headers: { 'Content-Type': 'multipart/form-data' },
  timeout: 60000
})

export const putCache = (data) => request.post('/demo/middleware/cache', data)
export const getCache = (cacheKey) => request.get('/demo/middleware/cache', { params: { cacheKey } })
export const evictCache = (cacheKey) => request.delete('/demo/middleware/cache', { params: { cacheKey } })
