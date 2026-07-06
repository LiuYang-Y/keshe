<template>
  <div class="assistant-page-container">
    <!-- 引入导航栏 -->
    <TopNavBar />
    
    <div class="assistant-content">
      <div class="ai-assistant-container">
        <div class="chat-header">
          <div class="header-left">
            <div class="ai-icon">🤖</div>
            <h2>星火AI智能助手</h2>
          </div>
          <div class="header-right">
            <el-button type="danger" size="small" @click="clearHistory" :disabled="loading">
              <i class="trash-icon">🗑️</i> 清空对话
            </el-button>
          </div>
        </div>

        <div class="chat-messages" ref="chatContainer">
          <div v-if="messages.length === 0" class="empty-state">
            <div class="empty-illustration">
              <div v-html="welcomeSvg" class="welcome-image"></div>
            </div>
            <h3>您好！我是星火AI智能助手</h3>
            <p>您可以向我提问任何问题，我会尽力提供帮助。</p>
            <div class="suggestion-chips">
              <div class="suggestion-chip" @click="useSuggestion('告诉我有哪些商品促销活动')">
                告诉我有哪些商品促销活动
              </div>
              <div class="suggestion-chip" @click="useSuggestion('如何找到合适的商品')">
                如何找到合适的商品
              </div>
              <div class="suggestion-chip" @click="useSuggestion('退款流程是什么')">
                退款流程是什么
              </div>
            </div>
          </div>

          <template v-else>
            <div
              v-for="(msg, index) in messages"
              :key="index"
              :class="['message', msg.role === 'user' ? 'message-user' : 'message-assistant']"
            >
              <div class="message-avatar">
                <img
                  :src="msg.role === 'user' ? userAvatar : aiAvatar"
                  alt="Avatar"
                />
              </div>
              <div class="message-content">
                <div class="message-text" v-html="formatMessage(msg.content)"></div>
                <div class="message-time">{{ msg.time }}</div>
              </div>
            </div>
          </template>

          <div v-if="loading" class="message message-assistant">
            <div class="message-avatar">
              <img :src="aiAvatar" alt="AI Avatar" />
            </div>
            <div class="message-content">
              <div class="loading-dots">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="输入您的问题..."
            @keyup.enter="sendMessage"
            :disabled="loading"
            class="input-field"
          ></el-input>
          <el-button
            type="primary"
            @click="sendMessage"
            :disabled="loading || !inputMessage.trim()"
            class="send-button"
          >
            <i v-if="loading" class="loading-icon">⏳</i>
            <i v-else class="send-icon">📤</i>
            发送
          </el-button>
        </div>
      </div>
      
      <div class="assistant-sidebar">
        <div class="sidebar-section">
          <h3>热门问题</h3>
          <ul class="hot-questions">
            <li @click="useSuggestion('如何查看我的订单?')">如何查看我的订单?</li>
            <li @click="useSuggestion('商品的退换政策是什么?')">商品的退换政策是什么?</li>
            <li @click="useSuggestion('如何联系客服?')">如何联系客服?</li>
            <li @click="useSuggestion('会员积分如何使用?')">会员积分如何使用?</li>
            <li @click="useSuggestion('商城有哪些支付方式?')">商城有哪些支付方式?</li>
          </ul>
        </div>
        
        <div class="sidebar-section">
          <h3>AI助手小贴士</h3>
          <div class="tips">
            <p>🔍 尝试提出具体问题以获取更精确的回答</p>
            <p>🛒 可以询问商品推荐、优惠活动等</p>
            <p>📦 可以了解订单物流、售后服务等信息</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { chatWithSparkSession, clearSparkHistory } from '@/api/spark';
import { formatDate } from '@/utils/date';
import userAvatarSrc from '@/assets/images/user-avatar.svg';
import aiAvatarSrc from '@/assets/images/ai-avatar.svg';
import { ElMessage } from 'element-plus';
import TopNavBar from '@/layout/TopNavBar.vue';

