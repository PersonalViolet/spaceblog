<template>
  <div class="editor-v2-page">
    <!-- 顶部操作栏 -->
    <header class="editor-v2-header">
      <div class="header-left">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <span class="header-title">{{ isEditMode ? '编辑文章' : 'Markdown 编辑器' }}</span>
      </div>
      <div class="header-right">
        <el-button @click="handleSave(false)" :loading="saving">
          保存草稿
        </el-button>
        <el-tag v-if="hiddenByAdmin" type="warning">管理员已隐藏 · 仅自己可见</el-tag>
        <el-button v-else type="primary" @click="handleSave(true)" :loading="saving">
          发布
        </el-button>
      </div>
    </header>


    <!-- 编辑区域 -->
    <div class="editor-v2-body" v-loading="loadingArticle">
      <!-- 标题 -->
      <el-input
        v-model="articleTitle"
        placeholder="请输入文章标题"
        class="title-input"
        maxlength="255"
        show-word-limit
      />

      <!-- 标签 -->
      <div class="meta-row">
        <label class="meta-label">标签</label>
        <ArticleTagInput v-model="articleTags" :max-tags="10" :max-tag-length="64" />
      </div>

      <!-- 封面图 -->
      <div class="meta-row">
        <label class="meta-label">封面图</label>
        <div class="cover-upload">
          <div v-if="coverPreviewUrl" class="cover-preview">
            <img :src="coverPreviewUrl" alt="封面预览" />
            <el-button text type="danger" @click="removeCover">移除</el-button>
          </div>
          <el-upload
            v-else
            :auto-upload="false"
            :show-file-list="false"
            accept="image/*"
            :on-change="onCoverChange"
          >
            <el-button>选择封面图</el-button>
          </el-upload>
        </div>
      </div>

      <!-- 概要 -->
      <div class="meta-row">
        <label class="meta-label">概要</label>
        <el-input
          v-model="articleSummary"
          placeholder="文章概要（可选）"
          type="textarea"
          :rows="2"
          maxlength="500"
          show-word-limit
        />
      </div>

      <!-- 工具栏 -->
      <div v-if="editor" class="editor-toolbar">
        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            title="撤销"
            @click="editor.chain().focus().undo().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 7v6h6"/><path d="M21 17a9 9 0 0 0-9-9 9 9 0 0 0-6 2.3L3 13"/></svg>
          </button>
          <button
            class="toolbar-btn"
            title="重做"
            @click="editor.chain().focus().redo().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 7v6h-6"/><path d="M3 17a9 9 0 0 1 9-9 9 9 0 0 1 6 2.3L21 13"/></svg>
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('bold') }"
            title="加粗"
            @click="editor.chain().focus().toggleBold().run()"
          >
            <strong>B</strong>
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('italic') }"
            title="斜体"
            @click="editor.chain().focus().toggleItalic().run()"
          >
            <em>I</em>
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('strike') }"
            title="删除线"
            @click="editor.chain().focus().toggleStrike().run()"
          >
            <s>S</s>
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('underline') }"
            title="下划线"
            @click="editor.chain().focus().toggleUnderline().run()"
          >
            <u>U</u>
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('heading', { level: 1 }) }"
            title="一级标题"
            @click="editor.chain().focus().toggleHeading({ level: 1 }).run()"
          >
            H1
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('heading', { level: 2 }) }"
            title="二级标题"
            @click="editor.chain().focus().toggleHeading({ level: 2 }).run()"
          >
            H2
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('heading', { level: 3 }) }"
            title="三级标题"
            @click="editor.chain().focus().toggleHeading({ level: 3 }).run()"
          >
            H3
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('bulletList') }"
            title="无序列表"
            @click="editor.chain().focus().toggleBulletList().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor"><circle cx="6" cy="7" r="1.5"/><circle cx="6" cy="12" r="1.5"/><circle cx="6" cy="17" r="1.5"/><path d="M10 7h8M10 12h8M10 17h8" stroke="currentColor" stroke-width="1.5"/></svg>
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('orderedList') }"
            title="有序列表"
            @click="editor.chain().focus().toggleOrderedList().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><text x="4" y="12" font-size="11" fill="currentColor" stroke="none">1.</text><path d="M10 7h8M10 12h8M10 17h8"/></svg>
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('blockquote') }"
            title="引用"
            @click="editor.chain().focus().toggleBlockquote().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor"><path d="M6 17h3l2-4V7H5v6h3l-2 4zm8 0h3l2-4V7h-6v6h3l-2 4z"/></svg>
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('code') }"
            title="行内代码"
            @click="editor.chain().focus().toggleCode().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>
          </button>
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('codeBlock') }"
            title="代码块"
            @click="editor.chain().focus().toggleCodeBlock().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="3" width="20" height="14" rx="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            :class="{ active: editor.isActive('link') }"
            title="链接"
            @click="addLink"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71"/><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71"/></svg>
          </button>
          <button
            class="toolbar-btn"
            title="图片"
            @click="triggerImageUpload"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn"
            title="分隔线"
            @click="editor.chain().focus().setHorizontalRule().run()"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="4" y1="12" x2="20" y2="12"/></svg>
          </button>
        </div>

        <div class="toolbar-divider" />

        <div class="toolbar-group">
          <button
            class="toolbar-btn toolbar-btn--wide"
            title="导入 Markdown 文件"
            @click="triggerMdImport"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="12" y1="18" x2="12" y2="12"/><polyline points="9 15 12 12 15 15"/></svg>
            <span class="import-label">导入MD</span>
          </button>
        </div>
      </div>

      <!-- 原生 TipTap 编辑器内容 -->
      <div class="tiptap-wrapper">
        <editor-content :editor="editor" class="editor-content" />
      </div>
    </div>

    <!-- 隐藏的图片上传 input -->
    <input
      ref="imageInputRef"
      type="file"
      accept="image/*"
      hidden
      @change="handleImageFileSelect"
    />

    <!-- 隐藏的 Markdown 导入 input -->
    <input
      ref="mdImportRef"
      type="file"
      accept=".md,.markdown"
      hidden
      @change="handleMdImport"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, shallowRef, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { useEditor, EditorContent } from '@tiptap/vue-3'
