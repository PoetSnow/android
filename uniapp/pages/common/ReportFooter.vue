<template>
  <view class="info-footer">
    <view class="footer-content">
      <text class="disclaimer">{{ t('report.footer_disclaimer_new') }}
        <text class="source-link" @tap="goToDataSource">
          {{ t('report.footer_data_source') }}
        </text>
      </text>

    </view>
  </view>
</template>

<script setup>
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

// 跳转到数据来源说明页
const goToDataSource = () => {
  uni.navigateTo({
    url: '/pages/extra/data-source'
  })
}
</script>

<style scoped lang="scss">
.info-footer {
  margin-top: 40rpx;
  padding: 30rpx 20rpx;
  color: #666;
  font-size: 28rpx;
  line-height: 1.6;
}

.footer-content {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  flex-wrap: wrap;
  gap: 10rpx;
}

.disclaimer {
  font-size: 24rpx;
  font-weight: normal;
  color: #333;
  line-height: 1.8;
}

.separator {
  font-size: 24rpx;
  color: #999;
  margin: 0 10rpx;
}

.source-link {
  font-size: 24rpx;
  color: #1296db;
  cursor: pointer;
  text-decoration: underline;
  transition: color 0.3s ease;

  &:active {
    color: #0d7bb8;
  }
}
</style>
