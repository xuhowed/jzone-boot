import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi } from '@/api/system/login'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const tokenName = ref(localStorage.getItem('tokenName') || 'satoken')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  async function login(data) {
    const res = await loginApi(data)
    token.value = res.token
    tokenName.value = res.tokenName || 'satoken'
    userInfo.value = res.userInfo || null
    localStorage.setItem('token', res.token)
    localStorage.setItem('tokenName', tokenName.value)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res
  }

  function clearAuth() {
    token.value = ''
    tokenName.value = 'satoken'
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('tokenName')
    localStorage.removeItem('userInfo')
  }

  async function logout() {
    try {
      await logoutApi()
    } catch {} finally {
      clearAuth()
    }
  }

  return { token, tokenName, userInfo, login, logout, clearAuth }
})
