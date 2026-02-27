<template>
  <view class="result-wrap">
    <!-- 加载中 -->
    <view v-if="isLoading">
      <view class="loading"><u-loading mode="flower" size="86"></u-loading> </view>
    </view>

    <!-- 数据加载完成后渲染 -->
    <template v-else>
      <!-- 舌诊结果页 -->
      <tongue-results-page
        v-if="source === 'tongue' && analysisResult"
        :result-data="analysisResult"
        @restart="restart" />

      <!-- 面诊结果页 -->
      <face-results-page
        v-else-if="source === 'face' && analysisResult"
        :result-data="analysisResult"
        @restart="restart" />

      <!-- 穴位识别结果页 -->
      <results-page
        v-else-if="source === 'acupoint' && analysisResult && analysisResult.picUrl"
        :photo-path="analysisResult.picUrl"
        :acupoint-list="analysisResult.acupointList"
        :link-to="analysisResult.linkTo"
        :show-restart="false" />
    </template>
  </view>
</template>

<script setup>
  import { ref } from 'vue'
  import { onLoad } from '@dcloudio/uni-app'
  import { useUserStore } from '@/store/user.js'
  import ResultsPage from '@/pages/zhen/ResultsPage.vue'
  import TongueResultsPage from '@/pages/zhen/TongueResultsPage.vue'
  import FaceResultsPage from '@/pages/zhen/FaceResultsPage.vue'
  import { getResult, getTongueResult, getFinalFaceResult } from '@/api/acupoint.js'

  // 状态
  const source = ref('')
  const isLoading = ref(true)
  const analysisResult = ref(null)

  // store
  const userStore = useUserStore()
  const userInfo = userStore.userInfo

  // 设置导航栏标题
  function setTitle() {
    uni.setNavigationBarTitle({
      title: uni.$t('acupoint.detail_title')
    })
  }

  // 获取详情
  async function getDetail(id) {
    isLoading.value = true
    try {
      let res = null
      switch (source.value) {
        case 'acupoint':
          res = await getResult(id)
          break
        case 'tongue':
          res = await getTongueResult(id)
          break
        case 'face':
          res = await getFinalFaceResult(id)
          break
        default:
          return
      }

      if (res && res.code === 200 && res.result) {
        if (source.value === 'acupoint') {
          const resultsData = res.result
          analysisResult.value = {
            picUrl: resultsData.pic_url,
            acupointList: resultsData.acupointList.map(point => ({
              ...point,
              xaxis: Number(point.x_axis),
              yaxis: Number(point.y_axis)
            })),
            linkTo: {
              shoppingMallAppId: resultsData.shoppingMallAppId,
              shoppingMallUrl: resultsData.shoppingMallUrl
            }
          }
        } else {
          analysisResult.value = {
            ...res.result,
            userInfo
          }
        }
      } else {
        analysisResult.value = null
      }
    } catch (error) {
      console.error('getDetail error:', error)

      analysisResult.value = null
    } finally {
      isLoading.value = false
    }
  }

  // 再试一次
  function restart() {
    uni.navigateBack()
  }

  // 页面 onLoad
  onLoad(options => {
    setTitle()
    if (!options.source || !options.id) {
      setTimeout(() => uni.navigateBack(), 1500)
      return
    }
    source.value = options.source
    getDetail(options.id)
  })
</script>

<style lang="scss" scoped>
  .result-wrap {
    width: 100%;
    min-height: 100vh;
    background-color: #f5f5f5;
    .loading {
      padding-top: 100px;
      text-align: center;
    }
  }
</style>
