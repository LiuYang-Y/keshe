<template>
  <div class="article-management">
    <div class="search-box">
      <el-form :inline="true" :model="searchForm" class="form-inline">
        <el-form-item label="资讯标题">
          <el-input v-model="searchForm.title" placeholder="请输入资讯标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option :value="1" label="上架"></el-option>
            <el-option :value="0" label="下架"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="operation-box">
      <el-button type="primary" @click="handleOpenDialog('add')">
        <el-icon><Plus /></el-icon> 新增资讯
      </el-button>
      <el-button @click="fetchArticles">
        <el-icon><Refresh /></el-icon> 刷新
      </el-button>
    </div>

    <div class="statistics-cards">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon blue-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.total }}</span>
              <span class="stat-title">已发布</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon orange-icon">
              <i class="el-icon-download"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.draft }}</span>
              <span class="stat-title">已下架</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon green-icon">
              <i class="el-icon-view"></i>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ totalViewCount }}</span>
              <span class="stat-title">总浏览量</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-table
      v-loading="loading"
      :data="articleList"
      border
      style="width: 100%"
      :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
    >
      <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
      <el-table-column label="封面图" width="120" align="center">
        <template #default="scope">
          <el-image
            :src="scope.row.coverImage"
            style="width: 80px; height: 60px"
            fit="cover"
            :preview-src-list="[scope.row.coverImage]"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip></el-table-column>
      <el-table-column prop="summary" label="摘要" min-width="230" show-overflow-tooltip></el-table-column>
      <el-table-column prop="viewCount" label="浏览量" width="100" align="center"></el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="scope">
          <el-switch
            v-model="scope.row.status"
            :active-value="1"
            :inactive-value="0"
            @change="handleStatusChange(scope.row)"
          ></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="180" align="center">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleOpenDialog('edit', scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <span>共 {{ total }} 条</span>
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="prev, pager, next, jumper"
        :total="total"
      ></el-pagination>
      <span>{{ page }} / {{ Math.ceil(total / pageSize) }} 页</span>
    </div>

    <!-- 文章编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="70%"
      :before-close="handleDialogClose"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="资讯标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资讯标题"></el-input>
        </el-form-item>
        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="avatar-uploader"
            :action="uploadUrl"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :headers="uploadHeaders"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="avatar">
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">建议上传16:9比例图片，最佳尺寸：900×506px</div>
        </el-form-item>
        <el-form-item label="资讯摘要" prop="summary">
          <el-input 
            v-model="form.summary" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入资讯摘要（最多500字）"
            maxlength="500"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item label="资讯内容" prop="content">
          <div class="article-editor">
            <div ref="editorToolbar" class="editor-toolbar"></div>
            <div ref="editorContent" class="editor-content"></div>
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handleDialogClose">取 消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import {
  getArticleList,
  getArticleById,
  addArticle,
  updateArticle,
  deleteArticle,
  updateArticleStatus,
  uploadArticleCover,
  uploadArticleImage,
  getArticleStats
} from '@/api/article';
import { formatDate } from '@/utils/date';
import { Plus, Refresh, Picture } from '@element-plus/icons-vue';
import { getToken, getTabId } from '@/utils/auth';
import E from 'wangeditor'; // 直接引入wangeditor

