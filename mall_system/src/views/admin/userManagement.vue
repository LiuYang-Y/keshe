<template>
  <div class="user-management-container">
    <!-- 统计数据展示 -->
    <div class="stats-section">
      <div class="stat-card">
        <div class="stat-icon user-icon">👥</div>
        <div class="stat-info">
          <div class="stat-number">{{ userStats.total || 0 }}</div>
          <div class="stat-title">总用户数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon admin-icon">👑</div>
        <div class="stat-info">
          <div class="stat-number">{{ userStats.adminCount || 0 }}</div>
          <div class="stat-title">管理员</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon normal-icon">👤</div>
        <div class="stat-info">
          <div class="stat-number">{{ userStats.normalCount || 0 }}</div>
          <div class="stat-title">普通用户</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon disabled-icon">🔒</div>
        <div class="stat-info">
          <div class="stat-number">{{ userStats.disabledCount || 0 }}</div>
          <div class="stat-title">禁用用户</div>
        </div>
      </div>
    </div>
    
    <!-- 搜索和操作栏 -->
    <div class="action-bar">
      <div class="search-form">
        <div class="form-item">
          <label>用户名</label>
          <input 
            type="text" 
            v-model="searchParams.username" 
            placeholder="请输入用户名"
          />
        </div>
        
        <div class="form-item">
          <label>账号状态</label>
          <select v-model="searchParams.status">
            <option value="">全部</option>
            <option value="1">正常</option>
            <option value="0">禁用</option>
          </select>
        </div>
        
        <div class="form-item">
          <label>用户角色</label>
          <select v-model="searchParams.role">
            <option value="">全部</option>
            <option value="admin">管理员</option>
            <option value="user">普通用户</option>
          </select>
        </div>
        
        <div class="form-buttons">
          <button class="btn-search" @click="handleSearch">
            <span class="icon-search">🔍</span> 查询
          </button>
          <button class="btn-reset" @click="handleReset">
            <span class="icon-reset">🔄</span> 重置
          </button>
          <button class="btn-refresh" @click="fetchUserList">
            <span class="icon-refresh">⟳</span> 刷新
          </button>
        </div>
      </div>
      
      <div class="action-buttons">
        <button class="btn-add" @click="handleAdd">
          <span class="icon-add">➕</span> 新增用户
        </button>
      </div>
    </div>
    
    <!-- 用户列表表格 -->
    <div class="users-table-container">
      <table class="users-table">
        <thead>
          <tr>
            <th style="width: 80px">ID</th>
            <th style="width: 80px">头像</th>
            <th style="width: 120px">用户名</th>
            <th style="width: 120px">姓名</th>
            <th style="width: 180px">邮箱</th>
            <th style="width: 100px">角色</th>
            <th style="width: 100px">状态</th>
            <th style="width: 180px">创建时间</th>
            <th style="width: 80px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="9" class="loading-cell">
              <div class="loading-indicator">加载中...</div>
            </td>
          </tr>
          <tr v-else-if="users.length === 0">
            <td colspan="9" class="empty-cell">
              暂无数据
            </td>
          </tr>
          <tr v-else v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>
              <div class="user-avatar">
                <img v-if="user.avatar" :src="user.avatar" alt="用户头像" />
                <span v-else>{{ getInitial(user.username) }}</span>
              </div>
            </td>
            <td>{{ user.username }}</td>
            <td>{{ user.name }}</td>
            <td>{{ user.email }}</td>
            <td>
              <span :class="['role-tag', user.role === 'admin' ? 'role-admin' : 'role-user']">
                {{ user.role === 'admin' ? '管理员' : '普通用户' }}
              </span>
            </td>
            <td>
              <span :class="['status-tag', user.status === 1 ? 'status-active' : 'status-disabled']">
                {{ user.status === 1 ? '正常' : '禁用' }}
              </span>
            </td>
            <td>{{ getDateValue(user) }}</td>
            <td class="action-cell">
              <div class="table-actions">
                <button class="btn-edit" @click="handleEdit(user)">编辑</button>
                <button class="btn-delete" @click="handleDelete(user.id)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 分页器 -->
    <div class="pagination">
      <button 
        class="page-btn" 
        :disabled="currentPage <= 1"
        @click="handlePageChange(currentPage - 1)"
      >
        上一页
      </button>
      
      <div class="page-info">
        <span>{{ currentPage }}</span> / <span>{{ totalPages }}</span>
      </div>
      
      <button 
        class="page-btn" 
        :disabled="currentPage >= totalPages"
        @click="handlePageChange(currentPage + 1)"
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
    
    <!-- 添加/编辑用户对话框 -->
    <div v-if="showUserModal" class="modal-overlay" @click.self="closeUserModal">
      <div class="modal-content user-modal">
        <div class="modal-header">
          <h3>{{ isEdit ? '编辑用户' : '添加用户' }}</h3>
          <button class="btn-close" @click="closeUserModal">&times;</button>
        </div>
        
        <div class="modal-body">
          <div class="form-group" v-if="!isEdit">
            <label>用户名 <span class="required">*</span></label>
            <input type="text" v-model="userForm.username" placeholder="请输入用户名" />
            <div class="form-error" v-if="formErrors.username">{{ formErrors.username }}</div>
          </div>
          
          <div class="form-group" v-if="!isEdit">
            <label>密码 <span class="required">*</span></label>
            <input type="password" v-model="userForm.password" placeholder="请输入密码" />
            <div class="form-error" v-if="formErrors.password">{{ formErrors.password }}</div>
          </div>
          
          <div class="form-group">
            <label>姓名 <span class="required">*</span></label>
            <input type="text" v-model="userForm.name" placeholder="请输入姓名" />
            <div class="form-error" v-if="formErrors.name">{{ formErrors.name }}</div>
          </div>
          
          <div class="form-group">
            <label>邮箱 <span class="required">*</span></label>
            <input type="email" v-model="userForm.email" placeholder="请输入邮箱" />
            <div class="form-error" v-if="formErrors.email">{{ formErrors.email }}</div>
          </div>

          <div class="form-group">
            <label>头像</label>
            <div class="avatar-upload-container">
              <div class="avatar-preview" v-if="avatarPreview || userForm.avatar">
                <img :src="avatarPreview || userForm.avatar" alt="头像预览" />
              </div>
              <div class="upload-actions">
                <button class="btn-upload" @click="handleAvatarUpload">
                  <i class="icon-upload"></i> 上传图片
                </button>
                <input 
                  type="file" 
                  ref="fileInput" 
                  style="display: none"
                  accept="image/*"
                  @change="handleFileChange"
                />
              </div>
            </div>
          </div>

          <div class="form-group">
            <label>角色</label>
            <select v-model="userForm.role">
              <option value="admin">管理员</option>
              <option value="user">普通用户</option>
            </select>
            <div class="form-error" v-if="formErrors.role">{{ formErrors.role }}</div>
          </div>
          
          <div class="form-group">
            <label>状态</label>
            <div class="radio-group">
              <label class="radio-label">
                <input type="radio" v-model="userForm.status" :value="1" />
                <span>正常</span>
              </label>
              <label class="radio-label">
                <input type="radio" v-model="userForm.status" :value="0" />
                <span>禁用</span>
              </label>
            </div>
            <div class="form-error" v-if="formErrors.status">{{ formErrors.status }}</div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn-cancel" @click="closeUserModal">取消</button>
          <button class="btn-save" @click="saveUser">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserListService, getUserStatsService, addUserService, updateUserService, deleteUserService, resetUserPasswordService, updateUserStatusService } from '../../api/userManager'
