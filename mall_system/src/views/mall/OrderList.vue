<template>
  <div class="order-list-container">
    <div class="filter-container">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="全部订单" name="all"></el-tab-pane>
        <el-tab-pane label="待付款" name="0"></el-tab-pane>
        <el-tab-pane label="待发货" name="1"></el-tab-pane>
        <el-tab-pane label="待收货" name="2"></el-tab-pane>
        <el-tab-pane label="已完成" name="3"></el-tab-pane>
        <el-tab-pane label="已取消" name="4"></el-tab-pane>
      </el-tabs>
    </div>
    
    <div class="order-list">
      <el-empty v-if="orderList.length === 0" description="暂无订单数据"></el-empty>
      
      <el-card v-for="order in orderList" :key="order.id" class="order-item" shadow="hover">
        <div class="order-header">
          <div class="order-no">
            <span class="label">订单号：</span>
            <span class="value">{{ order.orderNo }}</span>
          </div>
          <div class="order-status">
            <el-tag :type="getStatusInfo(order.status).type">
              {{ getStatusInfo(order.status).text }}
            </el-tag>
          </div>
        </div>
        
        <div class="order-content">
          <div class="product-info">
            <el-image 
              :src="order.productImageUrl || defaultImage" 
              fit="cover"
              class="product-image">
              <div slot="error">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
            <div class="product-details">
              <div class="product-name">{{ order.productName }}</div>
              <div class="product-price">¥ {{ order.price }}</div>
              <div class="product-quantity">x {{ order.quantity }}</div>
            </div>
          </div>
          
          <div class="order-summary">
            <div class="total-price">
              <span class="label">实付款：</span>
              <span class="value price">¥ {{ order.totalPrice }}</span>
            </div>
            <div class="create-time">{{ formatDate(order.createdAt) }}</div>
          </div>
        </div>
        
        <div class="order-footer">
          <el-button 
            v-if="order.status === 0" 
            type="danger"
            size="small" 
            @click="handlePayOrder(order.id)">
            去支付
          </el-button>
          <el-button 
            v-if="order.status === 0" 
            type="info" 
            size="small" 
            @click="handleCancelOrder(order.id)">
            取消订单
          </el-button>
          <el-button 
            v-if="order.status === 4 || order.status === 3" 
            type="danger" 
            plain 
            size="small" 
            @click="handleDeleteOrder(order.id)">
            删除订单
          </el-button>
          <el-button 
            type="primary" 
            size="small"
            @click="viewOrderDetail(order.id)">
            查看详情
          </el-button>
        </div>
      </el-card>
    </div>
    
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="currentPage"
        :page-sizes="[5, 10, 20, 50]"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange">
      </el-pagination>
    </div>
  </div>
</template>

<script>
import { getOrderList, cancelOrder, payOrder, deleteOrder, getOrderStatusInfo, getOrdersByPage } from '@/api/mall/order';
import { formatDate } from '@/utils/date';

