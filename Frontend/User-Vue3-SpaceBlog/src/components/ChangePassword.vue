<template>
  <el-button type="primary" text @click="visible = true">修改密码</el-button>
  <el-dialog
    v-model="visible"
    title="修改密码"
    width="min(420px, 92vw)"
    append-to-body
    destroy-on-close
    :show-close="!saving"
    :close-on-click-modal="false"
    :close-on-press-escape="!saving"
    @closed="reset"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top"
             :disabled="saving" @submit.prevent="submit">
      <el-form-item label="当前密码" prop="oldPassword">
        <el-input v-model="form.oldPassword" type="password" show-password autocomplete="current-password" />
      </el-form-item>
      <el-form-item label="新密码" prop="newPassword">
        <el-input v-model="form.newPassword" type="password" show-password autocomplete="new-password"
                  placeholder="至少 8 位" />
      </el-form-item>
      <el-form-item label="确认新密码" prop="confirm">
        <el-input v-model="form.confirm" type="password" show-password autocomplete="new-password" />
      </el-form-item>
      <div style="text-align: right">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" native-type="submit" :loading="saving">确认修改并重新登录</el-button>
      </div>
    </el-form>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { changePassword } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const visible = ref(false)
const saving = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const rules: FormRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, min: 8, whitespace: true, message: '新密码至少 8 位，且不能全为空格', trigger: 'blur' },
    {
      validator: (_, value, done) => done(value === form.oldPassword ? '新密码不能与当前密码相同' : undefined),
      trigger: 'blur'
    }
  ],
  confirm: [{
    validator: (_, value, done) => done(value && value === form.newPassword ? undefined : '请再次输入相同的新密码'),
    trigger: 'blur'
  }]
}

function reset() {
  form.oldPassword = form.newPassword = form.confirm = ''
}

async function submit() {
  if (saving.value || !formRef.value) return
  saving.value = true
  try {
    if (!(await formRef.value.validate().catch(() => false))) return
    await changePassword(form.oldPassword, form.newPassword)
    reset()
    visible.value = false
    userStore.clearUserInfo()
    ElMessage.success('密码修改成功，请重新登录')
    await router.replace({ name: 'Login' })
  } catch {
    // 请求拦截器统一展示错误。
    form.oldPassword = ''
  } finally {
    saving.value = false
  }
}
</script>
