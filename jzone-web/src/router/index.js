import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const staticRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { hidden: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'system/dict',
        name: 'SystemDict',
        component: () => import('@/views/system/dict/index.vue'),
        meta: { title: '字典管理', icon: 'Collection' }
      },
      {
        path: 'demo/product',
        name: 'DemoProduct',
        component: () => import('@/views/demo/product/index.vue'),
        meta: { title: '商品管理', icon: 'Goods' }
      },
      {
        path: 'demo/middleware',
        name: 'DemoMiddleware',
        component: () => import('@/views/demo/middleware/index.vue'),
        meta: { title: '中间件体验', icon: 'Connection' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes: staticRoutes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (!userStore.token) {
    if (to.path === '/login') return next()
    return next('/login')
  }

  if (to.path === '/login') return next('/')

  next()
})

export function resetRouter() {
  return true
}

router.addRoute({
  path: '/:pathMatch(.*)*',
  name: '404',
  component: () => import('@/views/404.vue'),
  meta: { hidden: true }
})

export default router
