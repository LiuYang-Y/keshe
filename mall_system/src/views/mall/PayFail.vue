<template>
  <div class="pay-result-container">
    <div class="result-icon fail">
      <i class="el-icon-close"></i>
    </div>
    <h2 class="result-title">支付失败</h2>
    <p class="result-desc">很抱歉，您的订单支付失败，请重新尝试支付</p>
    
    <div class="order-info" v-if="orderNo">
      <p>订单号: {{ orderNo }}</p>
    </div>
    
    <div class="action-buttons">
      <el-button type="primary" @click="retry">重新支付</el-button>
      <el-button @click="goToOrderDetail">查看订单详情</el-button>
      <el-button @click="goToOrders">返回订单列表</el-button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { getOrderByOrderNo } from '@/api/mall/order';
import { reqAlipay } from '@/api/mall/pay';

export default {
  name: 'PayFail',
  setup() {
    const router = useRouter();
    const route = useRoute();
    const orderNo = ref('');
    const orderId = ref(null);
    
    onMounted(() => {
      // 从URL获取订单号
      if (route.query.orderNo) {
        orderNo.value = route.query.orderNo;
        
        // 获取订单ID
        fetchOrderId();
      } else if (route.query.out_trade_no) {
        // 支付宝返回的out_trade_no参数
        orderNo.value = route.query.out_trade_no;
        fetchOrderId();
      }
    });
    
    // 获取订单ID
    const fetchOrderId = async () => {
      try {
        const res = await getOrderByOrderNo(orderNo.value);
        if (res.code === 200 && res.data) {
          orderId.value = res.data.id;
        }
      } catch (error) {
        console.error('获取订单信息失败', error);
      }
    };
    
    // 重新支付
    const retry = async () => {
      if (orderId.value) {
        try {
          // 发送支付请求
          const result = await reqAlipay(orderId.value);
          
          // 创建Blob对象并打开支付窗口
          const blob = new Blob([result], { type: 'text/html' });
          const url = URL.createObjectURL(blob);
          window.open(url, '_self');
        } catch (error) {
          console.error('发起支付失败', error);
          ElMessage.error('发起支付失败，请稍后重试');
        }
      } else {
        ElMessage.warning('无法获取订单信息，请返回订单列表重新支付');
        router.push('/orders');
      }
    };
    
    // 跳转到订单详情
    const goToOrderDetail = () => {
      if (orderId.value) {
        router.push(`/orders/detail/${orderId.value}`);
      } else {
        ElMessage.warning('无法获取订单详情，请返回订单列表查看');
        router.push('/orders');
      }
    };
    
    // 返回订单列表
    const goToOrders = () => {
      router.push('/orders');
    };
    
    return {
      orderNo,
      retry,
      goToOrderDetail,
      goToOrders
    };
  }
};
</script>

<style scoped>
.pay-result-container {
  max-width: 600px;
  margin: 60px auto;
  padding: 40px;
  text-align: center;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.result-icon {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  margin-bottom: 20px;
  font-size: 40px;
}

.result-icon.fail {
  background-color: #fef0f0;
  color: #f56c6c;
}

.result-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 15px;
}

.result-desc {
  font-size: 16px;
  color: #606266;
  margin-bottom: 30px;
}

.order-info {
  background-color: #f8f8f8;
  padding: 15px;
  border-radius: 4px;
  margin-bottom: 30px;
  text-align: left;
}

.order-info p {
  margin: 5px 0;
  color: #606266;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 15px;
  flex-wrap: wrap;
}
</style> 