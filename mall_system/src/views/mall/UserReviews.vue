<template>
  <div class="reviews-container">
    <TopNavBar />
    
    <div class="reviews-content">
      <!-- 简洁天蓝色标题栏 -->
      <div class="reviews-header">
        <div class="header-left">
          <i class="el-icon-chat-line-round"></i>
          <h2 class="page-title">{{ isCreateMode ? '发表评价' : '我的评价' }}</h2>
        </div>
        <div class="header-right" v-if="!isCreateMode">
          <el-select 
            v-model="filterStatus" 
            placeholder="评价状态" 
            size="small"
            @change="handleFilterChange"
            class="filter-select"
            clearable
          >
            <el-option label="全部评价" value="" />
            <el-option label="待审核" value="0" />
            <el-option label="已通过" value="1" />
            <el-option label="已拒绝" value="2" />
          </el-select>
        </div>
      </div>
      
      <!-- 创建评价表单 -->
      <div v-if="isCreateMode" class="create-review-container">
        <div v-if="loading" class="loading-container">
          <el-skeleton :rows="5" animated />
        </div>
        
        <template v-else-if="!orderData.id">
          <el-alert
            title="无法获取订单信息"
            type="error"
            description="未找到相关订单或您无权访问该订单"
            show-icon
            :closable="false"
          />
          <div class="action-buttons">
            <el-button type="primary" @click="goToOrders">返回订单列表</el-button>
          </div>
        </template>
        
        <template v-else>
          <!-- 订单信息 -->
          <el-card class="order-info-card">
            <template #header>
              <div class="card-header">
                <span>订单信息</span>
              </div>
            </template>
            
            <div class="order-info">
              <div class="order-basic-info">
                <div class="order-no">订单号: <span>{{ orderData.orderNo }}</span></div>
                <div class="order-date">下单时间: {{ formatDate(orderData.createdAt) }}</div>
              </div>
              
              <!-- 商品信息 -->
              <div class="product-info">
                <div class="product-image">
                  <el-image 
                    :src="orderData.productImageUrl || require('@/assets/default-product.png')" 
                    :alt="orderData.productName"
                    fit="cover"
                  />
                </div>
                <div class="product-details">
                  <div class="product-name">{{ orderData.productName }}</div>
                  <div class="product-price">
                    <span class="price">¥{{ formatPrice(orderData.price) }}</span> × {{ orderData.quantity }}
                  </div>
                </div>
              </div>
            </div>
          </el-card>
          
          <!-- 评价表单 -->
          <el-card class="review-form-card">
            <template #header>
              <div class="card-header">
                <span>填写评价</span>
                <small class="form-tip">您的评价对我们很重要</small>
              </div>
            </template>
            
            <el-form 
              :model="reviewForm" 
              :rules="reviewRules" 
              ref="reviewFormRef" 
              label-position="top"
            >
              <el-form-item label="商品评分" prop="rating" class="rating-item">
                <el-rate 
                  v-model="reviewForm.rating" 
                  :colors="['#ff9900', '#ff9900', '#ff9900']"
                  show-score
                  :texts="['失望', '一般', '满意', '喜欢', '超赞']"
                  text-color="#ff9900"
                  score-template="{value}"
                />
              </el-form-item>
              
              <el-form-item label="评价内容" prop="content" class="content-item">
                <el-input 
                  v-model="reviewForm.content" 
                  type="textarea" 
                  :rows="4" 
                  placeholder="分享您对该商品的使用体验..."
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
            </el-form>
            
            <div class="action-buttons">
              <el-button type="primary" :loading="submitting" @click="handleSubmitReview">提交评价</el-button>
              <el-button @click="goToOrders">取消</el-button>
            </div>
          </el-card>
        </template>
      </div>
      
      <!-- 评价列表 -->
      <div v-else class="reviews-list" v-loading="loading">
        <!-- 空状态展示 -->
        <div v-if="!loading && reviews.length === 0" class="empty-reviews">
          <el-empty description="暂无评价数据" :image-size="150">
            <template #description>
              <p class="empty-text">您还没有发表任何评价</p>
            </template>
            <el-button type="primary" @click="goToOrders" class="go-orders-btn">
              去我的订单
            </el-button>
          </el-empty>
        </div>
        
        <!-- 行式评价列表 -->
        <div v-else>
          <el-card v-for="review in reviews" :key="review.id" class="review-row" shadow="hover">
            <!-- 商品信息 -->
            <div class="review-header">
              <div class="product-info" @click="viewProduct(review.productId)">
                <div class="product-details">
                  <div class="product-name">{{ review.productName }}</div>
                  <div class="review-date">评价时间: {{ formatDate(review.createdAt) }}</div>
                </div>
              </div>
              <div class="review-status">
                <el-tag :type="getStatusType(review.status)" size="small">
                  {{ getStatusText(review.status) }}
                </el-tag>
              </div>
            </div>
            
            <!-- 评价内容 -->
            <div class="review-body">
              <div class="rating-row">
                <span class="row-label">我的评分:</span>
                <el-rate 
                  v-model="review.rating" 
                  disabled 
                  show-score 
                  :colors="['#ff9900', '#ff9900', '#ff9900']"
                  text-color="#ff9900"
                ></el-rate>
              </div>
              
              <div class="content-row">
                <span class="row-label">评价内容:</span>
                <div class="review-content">{{ review.content || '暂无评价内容' }}</div>
              </div>
              
              <!-- 商家回复 -->
              <div v-if="review.reply" class="reply-row">
                <span class="row-label">商家回复:</span>
                <div class="reply-content">{{ review.reply }}</div>
              </div>
            </div>
            
            <!-- 操作按钮 -->
            <div class="review-footer">
              <el-button type="primary" size="small" @click="viewProduct(review.productId)" plain>
                查看商品
              </el-button>
              <el-button 
                v-if="review.orderId" 
                type="info" 
                size="small" 
                @click="viewOrder(review.orderId)" 
                plain
              >
                查看订单
              </el-button>
              <el-button 
                v-if="review.status === 0" 
                type="danger" 
                size="small" 
                @click="handleDeleteReview(review.id, review.productName)"
                plain
              >
                删除评价
              </el-button>
            </div>
          </el-card>
          
          <!-- 分页 -->
          <div class="pagination-container" v-if="total > pageSize">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="pageSize"
              :current-page="currentPage"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteConfirmVisible"
      title="确认删除评价"
      width="300px"
      :close-on-click-modal="false"
      center
    >
      <p class="confirm-text">确定要删除您对"{{ itemToDeleteName }}"的评价吗？</p>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deleteConfirmVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDelete" :loading="deleting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getUserReviews, deleteReview, submitReview as submitReviewAPI, checkUserProductOrderReview } from '@/api/mall/review';
