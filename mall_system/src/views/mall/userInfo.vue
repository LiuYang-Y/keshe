<template>
  <div class="user-info-page">
    <TopNavBar />
    
    <div class="page-container">
      <!-- 页面标题区域 -->
      <div class="page-header-gradient">
        <div class="header-content">
          <div class="header-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="header-text">
            <h1>个人信息</h1>
            <p>查看和管理您的账户信息</p>
          </div>
        </div>
      </div>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton style="width: 100%" animated>
          <template #template>
            <div style="padding: 20px">
              <el-skeleton-item variant="image" style="width: 100px; height: 100px; border-radius: 50%" />
              <div style="margin-top: 20px">
                <el-skeleton-item variant="text" style="width: 50%" />
                <el-skeleton-item variant="text" style="margin-top: 12px; width: 100%" />
                <el-skeleton-item variant="text" style="margin-top: 12px; width: 100%" />
                <el-skeleton-item variant="text" style="margin-top: 12px; width: 100%" />
              </div>
            </div>
          </template>
        </el-skeleton>
      </div>
      
      <!-- 主要内容区域 -->
      <div v-else class="main-content">
        <!-- 用户信息卡片 -->
        <el-card class="info-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <h2>基本信息</h2>
              <el-button 
                type="primary" 
                plain
                @click="toggleEdit"
                :icon="isEditing ? 'Close' : 'Edit'"
              >
                {{ isEditing ? '取消编辑' : '编辑资料' }}
              </el-button>
            </div>
          </template>
          
          <div class="card-content">
            <!-- 左侧头像区域 -->
            <div class="avatar-section">
              <div 
                class="avatar-wrapper" 
                @click="isEditing ? triggerAvatarUpload() : null"
                :class="{ 'avatar-editable': isEditing }"
              >
                <div class="avatar-container">
                  <el-avatar 
                    :size="120" 
                    :src="avatarUrl" 
                    @error="handleAvatarError"
                  >
                    {{ userInfo.username ? userInfo.username.charAt(0).toUpperCase() : 'U' }}
                  </el-avatar>
                  <div v-if="isEditing" class="avatar-overlay">
                    <el-icon><Upload /></el-icon>
                    <span>更换头像</span>
                  </div>
                </div>
              </div>
              <input 
                type="file" 
                ref="avatarInput" 
                class="hidden-upload" 
                accept="image/*"
                @change="onAvatarChange" 
              />
              <h3 class="username">{{ userInfo.username }}</h3>
              <div class="role-badge" :class="{'admin-role': userInfo.role === 'admin'}">
                {{ userInfo.role === 'admin' ? '管理员' : '普通用户' }}
              </div>
            </div>
            
            <!-- 右侧信息表单 -->
            <div class="form-section">
              <el-form 
                ref="userFormRef"
                :model="userInfo"
                :disabled="!isEditing"
                label-position="top"
              >
                <el-form-item label="用户名">
                  <el-input 
                    v-model="userInfo.username" 
                    disabled 
                    placeholder="用户名不可修改"
                  >
                    <template #prefix>
                      <el-icon><User /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                
                <el-form-item label="姓名">
                  <el-input 
                    v-model="userInfo.name" 
                    placeholder="请输入您的姓名"
                  >
                    <template #prefix>
                      <el-icon><UserFilled /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                
                <el-form-item label="邮箱地址">
                  <el-input 
                    v-model="userInfo.email" 
                    placeholder="请输入您的邮箱"
                  >
                    <template #prefix>
                      <el-icon><Message /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
                
                <el-form-item v-if="isEditing" class="form-buttons">
                  <el-button type="primary" @click="saveUserInfo" :loading="saving">保存修改</el-button>
                  <el-button @click="cancelEdit">取消</el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </el-card>
        
        <!-- 密码修改卡片 -->
        <el-card class="password-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <h2>安全设置</h2>
            </div>
          </template>
          
          <el-form 
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-position="top"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input 
                v-model="passwordForm.oldPassword" 
                type="password" 
                placeholder="请输入当前密码"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input 
                v-model="passwordForm.newPassword" 
                type="password" 
                placeholder="请输入新密码"
                show-password
              >
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input 
                v-model="passwordForm.confirmPassword" 
                type="password" 
                placeholder="请再次输入新密码"
                show-password
              >
                <template #prefix>
                  <el-icon><Check /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item class="form-buttons">
              <el-button 
                type="primary" 
                @click="changePassword" 
                :loading="changingPassword"
              >
                修改密码
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'
import TopNavBar from '../../layout/TopNavBar.vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, UserFilled, Message, Edit, Lock, Key, Check, Close, Upload } from '@element-plus/icons-vue'
import { getTabId, getTokenKey, getUserInfoCacheKey } from '@/utils/auth'
import { getAvatarUrl } from '@/utils/imageUtils'

