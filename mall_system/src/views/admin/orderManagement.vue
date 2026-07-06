<template>
  <div class="order-management">
    <div class="page-header">
      <h2>订单管理</h2>
      <span class="order-count">共 {{ total }} 个订单</span>
    </div>

    <!-- 搜索区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户账号">
          <el-input v-model="searchForm.userId" placeholder="请输入用户账号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 统计卡片 -->
    <div class="statistics-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="statistic-card">
            <div class="statistic-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="statistic-content">
              <div class="statistic-title">待付款</div>
              <div class="statistic-value">{{ pendingPayment }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="statistic-card">
            <div class="statistic-icon">
              <el-icon><Box /></el-icon>
            </div>
            <div class="statistic-content">
              <div class="statistic-title">待发货</div>
              <div class="statistic-value">{{ pendingShipment }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="statistic-card">
            <div class="statistic-icon">
              <el-icon><Van /></el-icon>
            </div>
            <div class="statistic-content">
              <div class="statistic-title">已发货</div>
              <div class="statistic-value">{{ shipped }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="statistic-card">
            <div class="statistic-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="statistic-content">
              <div class="statistic-title">已完成</div>
              <div class="statistic-value">{{ completed }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 订单表格 -->
    <div class="order-table-container">
      <el-table v-loading="loading" :data="orderList" stripe border style="width: 100%">
        <el-table-column prop="id" label="订单号" width="100" />
        <el-table-column label="商品信息" min-width="250">
          <template #default="scope">
            <div v-if="scope.row.productName">{{ scope.row.productName }}</div>
            <div v-else>--</div>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template #default="scope">
            ¥{{ scope.row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column label="收货信息" min-width="180">
          <template #default="scope">
            <div>{{ scope.row.recvAddress || '--' }}</div>
            <div>{{ scope.row.recvPhone || '--' }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 0" 
              size="small" 
              type="primary" 
              @click="handleShip(scope.row)">标记发货</el-button>
            <el-button size="small" type="info" @click="viewOrderDetail(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页组件 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="700px">
      <div v-loading="detailLoading">
        <div class="detail-section">
          <h3>基本信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单编号">{{ currentOrder.id || '--' }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">
              <el-tag :type="getStatusType(currentOrder.status)">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="客户">{{ currentOrder.userName || '未知用户' }}</el-descriptions-item>
            <el-descriptions-item label="订单金额">¥{{ currentOrder.totalPrice?.toFixed(2) || '0.00' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '无' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="detail-section">
          <h3>收货信息</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="收货地址">{{ currentOrder.fullAddress || currentOrder.recvAddress || '无' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ currentOrder.recvPhone || '无' }}</el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div class="detail-section">
          <h3>商品信息</h3>
          <el-table :data="[currentOrder]" border>
            <el-table-column prop="productId" label="商品ID" width="100" />
            <el-table-column label="商品名称">
              <template #default="scope">
                {{ scope.row.productName || '未知商品' }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column label="单价" width="120">
              <template #default="scope">
                ¥{{ (scope.row.price || 0).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <el-button 
            v-if="currentOrder.status === 1" 
            type="primary" 
            @click="handleShip(currentOrder)">标记发货</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getOrders, getOrderDetail, cancelOrder, deleteOrder, getOrdersAdmin, getOrderStatistics, updateOrderStatus } from '@/api/orders';
import { Clock, Box, Van, CircleCheck } from '@element-plus/icons-vue';

// 状态数据
const loading = ref(false);
const detailLoading = ref(false);
const orderList = ref([]);
const total = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);
const detailDialogVisible = ref(false);
const currentOrder = ref({});

// 搜索表单
const searchForm = reactive({
  orderNo: '',
  status: '',
  userId: ''
});

// 状态选项
const statusOptions = [
  { value: '0', label: '待付款' },
  { value: '1', label: '待发货' },
  { value: '2', label: '已发货' },
  { value: '3', label: '已完成' },
  { value: '4', label: '已取消' }
];

// 统计数据
const pendingPayment = ref(0);
const pendingShipment = ref(0);
const shipped = ref(0);
const completed = ref(0);

// 方法：获取订单列表
const fetchOrders = async () => {
  loading.value = true;
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      orderNo: searchForm.orderNo || undefined,
      status: searchForm.status || undefined,
      userId: searchForm.userId || undefined
    };
    
    const res = await getOrdersAdmin(params);
    if (res.code === 1) {
      orderList.value = res.data.list || [];
      total.value = res.data.total || 0;
      fetchStatistics();
    } else {
      ElMessage.error(res.msg || '获取订单列表失败');
    }
  } catch (error) {
    console.error('获取订单列表失败:', error);
    ElMessage.error('获取订单列表失败');
  } finally {
    loading.value = false;
  }
};

// 获取统计数据
const fetchStatistics = async () => {
  try {
    const res = await getOrderStatistics();
    if (res.code === 1) {
      pendingPayment.value = res.data.pendingPayment || 0;
      pendingShipment.value = res.data.pendingShipment || 0;
      shipped.value = res.data.shipped || 0;
      completed.value = res.data.completed || 0;
    }
  } catch (error) {
    console.error('获取订单统计失败:', error);
  }
};

// 方法：查看订单详情
const viewOrderDetail = async (order) => {
  detailDialogVisible.value = true;
  detailLoading.value = true;
  try {
    console.log('点击查看订单详情，订单ID:', order.id);
    console.log('订单原始数据:', order);
    
    // 先显示基本信息，避免等待
    currentOrder.value = { ...order };
    
    // 尝试获取详细信息
    try {
      const res = await getOrderDetail(order.id);
      
      if (res && res.code === 1 && res.data) {
        // 获取详细数据
        currentOrder.value = res.data;
      }
    } catch (error) {
      // 使用当前行数据作为备用
    }
  } catch (error) {
    // 处理异常
  } finally {
    detailLoading.value = false;
  }
};

// 方法：标记发货
const handleShip = (order) => {
  ElMessageBox.confirm(
    `确认将订单 ${order.id} 标记为已发货状态?`,
    '提示',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await updateOrderStatus(order.id, 2);
      if (res.code === 1) {
        ElMessage.success('订单已标记为发货');
        fetchOrders();
        if (detailDialogVisible.value) {
          viewOrderDetail(order); // 刷新详情
        }
      } else {
        ElMessage.error(res.msg || '操作失败');
      }
    } catch (error) {
      console.error('更新订单状态失败:', error);
      ElMessage.error('操作失败');
    }
  }).catch(() => {});
};

// 方法：搜索
const handleSearch = () => {
  currentPage.value = 1;
  fetchOrders();
};

// 方法：重置搜索
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = '';
  });
  currentPage.value = 1;
  fetchOrders();
};

// 方法：分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  fetchOrders();
};

// 方法：页码变化
const handleCurrentChange = (page) => {
  currentPage.value = page;
  fetchOrders();
};

// 方法：获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待付款',
    1: '待发货',
    2: '已发货',
    3: '已完成',
    4: '已取消'
  };
  return statusMap[status] || '未知状态';
};

// 方法：获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'info',
    2: 'primary',
    3: 'success',
    4: 'danger'
  };
  return typeMap[status] || 'info';
};

// 方法：格式化日期时间
const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '--';
  
  // 创建日期对象
  const date = new Date(dateTimeStr);
  
  // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
  const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000);
  
  // 使用本地化格式
  return correctedDate.toLocaleString();
};

// 初始化
onMounted(() => {
  fetchOrders();
});
</script>

<style scoped>
.order-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
}

.order-count {
  color: #666;
  font-size: 14px;
}

.search-area {
  margin-bottom: 20px;
  background: #f7f7f7;
  padding: 20px;
  border-radius: 5px;
}

.statistics-cards {
  margin-bottom: 20px;
}

.statistic-card {
  display: flex;
  align-items: center;
  padding: 10px;
}

.statistic-icon {
  width: 50px;
  height: 50px;
  margin-right: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f9ff;
  border-radius: 8px;
  font-size: 24px;
  color: #1989fa;
}

.statistic-content {
  flex: 1;
}

.statistic-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.statistic-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.order-table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h3 {
  margin-top: 0;
  margin-bottom: 10px;
  font-size: 16px;
  color: #333;
}
</style> 