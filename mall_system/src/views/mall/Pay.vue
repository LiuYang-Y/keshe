<template>
  <div class="payment-container">
    <div class="payment-header">
      <h2>订单支付</h2>
    </div>
    
    <div class="payment-info" v-if="order">
      <div class="order-details">
        <div class="detail-item">
          <span class="label">订单号:</span>
          <span class="value">{{ order.orderNo }}</span>
        </div>
        <div class="detail-item">
          <span class="label">商品名称:</span>
          <span class="value">{{ order.productName || '商品' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">支付金额:</span>
          <span class="value price">¥{{ order.totalPrice }}</span>
        </div>
      </div>
      
      <div class="payment-methods">
        <h3>请选择支付方式</h3>
        <div class="method-options">
          <div class="method-item active">
            <img src="@/assets/images/alipay-logo.svg" alt="支付宝" class="method-icon">
            <span>支付宝</span>
          </div>
        </div>
        
        <div class="payment-action">
          <el-button type="primary" size="large" @click="handlePayment" :loading="loading">
            立即支付
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="loading-container" v-else>
      <el-skeleton :rows="3" animated />
    </div>
    
    <!-- 支付结果 -->
    <el-dialog
      v-model="showPaymentStatus"
      title="支付状态查询"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="payment-status">
        <div v-if="paymentSuccess" class="success-status">
          <el-icon class="status-icon"><Check /></el-icon>
          <p>支付成功</p>
        </div>
        <div v-else-if="paymentFailed" class="failed-status">
          <el-icon class="status-icon"><Close /></el-icon>
          <p>支付失败</p>
        </div>
        <div v-else class="pending-status">
          <el-icon class="status-icon is-loading"><Loading /></el-icon>
          <p>正在查询支付结果...</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="onClose">关闭</el-button>
          <el-button type="primary" @click="goToOrderDetail" v-if="paymentSuccess">查看订单</el-button>
          <el-button type="warning" @click="handleRetryPayment" v-if="paymentFailed">重新支付</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, reactive, onBeforeUnmount } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getOrderDetail, getOrderDetailWithProductInfo, getRecentOrder } from '@/api/mall/order';
import { reqAlipay, queryPayStatus } from '@/api/mall/pay';
import { ElMessage } from 'element-plus';
import { Check, Close, Loading } from '@element-plus/icons-vue';
import { useUserStore } from '@/stores/user';