// 路由和状态管理
const router = useRouter()
const userStore = useUserStore()

// 页面状态
const loading = ref(true)
const saving = ref(false)
const changingPassword = ref(false)
const isEditing = ref(false)
const avatarTimestamp = ref(Date.now()) // 用于防止头像缓存

// 表单引用
const userFormRef = ref(null)
const passwordFormRef = ref(null)
const avatarInput = ref(null)

// 获取当前标签页ID和相关键名
const tabId = getTabId()
const tokenKey = getTokenKey()
const userInfoCacheKey = getUserInfoCacheKey()
const userIdKey = `${tabId}_userId`

// 用户信息
const userInfo = reactive({
  id: null,
  username: '',
  name: '',
  email: '',
  role: '',
  avatar: ''
})

// 密码表单
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, message: '密码至少为6位字符', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少为6位字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { min: 6, message: '密码至少为6位字符', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 计算属性 - 头像URL，添加时间戳防止缓存
const avatarUrl = computed(() => {
  if (userInfo.avatar) {
    const url = getAvatarUrl(userInfo.avatar)
    return `${url}?t=${avatarTimestamp.value}`
  }
  return '' // 返回空字符串时会显示用户名首字母
})

// 检查用户登录状态
const checkUserAuth = async () => {
  if (!userStore.isAuthenticated) {
    try {
      const restored = await userStore.restoreSession()
      
      if (!restored) {
        ElMessage.warning('请先登录后再查看个人信息')
        const currentPath = window.location.pathname
        router.push(`/login?redirect=${encodeURIComponent(currentPath)}`)
        return false
      }
    } catch (error) {
      ElMessage.error('登录状态检查失败，请重新登录')
      router.push('/login')
      return false
    }
  }
  
  return true
}

// 获取用户信息 - 参考管理后台实现
const fetchUserInfo = async () => {
  loading.value = true
  
  try {
    // 获取token
    const token = sessionStorage.getItem(tokenKey)
    
    // 1. 尝试从token解析用户ID
    let userId = null
    if (token) {
      try {
        const base64Url = token.split('.')[1]
        if (base64Url) {
          const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
          
          let jsonPayload
          try {
            jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
              return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
            }).join(''))
          } catch (e) {
            const binary = window.atob(base64)
            const bytes = new Uint8Array(binary.length)
            for (let i = 0; i < binary.length; i++) {
              bytes[i] = binary.charCodeAt(i)
            }
            jsonPayload = new TextDecoder().decode(bytes)
          }
          
          const payload = JSON.parse(jsonPayload)
          
          if (payload.claims && payload.claims.claims && payload.claims.claims.id) {
            userId = payload.claims.claims.id
            sessionStorage.setItem(userIdKey, userId)
          }
        }
      } catch (e) {
        // 解析token失败，忽略错误
      }
    }
    
    // API请求头
    const headers = {
      'Authorization': token,
      'Content-Type': 'application/json',
      'X-Tab-ID': tabId
    }
    
    // 2. 如果有用户ID，尝试直接获取用户详情
    if (userId) {
      try {
        const response = await axios.get(`/auth/user/${userId}`, { headers })
        
        if (response && response.data) {
          let userData = null
          
          if (response.data.code === 1 && response.data.data) {
            userData = response.data.data
          } else if (response.data.id && response.data.username) {
            userData = response.data
          }
          
          if (userData) {
            Object.assign(userInfo, userData)
            sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData))
            loading.value = false
            return
          }
        }
      } catch (idError) {
        // 通过ID获取失败，继续尝试其他方式
      }
    }
    
    // 3. 尝试标准用户信息接口
    try {
      const response = await axios.get('/auth/user/info', { headers })
      
      if (response && response.data) {
        if (response.data.code === 1 && response.data.data) {
          const userData = response.data.data
          if (userData) {
            Object.assign(userInfo, userData)
            sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData))
            loading.value = false
            return
          }
        } else if (response.data.id && response.data.username) {
          const userData = response.data
          Object.assign(userInfo, userData)
          sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData))
          loading.value = false
          return
        } else if (response.data.code === 1 && !response.data.data) {
          // 4. 服务器返回空数据，尝试从缓存读取
          const cachedData = sessionStorage.getItem(userInfoCacheKey)
          if (cachedData) {
            try {
              const userData = JSON.parse(cachedData)
              Object.assign(userInfo, userData)
              loading.value = false
              return
            } catch (e) {
              // 解析缓存数据失败
            }
          }
        }
      }
    } catch (error) {
      // 获取用户信息失败
    }
    
    // 5. 尝试从缓存获取
    const cachedData = sessionStorage.getItem(userInfoCacheKey)
    if (cachedData) {
      try {
        const userData = JSON.parse(cachedData)
        Object.assign(userInfo, userData)
        loading.value = false
        return
      } catch (e) {
        // 解析缓存数据失败
      }
    }
    
    // 如果所有尝试都失败
    ElMessage.warning('无法获取用户信息，请尝试重新登录')
  } catch (error) {
    ElMessage.error('获取用户信息失败，请稍后再试')
  } finally {
    loading.value = false
  }
}