export default {
  name: 'OrderList',
  data() {
    return {
      activeTab: 'all',
      orderList: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,
      loading: false,
      defaultImage: require('@/assets/images/default-product.png')
    };
  },
  created() {
    this.fetchOrderList();
  },
  methods: {
    formatDate,
    getStatusInfo(status) {
      return getOrderStatusInfo(status);
    },
    handleTabClick() {
      console.log('Tab切换 - 当前tab:', this.activeTab);
      this.currentPage = 1;
      this.fetchOrderList();
    },
    handleCurrentChange(page) {
      console.log('页码变化 - 新页码:', page);
      this.currentPage = page;
      this.fetchOrderList();
    },
    handleSizeChange(size) {
      console.log('每页数量变化 - 新数量:', size);
      this.pageSize = size;
      this.currentPage = 1;
      this.fetchOrderList();
    },
    fetchOrderList() {
      this.loading = true;
      
      const params = {
        page: this.currentPage,
        pageSize: this.pageSize
      };
      
      // 如果不是"全部"标签，添加状态过滤
      if (this.activeTab !== 'all') {
        params.status = parseInt(this.activeTab);
      }

      console.log('请求分页订单数据 - 参数:', params);
      
      // 使用新的分页API
      getOrdersByPage(params)
        .then(response => {
          console.log('分页订单数据响应:', response);
          if (response.code === 1) {
            this.orderList = response.data.list || [];
            this.total = response.data.total || 0;
            console.log('获取到订单列表:', this.orderList.length, '条记录');
            console.log('总记录数:', this.total);
            console.log('当前页码:', this.currentPage);
            console.log('每页显示:', this.pageSize);
            
            // 检查订单数据结构
            if (this.orderList.length > 0) {
              console.log('第一条订单数据示例:', this.orderList[0]);
            }
          } else {
            console.error('获取订单列表失败:', response.msg);
            this.$message.error(response.msg || '获取订单列表失败');
          }
        })
        .catch(error => {
          console.error('获取订单列表出错:', error);
          this.$message.error('获取订单列表失败，请稍后重试');
        })
        .finally(() => {
          this.loading = false;
        });
    },
    handlePayOrder(orderId) {
      console.log('支付订单:', orderId);
      this.$confirm('确认支付该订单?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        payOrder(orderId)
          .then(response => {
            console.log('支付订单响应:', response);
            if (response.code === 1) {
              this.$message.success('支付成功');
              this.fetchOrderList();
            } else {
              this.$message.error(response.msg || '支付失败');
            }
          })
          .catch(error => {
            console.error('支付订单出错:', error);
            this.$message.error('支付失败，请稍后重试');
          });
      }).catch(() => {
        // 用户取消支付
      });
    },
    handleCancelOrder(orderId) {
      console.log('取消订单:', orderId);
      this.$confirm('确认取消该订单? 取消后无法恢复', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        cancelOrder(orderId)
          .then(response => {
            console.log('取消订单响应:', response);
            if (response.code === 1) {
              this.$message.success('订单已取消');
              this.fetchOrderList();
            } else {
              this.$message.error(response.msg || '取消订单失败');
            }
          })
          .catch(error => {
            console.error('取消订单出错:', error);
            this.$message.error('取消订单失败，请稍后重试');
          });
      }).catch(() => {
        // 用户取消操作
      });
    },
    handleDeleteOrder(orderId) {
      console.log('删除订单:', orderId);
      this.$confirm('确认删除该订单? 删除后无法恢复', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger'
      }).then(() => {
        deleteOrder(orderId)
          .then(response => {
            console.log('删除订单响应:', response);
            if (response.code === 1) {
              this.$message.success('订单已删除');
              this.fetchOrderList();
            } else {
              this.$message.error(response.msg || '删除订单失败');
            }
          })
          .catch(error => {
            console.error('删除订单出错:', error);
            this.$message.error('删除订单失败，请稍后重试');
          });
      }).catch(() => {
        // 用户取消操作
      });
    },
    viewOrderDetail(orderId) {
      console.log('查看订单详情:', orderId);
      this.$router.push({ name: 'OrderDetail', params: { id: orderId } });
    }
  }
};
</script>

<style lang="scss" scoped>
.order-list-container {
  padding: 20px;
  
  .filter-container {
    margin-bottom: 20px;
  }
  
  .order-list {
    .order-item {
      margin-bottom: 20px;
      border-radius: 4px;
      
      .order-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-bottom: 15px;
        border-bottom: 1px solid #f0f0f0;
        
        .order-no {
          font-size: 14px;
          color: #666;
          
          .label {
            color: #999;
          }
        }
      }
      
      .order-content {
        display: flex;
        justify-content: space-between;
        padding: 15px 0;
        
        .product-info {
          display: flex;
          align-items: center;
          
          .product-image {
            width: 80px;
            height: 80px;
            border-radius: 4px;
            overflow: hidden;
            margin-right: 15px;
          }
          
          .product-details {
            .product-name {
              font-size: 14px;
              margin-bottom: 8px;
              color: #333;
            }
            
            .product-price {
              font-size: 14px;
              color: #FF6B00;
              margin-bottom: 4px;
            }
            
            .product-quantity {
              font-size: 12px;
              color: #999;
            }
          }
        }
        
        .order-summary {
          text-align: right;
          
          .total-price {
            margin-bottom: 8px;
            
            .label {
              font-size: 14px;
              color: #999;
            }
            
            .price {
              font-size: 16px;
              font-weight: bold;
              color: #FF6B00;
            }
          }
          
          .create-time {
            font-size: 12px;
            color: #999;
          }
        }
      }
      
      .order-footer {
        padding-top: 15px;
        border-top: 1px solid #f0f0f0;
        text-align: right;
        
        .el-button {
          margin-left: 10px;
        }
      }
    }
  }
  
  .pagination-container {
    text-align: center;
    margin-top: 30px;
  }
}
</style> 