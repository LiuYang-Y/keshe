<template>
  <div class="admin-container">
    <header class="admin-header">
      <div class="logo">
        <h1>商城管理系统</h1>
      </div>
      <div class="user-info">
        <div class="dropdown" @click="toggleDropdown" ref="dropdownRef">
          <span class="username">{{ username }}</span>
          <div class="dropdown-menu" v-show="showDropdown">
            <div class="dropdown-item" @click="navigateToUserInfo">
              <i class="fas fa-user"></i>
              个人信息
            </div>
            <div class="dropdown-item" @click="handleLogout">
              <i class="fas fa-sign-out-alt"></i>
              退出登录
            </div>
          </div>
        </div>
      </div>
    </header>
    
    <div class="admin-content">
      <aside class="admin-sidebar">
        <nav class="sidebar-nav">
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'dashboard' }"
            @click="switchMenu('dashboard')"
          >
            <span class="item-icon">📊</span>
            <span class="item-text">控制台</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'users' }"
            @click="switchMenu('users')"
          >
            <span class="item-icon">👥</span>
            <span class="item-text">用户管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'userinfo' }"
            @click="switchMenu('userinfo')"
          >
            <span class="item-icon">👤</span>
            <span class="item-text">个人信息</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'category' }"
            @click="switchMenu('category')"
          >
            <span class="item-icon">📁</span>
            <span class="item-text">分类管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'orders' }"
            @click="switchMenu('orders')"
          >
            <span class="item-icon">📋</span>
            <span class="item-text">订单管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'products' }"
            @click="switchMenu('products')"
          >
            <span class="item-icon">🛒</span>
            <span class="item-text">商品管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'reviews' }"
            @click="switchMenu('reviews')"
          >
            <span class="item-icon">⭐</span>
            <span class="item-text">评价管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'carousels' }"
            @click="switchMenu('carousels')"
          >
            <span class="item-icon">🖼️</span>
            <span class="item-text">轮播图管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'notices' }"
            @click="switchMenu('notices')"
          >
            <span class="item-icon">📢</span>
            <span class="item-text">通知管理</span>
          </div>
          <div 
            class="nav-item" 
            :class="{ active: activeMenu === 'articles' }"
            @click="switchMenu('articles')"
          >
            <span class="item-icon">📄</span>
            <span class="item-text">资讯管理</span>
          </div>
        </nav>
      </aside>
      
      <main class="admin-main">
        <transition name="fade-slide" mode="out-in">
          <div v-if="activeMenu === 'dashboard'" key="dashboard">
            <div class="dashboard-header">
              <h2>系统概览</h2>
            </div>
            <div class="dashboard-cards">
              <div class="stat-card">
                <div class="stat-icon user-icon">👥</div>
                <div class="stat-info">
                  <div class="stat-number">{{ stats.userCount }}</div>
                  <div class="stat-title">注册用户</div>
                </div>
              </div>
              
              <div class="stat-card">
                <div class="stat-icon product-icon">🛒</div>
                <div class="stat-info">
                  <div class="stat-number">{{ stats.productCount }}</div>
                  <div class="stat-title">商品数量</div>
                </div>
              </div>
              
              <div class="stat-card">
                <div class="stat-icon order-icon">📋</div>
                <div class="stat-info">
                  <div class="stat-number">{{ stats.orderCount }}</div>
                  <div class="stat-title">订单总数</div>
                </div>
              </div>
              
              <div class="stat-card">
                <div class="stat-icon sales-icon">💰</div>
                <div class="stat-info">
                  <div class="stat-number">{{ stats.categoryCount || 0 }}</div>
                  <div class="stat-title">分类总数</div>
                </div>
              </div>
            </div>
            
            <!-- 图表区域 -->
            <div class="charts-container">
              <div v-if="isLoading" class="loading-overlay">
                <div class="loading-spinner"></div>
                <div class="loading-text">数据加载中...</div>
              </div>
              <div class="chart-row">
                <!-- 销售趋势图 -->
                <div class="chart-card">
                  <h3 class="chart-title">热销商品分析</h3>
                  <div ref="salesTrendChart" class="chart-container"></div>
                </div>
                
                <!-- 商品分类占比 -->
                <div class="chart-card">
                  <h3 class="chart-title">商品分类数量统计</h3>
                  <div ref="categoriesChart" class="chart-container"></div>
                </div>
              </div>
              
              <div class="chart-row">
                <!-- 用户增长图表 -->
                <div class="chart-card">
                  <h3 class="chart-title">普通用户增长趋势</h3>
                  <div ref="userGrowthChart" class="chart-container"></div>
                </div>
                
                <!-- 订单状态分析 -->
                <div class="chart-card">
                  <h3 class="chart-title">订单状态分布</h3>
                  <div ref="salesChannelChart" class="chart-container"></div>
                </div>
              </div>
            </div>
            
            <!-- 最近订单部分 -->
            <div class="recent-section">
              <h3>最近订单</h3>
              <div v-if="recentOrders.length > 0">
                <table class="data-table">
                  <thead>
                    <tr>
                      <th>订单号</th>
                      <th>客户</th>
                      <th>金额</th>
                      <th>状态</th>
                      <th>日期</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="order in recentOrders" :key="order.id">
                      <td>{{ order.id }}</td>
                      <td>{{ order.customerName }}</td>
                      <td>¥{{ order.amount.toFixed(2) }}</td>
                      <td>
                        <span :class="'status-' + order.status.toLowerCase()">
                          {{ statusMap[order.status] || order.status }}
                        </span>
                      </td>
                      <td>{{ formatDate(order.date) }}</td>
                    </tr>
                  </tbody>
                </table>
              </div>
              <div v-else class="empty-state">
                <div class="empty-icon">📋</div>
                <p>暂无订单数据</p>
              </div>
            </div>
          </div>
          
          <div v-else-if="activeMenu === 'users'" key="users">
            <UserManagement />
          </div>
          
          <div v-else-if="activeMenu === 'userinfo'" key="userinfo">
            <UserInfo />
          </div>
          
          <div v-else-if="activeMenu === 'category'" key="category">
            <CategoryManagement />
          </div>
          
          <div v-else-if="activeMenu === 'orders'" key="orders">
            <OrderManagement />
          </div>
          
          <div v-else-if="activeMenu === 'products'" key="products">
            <ProductManagement />
          </div>
          
          <div v-else-if="activeMenu === 'reviews'" key="reviews">
            <ReviewManagement />
          </div>
          
          <div v-else-if="activeMenu === 'carousels'" key="carousels">
            <CarouselManagement />
          </div>
          
          <div v-else-if="activeMenu === 'notices'" key="notices">
            <NoticeManagement />
          </div>
          
          <div v-else-if="activeMenu === 'articles'" key="articles">
            <ArticleManagement />
          </div>
        </transition>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import { showSuccess, showError } from '../../utils/message'
