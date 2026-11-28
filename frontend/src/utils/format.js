const inr = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 })
export const money = (n) => inr.format(Number(n) || 0)
export const dateTime = (s) =>
  s ? new Date(s).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' }) : ''
export const FREE_SHIPPING_AT = 499
export const SHIPPING_FEE = 40
export const CATEGORY_EMOJI = {
  Electronics: '💻',
  Fashion: '👕',
  'Home & Kitchen': '🏠',
  Beauty: '💄',
  Books: '📚',
  Groceries: '🥑',
  Sports: '⚽',
  Toys: '🧸',
}
export const emojiFor = (category = '') => {
  const c = category.toLowerCase()
  const hit = Object.keys(CATEGORY_EMOJI).find((k) => c.includes(k.toLowerCase().split(' ')[0]))
  return hit ? CATEGORY_EMOJI[hit] : '🛍️'
}
