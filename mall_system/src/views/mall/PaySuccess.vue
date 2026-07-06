<template>
  <div class="pay-result-container">
    <div class="result-icon success">
      <i class="el-icon-check"></i>
    </div>
    <h2 class="result-title">支付成功</h2>
    <p class="result-desc">您的订单已支付成功，我们将尽快为您发货</p>
    
    <div class="order-info" v-if="orderNo">
      <p>订单号: {{ orderNo }}</p>
    </div>
    
    <div class="action-buttons">
      <el-button type="primary" @click="goToOrderDetail">查看订单详情</el-button>
      <el-button @click="goToOrders">返回订单列表</el-button>
      <el-button @click="goToHome">返回首页</el-button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { getOrderByOrderNo, getOrderDetail, payOrder } from '@/api/mall/order';

export default {
  name: 'PaySuccess',
  setup() {
    const router = useRouter();
    const route = useRoute();
    const orderNo = ref('');
    const orderId = ref(null);
    
    onMounted(() => {
      console.log('支付成功页面路由参数:', route.query);
      
      // 从URL获取订单号
      if (route.query.orderNo) {
        orderNo.value = route.query.orderNo;
        console.log('从orderNo参数获取订单号:', orderNo.value);
        // 获取订单ID
        fetchOrderId();
      } else if (route.query.out_trade_no) {
        // 支付宝返回的out_trade_no参数
        orderNo.value = route.query.out_trade_no;
        console.log('从out_trade_no参数获取订单号:', orderNo.value);
        fetchOrderId();
      }
    });
    
    // 获取订单ID
    const fetchOrderId = async () => {
      try {
        console.log('正在查询订单信息:', orderNo.value);
        const res = await getOrderByOrderNo(orderNo.value);
        console.log('订单查询结果:', res);
        
        if (res.code === 200 && res.data) {
          orderId.value = res.data.id;
          console.log('获取到订单ID:', orderId.value);
          
          // 确保订单状态更新为已支付
          if (res.data.status === 0) {
            // 如果订单状态仍然是未支付，尝试调用支付查询接口
            try {
              console.log('订单状态仍为未支付，尝试主动更新...');
              const updateRes = await updateOrderStatusAfterPay(res.data.id);
              console.log('主动更新订单状态结果:', updateRes);
              
              // 延迟后再次查询订单状态
              setTimeout(() => {
                refreshOrderStatus(res.data.id);
              }, 2000);
            } catch (err) {
              console.error('更新订单状态失败:', err);
            }
          }
        } else {
          console.warn('订单查询失败:', res.message || '未知错误');
        }
      } catch (error) {
        console.error('获取订单信息失败', error);
      }
    };
    
    // 刷新订单状态
    const refreshOrderStatus = async (orderId) => {
      try {
        console.log('刷新订单状态, ID:', orderId);
        const res = await getOrderDetail(orderId);
        console.log('刷新订单状态结果:', res);
        if (res.code === 200 && res.data && res.data.status === 1) {
          ElMessage.success('订单支付成功');
        }
      } catch (error) {
        console.error('刷新订单状态失败', error);
      }
    };
    
    // 主动更新订单状态
    const updateOrderStatusAfterPay = async (orderId) => {
      // 调用支付接口更新订单状态
      return await payOrder(orderId);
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
    
    // 返回首页
    const goToHome = () => {
      router.push('/mall');
    };
    
    return {
      orderNo,
      goToOrderDetail,
      goToOrders,
      goToHome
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

.result-icon.success {
  background-color: #f0f9eb;
  color: #67c23a;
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