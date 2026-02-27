<template>
  <view>
    <lsj-upload debug ref="lsjUploadRef"></lsj-upload>

    <view style="padding: 60rpx 30rpx">
      <view style="color: orangered">
        <view style="font-weight: 600">lsj-upload3.0版</view>API式调用选择器，支持pdf、doc、zip...等所有类型文件
      </view>
      <view>API</view>
      <view>chooseFile: 选择文件</view>
      <view>upload: 上传文件</view>
      <view>abort: 终止上传</view>
      <view>getTempFilePath: 获取文件临时路径</view>
      <view>getBase: 获取文件base64</view>
      <view>getArrayBuffer: 获取文件ArrayBuffer</view>
      <view>openDocument: 打开文件</view>
      <view>deleted: 删除文件</view>
      <view>clear: 清空文件</view>
    </view>

    <view style="padding: 8rpx 60rpx">
      <button @click="onClick">chooseFile (选择文件)</button>
    </view>

    <view style="margin-top: 60rpx; padding: 24rpx">
      <view>已选文件返回files数组，自己写样式</view>

      <view v-for="(item, index) in files" :key="index">
        <text>文件名：{{ item.name }}</text>
        <text style="margin-left: 10rpx">大小：{{ item.size }}</text>
        <text style="margin-left: 10rpx">状态：{{ item.status }}</text>
        <text style="margin-left: 10rpx">进度：{{ item.progress }}</text>
        <text v-if="item.responseText" style="margin-left: 10rpx">服务端数据：{{ item.responseText }}</text>
        <view class="flex">
          <text class="flex-item" @click="uploadHandle(item)">上传文件</text>
          <text class="flex-item" @click="onAbort(item)">终止上传</text>
          <text class="flex-item" @click="getBase(item)">获取Base64</text>
          <text class="flex-item" @click="getArrayBuffer(item)">获取ArrayBuffer</text>
          <text class="flex-item" @click="getTempFilePath(item)">获取临时路径</text>
          <text class="flex-item" @click="openDocument(item)">打开文件</text>
          <text class="flex-item" @click="del(index)">删除文件</text>
        </view>
      </view>
    </view>

    <view style="padding: 60rpx 30rpx">
      <div style="color: blue" @click="clear">clear (清空所有文件)</div>
    </view>
  </view>
</template>

<script>
  import { uploadInfo } from '@/api/common.js'
  export default {
    data() {
      return {
        title: 'Hello',
        files: [],
        base64: '',
        tempFilePath: ''
      }
    },
    onLoad() {},
    methods: {
      // 选择文件
      onClick() {
        this.$refs.lsjUploadRef.chooseFile({
          count: 3, // 文件可选个数
          size: 10, // 文件大小上限兆（M）
          success: files => {
            this.files = this.files.concat(files)
            console.log('files', this.files)
            // 这个file不是文件流，是插件内需要的file对象，调用插件的其他方法时需传入这个
            this.files.forEach(file => {
              // 将等待上传和上传失败的文件提交上传到服务器
              if (file.status === 'waiting' || file.status === 'fail') {
                this.uploadHandle(file)
              }
            })
          },
          fail: err => {
            console.log('选择文件失败')
          }
        })
      },
      // 上传到服务器
      async uploadHandle(file) {
        // 组件内置的upload在iOS端需要接口允许跨域
        // 若接口不支持跨域，可改成调用this.getTempFilePath
        console.log('拿到； ', file)
        const res = await uploadInfo(file)
        this.$refs.lsjUploadRef.upload({
          url: 'https://h5ehos.sznxai.com/api/v1/hospital/upload', // 更换成你自己接口地址
          file,
          name: 'file',
          method: 'post',
          header: {
            Authorization: ''
          },
          formData: {},
          onprogress: e => {
            file.status = e.status
            file.progress = e.progress
            console.log('上传中：', e.progress)
          },
          success: e => {
            file.status = 'success'
            console.log('上传成功', e)
          },
          fail: e => {
            file.status = 'fail'
            file.progress = 0
            console.log('上传失败', e)
          }
        })
      },
      // 获取文件TempFilePath
      getTempFilePath(file) {
        this.$refs.lsjUploadRef.getTempFilePath({
          file,
          success: async e => {
            console.log(e.result)
            // 图片回显示例
            // #ifdef H5
            // h5端
            // 如果希望回显图片可以用URL.createObjectURL获取blob地址后再image标签src
            this.tempFilePath = URL.createObjectURL(e.result)
            // #endif
            // 其他端不需要URL.createObjectURL
            // #ifndef H5
            this.tempFilePath = e.result
            // #endif

            // 临时路径用于uni.uploadFile上传的示例
            const res = await uploadInfo(file)
          }
        })
      },
      // 获取文件base64
      getBase(file) {
        this.$refs.lsjUploadRef.getBase({
          file,
          success: e => {
            console.log('getBase', e)
            // #ifndef MP
            this.base64 = e.result
            // #endif
            // #ifdef MP
            this.base64 = 'data:image/png;base64,' + e.result
            // #endif
          }
        })
      },
      // 获取文件ArrayBuffer
      getArrayBuffer(file) {
        this.$refs.lsjUploadRef.getArrayBuffer({
          file,
          success: e => {
            console.log('getArrayBuffer', e)
          }
        })
      },
      // 打开文件
      openDocument(file) {
        this.$refs.lsjUploadRef.openDocument({
          file,
          success: e => {
            console.log('打开文件成功')
          }
        })
      },
      // 终止上传文件
      onAbort(file) {
        if (file.status === 'onprogress') {
          this.$refs.lsjUploadRef.abort(file)
          file.progress = 0
          console.log('已终止上传：', file.name)
        }
      },
      // 删除指定文件
      del(index) {
        this.$refs.lsjUploadRef.deleted(this.files[index])
        this.files.splice(index, 1)
      },
      // 清空所有文件
      clear() {
        this.$refs.lsjUploadRef.clear()
        this.files = []
      }
    }
  }
</script>
<style scoped>
  .flex {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }
  .flex-item {
    flex: 0 0 calc(33.333% - 10px);
    box-sizing: border-box;
    border: 1px solid blue;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 2em;
  }
</style>
