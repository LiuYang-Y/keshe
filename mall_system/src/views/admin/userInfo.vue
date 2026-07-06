<template>
  <div class="user-info-container">
    <div class="page-header">
      <h2><el-icon><User /></el-icon> 个人信息</h2>
      <div class="header-description">查看和管理您的个人资料信息</div>
      <div class="tab-info">当前标签页ID: {{ tabId }}</div>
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

    <!-- 个人信息卡片 -->
    <div v-else class="info-section">
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span class="section-title">基本信息</span>
            <el-button type="primary" size="small" @click="handleEdit">
              <el-icon class="mr-2"><Edit /></el-icon>
              {{ isEditing ? '取消编辑' : '编辑信息' }}
            </el-button>
          </div>
        </template>
        
        <div class="profile-container">
          <div class="avatar-container">
            <div class="avatar-wrapper" @click="triggerFileUpload" :class="{ 'clickable': isEditing }">
              <img :src="avatarSrc" alt="用户头像" class="user-avatar" @error="handleImageError">
              <div v-if="isEditing" class="avatar-overlay">
                <el-icon><Upload /></el-icon>
                <div class="upload-text">更换头像</div>
              </div>
              <input 
                type="file" 
                ref="fileInput" 
                class="hidden-input" 
                accept="image/*" 
                @change="handleAvatarChange"
              >
            </div>
            <div class="username">{{ userInfo.username || '未登录' }}</div>
            <div class="role-badge" :class="{'role-admin': userInfo.role === 'admin', 'role-user': userInfo.role === 'user'}">
              {{ userInfo.role === 'admin' ? '管理员' : '普通用户' }}
            </div>
          </div>
          
          <div class="info-form-container">
            <el-form 
              ref="infoForm" 
              :model="userInfo" 
              :disabled="!isEditing" 
              label-width="100px"
              class="user-form"
            >
              <el-form-item label="用户名">
                <el-input v-model="userInfo.username" disabled>
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="姓名">
                <el-input v-model="userInfo.name">
                  <template #prefix><el-icon><UserFilled /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="userInfo.email">
                  <template #prefix><el-icon><Message /></el-icon></template>
                </el-input>
              </el-form-item>
              <el-form-item label="角色">
                <el-input v-model="userInfo.role" disabled>
                  <template #prefix><el-icon><Avatar /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-form>

            <div class="action-buttons" v-if="isEditing">
              <el-button @click="cancelEdit">取消</el-button>
              <el-button type="primary" @click="saveUserInfo">保存修改</el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 修改密码卡片 -->
    <div class="password-section">
      <el-card class="password-card">
        <template #header>
          <div class="card-header">
            <span class="section-title"><el-icon><Key /></el-icon> 修改密码</span>
          </div>
        </template>
        
        <el-form 
          ref="passwordFormRef" 
          :model="passwordForm" 
          :rules="passwordRules" 
          label-width="100px"
          class="password-form"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input 
              v-model="passwordForm.oldPassword" 
              type="password" 
              placeholder="请输入原密码"
              show-password
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="新密码" prop="newPassword">
            <el-input 
              v-model="passwordForm.newPassword" 
              type="password" 
              placeholder="请输入新密码"
              show-password
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input 
              v-model="passwordForm.confirmPassword" 
              type="password" 
              placeholder="请确认新密码"
              show-password
            >
              <template #prefix><el-icon><Check /></el-icon></template>
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="submitPasswordChange">
              <el-icon class="mr-2"><Check /></el-icon> 修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 调试信息卡片 -->
    <div class="debug-section" v-if="showDebugInfo">
      <el-card class="debug-card">
        <template #header>
          <div class="card-header">
            <span class="section-title"><el-icon><InfoFilled /></el-icon> 调试信息</span>
            <el-button type="danger" size="small" @click="showDebugInfo = false">隐藏调试信息</el-button>
          </div>
        </template>
        
        <div class="debug-content">
          <div class="debug-item">
            <div class="debug-label">当前标签页ID:</div>
            <div class="debug-value">{{ tabId }}</div>
          </div>
          
          <div class="debug-item">
            <div class="debug-label">Token (前20位):</div>
            <div class="debug-value">{{ currentToken ? currentToken.substring(0, 20) + '...' : '无token' }}</div>
          </div>
          
          <div class="debug-item">
            <div class="debug-label">当前标签页状态:</div>
            <div class="debug-value">
              <pre>{{ JSON.stringify(userInfo, null, 2) }}</pre>
            </div>
          </div>
          
          <div class="debug-actions">
            <el-button type="primary" @click="refreshDebugInfo">刷新调试信息</el-button>
            <el-button type="warning" @click="clearTabCache">清除当前标签页缓存</el-button>
            <el-button type="success" @click="forceGetUserInfo">强制获取用户信息</el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserInfo, getUserById, updateUserInfo, updatePassword, uploadAvatar } from '@/api/user'