export default {
  name: 'PaymentPage',
  components: {
    Check,
    Close,
    Loading
  },
  setup() {
    const route = useRoute();
    const router = useRouter();
    const userStore = useUserStore();
    const order = ref(null);
    const loading = ref(false);
    const checkTimer = ref(null);
    const showPaymentStatus = ref(false);
    const paymentSuccess = ref(false);
    const paymentFailed = ref(false);
    const paymentInitiated = ref(false);
    const maxPaymentCheckAttempts = 20; // 最多尝试20次
    const paymentCheckAttempts = ref(0);
    
    // 获取订单信息
    const fetchOrderDetail = async () => {
      try {
        const orderId = route.params.id;
        if (!orderId) {
          ElMessage.error('订单ID不能为空');
          router.push('/orders');
          return;
        }
        
        // 优先使用包含商品信息的API
        try {
          // 尝试从多个可能的存储位置获取userId
          let userId = localStorage.getItem('userId');
          
          // 如果没找到，尝试从sessionStorage获取
          if (!userId) {
            userId = sessionStorage.getItem('userId');
          }
          
          // 尝试从标签页特定的存储位置获取
          if (!userId) {
            const tabId = sessionStorage.getItem('tabId') || 'default';
            userId = sessionStorage.getItem(`${tabId}_userId`);
          }
          
          // 尝试从用户Store获取
          if (!userId && userStore && userStore.userId) {
            userId = userStore.userId;
          }
          
          if (userId) {
            console.log('使用userId获取订单信息:', userId);
            const res = await getOrderDetailWithProductInfo(userId, orderId);
            // 检查返回码为1或200 (兼容不同API格式)
            if ((res.code === 200 || res.code === 1) && res.data) {
              order.value = res.data;
              
              // 如果订单已经是支付状态，提示用户并返回订单列表
              if (order.value.status > 0) {
                ElMessage.warning('该订单已支付');
                router.push('/orders');
                return;
              }
              
              return;
            }
          }
        } catch (error) {
          console.log('获取详细订单信息失败，尝试使用备用接口', error);
        }
        
        // 备用接口1
        console.log('使用标准接口获取订单信息');
        try {
          const res = await getOrderDetail(orderId);
          // 检查返回码为1或200 (兼容不同API格式)
          if ((res.code === 200 || res.code === 1) && res.data) {
            order.value = res.data;
            
            // 如果订单已经是支付状态，提示用户并返回订单列表
            if (order.value.status > 0) {
              ElMessage.warning('该订单已支付');
              router.push('/orders');
              return;
            }
            
            return;
          }
        } catch (error) {
          console.log('获取标准订单信息失败，尝试使用备用接口2', error);
        }
        
        // 备用接口2
        console.log('使用备用接口2获取订单信息');
        try {
          const res = await getRecentOrder(orderId);
          // 检查返回码为1或200 (兼容不同API格式)
          if ((res.code === 200 || res.code === 1) && res.data) {
            order.value = res.data;
            
            // 如果订单已经是支付状态，提示用户并返回订单列表
            if (order.value.status > 0) {
              ElMessage.warning('该订单已支付');
              router.push('/orders');
              return;
            }
            
            return;
          }
        } catch (error) {
          console.log('备用接口2获取订单信息失败', error);
        }
        
        // 如果所有尝试都失败
        ElMessage.error('无法获取订单信息，请返回订单列表重试');
        router.push('/orders');
      } catch (error) {
        console.error('获取订单详情出错', error);
        ElMessage.error('获取订单信息失败');
        router.push('/orders');
      }
    };
    
    // 支付操作
    const handlePayment = async () => {
      if (!order.value || !order.value.id) {
        ElMessage.warning('订单信息不完整，无法支付');
        return;
      }
      
      // 确保订单状态为待支付
      if (order.value.status !== 0) {
        ElMessage.warning('只有待支付的订单才能支付');
        return;
      }
      
      loading.value = true;
      
      try {
        // 重置支付状态
        paymentSuccess.value = false;
        paymentFailed.value = false;
        paymentInitiated.value = true;
        paymentCheckAttempts.value = 0;
        
        // 发送支付请求
        const result = await reqAlipay(order.value.id);
        
        // 创建Blob对象并打开支付窗口
        const blob = new Blob([result], { type: 'text/html' });
        const url = URL.createObjectURL(blob);
        window.open(url, '_self');
        
        // 定时查询支付状态
        showPaymentStatus.value = true;
        checkPaymentStatus();
        
      } catch (error) {
        console.error('发起支付失败', error);
        ElMessage.error('发起支付失败，请稍后重试');
        loading.value = false;
        paymentInitiated.value = false;
        paymentFailed.value = true;
      }
    };
    
    // 重试支付
    const handleRetryPayment = () => {
      paymentFailed.value = false;
      handlePayment();
    };
    
    // 检查支付状态
    const checkPaymentStatus = () => {
      if (!order.value || !order.value.orderNo) return;
      
      // 清除可能存在的旧定时器
      if (checkTimer.value) {
        clearInterval(checkTimer.value);
      }
      
      checkTimer.value = setInterval(async () => {
        try {
          // 增加尝试次数计数
          paymentCheckAttempts.value++;
          
          // 获取最新的订单信息
          const refreshRes = await getOrderDetail(order.value.id);
          if ((refreshRes.code === 200 || refreshRes.code === 1) && refreshRes.data) {
            // 如果订单状态已经变为已支付，说明支付成功
            if (refreshRes.data.status > 0) {
              clearInterval(checkTimer.value);
              paymentSuccess.value = true;
              loading.value = false;
              ElMessage.success('订单支付成功');
              order.value = refreshRes.data;
              return;
            }
          }
          
          // 调用支付状态查询接口
          const res = await queryPayStatus(order.value.orderNo);
          if ((res.code === 200 || res.code === 1) && res.data) {
            const data = typeof res.data === 'string' ? JSON.parse(res.data) : res.data;
            if (data.alipay_trade_query_response && 
                data.alipay_trade_query_response.trade_status === 'TRADE_SUCCESS') {
              // 支付成功
              clearInterval(checkTimer.value);
              paymentSuccess.value = true;
              loading.value = false;
              ElMessage.success('订单支付成功');
              
              // 刷新订单信息
              fetchOrderDetail();
            }
          }
          
          // 如果超过最大尝试次数且没有成功，标记为失败
          if (paymentCheckAttempts.value >= maxPaymentCheckAttempts && !paymentSuccess.value) {
            clearInterval(checkTimer.value);
            paymentFailed.value = true;
            loading.value = false;
            ElMessage.warning('支付结果查询超时，请稍后在订单列表中查看');
          }
        } catch (error) {
          console.error('查询支付状态出错', error);
          
          // 如果出错且达到最大尝试次数，标记为失败
          if (paymentCheckAttempts.value >= maxPaymentCheckAttempts) {
            clearInterval(checkTimer.value);
            paymentFailed.value = true;
            loading.value = false;
            ElMessage.error('查询支付状态出错');
          }
        }
      }, 3000); // 每3秒查询一次
    };
    
    // 关闭弹窗
    const onClose = () => {
      if (checkTimer.value) {
        clearInterval(checkTimer.value);
      }
      showPaymentStatus.value = false;
      loading.value = false;
      router.push('/orders');
    };
    
    // 跳转到订单详情
    const goToOrderDetail = () => {
      if (checkTimer.value) {
        clearInterval(checkTimer.value);
      }
      showPaymentStatus.value = false;
      if (order.value && order.value.id) {
        router.push(`/order-detail/${order.value.id}`);
      } else {
        router.push('/orders');
      }
    };
    
    onMounted(() => {
      fetchOrderDetail();
    });
    
    // 组件卸载前清理定时器
    onBeforeUnmount(() => {
      if (checkTimer.value) {
        clearInterval(checkTimer.value);
      }
    });
    
    return {
      order,
      loading,
      showPaymentStatus,
      paymentSuccess,
      paymentFailed,
      handlePayment,
      handleRetryPayment,
      onClose,
      goToOrderDetail
    };
  }
};
</script>

