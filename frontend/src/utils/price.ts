/**
 * 价格格式化工具函数
 */

/**
 * 清理价格中的货币符号和其他非数字字符
 * 支持处理：¥、￥、$、€、£、日元、美元、欧元、英镑 等
 * @param price 价格（可能是字符串或数字）
 * @returns 清理后的数字
 */
export function cleanPrice(price: string | number | null | undefined): number {
  if (price === null || price === undefined) {
    return 0
  }

  // 如果已经是数字，直接返回
  if (typeof price === 'number') {
    return price
  }

  // 如果是字符串，清理货币符号
  if (typeof price === 'string') {
    // 移除所有货币符号和非数字字符（保留小数点）
    const cleaned = price
      .replace(/[¥￥$€£円円¥]|日元|美元|欧元|英镑|元|块/g, '')
      .trim()
    
    // 转换为数字
    const num = parseFloat(cleaned)
    return isNaN(num) ? 0 : num
  }

  return 0
}

/**
 * 格式化价格为显示格式（带¥符号）
 * @param price 价格（可能是字符串或数字）
 * @returns 格式化后的价格字符串
 */
export function formatPrice(price: string | number | null | undefined): string {
  const clean = cleanPrice(price)
  return `¥${clean.toFixed(2)}`
}

/**
 * 格式化原价（划线价）
 * @param price 价格
 * @returns 格式化后的原价，如果价格为0则返回 '-'
 */
export function formatOriginalPrice(price: string | number | null | undefined): string {
  const clean = cleanPrice(price)
  if (clean === 0) {
    return '-'
  }
  return `¥${clean.toFixed(2)}`
}