import { User, UserFilled, Message, Edit, Lock, Key, Check, Avatar, Upload, InfoFilled } from '@element-plus/icons-vue'
import { getAvatarUrl } from '@/utils/imageUtils'
import { getTabId, getTokenKey, getUserInfoCacheKey, getUserIdKey } from '@/utils/auth'
import axios from 'axios'

export default {
  name: 'UserInfo',
  components: {
    User,
    UserFilled,
    Message,
    Edit,
    Lock,
    Key,
    Check,
    Avatar,
    Upload,
    InfoFilled
  },
  setup() {
    const userInfo = reactive({
      username: '',
      name: '',
      email: '',
      role: '',
      avatar: ''
    })

    const isEditing = ref(false)
    const infoForm = ref(null)
    const passwordFormRef = ref(null)
    const fileInput = ref(null)
    const loading = ref(true)
    const avatarTimestamp = ref(Date.now())
    
    // 调试相关
    const showDebugInfo = ref(true)
    const currentToken = computed(() => sessionStorage.getItem(tokenKey) || '')

    // 获取当前标签页ID和对应的键名
    const tabId = getTabId();
    const tokenKey = getTokenKey();
    const userInfoCacheKey = getUserInfoCacheKey();
    const userIdKey = getUserIdKey();

    // 头像URL，添加时间戳防止浏览器缓存
    const avatarSrc = computed(() => {
      if (userInfo.avatar) {
        // 确保使用getAvatarUrl处理头像URL
        const avatarUrl = getAvatarUrl(userInfo.avatar);
        console.log('[管理员个人信息] 头像URL:', avatarUrl);
        return `${avatarUrl}?t=${avatarTimestamp.value}`;
      }
      return userAvatar.value;
    })

    const passwordForm = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })

    const passwordRules = {
      oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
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

    // 用户头像 - 使用用户名首字母生成默认头像
    const userAvatar = computed(() => {
      if (!userInfo.username) return 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      
      // 根据用户名生成背景颜色
      const colors = ['#1890ff', '#52c41a', '#722ed1', '#fa8c16', '#eb2f96', '#faad14', '#13c2c2']
      const index = userInfo.username.charCodeAt(0) % colors.length
      
      // 使用用户名首字母创建SVG头像
      const initial = userInfo.username.charAt(0).toUpperCase()
      const color = colors[index]
      
      // 安全的方式创建base64编码
      try {
        const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><rect width="100" height="100" fill="${color}" /><text x="50" y="50" font-family="Arial" font-size="40" font-weight="bold" fill="white" text-anchor="middle" dominant-baseline="central">${initial}</text></svg>`;
        
        // 使用 window.btoa 或回退到简单的URL
        return typeof window !== 'undefined' && window.btoa 
          ? `data:image/svg+xml;base64,${window.btoa(svg)}`
          : `https://ui-avatars.com/api/?name=${initial}&background=${color.replace('#', '')}&color=fff&size=100&font-size=0.5`;
      } catch (e) {
        // 如果 btoa 失败，使用在线服务生成头像
        return `https://ui-avatars.com/api/?name=${initial}&background=${color.replace('#', '')}&color=fff&size=100`;
      }
    })

    // 触发文件选择
    const triggerFileUpload = () => {
      if (!isEditing.value) return
      fileInput.value.click()
    }

    // 处理头像变更
    const handleAvatarChange = async (event) => {
      const file = event.target.files[0]
      if (!file) return
      
      // 检查文件类型
      if (!file.type.includes('image')) {
        ElMessage.error('请上传图片格式的文件')
        return
      }
      
      // 检查文件大小（限制为2MB）
      if (file.size > 2 * 1024 * 1024) {
        ElMessage.error('头像图片不能超过2MB')
        return
      }
      
      try {
        // 获取当前标签页ID
        const tabId = getTabId();
        console.log(`[管理员个人信息] 上传头像, 标签页ID: ${tabId}`);
        
        ElMessage.info('正在上传头像...')
        const response = await uploadAvatar(file)
        
        console.log('头像上传响应:', response);
        
        if (response && response.code === 1 && response.data && response.data.avatarUrl) {
          // 更新本地头像URL和时间戳
          userInfo.avatar = response.data.avatarUrl
          avatarTimestamp.value = Date.now()
          
          // 更新缓存的用户信息
          const userInfoCache = sessionStorage.getItem(userInfoCacheKey);
          if (userInfoCache) {
            try {
              const cachedUserInfo = JSON.parse(userInfoCache);
              cachedUserInfo.avatar = response.data.avatarUrl;
              sessionStorage.setItem(userInfoCacheKey, JSON.stringify(cachedUserInfo));
              console.log('已更新缓存的用户头像信息');
            } catch (e) {
              console.warn('更新缓存的用户头像信息失败:', e);
            }
          }
          
          ElMessage.success('头像上传成功')
        } else {
          ElMessage.error(response?.msg || '头像上传失败，请确认服务器端已保存头像')
        }
      } catch (error) {
        console.error('头像上传失败:', error);
        ElMessage.error('头像上传失败: ' + (error.message || '未知错误'))
      } finally {
        // 重置文件输入
        event.target.value = ''
      }
    }

    // 处理图片加载错误
    const handleImageError = (event) => {
      event.target.src = userAvatar.value;
    }

    // 获取用户信息
    const fetchUserInfo = async () => {
      loading.value = true;
      
      try {
        // 使用标签页ID获取token
        const token = sessionStorage.getItem(tokenKey);
        console.log(`[管理员个人信息] 开始获取管理员信息, 标签页ID: ${tabId}, token前10位: ${token ? token.substring(0, 10) + '...' : '无token'}`);
        
        // 从token中解析用户ID
        let currentUserId = null;
        if (token) {
          try {
            const base64Url = token.split('.')[1];
            if (base64Url) {
              const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
              
              // 使用更安全的方式解码base64
              let jsonPayload;
              try {
                // 优先使用内置的atob函数
                jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
                  return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
                }).join(''));
              } catch (e) {
                // 如果atob失败，尝试使用其他方法
                console.warn('使用atob解码失败，尝试其他方法');
                try {
                  // 使用Base64 API
                  const binary = window.atob(base64);
                  const bytes = new Uint8Array(binary.length);
                  for (let i = 0; i < binary.length; i++) {
                    bytes[i] = binary.charCodeAt(i);
                  }
                  jsonPayload = new TextDecoder().decode(bytes);
                } catch (e2) {
                  console.error('所有解码方法都失败:', e2);
                  throw e2; // 向上传递异常
                }
              }
              
              // 解析JSON
              const payload = JSON.parse(jsonPayload);
              console.log('[管理员个人信息] 从token解析的payload:', payload);
              
              if (payload.claims && payload.claims.claims && payload.claims.claims.id) {
                currentUserId = payload.claims.claims.id;
                console.log('[管理员个人信息] 从token获取到用户ID:', currentUserId);
                
                // 保存ID到sessionStorage
                sessionStorage.setItem(userIdKey, currentUserId);
              }
            }
          } catch (e) {
            console.error('[管理员个人信息] 解析token失败:', e);
          }
        }
        
        // 首先尝试直接获取当前登录用户信息
        try {
          console.log('尝试获取当前标签页的登录用户信息...');
          
          // 构建请求头，确保使用当前标签页的token
          const headers = {
            'Authorization': token,
            'Content-Type': 'application/json',
            'X-Tab-ID': tabId,
            'X-Debug': 'true'
          };
          
          console.log('发送请求头:', headers);
          
          // 如果成功从token解析出用户ID，直接获取该ID的用户信息
          if (currentUserId) {
            console.log(`[管理员个人信息] 直接使用token中的ID获取用户信息: ${currentUserId}`);
            try {
              const response = await axios.get(`/auth/user/${currentUserId}`, { headers });
              console.log('[管理员个人信息] 使用token ID获取用户信息响应:', response);
              
              if (response && response.data) {
                let userData = null;
                
                if (response.data.code === 1 && response.data.data) {
                  userData = response.data.data;
                } else if (response.data.id && response.data.username) {
                  userData = response.data;
                }
                
                if (userData) {
                  console.log(`[管理员个人信息] 使用token ID=${currentUserId}获取的用户信息:`, userData);
                  Object.assign(userInfo, userData);
                  
                  // 缓存用户信息
                  sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData));
                  loading.value = false;
                  return;
                }
              }
            } catch (idError) {
              console.error(`[管理员个人信息] 使用token ID获取用户信息失败:`, idError);
            }
          }
          
          // 如果没有成功用ID获取或没有ID，尝试获取当前用户信息接口
          const response = await axios.get('/auth/user/info', { 
            headers,
            params: {
              tabId: tabId,
              debug: true
            }
          });
          
          console.log('完整响应:', response);
          console.log('响应头:', response.headers);
          console.log('当前标签页用户信息原始响应:', response);
          
          if (response && response.data) {
            console.log('当前标签页用户信息响应data:', response.data);
            
            // 检查响应格式，有些响应可能直接返回数据而不是包装在code和data中
            let userData = null;
            
            if (response.data.code === 1 && response.data.data) {
              // 标准格式: { code: 1, data: {...} }
              userData = response.data.data;
            } else if (response.data.id && response.data.username) {
              // 直接返回用户数据: { id: x, username: '...' }
              userData = response.data;
            }
            
            if (userData) {
              console.log(`====== 标签页[${tabId}]返回的用户信息 ======`, userData);
              Object.assign(userInfo, userData);
              
              // 如果这个响应中有用户ID，保存它以便后续使用
              if (userData.id) {
                try {
                  sessionStorage.setItem(userIdKey, userData.id);
                  console.log('已保存用户ID:', userData.id);
                  
                  // 缓存用户信息
                  sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData));
                  console.log('用户信息已缓存到sessionStorage');
                } catch(e) {
                  console.warn('保存用户信息失败:', e);
                }
              }
              
              loading.value = false;
              return;
            } else {
              console.warn('获取当前标签页用户信息返回的数据格式无效:', response.data);
            }
          } else {
            console.warn('获取当前标签页用户信息无效响应');
          }
        } catch (error) {
          console.error('获取当前标签页用户信息出错:', error);
        }
        
        // 如果直接获取失败，尝试从会话存储获取
        const userInfoCache = sessionStorage.getItem(userInfoCacheKey);
        if (userInfoCache) {
          try {
            const cachedUserInfo = JSON.parse(userInfoCache);
            console.log(`[管理员个人信息] 使用缓存的用户信息, 标签页ID: ${tabId}`);
            Object.assign(userInfo, cachedUserInfo);
            loading.value = false;
            return;
          } catch (error) {
            console.error('解析缓存用户信息失败:', error);
          }
        }
        
        // 尝试通过用户ID获取
        const userId = sessionStorage.getItem(userIdKey);
        if (userId && userId !== currentUserId) { // 如果有存储的ID且不同于token中解析的ID
          try {
            console.log(`[管理员个人信息] 尝试通过缓存ID获取用户信息, ID: ${userId}, 标签页ID: ${tabId}`);
            const headers = {
              'Authorization': token,
              'Content-Type': 'application/json',
              'X-Tab-ID': tabId
            };
            
            try {
              const response = await axios.get(`/auth/user/${userId}`, { headers });
              console.log('通过缓存ID获取用户信息原始响应:', response);
              
              if (response && response.data) {
                let userData = null;
                
                if (response.data.code === 1 && response.data.data) {
                  userData = response.data.data;
                } else if (response.data.id && response.data.username) {
                  userData = response.data;
                }
                
                if (userData) {
                  console.log(`====== 通过缓存ID获取的用户信息 ====== ${userId}`, userData);
                  Object.assign(userInfo, userData);
                  
                  // 缓存用户信息
                  sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userData));
                  loading.value = false;
                  return;
                }
              }
            } catch (idError) {
              console.error(`通过缓存ID获取用户信息请求失败, ID: ${userId}`, idError);
            }
          } catch (error) {
            console.error(`通过缓存ID获取用户信息失败, ID: ${userId}`, error);
          }
        }
        
        // 如果所有尝试都失败，作为最后的尝试，使用API函数
        console.log('作为最后的尝试，使用getUserInfo API...');
        try {
          const loginRes = await getUserInfo();
          console.log('getUserInfo API响应:', loginRes);
          
          if (loginRes && (loginRes.code === 1 && loginRes.data)) {
            console.log('====== 通过API获取的用户信息 ======', loginRes.data);
            Object.assign(userInfo, loginRes.data);
            
            // 缓存用户信息
            if (loginRes.data.id) {
              sessionStorage.setItem(userIdKey, loginRes.data.id);
              sessionStorage.setItem(userInfoCacheKey, JSON.stringify(loginRes.data));
            }
            
            loading.value = false;
            return;
          } else if (loginRes && loginRes.id && loginRes.username) {
            // 处理直接返回用户数据的情况
            console.log('====== 通过API获取的直接用户信息 ======', loginRes);
            Object.assign(userInfo, loginRes);
            
            // 缓存用户信息
            if (loginRes.id) {
              sessionStorage.setItem(userIdKey, loginRes.id);
              sessionStorage.setItem(userInfoCacheKey, JSON.stringify(loginRes));
            }
            
            loading.value = false;
            return;
          }
        } catch (apiError) {
          console.error('getUserInfo API调用失败:', apiError);
        }
        
        // 如果所有方法都失败
        console.error('所有获取用户信息的方法都失败了');
        
        // 尝试创建一个基本的用户对象
        const defaultUser = {
          username: '未知用户',
          name: '未知',
          email: '未知邮箱',
          role: 'admin',
          id: 0
        };
        
        // 检查是否能从token获取基本信息（如果前面没成功解析）
        if (token && !currentUserId) {
          try {
            const base64Url = token.split('.')[1];
            if (base64Url) {
              const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
              
              // 使用更安全的方式解码base64
              let jsonPayload;
              try {
                // 优先使用内置的atob函数
                jsonPayload = decodeURIComponent(atob(base64).split('').map(function(c) {
                  return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
                }).join(''));
              } catch (e) {
                // 如果atob失败，尝试使用其他方法
                console.warn('使用atob解码失败，尝试其他方法');
                try {
                  // 使用Base64 API
                  const binary = window.atob(base64);
                  const bytes = new Uint8Array(binary.length);
                  for (let i = 0; i < binary.length; i++) {
                    bytes[i] = binary.charCodeAt(i);
                  }
                  jsonPayload = new TextDecoder().decode(bytes);
                } catch (e2) {
                  console.error('所有解码方法都失败:', e2);
                  throw e2; // 向上传递异常
                }
              }
              
              // 解析JSON
              const payload = JSON.parse(jsonPayload);
              console.log('从token解析的信息:', payload);
              
              if (payload.claims && payload.claims.claims) {
                const claims = payload.claims.claims;
                if (claims.username) defaultUser.username = claims.username;
                if (claims.name) defaultUser.name = claims.name;
                if (claims.email) defaultUser.email = claims.email;
                if (claims.role) defaultUser.role = claims.role;
                if (claims.id) {
                  defaultUser.id = claims.id;
                  // 再次保存ID以便下次使用
                  sessionStorage.setItem(userIdKey, claims.id);
                }
              }
            }
          } catch (tokenError) {
            console.error('解析token失败:', tokenError);
          }
        }
        
        console.log('使用默认/从token解析的用户信息:', defaultUser);
        Object.assign(userInfo, defaultUser);
        
        // 缓存这个基本用户对象以备后用
        sessionStorage.setItem(userInfoCacheKey, JSON.stringify(defaultUser));
        if (defaultUser.id) {
          sessionStorage.setItem(userIdKey, defaultUser.id);
        }
        
        ElMessage.warning('无法获取完整用户信息，显示基本信息');
      } catch (error) {
        console.error('获取用户信息失败:', error);
        ElMessage.error('获取用户信息出错');
      } finally {
        loading.value = false;
      }
    }

    // 编辑用户信息
    const handleEdit = () => {
      isEditing.value = !isEditing.value
      if (!isEditing.value) {
        fetchUserInfo() // 如果取消编辑，重新获取用户信息
      }
    }

    // 取消编辑
    const cancelEdit = () => {
      isEditing.value = false
      fetchUserInfo() // 重新获取用户信息
    }

    // 保存用户信息
    const saveUserInfo = async () => {
      try {
        // 获取当前标签页ID和token
        const tabId = getTabId();
        const token = sessionStorage.getItem(tokenKey);
        console.log(`[管理员个人信息] 保存用户信息, 标签页ID: ${tabId}, 用户名: ${userInfo.username}, ID: ${userInfo.id}`);
        
        // 确保请求中包含用户ID
        const updateData = { ...userInfo };
        if (!updateData.id) {
          // 如果ID不存在，尝试从sessionStorage获取
          const userId = sessionStorage.getItem(userIdKey);
          if (userId) {
            updateData.id = parseInt(userId);
            console.log(`[管理员个人信息] 从sessionStorage补充用户ID: ${updateData.id}`);
          }
        }
        
        // 使用updateUserInfo API，它已经被修改为使用标签页ID
        const response = await updateUserInfo(updateData);
        console.log('更新用户信息响应:', response);
        
        if (response && response.code === 1) {
          ElMessage.success('个人信息更新成功');
          isEditing.value = false;
          
          // 更新缓存的用户信息
          sessionStorage.setItem(userInfoCacheKey, JSON.stringify(userInfo));
          
          // 更新时间戳以刷新头像
          avatarTimestamp.value = Date.now();
        } else {
          ElMessage.error(response?.msg || '更新失败：未知原因');
        }
      } catch (error) {
        console.error('更新用户信息失败:', error);
        ElMessage.error('更新失败: ' + (error.message || '未知错误'));
      }
    }

    // 修改密码
    const submitPasswordChange = async () => {
      // 首先验证表单
      passwordFormRef.value.validate(async (valid) => {
        if (valid) {
          try {
            // 获取当前标签页ID
            const tabId = getTabId();
            console.log(`[管理员个人信息] 修改密码, 标签页ID: ${tabId}`);
            
            const response = await updatePassword({
              oldPassword: passwordForm.oldPassword,
              newPassword: passwordForm.newPassword
            });
            
            console.log('修改密码响应:', response);
            
            if (response && response.code === 1) {
              ElMessage.success('密码修改成功');
              // 清空表单
              passwordForm.oldPassword = '';
              passwordForm.newPassword = '';
              passwordForm.confirmPassword = '';
              // 重置表单验证状态
              passwordFormRef.value.resetFields();
            } else {
              ElMessage.error(response?.msg || '密码修改失败：未知原因');
            }
          } catch (error) {
            console.error('修改密码失败:', error);
            ElMessage.error(error.message || '密码修改失败');
          }
        } else {
          ElMessage.warning('请正确填写所有密码字段');
          return false;
        }
      });
    }

    // 调试相关方法
    const refreshDebugInfo = () => {
      avatarTimestamp.value = Date.now();
      ElMessage.success('调试信息已刷新');
    }
    
    const clearTabCache = () => {
      // 清除当前标签页的所有缓存
      const keysToRemove = [];
      for (let i = 0; i < sessionStorage.length; i++) {
        const key = sessionStorage.key(i);
        if (key && key.startsWith(tabId)) {
          keysToRemove.push(key);
        }
      }
      
      keysToRemove.forEach(key => {
        sessionStorage.removeItem(key);
        console.log(`已删除缓存项: ${key}`);
      });
      
      ElMessage.success(`已清除 ${keysToRemove.length} 个缓存项`);
    }
    
    const forceGetUserInfo = async () => {
      try {
        loading.value = true;
        await fetchUserInfo();
        ElMessage.success('用户信息已重新获取');
      } catch (error) {
        console.error('强制获取用户信息失败:', error);
        ElMessage.error('获取失败: ' + (error.message || '未知错误'));
      } finally {
        loading.value = false;
      }
    }

    onMounted(() => {
      console.log('后台个人信息页面已挂载，正在获取用户信息...');
      fetchUserInfo();
    })

    return {
      userInfo,
      isEditing,
      infoForm,
      passwordForm,
      passwordRules,
      userAvatar,
      avatarSrc,
      handleEdit,
      cancelEdit,
      saveUserInfo,
      submitPasswordChange,
      passwordFormRef,
      loading,
      fileInput,
      triggerFileUpload,
      handleAvatarChange,
      handleImageError,
      // 调试相关
      showDebugInfo,
      tabId,
      currentToken,
      refreshDebugInfo,
      clearTabCache,
      forceGetUserInfo
    }
  }
}
</script>

