import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

// 路由配置
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/home/index.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/mall',
    name: 'Mall',
    component: () => import('../views/mall/Mall.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'product/:id',
        name: 'ProductDetail',
        component: () => import('../views/mall/productInfo.vue'),
        meta: { requiresAuth: true }
      },
      {
        path: 'checkout',
        name: 'Checkout',
        component: () => import('../views/mall/Checkout.vue'),
        meta: { requiresAuth: true }
      }
    ]
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('../views/mall/Cart.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/mall/Favorites.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/user/favorites',
    name: 'UserFavorites',
    component: () => import('../views/mall/Favorites.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/orders',
    name: 'MyOrders',
    component: () => import('../views/mall/MyOrders.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/orders/detail/:id',
    name: 'OrderDetail',
    component: () => import('../views/mall/OrderDetail.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/pay/:id',
    name: 'Payment',
    component: () => import('../views/mall/Pay.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/paysuccess',
    name: 'PaySuccess',
    component: () => import('../views/mall/PaySuccess.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/payfail',
    name: 'PayFail',
    component: () => import('../views/mall/PayFail.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/userInfo',
    name: 'UserProfile',
    component: () => import('../views/mall/userInfo.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/ai-assistant',
    name: 'AIAssistant',
    component: () => import('../views/mall/AIAssistant.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  // 添加兼容路由，支持从Checkout跳转到订单详情
  {
    path: '/mall/orders/:id',
    redirect: to => {
      return { path: `/orders/detail/${to.params.id}` }
    }
  },
  // 兼容旧路径，重定向到新路径
  {
    path: '/mall/cart',
    redirect: '/cart'
  },
  // 兼容旧路径，重定向到新路径
  {
    path: '/user/userInfo',
    redirect: '/userInfo'
  },
  {
    path: '/address',
    name: 'AddressManage',
    component: () => import('../views/mall/AddressManage.vue'),
    meta: { requiresAuth: true }
  },
  // 兼容旧路径，重定向到新路径
  {
    path: '/address/manage',
    redirect: '/address'
  },
  // 兼容旧路径，重定向到新路径
  {
    path: '/product/:id',
    redirect: to => {
      return { path: `/mall/product/${to.params.id}` }
    }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/admin.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      {
        path: 'users',
        name: 'UserManagement',
        component: () => import('../views/admin/userManagement.vue'),
        meta: { title: '用户管理', icon: '👥' }
      },
      {
        path: 'userinfo',
        name: 'UserInfo',
        component: () => import('../views/admin/userInfo.vue'),
        meta: { 
          requiresAuth: true,
          title: '个人信息', 
          icon: '👤' 
        }
      },
      {
        path: 'categories',
        name: 'CategoryManagement',
        component: () => import('../views/admin/categoryManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '分类管理',
          icon: '📂'
        }
      },
      {
        path: 'products',
        name: 'ProductManagement',
        component: () => import('../views/admin/productManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '商品管理',
          icon: '📦'
        }
      },
      {
        path: 'orders',
        name: 'OrderManagement',
        component: () => import('../views/admin/orderManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '订单管理',
          icon: '📝'
        }
      },
      {
        path: 'reviews',
        name: 'ReviewManagement',
        component: () => import('../views/admin/reviewManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '评价管理',
          icon: '⭐'
        }
      },
      {
        path: 'carousels',
        name: 'CarouselManagement',
        component: () => import('../views/admin/carouselManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '轮播图管理',
          icon: '🖼️'
        }
      },
      {
        path: 'articles',
        name: 'ArticleManagement',
        component: () => import('../views/admin/articleManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '文章管理',
          icon: '📄'
        }
      },
      {
        path: 'notices',
        name: 'NoticeManagement',
        component: () => import('../views/admin/noticeManagement.vue'),
        meta: {
          requiresAuth: true,
          role: 'admin',
          title: '通知管理',
          icon: '📢'
        }
      }
    ]
  },
  {
    path: '/user/reviews',
    name: 'UserReviews',
    component: () => import('../views/mall/UserReviews.vue'),
    meta: { requiresAuth: true, role: 'user' }
  },
  {
    path: '/user/reviews/create',
    name: 'CreateReview',
    component: () => import('../views/mall/UserReviews.vue'),
    meta: { requiresAuth: true, role: 'user', mode: 'create' }
  },
  // 添加商城资讯列表页面
  {
    path: '/news',
    name: 'NewsArticles',
    component: () => import('../views/mall/NewsArticles.vue'),
    meta: { requiresAuth: false }
  },
  // 添加商城资讯详情页面
  {
    path: '/news/detail/:id',
    name: 'NewsDetail',
    component: () => import('../views/mall/NewsDetail.vue'),
    meta: { requiresAuth: false }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory('/'),
  routes
})

// 全局前置守卫
router.beforeEach(async (to, from, next) => {
  // 获取当前标签页ID
  const tabId = sessionStorage.getItem('tab_id') || 'default'
  
  // 直接创建新的useUserStore实例
  const userStore = useUserStore()
  
  // 强制处理favorites路由，立即检查认证状态
  if (to.path === '/favorites' || to.path === '/user/favorites') {
    const isAuthenticated = userStore.isAuthenticated
    
    if (!isAuthenticated) {
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }
  }
  
  // 尝试恢复用户会话，因为使用了async函数，可以等待结果
  let isAuthenticated = userStore.isAuthenticated
  if (!isAuthenticated) {
    isAuthenticated = await userStore.restoreSession()
  }
  
  // 如果路由需要认证且用户未登录，重定向到登录页
  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  
  // 如果用户已登录且尝试访问登录页，重定向到首页
  if (isAuthenticated && to.name === 'Login') {
    const userRole = userStore.role
    
    // 检查是否有重定向URL
    const redirectUrl = to.query.redirect
    if (redirectUrl) {
      // 跳转到重定向URL
      next(redirectUrl)
      return
    }
    
    // 无重定向URL时根据角色跳转
    if (userRole === 'admin') {
      next({ name: 'Admin' })
    } else {
      next({ name: 'Home' }) // 将普通用户重定向到首页而非商城页
    }
    return
  }
  
  // 检查角色权限
  if (to.meta.role && isAuthenticated) {
    const userRole = userStore.role
    
    // 特殊处理 - 用户信息页面允许任何已登录用户访问
    if (to.path === '/userInfo' || to.path === '/address') {
      next()
      return
    }
    
    if (to.meta.role === 'admin' && userRole !== 'admin') {
      next({ name: 'Home' })
      return
    }
    
    if (to.meta.role === 'user' && userRole === 'admin') {
      // 例外：允许管理员访问结账页面和订单相关页面
      if (to.path === '/mall/checkout') {
        next()
        return
      }
      
      next({ name: 'Admin' })
      return
    }
  }
  
  // 一切正常，放行
  next()
})

export default router 