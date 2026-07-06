<template>
  <div class="my-orders-container">
    <TopNavBar />
    
    <div class="orders-content">
      <h2 class="page-title">我的订单</h2>
      
      <div class="system-time">
        系统当前时间: {{ getCurrentTime() }}
      </div>
      
      <!-- 调试组件 -->
      <div v-if="isDebugMode" class="debug-panel">
        <el-collapse>
          <el-collapse-item title="订单数据调试信息" name="1">
            <div class="debug-content">
              <pre>{{ JSON.stringify(orders.slice(0, 1), null, 2) }}</pre>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
      
      <div class="filter-container">
        <el-radio-group v-model="queryParams.status" @change="fetchOrders" size="large">
          <el-radio-button :value="-1">全部订单</el-radio-button>
          <el-radio-button :value="0">待付款</el-radio-button>
          <el-radio-button :value="1">待发货</el-radio-button>
          <el-radio-button :value="2">待收货</el-radio-button>
          <el-radio-button :value="3">已完成</el-radio-button>
          <el-radio-button :value="4">已取消</el-radio-button>
        </el-radio-group>
      </div>
      
      <div class="order-list" v-loading="loading">
        <div v-if="orders.length === 0" class="empty-orders">
          <el-empty description="暂无订单数据" />
        </div>
        
        <el-card v-for="order in orders" :key="order.id" class="order-card">
          <!-- 订单头部信息 -->
          <div class="order-header">
            <div class="order-info">
              <span class="order-number">订单号: {{ order.orderNo }}</span>
              <span class="order-date">下单时间: {{ formatDateTime(order.createdAt) }}</span>
            </div>
            <div class="order-status">
              <el-tag :type="getStatusType(getDisplayStatus(order))">
                {{ getStatusText(getDisplayStatus(order)) }}
              </el-tag>
              <span v-if="getDisplayStatus(order) === 0" class="countdown-tag">
                {{ countdowns[order.id] || '等待支付' }}
              </span>
            </div>
          </div>
          
          <el-divider />
          
          <!-- 订单商品信息 -->
          <div class="order-product">
            <div class="product-image">
              <el-image 
                :src="order.productImageUrl || require('@/assets/default-product.png')" 
                :alt="order.productName || '商品'"
                fit="cover"
                lazy
              />
            </div>
            <div class="product-info">
              <div class="product-name">{{ order.productName || '商品信息' }}</div>
              <div class="product-price">单价: ¥{{ formatPrice(order.price) }}</div>
            </div>
            <div class="product-quantity">x{{ order.quantity }}</div>
            <div class="order-total-price">
              总价: <span class="price">¥{{ formatPrice(order.totalPrice) }}</span>
            </div>
          </div>
          
          <el-divider />
          
          <!-- 订单底部操作区 -->
          <div class="order-footer">
            <div class="order-remark" v-if="order.remark">
              备注: {{ order.remark }}
            </div>
            <div class="order-actions">
              <el-button 
                v-if="getDisplayStatus(order) === 0 && countdowns[order.id] && !countdowns[order.id].includes('超时')" 
                type="primary" 
                @click="handlePay(order.id)"
                size="small"
              >
                去支付
              </el-button>
              <el-button 
                v-if="getDisplayStatus(order) === 0" 
                type="danger" 
                @click="handleCancel(order.id)"
                size="small"
                plain
              >
                取消订单
              </el-button>
              <el-button 
                v-if="getDisplayStatus(order) === 2" 
                type="success" 
                @click="handleConfirmReceive(order.id)"
                size="small"
              >
                确认收货
              </el-button>
              <el-button 
                v-if="getDisplayStatus(order) === 3 && !(order.reviewed === true)" 
                type="primary" 
                @click="handleGoToReview(order.id)"
                size="small"
              >
                去评价
              </el-button>
              <el-button 
                v-if="getDisplayStatus(order) === 3 || getDisplayStatus(order) === 4" 
                type="danger" 
                @click="handleDeleteOrder(order.id)"
                size="small"
                plain
              >
                删除订单
              </el-button>
              <el-button 
                type="info" 
                @click="handleViewDetail(order.id)"
                size="small"
                plain
              >
                订单详情
              </el-button>
            </div>
          </div>
        </el-card>
        
        <!-- 分页组件 -->
        <div class="pagination-container" v-if="total > 0">
          <el-pagination
            background
            layout="total, sizes, prev, pager, next, jumper"
            :total="total"
            :page-size="queryParams.pageSize"
            :page-sizes="[5, 10, 20, 50]"
            :current-page="queryParams.page"
            @current-change="handlePageChange"
            @size-change="handleSizeChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getOrdersByPage, cancelOrder, deleteOrder, confirmReceive, payOrder, formatDateTime, cancelTimeoutOrder } from '@/api/mall/order';