import { getOrderDetail } from '@/api/mall/order';
import { useUserStore } from '@/stores/user';
import TopNavBar from '../../layout/TopNavBar.vue';

const route = useRoute();
const router = useRouter();
const userStore = useUserStore();
const loading = ref(false);
const submitting = ref(false);
const deleting = ref(false);
const reviews = ref([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);
const filterStatus = ref('');
const deleteConfirmVisible = ref(false);
const itemToDelete = ref(null);
const itemToDeleteName = ref('');
const reviewFormRef = ref(null);

// 检查是否是创建评价模式
const isCreateMode = computed(() => {
  return route.name === 'CreateReview' || route.query.orderId;
});

// 要评价的订单数据
const orderData = ref({});

// 评价表单数据
const reviewForm = reactive({
  userId: null,
  productId: null,
  orderId: null,
  rating: 5,
  content: ''
});

// 表单验证规则
const reviewRules = {
  rating: [
    { required: true, message: '请对商品进行评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请填写评价内容', trigger: 'blur' },
    { min: 5, max: 500, message: '评价内容长度在5到500个字符之间', trigger: 'blur' }
  ]
};

// 检查并恢复用户会话
const checkAndRestoreSession = async () => {
  if (!userStore.isAuthenticated) {
    const restored = await userStore.restoreSession();
    
    if (!restored) {
      ElMessage.warning('您需要登录才能查看评价');
      
      // 获取当前页面路径，用于登录后跳回
      const currentPath = window.location.pathname;
      router.push(`/login?redirect=${encodeURIComponent(currentPath)}`);
      return false;
    }
  }
  
  return true;
};

// 加载订单数据（用于创建评价）
const loadOrderData = async (orderId) => {
  if (!orderId) return;
  
  loading.value = true;
  try {
    const res = await getOrderDetail(orderId);
    
    if (res.code === 1 && res.data) {
      orderData.value = res.data;
      
      // 检查该订单是否已评价
      if (orderData.value.reviewed) {
        ElMessage.warning('该订单已评价，无需重复评价');
        // 跳转回订单列表
        router.push('/orders');
        return;
      }
      
      // 设置表单数据
      reviewForm.userId = userStore.getUserId;
      reviewForm.productId = orderData.value.productId;
      reviewForm.orderId = orderData.value.id;
    } else {
      ElMessage.error(res.msg || '获取订单信息失败');
    }
  } catch (error) {
    ElMessage.error('获取订单信息失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

// 获取评价列表
const loadReviews = async () => {
  if (!await checkAndRestoreSession()) return;
  
  const userId = userStore.getUserId;
  if (!userId) {
    ElMessage.warning('用户未登录或ID无效');
    router.push('/login');
    return;
  }
  
  loading.value = true;
  try {
    const params = {
      userId: userId,
      page: currentPage.value,
      limit: pageSize.value
    };
    
    // 如果有状态筛选
    if (filterStatus.value !== '') {
      params.status = filterStatus.value;
    }
    
    const res = await getUserReviews(params);
    
    if (res.code === 1 && res.data) {
      reviews.value = res.data.list || [];
      total.value = res.data.total || 0;
    } else {
      ElMessage.error(res.msg || '获取评价列表失败');
    }
  } catch (error) {
    ElMessage.error('获取评价列表失败，请稍后再试');
  } finally {
    loading.value = false;
  }
};

// 提交评价
const handleSubmitReview = async () => {
  if (!reviewFormRef.value) return;
  
  await reviewFormRef.value.validate(async (valid) => {
    if (!valid) {
      ElMessage.warning('请完善评价表单');
      return;
    }
    
    submitting.value = true;
    try {
      // 检查是否已评价过
      const checkRes = await checkUserProductOrderReview(
        reviewForm.userId,
        reviewForm.productId, 
        reviewForm.orderId
      );
      
      if (checkRes.code === 1 && checkRes.data === true) {
        ElMessage.warning('您已经评价过该商品，不能重复评价');
        submitting.value = false;
        return;
      }
      
      // 提交评价
      const res = await submitReviewAPI({
        ...reviewForm,
        status: 0 // 待审核
      });
      
      if (res.code === 1) {
        ElMessage.success('评价提交成功，等待审核');
        
        // 跳转回订单列表
        router.push('/orders');
      } else {
        ElMessage.error(res.msg || '提交评价失败');
      }
    } catch (error) {
      console.error('[评价] 提交评价失败:', error);
      ElMessage.error('提交评价失败，请稍后再试');
    } finally {
      submitting.value = false;
    }
  });
};

// 确认删除评价
const handleDeleteReview = (reviewId, productName) => {
  itemToDelete.value = reviewId;
  itemToDeleteName.value = productName || '该商品';
  deleteConfirmVisible.value = true;
};

// 执行删除
const confirmDelete = async () => {
  if (!itemToDelete.value) return;
  
  deleting.value = true;
  try {
    const res = await deleteReview(itemToDelete.value);
    if (res.code === 1) {
      ElMessage.success('评价已成功删除');
      
      // 更新本地数据而不是完全重新加载
      reviews.value = reviews.value.filter(item => item.id !== itemToDelete.value);
      total.value = Math.max(0, total.value - 1);
      
      // 如果当前页已经没有数据且不是第一页，则跳转到上一页
      if (reviews.value.length === 0 && currentPage.value > 1) {
        currentPage.value--;
        loadReviews();
      }
    } else {
      ElMessage.error(res.msg || '删除评价失败');
    }
  } catch (error) {
    console.error('[评价] 删除评价失败:', error);
    ElMessage.error('删除评价失败，请稍后再试');
  } finally {
    deleting.value = false;
    deleteConfirmVisible.value = false;
    itemToDelete.value = null;
    itemToDeleteName.value = '';
  }
};

// 查看商品
const viewProduct = (productId) => {
  if (!productId) return;
  router.push(`/mall/product/${productId}`);
};

// 查看订单
const viewOrder = (orderId) => {
  if (!orderId) return;
  router.push(`/orders/detail/${orderId}`);
};

// 前往订单页面
const goToOrders = () => {
  router.push('/orders');
};

// 处理页码变化
const handlePageChange = (page) => {
  currentPage.value = page;
  loadReviews();
};

// 处理筛选条件变化
const handleFilterChange = () => {
  currentPage.value = 1; // 重置为第1页
  loadReviews();
};

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  
  try {
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return dateString;
    
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  } catch (error) {
    return dateString;
  }
};

// 格式化价格
const formatPrice = (price) => {
  return Number(price || 0).toFixed(2);
};

// 获取状态类型
const getStatusType = (status) => {
  const statusMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  };
  return statusMap[status] || 'info';
};

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  };
  return statusMap[status] || '未知';
};