// 切换编辑状态
const toggleEdit = () => {
  if (isEditing.value) {
    cancelEdit()
  } else {
    isEditing.value = true
  }
}

// 取消编辑
const cancelEdit = () => {
  isEditing.value = false
  // 重新获取用户信息，恢复原始数据
  fetchUserInfo()
}

// 保存用户信息
const saveUserInfo = async () => {
  if (!userFormRef.value) return
  
  saving.value = true
  
  try {
    // 准备要发送的数据，只包含必要字段
    const userData = {
      id: userInfo.id,
      username: userInfo.username,
      name: userInfo.name,
      email: userInfo.email
    }
    
    // 获取token
    const token = sessionStorage.getItem(tokenKey)
    
    // 发送请求
    const response = await axios.put('/auth/user/info', userData, {
      headers: {
        'Authorization': token,
        'Content-Type': 'application/json'
      }
    })
    
    if (response.data && response.data.code === 1) {
      ElMessage.success('个人信息更新成功')
      isEditing.value = false
      
      // 更新缓存
      sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userInfo))
      
      // 更新用户信息到状态管理
      userStore.updateUserInfo(userInfo)
      
      // 更新时间戳以刷新头像
      avatarTimestamp.value = Date.now()
    } else {
      ElMessage.error(response.data?.msg || '更新个人信息失败')
    }
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新个人信息失败，请稍后再试')
  } finally {
    saving.value = false
  }
}

// 修改密码
const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
  } catch (error) {
    return
  }
  
  changingPassword.value = true
  
  try {
    // 获取token
    const token = sessionStorage.getItem(tokenKey)
    
    // 确保我们有用户ID
    if (!userInfo.id) {
      console.error('修改密码失败: 用户ID不存在')
      ElMessage.error('修改密码失败: 用户信息不完整')
      changingPassword.value = false
      return
    }
    
    // 发送请求
    const response = await axios.put('/auth/user/password', {
      userId: userInfo.id, // 添加用户ID到请求数据
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    }, {
      headers: {
        'Authorization': token,
        'Content-Type': 'application/json',
        'X-Tab-ID': tabId // 添加标签页ID
      }
    })
    
    if (response.data && response.data.code === 1) {
      ElMessage.success('密码修改成功，请重新登录')
      // 清空表单
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      
      // 确认后登出
      ElMessageBox.confirm(
        '密码已修改成功，需要重新登录以应用新密码',
        '重新登录',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'success'
        }
      ).then(() => {
        userStore.logout()
        router.push('/login')
      })
    } else {
      ElMessage.error(response.data?.msg || '密码修改失败')
    }
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error('密码修改失败，请稍后再试')
  } finally {
    changingPassword.value = false
  }
}

// 触发头像上传
const triggerAvatarUpload = () => {
  if (!isEditing.value) return
  avatarInput.value.click()
}