export default {
  name: 'ArticleManagement',
  components: {
    Plus,
    Refresh,
    Picture
  },
  data() {
    return {
      // 搜索表单
      searchForm: {
        title: '',
        status: null
      },
      // 文章列表数据
      articleList: [],
      // 分页数据
      page: 1,
      pageSize: 10,
      total: 0,
      // 加载状态
      loading: false,
      // 统计数据
      stats: {
        total: 0,
        published: 0,
        draft: 0
      },
      totalViewCount: 0,
      // 对话框数据
      dialogVisible: false,
      dialogType: 'add', // 'add' or 'edit'
      submitLoading: false,
      // 文章表单
      form: {
        id: null,
        title: '',
        content: '',
        summary: '',
        coverImage: '',
        status: 1
      },
      // 验证规则
      rules: {
        title: [
          { required: true, message: '请输入资讯标题', trigger: 'blur' },
          { max: 200, message: '标题最多200个字符', trigger: 'blur' }
        ],
        coverImage: [
          { required: true, message: '请上传封面图片', trigger: 'change' }
        ],
        summary: [
          { max: 500, message: '摘要最多500个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入资讯内容', trigger: 'blur' }
        ]
      },
      // 上传相关
      uploadUrl: '/api/article/upload/cover',
      uploadHeaders: {
        Authorization: `Bearer ${localStorage.getItem('token')}` || ''
      },
      // 编辑器相关
      editor: null
    };
  },
  computed: {
    // 对话框标题
    dialogTitle() {
      return this.dialogType === 'add' ? '新增资讯' : '编辑资讯';
    }
  },
  created() {
    this.fetchArticles();
    this.fetchArticleStats();
    this.updateUploadHeaders();
  },
  mounted() {
    this.fetchArticles();
  },
  beforeUnmount() {
    // 销毁编辑器
    this.destroyEditor();
  },
  methods: {
    formatDate,
    
    // 初始化编辑器
    initEditor() {
      if (this.editor) {
        this.destroyEditor();
      }
      
      this.$nextTick(() => {
        const token = getToken();
        // 创建编辑器实例
        const editor = new E(this.$refs.editorToolbar, this.$refs.editorContent);
        
        // 配置编辑器
        editor.config.placeholder = '请输入资讯内容...';
        editor.config.zIndex = 100;
        
        // 配置图片上传
        editor.config.uploadImgServer = '/api/article/upload/image';
        editor.config.uploadImgMaxSize = 5 * 1024 * 1024; // 5MB
        editor.config.uploadImgAccept = ['jpg', 'jpeg', 'png', 'gif'];
        editor.config.uploadFileName = 'file';
        editor.config.uploadImgHeaders = {
          Authorization: token
        };
        
        // 自定义上传图片的处理
        editor.config.customUploadImg = async (resultFiles, insertImgFn) => {
          try {
            // 使用第一张图片进行上传演示
            const file = resultFiles[0];
            const formData = new FormData();
            formData.append('file', file);
            
            // 调用API上传
            const res = await uploadArticleImage(formData);
            
            if (res.code === 1 && res.data) {
              // 插入图片到编辑器
              insertImgFn(res.data);
            } else {
              this.$message.error(res.msg || '图片上传失败');
            }
          } catch (err) {
            console.error('图片上传失败:', err);
            this.$message.error('图片上传失败');
          }
        };
        
        // 监听内容变化，同步到表单
        editor.config.onchange = (html) => {
          this.form.content = html;
        };
        
        // 创建编辑器
        editor.create();
        
        // 保存编辑器实例
        this.editor = editor;
        
        // 设置内容
        if (this.form.content) {
          editor.txt.html(this.form.content);
        }
      });
    },
    
    // 销毁编辑器
    destroyEditor() {
      if (this.editor) {
        this.editor.destroy();
        this.editor = null;
      }
    },
    
    // 获取文章列表
    fetchArticles() {
      this.loading = true;
      const params = {
        title: this.searchForm.title,
        status: this.searchForm.status,
        pageNum: this.page,
        pageSize: this.pageSize
      };
      
      getArticleList(params)
        .then(response => {
          if (response.code === 1) {
            this.articleList = response.data.list;
            this.total = response.data.total;
            // 计算总浏览量
            this.totalViewCount = this.articleList.reduce((sum, article) => sum + (article.viewCount || 0), 0);
          } else {
            this.$message.error(response.msg || '获取文章列表失败');
          }
        })
        .catch(error => {
          console.error('获取文章列表错误:', error);
          this.$message.error('获取文章列表失败');
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    // 获取文章统计数据
    fetchArticleStats() {
      getArticleStats()
        .then(response => {
          if (response.code === 1) {
            this.stats = response.data;
          }
        })
        .catch(error => {
          console.error('获取统计数据错误:', error);
        });
    },
    
    // 处理搜索
    handleSearch() {
      this.page = 1;
      this.fetchArticles();
    },
    
    // 更新上传请求头中的token
    updateUploadHeaders() {
      // 使用auth工具获取token
      const token = getToken();
      
      if (token) {
        this.uploadHeaders = {
          Authorization: token // 不添加Bearer前缀，直接使用token
        };
        console.log('已更新上传请求头中的token');
      } else {
        console.warn('未找到token，上传可能会失败');
      }
    },
    
    // 处理重置
    handleReset() {
      this.searchForm = {
        title: '',
        status: null
      };
      this.page = 1;
      this.fetchArticles();
    },
    
    // 处理页码变化
    handleCurrentChange(val) {
      this.page = val;
      this.fetchArticles();
    },
    
    // 处理每页数量变化
    handleSizeChange(val) {
      this.pageSize = val;
      this.page = 1;
      this.fetchArticles();
    },
    
    // 打开对话框
    handleOpenDialog(type, row) {
      // 重置表单
      this.resetForm();
      
      // 确保上传请求头是最新的
      this.updateUploadHeaders();
      
      if (type === 'add') {
        this.dialogType = 'add';
        this.dialogVisible = true;
        this.$nextTick(() => {
          this.initEditor();
        });
      } else {
        this.dialogType = 'edit';
        // 获取文章详情
        getArticleById(row.id)
          .then(response => {
            if (response.code === 1) {
              this.form = response.data;
              this.dialogVisible = true;
              this.$nextTick(() => {
                this.initEditor();
              });
            } else {
              this.$message.error(response.msg || '获取文章详情失败');
            }
          })
          .catch(error => {
            console.error('获取文章详情错误:', error);
            this.$message.error('获取文章详情失败');
          });
      }
    },
    
    // 关闭对话框
    handleDialogClose() {
      this.dialogVisible = false;
      this.destroyEditor();
      this.resetForm();
    },
    
    // 重置表单
    resetForm() {
      this.form = {
        id: null,
        title: '',
        content: '',
        summary: '',
        coverImage: '',
        status: 1
      };
      
      // 如果表单引用存在，重置验证
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields();
      }
    },
    
    // 提交表单
    submitForm() {
      this.$refs.formRef.validate(valid => {
        if (valid) {
          this.submitLoading = true;
          
          const submitRequest = this.form.id
            ? updateArticle(this.form.id, this.form)
            : addArticle(this.form);
            
          submitRequest
            .then(response => {
              if (response.code === 1) {
                this.$message.success(this.form.id ? '修改成功' : '新增成功');
                this.dialogVisible = false;
                this.fetchArticles();
                this.fetchArticleStats();
              } else {
                this.$message.error(response.msg || '保存失败');
              }
            })
            .catch(error => {
              console.error('保存文章错误:', error);
              this.$message.error('保存失败');
            })
            .finally(() => {
              this.submitLoading = false;
            });
        }
      });
    },
    
    // 删除文章
    handleDelete(row) {
      this.$confirm('确定要删除该文章吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteArticle(row.id)
          .then(response => {
            if (response.code === 1) {
              this.$message.success('删除成功');
              this.fetchArticles();
              this.fetchArticleStats();
            } else {
              this.$message.error(response.msg || '删除失败');
            }
          })
          .catch(error => {
            console.error('删除文章错误:', error);
            this.$message.error('删除失败');
          });
      }).catch(() => {});
    },
    
    // 更新文章状态
    handleStatusChange(row) {
      const status = row.status;
      const statusText = status === 1 ? '上架' : '下架';
      
      updateArticleStatus(row.id, status)
        .then(response => {
          if (response.code === 1) {
            this.$message.success(`${statusText}成功`);
            this.fetchArticleStats();
          } else {
            this.$message.error(response.msg || `${statusText}失败`);
            // 恢复原状态
            row.status = status === 1 ? 0 : 1;
          }
        })
        .catch(error => {
          console.error('更新状态错误:', error);
          this.$message.error(`${statusText}失败`);
          // 恢复原状态
          row.status = status === 1 ? 0 : 1;
        });
    },
    
    // 上传前验证
    beforeUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;
      
      if (!isImage) {
        this.$message.error('上传文件只能是图片格式!');
        return false;
      }
      
      if (!isLt2M) {
        this.$message.error('上传图片大小不能超过 2MB!');
        return false;
      }
      
      return true;
    },
    
    // 上传成功回调
    handleUploadSuccess(response, file) {
      if (response.code === 1) {
        this.form.coverImage = response.data;
      } else {
        this.$message.error(response.msg || '上传失败');
      }
    }
  }
};
</script>