// 页面加载时处理逻辑
onMounted(async () => {
  if (!await checkAndRestoreSession()) return;
  
  // 判断是否是创建评价模式
  if (isCreateMode.value) {
    // 获取订单ID
    const orderId = route.query.orderId;
    
    if (!orderId) {
      ElMessage.error('缺少订单信息，无法提交评价');
      router.push('/orders');
      return;
    }
    
    // 加载订单数据
    await loadOrderData(orderId);
  } else {
    // 加载评价列表
    loadReviews();
  }
});
</script>

<style scoped>
.reviews-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f8f9fa;
  font-family: 'Microsoft YaHei', Arial, sans-serif;
}

.reviews-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 15px;
}

.reviews-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 20px;
  background: linear-gradient(to right, #30c3e0, #32d3cd);
  border-radius: 5px;
  margin-bottom: 20px;
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-title {
  font-size: 18px;
  font-weight: 500;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
}

.filter-select {
  width: 120px;
}

/* 创建评价部分 */
.create-review-container {
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.loading-container {
  padding: 20px;
}

.order-info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
}

.order-info {
  padding: 15px 0;
}

.order-basic-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 14px;
  color: #606266;
}

.order-no span {
  font-weight: 500;
  color: #303133;
}

.product-info {
  display: flex;
  align-items: center;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 5px;
}

