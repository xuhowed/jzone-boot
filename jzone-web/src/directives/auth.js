import { usePermissionStore } from '@/store/permission'

export default {
  mounted(el, binding) {
    const perms = binding.value
    if (!perms || !perms.length) return
    const permissionStore = usePermissionStore()
    const hasAny = perms.some(p => permissionStore.hasPermission(p))
    if (!hasAny) {
      el.parentNode?.removeChild(el)
    }
  }
}
