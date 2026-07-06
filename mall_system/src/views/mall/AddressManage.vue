<template>
  <div class="address-page">
    <TopNavBar />
    
    <div class="address-container">
      <!-- 头部区域 -->
      <div class="address-header">
        <div class="title-container">
          <i class="el-icon-location"></i>
          <h2>我的收货地址</h2>
        </div>
        <el-button type="primary" class="add-btn" @click="showAddressDialog(false)">
          新增收货地址
        </el-button>
      </div>

      <!-- 加载状态 -->
      <div class="address-content" v-loading="loading">
        <!-- 空状态提示 -->
        <el-empty 
          v-if="!loading && addressList.length === 0" 
          description="暂无收货地址" 
          :image-size="180"
        >
          <el-button type="primary" @click="showAddressDialog(false)">添加地址</el-button>
        </el-empty>

        <!-- 地址列表 -->
        <div v-else class="address-list">
          <el-card 
            v-for="item in addressList" 
            :key="item.id" 
            class="address-item"
            shadow="hover"
          >
            <div class="address-card">
              <div class="address-info">
                <div class="person-info">
                  <span class="name">{{ item.receiver }}</span>
                  <span class="phone">{{ item.phone }}</span>
                </div>
                <div class="full-address">{{ item.address }}</div>
              </div>
              <div class="address-operations">
                <el-button type="primary" text @click="showAddressDialog(true, item)">编辑</el-button>
                <el-popconfirm
                  title="确定要删除这个地址吗？"
                  @confirm="deleteAddress(item.id)"
                  confirm-button-text="确定"
                  cancel-button-text="取消"
                  confirm-button-type="danger"
                >
                  <template #reference>
                    <el-button type="danger" text>删除</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
          </el-card>
        </div>
      </div>
    </div>

    <!-- 地址编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑收货地址' : '新增收货地址'"
      width="450px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="addressFormRef"
        :model="addressForm"
        :rules="rules"
        label-position="top"
        class="address-form"
      >
        <el-form-item label="收货人姓名" prop="receiver">
          <el-input v-model="addressForm.receiver" placeholder="请输入收货人姓名" />
        </el-form-item>
        
        <el-form-item label="手机号码" prop="phone">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        
        <el-form-item label="详细地址" prop="address">
          <el-input
            v-model="addressForm.address"
            type="textarea"
            :rows="3"
            placeholder="请输入详细地址"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAddress" :loading="submitting">
            {{ isEdit ? '保存修改' : '添加地址' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import TopNavBar from '../../layout/TopNavBar.vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  getAddressListService,
  addAddressService,
  updateAddressService,
  deleteAddressService
} from '@/api/mall/address'

// 路由和用户状态
const router = useRouter()
const userStore = useUserStore()

// 加载状态
const loading = ref(false)

// 地址列表数据
const addressList = ref([])

// 对话框状态
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)

// 表单引用
const addressFormRef = ref(null)

// 表单数据
const addressForm = reactive({
  id: null,
  receiver: '',
  phone: '',
  address: ''
})

// 表单验证规则
const rules = {
  receiver: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度应为2-20个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入详细地址', trigger: 'blur' },
    { min: 5, max: 100, message: '长度应为5-100个字符', trigger: 'blur' }
  ]
}

// 检查用户登录状态
const checkUserAuth = async () => {
  if (!userStore.isAuthenticated) {
    const restored = await userStore.restoreSession()
    
    if (!restored) {
      ElMessage.warning('请先登录后再管理收货地址')
      const currentPath = window.location.pathname
      router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
      return false
    }
  }
  
  return true
}

// 获取地址列表
const fetchAddressList = async () => {
  loading.value = true
  
  try {
    const res = await getAddressListService()
    
    if (res && res.code === 1) {
      addressList.value = res.data || []
    } else {
      ElMessage.error(res?.msg || '获取地址列表失败')
    }
  } catch (error) {
    console.error('获取地址列表异常:', error)
    ElMessage.error('获取地址列表失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

// 显示地址对话框
const showAddressDialog = (edit, address) => {
  // 重置表单
  resetForm()
  
  isEdit.value = edit
  
  if (edit && address) {
    // 编辑模式：填充表单数据
    addressForm.id = address.id
    addressForm.receiver = address.receiver
    addressForm.phone = address.phone
    addressForm.address = address.address
  }
  
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  addressForm.id = null
  addressForm.receiver = ''
  addressForm.phone = ''
  addressForm.address = ''
  
  // 重置验证
  if (addressFormRef.value) {
    addressFormRef.value.resetFields()
  }
}

// 保存地址
const saveAddress = async () => {
  // 表单验证
  if (!addressFormRef.value) return
  
  addressFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    
    try {
      const service = isEdit.value ? updateAddressService : addAddressService
      const res = await service(addressForm)
      
      if (res && res.code === 1) {
        ElMessage.success(isEdit.value ? '地址修改成功' : '地址添加成功')
        dialogVisible.value = false
        // 刷新地址列表
        fetchAddressList()
      } else {
        ElMessage.error(res?.msg || '操作失败')
      }
    } catch (error) {
      console.error('保存地址异常:', error)
      ElMessage.error('保存失败，请稍后再试')
    } finally {
      submitting.value = false
    }
  })
}

// 删除地址
const deleteAddress = async (id) => {
  if (!id) return
  
  loading.value = true
  
  try {
    const res = await deleteAddressService(id)
    
    if (res && res.code === 1) {
      ElMessage.success('地址删除成功')
      // 刷新地址列表
      fetchAddressList()
    } else {
      ElMessage.error(res?.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除地址异常:', error)
    ElMessage.error('删除失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

// 页面加载时执行
onMounted(async () => {
  if (await checkUserAuth()) {
    fetchAddressList()
  }
})
</script>

<style scoped>
.address-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.address-container {
  width: 100%;
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: linear-gradient(to right, #30c3e0, #32d3cd);
  padding: 20px;
  border-radius: 8px;
  color: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.title-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-container i {
  font-size: 24px;
}

.title-container h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 500;
}

.add-btn {
  background-color: white;
  color: #32d3cd;
  border: none;
  font-weight: 500;
}

.add-btn:hover {
  background-color: #f0f0f0;
  color: #30c3e0;
}

.address-content {
  min-height: 400px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.address-item {
  transition: all 0.3s;
  border-radius: 8px;
  overflow: hidden;
}

.address-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.address-info {
  flex: 1;
}

.person-info {
  margin-bottom: 10px;
}

.name {
  font-size: 16px;
  font-weight: 600;
  margin-right: 12px;
  color: #303133;
}

.phone {
  color: #606266;
}

.full-address {
  color: #606266;
  line-height: 1.5;
}

.address-operations {
  display: flex;
  gap: 10px;
  margin-left: 20px;
}

.address-form {
  padding: 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 媒体查询 - 移动设备适配 */
@media (max-width: 768px) {
  .address-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .add-btn {
    width: 100%;
  }
  
  .address-card {
    flex-direction: column;
  }
  
  .address-operations {
    margin-left: 0;
    margin-top: 15px;
    width: 100%;
    justify-content: flex-end;
  }
}
</style> 