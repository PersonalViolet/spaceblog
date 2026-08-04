import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js/lib/core'
import 'highlight.js/styles/github.css'

// ==================== 按需注册常用代码语言 ====================
// highlight.js 完整版会打包约 190 种语言，这里只注册博客常用的语言，
// 大幅减小打包体积（压缩后约可缩减 5~6 倍）。
// 注意：typescript 依赖 javascript、cpp 依赖 c、xml 是 html/php 的依赖，
// 所以依赖项要在列表中注册，且顺序在引用方之前。
import javascript from 'highlight.js/lib/languages/javascript'
import typescript from 'highlight.js/lib/languages/typescript'
import java from 'highlight.js/lib/languages/java'
import python from 'highlight.js/lib/languages/python'
import go from 'highlight.js/lib/languages/go'
import c from 'highlight.js/lib/languages/c'
import cpp from 'highlight.js/lib/languages/cpp'
import csharp from 'highlight.js/lib/languages/csharp'
import bash from 'highlight.js/lib/languages/bash'
import shell from 'highlight.js/lib/languages/shell'
import json from 'highlight.js/lib/languages/json'
import css from 'highlight.js/lib/languages/css'
import xml from 'highlight.js/lib/languages/xml'
import sql from 'highlight.js/lib/languages/sql'
import kotlin from 'highlight.js/lib/languages/kotlin'
import rust from 'highlight.js/lib/languages/rust'
import swift from 'highlight.js/lib/languages/swift'
import php from 'highlight.js/lib/languages/php'
import ruby from 'highlight.js/lib/languages/ruby'
import yaml from 'highlight.js/lib/languages/yaml'
import markdown from 'highlight.js/lib/languages/markdown'
import dockerfile from 'highlight.js/lib/languages/dockerfile'
import ini from 'highlight.js/lib/languages/ini'
import http from 'highlight.js/lib/languages/http'

const registeredLanguages: Array<[string, unknown]> = [
  ['javascript', javascript],
  ['typescript', typescript],
  ['java', java],
  ['python', python],
  ['go', go],
  ['c', c],
  ['cpp', cpp],
  ['csharp', csharp],
  ['bash', bash],
  ['shell', shell],
  ['json', json],
  ['css', css],
  ['xml', xml],
  ['html', xml], // html 语法与 xml 一致，直接复用
  ['sql', sql],
  ['kotlin', kotlin],
  ['rust', rust],
  ['swift', swift],
  ['php', php],
  ['ruby', ruby],
  ['yaml', yaml],
  ['markdown', markdown],
  ['dockerfile', dockerfile],
  ['ini', ini],
  ['http', http],
]

registeredLanguages.forEach(([name, lang]) => {
  try {
    hljs.registerLanguage(name, lang as Parameters<typeof hljs.registerLanguage>[1])
  } catch {
    // 单个语言注册失败不影响其余语言
  }
})

/**
 * 创建 Markdown 渲染器实例（markdown-it + highlight.js 按需注册语言）。
 * 该模块整体会被拆分为独立 chunk，通过动态 import 按需加载。
 */
export function createMarkdownRenderer(): MarkdownIt {
  return new MarkdownIt({
    html: true,
    linkify: true,
    typographer: true,
    highlight(str: string, lang: string) {
      if (lang && hljs.getLanguage(lang)) {
        try {
          return hljs.highlight(str, { language: lang }).value
        } catch {
          /* 高亮失败则回退为纯文本 */
        }
      }
      return ''
    },
  })
}
