<template>
  <div class="order-confirm-container">
    <div class="page-header">
      <el-page-header @back="goBack" content="确认订单"></el-page-header>
    </div>
    
    <div v-loading="loading" class="order-content">
      <!-- 收货地址 -->
      <el-card class="address-card">
        <div slot="header" class="header">
          <span>收货地址</span>
          <el-button type="text" @click="goToAddressManage">
            <i class="el-icon-plus"></i> 添加新地址
          </el-button>
        </div>
        
        <div v-if="addressList.length === 0" class="empty-address">
          <el-empty description="暂无收货地址"></el-empty>
        </div>
        
        <div v-else class="address-list">
          <el-radio-group v-model="selectedAddressId">
            <div v-for="address in addressList" :key="address.id" class="address-item">
              <el-radio :label="address.id">
                <div class="address-detail">
                  <div class="user-info">
                    <span class="name">{{ address.receiver }}</span>
                    <span class="phone">{{ address.phone }}</span>
                  </div>
                  <div class="address-text">{{ address.address }}</div>
                </div>
              </el-radio>
            </div>
          </el-radio-group>
        </div>
      </el-card>
      
      <!-- 商品信息 -->
      <el-card class="product-card">
        <div slot="header">
          <span>商品信息</span>
        </div>
        
        <div class="product-item">
          <el-image 
            :src="product.imageUrl || defaultImage" 
            fit="cover"
            class="product-image">
            <div slot="error">
              <i class="el-icon-picture-outline"></i>
            </div>
          </el-image>
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-price">
              <span class="unit-price">¥{{ product.price }}</span>
            </div>
          </div>
          <div class="product-quantity">
            <span class="label">数量：</span>
            <el-input-number 
              v-model="quantity" 
              :min="1" 
              :max="product.stock || 999"
              size="small"
              @change="calculateTotal">
            </el-input-number>
          </div>
          <div class="product-total">
            <div class="label">小计：</div>
            <div class="value">¥{{ totalPrice }}</div>
          </div>
        </div>
      </el-card>
      
      <!-- 订单备注 -->
      <el-card class="remark-card">
        <div slot="header">
          <span>订单备注</span>
        </div>
        <el-input
          type="textarea"
          :rows="3"
          placeholder="请输入订单备注信息（选填）"
          v-model="remark">
        </el-input>
      </el-card>
      
      <!-- 订单金额 -->
      <el-card class="amount-card">
        <div class="amount-item">
          <span class="label">商品总价：</span>
          <span class="value">¥{{ totalPrice }}</span>
        </div>
        <div class="amount-item">
          <span class="label">运费：</span>
          <span class="value">¥0.00</span>
        </div>
        <div class="amount-item total">
          <span class="label">应付金额：</span>
          <span class="value">¥{{ totalPrice }}</span>
        </div>
      </el-card>
      
      <!-- 提交订单 -->
      <div class="submit-bar">
        <div class="total-amount">
          <span class="label">应付金额：</span>
          <span class="value">¥{{ totalPrice }}</span>
        </div>
        <el-button 
          type="danger" 
          size="large" 
          :loading="submitting"
          :disabled="!canSubmit"
          @click="submitOrder">
          提交订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { createOrder } from '@/api/mall/order';
import { getAddressList } from '@/api/mall/address';
import { getProductDetail } from '@/api/mall/user';
import { formatPrice } from '@/utils/format';