import { getDashboardStatsService, getRecentOrdersService } from '../../api/dashboard'
import { getProductStatsService, getTopSellingProductsService } from '../../api/productManager'
import { getAllCategoriesService, getCategoryStatsService } from '../../api/category'
import { getUserStatsService, getUserMonthlyStatsService, getNormalUserMonthlyStatsService } from '../../api/userManager'
import { getOrderStatistics } from '../../api/orders'
import UserManagement from './userManagement.vue'
import CategoryManagement from './categoryManagement.vue'
import ProductManagement from './productManagement.vue'
import UserInfo from './userInfo.vue'
import OrderManagement from './orderManagement.vue'
import ReviewManagement from './reviewManagement.vue'
import CarouselManagement from './carouselManagement.vue'
import NoticeManagement from './noticeManagement.vue'
import ArticleManagement from './articleManagement.vue'
import * as echarts from 'echarts'

const router = useRouter()
const userStore = useUserStore()
const username = ref('管理员')

// ECharts 图表引用
const salesTrendChart = ref(null)
const categoriesChart = ref(null)
const userGrowthChart = ref(null)
const salesChannelChart = ref(null)

// 图表实例
let salesTrendInstance = null
let categoriesInstance = null
let userGrowthInstance = null
let salesChannelInstance = null

// 统计数据
const stats = reactive({
  userCount: 0,
  productCount: 0,
  orderCount: 0,
  totalSales: 0,
  categoryCount: 0
})

// 最近订单
const recentOrders = ref([])

// 加载状态
const isLoading = ref(true)

// 图表数据
const categoryData = ref([])
const topSellingData = ref([])
const userGrowthData = ref({
  months: [],
  newUsers: [],
  totalUsers: []
})
const orderStatusData = ref([])

// 下拉菜单状态
const showDropdown = ref(false)
const dropdownRef = ref(null)

// 切换下拉菜单
const toggleDropdown = () => {
  showDropdown.value = !showDropdown.value
}

// 显示个人信息
const navigateToUserInfo = () => {
  activeMenu.value = 'userinfo'
  showDropdown.value = false
}

// 点击外部关闭下拉菜单
const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    showDropdown.value = false
  }
}

// 初始化所有图表
const initCharts = () => {
  // 用 setTimeout 确保DOM已完全渲染
  setTimeout(() => {
    try {
      // 检查DOM元素是否存在
      if (!salesTrendChart.value || !categoriesChart.value || 
          !userGrowthChart.value || !salesChannelChart.value) {
        console.warn('图表容器元素不存在，无法初始化图表')
        return
      }
      
      // 检查激活的菜单是否是dashboard
      if (activeMenu.value !== 'dashboard') {
        console.warn('不在控制台页面，跳过图表初始化')
        return
      }
      
      console.log('开始初始化图表')
      initSalesTrendChart()
      initCategoriesChart()
      initUserGrowthChart()
      initSalesChannelChart()
      
      // 添加窗口大小变化时的自适应
      window.addEventListener('resize', handleResize, { passive: true })
      console.log('图表初始化完成')
    } catch (error) {
      console.error('初始化图表失败:', error)
    }
  }, 300)
}

// 处理窗口大小变化，重绘图表
const handleResize = () => {
  salesTrendInstance?.resize()
  categoriesInstance?.resize()
  userGrowthInstance?.resize()
  salesChannelInstance?.resize()
}

