/** 壁纸小文案池（用户未填写时随机） */
export const WALLPAPER_MOTTO_POOL = [
  '时间会替你回答',
  '把答案交给明天',
  '慢慢来，比较快',
  '写给未来的温柔',
  '此刻的心情，值得被记住',
  '再见面时，愿你更好',
  '日子很长，信很短',
  '与自己和解的路上',
  '把期待放进时间里',
  '愿你不负这段等待',
]

export function pickRandomMotto() {
  const i = Math.floor(Math.random() * WALLPAPER_MOTTO_POOL.length)
  return WALLPAPER_MOTTO_POOL[i]
}
