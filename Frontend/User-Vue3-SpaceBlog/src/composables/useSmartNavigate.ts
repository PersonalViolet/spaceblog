import { useRouter } from 'vue-router'
import type { RouteLocationRaw } from 'vue-router'

/**
 * 智能导航 composable：根据鼠标事件决定导航方式
 * - 普通鼠标左键单击 → SPA 内 router.push 跳转
 * - Ctrl/Cmd + 单击 或 鼠标中键 → 新标签页 window.open 打开
 */
export function useSmartNavigate() {
  const router = useRouter()

  /**
   * @param to 路由目标
   * @param event 可选的鼠标事件，用于判断是否需要在新标签页打开
   */
  function navigate(to: RouteLocationRaw, event?: MouseEvent): void {
    const isNewTab =
      event &&
      (event.ctrlKey || event.metaKey || event.button === 1)

    if (isNewTab) {
      const resolved = router.resolve(to)
      window.open(resolved.href, '_blank', 'noopener')
    } else {
      router.push(to)
    }
  }

  return { navigate }
}
