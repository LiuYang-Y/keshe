<template>
  <div class="order-detail-container">
    <TopNavBar />
    
    <div class="detail-content" v-loading="loading">
      <div v-if="!order.id" class="empty-data">
      <el-empty description="订单信息不存在" />
      <el-button type="primary" @click="goBack">返回订单列表</el-button>
    </div>
    
    <template v-else>
      <div class="detail-header">
        <div class="back-link">
            <el-button @click="goBack" :icon="ArrowLeft" type="primary" text>
              返回订单列表
            </el-button>
        </div>
        <h2 class="detail-title">订单详情</h2>
      </div>
      
      <!-- 订单状态 -->
      <el-card class="detail-card status-card">
        <div class="status-content">
          <div class="status-icon">
              <el-icon :size="40" :color="getStatusIcon(order.status).color">
                <component :is="getStatusIcon(order.status).icon" />
              </el-icon>
          </div>
          <div class="status-info">
              <h3 class="status-text">{{ getStatusText(order.status) }}</h3>
            <p class="status-desc">{{ getStatusDescription(order.status) }}</p>
          </div>
        </div>
        
        <!-- 待支付订单倒计时提示 -->
        <div v-if="order.status === 0" class="payment-countdown">
          <el-alert
            title="支付倒计时"
            type="warning"
              :description="`${countdownText} - 超时订单将自动取消`"
            show-icon
            :closable="false"
          />
        </div>
      </el-card>
      
      <!-- 订单信息 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>订单信息</span>
          </div>
        </template>
        <div class="order-basic-info">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
              <el-descriptions-item label="订单状态">
                <el-tag :type="getStatusType(order.status)">
                  {{ getStatusText(order.status) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDateTime(order.createdAt) }}</el-descriptions-item>
              <el-descriptions-item label="更新时间">{{ formatDateTime(order.updatedAt) }}</el-descriptions-item>
              <el-descriptions-item label="收货地址">{{ order.recvAddress || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ order.recvPhone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="订单备注" :span="2">{{ order.remark || '无' }}</el-descriptions-item>
            </el-descriptions>
        </div>
      </el-card>
      
      <!-- 商品信息 -->
      <el-card class="detail-card">
        <template #header>
          <div class="card-header">
            <span>商品信息</span>
          </div>
        </template>
          <el-table :data="[order]" style="width: 100%" border>
            <el-table-column type="index" width="50" />
            <el-table-column prop="productId" label="商品ID" width="120" />
          <el-table-column label="商品图片" width="120">
            <template #default="scope">
                <el-image 
                  :src="scope.row.productImageUrl || require('@/assets/default-product.png')" 
                  :alt="scope.row.productName"
                  style="width: 80px; height: 80px"
                  fit="cover"
                />
            </template>
          </el-table-column>
            <el-table-column prop="productName" label="商品名称" min-width="200" />
          <el-table-column prop="price" label="单价" width="120">
            <template #default="scope">
                <span>¥{{ formatPrice(scope.row.price) }}</span>
            </template>
          </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column label="总价" width="120">
            <template #default="scope">
                <span class="price-text">¥{{ formatPrice(scope.row.totalPrice) }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      
      <!-- 操作按钮 -->
        <div class="order-actions">
        <el-button 
          v-if="order.status === 0" 
          type="primary" 
            @click="handlePay"
        >
          去支付
        </el-button>
        <el-button 
          v-if="order.status === 0" 
          type="danger" 
            @click="handleCancel"
          plain
        >
          取消订单
        </el-button>
        <el-button 
          v-if="order.status === 2" 
          type="success" 
            @click="handleConfirmReceive"
        >
          确认收货
        </el-button>
        <el-button 
          v-if="order.status === 3 && !(order.reviewed === true)" 
          type="primary" 
          @click="handleGoToReview"
        >
          去评价
        </el-button>
        <el-button 
          v-if="order.status === 3 || order.status === 4" 
          type="danger" 
            @click="handleDeleteOrder"
          plain
        >
          删除订单
        </el-button>
          <el-button @click="goBack">返回列表</el-button>
        </div>
      </template>
      </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowLeft, Timer, Box, Van, CircleCheck, CircleClose } from '@element-plus/icons-vue';
import { getOrderDetail, cancelOrder, deleteOrder, confirmReceive, payOrder, formatDateTime } from '@/api/mall/order';
import TopNavBar from '../../layout/TopNavBar.vue';

const route = useRoute();
const router = useRouter();
const loading = ref(false);
const order = ref({});
const countdownText = ref('请在5分钟内完成支付');
let countdownTimer = null;

// 获取订单ID
const orderId = route.params.id;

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

// 获取状态图标
const getStatusIcon = (status) => {
  const icons = {
    0: { icon: 'Timer', color: '#E6A23C' },
    1: { icon: 'Box', color: '#409EFF' },
    2: { icon: 'Van', color: '#67C23A' },
    3: { icon: 'CircleCheck', color: '#909399' },
    4: { icon: 'CircleClose', color: '#F56C6C' }
  };
  
  return icons[status] || { icon: 'QuestionFilled', color: '#909399' };
};

// 获取状态描述
const getStatusDescription = (status) => {
  const descriptions = {
    0: '订单已生成，请尽快完成支付',
    1: '订单已支付，等待商家发货',
    2: '商品已发货，等待确认收货',
    3: '订单已完成',
    4: '订单已取消'
  };
  
  return descriptions[status] || '未知状态';
};

// 格式化价格
const formatPrice = (price) => {
  return Number(price || 0).toFixed(2);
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
      text: `剩余支付时间: ${remainingMins.toString().padStart(2, '0')}:${remainingSecs.toString().padStart(2, '0')}`
    };
  } catch (error) {
    console.error('计算倒计时出错:', error);
    return {
      minutes: 5,
      seconds: 0,
      text: '剩余支付时间: 05:00'
    };
  }
};

