<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入标题"
          clearable
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="作者" prop="authorName">
        <el-input v-model.trim="queryParams.authorName" placeholder="输入部分用户名" clearable
                  @keyup.enter="handleQuery" @clear="handleQuery" />
      </el-form-item>
      <el-form-item label="作者 ID" prop="userCreateBy">
        <el-input v-model.trim="queryParams.userCreateBy" placeholder="精确匹配用户 ID" clearable
                  @keyup.enter="handleQuery" @clear="handleQuery" />
      </el-form-item>
      <el-form-item label="是否显示" prop="isShow">
        <el-select v-model="queryParams.isShow" placeholder="请选择是否显示" clearable style="width: 100px">
          <el-option
            v-for="dict in x_atricle_is_show"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="文章状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择文章状态" clearable style="width: 100px">
          <el-option
            v-for="dict in x_article_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="发表时间" style="width: 308px">
        <el-date-picker
          v-model="daterangePublishedAt"
          value-format="YYYY-MM-DD"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        ></el-date-picker>
      </el-form-item>
      <template v-if="advanced">
        <el-form-item label="后台创建人ID" prop="adminCreateBy">
          <el-input
            v-model="queryParams.adminCreateBy"
            placeholder="请输入后台创建人ID"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="创建时间" style="width: 308px">
          <el-date-picker
            v-model="daterangeCreateTime"
            value-format="YYYY-MM-DD"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="后台更新人ID" prop="adminUpdateBy">
          <el-input
            v-model="queryParams.adminUpdateBy"
            placeholder="请输入后台更新人ID"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="用户更新人ID" prop="userUpdateBy">
          <el-input
            v-model="queryParams.userUpdateBy"
            placeholder="请输入用户更新人ID"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="更新时间" style="width: 308px">
          <el-date-picker
            v-model="daterangeUpdateTime"
            value-format="YYYY-MM-DD"
            type="daterange"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          ></el-date-picker>
        </el-form-item>
      </template>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        <el-button type="primary" plain icon="ArrowDown" @click="toggleAdvanced">{{ advanced ? '收起' : '展开' }}</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['system:article:add']"
        >新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['system:article:edit']"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="Download"
          @click="handleExport"
          v-hasPermi="['system:article:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="articleList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="文章ID" align="center" prop="id" />
      <el-table-column label="标题" align="center" prop="title" min-width="160" show-overflow-tooltip />
      <el-table-column label="作者" min-width="174">
        <template #default="{ row }">
          <template v-if="row.authorId != null">
            <el-link type="primary" title="按该作者筛选" @click="filterAuthor(row.authorId)">
              {{ row.authorName || '未知用户' }}
            </el-link>
            <div class="author-id">ID {{ row.authorId }}</div>
          </template>
          <span v-else>{{ row.adminCreateBy != null ? '后台发布' : '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="概要" align="center" prop="summary" min-width="140" show-overflow-tooltip />
      <el-table-column label="封面图 ID" align="center" prop="coverAssetId" />
      <el-table-column label="封面图 URL" align="center" prop="coverAssetUrl" width="100">
        <template #default="scope">
          <image-preview :src="scope.row.coverAssetUrl" :width="50" :height="50"/>
        </template>
      </el-table-column>
      <el-table-column label="点赞数" align="center" prop="likes" />
      <el-table-column label="收藏数" align="center" prop="stars" />
      <el-table-column label="浏览量" align="center" prop="views" />
      <el-table-column label="是否显示" align="center" prop="isShow">
        <template #default="scope">
          <dict-tag :options="x_atricle_is_show" :value="scope.row.isShow"/>
        </template>
      </el-table-column>
      <el-table-column label="文章状态" align="center" prop="status">
        <template #default="scope">
          <dict-tag :options="x_article_status" :value="scope.row.status"/>
        </template>
      </el-table-column>
      <el-table-column label="发表时间" align="center" prop="publishedAt" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.publishedAt, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="后台创建人ID" align="center" prop="adminCreateBy" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="后台更新人ID" align="center" prop="adminUpdateBy" />
      <el-table-column label="用户更新人ID" align="center" prop="userUpdateBy" />
      <el-table-column label="更新时间" align="center" prop="updateTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.updateTime, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="276" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:article:edit']">修改</el-button>
          <el-button link type="primary" icon="View" @click="handleViewContent(scope.row)" v-hasPermi="['system:article:query']">查看内容</el-button>
          <el-button v-hasRole="['admin']" link type="primary" icon="ChatDotRound" @click="openComments(scope.row)">评论管理</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改文章管理对话框 -->
    <el-dialog :title="title" v-model="open" width="500px" append-to-body>
      <el-form ref="articleRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="概要" prop="summary">
          <el-input v-model="form.summary" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="封面图 URL" prop="coverAssetUrl">
          <image-upload v-model="form.coverAssetUrl" :limit="1"/>
        </el-form-item>
        <el-form-item label="正文" prop="contentMd">
          <el-input v-model="form.contentMd" type="textarea" :rows="12" placeholder="请输入正文（Markdown）" />
        </el-form-item>
        <el-form-item label="是否显示" prop="isShow">
          <el-radio-group v-model="form.isShow">
            <el-radio
              v-for="dict in x_atricle_is_show"
              :key="dict.value"
              :label="parseInt(dict.value)"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="文章状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio
              v-for="dict in x_article_status"
              :key="dict.value"
              :label="parseInt(dict.value)"
            >{{dict.label}}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="commentsOpen" :title="'评论管理 · ' + selectedArticle.title" width="min(900px, 94vw)" append-to-body>
      <div v-loading="commentsLoading" class="comment-list" ref="commentList">
        <el-empty v-if="!commentsLoading && !comments.length" description="暂无可管理的评论" />
        <article v-for="{ row, depth, quoted } in commentRows" :key="row.id"
                 class="comment" :class="{ reply: depth, nested: depth > 1 }">
          <el-avatar :size="depth ? 32 : 40" :src="row.avatarUrl">
            {{ row.username?.slice(0, 1) || '用' }}
          </el-avatar>
          <div class="comment-body">
            <header>
              <strong :title="'用户 ID ' + row.userId">{{ row.username || '用户' + row.userId }}</strong>
              <span v-if="row.parentId">回复
                <span v-if="row.targetUserId" class="target">@{{ row.targetUsername || '用户' + row.targetUserId }}</span>
                <span v-else>不可用的评论</span>
              </span>
              <el-tag v-if="row.status === 3" type="info" size="small">禁止展示</el-tag>
              <el-tag v-else-if="row.parentStatus === 3" type="warning" size="small">上级已隐藏</el-tag>
              <time>{{ parseTime(row.createTime) }}</time>
            </header>
            <blockquote v-if="quoted && row.parentPreview">{{ row.parentPreview }}</blockquote>
            <div class="comment-text">{{ row.content }}</div>
            <footer>
              <span>赞 {{ row.likeCount || 0 }}</span>
              <span>踩 {{ row.dislikeCount || 0 }}</span>
              <span>回复 {{ row.replyCount || 0 }}</span>
              <el-button link :type="row.status === 1 ? 'danger' : 'primary'" @click="toggleVisibility(row)">
                {{ row.status === 1 ? '禁止展示' : '恢复展示' }}
              </el-button>
            </footer>
          </div>
        </article>
      </div>
      <pagination v-if="commentTotal" :total="commentTotal" v-model:page="commentQuery.pageNum"
                  v-model:limit="commentQuery.pageSize" :auto-scroll="false" layout="total, prev, pager, next"
                  :pager-count="5" @pagination="loadComments" />
    </el-dialog>

    <!-- 查看文章内容对话框 -->
    <el-dialog v-model="contentOpen" :title="contentTitle" width="700px" append-to-body>
      <el-scrollbar max-height="500px">
        <pre class="content-preview">{{ contentText || '（暂无正文）' }}</pre>
      </el-scrollbar>
    </el-dialog>
  </div>
</template>

<script setup name="Article">
import { listComments, changeCommentVisibility, listArticle, getArticle, getArticleContent, addArticle, updateArticle } from "@/api/system/article"

const { proxy } = getCurrentInstance()
const { x_article_status, x_atricle_is_show } = proxy.useDict('x_article_status', 'x_atricle_is_show')

const commentsOpen = ref(false)
const selectedArticle = ref({})
const comments = ref([])
const commentsLoading = ref(false)
const commentTotal = ref(0)
const commentQuery = reactive({ pageNum: 1, pageSize: 10 })
let commentRequest = 0
const commentList = ref(null)

// 保留后端分页，同页回复跟随父评论，跨页回复单独展示原文摘要。
const commentRows = computed(() => {
  const byId = new Map(comments.value.map(row => [row.id, { row, children: [] }]))
  const roots = []
  for (const item of byId.values()) {
    const parent = byId.get(item.row.parentId)
    if (parent) parent.children.push(item)
    else roots.push(item)
  }
  const rows = []
  function append(item, depth) {
    rows.push({ row: item.row, depth, quoted: depth === 0 && !!item.row.parentId })
    item.children.forEach(child => append(child, depth + 1))
  }
  roots.forEach(item => append(item, 0))
  return rows
})

function openComments(row) {
  selectedArticle.value = row
  commentQuery.pageNum = 1
  comments.value = []
  commentTotal.value = 0
  commentsOpen.value = true
  loadComments(true)
}

async function loadComments(pageChange) {
  const current = ++commentRequest
  commentsLoading.value = true
  try {
    const result = await listComments(selectedArticle.value.id, { ...commentQuery })
    if (current !== commentRequest) return
    comments.value = result.rows
    commentTotal.value = result.total
    if (pageChange) commentList.value?.scrollTo(0, 0)
  } finally {
    if (current === commentRequest) commentsLoading.value = false
  }
}

async function toggleVisibility(row) {
  const articleId = selectedArticle.value.id
  const visible = row.status === 3
  const action = visible ? '恢复展示' : '禁止展示'
  try {
    await proxy.$modal.confirm(visible ? '确认恢复展示此评论？上级评论隐藏时仍不可见。' : '确认禁止展示此评论？其下的回复也会暂时隐藏。')
  } catch {
    return
  }
  try {
    await changeCommentVisibility(articleId, row.id, visible)
    proxy.$modal.msgSuccess('已' + action)
  } finally {
    if (articleId === selectedArticle.value.id) loadComments()
  }
}

const articleList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const advanced = ref(false)
const ids = ref([])
const single = ref(true)
const total = ref(0)
const title = ref("")
const contentOpen = ref(false)
const contentTitle = ref("")
const contentText = ref("")
const daterangePublishedAt = ref([])
const daterangeCreateTime = ref([])
const daterangeUpdateTime = ref([])

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    authorName: null,
    title: null,
    summary: null,
    coverAssetId: null,
    likes: null,
    stars: null,
    views: null,
    isShow: null,
    status: null,
    publishedAt: null,
    adminCreateBy: null,
    userCreateBy: null,
    createTime: null,
    adminUpdateBy: null,
    userUpdateBy: null,
    updateTime: null
  },
  rules: {
    title: [
      { required: true, message: "标题不能为空", trigger: "blur" }
    ],
    isShow: [
      { required: true, message: "是否显示不能为空", trigger: "change" }
    ],
    status: [
      { required: true, message: "文章状态不能为空", trigger: "change" }
    ],
  }
})

