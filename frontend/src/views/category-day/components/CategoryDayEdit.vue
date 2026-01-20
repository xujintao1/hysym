<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑品类日' : '新建品类日'"
    width="700px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <!-- 活动名称 -->
      <el-form-item label="活动名称" prop="activityName">
        <el-input
          v-model="form.activityName"
          placeholder="如: 美妆节 彩妆专场"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <!-- 品类选择 -->
      <el-form-item label="品类" prop="categoryId">
        <el-cascader
          v-model="form.categoryId"
          :options="categoryOptions"
          :props="cascaderProps"
          placeholder="请选择品类"
          clearable
          filterable
          style="width: 100%"
          @change="handleCategoryChange"
        />
        <div v-if="selectedCategory" class="category-info">
          <el-tag size="small" type="success">
            已选: {{ selectedCategory.categoryName }}
          </el-tag>
        </div>
      </el-form-item>

      <!-- Banner图片 -->
      <el-form-item label="Banner图片" prop="bannerImage">
        <el-upload
          class="banner-uploader"
          action="/api/upload/image"
          :show-file-list="false"
          :on-success="handleBannerSuccess"
          :before-upload="beforeBannerUpload"
        >
          <img v-if="form.bannerImage" :src="form.bannerImage" class="banner-preview" />
          <el-icon v-else class="banner-uploader-icon"><Plus /></el-icon>
        </el-upload>
        <div class="upload-tip">建议尺寸: 750x300px，支持 jpg/png，大小不超过 2MB</div>
      </el-form-item>

      <!-- 活动描述 -->
      <el-form-item label="活动描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          placeholder="如: 精选美妆护肤好物，限时优惠！"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <!-- 活动时间 -->
      <el-form-item label="活动时间">
        <el-col :span="11">
          <el-form-item prop="startTime">
            <el-date-picker
              v-model="form.startTime"
              type="datetime"
              placeholder="开始时间"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="2" style="text-align: center">至</el-col>
        <el-col :span="11">
          <el-form-item prop="endTime">
            <el-date-picker
              v-model="form.endTime"
              type="datetime"
              placeholder="结束时间"
              value-format="YYYY-MM-DDTHH:mm:ss"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-form-item>

      <!-- 排序 -->
      <el-form-item label="排序">
        <el-input-number
          v-model="form.sortOrder"
          :min="0"
          :max="999"
          placeholder="数字越小越靠前"
        />
      </el-form-item>

      <!-- 状态 -->
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="2">未开始</el-radio>
          <el-radio :value="1">进行中</el-radio>
          <el-radio :value="0">已结束</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script>
import { getCategoryTree } from '@/api/category'
import request from '@/api/request'

