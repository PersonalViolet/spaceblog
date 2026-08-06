import { defineStore } from 'pinia'

export interface TocItem {
  id: string
  text: string
  level: number
}

/**
 * 文章目录全局状态
 *
 * 文章详情页（ArticleDetailV2）在生成目录后写入 tocList，
 * Header 在移动端读取并渲染目录入口，实现"滚动到任意位置都能快速跳转"。
 */
export const useArticleTocStore = defineStore('articleToc', {
  state: () => ({
    tocList: [] as TocItem[],
    activeIndex: 0,
  }),
  actions: {
    setToc(list: TocItem[]) {
      this.tocList = list
      this.activeIndex = 0
    },
    setActive(index: number) {
      this.activeIndex = index
    },
    clear() {
      this.tocList = []
      this.activeIndex = 0
    },
  },
})