<style scoped>
.user-info-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
}

.page-header h2 .el-icon {
  margin-right: 10px;
  color: #667eea;
  font-size: 24px;
}

.header-description {
  color: #718096;
  font-size: 14px;
}

.info-section, 
.password-section {
  margin-bottom: 24px;
}

.info-card, 
.password-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.info-card:hover, 
.password-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  font-size: 18px;
  font-weight: 500;
  color: #2c3e50;
  display: flex;
  align-items: center;
}

.section-title .el-icon {
  margin-right: 8px;
  font-size: 18px;
}

.profile-container {
  display: flex;
  gap: 30px;
}

.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border-right: 1px solid #eee;
}

.avatar-wrapper {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 15px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  border: 3px solid white;
  position: relative;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.username {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.role-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.role-admin {
  background-color: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.role-user {
  background-color: rgba(72, 187, 120, 0.1);
  color: #48bb78;
}

.info-form-container {
  flex: 1;
  padding: 10px 0;
}

.user-form {
  max-width: 600px;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  gap: 10px;
}

.password-form {
  max-width: 600px;
  margin: 0 auto;
}

.mr-2 {
  margin-right: 6px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-container {
    flex-direction: column;
  }
  
  .avatar-container {
    border-right: none;
    border-bottom: 1px solid #eee;
    padding-bottom: 20px;
    margin-bottom: 20px;
  }
}

.clickable {
  cursor: pointer;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
}

.clickable:hover .avatar-overlay {
  opacity: 1;
}

.upload-text {
  font-size: 12px;
  margin-top: 5px;
}

.hidden-input {
  display: none;
}

.loading-container {
  padding: 20px;
  margin-bottom: 24px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

/* 调试信息样式 */
.tab-info {
  margin-top: 4px;
  font-size: 12px;
  color: #999;
}

.debug-section {
  margin-top: 24px;
}

.debug-card {
  margin-bottom: 24px;
  border: 1px dashed #ff6b6b;
}

.debug-content {
  padding: 15px;
}

.debug-item {
  margin-bottom: 15px;
}

.debug-label {
  font-weight: bold;
  margin-bottom: 5px;
  color: #333;
}

.debug-value {
  padding: 8px;
  background-color: #f8f8f8;
  border-radius: 4px;
  font-family: monospace;
  max-height: 200px;
  overflow: auto;
}

.debug-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}

pre {
  margin: 0;
  white-space: pre-wrap;
}
</style>