export default {
  name: 'CategoryDayEdit',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    formData: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      submitting: false,
      categoryOptions: [],
      selectedCategory: null,
      form: {
        id: null,
        activityName: '',
        categoryId: null,
        categoryName: '',
        bannerImage: '',
        description: '',
        startTime: '',
        endTime: '',
        sortOrder: 0,
        status: 1
      },
      // 级联选择器配置
      cascaderProps: {
        value: 'id',
        label: 'categoryName',
        children: 'children',
        checkStrictly: true,
        emitPath: false
      },
      // 表单验证规则
      rules: {
        activityName: [
          { required: true, message: '请输入活动名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在2到50个字符', trigger: 'blur' }
        ],
        categoryId: [
          { required: true, message: '请选择品类', trigger: 'change' }
        ],
        bannerImage: [
          { required: true, message: '请上传Banner图片', trigger: 'change' }
        ],
        description: [
          { required: true, message: '请输入活动描述', trigger: 'blur' }
        ],
        startTime: [
          { required: true, message: '请选择开始时间', trigger: 'change' }
        ],
        endTime: [
          { required: true, message: '请选择结束时间', trigger: 'change' }
        ]
      }
    }
  },
  computed: {
    dialogVisible: {
      get() {
        return this.visible
      },
      set(val) {
        this.$emit('update:visible', val)
      }
    },
    isEdit() {
      return !!this.formData?.id
    }
  },
  watch: {
    formData: {
      handler(newVal) {
        if (newVal) {
          Object.assign(this.form, {
            id: newVal.id,
            activityName: newVal.activityName || '',
            categoryId: newVal.categoryId || null,
            categoryName: newVal.categoryName || '',
            bannerImage: newVal.bannerImage || '',
            description: newVal.description || '',
            startTime: newVal.startTime || '',
            endTime: newVal.endTime || '',
            sortOrder: newVal.sortOrder || 0,
            status: newVal.status ?? 1
          })
          
          if (newVal.categoryId) {
            this.findCategoryById(this.categoryOptions, newVal.categoryId)
          }
        } else {
          this.resetForm()
        }
      },
      immediate: true,
      deep: true
    }
  },
  mounted() {
    this.loadCategories()
  },
  methods: {
    // 加载分类数据
    async loadCategories() {
      try {
        const response = await getCategoryTree()
        this.categoryOptions = response || []
        console.log('品类数据加载成功:', this.categoryOptions.length, '条')
      } catch (error) {
        console.error('加载分类失败:', error)
        this.$message.error('加载分类失败')
      }
    },
    
    // 递归查找品类
    findCategoryById(tree, id) {
      if (!tree || !Array.isArray(tree)) return null
      
      for (const item of tree) {
        if (item.id === id) {
          this.selectedCategory = item
          return item
        }
        if (item.children && item.children.length > 0) {
          const found = this.findCategoryById(item.children, id)
          if (found) return found
        }
      }
      return null
    },
    
    // 品类选择变化
    handleCategoryChange(value) {
      console.log('品类选择变化:', value)
      if (value) {
        const category = this.findCategoryById(this.categoryOptions, value)
        if (category) {
          this.selectedCategory = category
          this.form.categoryName = category.categoryName
          console.log('已选品类:', category.categoryName)
        }
      } else {
        this.selectedCategory = null
        this.form.categoryName = ''
      }
    },
    
    // Banner图片上传成功
    handleBannerSuccess(response) {
      if (response.code === 200) {
        this.form.bannerImage = response.data
        this.$message.success('上传成功')
      } else {
        this.$message.error(response.message || '上传失败')
      }
    },
    
    // Banner图片上传前验证
    beforeBannerUpload(file) {
      const isImage = file.type.startsWith('image/')
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isImage) {
        this.$message.error('只能上传图片文件!')
        return false
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过2MB!')
        return false
      }
      return true
    },
    
    // 提交表单
    async handleSubmit() {
      try {
        await this.$refs.formRef.validate()
        
        // 验证时间
        if (this.form.endTime && this.form.startTime >= this.form.endTime) {
          this.$message.error('结束时间必须大于开始时间')
          return
        }
        
        this.submitting = true
        
        const submitData = {
          ...this.form,
          categoryName: this.selectedCategory?.categoryName || this.form.categoryName
        }
        
        console.log('提交数据:', submitData)
        
        // 发送请求
        const url = this.isEdit ? '/api/category-day' : '/api/category-day'
        const method = this.isEdit ? 'put' : 'post'
        
        const response = await axios[method](url, submitData)
        
        if (response.data.code === 200) {
          this.$message.success(this.isEdit ? '修改成功' : '创建成功')
          this.$emit('success')
          this.handleClose()
        } else {
          this.$message.error(response.data.message || '操作失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        if (error.message) {
          this.$message.error(error.message)
        }
      } finally {
        this.submitting = false
      }
    },
    
    // 重置表单
    resetForm() {
      Object.assign(this.form, {
        id: null,
        activityName: '',
        categoryId: null,
        categoryName: '',
        bannerImage: '',
        description: '',
        startTime: '',
        endTime: '',
        sortOrder: 0,
        status: 1
      })
      this.selectedCategory = null
      this.$refs.formRef?.clearValidate()
    },
    
    // 关闭对话框
    handleClose() {
      this.resetForm()
      this.dialogVisible = false
    }
  }
}
</script>

<style scoped lang="scss">
.category-info {
  margin-top: 8px;
}

.banner-uploader {
  :deep(.el-upload) {
    border: 1px dashed var(--el-border-color);
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: var(--el-transition-duration-fast);
    
    &:hover {
      border-color: var(--el-color-primary);
    }
  }
}

.banner-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.banner-preview {
  width: 178px;
  height: 100px;
  display: block;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