import { showSuccess, showError, showConfirm } from '../../utils/message'
import { jwtDecode } from 'jwt-decode'
import axios from 'axios'
import { getTabId, getTokenKey, getRoleKey, getUsernameKey } from '@/utils/auth'

// 用户统计数据
const userStats = reactive({
  total: 0,
  adminCount: 0,
  normalCount: 0,
  disabledCount: 0
})

// 用户列表数据
const users = ref([])
const loading = ref(false)

// 分页数据
const currentPage = ref(1)
const pageSize = ref(5)
const totalPages = ref(1)
const total = ref(0)
const customPageSize = ref('5')

// 搜索参数
const searchParams = reactive({
  username: '',
  status: '',
  role: ''
})

// 用户表单
const userForm = reactive({
  id: null,
  username: '',
  password: '',
  name: '',
  email: '',
  role: 'user',
  status: 1,
  avatar: ''
})
const fileInput = ref(null)
const isUploading = ref(false)
const avatarPreview = ref('')

// 表单错误信息
const formErrors = reactive({
  username: '',
  password: '',
  name: '',
  email: '',
  role: '',
  status: ''
})

// 控制用户表单模态框显示
const showUserModal = ref(false)
const isEdit = ref(false)

// 获取用户统计数据
const fetchUserStats = async () => {
  try {
    const response = await getUserStatsService()
    if (response.code === 1) {
      const stats = response.data
      userStats.total = stats.total
      userStats.adminCount = stats.adminCount
      userStats.normalCount = stats.normalCount
      userStats.disabledCount = stats.disabledCount
    }
  } catch (error) {
    console.error('获取用户统计数据失败:', error)
  }
}

