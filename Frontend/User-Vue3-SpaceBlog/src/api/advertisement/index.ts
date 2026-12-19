import request from '@/utils/request'
import { ApiPrefixConstant, VersionConstant } from '@/api/Constant'

/** 广告 VO */
export interface AdvertisementVO {
  id: number
  sortOrder: number
  title: string
  content: string
  imageUrl: string
  location: string
  linkUrl: string
  linkText: string
}

/**
 * 获取启用的广告列表
 * @param location 广告位置（可选，不传则查询所有位置）
 * @returns 广告列表
 */
export function getAdvertisementList(location?: string): Promise<AdvertisementVO[]> {
  const params = new URLSearchParams()
  if (location) {
    params.append('location', location)
  }
  const queryString = params.toString()
  const url = queryString
    ? `${ApiPrefixConstant.ADVERTISEMENT}${VersionConstant.V1}/list?${queryString}`
    : `${ApiPrefixConstant.ADVERTISEMENT}${VersionConstant.V1}/list`

  return request({
    url,
    method: 'get'
  })
}
