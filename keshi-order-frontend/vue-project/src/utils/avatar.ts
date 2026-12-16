/** 预设头像已下线，历史数据里的 preset 地址统一按“未设置头像”处理 */
export function resolveAvatarUrl(value?: string | null): string | undefined {
  if (!value || value.includes('/preset-')) {
    return undefined
  }
  return value
}
