import CryptoJS from 'crypto-js'

// 设备指纹在 localStorage 中的键名
const DEVICE_ID_KEY = 'deviceId'

/**
 * 生成并获取当前设备的稳定指纹
 *
 * 指纹由浏览器环境特征（UA、语言、平台、屏幕、时区）+ 随机盐哈希而成，
 * 存储于 localStorage，跨会话保持不变；清空浏览器数据后重新生成。
 * 该指纹随每次请求通过 X-Device-Id Header 发送，用于服务端校验 JWT 令牌是否绑定当前设备。
 */
export function getDeviceId(): string {
  let deviceId = localStorage.getItem(DEVICE_ID_KEY)
  if (!deviceId) {
    deviceId = generateDeviceId()
    localStorage.setItem(DEVICE_ID_KEY, deviceId)
  }
  return deviceId
}

/**
 * 基于浏览器环境特征生成设备指纹（SHA256 哈希）
 * 环境特征稳定则指纹稳定；随机盐保证不同设备即使特征相似也不会碰撞
 */
function generateDeviceId(): string {
  const raw = [
    navigator.userAgent,
    navigator.language,
    navigator.platform,
    screen.width,
    screen.height,
    screen.colorDepth,
    new Date().getTimezoneOffset(),
    Math.random().toString(36).substring(2)
  ].join('|')
  return CryptoJS.SHA256(raw).toString()
}
