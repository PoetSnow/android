<!--
 * @Author: xiaobin
 * @Date: 2025-09-23 11:03:23
 * @LastEditors: xiaobin
 * @LastEditTime: 2025-10-10 14:10:39
 * @FilePath: \app\pages\common\u-full-screen.vue
 * @Description: 注释
-->
<template>
  <u-modal
    v-model="show"
    :show-cancel-button="!isForce"
    :confirm-text="confirmText"
    :cancel-text="cancelText"
    :title="title"
    :mask-close-able="false"
    @cancel="cancel"
    @confirm="confirm"
  >
    <view class="u-update-content">
      <rich-text :nodes="content"></rich-text>
    </view>
  </u-modal>
</template>

<script setup>
import { ref } from "vue";
import { onLoad, onBackPress } from "@dcloudio/uni-app";
import { useI18n } from "vue-i18n";
const { t } = useI18n();
// 1. 使用 ref 定义响应式状态 (替代 data)
const show = ref(true);
const title = ref("");
const content = ref("");
const confirmText = ref(t("common.update"));
const cancelText = ref(t("common.later"));
const isForce = ref(false);
const downloadUrl = ref("");

// 3. 使用 onLoad 生命周期钩子 (替代 onLoad 方法)
onLoad((options) => {
  if (options && options.info) {
    try {
      const decodedString = decodeURIComponent(atob(options.info));
      const info = JSON.parse(decodedString);

      // 更新 ref 的值
      isForce.value = false; //先写死不强制 ios那边好像不能强制升级
      title.value = t("common.new_version", [info.version]);
      content.value = info.content || "";
      // --- 核心修改部分 ---
      // 1. 获取当前设备平台
      const platform = uni.getSystemInfoSync().platform;

      // 2. 根据平台设置对应的下载链接
      if (platform === "android") {
        // 假设后端返回的字段是 downloadUrl
        downloadUrl.value = info.android_download_url || "";
      } else if (platform === "ios") {
        // 假设后端返回的字段是 ios_url
        downloadUrl.value = info.ios_download_url || "";
      }
      if (isForce.value) {
        confirmText.value = t("common.update");
      }
    } catch (e) {
      content.value = "";
    }
  } else {
  }
});

// 4. 将 methods 中的方法直接定义为函数
const closeModal = () => {
  uni.navigateBack();
};

const cancel = () => {
  if (isForce.value) {
    return;
  }
  closeModal();
};

const confirm = () => {
  if (downloadUrl.value) {
    // plus.runtime.openURL 会调用系统浏览器或对应的应用商店打开链接

    plus.runtime.openURL(downloadUrl.value, (err) => {
      console.error("打开URL失败:", err);
    });
  }

  if (!isForce.value) {
    closeModal();
  }
};
</script>

<style scoped lang="scss">
/* 样式保持不变 */
.u-update-content {
  font-size: 26rpx;
  color: $u-content-color;
  line-height: 1.7;
  padding: 30rpx;
}
</style>