import StarterKit from '@tiptap/starter-kit'
import Underline from '@tiptap/extension-underline'
import Link from '@tiptap/extension-link'
import Image from '@tiptap/extension-image'
import Placeholder from '@tiptap/extension-placeholder'
import TurndownService from 'turndown'
import MarkdownIt from 'markdown-it'

import { useUserStore } from '@/stores/user'
import { openLogin } from '@/utils/authModal'
import {
  uploadEditorImage,
  saveMarkdownArticle,
  updateMarkdownArticle,
  getMarkdownArticleDetail,
} from '@/api/article/articleEditorV2Api'
import ArticleTagInput from '@/components/ArticleTagInput.vue'
import type { ArticleMarkdownDraftDTO } from '@/api/article/articleEditorV2Api'
import type { Editor } from '@tiptap/vue-3'

// ==================== 路由 & 状态 ====================
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// ==================== 编辑模式 ====================
const editingArticleId = ref<number | null>(null)
const editingUserId = ref<number | null>(null)
const loadingArticle = ref(false)
const hiddenByAdmin = ref(false)
const isEditMode = computed(() => editingArticleId.value !== null)

// 从路由 query 中获取编辑参数
onMounted(() => {
  const articleIdParam = route.query.articleId
  const userIdParam = route.query.userId
  if (articleIdParam && userIdParam) {
    const articleId = Number(articleIdParam)
    const userId = Number(userIdParam)
    if (!isNaN(articleId) && !isNaN(userId)) {
      editingArticleId.value = articleId
      editingUserId.value = userId
      loadExistingArticle(userId, articleId)
    }
  }
})

