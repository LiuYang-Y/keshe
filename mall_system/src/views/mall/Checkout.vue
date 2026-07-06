<template>
  <div class="checkout-container">
    <div class="page-header">
      <el-page-header @back="goBack" content="确认订单"></el-page-header>
    </div>
    
    <div v-loading="loading" class="checkout-content">
      <!-- 收货地址 -->
      <el-card class="address-card">
        <template #header>
          <div class="address-header">
            <span>收货地址</span>
            <el-button 
              type="primary" 
              size="small"
              @click="showAddressDialog">
              <el-icon><Plus /></el-icon> 新增地址
            </el-button>
          </div>
        </template>
        
        <div v-if="!addressList.length" class="no-address">
          <p>您还没有添加收货地址</p>
          <el-button type="primary" size="small" @click="showAddressDialog">添加收货地址</el-button>
        </div>
        
        <div v-else class="address-selector">
          <el-select
            v-model="selectedAddressId"
            placeholder="请选择收货地址"
            style="width: 100%"
            filterable
            popper-class="address-dropdown-popper"
            :popper-options="{
              modifiers: [
                {
                  name: 'computeStyles',
                  options: {
                    adaptive: false,
                    gpuAcceleration: false
                  }
                }
              ]
            }"
          >
            <el-option
              v-for="addr in addressList"
              :key="addr.id"
              :value="addr.id"
              :label="`${addr.receiver} - ${addr.phone}`"
            >
              <div class="address-option">
                <div class="address-option-info">
                  <div class="name-phone">
                    <span class="name">{{ addr.receiver }}</span>
                    <span class="phone">{{ addr.phone }}</span>
                  </div>
                  <div class="address-detail">
                    {{ addr.fullAddress }}
                  </div>
                </div>
                <div class="address-option-actions">
                  <el-button type="primary" link @click.stop="editAddress(addr)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" link @click.stop="deleteAddress(addr)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
            </el-option>
          </el-select>
          
          <div v-if="selectedAddress" class="selected-address-info">
            <div class="name-phone">
              <span class="name">{{ selectedAddress.receiver }}</span>
              <span class="phone">{{ selectedAddress.phone }}</span>
            </div>
            <div class="address-detail">
              {{ selectedAddress.fullAddress }}
            </div>
          </div>
        </div>
      </el-card>
      
      <!-- 商品信息 -->
      <el-card class="product-card">
        <template #header>
          <span>确认商品信息</span>
        </template>
        
        <div v-for="product in products" :key="product.id" class="product-item">
          <el-image 
            :src="getImageUrl(product.imageUrl)" 
            fit="cover"
            class="product-image">
            <template #error>
              <i class="el-icon-picture-outline"></i>
            </template>
          </el-image>
          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-price">
              <span class="unit-price">¥{{ product.price }}</span>
              <span class="quantity">x {{ quantities[product.id] || 1 }}</span>
            </div>
          </div>
          <div class="product-subtotal">
            <div class="label">小计：</div>
            <div class="value">¥{{ ((product.price || 0) * (quantities[product.id] || 1)).toFixed(2) }}</div>
          </div>
        </div>
        
        <div v-if="products.length > 0" class="product-total-row">
          <div class="total-label">商品总数：</div>
          <div class="total-value">{{ products.length }}种商品，共{{ Object.values(quantities).reduce((sum, qty) => sum + qty, 0) }}件</div>
        </div>
      </el-card>
      
      <!-- 订单备注 -->
      <el-card class="remark-card">
        <template #header>
          <span>订单备注</span>
        </template>
        <el-input
          type="textarea"
          :rows="2"
          placeholder="请输入订单备注（选填）"
          v-model="remark">
        </el-input>
      </el-card>
      
      <!-- 提交订单 -->
      <div class="order-submit">
        <div class="order-summary">
          <span class="total-label">实付款：</span>
          <span class="total-value">¥{{ calculateTotal() }}</span>
        </div>
        <div class="button-group">
          <el-button 
            type="primary" 
            size="small"
            @click="checkAuthStatus">
            检查登录状态
          </el-button>
          <el-button 
            type="danger" 
            :disabled="!canSubmit"
            @click="submitOrder">
            提交订单
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 地址表单对话框 -->
    <el-dialog
      v-model="addressDialogVisible"
      :title="isEditingAddress ? '编辑收货地址' : '新增收货地址'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="addressFormRef" 
        :model="addressForm" 
        :rules="addressRules" 
        label-width="100px"
      >
        <el-form-item label="收货人" prop="receiver">
          <el-input 
            v-model="addressForm.receiver" 
            placeholder="请输入收货人姓名"
          >
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="联系电话" prop="phone">
          <el-input 
            v-model="addressForm.phone" 
            placeholder="请输入联系电话"
          >
            <template #prefix><el-icon><Phone /></el-icon></template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="详细地址" prop="address">
          <el-input 
            v-model="addressForm.address" 
            type="textarea" 
            :rows="3"
            placeholder="请输入详细地址"
          ></el-input>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="addressDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAddressForm" :loading="submittingAddress">
            {{ isEditingAddress ? '保存修改' : '添加地址' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteAddressDialogVisible"
      title="删除确认"
      width="400px"
    >
      <div class="delete-confirm">
        <el-icon class="warning-icon"><Warning /></el-icon>
        <p>确定要删除此收货地址吗？</p>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteAddressDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDeleteAddress" :loading="deletingAddress">
            确认删除
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showSuccess, showError } from '../../utils/message'
import { getProductDetailService } from '../../api/productManager'
import { getAllCategoriesService } from '../../api/category'
import { 
  getAddressList, 
  addAddressService, 
  updateAddressService, 
  deleteAddressService 
} from '../../api/mall/address'
import { createOrder, getOrderDetail } from '../../api/mall/order'
import { getCartListByIds } from '../../api/mall/cart'
import { useUserStore } from '../../stores/user'
import { debugAuthStatus } from '../../utils/request'
import { 
  Plus,
  Edit,
  Delete,
  Warning,
  User,
  Phone
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { reqAlipay } from '../../api/mall/pay'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const addressList = ref([])
const selectedAddressId = ref(null)
const products = ref([])
const quantities = ref({})
const remark = ref('')
const productId = ref(null)
const cartIds = ref([])
const isFromCart = ref(false)

// 地址表单相关
const addressDialogVisible = ref(false)
const isEditingAddress = ref(false)
const addressFormRef = ref(null)
const submittingAddress = ref(false)
const deleteAddressDialogVisible = ref(false)
const addressToDelete = ref(null)
const deletingAddress = ref(false)

// 地址表单数据
const addressForm = reactive({
  id: null,
  receiver: '',
  phone: '',
  address: '',
  province: '',
  city: '',
  district: '',
  detailAddress: ''
})

// 地址表单验证规则
const addressRules = {
  receiver: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' },
    { max: 50, message: '收货人姓名不能超过50个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入详细地址', trigger: 'blur' },
    { max: 200, message: '详细地址不能超过200个字符', trigger: 'blur' }
  ]
}

// 计算当前选中的地址
const selectedAddress = computed(() => {
  return addressList.value.find(addr => addr.id === selectedAddressId.value) || null
})

// 计算属性
const canSubmit = computed(() => {
  return selectedAddressId.value && products.value.length > 0
})

// 从响应中解析地址列表
const parseAddressList = (data) => {
  if (!data || !Array.isArray(data)) return [];
  
  return data.map(addr => {
    // 构建完整地址显示
    if (!addr.address && addr.detailAddress) {
      const parts = [
        addr.province || '',
        addr.city || '',
        addr.district || '',
        addr.detailAddress || ''
      ].filter(Boolean);
      
      addr.fullAddress = parts.join(' ');
    } else {
      addr.fullAddress = addr.address || '';
    }
    
    return addr;
  });
};

// 获取地址列表
const fetchAddressList = async () => {
  loading.value = true;
  try {
    const response = await getAddressList();
    if (response.code === 1) {
      // 处理地址列表数据
      addressList.value = parseAddressList(response.data || []);
      
      // 如果有地址，选择第一个
      if (addressList.value.length > 0) {
        selectedAddressId.value = addressList.value[0].id;
      }
    } else {
      showError(response.msg || '获取地址列表失败');
    }
  } catch (error) {
    showError('获取地址列表失败，请稍后重试');
  } finally {
    loading.value = false;
  }
};

// 显示地址表单对话框
const showAddressDialog = () => {
  isEditingAddress.value = false
  resetAddressForm()
  addressDialogVisible.value = true
}

// 编辑地址
const editAddress = (address) => {
  event.stopPropagation()
  isEditingAddress.value = true
  resetAddressForm()
  
  // 填充表单数据
  addressForm.id = address.id
  addressForm.receiver = address.receiver
  addressForm.phone = address.phone
  
  // 处理地址信息：可能是完整地址字符串，也可能是分开的province/city/district/detailAddress
  if (address.address) {
    addressForm.address = address.address
  } else if (address.detailAddress) {
    // 如果有detailAddress，则拼接完整地址
    const parts = [
      address.province || '',
      address.city || '',
      address.district || '',
      address.detailAddress || ''
    ].filter(Boolean);
    
    addressForm.address = parts.join(' ')
  }
  
  // 保存原始字段，可能后端需要
  addressForm.province = address.province || ''
  addressForm.city = address.city || ''
  addressForm.district = address.district || ''
  addressForm.detailAddress = address.detailAddress || ''
  
  addressDialogVisible.value = true
}

// 删除地址
const deleteAddress = (address) => {
  event.stopPropagation()
  addressToDelete.value = address
  deleteAddressDialogVisible.value = true
}

// 确认删除地址
const confirmDeleteAddress = async () => {
  if (!addressToDelete.value) return
  
  deletingAddress.value = true
  try {
    const res = await deleteAddressService(addressToDelete.value.id)
    if (res && res.code === 1) {
      showSuccess(res.msg || '删除成功')
      await fetchAddressList()
    } else {
      showError(res?.msg || '删除失败')
    }
  } catch (error) {
    console.error('删除地址异常:', error)
    showError('删除地址失败，请检查网络连接')
  } finally {
    deletingAddress.value = false
    deleteAddressDialogVisible.value = false
    addressToDelete.value = null
  }
}

// 重置地址表单
const resetAddressForm = () => {
  addressForm.id = null
  addressForm.receiver = ''
  addressForm.phone = ''
  addressForm.address = ''
  addressForm.province = ''
  addressForm.city = ''
  addressForm.district = ''
  addressForm.detailAddress = ''
  
  if (addressFormRef.value) {
    addressFormRef.value.resetFields()
  }
}

// 提交地址表单
const submitAddressForm = () => {
  addressFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    submittingAddress.value = true
    try {
      let res
      
      // 确保向后端发送的数据格式正确
      const addressData = {
        id: addressForm.id,
        receiver: addressForm.receiver,
        phone: addressForm.phone,
        address: addressForm.address
      }
      
      if (isEditingAddress.value) {
        // 更新地址
        res = await updateAddressService(addressData)
      } else {
        // 新增地址
        res = await addAddressService(addressData)
      }
      
      if (res && res.code === 1) {
        showSuccess(res.msg || (isEditingAddress.value ? '修改成功' : '添加成功'))
        addressDialogVisible.value = false
        await fetchAddressList()
        
        // 如果是新增的地址，自动选中
        if (!isEditingAddress.value && res.data) {
          selectedAddressId.value = res.data
        }
      } else {
        showError(res?.msg || '操作失败')
      }
    } catch (error) {
      showError('提交失败，请检查网络连接')
    } finally {
      submittingAddress.value = false
    }
  })
}