// 启动倒计时
const startCountdown = () => {
  // 清除可能存在的定时器
  if (countdownTimer) {
    clearInterval(countdownTimer);
  }
  
  // 只有待支付的订单才需要倒计时
  if (order.value && order.value.status === 0) {
    // 初始计算
    updateCountdown();
    
    // 设置定时器每秒更新
    countdownTimer = setInterval(() => {
      updateCountdown();
    }, 1000);
  }
};

// 更新倒计时
const updateCountdown = () => {
  if (order.value && order.value.createdAt) {
    const remaining = calculateRemainingTime(order.value.createdAt);
    
    if (!remaining) {
      countdownText.value = '订单已超时，请重新下单';
      // 可以自动刷新页面或提示用户
      clearInterval(countdownTimer);
    } else {
      countdownText.value = remaining.text;
    }
  }
};

// 获取订单详情
const fetchOrderDetail = async () => {
  loading.value = true;
  
  try {
    const res = await getOrderDetail(orderId);
    
    if (res.code === 1) {
      order.value = res.data;
      
      // 启动倒计时
      startCountdown();
    } else {
      ElMessage.error(res.msg || '获取订单详情失败');
    }
  } catch (error) {
    console.error('获取订单详情失败:', error);
    ElMessage.error('获取订单详情失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

// 支付订单
const handlePay = async () => {
  try {
    const res = await payOrder(orderId);
    if (res.code === 1) {
      ElMessage.success('支付成功');
      fetchOrderDetail();
    } else {
      ElMessage.error(res.msg || '支付失败');
    }
  } catch (error) {
    console.error('支付失败', error);
    ElMessage.error('支付失败，请稍后再试');
  }
};

// 去评价
const handleGoToReview = () => {
  router.push(`/user/reviews/create?orderId=${order.value.id}`);
};

// 取消订单
const handleCancel = () => {
  ElMessageBox.confirm('确定要取消此订单吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await cancelOrder(orderId);
      if (res.code === 1) {
      ElMessage.success('订单已取消');
        fetchOrderDetail();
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
const handleConfirmReceive = () => {
  ElMessageBox.confirm('确认已收到商品?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await confirmReceive(orderId);
      if (res.code === 1) {
      ElMessage.success('已确认收货');
        fetchOrderDetail();
      } else {
        ElMessage.error(res.msg || '确认收货失败');
      }
    } catch (error) {
      console.error('确认收货失败', error);
      ElMessage.error('确认收货失败');
    }
  }).catch(() => {});
};

// 删除订单
const handleDeleteOrder = () => {
  ElMessageBox.confirm('确定要删除此订单吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await deleteOrder(orderId);
      if (res.code === 1) {
      ElMessage.success('订单已删除');
        goBack();
      } else {
        ElMessage.error(res.msg || '删除订单失败');
      }
    } catch (error) {
      console.error('删除订单失败', error);
      ElMessage.error('删除订单失败');
    }
  }).catch(() => {});
};

// 返回订单列表
const goBack = () => {
  router.push('/orders');
};

// 页面挂载时获取订单详情
onMounted(() => {
  if (orderId) {
    fetchOrderDetail();
  } else {
    ElMessage.error('订单ID不能为空');
    goBack();
  }
});

// 组件卸载时清除定时器
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer);
    countdownTimer = null;
  }
});
</script>

<style scoped>
.order-detail-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: 'Helvetica Neue', Arial, sans-serif;
  background-color: #f6f8fa;
}

.detail-content {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.detail-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.back-link {
  margin-right: 10px;
}

.detail-title {
  margin: 20px 0;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

.detail-card {
  margin-bottom: 20px;
  border-radius: 8px;
  overflow: hidden;
}

.status-card {
  background-color: #fff;
  padding: 20px;
}

.status-content {
  display: flex;
  align-items: center;
}

.status-icon {
  margin-right: 20px;
}

.status-text {
  font-size: 18px;
  margin-bottom: 10px;
  font-weight: 600;
}

.status-desc {
  color: #606266;
  margin: 0;
}

.payment-countdown {
  margin-top: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.order-basic-info {
  padding: 10px 0;
}

.price-text {
  color: #ff6700;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: flex-end;
}

.empty-data {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .status-content {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .status-icon {
    margin-right: 0;
    margin-bottom: 15px;
  }
  
  .order-actions {
    flex-wrap: wrap;
  }
}
</style> 