// ==================== 图片上传 ref ====================
const imageInputRef = ref<HTMLInputElement | null>(null)
const mdImportRef = ref<HTMLInputElement | null>(null)

// Markdown → HTML 转换器（用于导入 .md 文件）
const mdParser = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
})

// ==================== 表单数据 ====================
const articleTitle = ref('')
const articleSummary = ref('')
const articleTags = ref<string[]>([])
const coverImage = ref<File | null>(null)
const coverPreviewUrl = ref<string>('')
const saving = ref(false)

// ==================== TipTap 编辑器 ====================

/** 上传图片并插入编辑器 */
async function uploadAndInsertImage(file: File) {
  try {
    const result = await uploadEditorImage(file)
    editor.value?.chain().focus().setImage({ src: result.url }).run()
  } catch {
    ElMessage.error('图片上传失败')
  }
}

/** 处理粘贴图片 */
function handleEditorPaste(_view: any, event: ClipboardEvent): boolean {
  const items = event.clipboardData?.items
  if (!items) return false
  for (const item of items) {
    if (item.type.startsWith('image/')) {
      const file = item.getAsFile()
      if (file) {
        uploadAndInsertImage(file)
        return true
      }
    }
  }
  return false
}

/** 处理拖放图片 */
function handleEditorDrop(_view: any, event: DragEvent): boolean {
  const files = event.dataTransfer?.files
  if (!files?.length) return false
  for (const file of files) {
    if (file.type.startsWith('image/')) {
      uploadAndInsertImage(file)
      return true
    }
  }
  return false
}

const editor = useEditor({
  extensions: [
    StarterKit.configure({
      heading: { levels: [1, 2, 3] },
    }),
    Underline,
    Link.configure({
      openOnClick: false,
      HTMLAttributes: { rel: 'noopener noreferrer', target: '_blank' },
    }),
    Image.configure({
      inline: true,
      allowBase64: false,
    }),
    Placeholder.configure({
      placeholder: '开始写作...',
    }),
  ],
  content: '',
  editorProps: {
    handlePaste: handleEditorPaste,
    handleDrop: handleEditorDrop,
    attributes: {
      class: 'prose-editor',
    },
  },
  onUpdate: () => {
    // 内容变更由 editor.getHTML() 在保存时获取
  },
})

// ==================== 工具栏操作 ====================

/** 触发图片上传 input */
function triggerImageUpload() {
  imageInputRef.value?.click()
}

/** 处理图片文件选择 */
function handleImageFileSelect(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (file) {
    uploadAndInsertImage(file)
  }
  input.value = ''
}

/** 触发 Markdown 文件导入 */
function triggerMdImport() {
  mdImportRef.value?.click()
}

