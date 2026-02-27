<!--
 * @Author: xiaobin
 * @Date: 2025-10-09 17:19:35
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-10-11 15:15:04
 * @FilePath: \app\App.vue
 * @Description: 注释
-->

<script setup>
  import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
  import { changeLocale } from '@/i18n/index.js'
  import { checkUpdate } from '@/api/common.js'
  import { useConfigStore } from '@/store/config.js'

  // App 启动
  onLaunch(() => {
    const currentLanguage = uni.getStorageSync('userLanguage')
    if (currentLanguage) {
      console.log(`App Launch: Setting initial locale to ${currentLanguage}`)
      changeLocale(currentLanguage)
    }
    
    // 在应用启动时加载全局配置
    const configStore = useConfigStore()
    configStore.loadConfig()
    
    versionCheck()
    console.log('App Launch')
  })

  // App 显示
  onShow(() => {
    console.log('App Show')
  })

  // App 隐藏
  onHide(() => {
    console.log('App Hide')
  })

  async function versionCheck() {
    const systemInfo = uni.getSystemInfoSync()

    var res = await checkUpdate(
      {
        app_type: systemInfo.platform,
        version_name: plus.runtime.version
      },
      false
    )
    if (res.result && !res.result.update) {
      return uni.showToast({
        title: t('common.last_version'),
        icon: 'none',
        duration: 2000
      })
    }

    // 1. 准备好你的更新信息对象
    const updateInfo = {
      version: res.result.version_name,
      content: res.result.changelog,
      isForce: !res.result.force,
      downloadUrl: res.result.download_url
    }

    // 3. 将整个对象转为 JSON 字符串
    const updateInfoString = JSON.stringify(updateInfo)

    // 4. 使用 Base64 对 JSON 字符串进行编码，确保URL安全
    const encodedInfo = btoa(encodeURIComponent(updateInfoString))

    // 5. 跳转并携带编码后的参数
    setTimeout(() => {
      uni.navigateTo({
        url: `/pages/common/u-full-screen?info=${encodedInfo}`
      })
    }, 0)
  }
</script>

<style lang="scss">
  @import './uni_modules/vk-uview-ui/index.scss';

  page {
    background-color: #f5f5f5;
  }
</style>
