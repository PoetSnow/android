<template>
  <view class="signature">
    <canvas
      class="mycanvas"
      canvas-id="mycanvas"
      @touchstart="touchstart"
      @touchmove="touchmove"
      @touchend="touchend"></canvas>
    <view class="footer">
      <view class="right" @click="clear">{{ t('order_sign.clear') }}</view>
      <view class="left" @click="signDone">{{ t('order_sign.done') }}</view>
    </view>
  </view>
</template>

<script setup>
  import { ref, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'

  const { t } = useI18n()

  // 状态
  const ctx = ref(null)
  const points = ref([])
  const signImage = ref('')

  // 初始化 canvas
  const createCanvas = () => {
    ctx.value = uni.createCanvasContext('mycanvas')
    ctx.value.lineWidth = 4
    ctx.value.lineCap = 'round'
    ctx.value.lineJoin = 'round'
  }

  // 手势开始
  const touchstart = e => {
    if (document?.body) document.body.style.overflow = 'hidden'
    const startX = e.changedTouches[0].x
    const startY = e.changedTouches[0].y
    points.value.push({ X: startX, Y: startY })
    ctx.value.beginPath()
  }

  // 手势移动
  const touchmove = e => {
    const moveX = e.changedTouches[0].x
    const moveY = e.changedTouches[0].y
    points.value.push({ X: moveX, Y: moveY })
    if (points.value.length >= 2) draw()
  }

  // 手势结束
  const touchend = () => {
    if (document?.body) document.body.style.overflow = ''
    points.value = []
    finish()
  }

  // 绘制
  const draw = () => {
    const point1 = points.value[0]
    const point2 = points.value[1]
    points.value.shift()
    ctx.value.moveTo(point1.X, point1.Y)
    ctx.value.lineTo(point2.X, point2.Y)
    ctx.value.stroke()
    ctx.value.draw(true)
  }

  // 清空
  const clear = () => {
    uni.getSystemInfo({
      success(res) {
        const canvasw = res.windowWidth
        const canvash = res.windowHeight
        ctx.value.clearRect(0, 0, canvasw, canvash)
        ctx.value.draw(true)
        finish()
      }
    })
  }

  // 获取临时图片
  const finish = () => {
    uni.canvasToTempFilePath({
      canvasId: 'mycanvas',
      success(res) {
        let path = res.tempFilePath

        // #ifdef H5
        // H5 已经是 base64
        signImage.value = path
        // #endif

        // #ifdef APP-PLUS
        // App 返回本地路径 -> 转 base64
        plus.io.resolveLocalFileSystemURL(path, entry => {
          entry.file(file => {
            const reader = new plus.io.FileReader()
            reader.onloadend = e => {
              signImage.value = e.target.result // base64
              // console.log('App 转 base64 成功', signImage.value.slice(0, 50) + '...')
            }
            reader.readAsDataURL(file)
          })
        })
        // #endif
      },
      fail(err) {
        console.error('生成签名失败:', err)
      }
    })
  }

  // 完成签名
  const signDone = () => {
    uni.canvasToTempFilePath({
      canvasId: 'mycanvas',
      success(res) {
        const pages = getCurrentPages()
        const currentPage = pages[pages.length - 1]
        const eventChannel = currentPage.getOpenerEventChannel()
        if (eventChannel) {
          eventChannel.emit('signImage', signImage.value)
        }
        uni.navigateBack()
      }
    })
  }

  // 生命周期
  onMounted(() => {
    createCanvas()
  })
</script>

<style scoped>
  .signature {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    z-index: 999;
    display: flex;
    flex-direction: column;
  }
  .signature,
  .mycanvas {
    touch-action: none; /* 禁止手势触发页面滚动/缩放 */
    -webkit-user-select: none; /* 禁止文字被选中 */
    -webkit-touch-callout: none; /* 禁止长按菜单 */
  }
  /* 签名区域占满除了按钮的空间 */
  .mycanvas {
    flex: 1;
    width: 100%;
    background-color: #ececec;
  }
  .footer {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: 60px;
    display: flex;
    justify-content: space-around;
    align-items: center;
    background: #fff;
    border-top: 1px solid #ddd;
  }
  .left,
  .right {
    line-height: 40px;
    height: 40px;
    width: 100px;
    text-align: center;
    font-weight: bold;
    color: white;
    background: #007aff;
    border-radius: 8px;
    opacity: 0.85;
  }
</style>
