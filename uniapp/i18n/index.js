/*
 * @Author: xiaobin
 * @Date: 2025-10-09 17:19:22
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-10-31 09:37:18
 * @FilePath: \app\i18n\index.js
 * @Description: 注释
 */
// src/i18n/index.js

import { createI18n } from 'vue-i18n'

import zhMessages from './locales/zh-Hans.json'
import enMessages from './locales/en.json'

// 获取用户上次选择的语言，如果没有则默认为中文
const defaultLocale = uni.getStorageSync('userLanguage') || 'en'
// 简单模板插值函数
function interpolateTemplate(template, params) {
  return template.replace(/\{(\d+)\}/g, function (_, index) {
    var i = parseInt(index, 10)
    return params[i] != null ? params[i] : ''
  })
}
const i18n = createI18n({
  legacy: false, // 使用 Composition API 模式，如果需要的话
  locale: defaultLocale, // 设置默认语言
  fallbackLocale: 'en', // 设置回退语言
  messages: {
    zh: zhMessages, // 中文语言包
    en: enMessages // 英文语言包
  }
})
// 保存原来的 t 函数
var originalT = i18n.global.t

// 扩展 t 函数
i18n.global.t = function (key, param1, param2) {
  var result = originalT(key, param1, param2)
  if (Array.isArray(param1)) {
    return interpolateTemplate(result, param1)
  }
  return result
}

// 定义一个 tabBar 文本键的数组，顺序必须和 pages.json 中完全一致
const tabBarKeys = ['tabBar.home', 'tabBar.my']
/**
 * 切换应用语言，并动态更新 TabBar
 * @param {string} lang - 目标语言 ('zh' 或 'en')
 */
export const changeLocale = lang => {
  // 1. 切换 i18n 实例的语言
  i18n.global.locale.value = lang

  // 2. 动态设置 TabBar 文本
  tabBarKeys.forEach((key, index) => {
    uni.setTabBarItem({
      index: index, // 第几个 item
      text: i18n.global.t(key) // 获取对应语言的文本
    })
  })

  // 4. 持久化用户的语言选择
  uni.setStorageSync('userLanguage', lang)
}

export default i18n