<style scoped>
.article-management {
  padding: 20px;
}

.search-box {
  background-color: #fff;
  padding: 18px;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.operation-box {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-start;
}

.statistics-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  color: white;
  margin-right: 20px;
}

.blue-icon {
  background-color: #409eff;
}

.orange-icon {
  background-color: #f56c6c;
}

.green-icon {
  background-color: #67c23a;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-title {
  font-size: 14px;
  color: #909399;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader .el-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #409EFF;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 178px;
  height: 100px;
  display: block;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

/* 富文本编辑器样式 */
.editor-container {
  border: 1px solid #ccc;
  z-index: 100;
  width: 100%;
  min-height: 450px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 15px;
}

:deep(.w-e-text-container) {
  min-height: 380px !important;
}

:deep(.w-e-toolbar) {
  border-bottom: 1px solid #eee;
  background-color: #fafafa;
}

:deep(.w-e-text-placeholder) {
  font-style: italic;
  color: #aaa;
}

:deep(.w-e-menu-item-active) {
  background-color: #f0f0f0 !important;
}

:deep(.w-e-menu) {
  z-index: 101;
}

:deep(.w-e-modal),
:deep(.w-e-panel) {
  z-index: 102 !important;
}

/* 新的编辑器样式 */
.article-editor {
  border: 1px solid #ccc;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 15px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.editor-toolbar {
  border-bottom: 1px solid #ddd;
}

.editor-content {
  height: 400px;
  overflow-y: auto;
}

:deep(.w-e-text-container) {
  height: 370px !important;
}

:deep(.w-e-menu-panel) {
  z-index: 10000 !important;
}
</style> 