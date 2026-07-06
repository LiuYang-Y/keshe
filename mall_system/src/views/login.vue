<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>京特卖商城</h1>
        <p class="subtitle">欢迎使用我们的商城系统</p>
      </div>
      
      <!-- 账号密码登录 -->
      <div v-if="activeTab === 'login'" class="tab-content">
        <div class="form-group input-with-icon">
          <i class="icon-user"></i>
          <input 
            type="text" 
            v-model="loginForm.username" 
            placeholder="请输入用户名"
          />
        </div>
        
        <div class="form-group input-with-icon">
          <i class="icon-lock"></i>
          <input 
            type="password" 
            v-model="loginForm.password" 
            placeholder="请输入密码"
          />
        </div>
        
        <div class="login-options">
          <div class="login-links">
            <a href="#" @click.prevent="switchTab('forget')" class="forget-link">忘记密码?</a>
          </div>
        </div>
        
        <div v-if="loginError" class="error-message">{{ loginError }}</div>
        
        <button class="btn-login" @click="handleLogin">
          <i class="icon-login"></i> 立即登录
        </button>
        
        <div class="bottom-links">
          <div class="email-login-link">
            <a href="#" @click.prevent="switchTab('code-login')">邮箱验证码登录</a>
          </div>
          <div class="register-link">
            <a href="#" @click.prevent="switchTab('register')">立即注册</a>
          </div>
        </div>
        
        <div class="multi-login-tip">
          <i class="icon-info"></i>
          <span>提示：您可以通过<a href="#" @click.prevent="openNewTab">打开新标签页</a>来同时登录多个账号</span>
        </div>
      </div>
      
      <!-- 用户注册 -->
      <div v-if="activeTab === 'register'" class="tab-content">
        <div class="tab-header">
          <h2>用户注册</h2>
          <a href="#" @click.prevent="switchTab('login')" class="back-link">返回登录</a>
        </div>

        <div class="form-row">
          <div class="form-group input-with-icon">
            <i class="icon-user"></i>
            <input 
              type="text" 
              v-model="registerForm.username" 
              placeholder="请输入用户名"
            />
          </div>
          
          <div class="form-group input-with-icon">
            <i class="icon-user"></i>
            <input 
              type="text" 
              v-model="registerForm.name" 
              placeholder="请输入姓名"
            />
          </div>
        </div>
        
        <div class="form-group input-with-icon">
          <i class="icon-email"></i>
          <input 
            type="email" 
            v-model="registerForm.email" 
            placeholder="请输入邮箱"
          />
        </div>

        <div class="form-group">
          <label class="avatar-label">头像</label>
          <div class="avatar-upload">
            <div class="avatar-preview" v-if="avatarPreview">
              <img :src="avatarPreview" alt="头像预览" />
            </div>
            <div class="upload-btn" @click="triggerFileInput">
              <i class="icon-image"></i> 上传头像
            </div>
            <input 
              type="file" 
              ref="avatarInput" 
              style="display: none" 
              accept="image/*"
              @change="handleAvatarChange"
            />
          </div>
        </div>
        
        <div class="form-row">
          <div class="form-group input-with-icon">
            <i class="icon-lock"></i>
            <input 
              type="password" 
              v-model="registerForm.password" 
              placeholder="请输入密码"
            />
          </div>
          
          <div class="form-group input-with-icon">
            <i class="icon-lock"></i>
            <input 
              type="password" 
              v-model="registerForm.confirmPassword" 
              placeholder="请确认密码"
            />
          </div>
        </div>
        
        <div v-if="registerError" class="error-message">{{ registerError }}</div>
        
        <button class="btn-login" @click="handleRegister">
          <i class="icon-register"></i> 立即注册
        </button>
      </div>
      
      <!-- 验证码登录 -->
      <div v-if="activeTab === 'code-login'" class="tab-content">
        <div class="tab-header">
          <h2>邮箱验证码登录</h2>
          <a href="#" @click.prevent="switchTab('login')" class="back-link">返回登录</a>
        </div>

        <div class="form-group input-with-icon">
          <i class="icon-email"></i>
          <input 
            type="email" 
            v-model="codeLoginForm.email" 
            placeholder="请输入邮箱"
          />
        </div>
        
        <div class="form-group code-group">
          <div class="input-with-icon">
            <i class="icon-code"></i>
            <input 
              type="text" 
              v-model="codeLoginForm.code" 
              placeholder="请输入验证码"
            />
          </div>
          <button 
            :disabled="sendCodeCounter > 0" 
            class="btn-code" 
            @click="sendLoginCode"
          >
            {{ sendCodeCounter > 0 ? `${sendCodeCounter}s` : '获取验证码' }}
          </button>
        </div>
        
        <div v-if="codeLoginError" class="error-message">{{ codeLoginError }}</div>
        
        <button class="btn-login" @click="handleCodeLogin">
          <i class="icon-login"></i> 验证码登录
        </button>
      </div>
      
      <!-- 忘记密码 -->
      <div v-if="activeTab === 'forget'" class="tab-content">
        <div class="tab-header">
          <h2>找回密码</h2>
          <a href="#" @click.prevent="switchTab('login')" class="back-link">返回登录</a>
        </div>

        <div class="form-group input-with-icon">
          <i class="icon-email"></i>
          <input 
            type="email" 
            v-model="forgetForm.email" 
            placeholder="请输入注册邮箱"
          />
        </div>
        
        <div class="form-group code-group">
          <div class="input-with-icon">
            <i class="icon-code"></i>
            <input 
              type="text" 
              v-model="forgetForm.code" 
              placeholder="请输入验证码"
            />
          </div>
          <button 
            :disabled="forgotCodeCounter > 0" 
            class="btn-code" 
            @click="sendForgetCode"
          >
            {{ forgotCodeCounter > 0 ? `${forgotCodeCounter}s` : '获取验证码' }}
          </button>
        </div>
        
        <div class="form-row">
          <div class="form-group input-with-icon">
            <i class="icon-lock"></i>
            <input 
              type="password" 
              v-model="forgetForm.newPassword" 
              placeholder="请输入新密码"
            />
          </div>
          
          <div class="form-group input-with-icon">
            <i class="icon-lock"></i>
            <input 
              type="password" 
              v-model="forgetForm.confirmPassword" 
              placeholder="请确认新密码"
            />
          </div>
        </div>
        
        <div v-if="forgetError" class="error-message">{{ forgetError }}</div>
        
        <button class="btn-login" @click="handleResetPassword">
          <i class="icon-refresh"></i> 重置密码
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { login, register, sendLoginCode as sendLoginCodeApi, loginWithCode, sendResetPasswordCode, resetPassword } from '../api/auth'
import { showSuccess, showError } from '../utils/message'
import { handleLoginSuccess } from '../utils/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()

