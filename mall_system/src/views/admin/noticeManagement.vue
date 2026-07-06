<template>
  <div class="notice-management">
    <div class="page-header">
      <h2>通知管理</h2>
      <el-button type="primary" @click="openAddDialog" :icon="Plus">
        发布通知
      </el-button>
    </div>

    <!-- 搜索和过滤区域 -->
    <el-card class="filter-card">
      <div class="filter-container">
        <div class="filter-item">
          <span class="filter-label">通知标题</span>
          <el-input 
            v-model="searchForm.title" 
            placeholder="请输入标题" 
            clearable 
            @keyup.enter="searchNotices"
            :prefix-icon="Search"
          />
        </div>
        <div class="filter-item">
          <span class="filter-label">标签</span>
          <el-select 
            v-model="searchForm.tags" 
            placeholder="选择标签" 
            clearable 
            multiple
            collapse-tags
          >
            <el-option v-for="tag in tagOptions" :key="tag" :label="tag" :value="tag" />
          </el-select>
        </div>
        <div class="filter-item">
          <el-button type="primary" @click="searchNotices" :icon="Search">查询</el-button>
          <el-button @click="resetSearch" :icon="Refresh">重置</el-button>
        </div>
      </div>
    </el-card>

    <!-- 通知列表 -->
    <el-card class="box-card">
      <div class="batch-actions">
        <el-button 
          type="danger" 
          :disabled="selectedNotices.length === 0" 
          @click="batchDelete"
          :icon="Delete"
        >
          批量删除
        </el-button>
      </div>
      <div class="table-container">
        <el-table
          :data="noticeList"
          border
          style="width: 100%"
          v-loading="loading"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" align="center"></el-table-column>
          <el-table-column prop="id" label="编号" width="80" align="center"></el-table-column>
          <el-table-column prop="title" label="标题" min-width="150"></el-table-column>
          <el-table-column label="标签" width="180">
            <template #default="scope">
              <el-tag v-for="tag in scope.row.tags?.split(',')" :key="tag" style="margin-right: 5px" type="info">
                {{ tag }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip></el-table-column>
          <el-table-column prop="time" label="发布时间" width="170" align="center">
            <template #default="scope">
              {{ formatDate(scope.row.time) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="scope">
              <el-button size="small" type="primary" @click="handleEdit(scope.row)" :icon="Edit">编辑</el-button>
              <el-button size="small" type="danger" @click="handleDelete(scope.row)" :icon="Delete">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="page"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 新增/编辑通知对话框 -->
    <el-dialog
      :title="dialogType === 'add' ? '发布通知' : '编辑通知'"
      v-model="dialogVisible"
      width="700px"
      destroy-on-close
      @closed="resetForm"
    >
      <div class="notice-form">
        <el-form
          :model="noticeForm"
          :rules="noticeRules"
          ref="noticeFormRef"
          label-width="80px"
        >
          <el-form-item label="标题" prop="title" required>
            <el-input v-model="noticeForm.title" placeholder="请输入通知标题" maxlength="100" show-word-limit></el-input>
          </el-form-item>

          <el-form-item label="标签" prop="tags">
            <el-select
              v-model="noticeForm.tags"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="请选择或创建标签"
              style="width: 100%"
              collapse-tags
            >
              <el-option
                v-for="tag in tagOptions"
                :key="tag"
                :label="tag"
                :value="tag"
              ></el-option>
            </el-select>
            <div class="form-tip">可输入自定义标签，按Enter确认添加</div>
          </el-form-item>

          <el-form-item label="内容" prop="content" required>
            <el-input
              v-model="noticeForm.content"
              type="textarea"
              :rows="8"
              placeholder="请输入通知内容"
              maxlength="2000"
              show-word-limit
            ></el-input>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete, Edit } from '@element-plus/icons-vue'
import { getAllNotices, addNotice, updateNotice, deleteNotice, batchDeleteNotices } from '@/api/notice'

export default {
  name: 'NoticeManagement',
  setup() {
    // 状态定义
    const loading = ref(false)
    const submitLoading = ref(false) // 添加提交按钮loading状态
    const noticeList = ref([])
    const selectedNotices = ref([])
    const dialogVisible = ref(false)
    const dialogType = ref('add')
    const noticeFormRef = ref(null)
    const page = ref(1)
    const pageSize = ref(10)
    const total = ref(0)
    const allTags = ref([]) // 存储所有标签

    // 搜索表单
    const searchForm = reactive({
      title: '',
      tags: []
    })

    // 通知表单
    const noticeForm = reactive({
      id: null,
      title: '',
      content: '',
      tags: []
    })

    // 表单验证规则
    const noticeRules = reactive({
      title: [
        { required: true, message: '请输入通知标题', trigger: 'blur' },
        { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
      ],
      content: [
        { required: true, message: '请输入通知内容', trigger: 'blur' }
      ]
    })

    // 所有标签选项
    const tagOptions = computed(() => {
      return Array.from(new Set(allTags.value))
    })

    // 获取通知列表
    const getNoticeList = async () => {
      loading.value = true
      try {
        const res = await getAllNotices()
        if (res.code === 1) {
          noticeList.value = res.data
          total.value = res.data.length
          // 提取所有标签
          extractAllTags()
        } else {
          ElMessage.error(res.msg || '获取通知列表失败')
        }
      } catch (error) {
        console.error('获取通知列表失败', error)
        ElMessage.error('获取通知列表失败')
      } finally {
        loading.value = false
      }
    }

    // 提取所有标签
    const extractAllTags = () => {
      const tags = []
      noticeList.value.forEach(notice => {
        if (notice.tags) {
          const noticeTags = notice.tags.split(',')
          tags.push(...noticeTags)
        }
      })
      allTags.value = Array.from(new Set(tags))
    }

    // 搜索通知
    const searchNotices = async () => {
      loading.value = true
      try {
        // 实际应用中，这里应该调用后端的搜索接口
        // 由于我们使用的是模拟数据，这里只做前端筛选
        const res = await getAllNotices()
        
        if (res.code === 1) {
          let filteredList = [...res.data]
          
          // 按标题过滤
          if (searchForm.title && searchForm.title.trim() !== '') {
            const titleKeyword = searchForm.title.trim().toLowerCase()
            filteredList = filteredList.filter(notice => 
              notice.title && notice.title.toLowerCase().includes(titleKeyword)
            )
          }
          
          // 按标签过滤
          if (searchForm.tags && searchForm.tags.length > 0) {
            filteredList = filteredList.filter(notice => {
              if (!notice.tags) return false
              const noticeTags = notice.tags.split(',')
              return searchForm.tags.some(tag => noticeTags.includes(tag))
            })
          }
          
          noticeList.value = filteredList
          total.value = filteredList.length
          
          // 如果没有结果，显示提示
          if (filteredList.length === 0) {
            ElMessage.info('没有找到匹配的通知')
          }
        } else {
          ElMessage.error(res.msg || '搜索通知失败')
        }
      } catch (error) {
        console.error('搜索通知失败', error)
        ElMessage.error('搜索通知失败')
      } finally {
        loading.value = false
      }
    }

    // 重置搜索条件
    const resetSearch = () => {
      searchForm.title = ''
      searchForm.tags = []
      getNoticeList() // 重置后获取全部列表
    }

    // 选择变化处理
    const handleSelectionChange = (selection) => {
      selectedNotices.value = selection
    }

    // 打开添加对话框
    const openAddDialog = () => {
      dialogType.value = 'add'
      resetForm()
      // 设置一些默认值，如果需要的话
      noticeForm.tags = [] // 确保标签为空数组
      dialogVisible.value = true
    }

    // 编辑通知
    const handleEdit = (row) => {
      dialogType.value = 'edit'
      resetForm()
      Object.assign(noticeForm, {
        id: row.id,
        title: row.title,
        content: row.content,
        tags: row.tags ? row.tags.split(',') : []
      })
      dialogVisible.value = true
    }

    // 删除通知
    const handleDelete = (row) => {
      ElMessageBox.confirm('确定要删除该通知吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await deleteNotice(row.id)
          if (res.code === 1) {
            ElMessage.success('删除成功')
            getNoticeList()
          } else {
            ElMessage.error(res.msg || '删除失败')
          }
        } catch (error) {
          console.error('删除通知失败', error)
          ElMessage.error('删除通知失败')
        }
      }).catch(() => {})
    }

    // 批量删除
    const batchDelete = () => {
      if (selectedNotices.value.length === 0) {
        ElMessage.warning('请选择要删除的通知')
        return
      }
      
      ElMessageBox.confirm(`确定要删除选中的 ${selectedNotices.value.length} 条通知吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const ids = selectedNotices.value.map(item => item.id)
          const res = await batchDeleteNotices(ids)
          if (res.code === 1) {
            ElMessage.success('批量删除成功')
            getNoticeList()
          } else {
            ElMessage.error(res.msg || '批量删除失败')
          }
        } catch (error) {
          console.error('批量删除通知失败', error)
          ElMessage.error('批量删除通知失败')
        }
      }).catch(() => {})
    }

    // 分页处理
    const handleSizeChange = (val) => {
      pageSize.value = val
      getNoticeList()
    }

    const handleCurrentChange = (val) => {
      page.value = val
      getNoticeList()
    }

    // 提交表单
    const submitForm = () => {
      if (!noticeFormRef.value) {
        ElMessage.warning('表单不存在')
        return
      }

      noticeFormRef.value.validate(async (valid) => {
        if (valid) {
          submitLoading.value = true // 开始提交，显示加载状态
          
          const formData = {
            title: noticeForm.title.trim(),
            content: noticeForm.content.trim(),
            tags: Array.isArray(noticeForm.tags) ? noticeForm.tags.join(',') : ''
          }

          if (dialogType.value === 'edit') {
            formData.id = noticeForm.id
          }

          try {
            const actionFn = dialogType.value === 'add' ? addNotice : updateNotice
            console.log(`${dialogType.value === 'add' ? '添加' : '更新'}通知，数据:`, formData)
            
            const res = await actionFn(formData)
            if (res.code === 1) {
              ElMessage.success(dialogType.value === 'add' ? '发布成功' : '更新成功')
              dialogVisible.value = false
              getNoticeList() // 刷新列表
            } else {
              ElMessage.error(res.msg || (dialogType.value === 'add' ? '发布失败' : '更新失败'))
            }
          } catch (error) {
            console.error(dialogType.value === 'add' ? '发布通知失败' : '更新通知失败', error)
            ElMessage.error(dialogType.value === 'add' ? '发布通知失败' : '更新通知失败')
          } finally {
            submitLoading.value = false // 结束提交，隐藏加载状态
          }
        } else {
          ElMessage.warning('请填写必要的表单项')
          return false
        }
      })
    }

    // 重置表单
    const resetForm = () => {
      if (noticeFormRef.value) {
        nextTick(() => {
          noticeFormRef.value.resetFields()
        })
      }
      noticeForm.id = null
      noticeForm.title = ''
      noticeForm.content = ''
      noticeForm.tags = []
    }

    // 格式化日期
    const formatDate = (date) => {
      if (!date) return ''
      // 创建日期对象
      const dateObj = new Date(date)
      // 减去8小时，因为后端返回的已经是中国时间（UTC+8）
      const correctedDate = new Date(dateObj.getTime() - 8 * 60 * 60 * 1000)
      return correctedDate.toLocaleString()
    }

    onMounted(() => {
      getNoticeList()
    })

    return {
      loading,
      submitLoading,
      noticeList,
      selectedNotices,
      dialogVisible,
      dialogType,
      noticeFormRef,
      noticeForm,
      noticeRules,
      page,
      pageSize,
      total,
      searchForm,
      tagOptions,
      getNoticeList,
      resetSearch,
      handleSelectionChange,
      openAddDialog,
      handleEdit,
      handleDelete,
      batchDelete,
      handleSizeChange,
      handleCurrentChange,
      submitForm,
      formatDate,
      searchNotices,
      Search,
      Refresh,
      Plus,
      Delete,
      Edit
    }
  }
}
</script>

<style scoped>
.notice-management {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-container {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  align-items: center;
}

.filter-item {
  display: flex;
  align-items: center;
  margin-right: 15px;
}

.filter-label {
  margin-right: 8px;
  white-space: nowrap;
}

.batch-actions {
  margin-bottom: 15px;
}

.table-container {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.notice-form {
  margin: 0 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.el-tag {
  margin-right: 5px;
  margin-bottom: 5px;
}

/* 增加表单样式 */
.notice-form .el-textarea__inner {
  font-family: inherit;
  line-height: 1.5;
}

.notice-form .el-input__count-inner,
.notice-form .el-textarea__count {
  background: transparent;
  font-size: 12px;
  color: #909399;
}
</style> 