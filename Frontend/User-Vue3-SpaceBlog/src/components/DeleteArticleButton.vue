<template>
  <el-button text type="danger" :loading="deleting" @click="confirmDelete">删除文章</el-button>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteArticle } from '@/api/article/articleEditorV2Api'

const props = defineProps<{ articleId: number }>()
const router = useRouter()
const deleting = ref(false)

async function confirmDelete() {
  const id = props.articleId
  const confirmed = await ElMessageBox.confirm(
    '删除后，你和其他人都无法再查看这篇文章。确定删除吗？',
    '删除文章',
    { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
  ).catch(() => false)
  if (!confirmed || deleting.value || id !== props.articleId) return

  deleting.value = true
  try {
    await deleteArticle(id)
    ElMessage.success('文章已删除')
    await router.replace({ name: 'Person' })
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '删除失败，请稍后重试')
  } finally {
    deleting.value = false
  }
}
</script>
