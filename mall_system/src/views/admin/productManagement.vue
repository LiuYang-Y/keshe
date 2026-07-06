<!-- 商品管理页面 -->
<template>
  <div class="product-management">
    <!-- 统计信息卡片 -->
    <div class="stats-section">
      <div class="stat-card">
        <div class="stat-icon total-icon">📦</div>
        <div class="stat-info">
          <div class="stat-number">{{ productStats.total || 0 }}</div>
          <div class="stat-label">总商品数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon active-icon">✅</div>
        <div class="stat-info">
          <div class="stat-number">{{ productStats.activeCount || 0 }}</div>
          <div class="stat-label">在售商品</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon inactive-icon">❌</div>
        <div class="stat-info">
          <div class="stat-number">{{ productStats.inactiveCount || 0 }}</div>
          <div class="stat-label">已下架</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon sales-icon">🔥</div>
        <div class="stat-info">
          <div class="stat-number">{{ productStats.totalSales || 0 }}</div>
          <div class="stat-label">总销量</div>
        </div>
      </div>
    </div>

    <!-- 搜索和操作栏 -->
    <div class="action-bar">
      <div class="search-form">
        <div class="form-item">
          <label>商品名称</label>
          <input 
            type="text" 
            v-model="searchParams.name" 
            placeholder="请输入商品名称"
          />
        </div>
        
        <div class="form-item">
          <label>商品分类</label>
          <select v-model="searchParams.categoryId">
            <option value="">全部分类</option>
            <option v-for="category in categories" 
                    :key="category.id" 
                    :value="category.id">
              {{ category.name }}
            </option>
          </select>
        </div>
        
        <div class="form-item">
          <label>商品状态</label>
          <select v-model="searchParams.status">
            <option value="">全部</option>
            <option value="1">在售</option>
            <option value="0">已下架</option>
          </select>
        </div>
        
        <div class="form-buttons">
          <button class="btn-search" @click="handleSearch">
            <span class="icon-search">🔍</span> 查询
          </button>
          <button class="btn-reset" @click="handleReset">
            <span class="icon-reset">🔄</span> 重置
          </button>
          <button class="btn-refresh" @click="refreshAllData">
            <span class="icon-refresh">⟳</span> 刷新
          </button>
        </div>
      </div>
      
      <div class="action-buttons">
        <button class="btn-add" @click="openAddModal">
          <span class="icon-add">➕</span> 新增商品
        </button>
      </div>
    </div>

    <!-- 热销商品展示 -->
    <div class="hot-products" v-if="topSellingProducts.length > 0">
      <h3>🔥 热销商品</h3>
      <div class="hot-products-list">
        <div v-for="product in topSellingProducts" 
             :key="product.id" 
             class="hot-product-card">
          <img :src="getImageUrl(product.imageUrl)" :alt="product.name" class="product-image">
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-sales">销量: {{ product.salesCount }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 商品列表 -->
    <div class="product-list-container">
      <table class="product-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>商品图片</th>
            <th>商品名称</th>
            <th>价格</th>
            <th>库存</th>
            <th>销量</th>
            <th>分类</th>
            <th>状态</th>
            <th>更新时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody v-if="!loading && products.length > 0">
          <tr v-for="product in products" :key="product.id">
            <td>{{ product.id }}</td>
            <td>
              <img :src="getImageUrl(product.imageUrl)" 
                   :alt="product.name" 
                   class="product-thumbnail">
            </td>
            <td>{{ product.name }}</td>
            <td>¥{{ product.price }}</td>
            <td>{{ product.stock }}</td>
            <td>{{ product.salesCount }}</td>
            <td>{{ getCategoryName(product.categoryId) }}</td>
            <td>
              <span :class="['status-tag', product.status === 1 ? 'status-active' : 'status-inactive']">
                {{ product.status === 1 ? '在售' : '已下架' }}
              </span>
            </td>
            <td>{{ formatDate(product.updatedAt || product.createdAt) }}</td>
            <td class="action-cell">
              <button class="btn btn-edit" @click="openEditModal(product)">
                <i class="fas fa-edit"></i> 编辑
              </button>
              <button class="btn btn-status" 
                      @click="toggleProductStatus(product)"
                      :class="product.status === 1 ? 'btn-disable' : 'btn-enable'">
                {{ product.status === 1 ? '下架' : '上架' }}
              </button>
              <button class="btn btn-delete" @click="confirmDelete(product)">
                <i class="fas fa-trash"></i> 删除
              </button>
            </td>
          </tr>
        </tbody>
        <tbody v-else-if="loading">
          <tr>
            <td colspan="10" class="loading-row">
              <div class="loading-spinner"></div>
              <div>加载中...</div>
            </td>
          </tr>
        </tbody>
        <tbody v-else>
          <tr>
            <td colspan="10" class="empty-data">暂无商品数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页器 -->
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

    <!-- 添加/编辑商品模态框 -->
    <div class="modal" v-if="showModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑商品' : '新增商品' }}</h3>
          <button class="close-btn" @click="closeModal">×</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="handleSubmit" class="product-form">
            <div class="form-group">
              <label><span class="required-mark">*</span> 商品名称</label>
              <input type="text" v-model="productForm.name" required placeholder="请输入商品名称">
            </div>
            
            <div class="form-group">
              <label>商品描述</label>
              <div class="rich-text-editor">
                <div class="editor-toolbar">
                  <button type="button" class="toolbar-btn">H1</button>
                  <button type="button" class="toolbar-btn">B</button>
                  <button type="button" class="toolbar-btn">U</button>
                  <button type="button" class="toolbar-btn">I</button>
                  <span class="toolbar-divider">...</span>
                  <button type="button" class="toolbar-btn">A</button>
                  <button type="button" class="toolbar-btn">默认字体</button>
                  <button type="button" class="toolbar-btn">从左到右</button>
                  <button type="button" class="toolbar-btn">列表</button>
                  <button type="button" class="toolbar-btn">编辑</button>
                  <button type="button" class="toolbar-btn">垂直排列</button>
                  <button type="button" class="toolbar-btn image-btn" @click="openDescriptionImageUpload">
                    <i class="fas fa-image"></i> 插入图片
                  </button>
                  <input 
                    type="file" 
                    ref="descriptionImageInput"
                    @change="handleDescriptionImageUpload" 
                    accept="image/*"
                    class="hidden-input"
                  >
                </div>
                <div class="description-preview">
                  <div class="description-content" v-html="productForm.description"></div>
                  <div class="description-images" v-if="descriptionImages.length > 0">
                    <h4>已插入图片：</h4>
                    <div class="image-list">
                      <div v-for="(image, index) in descriptionImages" :key="index" class="inserted-image">
                        <img :src="image.url" alt="描述图片" />
                        <div class="image-actions">
                          <button 
                            type="button" 
                            class="image-action-btn insert-again" 
                            @click="insertImageAgain(image.url)"
                            title="再次插入此图片"
                          >
                            <i class="fas fa-plus"></i>
                          </button>
                          <button 
                            type="button" 
                            class="image-action-btn delete-image" 
                            @click="removeDescriptionImage(index)"
                            title="从列表中移除"
                          >
                            <i class="fas fa-trash"></i>
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                  <textarea 
                    v-model="productForm.description" 
                    rows="6" 
                    placeholder="请输入商品描述或上传图片"
                    class="description-textarea"
                  ></textarea>
                </div>
              </div>
            </div>
            
            <div class="form-row">
              <div class="form-group half-width">
                <label><span class="required-mark">*</span> 商品价格</label>
                <div class="price-input">
                  <span class="input-prefix">-</span>
                  <input type="number" v-model="productForm.price" step="0.01" required>
                  <span class="input-suffix">+</span>
                </div>
              </div>
              
              <div class="form-group half-width">
                <label><span class="required-mark">*</span> 商品库存</label>
                <div class="stock-input">
                  <span class="input-prefix">-</span>
                  <input type="number" v-model="productForm.stock" required>
                  <span class="input-suffix">+</span>
                </div>
              </div>
            </div>
            
            <div class="form-group">
              <label><span class="required-mark">*</span> 商品分类</label>
              <select v-model="productForm.categoryId" required>
                <option value="">请选择分类</option>
                <option v-for="category in categories" 
                        :key="category.id" 
                        :value="category.id">
                  {{ category.name }}
                </option>
              </select>
            </div>
            
            <div class="form-group">
              <label>商品图片</label>
              <div class="image-upload-container">
                <input type="file" @change="handleImageUpload" accept="image/*" id="productImage" class="file-input">
                <label for="productImage" class="upload-button">
                  <img 
                    v-if="productForm.imageUrl" 
                    :src="getImageUrl(productForm.imageUrl)" 
                    class="preview-image" 
                    alt="商品图片预览">
                  <div v-else class="upload-placeholder">
                    点击上传图片
                  </div>
                </label>
              </div>
            </div>
            
            <div class="form-group">
              <label>图文详情</label>
              <div class="image-detail-section">
                <div class="image-detail-placeholder">
                  <div v-if="!productForm.detailImage" class="upload-placeholder">
                    点击上传图文详情图片
                  </div>
                  <img 
                    v-else
                    :src="getImageUrl(productForm.detailImage)" 
                    alt="商品详情图" 
                    class="detail-image">
                </div>
                <input 
                  type="file" 
                  @change="handleDetailImageUpload" 
                  accept="image/*" 
                  id="detailImage" 
                  class="file-input">
                <label for="detailImage" class="detail-upload-btn">
                  更换图文详情图片
                </label>
              </div>
            </div>
            
            <div class="form-buttons">
              <button type="button" class="btn-cancel" @click="closeModal">取消</button>
              <button type="submit" class="btn-submit">
                {{ isEdit ? '确定' : '确定' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 删除确认模态框 -->
    <div class="modal" v-if="showDeleteModal">
      <div class="modal-content">
        <div class="modal-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showDeleteModal = false">×</button>
        </div>
        <div class="modal-body">
          <p>确定要删除商品"{{ productToDelete?.name }}"吗？此操作不可恢复。</p>
          <div class="form-buttons">
            <button class="btn-submit" @click="deleteProduct">确认删除</button>
            <button class="btn-cancel" @click="showDeleteModal = false">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { 
  getProductListService, 
  getProductStatsService, 
  addProductService, 
  updateProductService, 
  deleteProductService,
  updateProductStatusService,
  uploadProductImageService,
  uploadDescriptionImageService,
  confirmUploadService,
  cancelUploadService,
  getTopSellingProductsService,
  getProductDetailService
} from '@/api/productManager'
import { getAllCategoriesService } from '@/api/category'
import { ref, reactive, onMounted } from 'vue'
import { showSuccess, showError, showConfirm } from '@/utils/message'

export default {
  name: 'ProductManagement',
  
  data() {
    return {
      // 商品列表数据
      products: [],
      // 热销商品数据
      topSellingProducts: [],
      // 分类列表
      categories: [],
      // 统计数据
      productStats: {
        total: 0,
        activeCount: 0,
        inactiveCount: 0,
        totalSales: 0
      },
      // 加载状态
      loading: false,
      // 分页
      currentPage: 1,
      pageSize: 5,
      totalPages: 1,
      customPageSize: '5',
      // 搜索参数
      searchParams: {
        name: '',
        categoryId: '',
        status: ''
      },
      // 商品表单
      productForm: {
        id: null,
        name: '',
        description: '',
        price: '',
        stock: 0,
        categoryId: '',
        imageUrl: '',
        detailImage: '',
        status: 1
      },
      // 图片上传
      imageFile: null,
      // 模态框控制
      showModal: false,
      showDeleteModal: false,
      isEdit: false,
      productToDelete: null,
      // 添加临时文件名字段
      tempFileName: '',
      // 原始图片URL
      originalImageUrl: '',
      descriptionImages: [],
      descriptionImageUploading: false
    }
  },

  created() {
    this.fetchProductList()
    this.fetchProductStats()
    this.fetchCategories()
    this.fetchTopSellingProducts()
  },

  methods: {
    // 获取商品列表
    async fetchProductList(skipLoading = false) {
      if (!skipLoading) {
        this.loading = true
      }
      try {
        const params = {
          page: this.currentPage,
          pageSize: this.pageSize,
          sortBy: 'id',
          sortOrder: 'asc',
          ...this.searchParams
        }
        const res = await getProductListService(params)
        
        if (res.code === 1) {
          console.log('后端返回的商品数据:', res.data.list)
          // 打印第一个商品的完整数据结构
          if (res.data.list.length > 0) {
            console.log('第一个商品的详细数据:', JSON.stringify(res.data.list[0], null, 2))
          }
          this.products = res.data.list.sort((a, b) => a.id - b.id)
          this.totalPages = Math.ceil(res.data.total / this.pageSize)
        } else {
          showError(res.msg || '获取商品列表失败')
        }
      } catch (error) {
        console.error('获取商品列表失败:', error)
        showError('获取商品列表失败')
      } finally {
        if (!skipLoading) {
          this.loading = false
        }
      }
    },

    // 获取商品统计数据
    async fetchProductStats() {
      try {
        const res = await getProductStatsService()
        if (res.code === 1) {
          this.productStats = res.data
        }
      } catch (error) {
        console.error('获取商品统计数据失败:', error)
      }
    },

    // 获取分类列表
    async fetchCategories() {
      try {
        const res = await getAllCategoriesService()
        if (res.code === 1) {
          this.categories = res.data
        }
      } catch (error) {
        console.error('获取分类列表失败:', error)
      }
    },

    // 获取热销商品
    async fetchTopSellingProducts() {
      try {
        const res = await getTopSellingProductsService(5)
        if (res.code === 1) {
          this.topSellingProducts = res.data
        }
      } catch (error) {
        console.error('获取热销商品失败:', error)
      }
    },

    // 搜索处理
    handleSearch() {
      this.currentPage = 1
      this.fetchProductList()
    },

    // 重置搜索
    handleReset() {
      this.searchParams = {
        name: '',
        categoryId: '',
        status: ''
      }
      this.handleSearch()
    },

    // 切换商品状态
    async toggleProductStatus(product) {
      try {
        const newStatus = product.status === 1 ? 0 : 1
        const res = await updateProductStatusService(product.id, newStatus)
        
        if (res.code === 1) {
          showSuccess(`商品${newStatus === 1 ? '上架' : '下架'}成功`)
          // 刷新整个页面
          this.refreshAllData()
        } else {
          showError(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('更新商品状态失败:', error)
        showError('操作失败')
      }
    },

    // 确认删除
    confirmDelete(product) {
      this.productToDelete = product
      this.showDeleteModal = true
    },

    // 删除商品
    async deleteProduct() {
      if (!this.productToDelete) return
      
      try {
        const res = await deleteProductService(this.productToDelete.id)
        
        if (res.code === 1) {
          showSuccess('商品删除成功')
          this.showDeleteModal = false
          // 刷新整个页面
          this.refreshAllData()
        } else {
          showError(res.msg || '删除失败')
        }
      } catch (error) {
        console.error('删除商品失败:', error)
        showError('删除失败')
      }
    },

    // 处理图片上传
    async handleImageUpload(event) {
      const file = event.target.files[0]
      if (!file) return
      
      // 验证文件类型
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
      if (!allowedTypes.includes(file.type)) {
        showError('请上传jpg、jpeg、png或gif格式的图片')
        return
      }
      
      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        showError('图片大小不能超过5MB')
        return
      }
      
      try {
        const res = await uploadProductImageService(file)
        if (res.code === 1) {
          this.tempFileName = res.data // 保存临时文件名
          // 修改预览图片的URL，使用temp路径
          this.productForm.imageUrl = `/temp/${res.data}`
          this.imageFile = file
          showSuccess('图片上传成功')
        } else {
          showError(res.msg || '图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        showError('图片上传失败')
      }
    },

    // 处理详情图片上传
    async handleDetailImageUpload(event) {
      const file = event.target.files[0]
      if (!file) return
      
      // 验证文件类型
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
      if (!allowedTypes.includes(file.type)) {
        showError('请上传jpg、jpeg、png或gif格式的图片')
        return
      }
      
      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        showError('图片大小不能超过5MB')
        return
      }
      
      try {
        // 使用导入的uploadDescriptionImageService函数
        const res = await uploadDescriptionImageService(file)
        if (res.code === 1) {
          // 使用完整路径
          this.productForm.detailImage = res.data
          showSuccess('详情图片上传成功')
        } else {
          showError(res.msg || '详情图片上传失败')
        }
      } catch (error) {
        console.error('详情图片上传失败:', error)
        showError('详情图片上传失败')
      }
    },

    // 获取分类名称
    getCategoryName(categoryId) {
      const category = this.categories.find(c => c.id === categoryId)
      return category ? category.name : '-'
    },

    // 格式化日期
    formatDate(dateArray) {
      if (!dateArray) return '-'
      try {
        // 处理数组格式的时间 [year, month, day, hour, minute, second]
        if (Array.isArray(dateArray)) {
          const [year, month, day, hour, minute, second] = dateArray
          // 注意：JavaScript中月份是0-11，所以month不需要-1
          const date = new Date(year, month - 1, day, hour, minute, second)
          
          // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
          const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000);
          
          return correctedDate.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit',
            hour12: false
          })
        }
        
        // 处理字符串格式的时间，如："2025-05-07 22:58:54"
        if (typeof dateArray === 'string' && dateArray.match(/^\d{4}-\d{2}-\d{2}( \d{2}:\d{2}:\d{2})?$/)) {
          const date = new Date(dateArray.replace(' ', 'T'))
          
          // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
          const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000);
          
          return correctedDate.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit',
            hour12: false
          })
        }
        
        // 如果不是支持的格式，返回原始值
        console.warn('非预期的日期格式:', dateArray)
        return '-'
      } catch (error) {
        console.error('日期格式化错误:', error, dateArray)
        return '-'
      }
    },

    // 分页相关方法
    changePage(page) {
      if (page < 1 || page > this.totalPages) return
      this.currentPage = page
      this.fetchProductList()
    },

    handlePageSizeChange() {
      this.currentPage = 1
      this.customPageSize = this.pageSize.toString()
      this.fetchProductList()
    },

    handleCustomPageSize() {
      const newSize = parseInt(this.customPageSize)
      if (!isNaN(newSize) && newSize > 0 && newSize <= 100) {
        this.pageSize = newSize
        this.currentPage = 1
        this.fetchProductList()
      } else {
        showError('请输入1-100之间的数字')
        this.customPageSize = this.pageSize.toString()
      }
    },

    // 打开添加模态框
    openAddModal() {
      this.isEdit = false
      this.productForm = {
        id: null,
        name: '',
        description: '',
        price: '',
        stock: 0,
        categoryId: '',
        imageUrl: '',
        detailImage: '',
        status: 1
      }
      this.descriptionImages = [] // 重置描述图片列表
      this.showModal = true
    },

    // 打开编辑模态框
    async openEditModal(product) {
      this.isEdit = true
      try {
        // 获取最新的商品详情
        const res = await getProductDetailService(product.id)
        if (res.code === 1) {
          console.log('编辑时获取的商品详情:', JSON.stringify(res.data, null, 2))
          this.productForm = { ...res.data }
          // 保存原始图片URL，用于后续删除
          if (this.productForm.imageUrl) {
            this.originalImageUrl = this.productForm.imageUrl
          }
          
          // 重置描述图片列表
          this.descriptionImages = []
          
          // 解析描述中的图片并添加到列表
          this.extractImagesFromDescription()
        } else {
          showError(res.msg || '获取商品详情失败')
          return
        }
        this.showModal = true
      } catch (error) {
        console.error('获取商品详情失败:', error)
        showError('获取商品详情失败')
      }
    },

    // 关闭模态框
    async closeModal() {
      // 如果有临时文件，需要删除
      if (this.tempFileName) {
        try {
          await cancelUploadService(this.tempFileName)
        } catch (error) {
          console.error('删除临时文件失败:', error)
        }
      }

      this.showModal = false
      this.productForm = {
        id: null,
        name: '',
        description: '',
        price: '',
        stock: 0,
        categoryId: '',
        imageUrl: '',
        detailImage: '',
        status: 1
      }
      this.tempFileName = '' // 清除临时文件名
      this.originalImageUrl = '' // 清除原始图片URL
      this.descriptionImages = [] // 清除描述图片列表
    },

    // 从描述中提取图片
    extractImagesFromDescription() {
      if (!this.productForm.description) return
      
      // 使用正则表达式提取所有图片URL
      const imgRegex = /<img[^>]+src="([^">]+)"/g
      let match
      const images = []
      
      while ((match = imgRegex.exec(this.productForm.description)) !== null) {
        const url = match[1]
        // 提取文件名
        const filenameMatch = url.match(/\/([^\/]+)$/)
        const filename = filenameMatch ? filenameMatch[1] : ''
        
        images.push({
          url: url,
          filename: filename
        })
      }
      
      this.descriptionImages = images
    },

    // 提交表单
    async handleSubmit() {
      try {
        // 验证分类是否选择
        if (!this.productForm.categoryId) {
          showError('请选择商品分类')
          return
        }

        // 验证分类是否存在
        const categoryExists = this.categories.some(c => c.id === this.productForm.categoryId)
        if (!categoryExists) {
          showError('选择的分类不存在')
          return
        }

        // 如果有临时文件，先确认上传
        if (this.tempFileName) {
          const uploadRes = await confirmUploadService(this.tempFileName, this.originalImageUrl)
          if (uploadRes.code === 1) {
            // 更新为正式的URL，使用相对路径
            this.productForm.imageUrl = `/productpic/${this.tempFileName}`
          } else {
            showError('图片处理失败')
            return
          }
        }

        const service = this.isEdit ? updateProductService : addProductService
        const res = await service(this.productForm)
        
        if (res.code === 1) {
          showSuccess(this.isEdit ? '商品更新成功' : '商品添加成功')
          this.tempFileName = '' // 清除临时文件名
          this.originalImageUrl = '' // 清除原始图片URL
          this.closeModal()
          // 刷新整个页面
          this.refreshAllData()
        } else {
          showError(res.msg || '操作失败')
        }
      } catch (error) {
        console.error('操作失败:', error)
        showError('操作失败')
      }
    },

    // 获取完整的图片URL
    getImageUrl(url) {
      if (!url) return '';
      // 如果已经是完整URL，直接返回
      if (url.startsWith('http')) return url;
      
      // 根据URL路径选择不同的处理方式
      const baseUrl = 'http://localhost:8080';
      
      // 如果url本身就是完整路径（由后端返回）
      if (url.startsWith('/')) {
        return `${baseUrl}${url}`;
      }
      
      // 否则构建路径
      return `${baseUrl}/${url}`;
    },

    // 刷新所有数据
    async refreshAllData() {
      this.loading = true
      try {
        // 并行获取所有数据以提高加载速度
        await Promise.all([
          this.fetchProductList(true),
          this.fetchProductStats(),
          this.fetchTopSellingProducts()
        ])
        showSuccess('数据刷新成功')
      } catch (error) {
        console.error('刷新数据失败:', error)
        showError('数据刷新失败')
      } finally {
        this.loading = false
      }
    },

    // 打开描述图片上传模态框
    openDescriptionImageUpload() {
      // 创建一个新的input元素来触发文件选择
      const input = document.createElement('input')
      input.type = 'file'
      input.accept = 'image/*'
      input.onchange = (e) => {
        const file = e.target.files[0]
        if (file) {
          // 直接传递文件，不需要第二个参数
          this.handleDescriptionImageUpload(file)
        }
      }
      input.click()
    },

    // 处理描述图片上传
    async handleDescriptionImageUpload(file, insertImage) {
      if (!file) return;
      
      this.descriptionImageUploading = true;
      
      try {
        console.log('开始上传描述图片...');
        // 修复API调用方式，直接使用导入的函数
        const res = await uploadDescriptionImageService(file);
        console.log('描述图片上传响应:', res);
        
        if (res.code === 1) {
          // 构建图片URL - 使用后端返回的完整路径
          const imageUrl = this.getImageUrl(res.data);
          console.log('生成的图片URL:', imageUrl);
          
          // 添加到描述图片列表
          this.descriptionImages.push({
            url: imageUrl,
            filename: res.data
          });
          
          // 插入图片标签到描述内容
          const imageTag = `<img src="${imageUrl}" alt="商品描述图片" style="max-width:100%;">`;
          this.productForm.description = this.productForm.description 
            ? this.productForm.description + '<br>' + imageTag 
            : imageTag;
            
          showSuccess('图片已插入到商品描述中');
        } else {
          showError(res.msg || '图片上传失败');
        }
      } catch (error) {
        console.error('描述图片上传失败:', error);
        showError('图片上传失败: ' + (error.message || '未知错误'));
      } finally {
        this.descriptionImageUploading = false;
      }
    },

    // 插入图片再次
    insertImageAgain(url) {
      // 在光标位置或末尾插入图片
      const imageTag = `<img src="${url}" alt="商品描述图片" style="max-width:100%;">`
      
      // 将图片标签添加到原有的描述中，而非替换
      this.productForm.description = this.productForm.description
        ? this.productForm.description + '<br>' + imageTag
        : imageTag
        
      showSuccess('图片已插入到商品描述中')
    },

    // 移除描述图片
    removeDescriptionImage(index) {
      // 从已上传的描述图片列表中移除
      this.descriptionImages.splice(index, 1)
      showSuccess('图片已从描述中移除')
    }
  }
}
</script>