// 初始化销售趋势图表
const initSalesTrendChart = () => {
  if (!salesTrendChart.value) {
    console.warn('销售趋势图表容器不存在')
    return
  }
  
  try {
    // 销毁已存在的图表实例
    if (salesTrendInstance) {
      salesTrendInstance.dispose()
      salesTrendInstance = null
    }
    
    // 使用真实数据 - 热销商品销量数据
    const productNames = topSellingData.value.map(item => item.name || '未命名商品')
    const salesCounts = topSellingData.value.map(item => item.salesCount || 0)
    
    if (productNames.length === 0) {
      console.warn('没有获取到热销商品数据，使用默认数据')
      // 使用默认数据
      productNames.push('商品A', '商品B', '商品C', '商品D', '商品E')
      salesCounts.push(120, 200, 150, 80, 70)
    }
    
    // 创建图表实例，添加passive配置
    salesTrendInstance = echarts.init(salesTrendChart.value, null, { renderer: 'canvas', useDirtyRect: true })
    
    // 设置图表配置项
    const option = {
      title: {
        text: '热销商品分析',
        left: 'center',
        textStyle: {
          fontSize: 14
        }
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      xAxis: {
        type: 'category',
        data: productNames,
        axisLabel: {
          interval: 0,
          rotate: 30,
          fontSize: 10
        }
      },
      yAxis: {
        type: 'value',
        name: '销售量'
      },
      series: [
        {
          name: '销售量',
          type: 'bar',
          data: salesCounts,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ])
          },
          emphasis: {
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#2378f7' },
                { offset: 0.7, color: '#2378f7' },
                { offset: 1, color: '#83bff6' }
              ])
            }
          }
        }
      ]
    }
    
    // 使用配置项显示图表
    salesTrendInstance.setOption(option)
    console.log('销售趋势图表初始化成功')
  } catch (error) {
    console.error('初始化销售趋势图表失败:', error)
  }
}

