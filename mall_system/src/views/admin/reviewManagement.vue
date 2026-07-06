<template>
  <div class="review-management">
    <h2>评价管理</h2>
    
    <!-- 数据统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon">📝</div>
        <div class="stat-info">
          <div class="stat-number">{{ stats.totalReviews }}</div>
          <div class="stat-title">总评价数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">⏳</div>
        <div class="stat-info">
          <div class="stat-number">{{ stats.pendingReviews }}</div>
          <div class="stat-title">待审核</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">✅</div>
        <div class="stat-info">
          <div class="stat-number">{{ stats.approvedReviews }}</div>
          <div class="stat-title">已通过</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">❌</div>
        <div class="stat-info">
          <div class="stat-number">{{ stats.rejectedReviews }}</div>
          <div class="stat-title">已拒绝</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">⭐</div>
        <div class="stat-info">
          <div class="stat-number">{{ stats.avgRating.toFixed(1) }}</div>
          <div class="stat-title">平均评分</div>
        </div>
      </div>
    </div>
    
    <!-- 搜索和过滤 -->
    <div class="review-filters">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="评价内容">
          <el-input v-model="searchForm.content" placeholder="搜索评价内容" clearable></el-input>
        </el-form-item>
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.productName" placeholder="商品名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="评分">
          <el-select v-model="searchForm.rating" placeholder="选择评分" clearable>
            <el-option v-for="i in 5" :key="i" :label="`${i}星`" :value="i"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="审核状态" clearable>
            <el-option label="待审核" :value="0"></el-option>
            <el-option label="已通过" :value="1"></el-option>
            <el-option label="已拒绝" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchReviews">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 批量操作 -->
    <div class="batch-actions" v-if="selectedReviews.length > 0">
      <span class="selected-count">已选择 {{ selectedReviews.length }} 项</span>
      <el-button type="success" @click="handleBatchApprove">批量通过</el-button>
      <el-button type="danger" @click="handleBatchReject">批量拒绝</el-button>
      <el-button type="warning" @click="handleBatchDelete">批量删除</el-button>
    </div>
    
    <!-- 评价列表 -->
    <el-table
      v-loading="loading"
      :data="reviewsList"
      style="width: 100%"
      @selection-change="handleSelectionChange"
      border
    >
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column label="商品信息" min-width="200">
        <template #default="scope">
          <div class="product-info">
            <div class="product-name">{{ scope.row.productName }}</div>
            <div class="product-id">商品ID: {{ scope.row.productId }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="用户信息" width="150">
        <template #default="scope">
          <div class="user-info">
            <div class="username">{{ scope.row.username }}</div>
            <div class="user-id">用户ID: {{ scope.row.userId }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="评分" width="100">
        <template #default="scope">
          <div class="rating-stars">
            <el-rate
              v-model="scope.row.rating"
              disabled
              show-score
              text-color="#ff9900"
            ></el-rate>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="评价内容" min-width="220">
        <template #default="scope">
          <div class="review-content">
            {{ scope.row.content || '无评价内容' }}
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="评价时间" width="160">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag 
            :type="getStatusType(scope.row.status)" 
            effect="plain"
          >
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <div class="action-buttons">
            <el-button 
              v-if="scope.row.status === 0" 
              type="success" 
              size="small" 
              @click="handleApprove(scope.row)"
            >
              通过
            </el-button>
            <el-button 
              v-if="scope.row.status === 0" 
              type="danger" 
              size="small" 
              @click="handleReject(scope.row)"
            >
              拒绝
            </el-button>
            <el-button 
              v-if="scope.row.status !== 0" 
              type="warning" 
              size="small" 
              @click="handleResetStatus(scope.row)"
            >
              重置
            </el-button>
            <el-button 
              type="primary" 
              size="small" 
              @click="showReviewDetail(scope.row)"
            >
              详情
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      >
      </el-pagination>
    </div>
    
    <!-- 评价详情对话框 -->
    <el-dialog
      title="评价详情"
      v-model="dialogVisible"
      width="600px"
    >
      <div v-if="currentReview" class="review-detail">
        <div class="detail-item">
          <span class="label">评价ID:</span>
          <span class="value">{{ currentReview.id }}</span>
        </div>
        <div class="detail-item">
          <span class="label">商品名称:</span>
          <span class="value">{{ currentReview.productName }}</span>
        </div>
        <div class="detail-item">
          <span class="label">商品ID:</span>
          <span class="value">{{ currentReview.productId }}</span>
        </div>
        <div class="detail-item">
          <span class="label">用户名:</span>
          <span class="value">{{ currentReview.username }}</span>
        </div>
        <div class="detail-item">
          <span class="label">用户ID:</span>
          <span class="value">{{ currentReview.userId }}</span>
        </div>
        <div class="detail-item">
          <span class="label">评分:</span>
          <span class="value">
            <el-rate
              v-model="currentReview.rating"
              disabled
              show-score
              text-color="#ff9900"
            ></el-rate>
          </span>
        </div>
        <div class="detail-item">
          <span class="label">状态:</span>
          <span class="value">
            <el-tag 
              :type="getStatusType(currentReview.status)" 
              effect="plain"
            >
              {{ getStatusText(currentReview.status) }}
            </el-tag>
          </span>
        </div>
        <div class="detail-item">
          <span class="label">评价时间:</span>
          <span class="value">{{ formatDate(currentReview.createdAt) }}</span>
        </div>
        <div class="detail-item full-width">
          <span class="label">评价内容:</span>
          <div class="review-content-box">
            {{ currentReview.content || '无评价内容' }}
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button 
            v-if="currentReview && currentReview.status === 0" 
            type="success" 
            @click="handleApprove(currentReview); dialogVisible = false"
          >
            通过
          </el-button>
          <el-button 
            v-if="currentReview && currentReview.status === 0" 
            type="danger" 
            @click="handleReject(currentReview); dialogVisible = false"
          >
            拒绝
          </el-button>
        </span>
      </template>
    </el-dialog>
    
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getAllReviews, 
  reviewApproval, 
  deleteReview, 
  batchReviewApproval, 
  batchDeleteReviews,
  getReviewStats
} from '../../api/review'

// 数据统计
const stats = reactive({
  totalReviews: 0,
  pendingReviews: 0,
  approvedReviews: 0,
  rejectedReviews: 0,
  avgRating: 0
})

// 搜索表单
const searchForm = reactive({
  content: '',
  productName: '',
  rating: '',
  status: ''
})

// 列表数据
const reviewsList = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const selectedReviews = ref([])
const dialogVisible = ref(false)
const currentReview = ref(null)

// 加载评价统计数据
const loadStats = async () => {
  try {
    const res = await getReviewStats()
    if (res.code === 1) {
      Object.assign(stats, res.data)
    } else {
      console.error('加载统计数据失败:', res.msg)
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载评价列表
const loadReviews = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      limit: pageSize.value,
      ...searchForm
    }
    
    const res = await getAllReviews(params)
    if (res.code === 1) {
      reviewsList.value = res.data.list || []
      total.value = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '获取评价列表失败')
    }
  } catch (error) {
    console.error('加载评价失败:', error)
    ElMessage.error('获取评价列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索评价
const searchReviews = () => {
  currentPage.value = 1
  loadReviews()
}

// 重置搜索
const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  currentPage.value = 1
  loadReviews()
}

// 处理选择变化
const handleSelectionChange = (selection) => {
  selectedReviews.value = selection
}

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  loadReviews()
}

// 处理页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadReviews()
}

