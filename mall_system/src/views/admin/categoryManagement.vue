<template>
  <div class="category-management">
    <!-- 统计信息卡片 -->
    <div class="statistics-section">
      <div class="statistics-card">
        <div class="card-value">{{ totalCategories }}</div>
        <div class="card-label">总分类数</div>
      </div>
    </div>

    <!-- 操作栏 -->
    <div class="action-bar">
      <div class="search-container">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索分类名称" 
          @keyup.enter="handleSearch"
          class="search-input"
        />
        <button class="search-btn" @click="handleSearch">
          🔍
        </button>
      </div>
      <div class="action-buttons">
        <button class="btn btn-primary" @click="openAddModal">
          ➕ 添加分类
        </button>
        <button class="btn btn-refresh" @click="refreshData">
          🔄 刷新
        </button>
      </div>
    </div>

    <!-- 分类列表 -->
    <div class="category-list-container">
      <table class="category-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>分类名称</th>
            <th>分类描述</th>
            <th>创建时间</th>
            <th>更新时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody v-if="!loading && categories.length > 0">
          <tr v-for="category in categories" :key="category.id">
            <td>{{ category.id }}</td>
            <td>{{ category.name }}</td>
            <td>{{ category.description || '无' }}</td>
            <td>{{ formatDate(category.createdAt) }}</td>
            <td>{{ formatDate(category.updatedAt) }}</td>
            <td class="action-cell">
              <button class="btn btn-edit" @click="openEditModal(category)">
                ✏️ 编辑
              </button>
              <button class="btn btn-delete" @click="confirmDelete(category)">
                🗑️ 删除
              </button>
            </td>
          </tr>
        </tbody>
        <tbody v-else-if="loading">
          <tr>
            <td colspan="6" class="loading-row">
              <div class="loading-spinner"></div>
              <div>加载中...</div>
            </td>
          </tr>
        </tbody>
        <tbody v-else>
          <tr>
            <td colspan="6" class="empty-data">暂无分类数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <button 
        :disabled="currentPage === 1" 
        @click="changePage(currentPage - 1)"
        class="page-btn"
      >
        上一页
      </button>
      
      <div class="page-info">
        <span>第 {{ currentPage }} 页 / 共 {{ totalPages }} 页</span>
      </div>
      
      <button 
        :disabled="currentPage === totalPages" 
        @click="changePage(currentPage + 1)"
        class="page-btn"
      >
        下一页
      </button>

      <div class="page-size-selector">
        <span>每页显示：</span>
        <select v-model="pageSize" @change="handlePageSizeChange">
          <option :value="5">5</option>
          <option :value="10">10</option>
          <option :value="20">20</option>
          <option :value="50">50</option>
        </select>
        <span>条</span>
        <span style="margin-left: 10px;">自定义：</span>
        <input 
          type="number" 
          v-model="customPageSize" 
          @change="handleCustomPageSize" 
          min="1" 
          max="100"
          class="custom-page-size"
        />
        <span>条</span>
      </div>
    </div>

    <!-- 添加/编辑分类弹窗 -->
    <div class="modal" v-if="showModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑分类' : '添加分类' }}</h3>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>分类名称</label>
            <input type="text" v-model="categoryForm.name" placeholder="请输入分类名称" />
          </div>
          <div class="form-group">
            <label>分类描述</label>
            <textarea v-model="categoryForm.description" placeholder="请输入分类描述"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeModal">取消</button>
          <button class="btn btn-primary" @click="saveCategory">保存</button>
        </div>
      </div>
    </div>

    <!-- 确认删除弹窗 -->
    <div class="modal" v-if="showDeleteModal">
      <div class="modal-content delete-confirm">
        <div class="modal-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showDeleteModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <p>确定要删除分类 <strong>{{ categoryToDelete?.name }}</strong> 吗？此操作不可恢复。</p>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showDeleteModal = false">取消</button>
          <button class="btn btn-danger" @click="deleteCategory">确认删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { 
  getCategoryListService, 
  getCategoryStatsService, 
  addCategoryService, 
  updateCategoryService, 
  deleteCategoryService,
  getAllCategoriesService
} from '@/api/category';
import { ElMessage } from 'element-plus';

