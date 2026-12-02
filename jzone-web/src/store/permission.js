import { defineStore } from 'pinia'
import { ref } from 'vue'

export const usePermissionStore = defineStore('permission', () => {
  const routes = ref([])
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  function setPermissions(perms) {
    permissions.value = perms || []
    localStorage.setItem('permissions', JSON.stringify(permissions.value))
  }

  function hasPermission(perm) {
    return permissions.value.includes('*:*:*') || permissions.value.includes(perm)
  }

  function reset() {
    routes.value = []
    permissions.value = []
    localStorage.removeItem('permissions')
  }

  return { routes, permissions, setPermissions, hasPermission, reset }
})