// 账号密码登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

// 注册表单
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  name: '',
  email: '',
  avatar: ''
})

// 验证码登录表单
const codeLoginForm = reactive({
  email: '',
  code: ''
})

// 忘记密码表单
const forgetForm = reactive({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

// 错误信息
const loginError = ref('')
const registerError = ref('')
const codeLoginError = ref('')
const forgetError = ref('')

// 当前激活的标签
const activeTab = ref('login')

// 验证码按钮倒计时
const sendCodeCounter = ref(0)
const forgotCodeCounter = ref(0)

const avatarInput = ref(null)
const avatarPreview = ref('')
const avatarFile = ref(null)
const isUploading = ref(false)

// 切换标签
const switchTab = (tab) => {
  activeTab.value = tab
  // 重置错误信息
  loginError.value = ''
  registerError.value = ''
  codeLoginError.value = ''
  forgetError.value = ''
}

// 触发文件选择
const triggerFileInput = () => {
  avatarInput.value.click()
}

// 处理头像选择
const handleAvatarChange = (event) => {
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
  
  // 设置预览
  avatarFile.value = file
  const reader = new FileReader()
  reader.onload = (e) => {
    avatarPreview.value = e.target.result
  }
  reader.readAsDataURL(file)
}

// 账号密码登录
const handleLogin = async () => {
  try {
    loginError.value = ''
    
    if (!loginForm.username || !loginForm.password) {
      loginError.value = '用户名和密码不能为空'
      return
    }

    // 使用pinia中的login方法
    const userStore = useUserStore()
    await userStore.login(loginForm.username, loginForm.password)
  } catch (error) {
    console.error('登录失败', error)
    loginError.value = error.message || '登录失败，请检查用户名和密码'
  }
}

// 注册
const handleRegister = async () => {
  try {
    registerError.value = ''
    
    // 表单验证
    if (!registerForm.username || !registerForm.password || !registerForm.confirmPassword || 
        !registerForm.name || !registerForm.email) {
      registerError.value = '请填写所有必填项'
      return
    }
    
    if (registerForm.password !== registerForm.confirmPassword) {
      registerError.value = '两次输入的密码不一致'
      return
    }
    
    // 邮箱格式验证
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(registerForm.email)) {
      registerError.value = '邮箱格式不正确'
      return
    }
    
    // 确保密码非空
    if (!registerForm.password || registerForm.password.trim() === '') {
      registerError.value = '密码不能为空'
      return
    }
    
    // 准备注册数据
    let registerData
    
    // 如果有头像文件，使用FormData
    if (avatarFile.value) {
      registerData = new FormData()
      
      // 添加用户信息到FormData - 确保所有字段都正确添加并且值不为空
      if (registerForm.username) registerData.append('username', registerForm.username)
      if (registerForm.password) registerData.append('password', registerForm.password)
      if (registerForm.name) registerData.append('name', registerForm.name)
      if (registerForm.email) registerData.append('email', registerForm.email)
      
      // 添加头像文件
      registerData.append('avatarFile', avatarFile.value) // 使用avatarFile字段名匹配后端controller
    } else {
      // 无头像，使用普通JSON对象
      registerData = {
        username: registerForm.username,
        password: registerForm.password,
        name: registerForm.name,
        email: registerForm.email
      }
    }
    
    // 打印日志以验证数据（不打印密码明文）
    const logData = {...registerData}
    if (!(registerData instanceof FormData)) {
      logData.password = '******'
    }
    console.log('注册数据:', avatarFile.value ? 'FormData包含头像' : logData)
    
    try {
      // 使用统一的register函数处理注册
      const response = await register(registerData)
      
      // 添加对response和response.data的空值检查
      if (!response || !response.data) {
        registerError.value = '注册失败：服务器返回数据无效'
        console.error('注册失败：服务器返回数据无效', response)
        return
      }
      
      // 修正：直接判断response的code，无需判断data.code
      if (response.code === 1) {
        showSuccess('注册成功，请登录')
        // 清空表单
        Object.keys(registerForm).forEach(key => {
          registerForm[key] = ''
        })
        avatarPreview.value = ''
        avatarFile.value = null
        // 跳转到登录页
        switchTab('login')
      } else {
        registerError.value = response.msg || '注册失败'
      }
    } catch (error) {
      console.error('注册失败', error)
      registerError.value = error.response?.data?.msg || '注册失败，请稍后重试'
    }
  } catch (error) {
    console.error('注册失败', error)
    registerError.value = error.response?.data?.msg || '注册失败，请稍后重试'
  }
}

// 发送登录验证码
const sendLoginCode = async () => {
  try {
    codeLoginError.value = ''
    
    if (!codeLoginForm.email) {
      codeLoginError.value = '请输入邮箱'
      return
    }
    
    // 邮箱格式验证
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(codeLoginForm.email)) {
      codeLoginError.value = '邮箱格式不正确'
      return
    }
    
    const response = await sendLoginCodeApi(codeLoginForm.email)
    
    if (response.data.code === 1) {
      showSuccess('验证码已发送，请查收邮件')
      // 开始倒计时
      sendCodeCounter.value = 60
      const timer = setInterval(() => {
        sendCodeCounter.value--
        if (sendCodeCounter.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
    } else {
      codeLoginError.value = response.data.msg || '发送验证码失败'
    }
  } catch (error) {
    console.error('发送验证码失败', error)
    codeLoginError.value = error.response?.data?.msg || '发送验证码失败，请稍后重试'
  }
}

// 验证码登录
const handleCodeLogin = async () => {
  try {
    codeLoginError.value = ''
    
    if (!codeLoginForm.email || !codeLoginForm.code) {
      codeLoginError.value = '邮箱和验证码不能为空'
      return
    }
    
    // 使用pinia中的验证码登录方法
    const userStore = useUserStore()
    await userStore.loginWithCode(codeLoginForm.email, codeLoginForm.code)
  } catch (error) {
    console.error('验证码登录失败', error)
    codeLoginError.value = error.message || '验证码登录失败，请稍后重试'
  }
}

// 发送重置密码验证码
const sendForgetCode = async () => {
  try {
    forgetError.value = ''
    
    if (!forgetForm.email) {
      forgetError.value = '请输入邮箱'
      return
    }
    
    // 邮箱格式验证
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(forgetForm.email)) {
      forgetError.value = '邮箱格式不正确'
      return
    }
    
    const response = await sendResetPasswordCode(forgetForm.email)
    
    if (response.data.code === 1) {
      showSuccess('验证码已发送，请查收邮件')
      // 开始倒计时
      forgotCodeCounter.value = 60
      const timer = setInterval(() => {
        forgotCodeCounter.value--
        if (forgotCodeCounter.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
    } else {
      forgetError.value = response.data.msg || '发送验证码失败'
    }
  } catch (error) {
    console.error('发送验证码失败', error)
    forgetError.value = error.response?.data?.msg || '发送验证码失败，请稍后重试'
  }
}

// 重置密码
const handleResetPassword = async () => {
  try {
    forgetError.value = ''
    
    if (!forgetForm.email || !forgetForm.code || !forgetForm.newPassword || !forgetForm.confirmPassword) {
      forgetError.value = '请填写所有必填项'
      return
    }
    
    if (forgetForm.newPassword !== forgetForm.confirmPassword) {
      forgetError.value = '两次输入的密码不一致'
      return
    }
    
    const response = await resetPassword(forgetForm.email, forgetForm.code, forgetForm.newPassword)
    
    if (response.data.code === 1) {
      showSuccess('密码重置成功，请登录')
      // 清空表单
      Object.keys(forgetForm).forEach(key => {
        forgetForm[key] = ''
      })
      // 跳转到登录页
      switchTab('login')
    } else {
      forgetError.value = response.data.msg || '密码重置失败'
    }
  } catch (error) {
    console.error('密码重置失败', error)
    forgetError.value = error.response?.data?.msg || '密码重置失败，请稍后重试'
  }
}

// 打开新标签页并加载登录页面
const openNewTab = () => {
  // 创建一个新的标签页ID
  const newTabId = 'tab_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
  
  // 生成带有特殊参数的URL，指示应该创建新的标签页ID
  const loginUrl = `${window.location.origin}${window.location.pathname}#/login?new_tab=true&tab_id=${newTabId}`;
  window.open(loginUrl, '_blank');
}
</script>

<style scoped>
/* 登录页整体样式 */
.login-container {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea, #764ba2);
  padding: 20px;
}

.login-box {
  position: relative;
  width: 500px;
  max-width: 100%;
  background-color: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.3);
  padding: 40px;
  z-index: 10;
  transition: all 0.3s ease;
  overflow: hidden;
}

.login-box:hover {
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
}

/* 登录框头部 */
.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  color: #2c3e50;
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.subtitle {
  color: #7a7a7a;
  font-size: 16px;
}

/* 标签头部 */
.tab-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(0,0,0,0.1);
}

.tab-header h2 {
  font-size: 18px;
  color: #667eea;
  margin: 0;
}

.back-link {
  color: #7a7a7a;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.back-link:hover {
  color: #667eea;
}

/* 表单内容 */
.tab-content {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.form-row {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 20px;
  width: 100%;
}

.input-with-icon {
  position: relative;
}

.input-with-icon i {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #7a7a7a;
  font-size: 18px;
}

/* 使用图标字体的兼容方案 */
.icon-user:before { content: "👤"; }
.icon-lock:before { content: "🔒"; }
.icon-email:before { content: "✉️"; }
.icon-code:before { content: "🔑"; }
.icon-register:before { content: "📝"; }
.icon-login:before { content: "➡️"; }
.icon-refresh:before { content: "🔄"; }
.icon-image:before { content: "🖼️"; }

input {
  width: 100%;
  padding: 15px 15px 15px 40px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 15px;
  color: #2c3e50;
  transition: all 0.3s;
}

input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
  outline: none;
}

/* 验证码输入框 */
.code-group {
  display: flex;
  gap: 10px;
}

.code-group .input-with-icon {
  flex: 1;
}

.btn-code {
  width: 130px;
  padding: 0 10px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(to right, #667eea, #764ba2);
  color: white;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-code:hover {
  background: linear-gradient(to right, #5a70d6, #6840a0);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(106, 72, 168, 0.3);
}

.btn-code:disabled {
  background: #cccccc;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 登录选项 */
.login-options {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
}

.forget-link {
  color: #7a7a7a;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.forget-link:hover {
  color: #667eea;
}

/* 错误信息 */
.error-message {
  color: #e74c3c;
  margin-bottom: 15px;
  background-color: rgba(231, 76, 60, 0.1);
  padding: 10px;
  border-radius: 5px;
  font-size: 14px;
}

/* 登录按钮 */
.btn-login {
  width: 100%;
  padding: 15px 0;
  margin-top: 10px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(to right, #667eea, #764ba2);
  color: white;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.btn-login:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(106, 72, 168, 0.3);
}

.btn-login:active {
  transform: translateY(0);
  box-shadow: 0 4px 12px rgba(106, 72, 168, 0.2);
}

/* 底部链接 */
.bottom-links {
  display: flex;
  flex-direction: column;
  margin-top: 30px;
  text-align: center;
}

.email-login-link {
  margin-bottom: 10px;
}

.email-login-link a,
.register-link a {
  color: #667eea;
  text-decoration: none;
  font-size: 15px;
  transition: all 0.3s;
  padding: 5px 10px;
  border-radius: 4px;
}

.email-login-link a:hover,
.register-link a:hover {
  background-color: rgba(102, 126, 234, 0.1);
}

.register-link a {
  font-weight: 600;
}

/* 响应式调整 */
@media (max-width: 600px) {
  .login-container {
    padding: 15px;
  }
  
  .login-box {
    padding: 30px 20px;
    width: 100%;
  }
  
  .form-row {
    flex-direction: column;
    gap: 0;
  }
  
  .login-options {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
}

/* 头像上传样式 */
.avatar-label {
  display: block;
  margin-bottom: 8px;
  color: #7a7a7a;
  font-size: 14px;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #e0e0e0;
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-btn {
  width: 100%;
  padding: 10px;
  border: 1px dashed #e0e0e0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background-color: #f8f8f8;
}

.upload-btn:hover {
  border-color: #667eea;
  background-color: rgba(102, 126, 234, 0.1);
}

.multi-login-tip {
  margin-top: 15px;
  font-size: 12px;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.multi-login-tip .icon-info {
  margin-right: 5px;
  color: #1890ff;
}

.multi-login-tip a {
  color: #1890ff;
  margin: 0 3px;
  text-decoration: underline;
}
</style>