export default {
  name: 'CategoryManagement',
  data() {
    return {
      // 分类数据
      categories: [],
      // 统计数据
      totalCategories: 0,
      // 加载状态
      loading: false,
      // 分页
      currentPage: 1,
      pageSize: 5,
      totalPages: 1,
      customPageSize: '5',
      // 搜索
      searchKeyword: '',
      // 模态框
      showModal: false,
      isEdit: false,
      categoryForm: {
        id: null,
        name: '',
        description: ''
      },
      // 删除确认
      showDeleteModal: false,
      categoryToDelete: null
    };
  },
  created() {
    this.fetchCategoryList();
    this.fetchCategoryStats();
  },
  methods: {
    // 获取分类列表
    async fetchCategoryList() {
      this.loading = true;
      try {
        const params = {
          page: this.currentPage,
          pageSize: this.pageSize,
          keyword: this.searchKeyword || undefined, // 如果为空字符串则发送undefined
          sortBy: 'id',
          sortOrder: 'asc'
        };
        
        const res = await getCategoryListService(params);
        
        // 支持不同的后端API响应结构
        let listData = [];
        let totalCount = 0;
        
        if (res.code === 1 || res.code === 200) { // 成功状态码
          if (res.data) {
            if (Array.isArray(res.data)) {
              // 如果data直接是数组
              listData = res.data;
              totalCount = res.data.length;
            } else if (res.data.list && Array.isArray(res.data.list)) {
              // 如果data是带分页信息的对象
              listData = res.data.list;
              totalCount = res.data.total || res.data.count || listData.length;
            } else if (res.data.records && Array.isArray(res.data.records)) {
              // 另一种常见的分页结构
              listData = res.data.records;
              totalCount = res.data.total || listData.length;
            }
          }
        } else {
          // 尝试从结果中提取数据
          if (Array.isArray(res)) {
            listData = res;
            totalCount = res.length;
          } else if (res.data && Array.isArray(res.data)) {
            listData = res.data;
            totalCount = res.total || res.count || listData.length;
          }
        }
        
        // 确保数据按ID排序
        this.categories = listData.sort((a, b) => a.id - b.id);
        this.totalPages = Math.ceil(totalCount / this.pageSize) || 1;
        
        // 如果当前页超出范围，则回到第一页
        if (this.currentPage > this.totalPages && this.totalPages > 0) {
          this.currentPage = 1;
          this.fetchCategoryList();
          return;
        }
      } catch (error) {
        console.error('获取分类列表失败:', error);
        ElMessage.error('获取分类列表失败：' + (error.message || '未知错误'));
      } finally {
        this.loading = false;
      }
    },
    
    // 获取分类统计数据
    async fetchCategoryStats() {
      try {
        const res = await getCategoryStatsService();
        
        if (res.code === 1 || res.code === 200) {
          if (res.data) {
            this.totalCategories = res.data.total || 0;
          }
        } else if (res.total !== undefined) {
          this.totalCategories = res.total;
        } else {
          // 如果没有获取到统计数据，可以用列表数量代替
          this.totalCategories = this.categories.length;
        }
      } catch (error) {
        console.error('获取分类统计数据失败:', error);
        // 使用列表长度作为备用
        this.totalCategories = this.categories.length;
      }
    },
    
    // 打开添加分类模态框
    openAddModal() {
      this.isEdit = false;
      this.categoryForm = {
        id: null,
        name: '',
        description: ''
      };
      this.showModal = true;
    },
    
    // 打开编辑分类模态框
    openEditModal(category) {
      this.isEdit = true;
      this.categoryForm = {
        id: category.id,
        name: category.name,
        description: category.description || ''
      };
      this.showModal = true;
    },
    
    // 关闭模态框
    closeModal() {
      this.showModal = false;
    },
    
    // 保存分类（添加或更新）
    async saveCategory() {
      if (!this.categoryForm.name.trim()) {
        ElMessage.warning('分类名称不能为空');
        return;
      }
      
      try {
        let response;
        
        if (this.isEdit) {
          response = await updateCategoryService(this.categoryForm);
        } else {
          response = await addCategoryService(this.categoryForm);
        }
        
        if (response.code === 1 || response.code === 200) {
          ElMessage.success(this.isEdit ? '分类更新成功' : '分类添加成功');
        } else {
          ElMessage.success(this.isEdit ? '分类更新成功' : '分类添加成功');
        }
        
        this.closeModal();
        this.fetchCategoryList();
        this.fetchCategoryStats();
      } catch (error) {
        console.error('保存分类失败:', error);
        ElMessage.error('操作失败: ' + (error.message || '未知错误'));
      }
    },
    
    // 确认删除分类
    confirmDelete(category) {
      this.categoryToDelete = category;
      this.showDeleteModal = true;
    },
    
    // 删除分类
    async deleteCategory() {
      if (!this.categoryToDelete) return;
      
      try {
        await deleteCategoryService(this.categoryToDelete.id);
        ElMessage.success('分类删除成功');
        this.showDeleteModal = false;
        this.fetchCategoryList();
        this.fetchCategoryStats();
      } catch (error) {
        console.error('删除分类失败:', error);
        ElMessage.error('删除失败: ' + (error.message || '未知错误'));
      }
    },
    
    // 搜索处理
    handleSearch() {
      this.currentPage = 1;
      this.fetchCategoryList();
    },
    
    // 刷新数据
    refreshData() {
      this.searchKeyword = '';
      this.currentPage = 1;
      this.fetchCategoryList();
      this.fetchCategoryStats();
    },
    
    // 切换页码
    changePage(page) {
      if (page < 1 || page > this.totalPages) return;
      this.currentPage = page;
      this.fetchCategoryList();
    },
    
    // 每页显示数量变化处理
    handlePageSizeChange() {
      this.currentPage = 1;
      this.customPageSize = this.pageSize.toString();
      this.fetchCategoryList();
    },
    
    // 处理自定义每页显示数量
    handleCustomPageSize() {
      const newSize = parseInt(this.customPageSize);
      if (!isNaN(newSize) && newSize > 0 && newSize <= 100) {
        this.pageSize = newSize;
        this.currentPage = 1;
        this.fetchCategoryList();
      } else {
        ElMessage.warning('请输入1-100之间的数字');
        this.customPageSize = this.pageSize.toString();
      }
    },
    
    // 格式化日期
    formatDate(dateString) {
      if (!dateString) return '无';
      try {
        const date = new Date(dateString);
        if (isNaN(date.getTime())) {
          return dateString;
        }
        
        // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
        const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000);
        
        return correctedDate.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        });
      } catch (error) {
        console.error('日期格式化错误:', error, dateString);
        return dateString;
      }
    }
  }
};
</script>