import { useUserStore } from '@/stores/user';
import TopNavBar from '../../layout/TopNavBar.vue';

const router = useRouter();
const userStore = useUserStore();
const loading = ref(false);
const orders = ref([]);
const total = ref(0);
const countdowns = reactive({});
let countdownTimer = null;
let timeIntervalId = null;
// 调试模式开关
const isDebugMode = ref(false);

// 查询参数
const queryParams = reactive({
  status: -1,
  page: 1,
  pageSize: 10
});

// 状态文本映射
const statusTextMap = {
  0: '待付款',
  1: '待发货',
  2: '待收货',
  3: '已完成',
  4: '已取消'
};

// 状态样式类型映射
const statusTypeMap = {
  0: 'warning',
  1: 'primary',
  2: 'success',
  3: 'info',
  4: 'danger'
};

// 获取状态文本
const getStatusText = (status) => {
  return statusTextMap[status] || '未知状态';
};

// 获取状态类型
const getStatusType = (status) => {
  return statusTypeMap[status] || 'info';
};

// 格式化价格
const formatPrice = (price) => {
  return Number(price || 0).toFixed(2);
};

// 获取当前系统时间
const getCurrentTime = () => {
  const now = new Date();
  return now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  }).replace(/\//g, '-');
};

// 自动刷新当前时间（每秒更新一次）
const startTimeUpdater = () => {
  timeIntervalId = setInterval(() => {
    // 强制更新时间
    getCurrentTime();
  }, 1000);
};

// 计算订单剩余支付时间
const calculateRemainingTime = (orderTime) => {
  if (!orderTime) return null;
  
  try {
    // 解析订单时间 - 这是经过formatDateTime处理后的时间，已经修正了时区问题
    const formattedTime = formatDateTime(orderTime);
    const [datePart, timePart] = formattedTime.split(' ');
    const [year, month, day] = datePart.split('-').map(Number);
    const [hours, minutes, seconds] = timePart.split(':').map(Number);
    
    // 使用实际的下单时间
    const orderDate = new Date(year, month - 1, day, hours, minutes, seconds);
    
    // 订单过期时间（下单时间 + 5分钟）
    const expiryDate = new Date(orderDate.getTime() + 5 * 60 * 1000);
    
    // 当前时间
    const now = new Date();
    
    // 计算剩余毫秒数
    const remainingMs = expiryDate.getTime() - now.getTime();
    
    // 如果已经过期，返回null
    if (remainingMs <= 0) {
      return null;
    }
    
    // 计算剩余分钟和秒
    const remainingMins = Math.floor(remainingMs / 60000);
    const remainingSecs = Math.floor((remainingMs % 60000) / 1000);
    
    return {
      minutes: remainingMins,
      seconds: remainingSecs,
      text: `支付倒计时: ${remainingMins.toString().padStart(2, '0')}:${remainingSecs.toString().padStart(2, '0')}`
    };
  } catch (error) {
    console.error('计算倒计时出错:', error);
    return {
      minutes: 5,
      seconds: 0,
      text: '支付倒计时: 05:00'
    };
  }
};