<style scoped>
.product-management {
  padding: 20px;
}

/* 统计区域样式 */
.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 15px;
}

.total-icon {
  background-color: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.active-icon {
  background-color: rgba(72, 187, 120, 0.1);
  color: #48bb78;
}

.inactive-icon {
  background-color: rgba(229, 62, 62, 0.1);
  color: #e53e3e;
}

.sales-icon {
  background-color: rgba(246, 173, 85, 0.1);
  color: #f6ad55;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #718096;
}

/* 热销商品区域 */
.hot-products {
  margin-bottom: 20px;
  /* background-color: white; */
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.hot-products h3 {
  margin-top: 0;
  margin-bottom: 15px;
  font-size: 18px;
  color: #2d3748;
  display: flex;
  align-items: center;
  gap: 8px;
}

.hot-products-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 15px;
}

.hot-product-card {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.hot-product-card:hover {
  transform: translateY(-5px);
}

.hot-product-card .product-image {
  width: 100%;
  height: 100px;
  object-fit: cover;
}

.hot-product-card .product-info {
  padding: 10px;
}

.hot-product-card .product-name {
  font-weight: 500;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.hot-product-card .product-sales {
  font-size: 12px;
  color: #718096;
}

/* 操作栏样式 */
.action-bar {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: flex-end;
  flex: 1;
}

.form-item {
  display: flex;
  flex-direction: column;
  min-width: 180px;
}

.form-item label {
  font-size: 14px;
  margin-bottom: 8px;
  color: #4a5568;
}

.form-item input,
.form-item select {
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  font-size: 14px;
}

.form-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 30px;
}

.action-buttons {
  display: flex;
  align-items: flex-end;
  margin-left: 20px;
}

/* 商品列表样式 */
.product-list-container {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow-x: auto;
}

.product-table {
  width: 100%;
  border-collapse: collapse;
}

.product-table th,
.product-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #e2e8f0;
}

.product-table th {
  background-color: #f8fafc;
  font-weight: 500;
  color: #4a5568;
}

.product-thumbnail {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
}

.status-tag {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-active {
  background-color: #c6f6d5;
  color: #22543d;
}

.status-inactive {
  background-color: #fed7d7;
  color: #822727;
}

.action-cell {
  display: flex;
  gap: 5px;
}

.btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.btn-edit {
  background-color: #4299e1;
  color: white;
}

.btn-status {
  background-color: #48bb78;
  color: white;
}

.btn-delete {
  background-color: #f56565;
  color: white;
}

.btn-enable {
  background-color: #48bb78;
}

.btn-disable {
  background-color: #e53e3e;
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

/* 响应式调整 */
@media (max-width: 768px) {
  .stats-section {
    grid-template-columns: 1fr;
  }
  
  .search-form {
    flex-direction: column;
    align-items: stretch;
  }
  
  .form-item {
    width: 100%;
  }
  
  .form-buttons,
  .action-buttons {
    width: 100%;
    margin-top: 15px;
    justify-content: space-between;
  }
  
  .action-buttons {
    margin-left: 0;
  }
  
  .pagination {
    flex-wrap: wrap;
    gap: 10px;
  }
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
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  padding: 20px;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  color: #2d3748;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #718096;
}

.modal-body {
  padding: 20px;
}

.product-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.form-group label {
  font-weight: 500;
  color: #4a5568;
}

.form-group .required {
  color: #e53e3e;
  margin-left: 4px;
}

.form-tip {
  font-size: 12px;
  color: #718096;
  margin-top: 4px;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  font-size: 14px;
}

.preview-image {
  max-width: 200px;
  max-height: 200px;
  margin-top: 10px;
  border-radius: 4px;
}

.form-buttons {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 30px;
}

.btn-submit {
  background-color: #4299e1;
  color: white;
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-cancel {
  background-color: #e2e8f0;
  color: #4a5568;
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.btn-submit:hover {
  background-color: #3182ce;
}

.btn-cancel:hover {
  background-color: #cbd5e0;
}

/* 新增模态框样式 */
.form-row {
  display: flex;
  gap: 20px;
  width: 100%;
}

.half-width {
  width: 50%;
}

.price-input, .stock-input {
  display: flex;
  align-items: center;
  width: 100%;
}

.input-prefix, .input-suffix {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 38px;
  background-color: #f0f0f0;
  border: 1px solid #e2e8f0;
}

.input-prefix {
  border-radius: 4px 0 0 4px;
  border-right: none;
}

.input-suffix {
  border-radius: 0 4px 4px 0;
  border-left: none;
}

.price-input input, .stock-input input {
  border-radius: 0;
  flex: 1;
}

.required-mark {
  color: #e53e3e;
  margin-right: 4px;
}

.rich-text-editor {
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
}

.editor-toolbar {
  display: flex;
  padding: 8px;
  border-bottom: 1px solid #e2e8f0;
  background-color: #f8fafc;
  flex-wrap: wrap;
  gap: 5px;
}

.toolbar-btn {
  padding: 5px 8px;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 12px;
}

.toolbar-btn:hover {
  background-color: #edf2f7;
  border-radius: 4px;
}

.toolbar-divider {
  color: #a0aec0;
}

.description-preview {
  padding: 10px;
  min-height: 150px;
  position: relative;
}

.description-content {
  margin-bottom: 10px;
  border: 1px dashed #e2e8f0;
  padding: 8px;
  min-height: 100px;
  max-height: 200px;
  overflow-y: auto;
}

.description-images {
  margin: 15px 0;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  padding: 10px;
  background-color: #f8fafc;
}

.description-images h4 {
  margin-top: 0;
  margin-bottom: 10px;
  font-size: 14px;
  color: #4a5568;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.inserted-image {
  width: 100px;
  position: relative;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
}

.inserted-image img {
  width: 100%;
  height: 80px;
  object-fit: cover;
  display: block;
}

.image-actions {
  display: flex;
  justify-content: space-between;
  padding: 4px;
  background-color: rgba(0, 0, 0, 0.05);
}

.image-action-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 2px 5px;
  font-size: 12px;
  border-radius: 2px;
  transition: all 0.2s;
}

.insert-again {
  color: #3182ce;
}

.delete-image {
  color: #e53e3e;
}

.insert-again:hover {
  background-color: rgba(49, 130, 206, 0.1);
}

.delete-image:hover {
  background-color: rgba(229, 62, 62, 0.1);
}

.hidden-input {
  display: none;
}

.image-btn {
  background-color: #f0f9ff;
  color: #2563eb;
  border-radius: 4px;
  transition: all 0.2s;
}

.image-btn:hover {
  background-color: #dbeafe;
}

.image-upload-container {
  margin-top: 10px;
}

.file-input {
  display: none;
}

.upload-button {
  display: block;
  width: 200px;
  height: 200px;
  border: 2px dashed #e2e8f0;
  border-radius: 4px;
  cursor: pointer;
  overflow: hidden;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #a0aec0;
  font-size: 14px;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.switch-container {
  margin-top: 5px;
}

.toggle-switch {
  display: none;
}

.switch {
  position: relative;
  display: inline-block;
  width: 50px;
  height: 24px;
  background-color: #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.switch::after {
  content: '';
  position: absolute;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background-color: white;
  top: 2px;
  left: 2px;
  transition: all 0.3s;
}

.toggle-switch:checked + .switch {
  background-color: #48bb78;
}

.toggle-switch:checked + .switch::after {
  left: 28px;
}

.params-table {
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
  margin-top: 5px;
}

.params-table table {
  width: 100%;
  border-collapse: collapse;
}

.params-table th, .params-table td {
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  text-align: left;
  font-size: 13px;
}

.params-table th {
  background-color: #f8fafc;
  font-weight: 500;
}

.image-detail-section {
  margin-top: 5px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.image-detail-placeholder {
  width: 100%;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  overflow: hidden;
  height: 200px;
  cursor: pointer;
}

.detail-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  display: block;
}

.detail-upload-btn {
  display: inline-block;
  padding: 8px 16px;
  background-color: #4299e1;
  color: white;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  text-align: center;
}

.detail-upload-btn:hover {
  background-color: #3182ce;
}

.description-textarea {
  width: 100%;
  border: none;
  resize: vertical;
  min-height: 120px;
  outline: none;
  border: 1px solid #e2e8f0;
  padding: 8px;
}
</style> 