// 获取用户列表
const fetchUserList = async () => {
  loading.value = true
  
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      sortBy: 'id',
      sortOrder: 'asc',
      ...searchParams
    }
    
    const response = await getUserListService(params)
    
    if (response.code === 1) {
      const result = response.data
      
      // 获取当前登录用户信息
      let currentUserId = null
      
      // 尝试从sessionStorage不同的键获取当前用户ID
      try {
        // 方法1: 从userInfo对象获取
        const userInfoStr = sessionStorage.getItem(`${getTabId()}_userInfo`)
        if (userInfoStr) {
          const userInfo = JSON.parse(userInfoStr)
          if (userInfo && userInfo.id) {
            currentUserId = parseInt(userInfo.id)
          }
        }
        
        // 方法2: 如果在token中直接解析
        if (!currentUserId) {
          const token = sessionStorage.getItem(getTokenKey())
          if (token) {
            const decoded = jwtDecode(token)
            if (decoded?.claims?.claims?.id) {
              currentUserId = parseInt(decoded.claims.claims.id)
            }
          }
        }
        
        // 方法3: 从用户名匹配
        if (!currentUserId) {
          const currentUsername = sessionStorage.getItem(getUsernameKey())
          if (currentUsername && result.list && result.list.length > 0) {
            const currentUser = result.list.find(user => user.username === currentUsername)
            if (currentUser) {
              currentUserId = currentUser.id
            }
          }
        }
        
        console.log('当前登录用户ID:', currentUserId)
      } catch (e) {
        console.error('获取当前用户ID时出错:', e)
      }
      
      // 判断是否进行了搜索
      const isSearching = searchParams.username || searchParams.status || searchParams.role
      
      // 如果在搜索，显示所有用户包括当前用户
      // 如果没有搜索，过滤掉当前登录用户
      let filteredUsers = result.list
      if (currentUserId && !isSearching) {
        filteredUsers = result.list.filter(user => user.id !== currentUserId)
      }
      
      users.value = filteredUsers.sort((a, b) => a.id - b.id)
      
      // 调整总数和总页数（如果在常规模式过滤了当前用户）
      const filteredTotal = (currentUserId && !isSearching && filteredUsers.length < result.list.length) ? 
                           result.total - 1 : result.total
      total.value = filteredTotal >= 0 ? filteredTotal : 0
      totalPages.value = Math.ceil(total.value / pageSize.value) || 1
    } else {
      showError(response.msg || '获取用户列表失败')
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    showError('获取用户列表失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 获取用户的日期值，尝试多种可能的字段名
const getDateValue = (user) => {
  // 可能的日期字段名称
  const dateFields = [
    'createTime', 'createAt', 'createDate', 'gmtCreate', 
    'createdTime', 'createdAt', 'createdDate', 'created',
    'createTimestamp', 'registerTime', 'registerDate', 'gmtCreated',
    'ctime', 'time', 'date'
  ]
  
  // 尝试找到有效的日期字段
  for (const field of dateFields) {
    if (user[field]) {
      return formatDate(user[field])
    }
  }
  
  return '-'
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  
  try {
    // 创建日期对象
    const date = new Date(dateStr)
    
    if (isNaN(date.getTime())) {
      console.warn('无效的日期格式:', dateStr)
      return '-'
    }
    
    // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
    const correctedDate = new Date(date.getTime() - 8 * 60 * 60 * 1000)
    
    // 格式化为"年-月-日 时:分"格式
    return `${correctedDate.getFullYear()}-${String(correctedDate.getMonth() + 1).padStart(2, '0')}-${String(correctedDate.getDate()).padStart(2, '0')} ${String(correctedDate.getHours()).padStart(2, '0')}:${String(correctedDate.getMinutes()).padStart(2, '0')}`
  } catch (error) {
    console.error('日期格式化错误:', error)
    return '-'
  }
}

// 搜索用户
const handleSearch = () => {
  currentPage.value = 1
  fetchUserList()
}

// 重置搜索表单
const handleReset = () => {
  searchParams.username = ''
  searchParams.status = ''
  searchParams.role = ''
  handleSearch()
}

// 分页事件处理
const handlePageChange = (page) => {
  currentPage.value = page
  fetchUserList()
}

// 每页显示数量变化处理
const handlePageSizeChange = () => {
  currentPage.value = 1;
  customPageSize.value = pageSize.value.toString();
  fetchUserList();
}

// 处理自定义每页显示数量
const handleCustomPageSize = () => {
  const newSize = parseInt(customPageSize.value);
  if (!isNaN(newSize) && newSize > 0 && newSize <= 100) {
    pageSize.value = newSize;
    currentPage.value = 1;
    fetchUserList();
  } else {
    showError('请输入1-100之间的数字');
    customPageSize.value = pageSize.value.toString();
  }
}

// 添加用户
const handleAdd = () => {
  isEdit.value = false
  resetUserForm()
  resetFormErrors()
  showUserModal.value = true
}

// 编辑用户
const handleEdit = (user) => {
  isEdit.value = true
  userForm.id = user.id
  userForm.username = user.username
  userForm.name = user.name
  userForm.email = user.email
  userForm.role = user.role
  userForm.status = user.status
  userForm.avatar = user.avatar || ''
  avatarPreview.value = ''
  
  resetFormErrors()
  showUserModal.value = true
}

// 删除用户
const handleDelete = async (userId) => {
  try {
    await showConfirm('确定要删除此用户吗？此操作不可撤销！')
    
    const response = await deleteUserService(userId)
    
    if (response.code === 1) {
      showSuccess('用户删除成功')
      // 重新加载数据
      fetchUserList()
      fetchUserStats()
    } else {
      showError(response.msg || '删除用户失败')
    }
  } catch (error) {
    if (error === 'cancel') return
    
    console.error('删除用户失败:', error)
    showError('删除用户失败，请稍后重试')
  }
}

// 重置用户表单
const resetUserForm = () => {
  userForm.id = null
  userForm.username = ''
  userForm.password = ''
  userForm.name = ''
  userForm.email = ''
  userForm.role = 'user'
  userForm.status = 1
  userForm.avatar = ''
  avatarPreview.value = ''
}

// 重置表单错误
const resetFormErrors = () => {
  Object.keys(formErrors).forEach(key => {
    formErrors[key] = ''
  })
}

// 关闭用户模态框
const closeUserModal = () => {
  showUserModal.value = false
  resetUserForm()
}

// 保存用户
const saveUser = async () => {
  // 表单验证
  if (!validateUserForm()) {
    return
  }
  
  try {
    let response
    
    if (isEdit.value) {
      // 编辑用户
      const updateData = {
        id: userForm.id,
        name: userForm.name,
        email: userForm.email,
        role: userForm.role,
        status: userForm.status,
        avatar: userForm.avatar
      }
      
      response = await updateUserService(updateData)
    } else {
      // 添加用户
      response = await addUserService({ 
        username: userForm.username,
        password: userForm.password,
        name: userForm.name,
        email: userForm.email,
        role: userForm.role,
        status: userForm.status,
        avatar: userForm.avatar
      })
    }
    
    if (response.code === 1) {
      showSuccess(isEdit.value ? '用户更新成功' : '用户添加成功')
      closeUserModal()
      fetchUserList()
      fetchUserStats()
    } else {
      showError(response.msg || (isEdit.value ? '更新用户失败' : '添加用户失败'))
    }
  } catch (error) {
    console.error(isEdit.value ? '更新用户失败:' : '添加用户失败:', error)
    showError(isEdit.value ? '更新用户失败，请稍后重试' : '添加用户失败，请稍后重试')
  }
}

// 表单验证
const validateUserForm = () => {
  let isValid = true
  resetFormErrors()
  
  if (!userForm.username.trim()) {
    formErrors.username = '用户名不能为空'
    isValid = false
  }
  
  if (!isEdit.value && !userForm.password) {
    formErrors.password = '密码不能为空'
    isValid = false
  }
  
  if (!userForm.name.trim()) {
    formErrors.name = '姓名不能为空'
    isValid = false
  }
  
  if (!userForm.email.trim()) {
    formErrors.email = '邮箱不能为空'
    isValid = false
  } else {
    // 邮箱格式验证
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(userForm.email)) {
      formErrors.email = '邮箱格式不正确'
      isValid = false
    }
  }
  
  if (!userForm.role) {
    formErrors.role = '请选择用户角色'
    isValid = false
  }
  
  return isValid
}

// 获取用户名首字母（用于头像显示）
const getInitial = (username) => {
  if (!username) return '用';
  return username.charAt(0).toUpperCase();
}

// 上传头像
const handleAvatarUpload = () => {
  fileInput.value.click()
}

// 处理文件选择
const handleFileChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    showError('请选择图片文件')
    return
  }
  
  // 验证文件大小（限制为2MB）
  if (file.size > 2 * 1024 * 1024) {
    showError('图片大小不能超过2MB')
    return
  }
  
  // 设置本地预览
  avatarPreview.value = URL.createObjectURL(file)
  
  try {
    isUploading.value = true
    
    // 构造FormData对象
    const formData = new FormData()
    formData.append('file', file)
    
    // 调用上传API
    const response = await axios.post('/auth/upload/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.data.code === 1 && response.data.data && response.data.data.avatarUrl) {
      // 更新头像URL
      userForm.avatar = response.data.data.avatarUrl
      showSuccess('头像上传成功')
    } else {
      showError(response.data.msg || '头像上传失败，请确认服务器端已保存头像')
      // 还原预览
      avatarPreview.value = ''
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    showError('头像上传失败，请稍后重试')
    // 还原预览
    avatarPreview.value = ''
  } finally {
    isUploading.value = false
    // 清空文件输入，确保可以再次选择相同文件
    event.target.value = ''
  }
}

