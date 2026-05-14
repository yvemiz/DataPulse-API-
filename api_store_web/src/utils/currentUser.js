import { getUserProfile } from '@/http/data/usercenter'

export const ensureCurrentUserId = async (userStore) => {
  if (userStore?.userId) return String(userStore.userId)
  if (!userStore?.token) return ''

  try {
    const res = await getUserProfile()
    if (res && res.code === 200 && res.data) {
      userStore.syncIdentity?.(res.data)
      return String(res.data.userId || '')
    }
  } catch (error) {
    console.error('获取当前用户身份失败:', error)
  }

  return String(userStore?.userId || '')
}