// 显示评价详情
const showReviewDetail = (review) => {
  currentReview.value = review
  dialogVisible.value = true
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  
  // 创建日期对象
  const originalDate = new Date(date)
  
  // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
  const correctedDate = new Date(originalDate.getTime() - 8 * 60 * 60 * 1000)
  
  return correctedDate.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  const statusMap = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return statusMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '已通过',
    2: '已拒绝'
  }
  return statusMap[status] || '未知'
}

// 通过评价
const handleApprove = async (review) => {
  try {
    const res = await reviewApproval(review.id, 1)
    if (res.code === 1) {
      ElMessage.success('评价已通过')
      // 更新本地数据
      const index = reviewsList.value.findIndex(item => item.id === review.id)
      if (index !== -1) {
        reviewsList.value[index].status = 1
      }
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('通过评价失败:', error)
    ElMessage.error('操作失败')
  }
}

// 拒绝评价
const handleReject = async (review) => {
  try {
    const res = await reviewApproval(review.id, 2)
    if (res.code === 1) {
      ElMessage.success('评价已拒绝')
      // 更新本地数据
      const index = reviewsList.value.findIndex(item => item.id === review.id)
      if (index !== -1) {
        reviewsList.value[index].status = 2
      }
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('拒绝评价失败:', error)
    ElMessage.error('操作失败')
  }
}

// 重置评价状态
const handleResetStatus = async (review) => {
  try {
    const res = await reviewApproval(review.id, 0)
    if (res.code === 1) {
      ElMessage.success('评价状态已重置')
      // 更新本地数据
      const index = reviewsList.value.findIndex(item => item.id === review.id)
      if (index !== -1) {
        reviewsList.value[index].status = 0
      }
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('重置评价状态失败:', error)
    ElMessage.error('操作失败')
  }
}

// 删除评价
const handleDelete = async (review) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await deleteReview(review.id)
    if (res.code === 1) {
      ElMessage.success('评价已删除')
      // 更新本地数据
      reviewsList.value = reviewsList.value.filter(item => item.id !== review.id)
      total.value--
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评价失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量通过
const handleBatchApprove = async () => {
  if (selectedReviews.value.length === 0) {
    ElMessage.warning('请选择要操作的评价')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedReviews.value.length} 条评价吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const ids = selectedReviews.value.map(item => item.id)
    const res = await batchReviewApproval(ids, 1)
    
    if (res.code === 1) {
      ElMessage.success('批量操作成功')
      // 更新本地数据
      reviewsList.value.forEach(item => {
        if (ids.includes(item.id)) {
          item.status = 1
        }
      })
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '批量操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量通过失败:', error)
      ElMessage.error('批量操作失败')
    }
  }
}

// 批量拒绝
const handleBatchReject = async () => {
  if (selectedReviews.value.length === 0) {
    ElMessage.warning('请选择要操作的评价')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要拒绝选中的 ${selectedReviews.value.length} 条评价吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const ids = selectedReviews.value.map(item => item.id)
    const res = await batchReviewApproval(ids, 2)
    
    if (res.code === 1) {
      ElMessage.success('批量操作成功')
      // 更新本地数据
      reviewsList.value.forEach(item => {
        if (ids.includes(item.id)) {
          item.status = 2
        }
      })
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '批量操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量拒绝失败:', error)
      ElMessage.error('批量操作失败')
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedReviews.value.length === 0) {
    ElMessage.warning('请选择要删除的评价')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedReviews.value.length} 条评价吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const ids = selectedReviews.value.map(item => item.id)
    const res = await batchDeleteReviews(ids)
    
    if (res.code === 1) {
      ElMessage.success('批量删除成功')
      // 更新本地数据
      reviewsList.value = reviewsList.value.filter(item => !ids.includes(item.id))
      total.value -= ids.length
      loadStats() // 重新加载统计数据
    } else {
      ElMessage.error(res.msg || '批量删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 初始化
onMounted(() => {
  loadReviews()
  loadStats()
})
</script>

<style scoped>
.review-management {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  font-weight: 600;
}

.stat-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  flex: 1;
  background-color: #fff;
  border-radius: 8px;
  padding: 16px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
}

.stat-icon {
  font-size: 28px;
  margin-right: 16px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: 600;
  color: #409EFF;
  line-height: 1.2;
}

.stat-title {
  font-size: 14px;
  color: #606266;
  margin-top: 4px;
}

.review-filters {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.batch-actions {
  display: flex;
  align-items: center;
  background-color: #f5f7fa;
  padding: 10px 16px;
  border-radius: 4px;
  margin-bottom: 16px;
}

.selected-count {
  margin-right: 16px;
  color: #606266;
}

.el-table {
  margin-bottom: 20px;
}

.product-info, .user-info {
  display: flex;
  flex-direction: column;
}

.product-name, .username {
  font-weight: 500;
  margin-bottom: 4px;
}

.product-id, .user-id {
  font-size: 12px;
  color: #909399;
}

.review-content {
  max-height: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.review-detail .detail-item {
  margin-bottom: 16px;
  display: flex;
}

.review-detail .label {
  width: 100px;
  color: #606266;
  text-align: right;
  padding-right: 12px;
}

.review-detail .value {
  flex: 1;
  color: #303133;
}

.review-detail .full-width {
  flex-direction: column;
}

.review-detail .full-width .label {
  width: 100%;
  text-align: left;
  margin-bottom: 8px;
}

.review-content-box {
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  min-height: 80px;
  max-height: 200px;
  overflow-y: auto;
}
</style> 