/** 处理 Markdown 文件导入 */
function handleMdImport(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  const reader = new FileReader()
  reader.onload = (e) => {
    const mdText = e.target?.result as string
    if (!mdText) {
      ElMessage.warning('文件内容为空')
      return
    }

    // 尝试从第一个 # 标题提取文章标题
    const titleMatch = mdText.match(/^#\s+(.+)$/m)
    if (titleMatch?.[1] && !articleTitle.value.trim()) {
      articleTitle.value = titleMatch[1].trim()
    }

    // Markdown → HTML，然后设置编辑器内容
    const htmlContent = mdParser.render(mdText)
    editor.value?.commands.setContent(htmlContent)
    ElMessage.success('Markdown 文件已导入')
  }
  reader.onerror = () => {
    ElMessage.error('文件读取失败')
  }
  reader.readAsText(file)

  // 重置以便重新选择同一文件
  input.value = ''
}

/** 添加/编辑链接 */
function addLink() {
  if (!editor.value) return
  const previousUrl = editor.value.getAttributes('link').href as string | undefined
  const url = window.prompt(
    previousUrl ? '修改链接地址：' : '输入链接地址：',
    previousUrl || 'https://'
  )

  // 取消
  if (url === null) return

  // 清空链接
  if (url === '') {
    editor.value.chain().focus().unsetLink().run()
    return
  }

  // 设置链接 — 如果有选中文本直接设置，否则插入链接文本
  const { from, to } = editor.value.state.selection
  if (from === to) {
    // 没有选中文本，插入链接文本
    editor.value
      .chain()
      .focus()
      .insertContent(`<a href="${url}" target="_blank" rel="noopener noreferrer">${url}</a>`)
      .run()
  } else {
    editor.value.chain().focus().setLink({ href: url }).run()
  }
}

// ==================== Turndown（HTML → Markdown） ====================
const turndownService = new TurndownService({
  headingStyle: 'atx',
  bulletListMarker: '-',
  codeBlockStyle: 'fenced',
  emDelimiter: '*',
})

// ==================== 封面图处理 ====================
// eslint-disable-next-line @typescript-eslint/no-explicit-any
function onCoverChange(uploadFile: any) {
  const file = uploadFile.raw as File
  if (!file) return
  coverImage.value = file
  coverPreviewUrl.value = URL.createObjectURL(file)
}

function removeCover() {
  coverImage.value = null
  if (coverPreviewUrl.value) {
    URL.revokeObjectURL(coverPreviewUrl.value)
    coverPreviewUrl.value = ''
  }
}

// ==================== 加载已有文章（编辑模式） ====================
async function loadExistingArticle(userId: number, articleId: number) {
  loadingArticle.value = true
  try {
    const detail = await getMarkdownArticleDetail(userId, articleId)

    hiddenByAdmin.value = detail.article.isShow === 0
    articleTitle.value = detail.article.title || ''
    articleSummary.value = detail.article.summary || ''
    articleTags.value = detail.tagVOs?.map((t) => t.displayName) || []

    // 封面图：加载已有 URL 作为预览
    if (detail.article.coverAssetUrl) {
      coverPreviewUrl.value = detail.article.coverAssetUrl
    }

    // Markdown → HTML，然后设置编辑器内容
    if (detail.contentMd) {
      const htmlContent = mdParser.render(detail.contentMd)
      // 需要等编辑器初始化完成后再设置内容
      if (editor.value) {
        editor.value.commands.setContent(htmlContent)
      } else {
        // 编辑器尚未初始化，延迟设置
        const timer = setInterval(() => {
          if (editor.value) {
            editor.value.commands.setContent(htmlContent)
            clearInterval(timer)
          }
        }, 100)
      }
    }
  } catch (e: any) {
    console.error('加载文章失败', e)
    ElMessage.error(e?.message || '加载文章失败')
    editingArticleId.value = null
    editingUserId.value = null
  } finally {
    loadingArticle.value = false
  }
}

// ==================== 保存/发布 ====================
async function handleSave(isPublish: boolean) {
  // 登录检查
  if (!userStore.userInfo) {
    openLogin({ source: 'editor-access' })
    return
  }

  // 标题检查
  if (!articleTitle.value.trim()) {
    ElMessage.warning('请输入文章标题')
    return
  }

  // 获取编辑器 HTML 内容
  const htmlContent = editor.value?.getHTML()
  // 检查内容是否为空（空编辑器返回 '<p></p>' 或空字符串）
  if (!htmlContent || htmlContent === '<p></p>' || htmlContent === '<p dir="ltr"></p>') {
    ElMessage.warning('请输入文章内容')
    return
  }

  // HTML → Markdown
  const contentMd = turndownService.turndown(htmlContent)

  saving.value = true
  try {
    const dto: ArticleMarkdownDraftDTO = {
      title: articleTitle.value.trim(),
      contentMd,
      summary: articleSummary.value.trim() || undefined,
      isPublished: isPublish,
      tags: articleTags.value.length > 0 ? articleTags.value : undefined,
    }

    if (isEditMode.value && editingArticleId.value && editingUserId.value) {
      // 编辑模式：更新已有文章
      await updateMarkdownArticle(
        editingUserId.value,
        editingArticleId.value,
        dto,
        coverImage.value || undefined
      )
      ElMessage.success(isPublish ? '发布成功' : '草稿已保存')
    } else {
      // 新建模式：创建文章
      await saveMarkdownArticle(dto, coverImage.value || undefined)
      ElMessage.success(isPublish ? '发布成功' : '草稿已保存')
    }

    router.push('/Person')
  } catch (e: any) {
    console.error('保存失败', e)
    ElMessage.error(e?.message || '保存失败，请稍后再试')
  } finally {
    saving.value = false
  }
}

function goBack() {
  const htmlContent = editor.value?.getHTML()
  const hasContent = htmlContent && htmlContent !== '<p></p>' && htmlContent !== '<p dir="ltr"></p>'
  if (hasContent || articleTitle.value) {
    ElMessageBox.confirm('有未保存的内容，确定离开吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(() => {
      router.back()
    }).catch(() => {})
  } else {
    router.back()
  }
}