// 处理头像上传变更
const onAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('请上传图片文件')
    return
  }
  
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过2MB')
    return
  }
  
  loading.value = true
  
  try {
    // 获取token
    const token = sessionStorage.getItem(tokenKey)
    
    // 创建表单数据
    const formData = new FormData()
    formData.append('file', file)
    
    // 上传头像
    const response = await axios.post('/auth/upload/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Authorization': token
      }
    })
    
    console.log('头像上传响应:', response)
    
    let avatarUrl = null
    
    // 处理不同的返回格式
    if (response.data && response.data.code === 1 && response.data.data && response.data.data.avatarUrl) {
      avatarUrl = response.data.data.avatarUrl
    } else if (response.data && response.data.code === 1 && response.data.avatarUrl) {
      avatarUrl = response.data.avatarUrl
    } else if (response.data && response.data.avatarUrl) {
      avatarUrl = response.data.avatarUrl
    }
    
    if (avatarUrl) {
      // 更新头像
      userInfo.avatar = avatarUrl
      
      // 更新缓存
      const cachedData = sessionStorage.getItem(userInfoCacheKey)
      if (cachedData) {
        try {
          const userData = JSON.parse(cachedData)
          userData.avatar = avatarUrl
          sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData))
        } catch (e) {
          console.warn('[用户信息] 更新缓存头像失败:', e)
        }
      }
      
      // 更新时间戳以刷新头像
      avatarTimestamp.value = Date.now()
      
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error('头像上传失败，服务器未返回有效的头像URL')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败，请稍后再试')
  } finally {
    loading.value = false
    // 清空输入以允许再次选择相同文件
    event.target.value = ''
  }
}

// 处理头像加载错误
const handleAvatarError = () => {
  console.warn('头像加载失败，显示默认头像')
}

// 生命周期钩子
onMounted(async () => {
  const isAuthenticated = await checkUserAuth()
  if (isAuthenticated) {
    await fetchUserInfo()
  }
})
</script>

<style scoped>
.user-info-page {
  min-height: 100vh;
  background-color: #f6f9fc;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.loading-container {
  background-color: white;
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.page-header-gradient {
  background: linear-gradient(135deg, #1890ff, #36cfc9);
  color: white;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 24px;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.page-header-gradient::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.2) 0%, rgba(255,255,255,0) 70%);
  opacity: 0.6;
  pointer-events: none;
  animation: pulse 8s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.6;
  }
  100% {
    transform: scale(0.8);
    opacity: 0.3;
  }
}

.header-content {
  display: flex;
  align-items: center;
  position: relative;
  z-index: 1;
}

.header-icon {
  font-size: 32px;
  margin-right: 16px;
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-text h1 {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 600;
}

.header-text p {
  margin: 0;
  font-size: 16px;
  opacity: 0.8;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
}

.info-card, .password-card {
  overflow: hidden;
  transition: all 0.3s;
  border-radius: 8px;
}

.info-card:hover, .password-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1890ff;
}

.card-content {
  display: flex;
  flex-direction: column;
  padding: 20px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 16px;
  border-radius: 50%;
}

.avatar-container {
  position: relative;
  cursor: default;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  overflow: hidden;
}

.avatar-editable {
  cursor: pointer;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-editable:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay span {
  color: white;
  font-size: 14px;
  margin-top: 8px;
}

.username {
  font-size: 22px;
  font-weight: 600;
  margin: 12px 0 8px;
  color: #333;
}

.role-badge {
  background: #e6f7ff;
  color: #1890ff;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

.role-badge.admin-role {
  background: #fff2e8;
  color: #fa8c16;
}

.form-section {
  flex: 1;
}

.hidden-upload {
  display: none;
}

.form-buttons {
  margin-top: 24px;
}

/* 响应式设计 */
@media (min-width: 768px) {
  .card-content {
    flex-direction: row;
    gap: 40px;
  }
  
  .avatar-section {
    margin-bottom: 0;
    min-width: 200px;
  }
}

@media (max-width: 767px) {
  .page-header-gradient {
    padding: 20px;
  }
  
  .header-icon {
    width: 50px;
    height: 50px;
    font-size: 24px;
  }
  
  .header-text h1 {
    font-size: 24px;
  }
  
  .header-text p {
    font-size: 14px;
  }
}
</style>