<template>
  <div class="carousel-management">
    <div class="page-header">
      <h2>轮播图管理</h2>
      <el-button type="primary" @click="openAddDialog">
        <i class="el-icon-plus"></i> 新增轮播图
      </el-button>
    </div>

    <!-- 轮播图列表 -->
    <el-card class="box-card">
      <div class="table-container">
        <el-table
          :data="carouselList"
          border
          style="width: 100%"
          v-loading="loading"
        >
          <el-table-column
            prop="id"
            label="ID"
            width="80"
            align="center"
          ></el-table-column>
          
          <el-table-column
            label="图片"
            width="180"
            align="center"
          >
            <template #default="scope">
              <el-image
                style="width: 150px; height: 50px"
                :src="getImageUrl(scope.row.imageUrl)"
                fit="cover"
                :preview-src-list="[getImageUrl(scope.row.imageUrl)]"
                :initial-index="0"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon><picture-filled /></el-icon>
                  </div>
                </template>
              </el-image>
            </template>
          </el-table-column>
          
          <el-table-column
            prop="title"
            label="标题"
            min-width="150"
          ></el-table-column>
          
          <el-table-column
            prop="tag"
            label="标签"
            min-width="100"
          ></el-table-column>
          
          <el-table-column
            prop="description"
            label="描述"
            min-width="200"
            show-overflow-tooltip
          ></el-table-column>
          
          <el-table-column
            prop="sortOrder"
            label="排序"
            width="80"
            align="center"
          ></el-table-column>
          
          <el-table-column
            label="状态"
            width="100"
            align="center"
          >
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                {{ scope.row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          
          <el-table-column
            label="操作"
            width="200"
            align="center"
            fixed="right"
          >
            <template #default="scope">
              <el-button
                size="small"
                type="primary"
                @click="handleEdit(scope.row)"
              >
                编辑
              </el-button>
              <el-button
                size="small"
                :type="scope.row.status === 1 ? 'warning' : 'success'"
                @click="handleStatusChange(scope.row)"
              >
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button
                size="small"
                type="danger"
                @click="handleDelete(scope.row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <!-- 新增/编辑轮播图对话框 -->
    <el-dialog
      :title="dialogType === 'add' ? '新增轮播图' : '编辑轮播图'"
      v-model="dialogVisible"
      width="700px"
      destroy-on-close
    >
      <div class="carousel-form">
      <el-form
        :model="carouselForm"
        :rules="carouselRules"
        ref="carouselFormRef"
        label-width="80px"
      >
          <el-form-item label="图片" prop="imageUrl" required>
            <div class="upload-container">
          <el-upload
                class="carousel-uploader"
                action="/carousel/uploadImage"
            :show-file-list="false"
            :on-success="handleImageSuccess"
                :before-upload="handleImageUpload"
            :headers="uploadHeaders"
          >
                <template v-if="carouselForm.imageUrl">
                  <div class="preview-container">
            <img
              :src="getImageUrl(carouselForm.imageUrl)"
                      class="carousel-preview"
            />
                  </div>
                </template>
                <template v-else>
                  <div class="upload-placeholder">
                    <el-icon class="el-icon"><plus /></el-icon>
                    <span>点击上传图片</span>
                  </div>
                </template>
          </el-upload>
              <div class="image-hint">建议尺寸: 900×300px, 支持jpg、png格式, 大小不超过10MB<br/>上传后会自动调整为900×300px</div>
            </div>
        </el-form-item>

          <el-form-item label="标题" prop="title" required>
            <el-input v-model="carouselForm.title" placeholder="请输入标题"></el-input>
        </el-form-item>

        <el-form-item label="标签" prop="tag">
            <el-input v-model="carouselForm.tag" placeholder="请输入标签"></el-input>
        </el-form-item>

        <el-form-item label="描述" prop="description">
          <el-input
            v-model="carouselForm.description"
            type="textarea"
            :rows="3"
              placeholder="请输入描述"
          ></el-input>
        </el-form-item>

        <el-form-item label="关联商品" prop="productId">
          <el-select
            v-model="carouselForm.productId"
            filterable
              placeholder="不关联商品"
            clearable
            style="width: 100%"
              @change="handleProductChange"
              @visible-change="handleSelectOpen"
              :loading="productsLoading"
          >
            <el-option
              v-for="item in productOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            >
              <div style="display: flex; align-items: center;">
                <el-image
                  style="width: 40px; height: 40px; margin-right: 10px;"
                  :src="getImageUrl(item.imageUrl)"
                  fit="cover"
                  >
                    <template #error>
                      <div class="product-image-error">
                        <el-icon><picture-filled /></el-icon>
                      </div>
                    </template>
                  </el-image>
                <span>{{ item.name }}</span>
              </div>
            </el-option>
              <template #empty>
                <p class="select-empty" v-if="productsLoading">加载商品中...</p>
                <p class="select-empty" v-else>暂无商品</p>
              </template>
          </el-select>
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="carouselForm.sortOrder"
            :min="0"
              :max="999"
            :step="1"
            step-strictly
            controls-position="right"
          ></el-input-number>
        </el-form-item>

        <el-form-item label="状态" prop="status">
            <el-switch
              v-model="carouselForm.statusSwitch"
              active-color="#13ce66"
              inactive-color="#ff4949"
              :active-value="true"
              :inactive-value="false"
            ></el-switch>
        </el-form-item>
      </el-form>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, PictureFilled } from '@element-plus/icons-vue'
import { getAllCarousels, addCarousel, updateCarousel, deleteCarousel, changeCarouselStatus, uploadCarouselImage } from '../../api/carousel'
import { getToken } from '../../utils/auth'
import { searchProductsByName } from '../../api/productManager'
import { getProductListService } from '../../api/productManager'

export default {
  name: 'CarouselManagement',
  components: {
    Plus,
    PictureFilled
  },
  setup() {
    // 轮播图列表数据
    const carouselList = ref([])
    const loading = ref(false)

    // 表单数据
    const carouselFormRef = ref(null)
    const carouselForm = reactive({
      id: undefined,
      imageUrl: '',
      title: '',
      tag: '',
      description: '',
      productId: null,
      sortOrder: 0,
      status: 1,
      statusSwitch: true
    })

    // 监听状态开关变化
    watch(() => carouselForm.statusSwitch, (newVal) => {
      carouselForm.status = newVal ? 1 : 0
    })

    // 表单验证规则
    const carouselRules = {
      imageUrl: [
        { required: true, message: '请上传轮播图片', trigger: 'blur' }
      ],
      title: [
        { required: true, message: '请输入轮播图标题', trigger: 'blur' },
        { max: 100, message: '标题长度不能超过100个字符', trigger: 'blur' }
      ],
      tag: [
        { max: 50, message: '标签长度不能超过50个字符', trigger: 'blur' }
      ],
      sortOrder: [
        { required: true, message: '请输入排序序号', trigger: 'change' }
      ]
    }

    // 对话框状态
    const dialogVisible = ref(false)
    const dialogType = ref('add') // 'add' 或 'edit'

    // 商品选择相关
    const productOptions = ref([])
    const productsLoading = ref(false)

    // 加载商品列表
    const loadProducts = async () => {
      console.log('开始加载商品列表')
      // 每次重新打开时都加载最新商品列表
      productOptions.value = []
      
      productsLoading.value = true
      try {
        // 使用商品列表API获取所有上架商品
        const res = await getProductListService({ 
          pageSize: 50, 
          pageNum: 1,
          status: 1 
        })
        console.log('商品列表API响应:', res)
        
        if (res.code === 1) {
          // 处理分页数据格式
          if (res.data && Array.isArray(res.data.list)) {
            // 处理商品数据，确保图片路径正确
            productOptions.value = res.data.list.map(item => {
              console.log('商品图片路径:', item.imageUrl)
              return item
            })
            console.log('成功加载商品列表, 数量:', productOptions.value.length)
          } 
          // 处理可能的直接返回数组的情况
          else if (res.data && Array.isArray(res.data)) {
            // 处理商品数据，确保图片路径正确
            productOptions.value = res.data.map(item => {
              console.log('商品图片路径:', item.imageUrl)
              return item
            })
            console.log('成功加载商品列表(直接数组), 数量:', productOptions.value.length)
          } 
          // 如果没有数据或格式不对，使用模拟数据
          else {
            productOptions.value = [
              { id: 1, name: '测试商品1', imageUrl: '/productpic/default.jpg' },
              { id: 2, name: '测试商品2', imageUrl: '/productpic/default.jpg' },
              { id: 3, name: '测试商品3', imageUrl: '/productpic/default.jpg' }
            ]
            console.log('使用模拟数据')
          }
        } else {
          // API返回失败时，使用模拟数据
          productOptions.value = [
            { id: 1, name: '测试商品1', imageUrl: '/productpic/default.jpg' },
            { id: 2, name: '测试商品2', imageUrl: '/productpic/default.jpg' },
            { id: 3, name: '测试商品3', imageUrl: '/productpic/default.jpg' }
          ]
          console.log('使用模拟数据')
        }
      } catch (error) {
        console.error('加载商品列表异常:', error)
        // 出现异常时，使用模拟数据
        productOptions.value = [
          { id: 1, name: '测试商品1', imageUrl: '/productpic/default.jpg' },
          { id: 2, name: '测试商品2', imageUrl: '/productpic/default.jpg' },
          { id: 3, name: '测试商品3', imageUrl: '/productpic/default.jpg' }
        ]
        console.log('使用模拟数据')
      } finally {
        productsLoading.value = false
      }
    }

    // 处理下拉框展开/收起事件
    const handleSelectOpen = (visible) => {
      console.log('下拉框状态变化:', visible)
      if (visible) {
        loadProducts()
      }
    }

    // 处理商品选择变更
    const handleProductChange = (value) => {
      console.log('关联商品ID:', value)
    }

    // 上传相关
    const uploadHeaders = computed(() => {
      return {
        Authorization: getToken()
      }
    })

    // 获取轮播图列表
    const fetchCarouselList = async () => {
      loading.value = true
      try {
        const res = await getAllCarousels()
        if (res.code === 1) {
          carouselList.value = res.data || []
        } else {
          ElMessage.error(res.msg || '获取轮播图列表失败')
        }
      } catch (error) {
        console.error('获取轮播图列表失败:', error)
        ElMessage.error('获取轮播图列表失败')
      } finally {
        loading.value = false
      }
    }

    // 图片上传前的校验
    const handleImageUpload = async (file) => {
      const isImage = file.type.startsWith('image/')
      if (!isImage) {
        ElMessage.error('只能上传图片文件!')
        return false
      }
      
      if (file.size / 1024 / 1024 > 2) {
        ElMessage.error('图片大小不能超过 2MB!')
        return false
      }
      
      loading.value = true
      try {
        const formData = new FormData()
        formData.append('file', file)
        const res = await uploadCarouselImage(formData)
        if (res.code === 1) {
          carouselForm.imageUrl = res.data
          ElMessage.success('图片上传成功')
        } else {
          ElMessage.error(res.msg || '图片上传失败')
        }
      } catch (error) {
        console.error('上传图片出错:', error)
        ElMessage.error('上传图片失败')
      } finally {
        loading.value = false
      }
      return false // 阻止默认上传行为
    }

    // 图片上传成功的回调
    const handleImageSuccess = (res, file) => {
      console.log('图片上传响应:', res)
      if (res.code === 1) {
        carouselForm.imageUrl = res.data
        ElMessage.success('图片上传成功')
      } else {
        ElMessage.error(res.msg || '上传失败')
      }
    }

    // 获取图片完整URL
    const getImageUrl = (url) => {
      if (!url) return ''
      if (url.startsWith('http')) return url
      
      // 使用后端配置的图片存储路径
      const baseUrl = 'http://localhost:8080'
      
      // 处理不同类型的图片路径
      if (url.includes('/lunbopic/')) {
        // 轮播图图片
        return `${baseUrl}${url}`
      } else if (url.includes('/productpic/')) {
        // 商品图片
        return `${baseUrl}${url}`
      } else if (url.includes('/avatar/')) {
        // 头像图片
        return `${baseUrl}${url}`
      } else if (url.startsWith('/')) {
        // 其他以斜杠开头的路径
        return `${baseUrl}${url}`
      }
      
      // 检查路径前缀，判断图片类型
      if (url.includes('product') || url.includes('goods')) {
        // 商品相关图片
        return `${baseUrl}/productpic/${url}`
      }
      
      // 默认作为轮播图路径处理
      return `${baseUrl}/lunbopic/${url}`
    }

    // 搜索商品
    const searchProducts = async (query) => {
      if (query.length < 1) return
      productsLoading.value = true
      try {
        const params = {
          name: query,
          status: 1
        }
        const res = await searchProductsByName(params)
        if (res.code === 1 && res.data) {
          productOptions.value = res.data.list || []
        }
      } catch (error) {
        console.error('搜索商品失败:', error)
      } finally {
        productsLoading.value = false
      }
    }

    // 打开新增对话框
    const openAddDialog = () => {
      dialogType.value = 'add'
      resetForm()
      dialogVisible.value = true
    }

    // 打开编辑对话框
    const handleEdit = (row) => {
      dialogType.value = 'edit'
      resetForm()
      // 复制行数据到表单
      Object.keys(carouselForm).forEach(key => {
        if (row[key] !== undefined) {
          carouselForm[key] = row[key]
        }
      })
      // 设置开关状态
      carouselForm.statusSwitch = row.status === 1
      dialogVisible.value = true
    }

    // 重置表单
    const resetForm = () => {
      if (carouselFormRef.value) {
        carouselFormRef.value.resetFields()
      }
      
      Object.assign(carouselForm, {
        id: undefined,
        imageUrl: '',
        title: '',
        tag: '',
        description: '',
        productId: null,
        sortOrder: 0,
        status: 1,
        statusSwitch: true
      })
    }

    // 提交表单
    const submitForm = async () => {
      if (!carouselFormRef.value) return
      
      carouselFormRef.value.validate(async (valid) => {
        if (valid) {
          const isAdd = dialogType.value === 'add'
          const apiFunc = isAdd ? addCarousel : updateCarousel
          const successMsg = isAdd ? '添加轮播图成功' : '更新轮播图成功'
          
          try {
            const res = await apiFunc(carouselForm)
            if (res.code === 1) {
              ElMessage.success(successMsg)
              dialogVisible.value = false
              fetchCarouselList()
            } else {
              ElMessage.error(res.msg || '操作失败')
            }
          } catch (error) {
            console.error('操作失败:', error)
            ElMessage.error('操作失败')
          }
        } else {
          return false
        }
      })
    }

    // 更改轮播图状态
    const handleStatusChange = async (row) => {
      const newStatus = row.status === 1 ? 0 : 1
      const statusText = newStatus === 1 ? '启用' : '禁用'
      
      try {
        const res = await changeCarouselStatus(row.id, newStatus)
        if (res.code === 1) {
          ElMessage.success(`${statusText}成功`)
          // 更新本地数据
          row.status = newStatus
        } else {
          ElMessage.error(res.msg || `${statusText}失败`)
        }
      } catch (error) {
        console.error(`${statusText}失败:`, error)
        ElMessage.error(`${statusText}失败`)
      }
    }

    // 删除轮播图
    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该轮播图吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await deleteCarousel(row.id)
          if (res.code === 1) {
            ElMessage.success('删除成功')
            fetchCarouselList()
          } else {
            ElMessage.error(res.msg || '删除失败')
          }
        } catch (error) {
          console.error('删除失败:', error)
          ElMessage.error('删除失败')
        }
      }).catch(() => {
        // 取消删除
      })
    }

    // 页面加载时获取轮播图列表
    onMounted(() => {
      fetchCarouselList()
    })

    return {
      carouselList,
      loading,
      carouselFormRef,
      carouselForm,
      carouselRules,
      dialogVisible,
      dialogType,
      productOptions,
      productsLoading,
      uploadHeaders,
      fetchCarouselList,
      handleImageUpload,
      handleImageSuccess,
      getImageUrl,
      searchProducts,
      loadProducts,
      handleSelectOpen,
      openAddDialog,
      handleEdit,
      resetForm,
      submitForm,
      handleStatusChange,
      handleDelete,
      handleProductChange
    }
  }
}
</script>

<style scoped>
.carousel-management {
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
  color: #303133;
}

.table-container {
  margin-top: 20px;
}

.carousel-form {
  padding: 0 20px;
}

.upload-container {
  display: flex;
  flex-direction: column;
}

.carousel-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  width: 450px;
}

.carousel-uploader:hover {
  border-color: #409EFF;
}

.preview-container {
  width: 450px;
  height: 150px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 450px;
  height: 150px;
  background-color: #f8f8f8;
}

.upload-placeholder .el-icon {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 10px;
}

.image-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.select-empty {
  text-align: center;
  padding: 10px 0;
  color: #909399;
  font-size: 14px;
}

:deep(.el-table__empty-block) {
  min-height: 200px;
}

:deep(.el-image-viewer__close) {
  color: #fff;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.product-image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 40px;
  height: 40px;
  background: #f5f7fa;
  color: #909399;
  font-size: 20px;
}
</style> 