// ==================== 生命周期 ====================
onBeforeUnmount(() => {
  if (coverPreviewUrl.value) {
    URL.revokeObjectURL(coverPreviewUrl.value)
  }
  // TipTap useEditor 会自动销毁编辑器实例
})
</script>

<style scoped>
.editor-v2-page {
  /* 固定为视口高度（减去全局 64px 顶栏），使内部滚动容器高度受限，sticky 吸顶才生效 */
  height: calc(100vh - 64px);
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--el-fill-color-light);
}

.editor-v2-header {
  flex-shrink: 0;
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 56px;
  background: var(--el-bg-color);
  border-bottom: 1px solid var(--el-border-color-light);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.header-right {
  display: flex;
  gap: 12px;
}

.editor-v2-body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  max-width: 900px;
  margin: 0 auto;
  width: 100%;
  padding: 24px 20px 60px;
}

/* 标题输入 */
.title-input :deep(.el-input__inner) {
  font-size: 28px;
  font-weight: 700;
  border: none;
  padding: 0;
  height: auto;
  line-height: 1.4;
  box-shadow: none !important;
}

.title-input :deep(.el-input__wrapper) {
  padding: 0;
  box-shadow: none !important;
  background: transparent;
}

/* meta 行 */
.meta-row {
  display: flex;
  align-items: flex-start;
  margin-top: 16px;
  gap: 12px;
}