<style scoped>
.payment-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.payment-header {
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
  margin-bottom: 20px;
}

.payment-header h2 {
  font-size: 22px;
  color: #333;
  margin: 0;
}

.order-details {
  background-color: #f9f9f9;
  padding: 15px;
  border-radius: 6px;
  margin-bottom: 25px;
}

.detail-item {
  display: flex;
  padding: 10px 0;
}

.label {
  width: 100px;
  color: #666;
}

.value {
  flex: 1;
  color: #333;
}

.value.price {
  color: #ff6700;
  font-weight: bold;
  font-size: 18px;
}

.payment-methods h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #333;
}

.method-options {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
}

.method-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 6px;
  cursor: pointer;
  width: 160px;
}

.method-item.active {
  border-color: #1890ff;
  background-color: #e6f7ff;
}

.method-icon {
  width: 36px;
  height: 36px;
  object-fit: contain;
  border-radius: 4px;
}

.payment-action {
  margin-top: 30px;
  text-align: center;
}

.payment-status {
  text-align: center;
  padding: 20px 0;
}

.success-status .status-icon {
  font-size: 48px;
  color: #52c41a;
  margin-bottom: 15px;
}

.pending-status .status-icon {
  font-size: 48px;
  color: #1890ff;
  margin-bottom: 15px;
}

.failed-status .status-icon {
  font-size: 48px;
  color: #f56c6c;
  margin-bottom: 15px;
}

.payment-status p {
  font-size: 16px;
  margin: 0;
}

.loading-container {
  padding: 20px;
}
</style> 