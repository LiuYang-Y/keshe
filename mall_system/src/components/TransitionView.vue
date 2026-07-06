<template>
  <router-view v-slot="{ Component, route }">
    <transition :name="getTransitionName(route)" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup>
import { useRoute } from 'vue-router';

// 根据路由路径决定使用哪种过渡效果
const getTransitionName = (route) => {
  // 登录页面使用淡入淡出效果
  if (route.path === '/login') {
    return 'fade';
  }
  
  // 管理后台使用缩放效果
  if (route.path.startsWith('/admin')) {
    return 'fade';
  }
  
  // 商品详情、购物车、新闻页面都使用相同的淡入淡出效果
  if (route.path.includes('/product/') || 
      route.path.includes('/cart') ||
      route.path.includes('/news')) {
    return 'fade';
  }
  
  // 订单、支付相关页面使用淡入淡出效果
  if (route.path.includes('/orders') || 
      route.path.includes('/pay') ||
      route.path.includes('/checkout')) {
    return 'fade';
  }
  
  // 默认使用淡入淡出效果
  return 'fade';
};
</script> 