.meta-label {
  flex-shrink: 0;
  width: 56px;
  line-height: 32px;
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.meta-row > :not(.meta-label) {
  flex: 1;
}

.cover-upload {
  flex: 1;
}

.cover-preview {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cover-preview img {
  width: 120px;
  height: 80px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid var(--el-border-color-light);
}

/* ========== 工具栏（滚动到该位置时吸顶，始终显示在屏幕内） ========== */
.editor-toolbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 2px;
  padding: 10px 16px;
  margin-top: 24px;
  background: var(--el-fill-color-light);
  border-bottom: 1px solid var(--el-border-color-light);
  border-radius: 8px 8px 0 0;
}

/* 移除不再需要的 .toolbar-inner */
.editor-toolbar .toolbar-inner {
  display: contents;
}

/* ========== TipTap 编辑器 ========== */
.tiptap-wrapper {
  background: var(--el-bg-color);
  border-radius: 0 0 8px 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.toolbar-group {
  display: flex;
  align-items: center;
  gap: 2px;
}

.toolbar-divider {
  width: 1px;
  height: 20px;
  background: var(--el-border-color);
  margin: 0 6px;
}

.toolbar-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 4px;
  background: transparent;
  color: var(--el-text-color-regular);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.15s;
}

.toolbar-btn:hover {
  background: var(--el-fill-color);
  color: var(--el-text-color-primary);
}

.toolbar-btn.active {
  background: var(--el-color-primary-light-8);
  color: var(--el-color-primary);
}

.toolbar-btn--wide {
  width: auto;
  padding: 0 10px;
  gap: 4px;
}

.import-label {
  font-size: 12px;
  font-weight: 500;
}

.toolbar-btn strong,
.toolbar-btn em,
.toolbar-btn s,
.toolbar-btn u {
  font-size: 14px;
}

/* 编辑器内容区 */
.editor-content {
  padding: 16px 24px;
  min-height: 400px;
}

/* TipTap 编辑器内部样式 */
.editor-content :deep(.ProseMirror) {
  outline: none;
  min-height: 380px;
  font-size: 16px;
  line-height: 1.8;
  color: var(--el-text-color-primary);
  word-break: break-word;
}

.editor-content :deep(.ProseMirror p.is-editor-empty:first-child::before) {
  content: attr(data-placeholder);
  color: var(--el-text-color-secondary);
  pointer-events: none;
  float: inline-start;
  height: 0;
}

.editor-content :deep(.ProseMirror h1) {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.4;
  margin: 20px 0 10px;
}

.editor-content :deep(.ProseMirror h2) {
  font-size: 22px;
  font-weight: 600;
  line-height: 1.4;
  margin: 18px 0 8px;
}

.editor-content :deep(.ProseMirror h3) {
  font-size: 18px;
  font-weight: 600;
  line-height: 1.4;
  margin: 16px 0 6px;
}

.editor-content :deep(.ProseMirror p) {
  margin: 0 0 12px;
}

.editor-content :deep(.ProseMirror ul),
.editor-content :deep(.ProseMirror ol) {
  padding-left: 24px;
  margin: 0 0 12px;
}

.editor-content :deep(.ProseMirror li) {
  margin: 4px 0;
}

.editor-content :deep(.ProseMirror blockquote) {
  border-left: 4px solid #409eff;
  padding: 8px 16px;
  margin: 12px 0;
  background: var(--el-color-primary-light-9);
  border-radius: 0 4px 4px 0;
}

.editor-content :deep(.ProseMirror pre) {
  background: var(--el-fill-color-light);
  border-radius: 6px;
  padding: 16px;
  overflow-x: auto;
  margin: 12px 0;
}

.editor-content :deep(.ProseMirror code) {
  font-family: 'Menlo', 'Consolas', monospace;
  font-size: 14px;
}

.editor-content :deep(.ProseMirror p code) {
  background: var(--el-fill-color);
  padding: 2px 6px;
  border-radius: 3px;
  color: #e74c3c;
}

.editor-content :deep(.ProseMirror img) {
  max-width: 100%;
  border-radius: 6px;
  margin: 12px 0;
}

.editor-content :deep(.ProseMirror img.ProseMirror-selectednode) {
  outline: 2px solid #409eff;
}

.editor-content :deep(.ProseMirror hr) {
  border: none;
  border-top: 1px solid var(--el-border-color-light);
  margin: 20px 0;
}

.editor-content :deep(.ProseMirror a) {
  color: #409eff;
  text-decoration: underline;
  cursor: pointer;
}

/* 响应式 */
@media (max-width: 768px) {
  /* 移动端工具栏同样吸顶，横向滚动查看全部按钮 */
  .editor-toolbar {
    top: 0;
    margin-top: 16px;
    padding: 8px 10px;
    gap: 1px;
    overflow-x: auto;
    flex-wrap: nowrap;
  }

  .editor-toolbar .toolbar-divider {
    display: none;
  }

  .toolbar-group {
    flex-shrink: 0;
  }

  .editor-v2-body {
    padding: 16px 12px 40px;
  }

  .editor-v2-header {
    padding: 0 12px;
  }

  .editor-content {
    padding: 12px 16px;
  }
}
</style>

<style>
/* 修复 el-main 的 overflow:auto 与 padding 干扰编辑器内部滚动的问题 */
/* el-main 默认 overflow:auto + padding:20px，会让编辑器页面无法精确占满视口高度 */
main:has(.editor-v2-page) {
  overflow: hidden;
  padding: 0;
}
</style>
