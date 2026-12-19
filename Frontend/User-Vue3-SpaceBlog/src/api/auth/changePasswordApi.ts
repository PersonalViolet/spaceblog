import CryptoJS from 'crypto-js'
import request from '@/utils/request'
import { ApiPrefixConstant, VersionConstant } from '@/api/Constant'

export function changePassword(oldPassword: string, newPassword: string) {
  return request({
    url: ApiPrefixConstant.AUTH + VersionConstant.V1 + '/password',
    method: 'put',
    data: {
      oldPassword: CryptoJS.SHA256(oldPassword).toString(),
      newPassword: CryptoJS.SHA256(newPassword).toString()
    }
  })
}
