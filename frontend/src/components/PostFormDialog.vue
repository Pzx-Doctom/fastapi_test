<template>
  <el-dialog
    :model-value="modelValue"
    :title="mode === 'edit' ? '编辑文章' : '发布文章'"
    width="560px"
    @update:model-value="(v) => emit('update:modelValue', v)"
    @open="initForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="72px">
      <el-form-item label="标题" prop="title">
        <el-input v-model="form.title" placeholder="请输入文章标题" maxlength="200" show-word-limit />
      </el-form-item>
      <el-form-item label="作者" prop="author">
        <el-input v-model="form.author" placeholder="选填,默认匿名" maxlength="100" />
      </el-form-item>
      <el-form-item label="正文" prop="content">
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="6"
          placeholder="写点什么吧..."
          maxlength="5000"
          show-word-limit
        />
      </el-form-item>
      <el-form-item label="状态">
        <el-switch
          v-model="form.published"
          active-text="立即发布"
          inactive-text="存为草稿"
          inline-prompt
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleConfirm">
        {{ mode === 'edit' ? '保存修改' : '发布' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  mode: { type: String, default: 'create' }, // 'create' | 'edit'
  post: { type: Object, default: null },
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({ title: '', content: '', author: '', published: true })

const rules = {
  title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
  content: [{ required: true, message: '正文不能为空', trigger: 'blur' }],
}

// 打开弹窗时,根据模式回填表单
function initForm() {
  if (props.mode === 'edit' && props.post) {
    form.title = props.post.title || ''
    form.content = props.post.content || ''
    form.author = props.post.author || ''
    form.published = props.post.published !== false
  } else {
    form.title = ''
    form.content = ''
    form.author = ''
    form.published = true
  }
}

async function handleConfirm() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    // 表单校验未通过,中止提交
    return
  }
  submitting.value = true
  const payload = {
    title: form.title.trim(),
    content: form.content.trim(),
    author: form.author.trim() || null,
    published: form.published,
  }
  emit('saved', payload)
}

defineExpose({ stopSubmitting: () => (submitting.value = false) })
</script>
