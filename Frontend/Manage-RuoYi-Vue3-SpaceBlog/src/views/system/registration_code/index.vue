<template>
  <div class="app-container">
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['system:registration_code:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['system:registration_code:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Refresh" @click="getList">刷新</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="regCodeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="注册码" align="center" prop="code" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="170">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="剩余时长" align="center" width="140">
        <template #default="scope">
          <span>{{ formatRemain(scope.row.remainSeconds) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.remainSeconds > 0 ? 'success' : 'danger'">
            {{ scope.row.remainSeconds > 0 ? '有效' : '已过期' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button
            link type="primary" icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['system:registration_code:edit']"
          >修改</el-button>
          <el-button
            link type="primary" icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['system:registration_code:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增或修改注册码对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="regCodeRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="注册码" prop="code">
          <el-input
            v-model="form.code"
            placeholder="留空则自动生成"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="过期时间" prop="expireTime">
          <el-date-picker
            v-model="form.expireTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择过期时间"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="RegistrationCode">
import { listRegistrationCode, addRegistrationCode, updateRegistrationCode, delRegistrationCode } from "@/api/system/registrationCode"

const { proxy } = getCurrentInstance()

const regCodeList = ref([])
const open = ref(false)
const loading = ref(true)
const ids = ref([])
const multiple = ref(true)
const title = ref("")
const isEdit = ref(false)

const data = reactive({
  form: {},
  rules: {
    expireTime: [
      { required: true, message: "过期时间不能为空", trigger: "change" }
    ]
  }
})
const { form, rules } = toRefs(data)

/** 查询注册码管理列表 */
function getList() {
  loading.value = true
  listRegistrationCode().then(response => {
    regCodeList.value = response.rows
    loading.value = false
  })
}

/** 剩余秒数转为可读时长 */
function formatRemain(seconds) {
  if (seconds == null) return "-"
  seconds = Number(seconds)
  if (seconds <= 0) return "已过期"
  const d = Math.floor(seconds / 86400)
  const h = Math.floor((seconds % 86400) / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  let str = ""
  if (d > 0) str += d + "天"
  if (h > 0) str += h + "小时"
  if (m > 0) str += m + "分"
  return str || "不足1分钟"
}

/** 禁止选择今天之前的日期 */
function disabledDate(date) {
  const now = new Date()
  now.setHours(0, 0, 0, 0)
  return date.getTime() < now.getTime()
}

// 表单重置
function reset() {
  form.value = {
    code: null,
    expireTime: null
  }
  proxy.resetForm("regCodeRef")
}

// 取消按钮
function cancel() {
  open.value = false
  reset()
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  isEdit.value = false
  open.value = true
  title.value = "新增注册码"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  isEdit.value = true
  form.value.code = row.code
  // 预填过期时间 = 当前时间 + 剩余秒数（无效/过期则留空待重新选择）
  if (row.remainSeconds != null && Number(row.remainSeconds) > 0) {
    form.value.expireTime = proxy.parseTime(new Date(Date.now() + Number(row.remainSeconds) * 1000))
  }
  open.value = true
  title.value = "修改注册码"
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["regCodeRef"].validate(valid => {
    if (valid) {
      if (isEdit.value) {
        updateRegistrationCode(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addRegistrationCode(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.code)
  multiple.value = !selection.length
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _codes = row.code || ids.value.join(",")
  proxy.$modal.confirm('是否确认删除注册码"' + _codes + '"？').then(function() {
    return delRegistrationCode(_codes)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

getList()
</script>