<style scoped>
.category-management {
  padding: 20px;
}

/* 统计区域样式 */
.statistics-section {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.statistics-card {
  flex: 1;
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #1890ff;
  margin-bottom: 5px;
}

.card-label {
  color: #666;
  font-size: 14px;
}

/* 操作栏样式 */
.action-bar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.search-container {
  display: flex;
  width: 300px;
}

.search-input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px 0 0 4px;
  font-size: 14px;
}

.search-btn {
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 0 4px 4px 0;
  padding: 0 12px;
  cursor: pointer;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.btn-primary {
  background-color: #1890ff;
  color: white;
}

.btn-refresh {
  background-color: #52c41a;
  color: white;
}

.btn-secondary {
  background-color: #f0f0f0;
  color: #666;
}

.btn-danger {
  background-color: #ff4d4f;
  color: white;
}

/* 表格样式 */
.category-list-container {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  margin-bottom: 20px;
}

.category-table {
  width: 100%;
  border-collapse: collapse;
}

.category-table th, 
.category-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #f0f0f0;
}

.category-table th {
  background-color: #fafafa;
  font-weight: 500;
}

.action-cell {
  display: flex;
  gap: 5px;
}

.btn-edit {
  background-color: #faad14;
  color: white;
  padding: 5px 8px;
}

.btn-delete {
  background-color: #ff4d4f;
  color: white;
  padding: 5px 8px;
}

.loading-row, .empty-data {
  text-align: center;
  padding: 30px !important;
  color: #999;
}

.loading-spinner {
  border: 3px solid #f3f3f3;
  border-top: 3px solid #1890ff;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  animation: spin 1s linear infinite;
  margin: 0 auto 10px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: white;
  border-radius: 8px;
  padding: 15px 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.page-btn {
  padding: 6px 12px;
  background-color: #f0f0f0;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 5px;
}

.page-size-selector select {
  padding: 5px;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  width: 70px;
}

.custom-page-size {
  width: 60px;
  padding: 5px;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  text-align: center;
}

/* 模态框样式 */
.modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  border-radius: 8px;
  width: 500px;
  max-width: 90%;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #999;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}

.form-group input, 
.form-group textarea {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
}

.form-group textarea {
  height: 100px;
  resize: vertical;
}

.delete-confirm {
  width: 400px;
}

.delete-confirm .modal-body {
  text-align: center;
}
</style>