// 修改倒计时计算逻辑，基于实际下单时间的5分钟倒计时
const startCountdowns = () => {
  // 清除可能存在的定时器
  if (countdownTimer) {
    clearInterval(countdownTimer);
  }
  
  // 初始化所有待支付订单的倒计时
  const pendingOrders = orders.value.filter(order => order.status === 0);
  pendingOrders.forEach(order => {
    // 使用原始时间字符串计算剩余时间
    const originalTime = order.createdAt;
    const remaining = calculateRemainingTime(originalTime);
    
    if (remaining) {
      countdowns[order.id] = remaining.text;
      console.log(`订单 ${order.id} 设置倒计时: ${remaining.text}, 下单时间: ${originalTime}`);
    } else {
      countdowns[order.id] = '订单已超时';
      console.log(`订单 ${order.id} 已超时, 下单时间: ${originalTime}`);
      // 处理超时订单
      handleTimeoutOrder(order.id);
    }
  });
  
  // 创建倒计时定时器，每秒更新一次
  countdownTimer = setInterval(() => {
    let needRefresh = false;
    
    orders.value.filter(order => order.status === 0).forEach(order => {
      // 重新计算剩余时间
      const remaining = calculateRemainingTime(order.createdAt);
      
      if (!remaining) {
        if (!countdowns[order.id] || !countdowns[order.id].includes('超时')) {
          countdowns[order.id] = '订单已超时';
          console.log(`订单 ${order.id} 刚刚超时，准备取消`);
          handleTimeoutOrder(order.id);
          needRefresh = true;
        }
      } else {
        countdowns[order.id] = remaining.text;
      }
    });
    
    // 如果有订单超时，刷新列表
    if (needRefresh) {
      fetchOrders();
    }
  }, 1000);
};

// 处理超时订单
const handleTimeoutOrder = async (orderId) => {
  try {
    // 先检查订单状态，确保它仍然是待支付状态
    const orderItem = orders.value.find(o => o.id === orderId);
    if (!orderItem || orderItem.status !== 0) {
      return;
    }
    
    // 尝试取消超时订单
    console.log(`自动取消超时订单: ${orderId}`);
    const res = await cancelTimeoutOrder(orderId);
    if (res.code === 1 || res.code === 200) {
      console.log(`订单 ${orderId} 因超时已自动取消`);
      
      // 更新本地订单状态，不刷新整个列表
      const index = orders.value.findIndex(o => o.id === orderId);
      if (index !== -1) {
        orders.value[index].status = 4; // 更新为已取消状态
      }
    } else {
      console.error(`自动取消订单 ${orderId} 失败:`, res.msg || res.message);
    }
  } catch (error) {
    console.error(`处理超时订单 ${orderId} 出错:`, error);
  }
};

// 获取订单列表
const fetchOrders = async () => {
  loading.value = true;
  try {
    // 如果状态为-1（全部订单），将status设为undefined
    const params = {
      page: queryParams.page,
      pageSize: queryParams.pageSize,
      status: queryParams.status === -1 ? undefined : queryParams.status
    };
    
    const response = await getOrdersByPage(params);
    
    if (response.code === 1) {
      orders.value = response.data.list || [];
      total.value = response.data.total || 0;
      
      // 启动倒计时
      startCountdowns();
    } else {
      ElMessage.error(response.msg || '获取订单列表失败');
    }
  } catch (error) {
    console.error('获取订单列表出错:', error);
    ElMessage.error('获取订单列表出错');
  } finally {
    loading.value = false;
  }
};

// 分页处理
const handlePageChange = (page) => {
  queryParams.page = page;
  fetchOrders();
};

const handleSizeChange = (size) => {
  queryParams.pageSize = size;
  queryParams.page = 1;
  fetchOrders();
};

// 支付订单
const handlePay = async (orderId) => {
  try {
    // 跳转到支付页面而非直接调用支付API
    router.push(`/pay/${orderId}`);
  } catch (error) {
    console.error('支付操作失败', error);
    ElMessage.error('支付操作失败，请稍后再试');
  }
};

// 取消订单
const handleCancel = (orderId) => {
  ElMessageBox.confirm('确定要取消此订单吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await cancelOrder(orderId);
      if (res.code === 1) {
        ElMessage.success('订单已取消');
        fetchOrders();
      } else {
        ElMessage.error(res.msg || '取消订单失败');
      }
    } catch (error) {
      console.error('取消订单失败', error);
      ElMessage.error('取消订单失败');
    }
  }).catch(() => {});
};

// 确认收货
const handleConfirmReceive = (orderId) => {
  ElMessageBox.confirm('确认已收到商品?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await confirmReceive(orderId);
      if (res.code === 1) {
        ElMessage.success('已确认收货');
        fetchOrders();
      } else {
        ElMessage.error(res.msg || '确认收货失败');
      }
    } catch (error) {
      console.error('确认收货失败', error);
      ElMessage.error('确认收货失败');
    }
  }).catch(() => {});
};