.product-image {
  width: 80px;
  height: 80px;
  margin-right: 15px;
  border-radius: 4px;
  overflow: hidden;
}

.product-details {
  flex: 1;
}

.product-name {
  font-size: 16px;
  margin-bottom: 5px;
  font-weight: 500;
  color: #303133;
}

.product-price {
  font-size: 14px;
  color: #606266;
}

.price {
  color: #ff6700;
  font-weight: 500;
}

.review-form-card {
  margin-bottom: 20px;
}

.rating-item {
  margin-top: 10px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

/* 评价列表部分 */
.reviews-list {
  min-height: 400px;
}

.review-row {
  margin-bottom: 15px;
  border-radius: 5px;
  transition: all 0.2s;
}

.review-row:hover {
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.1);
}

/* 评价头部 - 商品信息 */
.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.product-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.product-details {
  margin-left: 0;
}

.product-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 5px;
}

.product-name:hover {
  color: #409EFF;
}

.review-date {
  font-size: 12px;
  color: #909399;
}

/* 评价内容 */
.review-body {
  padding: 0 10px 15px;
}

.rating-row,
.content-row,
.reply-row {
  display: flex;
  margin-bottom: 12px;
  align-items: flex-start;
}

.row-label {
  min-width: 80px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  margin-right: 10px;
}

.review-content {
  flex: 1;
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
}

.reply-content {
  flex: 1;
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
  border-left: 3px solid #409EFF;
}

/* 评价底部 - 操作按钮 */
.review-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

/* 空状态 */
.empty-reviews {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 0;
}

.empty-text {
  color: #666;
  margin: 15px 0;
}

.go-orders-btn {
  padding: 10px 25px;
}

/* 确认删除弹窗 */
.confirm-text {
  text-align: center;
  padding: 10px 0;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 15px;
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  margin-bottom: 30px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .review-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .review-status {
    margin-top: 10px;
  }
  
  .rating-row,
  .content-row,
  .reply-row {
    flex-direction: column;
  }
  
  .row-label {
    margin-bottom: 5px;
  }
  
  .review-footer {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .product-info {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .product-image {
    margin-bottom: 10px;
  }
  
  .action-buttons {
    flex-direction: column;
    width: 100%;
  }
}
</style> 