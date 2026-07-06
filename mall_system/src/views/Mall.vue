<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const username = ref('')

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  router.push('/login')
}

onMounted(() => {
  // Check if user is authenticated as a user
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  
  if (!token || role !== 'user') {
    router.push('/login')
    return
  }
  
  // 获取用户名
  username.value = localStorage.getItem('username') || '用户'
})
</script>

<template>
  <div class="mall-container">
    <div class="mall-header">
      <h1>商城主页</h1>
      <div class="user-info">
        <span>欢迎，{{ username }}</span>
        <button @click="logout" class="btn-logout">退出登录</button>
      </div>
    </div>
    
    <div class="mall-content">
      <p>这是商城主页，普通用户登录后的界面</p>
    </div>
  </div>
</template>

<style scoped>
.mall-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8f9fa, #e9ecef);
  padding: 30px;
}

.mall-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
  padding: 20px 30px;
  border-radius: 10px;
  background: white;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
}

.mall-header h1 {
  margin: 0;
  color: #2c3e50;
  font-size: 28px;
  font-weight: 600;
  position: relative;
  padding-left: 15px;
}

.mall-header h1::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10%;
  height: 80%;
  width: 5px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 3px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info span {
  font-size: 16px;
  color: #2c3e50;
  font-weight: 500;
}

.btn-logout {
  padding: 10px 18px;
  background: linear-gradient(135deg, #e53935, #e35d5b);
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 14px;
  transition: all 0.3s;
  box-shadow: 0 3px 5px rgba(229, 57, 53, 0.2);
}

.btn-logout:hover {
  background: linear-gradient(135deg, #d32f2f, #c62828);
  transform: translateY(-2px);
  box-shadow: 0 5px 8px rgba(229, 57, 53, 0.3);
}

.mall-content {
  background-color: white;
  padding: 30px;
  border-radius: 10px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  min-height: 500px;
  position: relative;
  overflow: hidden;
}

.mall-content::after {
  content: '';
  position: absolute;
  bottom: 0;
  right: 0;
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1), rgba(118, 75, 162, 0.05));
  border-top-left-radius: 100%;
  z-index: 1;
}

.mall-content p {
  font-size: 16px;
  color: #2c3e50;
  margin-bottom: 20px;
  position: relative;
  z-index: 2;
}

@media (max-width: 768px) {
  .mall-container {
    padding: 20px;
  }
  
  .mall-header {
    flex-direction: column;
    gap: 15px;
    padding: 15px;
  }
  
  .user-info {
    width: 100%;
    justify-content: space-between;
  }
}
</style> 