// 初始化商品分类占比图表
const initCategoriesChart = () => {
  if (!categoriesChart.value) {
    console.warn('分类图表容器不存在')
    return
  }
  
  try {
    // 销毁已存在的图表实例
    if (categoriesInstance) {
      categoriesInstance.dispose()
      categoriesInstance = null
    }
    
    // 使用真实分类数据
    const formattedData = categoryData.value.map(category => ({
      value: category.productCount || 0,
      name: category.name || '未分类'
    }))
    
    // 如果没有数据，使用默认数据
    if (formattedData.length === 0) {
      console.warn('没有获取到分类数据，使用默认数据')
      formattedData.push(
        { value: 30, name: '厨具' },
        { value: 25, name: '电子产品' },
        { value: 20, name: '服装鞋帽' },
        { value: 15, name: '美妆个护' },
        { value: 10, name: '其他' }
      )
    }
    
    // 创建图表实例，添加passive配置
    categoriesInstance = echarts.init(categoriesChart.value, null, { renderer: 'canvas', useDirtyRect: true })
    
    // 设置图表配置项
    const option = {
      title: {
        text: '商品分类数量',
        left: 'center',
        textStyle: {
          fontSize: 14
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        right: 10,
        top: 'center',
        data: formattedData.map(item => item.name)
      },
      series: [
        {
          name: '商品分类',
          type: 'pie',
          radius: ['45%', '70%'],
          center: ['40%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            show: false,
            position: 'center'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          labelLine: {
            show: false
          },
          data: formattedData
        }
      ]
    }
    
    // 使用配置项显示图表
    categoriesInstance.setOption(option)
    console.log('分类图表初始化成功')
  } catch (error) {
    console.error('初始化分类图表失败:', error)
  }
}

// 初始化用户增长趋势图表
const initUserGrowthChart = () => {
  if (!userGrowthChart.value) {
    console.warn('用户增长图表容器不存在')
    return
  }
  
  try {
    // 销毁已存在的图表实例
    if (userGrowthInstance) {
      userGrowthInstance.dispose()
      userGrowthInstance = null
    }
    
    // 检查是否有数据
    const hasData = userGrowthData.value.months && 
                   userGrowthData.value.months.length > 0 && 
                   userGrowthData.value.newUsers &&
                   userGrowthData.value.newUsers.length > 0
    
    // 创建图表实例，添加passive配置
    userGrowthInstance = echarts.init(userGrowthChart.value, null, { renderer: 'canvas', useDirtyRect: true })
    
    // 设置图表配置项
    const option = {
      title: {
        text: '普通用户增长趋势',
        left: 'center',
        textStyle: {
          fontSize: 14
        }
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['新增普通用户', '普通用户总数'],
        bottom: 10
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '15%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: hasData ? userGrowthData.value.months : ['暂无数据']
      },
      yAxis: {
        type: 'value'
      },
      series: hasData ? [
        {
          name: '新增普通用户',
          type: 'bar',
          data: userGrowthData.value.newUsers,
          itemStyle: {
            color: '#48bb78'
          }
        },
        {
          name: '普通用户总数',
          type: 'line',
          data: userGrowthData.value.totalUsers,
          symbolSize: 6,
          itemStyle: {
            color: '#667eea'
          },
          lineStyle: {
            width: 3
          }
        }
      ] : []
    }
    
    // 如果没有数据，添加一个占位文本
    if (!hasData) {
      option.graphic = {
        elements: [{
          type: 'text',
          left: 'center',
          top: 'middle',
          style: {
            text: '暂无普通用户增长数据',
            fill: '#999',
            fontSize: 16
          }
        }]
      }
    }
    
    // 使用配置项显示图表
    userGrowthInstance.setOption(option)
    console.log('用户增长图表初始化成功')
  } catch (error) {
    console.error('初始化用户增长图表失败:', error)
  }
}

// 初始化订单状态分析图表
const initSalesChannelChart = () => {
  if (!salesChannelChart.value) {
    console.warn('订单状态图表容器不存在')
    return
  }
  
  try {
    // 销毁已存在的图表实例
    if (salesChannelInstance) {
      salesChannelInstance.dispose()
      salesChannelInstance = null
    }
    
    // 使用真实的订单状态数据
    const statusLabels = {
      '0': '待支付',
      '1': '已支付',
      '2': '已发货',
      '3': '已完成',
      '4': '已取消',
      '5': '退款中',
      '6': '退款完成',
      '7': '退款失败',
      'PENDING': '待处理',
      'PROCESSING': '处理中',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消',
      'SHIPPING': '配送中',
      'REFUNDING': '退款中'
    }
    
    // 格式化订单状态数据
    let formattedOrderData = orderStatusData.value.map(item => ({
      value: item.count || 0,
      name: statusLabels[item.status] || item.status || '未知状态'
    }))
    
    // 检查是否有有效数据
    const hasData = formattedOrderData.length > 0 && formattedOrderData.some(item => item.value > 0)
    
    // 创建图表实例，添加passive配置
    salesChannelInstance = echarts.init(salesChannelChart.value, null, { renderer: 'canvas', useDirtyRect: true })
    
    // 设置图表配置项
    const option = {
      title: {
        text: '订单状态分布',
        left: 'center',
        textStyle: {
          fontSize: 14
        }
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        bottom: 10,
        left: 'center',
        data: hasData ? formattedOrderData.map(item => item.name) : []
      },
      series: hasData ? [
        {
          name: '订单状态',
          type: 'pie',
          radius: '65%',
          center: ['50%', '45%'],
          data: formattedOrderData,
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          itemStyle: {
            borderRadius: 8,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: {
            formatter: '{b}: {c} ({d}%)'
          }
        }
      ] : []
    }
    
    // 如果没有数据，添加一个占位文本
    if (!hasData) {
      option.graphic = {
        elements: [{
          type: 'text',
          left: 'center',
          top: 'middle',
          style: {
            text: '暂无订单状态数据',
            fill: '#999',
            fontSize: 16
          }
        }]
      }
    }
    
    // 使用配置项显示图表
    salesChannelInstance.setOption(option)
    console.log('订单状态图表初始化成功')
  } catch (error) {
    console.error('初始化订单状态图表失败:', error)
  }
}

// 加载统计数据
const fetchDashboardStats = async () => {
  try {
    const res = await getDashboardStatsService()
    if (res.code === 1) {
      stats.userCount = res.data.userCount || 0
      stats.productCount = res.data.productCount || 0
      stats.orderCount = res.data.orderCount || 0
      stats.totalSales = res.data.totalSales || 0
      stats.categoryCount = res.data.categoryCount || 0
    } else {
      showError(res.msg || '获取统计数据失败')
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    showError('获取统计数据失败')
  }
}

// 加载最近订单
const fetchRecentOrders = async () => {
  try {
    const res = await getRecentOrdersService(5)
    if (res.code === 1 && res.data && Array.isArray(res.data)) {
      recentOrders.value = res.data.map(order => ({
        ...order,
        // 确保日期是Date对象，方便后续格式化
        date: order.date instanceof Date ? order.date : new Date(order.date)
      }))
      
      console.log('最近订单数据:', recentOrders.value)
    } else {
      console.warn('获取最近订单失败:', res.msg || '未知错误')
      // 使用空数组，不显示模拟数据
      recentOrders.value = []
    }
  } catch (error) {
    console.error('获取最近订单失败:', error)
    // 使用空数组，不显示模拟数据
    recentOrders.value = []
  }
}

// 加载商品分类数据
const fetchCategoryData = async () => {
  try {
    // 使用分类统计接口获取真实的分类数据
    const res = await getCategoryStatsService()
    if (res.code === 1) {
      const stats = res.data
      if (stats) {
        // 将后端返回的统计数据转换为图表所需格式
        // 排除total字段，该字段表示总数，不是单个分类的数据
        const categoryItems = Object.entries(stats)
          .filter(([key]) => key !== 'total')
          .map(([name, count]) => ({
            name,
            productCount: count
          }))
        
        categoryData.value = categoryItems
        console.log('分类数据处理后结果:', categoryData.value)
      } else {
        console.warn('获取到的分类统计数据格式不正确:', res.data)
        categoryData.value = []
      }
    } else {
      console.warn('获取商品分类统计数据失败:', res.msg)
      // 如果获取失败，尝试通过 getAllCategoriesService 获取分类列表
      try {
        const categoriesRes = await getAllCategoriesService()
        if (categoriesRes.code === 1 && Array.isArray(categoriesRes.data)) {
          // 检查productCount字段是否存在
          const hasProductCount = categoriesRes.data.length > 0 && 'productCount' in categoriesRes.data[0]
          
          categoryData.value = hasProductCount 
            ? categoriesRes.data
            : categoriesRes.data.map(category => ({
                ...category,
                productCount: 0 // 如果没有统计数据，设置为0而不是随机数
              }))
          
          console.log('使用分类列表数据作为备选:', categoryData.value)
        } else {
          categoryData.value = []
        }
      } catch (error) {
        console.error('获取分类列表数据也失败:', error)
        categoryData.value = []
      }
    }
  } catch (error) {
    console.error('获取商品分类统计数据失败:', error)
    categoryData.value = []
  }
}

// 加载热销商品数据
const fetchTopSellingData = async () => {
  try {
    const res = await getTopSellingProductsService(10)
    if (res.code === 1) {
      topSellingData.value = res.data || []
    } else {
      console.warn('获取热销商品数据失败:', res.msg)
    }
  } catch (error) {
    console.error('获取热销商品数据失败:', error)
  }
}

// 加载用户增长数据
const fetchUserGrowthData = async () => {
  try {
    // 使用新的API获取月度注册统计数据
    const res = await getNormalUserMonthlyStatsService()
    if (res.code === 1) {
      // 获取用户统计数据
      const userData = res.data
      
      // 检查是否有monthlyStats数据（按月统计的数据）
      if (userData.monthlyStats && Array.isArray(userData.monthlyStats) && userData.monthlyStats.length > 0) {
        console.log('使用后端返回的月度用户数据:', userData.monthlyStats);
        
        // 使用后端返回的月度数据
        const sortedMonthlyStats = [...userData.monthlyStats].sort((a, b) => {
          // 按照日期排序 (格式为 "yyyy-MM")
          return new Date(a.month + '-01') - new Date(b.month + '-01');
        });
        
        // 提取最近6个月的数据，如果不足6个月，则使用所有可用数据
        const recentMonths = sortedMonthlyStats.slice(-6);
        
        const months = recentMonths.map(item => {
          // 将 yyyy-MM 格式转换为 M月 格式
          const date = new Date(item.month + '-01');
          return `${date.getMonth() + 1}月`;
        });
        
        const newUsers = recentMonths.map(item => item.newUsers || 0);
        
        // 使用后端提供的累计总数，而非前端计算
        const totalUsers = recentMonths.map(item => item.totalUsers || 0);
        
        userGrowthData.value = {
          months,
          newUsers,
          totalUsers
        };
        
        console.log('月度用户增长数据处理完成:', userGrowthData.value);
      } 
      else if (userData.registrationDates && Array.isArray(userData.registrationDates)) {
        console.log('后端没有提供月度统计，使用注册日期计算');
        
        // 创建近6个月的日期范围
        const currentDate = new Date();
        const months = [];
        const newUsers = [];
        const totalUsers = [];
        
        // 生成最近6个月的月份名称和日期范围
        const monthRanges = [];
        for (let i = 5; i >= 0; i--) {
          const date = new Date(currentDate);
          date.setMonth(currentDate.getMonth() - i);
          
          // 月份名称，如 "3月"
          const monthName = `${date.getMonth() + 1}月`;
          months.push(monthName);
          
          // 月份开始日期，设置为当月1号
          const startDate = new Date(date.getFullYear(), date.getMonth(), 1);
          
          // 月份结束日期，设置为下月1号减一天
          const endDate = new Date(date.getFullYear(), date.getMonth() + 1, 0);
          
          monthRanges.push({
            name: monthName,
            start: startDate,
            end: endDate,
            count: 0,
            totalCount: 0  // 添加字段跟踪累计总数
          });
        }
        
        // 按时间排序注册日期，确保累计计算正确
        const sortedDates = [...userData.registrationDates].sort((a, b) => 
          new Date(a) - new Date(b)
        );
        
        // 统计每个月的新用户数量和累计总数
        let runningTotal = 0;
        sortedDates.forEach(dateStr => {
          const regDate = new Date(dateStr);
          runningTotal++; // 每次增加一位用户
          
          // 对每个月范围更新新增用户和累计总数
          for (const range of monthRanges) {
            // 更新该月新增用户
            if (regDate >= range.start && regDate <= range.end) {
              range.count++;
            }
            
            // 更新该月累计总数（统计截至该月底的所有用户）
            if (regDate <= range.end) {
              range.totalCount = runningTotal;
            }
          }
        });
        
        // 提取每月新增用户数和累计总数
        newUsers.push(...monthRanges.map(range => range.count));
        totalUsers.push(...monthRanges.map(range => range.totalCount));
        
        userGrowthData.value = {
          months,
          newUsers,
          totalUsers
        };
        
        console.log('根据注册日期计算的用户增长数据:', userGrowthData.value);
      } 
      else {
        console.warn('没有有效的用户统计数据，使用基本模拟数据');
        
        // 获取当前日期
        const currentDate = new Date();
        const months = [];
        
        // 生成最近6个月的月份名称
        for (let i = 5; i >= 0; i--) {
          const date = new Date(currentDate);
          date.setMonth(currentDate.getMonth() - i);
          months.push(`${date.getMonth() + 1}月`);
        }
        
        // 获取总用户数，将其作为最后一个月的累计总数
        const totalUserCount = userData.total || 0;
        
        // 创建一个合理的用户增长模式，而不是均匀分布
        // 假设更早的月份用户数量较少，最近月份增长较快
        const growthRates = [0.1, 0.15, 0.2, 0.25, 0.3, 0.4]; // 增长率
        
        // 根据增长率反向计算每月用户数
        // 确保最后一个月的总数等于totalUserCount
        const totalUsers = [];
        let remaining = totalUserCount;
        
        // 从最后一个月开始往前算
        for (let i = growthRates.length - 1; i >= 0; i--) {
          // 最后一个月直接用总数
          if (i === growthRates.length - 1) {
            totalUsers.unshift(remaining);
          } else {
            // 其他月份按照增长率确定
            const prevMonthUsers = Math.floor(remaining / (1 + growthRates[i]));
            totalUsers.unshift(prevMonthUsers);
            remaining = prevMonthUsers;
          }
        }
        
        // 计算每月新增用户
        const newUsers = [];
        for (let i = 0; i < totalUsers.length; i++) {
          if (i === 0) {
            newUsers.push(totalUsers[0]);
          } else {
            newUsers.push(totalUsers[i] - totalUsers[i-1]);
          }
        }
        
        userGrowthData.value = {
          months,
          newUsers,
          totalUsers
        };
        
        console.log('模拟的用户增长数据:', userGrowthData.value);
      }
    } 
    else {
      console.warn('获取用户增长数据失败:', res.msg);
      // 使用空数据
      userGrowthData.value = {
        months: [],
        newUsers: [],
        totalUsers: []
      };
    }
  } catch (error) {
    console.error('获取用户增长数据失败:', error);
    // 使用空数据
    userGrowthData.value = {
      months: [],
      newUsers: [],
      totalUsers: []
    };
  }
}

// 加载订单状态数据
const fetchOrderStatusData = async () => {
  try {
    const res = await getOrderStatistics()
    if (res.code === 1) {
      // 处理订单统计数据
      const orderStats = res.data
      console.log('后端返回的订单状态数据:', orderStats)
      
      // 格式化订单状态数据，使用真实的后端数据
      let statusCounts = []
      
      // 处理后端返回的订单状态统计
      if (orderStats) {
        // 检查数据结构，适配不同的后端响应格式
        if (Array.isArray(orderStats)) {
          // 如果是数组格式，直接映射
          statusCounts = orderStats.map(item => ({
            status: item.status.toString(),
            count: item.count || 0
          }))
        } else if (typeof orderStats === 'object') {
          // 如果是对象格式，根据常见的状态字段提取数据
          
          // 尝试检测字段名格式
          const hasNumericKeys = Object.keys(orderStats).some(key => 
            !isNaN(parseInt(key)) && orderStats[key] !== undefined
          )
          
          const hasStatusFields = ['pendingPayment', 'processing', 'shipped', 'completed', 'cancelled']
            .some(field => field in orderStats)
            
          if (hasNumericKeys) {
            // 数字键格式: { "0": 10, "1": 5, ... }
            statusCounts = Object.entries(orderStats)
              .filter(([key, value]) => !isNaN(parseInt(key)) && value !== undefined)
              .map(([status, count]) => ({
                status,
                count: count || 0
              }))
          } else if (hasStatusFields) {
            // 状态名格式: { pendingPayment: 10, processing: 5, ... }
            // 映射常见状态名到状态码
            const statusMapping = {
              'pendingPayment': '0',
              'paid': '1',
              'processing': '1',
              'pendingShipment': '1',
              'shipped': '2',
              'completed': '3',
              'cancelled': '4',
              'refunding': '5',
              'refunded': '6'
            }
            
            // 遍历所有状态名并添加到数组
            Object.entries(orderStats).forEach(([key, count]) => {
              if (statusMapping[key] && count > 0) {
                statusCounts.push({
                  status: statusMapping[key],
                  count: count
                })
              }
            })
          }
        }
        
        // 合并相同状态的数据
        const mergedCounts = {}
        statusCounts.forEach(item => {
          if (!mergedCounts[item.status]) {
            mergedCounts[item.status] = 0
          }
          mergedCounts[item.status] += item.count
        })
        
        // 转换回数组格式
        statusCounts = Object.entries(mergedCounts)
          .filter(([status, count]) => count > 0)
          .map(([status, count]) => ({
            status,
            count
          }))
        
        // 只添加有数据的状态
        orderStatusData.value = statusCounts
        console.log('处理后的订单状态数据:', orderStatusData.value)
      } else {
        // 使用空数组，不提供默认数据
        orderStatusData.value = []
      }
    } else {
      console.warn('获取订单状态数据失败:', res.msg)
      orderStatusData.value = []
    }
  } catch (error) {
    console.error('获取订单状态数据失败:', error)
    orderStatusData.value = []
  }
}

// 加载所有数据
const fetchAllData = async () => {
  console.log('开始加载控制台数据...')
  isLoading.value = true
  
  try {
    // 首先获取基本的统计数据和订单列表
    await Promise.all([
      fetchDashboardStats().catch(err => {
        console.error('获取控制台统计数据失败:', err)
        showError('获取统计数据失败，将使用缓存数据')
      }),
      fetchRecentOrders().catch(err => {
        console.error('获取最近订单失败:', err)
        showError('获取订单数据失败，将使用缓存数据')
      })
    ])
    
    // 然后获取图表数据
    await Promise.all([
      fetchCategoryData().catch(err => {
        console.error('获取分类数据失败:', err)
        showError('获取分类数据失败，将使用缓存或默认数据')
      }),
      fetchTopSellingData().catch(err => {
        console.error('获取热销商品数据失败:', err)
        showError('获取热销商品数据失败，将使用缓存或默认数据')
      }),
      fetchUserGrowthData().catch(err => {
        console.error('获取用户增长数据失败:', err)
        showError('获取用户数据失败，将使用缓存或默认数据')
      }),
      fetchOrderStatusData().catch(err => {
        console.error('获取订单状态数据失败:', err)
        showError('获取订单状态数据失败，将使用缓存或默认数据')
      })
    ])
    
    console.log('控制台数据加载完成，开始初始化图表')
    
    // 使用延迟来确保数据已经加载完毕并正确反映到模板中
    setTimeout(() => {
      // 所有数据加载完成后初始化图表
      initCharts()
      // 设置loading为false
      isLoading.value = false
    }, 300)
  } catch (error) {
    console.error('加载数据失败:', error)
    showError('部分数据加载失败，可能影响显示效果')
    // 即使加载失败也尝试初始化图表，使用默认数据
    setTimeout(() => {
      initCharts()
      isLoading.value = false
    }, 300)
  }
}

// 加载用户名
onMounted(() => {
  // 从localStorage加载已保存的菜单状态
  loadMenuState()
  
  // 检查是否已登录并且是管理员
  if (userStore.isAuthenticated) {
    if (userStore.isAdmin) {
      username.value = userStore.getUserName
    } else {
      // 如果不是管理员，跳转到用户页面
      router.push('/mall')
      return
    }
  } else {
    // 如果未登录，跳转到登录页
    router.push('/login')
    return
  }
  
  // 只在初始菜单是dashboard时加载数据和初始化图表
  if (activeMenu.value === 'dashboard') {
    console.log('初始加载控制台数据和图表')
    fetchAllData()
  }
  
  // 添加和移除全局点击事件监听
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  console.log('销毁图表实例和事件监听器')
  // 移除事件监听器
  document.removeEventListener('click', handleClickOutside)
  window.removeEventListener('resize', handleResize)
  
  // 销毁图表实例
  try {
    if (salesTrendInstance) {
      salesTrendInstance.dispose()
      salesTrendInstance = null
      console.log('销毁销售趋势图表实例')
    }
    
    if (categoriesInstance) {
      categoriesInstance.dispose()
      categoriesInstance = null
      console.log('销毁分类图表实例')
    }
    
    if (userGrowthInstance) {
      userGrowthInstance.dispose()
      userGrowthInstance = null
      console.log('销毁用户增长图表实例')
    }
    
    if (salesChannelInstance) {
      salesChannelInstance.dispose()
      salesChannelInstance = null
      console.log('销毁订单状态图表实例')
    }
  } catch (error) {
    console.error('销毁图表实例时出错:', error)
  }
})

// 菜单配置
const menus = [
  { key: 'dashboard', title: '系统概览', icon: 'icon-dashboard' },
  { key: 'user', title: '用户管理', icon: 'icon-user' },
  { key: 'product', title: '商品管理', icon: 'icon-product' },
  { key: 'order', title: '订单管理', icon: 'icon-order' },
  { key: 'category', title: '分类管理', icon: 'icon-category' }
]

// 当前激活的菜单
const activeMenu = ref('dashboard')

// 保存当前菜单状态到localStorage
const saveMenuState = (menu) => {
  localStorage.setItem('adminActiveMenu', menu)
  console.log('保存菜单状态:', menu)
}

// 从localStorage加载菜单状态
const loadMenuState = () => {
  const savedMenu = localStorage.getItem('adminActiveMenu')
  if (savedMenu) {
    console.log('加载已保存的菜单状态:', savedMenu)
    activeMenu.value = savedMenu
  }
}

// 监听activeMenu变化，当切换到dashboard时重新初始化图表
watch(activeMenu, (newValue) => {
  // 保存到localStorage
  saveMenuState(newValue)
  
  if (newValue === 'dashboard') {
    console.log('切换到控制台，重新加载图表')
    // 确保DOM已渲染再初始化图表
    setTimeout(() => {
      fetchAllData()
    }, 300)
  }
})

// 切换菜单
const switchMenu = (menu) => {
  // 如果点击的是当前激活菜单，不做任何处理
  if (activeMenu.value === menu) return
  
  // 切换菜单
  activeMenu.value = menu
  
  // 如果切换到dashboard，需要重新初始化图表
  if (menu === 'dashboard') {
    // 延迟一点时间，等待DOM渲染完成
    setTimeout(() => {
      initCharts()
    }, 300)
  }
}

// 根据菜单键获取标题
const getMenuTitle = (menuKey) => {
  const menu = menus.find(m => m.key === menuKey)
  return menu ? menu.title : ''
}

// 状态映射
const statusMap = {
  '0': '待支付',
  '1': '已支付',
  '2': '已发货',
  '3': '已完成',
  '4': '已取消',
  '5': '退款中',
  '6': '退款完成',
  '7': '退款失败',
  'PENDING': '待处理',
  'PROCESSING': '处理中',
  'COMPLETED': '已完成',
  'CANCELLED': '已取消',
  'SHIPPING': '配送中',
  'REFUNDING': '退款中'
}

// 格式化日期
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
}
</script>

<style scoped>
.admin-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 50px;
  background: linear-gradient(to right, #667eea, #764ba2);
  color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

.logo h1 {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
  white-space: nowrap;
}

.user-info {
  display: flex;
  align-items: center;
  position: relative;
}

.dropdown {
  position: relative;
  cursor: pointer;
}

.username {
  margin-right: 15px;
  font-weight: 500;
  display: flex;
  align-items: center;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.username:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background-color: white;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  min-width: 150px;
  margin-top: 5px;
  z-index: 1000;
}

.dropdown-item {
  padding: 10px 15px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: background-color 0.3s;
}

.dropdown-item:hover {
  background-color: #f5f7fa;
}

.dropdown-item i {
  font-size: 14px;
  width: 16px;
}

.dropdown-menu::before {
  content: '';
  position: absolute;
  top: -4px;
  right: 20px;
  width: 8px;
  height: 8px;
  background-color: white;
  transform: rotate(45deg);
  box-shadow: -2px -2px 5px rgba(0, 0, 0, 0.05);
}

.admin-content {
  display: flex;
  flex: 1;
  margin-top: 50px;
}

.admin-sidebar {
  width: 220px;
  background-color: #fff;
  box-shadow: 2px 0 5px rgba(0, 0, 0, 0.05);
  padding: 20px 0;
}

.sidebar-nav {
  list-style: none;
  padding: 0;
  margin: 15px 0 0;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 15px;
  margin-bottom: 5px;
  color: #4a5568;
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.nav-item:hover {
  background-color: rgba(66, 153, 225, 0.08);
  color: #2b6cb0;
  transform: translateX(5px);
}

.nav-item.active {
  background-color: rgba(66, 153, 225, 0.15);
  color: #2b6cb0;
  font-weight: 500;
}

.item-icon {
  font-size: 18px;
  margin-right: 10px;
  transition: transform 0.3s ease;
}

.nav-item:hover .item-icon {
  transform: scale(1.2);
}

.nav-item.active .item-icon {
  transform: scale(1.2);
}

.item-text {
  font-size: 14px;
  transition: all 0.3s ease;
}

.admin-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.dashboard-header {
  margin-bottom: 20px;
}

.dashboard-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
}

.dashboard-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
}

.user-icon {
  background-color: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.product-icon {
  background-color: rgba(72, 187, 120, 0.1);
  color: #48bb78;
}

.order-icon {
  background-color: rgba(237, 137, 54, 0.1);
  color: #ed8936;
}

.sales-icon {
  background-color: rgba(246, 173, 85, 0.1);
  color: #f6ad55;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 5px;
}

.stat-title {
  font-size: 14px;
  color: #718096;
}

.charts-container {
  margin-bottom: 30px;
  position: relative;
}

.chart-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

@media (max-width: 768px) {
  .chart-row {
    flex-direction: column;
  }
}

.chart-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  flex: 1;
}

.chart-title {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 16px;
  color: #2d3748;
  font-weight: 600;
}

.chart-container {
  height: 300px;
  width: 100%;
}

.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(255, 255, 255, 0.7);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  z-index: 10;
  border-radius: 8px;
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 2s linear infinite;
  margin-bottom: 10px;
}

.loading-text {
  color: #4a5568;
  font-size: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.recent-section {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.recent-section h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 18px;
  color: #2d3748;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  text-align: left;
  padding: 12px 15px;
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 600;
  color: #4a5568;
}

.data-table td {
  padding: 12px 15px;
  border-bottom: 1px solid #edf2f7;
}

.data-table tbody tr:hover {
  background-color: #f8fafc;
}

.status-0 {
  background-color: #feebc8;
  color: #7b341e;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-1 {
  background-color: #bee3f8;
  color: #2a4365;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-2 {
  background-color: #fefcbf;
  color: #744210;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-3 {
  background-color: #c6f6d5;
  color: #22543d;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-4 {
  background-color: #fed7d7;
  color: #822727;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-5 {
  background-color: #e9d8fd;
  color: #553c9a;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-6 {
  background-color: #b2f5ea;
  color: #234e52;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-7 {
  background-color: #fc8181;
  color: #fff;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.placeholder-content {
  background-color: white;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.placeholder-content h2 {
  color: #2d3748;
  margin-bottom: 15px;
}

.placeholder-content p {
  color: #718096;
  font-size: 16px;
}

/* 图标字体兼容方案 */
.icon-dashboard:before { content: "📊"; }
.icon-user:before { content: "👥"; }
.icon-product:before { content: "🛒"; }
.icon-order:before { content: "📋"; }
.icon-category:before { content: "📁"; }

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-content {
    flex-direction: column;
  }
  
  .admin-sidebar {
    width: 100%;
    box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
  }
  
  .dashboard-cards {
    grid-template-columns: 1fr;
  }
  
  .data-table {
    display: block;
    overflow-x: auto;
  }
}

/* 空数据状态样式 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px 0;
  color: #a0aec0;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 10px;
  opacity: 0.6;
}

.empty-state p {
  margin: 0;
  font-size: 16px;
}

.status-completed {
  background-color: #c6f6d5;
  color: #22543d;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-processing {
  background-color: #bee3f8;
  color: #2a4365;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-pending {
  background-color: #feebc8;
  color: #7b341e;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-cancelled {
  background-color: #fed7d7;
  color: #822727;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-shipping {
  background-color: #fefcbf;
  color: #744210;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-refunding {
  background-color: #e9d8fd;
  color: #553c9a;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

/* 页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

/* 导航项动画 */
.nav-item {
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.nav-item:hover {
  transform: translateX(5px);
}

.nav-item.active {
  background-color: rgba(66, 153, 225, 0.15);
  color: #2b6cb0;
  font-weight: 500;
}

.item-icon {
  font-size: 18px;
  margin-right: 10px;
  transition: transform 0.3s ease;
}

.nav-item:hover .item-icon {
  transform: scale(1.2);
}

.nav-item.active .item-icon {
  transform: scale(1.2);
}

.item-text {
  font-size: 14px;
  transition: all 0.3s ease;
}

/* 统计卡片动画增强 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-card {
  animation: fadeInUp 0.5s ease forwards;
  animation-delay: calc(0.1s * var(--i, 0));
  opacity: 0;
  transition: all 0.3s ease;
}

.stat-card:nth-child(1) {
  --i: 1;
}

.stat-card:nth-child(2) {
  --i: 2;
}

.stat-card:nth-child(3) {
  --i: 3;
}

.stat-card:nth-child(4) {
  --i: 4;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}

/* 图表卡片动画增强 */
.chart-card {
  animation: fadeInUp 0.5s ease forwards;
  animation-delay: calc(0.15s * var(--i, 0));
  opacity: 0;
  transition: all 0.3s ease;
}

.chart-row:first-child .chart-card:nth-child(1) {
  --i: 3;
}

.chart-row:first-child .chart-card:nth-child(2) {
  --i: 4;
}

.chart-row:last-child .chart-card:nth-child(1) {
  --i: 5;
}

.chart-row:last-child .chart-card:nth-child(2) {
  --i: 6;
}

.chart-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
}
</style> 