export default {
  name: 'OrderConfirm',
  data() {
    return {
      loading: false,
      submitting: false,
      addressList: [],
      selectedAddressId: '',
      product: {},
      quantity: 1,
      totalPrice: 0,
      remark: '',
      defaultImage: require('@/assets/images/default-product.png'),
      timeoutMinutes: 5,
      remainingTime: 0,
      countdownTimer: null
    };
  },
  computed: {
    canSubmit() {
      return this.selectedAddressId && this.product.id && this.quantity > 0;
    }
  },
  created() {
    this.initOrder();
  },
  methods: {
    formatPrice,
    goBack() {
      this.$router.go(-1);
    },
    goToAddressManage() {
      this.$router.push({ name: 'AddressManage' });
    },
    initOrder() {
      this.loading = true;
      
      // 从路由参数获取商品信息
      const productId = this.$route.query.productId;
      const quantity = parseInt(this.$route.query.quantity) || 1;
      
      if (!productId) {
        this.$message.error('商品信息不完整，无法创建订单');
        this.$router.push({ name: 'Mall' });
        return;
      }
      
      // 设置数量
      this.quantity = quantity;
      
      // 加载地址列表
      this.fetchAddressList();
      
      // 加载商品信息
      this.fetchProductDetail(productId);
    },
    fetchAddressList() {
      getAddressList()
        .then(response => {
          if (response.code === 1) {
            this.addressList = response.data || [];
            // 默认选中第一个地址
            if (this.addressList.length > 0 && !this.selectedAddressId) {
              this.selectedAddressId = this.addressList[0].id;
            }
          } else {
            this.$message.error(response.msg || '获取地址列表失败');
          }
        })
        .catch(error => {
          console.error('获取地址列表出错:', error);
          this.$message.error('获取地址列表失败，请稍后重试');
        });
    },
    fetchProductDetail(productId) {
      getProductDetail(productId)
        .then(response => {
          if (response.code === 1) {
            this.product = response.data || {};
            this.calculateTotal();
          } else {
            this.$message.error(response.msg || '获取商品信息失败');
          }
        })
        .catch(error => {
          console.error('获取商品信息出错:', error);
          this.$message.error('获取商品信息失败，请稍后重试');
        })
        .finally(() => {
          this.loading = false;
        });
    },
    calculateTotal() {
      if (this.product.price && this.quantity) {
        this.totalPrice = parseFloat((this.product.price * this.quantity).toFixed(2));
      } else {
        this.totalPrice = 0;
      }
    },
    submitOrder() {
      if (!this.selectedAddressId) {
        this.$message.warning('请选择收货地址');
        return;
      }
      
      if (!this.canSubmit) {
        return;
      }
      
      this.submitting = true;
      
      // 获取选中的地址信息
      const selectedAddress = this.addressList.find(addr => addr.id === this.selectedAddressId);
      if (!selectedAddress) {
        this.$message.warning('请选择有效的收货地址');
        this.submitting = false;
        return;
      }
      
      // 直接使用地址ID，不再发送完整地址字符串
      const orderData = {
        productId: this.product.id,
        quantity: this.quantity,
        recvAddress: this.selectedAddressId.toString(), // 发送地址ID
        recvPhone: selectedAddress.phone || '',
        remark: this.remark || ''
      };
      
      createOrder(orderData)
        .then(response => {
          if (response.code === 1) {
            const orderId = response.data;
            this.$message.success('订单创建成功');
            
            // 跳转到订单详情页
            this.$router.push({ 
              name: 'OrderDetail', 
              params: { id: orderId } 
            });
          } else {
            this.$message.error(response.msg || '创建订单失败');
          }
        })
        .catch(error => {
          this.$message.error('创建订单失败，请稍后重试');
        })
        .finally(() => {
          this.submitting = false;
        });
    },
    formatRemainingTime() {
      const minutes = Math.floor(this.remainingTime / 60);
      const seconds = this.remainingTime % 60;
      return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
    },
    startCountdown() {
      if (this.countdownTimer) clearInterval(this.countdownTimer);
      
      this.remainingTime = this.timeoutMinutes * 60;
      this.countdownTimer = setInterval(() => {
        this.remainingTime--;
        if (this.remainingTime <= 0) {
          clearInterval(this.countdownTimer);
          this.$message.warning('订单已超时，即将自动取消');
          setTimeout(() => {
            this.$router.push('/orders');
          }, 2000);
        }
      }, 1000);
    }
  },
  beforeDestroy() {
    if (this.countdownTimer) {
      clearInterval(this.countdownTimer);
    }
  }
};
</script>

<style lang="scss" scoped>
.order-confirm-container {
  padding: 20px;
  
  .page-header {
    margin-bottom: 20px;
  }
  
  .order-content {
    .address-card,
    .product-card,
    .remark-card,
    .amount-card {
      margin-bottom: 20px;
      
      ::v-deep .el-card__header {
        padding: 15px 20px;
        font-weight: bold;
      }
    }
    
    .address-card {
      .header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      
      .address-list {
        .address-item {
          padding: 10px 0;
          border-bottom: 1px solid #EBEEF5;
          
          &:last-child {
            border-bottom: none;
          }
          
          .address-detail {
            .user-info {
              margin-bottom: 5px;
              
              .name {
                font-size: 14px;
                font-weight: bold;
                margin-right: 10px;
              }
              
              .phone {
                color: #606266;
              }
            }
            
            .address-text {
              color: #606266;
              line-height: 1.5;
            }
          }
        }
      }
    }
    
    .product-card {
      .product-item {
        display: flex;
        align-items: center;
        padding: 15px 0;
        
        .product-image {
          width: 80px;
          height: 80px;
          border-radius: 4px;
          margin-right: 15px;
        }
        
        .product-info {
          flex: 1;
          
          .product-name {
            font-size: 14px;
            color: #303133;
            margin-bottom: 8px;
          }
          
          .product-price {
            .unit-price {
              font-size: 14px;
              color: #FF6B00;
            }
          }
        }
        
        .product-quantity {
          margin-right: 30px;
          
          .label {
            color: #909399;
            margin-right: 5px;
          }
        }
        
        .product-total {
          min-width: 100px;
          text-align: right;
          
          .label {
            color: #909399;
            margin-bottom: 5px;
          }
          
          .value {
            font-size: 16px;
            color: #FF6B00;
            font-weight: bold;
          }
        }
      }
    }
    
    .amount-card {
      .amount-item {
        display: flex;
        justify-content: space-between;
        margin-bottom: 10px;
        
        &.total {
          margin-top: 20px;
          border-top: 1px solid #EBEEF5;
          padding-top: 10px;
          
          .value {
            font-size: 18px;
            color: #FF6B00;
            font-weight: bold;
          }
        }
        
        .label {
          color: #606266;
        }
        
        .value {
          color: #303133;
        }
      }
    }
    
    .submit-bar {
      position: fixed;
      bottom: 0;
      left: 0;
      right: 0;
      background-color: #fff;
      box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
      display: flex;
      justify-content: flex-end;
      align-items: center;
      padding: 10px 20px;
      z-index: 10;
      
      .total-amount {
        margin-right: 20px;
        
        .label {
          font-size: 14px;
          color: #909399;
        }
        
        .value {
          font-size: 20px;
          color: #FF6B00;
          font-weight: bold;
        }
      }
      
      .el-button {
        min-width: 120px;
      }
    }
  }
}

.payment-countdown {
  margin: 15px 0;
}
</style> 