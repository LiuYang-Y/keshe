<template>
  <div class="search-bar">
    <el-input
      v-model="searchKeyword"
      placeholder="搜索商品..."
      class="search-input"
      clearable
      @keyup.enter="handleSearch"
    >
      <template #append>
        <el-button @click="handleSearch">
          <el-icon><Search /></el-icon>
        </el-button>
      </template>
    </el-input>
  </div>
</template>

<script>
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'

export default {
  components: {
    Search
  },
  props: {
    initialKeyword: {
      type: String,
      default: ''
    },
    categoryId: {
      type: [String, Number],
      default: ''
    },
    additionalParams: {
      type: Object,
      default: () => ({})
    }
  },
  emits: ['search'],
  setup(props, { emit }) {
    const searchKeyword = ref(props.initialKeyword || '')

    const handleSearch = () => {
      // 构造搜索参数对象，包含关键词、分类ID和其他可能的参数
      const searchParams = {
        keyword: searchKeyword.value,
        categoryId: props.categoryId,
        ...props.additionalParams
      }
      emit('search', searchParams)
    }

    return {
      searchKeyword,
      handleSearch
    }
  }
}
</script>

<style scoped>
.search-bar {
  margin-bottom: 20px;
  width: 100%;
  max-width: 500px;
}

.search-input {
  width: 100%;
}
</style> 