// 初始化
onMounted(() => {
  // 先检查是否已登录且是管理员
  const token = sessionStorage.getItem(getTokenKey())
  const role = sessionStorage.getItem(getRoleKey())
  
  if (!token || role !== 'admin') {
    showError('您不是管理员，无法访问此页面')
    return
  }
  
  fetchUserStats().catch(err => {
    console.error('获取用户统计数据失败:', err)
  })
  
  fetchUserList().catch(err => {
    console.error('获取用户列表失败:', err)
  })
})
</script>

<style scoped>
/* 用户管理容器 */
.user-management-container {
  padding: 0;
  width: 100%;
}

/* 统计卡片样式 */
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

.user-icon {
  background-color: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.admin-icon {
  background-color: rgba(246, 173, 85, 0.1);
  color: #f6ad55;
}

.normal-icon {
  background-color: rgba(72, 187, 120, 0.1);
  color: #48bb78;
}

.disabled-icon {
  background-color: rgba(229, 62, 62, 0.1);
  color: #e53e3e;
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

.stat-title {
  font-size: 14px;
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

.form-item input, .form-item select {
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  font-size: 14px;
}

.form-item input:focus, .form-item select:focus {
  border-color: #667eea;
  outline: none;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

.form-buttons {
  display: flex;
  gap: 10px;
}

.action-buttons {
  display: flex;
  align-items: flex-end;
  margin-left: 20px;
}

button {
  padding: 8px 16px;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.3s, transform 0.3s;
}

.btn-search {
  background-color: #667eea;
  color: white;
}

.btn-search:hover {
  background-color: #5a6fd6;
}

.btn-reset, .btn-refresh {
  background-color: #cbd5e0;
  color: #4a5568;
}

.btn-reset:hover, .btn-refresh:hover {
  background-color: #a0aec0;
}

.btn-add {
  background-color: #48bb78;
  color: white;
}

.btn-add:hover {
  background-color: #38a169;
}

.icon-search, .icon-reset, .icon-refresh, .icon-add {
  margin-right: 5px;
}

/* 表格样式 */
.users-table-container {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow-x: auto;
}

.users-table {
  width: 100%;
  border-collapse: collapse;
}

.users-table th, .users-table td {
  padding: 12px 15px;
  text-align: left;
}

.users-table th {
  background-color: #f8fafc;
  font-weight: 600;
  color: #4a5568;
  border-bottom: 1px solid #e2e8f0;
}

.users-table td {
  border-bottom: 1px solid #edf2f7;
}

.users-table tbody tr:hover {
  background-color: #f8fafc;
}

.loading-cell, .empty-cell {
  text-align: center;
  padding: 50px !important;
  color: #a0aec0;
}

.loading-indicator {
  display: inline-block;
  position: relative;
}

.table-actions {
  display: flex;
  gap: 5px;
}

.btn-edit, .btn-delete {
  padding: 5px 10px;
  font-size: 12px;
}

.btn-edit {
  background-color: #4299e1;
  color: white;
}

.btn-edit:hover {
  background-color: #3182ce;
}

.btn-delete {
  background-color: #f56565;
  color: white;
}

.btn-delete:hover {
  background-color: #e53e3e;
}

.role-tag, .status-tag {
  display: inline-block;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.role-admin {
  background-color: #feebc8;
  color: #7b341e;
}

.role-user {
  background-color: #bee3f8;
  color: #2a4365;
}

.status-active {
  background-color: #c6f6d5;
  color: #22543d;
}

.status-disabled {
  background-color: #fed7d7;
  color: #822727;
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
  background-color: #edf2f7;
  color: #4a5568;
  padding: 8px 15px;
}

.page-btn:hover:not(:disabled) {
  background-color: #e2e8f0;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #4a5568;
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
.modal-overlay {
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
  animation: fadeIn 0.3s;
}

.modal-content {
  width: 500px;
  max-width: 90%;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
  animation: slideIn 0.3s;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #e2e8f0;
}

.modal-header h3 {
  margin: 0;
  color: #2d3748;
}

.btn-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #a0aec0;
}

.btn-close:hover {
  color: #4a5568;
}

.modal-body {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #4a5568;
}

.form-group input, .form-group select {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  font-size: 14px;
}

.form-group input:focus, .form-group select:focus {
  border-color: #667eea;
  outline: none;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

.form-error {
  color: #e53e3e;
  font-size: 12px;
  margin-top: 5px;
}

.radio-group {
  display: flex;
  gap: 20px;
}

.radio-label {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.radio-label input {
  margin-right: 8px;
  width: auto;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 15px 20px;
  border-top: 1px solid #e2e8f0;
}

.btn-cancel {
  background-color: #e2e8f0;
  color: #4a5568;
}

.btn-cancel:hover {
  background-color: #cbd5e0;
}

.btn-save {
  background-color: #667eea;
  color: white;
}

.btn-save:hover {
  background-color: #5a6fd6;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideIn {
  from { transform: translateY(-50px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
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
  
  .form-buttons, .action-buttons {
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

/* 用户头像样式 */
.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: linear-gradient(135deg, #00bcd4, #007bb6);
  color: white;
  font-size: 16px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
  overflow: hidden;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-upload-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  margin-top: 10px;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #e0e0e0;
  margin: 0 auto;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  width: 100%;
}

.btn-upload {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 15px;
  background-color: #f0f0f0;
  color: #1890ff;
  border: 1px dashed #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-upload:hover {
  background-color: #e6f7ff;
  border-color: #1890ff;
}

.icon-upload:before { content: "📤"; }
</style>