// 去评价
const handleGoToReview = (orderId) => {
  router.push(`/user/reviews/create?orderId=${orderId}`);
};

// 删除订单
const handleDeleteOrder = (orderId) => {
  ElMessageBox.confirm('确定要删除此订单吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteOrder(orderId);
      if (res.code === 1) {
        ElMessage.success('订单已删除');
        fetchOrders();
      } else {
        ElMessage.error(res.msg || '删除订单失败');
      }
    } catch (error) {
      console.error('删除订单失败', error);
      ElMessage.error('删除订单失败');
    }
  }).catch(() => {});
};

// 查看订单详情
const handleViewDetail = (orderId) => {
  router.push(`/orders/detail/${orderId}`);
};

// 获取订单显示状态（考虑订单超时情况）
const getDisplayStatus = (order) => {
  // 如果订单已超时但状态仍为待付款，显示为已取消
  if (order.status === 0 && countdowns[order.id] && countdowns[order.id].includes('超时')) {
    return 4; // 显示为已取消状态
  }
  return order.status;
};

// 页面挂载时获取订单列表
onMounted(() => {
  fetchOrders();
  // 启动时间更新器
  startTimeUpdater();
  
  // 页面加载后检查并处理所有超时订单
  setTimeout(() => {
    handleAllTimeoutOrders();
  }, 1000);
});

// 检查并处理所有超时订单
const handleAllTimeoutOrders = () => {
  orders.value.forEach(order => {
    if (order.status === 0) {
      const remaining = calculateRemainingTime(order.createdAt);
      if (!remaining) {
        handleTimeoutOrder(order.id);
      }
    }
  });
};

// 组件卸载时清除定时器
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer);
    countdownTimer = null;
  }
  
  // 清除时间更新器
  if (timeIntervalId) {
    clearInterval(timeIntervalId);
    timeIntervalId = null;
  }
});
</script>

<style scoped>
.my-orders-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: 'Helvetica Neue', Arial, sans-serif;
  background-color: #f6f8fa;
}

.system-time {
  margin-bottom: 10px;
  padding: 8px 15px;
  background-color: #f0f9eb;
  color: #67c23a;
  border-radius: 4px;
  font-size: 14px;
  display: inline-block;
}

.orders-content {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.page-title {
  margin: 20px 0;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

.filter-container {
  margin-bottom: 20px;
  background-color: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.order-card {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.order-number {
  font-weight: 500;
  color: #333;
}

.order-date {
  margin-left: 20px;
  color: #909399;
}

.order-product {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.product-image {
  width: 80px;
  height: 80px;
  margin-right: 20px;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 16px;
  margin-bottom: 5px;
  color: #303133;
}

.product-price {
  color: #666;
}

.product-quantity {
  margin: 0 20px;
  color: #606266;
  font-weight: 500;
}

.order-total-price {
  font-weight: 500;
  color: #333;
}

.order-total-price .price {
  color: #ff6700;
  font-size: 18px;
  font-weight: bold;
  margin-left: 5px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-remark {
  font-size: 14px;
  color: #606266;
}

.order-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding: 15px 0;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.empty-orders {
  margin: 50px 0;
  text-align: center;
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.countdown-tag {
  margin-left: 10px;
  color: #E6A23C;
  font-size: 13px;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .order-header, .order-footer {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .order-actions {
    margin-top: 15px;
    width: 100%;
    justify-content: flex-start;
  }
  
  .order-date {
    margin-left: 0;
    margin-top: 5px;
  }
  
  .order-status {
    margin-top: 10px;
  }
  
  .order-product {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .product-image {
    margin-bottom: 10px;
  }
  
  .product-quantity, .order-total-price {
    margin-top: 10px;
    margin-left: 0;
  }
}

/* 调试面板样式 */
.debug-panel {
  margin: 10px 0;
  border: 1px dashed #ccc;
  border-radius: 4px;
  padding: 10px;
  background-color: #f9f9f9;
}

.debug-content {
  max-height: 300px;
  overflow: auto;
  font-size: 12px;
  font-family: monospace;
  white-space: pre-wrap;
  word-break: break-all;
}

.debug-content pre {
  margin: 0;
}
</style> 