// 获取商品详情
const fetchProductDetail = async () => {
  loading.value = true
  try {
    const response = await getProductDetailService(productId.value)
    if (response.code === 1) {
      const product = response.data || {}
      products.value = [product]
      quantities.value[product.id] = parseInt(route.query.quantity) || 1
    } else {
      showError(response.msg || '获取商品详情失败')
    }
  } catch (error) {
    showError('获取商品详情失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 从购物车获取商品列表
const fetchCartItems = async () => {
  loading.value = true
  try {
    // 确保cartIds是数字数组
    const numericCartIds = cartIds.value.map(id => Number(id)).filter(id => !isNaN(id))
    
    if (numericCartIds.length === 0) {
      showError('购物车ID列表无效')
      loading.value = false
      return
    }
    
    const response = await getCartListByIds(numericCartIds)
    
    if (response.code === 1) {
      const cartItems = response.data?.list || []
      
      if (cartItems.length === 0) {
        showError('未找到购物车商品')
        loading.value = false
        return
      }
      
      // 转换为商品列表格式
      products.value = cartItems.map(item => {
        // 保存每个商品的数量
        if (item.product && item.product.id) {
          quantities.value[item.product.id] = item.quantity
          
          // 返回商品信息
          return item.product
        }
        return null
      }).filter(Boolean) // 过滤掉null值
      
    } else {
      const errorMsg = response.msg || '获取购物车商品失败'
      showError(errorMsg)
    }
  } catch (error) {
    showError('获取购物车商品失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 计算总价
const calculateTotal = () => {
  if (!products.value.length) return '0.00'
  
  let total = 0
  products.value.forEach(product => {
    if (product.price && quantities.value[product.id]) {
      total += product.price * quantities.value[product.id]
    }
  })
  
  return total.toFixed(2)
}

// 获取图片URL
const getImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  const baseUrl = 'http://localhost:8080';
  if (url.includes('/temp/')) {
    return `${baseUrl}${url}`;
  }
  return `${baseUrl}${url}`;
}

// 提交订单
const submitOrder = async () => {
  if (!canSubmit.value) {
    showError('请选择收货地址后再提交订单')
    return
  }
  
  // 检查用户是否已登录
  const userStore = useUserStore()
  if (!userStore.isAuthenticated) {
    showError('请先登录')
    router.push({
      path: '/login',
      query: { redirect: router.currentRoute.value.fullPath }
    })
    return
  }
  
  // 调试信息 - 直接打印token
  const tabId = sessionStorage.getItem('tab_id') || 'default'
  
  loading.value = true
  try {
    // 获取选中的地址信息
    const selectedAddress = addressList.value.find(addr => addr.id === selectedAddressId.value)
    if (!selectedAddress) {
      showError('请选择有效的收货地址')
      loading.value = false
      return
    }
    
    // 构建订单项列表
    const orderItems = products.value.map(product => {
      return {
        productId: product.id,
        quantity: quantities.value[product.id] || 1
      }
    })
    
    // 构建订单数据
    const orderData = {
      items: orderItems, // 多个商品
      recvAddress: selectedAddressId.value.toString(), // 发送地址ID
      recvPhone: selectedAddress.phone || '',
      remark: remark.value || '',
      fromCart: isFromCart.value  // 标记是否来自购物车，便于后端处理
    }
    
    const response = await createOrder(orderData)
    if (response.code === 1) {
      // 获取返回的订单信息
      let orderId = null;
      let orderIds = [];
      let orderNo = null;
      
      // 处理返回数据 - 可能是数组（多个订单）或单个订单ID
      if (Array.isArray(response.data) && response.data.length > 0) {
        // 多个订单
        orderIds = response.data;
        orderId = response.data[0]; // 取第一个用于获取详情
      } else {
        // 单个订单
        orderId = response.data;
        orderIds = [orderId];
      }
      
      // 订单数量
      const orderCount = orderIds.length;
      
      // 显示订单创建成功对话框
      ElMessageBox.alert(
        `<div style="text-align: center;">
          <i class="el-icon-circle-check" style="font-size: 48px; color: #67C23A; margin-bottom: 20px;"></i>
          <h2 style="margin-bottom: 20px;">订单创建成功</h2>
          ${orderCount > 1 ? 
            `<p style="font-size: 16px; margin-bottom: 15px;">已成功创建 <span style="color: #409EFF; font-weight: bold;">${orderCount}</span> 个订单</p>` :
            orderNo ? `<p style="font-size: 16px; margin-bottom: 15px;">订单号: <span style="color: #409EFF; font-weight: bold;">${orderNo}</span></p>` : ''}
          <p style="font-size: 14px; color: #606266;">订单已创建，请在5分钟内完成支付</p>
          <div style="margin-top: 15px; padding: 10px; background-color: #FFF7E6; border-radius: 4px; color: #E6A23C;">
            <i class="el-icon-time" style="margin-right: 5px;"></i>
            <span style="font-weight: bold;">超时未支付订单将自动取消</span>
          </div>
        </div>`,
        '下单成功',
        {
          dangerouslyUseHTMLString: true,
          distinguishCancelAndClose: true,
          showCancelButton: true,
          cancelButtonText: '稍后支付',
          confirmButtonText: orderCount > 1 ? '查看全部订单' : '立即支付',
          beforeClose: (action, instance, done) => {
            done();
            
            setTimeout(() => {
              if (action === 'confirm') {
                if (orderCount > 1) {
                  router.push({
                    path: '/orders'
                  });
                } else if (orderId) {
                  handlePayment(orderId);
                }
              } else {
                router.push({
                  path: '/orders'
                });
              }
            }, 100);
          }
        }
      );
    } else {
      showError(response.msg || '创建订单失败')
    }
  } catch (error) {
    console.error('创建订单出错:', error)
    showError('创建订单失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 检查登录状态
const checkAuthStatus = () => {
  const userStore = useUserStore()
  const authStatus = debugAuthStatus()
  console.log('调试API返回值:', authStatus)
  
  if (!userStore.isAuthenticated) {
    showError('请先登录')
    router.push({
      path: '/login',
      query: { redirect: router.currentRoute.value.fullPath }
    })
  } else {
    showSuccess('用户已登录')
  }
}

// 处理支付
const handlePayment = async (id) => {
  try {
    // 调用支付宝支付API
    const result = await reqAlipay(id);
    
    // 创建Blob对象并打开支付窗口
    const blob = new Blob([result], { type: 'text/html' });
    const url = URL.createObjectURL(blob);
    window.open(url, '_blank');
    
    showSuccess('已跳转到支付页面，请完成支付');
  } catch (error) {
    console.error('发起支付失败', error);
    showError('发起支付失败，请稍后重试');
  }
}

// 生命周期钩子
onMounted(() => {
  // 检查用户是否已登录
  console.log("页面加载时检查认证状态:")
  const authStatus = debugAuthStatus()
  
  const tabId = sessionStorage.getItem('tab_id') || 'default';
  const userStore = window.$pinia ? window.$pinia._s.get(`user-${tabId}`) : null;
  const isAuthenticated = userStore ? userStore.isAuthenticated : false;
  
  // 如果用户未登录，跳转到登录页面
  if (!isAuthenticated) {
    const redirectPath = router.currentRoute.value.fullPath;
    router.push({
      path: '/login',
      query: { redirect: redirectPath }
    });
    showError('请先登录后再进行结算');
    return;
  }
  
  // 检查是从购物车还是从商品详情页来的
  const fromCart = route.query.from === 'cart'
  isFromCart.value = fromCart
  
  if (fromCart) {
    // 从购物车结算，获取购物车ID列表
    const cartIdsParam = route.query.cartIds
    if (cartIdsParam) {
      cartIds.value = cartIdsParam.split(',').map(id => parseInt(id))
      fetchCartItems()
    } else {
      showError('购物车商品信息不完整，请返回购物车重试')
      return
    }
  } else {
    // 从商品详情页结算
    productId.value = parseInt(route.query.productId)
    
    if (!productId.value) {
      showError('商品信息不完整，请返回上一页重新选择')
      return
    }
    
    fetchProductDetail()
  }
  
  fetchAddressList()
})
</script>

<style>
/* 全局样式 */
.address-dropdown-popper .el-select-dropdown__item {
  height: auto !important;
  padding: 10px !important;
  line-height: 1.5 !important;
  white-space: normal !important;
}

.address-dropdown-popper .el-select-dropdown__item.selected {
  font-weight: bold;
  background-color: #f0f9eb;
}
</style>

<style scoped>
.checkout-container {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.checkout-content {
  background-color: #f5f7fa;
  border-radius: 4px;
  padding: 20px;
}

.address-card,
.product-card,
.remark-card {
  margin-bottom: 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.no-address {
  text-align: center;
  padding: 20px 0;
  color: #909399;
}

.address-selector {
  padding: 10px 0;
}

.address-dropdown {
  margin-bottom: 15px;
}

/* 调整下拉框样式 */
:deep(.el-select-dropdown) {
  max-width: 100%;
  min-width: 100% !important;
}

:deep(.el-select-dropdown__item) {
  height: auto !important;
  padding: 8px 12px;
  line-height: 1.5;
  white-space: normal !important;
}

:deep(.el-select-dropdown__item.selected) {
  background-color: #f0f9eb;
}

.address-option {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  width: 100%;
  padding: 0;
}

.address-option-info {
  flex: 1;
  max-width: calc(100% - 80px);
}

.address-option-actions {
  display: flex;
  gap: 5px;
}

.name-phone {
  margin-bottom: 5px;
}

.name {
  font-weight: bold;
  margin-right: 10px;
}

.phone {
  color: #606266;
  margin-right: 10px;
}

.address-detail {
  color: #606266;
  font-size: 14px;
  word-break: break-all;
  white-space: normal;
  line-height: 1.4;
}

.selected-address-info {
  margin-top: 10px;
  padding: 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background-color: #f5f7fa;
}

.delete-confirm {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.warning-icon {
  font-size: 24px;
  color: #f56c6c;
  margin-bottom: 10px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.product-image {
  width: 80px;
  height: 80px;
  margin-right: 20px;
  border-radius: 4px;
  border: 1px solid #eee;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
}

.unit-price {
  color: #f56c6c;
  font-weight: bold;
  margin-right: 10px;
}

.quantity {
  color: #606266;
}

.product-subtotal {
  text-align: right;
  min-width: 150px;
}

.label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.value {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.product-total-row {
  text-align: right;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}

.total-label {
  font-size: 16px;
  color: #606266;
  margin-right: 8px;
}

.total-value {
  font-size: 22px;
  color: #f56c6c;
  font-weight: bold;
}

.order-submit {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}

.order-summary {
  margin-right: 20px;
}
</style>