const { queryParams, form, rules } = toRefs(data)

/** 查询文章管理列表 */
function getList() {
  loading.value = true
  queryParams.value.params = {}
  if (daterangePublishedAt.value?.length === 2) {
    queryParams.value.params["beginPublishedAt"] = daterangePublishedAt.value[0]
    queryParams.value.params["endPublishedAt"] = daterangePublishedAt.value[1]
  }
  if (daterangeCreateTime.value?.length === 2) {
    queryParams.value.params["beginCreateTime"] = daterangeCreateTime.value[0]
    queryParams.value.params["endCreateTime"] = daterangeCreateTime.value[1]
  }
  if (daterangeUpdateTime.value?.length === 2) {
    queryParams.value.params["beginUpdateTime"] = daterangeUpdateTime.value[0]
    queryParams.value.params["endUpdateTime"] = daterangeUpdateTime.value[1]
  }
  listArticle(queryParams.value).then(response => {
    articleList.value = response.rows
    total.value = response.total
    loading.value = false
  })
}

// 取消按钮
function cancel() {
  open.value = false
  reset()
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    title: null,
    summary: null,
    coverAssetId: null,
    coverAssetUrl: null,
    likes: null,
    stars: null,
    views: null,
    isShow: null,
    status: null,
    contentFormat: 'markdown',
    contentJson: null,
    contentMd: null,
    version: null,
    publishedAt: null,
    remark: null,
    adminCreateBy: null,
    userCreateBy: null,
    createTime: null,
    adminUpdateBy: null,
    userUpdateBy: null,
    updateTime: null
  }
  proxy.resetForm("articleRef")
}

