<template>
  <div class="global-background">
    <canvas ref="canvas" class="background-canvas"></canvas>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';

const canvas = ref(null);
let ctx = null;
let animationId = null;
let particles = [];
// 根据屏幕大小调整粒子数量
const particleCount = computed(() => {
  const width = window.innerWidth;
  if (width <= 768) return 50; // 移动设备
  if (width <= 1200) return 70; // 平板/小屏幕
  return 100; // 大屏幕
});

// 绿色系主题颜色，符合商城风格，调整为更适合电商的蓝色渐变
const particleColors = [
  'rgba(120, 160, 200, 0.5)', // 浅蓝
  'rgba(100, 140, 180, 0.5)', // 淡蓝
  'rgba(80, 120, 160, 0.5)',  // 中蓝
  'rgba(60, 100, 140, 0.5)',  // 深蓝
  'rgba(40, 80, 120, 0.5)',   // 深蓝灰
];
const baseSize = 2.5;

// 粒子类
class Particle {
  constructor(x, y) {
    this.x = x;
    this.y = y;
    this.size = Math.random() * baseSize + 1;
    // 降低粒子速度，使动画更平滑
    this.speedX = Math.random() * 0.2 - 0.1;
    this.speedY = Math.random() * 0.2 - 0.1;
    this.color = particleColors[Math.floor(Math.random() * particleColors.length)];
  }

  // 更新粒子位置
  update() {
    this.x += this.speedX;
    this.y += this.speedY;
    
    // 边界检查
    if (this.x < 0) this.x = window.innerWidth;
    if (this.x > window.innerWidth) this.x = 0;
    if (this.y < 0) this.y = window.innerHeight;
    if (this.y > window.innerHeight) this.y = 0;
  }

  // 绘制粒子
  draw() {
    ctx.fillStyle = this.color;
    ctx.beginPath();
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
    ctx.fill();
  }
}

// 初始化粒子
const initParticles = () => {
  particles = [];
  const count = particleCount.value;
  for (let i = 0; i < count; i++) {
    const x = Math.random() * window.innerWidth;
    const y = Math.random() * window.innerHeight;
    particles.push(new Particle(x, y));
  }
};

// 连接粒子
const connectParticles = () => {
  // 根据屏幕尺寸调整最大连接距离
  const maxDistance = window.innerWidth <= 768 ? 100 : 150;
  
  for (let i = 0; i < particles.length; i++) {
    for (let j = i + 1; j < particles.length; j++) {
      const dx = particles[i].x - particles[j].x;
      const dy = particles[i].y - particles[j].y;
      const distance = Math.sqrt(dx * dx + dy * dy);
      
      if (distance < maxDistance) {
        const opacity = 1 - (distance / maxDistance);
        ctx.strokeStyle = `rgba(100, 140, 180, ${opacity * 0.12})`;
        ctx.lineWidth = 0.8;
        ctx.beginPath();
        ctx.moveTo(particles[i].x, particles[i].y);
        ctx.lineTo(particles[j].x, particles[j].y);
        ctx.stroke();
      }
    }
  }
};

// 动画循环
const animate = () => {
  if (!canvas.value || !ctx) return;
  
  ctx.clearRect(0, 0, canvas.value.width, canvas.value.height);
  
  for (let i = 0; i < particles.length; i++) {
    particles[i].update();
    particles[i].draw();
  }
  
  connectParticles();
  animationId = requestAnimationFrame(animate);
};

// 调整画布大小
const resizeCanvas = () => {
  if (canvas.value) {
    const dpr = window.devicePixelRatio || 1;
    
    // 直接使用窗口尺寸，确保始终覆盖整个视口
    canvas.value.width = window.innerWidth * dpr;
    canvas.value.height = window.innerHeight * dpr;
    
    // 缩放绘图上下文以匹配设备像素比
    ctx.scale(dpr, dpr);
    
    // 重置CSS尺寸
    canvas.value.style.width = `${window.innerWidth}px`;
    canvas.value.style.height = `${window.innerHeight}px`;
    
    // 重新初始化粒子
    initParticles();
  }
};

onMounted(() => {
  // 使用 setTimeout 确保 DOM 完全渲染
  setTimeout(() => {
    if (canvas.value) {
      ctx = canvas.value.getContext('2d');
      resizeCanvas();
      animate();
      
      window.addEventListener('resize', () => {
        // 使用防抖来避免频繁的 resize 事件
        clearTimeout(window._resizeTimeout);
        window._resizeTimeout = setTimeout(resizeCanvas, 100);
      });
    }
  }, 100);
});

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId);
  }
  window.removeEventListener('resize', resizeCanvas);
  clearTimeout(window._resizeTimeout);
});
</script>

<style>
.global-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none;
  background: linear-gradient(135deg, rgba(245, 248, 250, 0.95), rgba(240, 245, 250, 0.98));
}

.background-canvas {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
}
</style> 