export default {
  name: 'AIAssistant',
  components: {
    TopNavBar
  },
  data() {
    return {
      messages: [],
      inputMessage: '',
      loading: false,
      userAvatar: userAvatarSrc,
      aiAvatar: aiAvatarSrc,
      welcomeSvg: `
      <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 200 200" width="200" height="200">
        <circle cx="100" cy="100" r="90" fill="#f0f9ff" stroke="#409eff" stroke-width="4"/>
        <circle cx="70" cy="80" r="10" fill="#409eff"/>
        <circle cx="130" cy="80" r="10" fill="#409eff"/>
        <path d="M65,120 Q100,150 135,120" stroke="#409eff" stroke-width="5" fill="none"/>
        <circle cx="100" cy="100" r="30" fill="none" stroke="#67c23a" stroke-width="4" stroke-dasharray="5,5"/>
      </svg>
      `
    };
  },
  mounted() {
    // 如果有缓存的消息历史，则加载
    const cachedMessages = localStorage.getItem('spark_chat_messages');
    if (cachedMessages) {
      try {
        this.messages = JSON.parse(cachedMessages);
      } catch (e) {
        console.error('加载聊天历史失败', e);
      }
    }
    this.scrollToBottom();
  },
  methods: {
    async sendMessage(event) {
      // 如果是按Enter键触发且有shift键，不发送消息
      if (event && event.shiftKey && event.key === 'Enter') {
        return;
      }
      
      if (!this.inputMessage.trim() || this.loading) return;

      const userMessage = this.inputMessage.trim();
      this.inputMessage = '';
      this.loading = true;

      // 添加用户消息
      this.addMessage('user', userMessage);
      
      try {
        // 调用星火大模型
        const response = await chatWithSparkSession(userMessage);
        
        if (response.data && response.data.success) {
          // 添加AI回复
          this.addMessage('assistant', response.data.data);
        } else {
          this.addMessage('assistant', '抱歉，我遇到了一些问题，请稍后再试。');
        }
      } catch (error) {
        console.error('AI对话请求失败', error);
        this.addMessage('assistant', '网络请求失败，请检查您的网络连接后重试。');
      } finally {
        this.loading = false;
        this.scrollToBottom();
      }
    },
    addMessage(role, content) {
      this.messages.push({
        role,
        content,
        time: formatDate(new Date(), 'HH:mm:ss')
      });
      
      // 保存到本地存储
      localStorage.setItem('spark_chat_messages', JSON.stringify(this.messages));
      this.scrollToBottom();
    },
    formatMessage(text) {
      if (!text) return '';
      
      // 处理换行
      return text
        .replace(/\n/g, '<br>')
        // 处理代码块
        .replace(/```([\s\S]*?)```/g, '<pre class="code-block">$1</pre>')
        // 处理行内代码
        .replace(/`([^`]+)`/g, '<code>$1</code>');
    },
    scrollToBottom() {
      this.$nextTick(() => {
        if (this.$refs.chatContainer) {
          this.$refs.chatContainer.scrollTop = this.$refs.chatContainer.scrollHeight;
        }
      });
    },
    async clearHistory() {
      try {
        this.loading = true;
        const response = await clearSparkHistory();
        if (response.data && response.data.success) {
          this.messages = [];
          localStorage.removeItem('spark_chat_messages');
          ElMessage.success('对话历史已清空');
        } else {
          ElMessage.error('清空历史记录失败');
        }
      } catch (error) {
        console.error('清空历史记录失败', error);
        ElMessage.error('操作失败，请稍后再试');
      } finally {
        this.loading = false;
      }
    },
    useSuggestion(suggestion) {
      this.inputMessage = suggestion;
      this.sendMessage();
    }
  }
};
</script>

<style scoped>
.assistant-page-container {
  min-height: 100vh;
  background-color: #f8fafc;
  display: flex;
  flex-direction: column;
}

.assistant-content {
  display: flex;
  padding: 20px;
  gap: 20px;
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.ai-assistant-container {
  flex: 1;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
  background-color: #ffffff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  border: 1px solid #eaedf3;
}

.assistant-sidebar {
  width: 280px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sidebar-section {
  background-color: #ffffff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
  border: 1px solid #eaedf3;
}

.sidebar-section h3 {
  margin-top: 0;
  margin-bottom: 16px;
  color: #409eff;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 2px solid #ecf5ff;
  padding-bottom: 8px;
}

.hot-questions {
  list-style: none;
  padding: 0;
  margin: 0;
}

.hot-questions li {
  padding: 10px 12px;
  background: #f6f9fe;
  margin-bottom: 8px;
  border-radius: 6px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s;
}

.hot-questions li:hover {
  background: #ecf5ff;
  color: #409eff;
  transform: translateX(4px);
}

.tips p {
  font-size: 14px;
  color: #606266;
  margin: 10px 0;
  line-height: 1.6;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #409eff, #36cfc9);
  color: white;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-icon {
  font-size: 24px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
}

.chat-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.trash-icon {
  margin-right: 4px;
}

.chat-messages {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f9fafc;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #606266;
  text-align: center;
  padding: 20px;
}

.empty-illustration {
  margin-bottom: 20px;
}

.welcome-image {
  width: 120px;
  height: 120px;
  animation: pulse 2s infinite ease-in-out;
  display: flex;
  justify-content: center;
  align-items: center;
}

.welcome-image svg {
  width: 100%;
  height: 100%;
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}

.empty-state h3 {
  font-size: 20px;
  color: #409eff;
  margin-bottom: 8px;
}

.empty-state p {
  font-size: 16px;
  color: #606266;
  margin-bottom: 20px;
}

.suggestion-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
  margin-top: 16px;
}

.suggestion-chip {
  background-color: #ecf5ff;
  border: 1px solid #d9ecff;
  border-radius: 16px;
  padding: 6px 16px;
  font-size: 14px;
  color: #409eff;
  cursor: pointer;
  transition: all 0.3s;
}

.suggestion-chip:hover {
  background-color: #409eff;
  color: white;
  transform: translateY(-2px);
}

.message {
  display: flex;
  margin-bottom: 24px;
  max-width: 90%;
  animation: fadeIn 0.3s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.message-user {
  margin-left: auto;
  flex-direction: row-reverse;
}

.message-assistant {
  margin-right: auto;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  margin: 0 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  background-color: white;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-content {
  background-color: #fff;
  padding: 14px 18px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  position: relative;
  transition: all 0.3s;
}

.message-content:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.message-user .message-content {
  background: linear-gradient(to right, #409eff, #36cfc9);
  color: white;
}

.message-text {
  line-height: 1.6;
  word-break: break-word;
  font-size: 15px;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 6px;
  text-align: right;
}

.message-user .message-time {
  color: rgba(255, 255, 255, 0.8);
}

.chat-input {
  padding: 16px;
  background-color: #fff;
  display: flex;
  border-top: 1px solid #ebeef5;
  z-index: 5;
}

.input-field {
  margin-right: 12px;
}

.send-button {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #409eff, #36cfc9);
  border: none;
  transition: all 0.3s;
  font-weight: 600;
  padding: 0 20px;
}

.send-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.loading-dots {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
}

.loading-dots span {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #409eff;
  margin: 0 3px;
  animation: dot-pulse 1.5s infinite ease-in-out;
}

.loading-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.loading-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

.loading-icon, .send-icon {
  margin-right: 5px;
}

@keyframes dot-pulse {
  0%, 60%, 100% {
    transform: scale(1);
    opacity: 0.6;
  }
  30% {
    transform: scale(1.5);
    opacity: 1;
  }
}

.code-block {
  background-color: #f5f7fa;
  border-radius: 6px;
  padding: 12px;
  overflow-x: auto;
  font-family: 'Courier New', monospace;
  margin: 12px 0;
  border-left: 3px solid #409eff;
}

code {
  background-color: #f5f7fa;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
}

.message-user .code-block,
.message-user code {
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border-left-color: rgba(255, 255, 255, 0.5);
}

/* 响应式设计 */
@media (max-width: 992px) {
  .assistant-content {
    flex-direction: column;
    padding: 10px;
  }
  
  .assistant-sidebar {
    width: 100%;
    order: -1;
    margin-bottom: 15px;
  }
  
  .ai-assistant-container {
    height: calc(100vh - 220px);
  }
}

@media (max-width: 768px) {
  .chat-header h2 {
    font-size: 16px;
  }
  
  .message {
    max-width: 95%;
  }
  
  .suggestion-chips {
    flex-direction: column;
    align-items: center;
  }
  
  .suggestion-chip {
    width: 100%;
    text-align: center;
  }
}
</style> 