function filterAuthor(id) {
  showSearch.value = true
  queryParams.value.authorName = null
  queryParams.value.userCreateBy = id
  handleQuery()
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

/** 重置按钮操作 */
function resetQuery() {
  daterangePublishedAt.value = []
  daterangeCreateTime.value = []
  daterangeUpdateTime.value = []
  proxy.resetForm("queryRef")
  handleQuery()
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  single.value = selection.length != 1
}

/** 新增按钮操作 */
function handleAdd() {
  reset()
  open.value = true
  title.value = "添加文章管理"
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset()
  const _id = row.id || ids.value
  getArticle(_id).then(response => {
    form.value = response.data
    // 回填正文内容（x_article_content.content_md）
    return getArticleContent(_id)
  }).then(res => {
    form.value.contentMd = res.data ? res.data.contentMd : null
  }).finally(() => {
    open.value = true
    title.value = "修改文章管理"
  })
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["articleRef"].validate(valid => {
    if (valid) {
      if (form.value.id != null) {
        updateArticle(form.value).then(response => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addArticle(form.value).then(response => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

/** 查看内容按钮操作 */
function handleViewContent(row) {
  contentTitle.value = "文章内容：" + row.title
  getArticleContent(row.id).then(res => {
    contentText.value = res.data ? res.data.contentMd : ''
    contentOpen.value = true
  })
}

/** 搜索展开/收起 */
function toggleAdvanced() {
  advanced.value = !advanced.value
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download('system/article/export', {
    ...queryParams.value
  }, `article_${new Date().getTime()}.xlsx`)
}

getList()
</script>

<style scoped>
.author-id, .comment header, .comment footer {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.comment-list {
  min-height: 120px;
  max-height: 55vh;
  overflow-y: auto;
  padding: 0 12px;
}
.comment {
  display: flex;
  gap: 16px;
  padding: 20px 0;
  border-top: 1px solid var(--el-border-color-lighter);
}
.comment.reply {
  margin-left: min(56px, 6vw);
  padding: 12px 0;
  border: 0;
}
.comment.nested { margin-left: min(104px, 12vw); }
.comment-body {
  flex: 1;
  min-width: 0;
  overflow-wrap: anywhere;
}
.comment header, .comment footer {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px 12px;
}
.comment strong {
  font-size: 14px;
  color: var(--el-text-color-primary);
}
.comment time, .comment footer .el-button { margin-left: auto; }
.comment time { font-size: 12px; }
.target { color: var(--el-color-primary); }
.comment blockquote {
  margin: 8px 0;
  padding: 6px 10px;
  background: var(--el-fill-color-light);
  border-left: 3px solid var(--el-border-color);
  font-size: 13px;
  color: var(--el-text-color-regular);
}
.comment-text {
  margin: 6px 0 10px;
  white-space: pre-wrap;
  font-size: 14px;
  line-height: 1.6;
  color: var(--el-text-color-regular);
}

.content-preview {
  margin: 0;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  font-family: Consolas, Monaco, "Courier New", monospace;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
