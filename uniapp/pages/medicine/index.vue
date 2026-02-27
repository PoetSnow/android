<template>
  <view class="container">
    <!-- 第一部分：患者信息 -->
    <view class="section patient-info-section">
      <view class="section-header" @click="patientInfoCollapsed = !patientInfoCollapsed">
        <text class="section-title">{{ t('medical.consent_form') }}</text>
        <view class="header-actions">
          <button class="member-btn" @click.stop="gotoMemberSelect">{{ t('medical.choose_member') }}</button>
        </view>
      </view>

      <view v-show="!patientInfoCollapsed" class="section-content">
        <view class="info-form">
          <!-- 中文姓名 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.username') }}</view>
            <input v-model="memberForm.username" class="form-input" :placeholder="t('settings.username')" />
          </view>

          <!-- 手机号码 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.mobile') }}</view>
            <input v-model="memberForm.mobile" class="form-input" :placeholder="t('settings.enter_mobile')" />
          </view>

          <!-- 英文姓 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.last_name') }}</view>
            <input v-model="memberForm.last_name" class="form-input" :placeholder="t('settings.enter_last_name')" />
          </view>

          <!-- 英文名 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.first_name') }}</view>
            <input v-model="memberForm.first_name" class="form-input" :placeholder="t('settings.enter_first_name')" />
          </view>

          <!-- 出生日期 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.birthday') }}</view>
            <picker mode="date" :value="memberForm.date_of_birth" @change="onDateChange">
              <view class="form-picker" :class="{ 'placeholder-text': !memberForm.date_of_birth }">
                <text>{{ memberForm.date_of_birth || t('settings.select_birthday') }}</text>
                <text class="arrow"></text>
              </view>
            </picker>
          </view>

          <!-- 性别 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.gender') }}</view>
            <picker :range="genderOptions" :value="genderIndex" @change="onGenderChange">
              <view
                class="form-picker"
                :class="{ 'placeholder-text': !memberForm.gender && !genderOptions[genderIndex] }">
                <text>{{ getGenderText(memberForm.gender) }}</text>
                <text class="arrow"></text>
              </view>
            </picker>
          </view>

          <!-- 地址 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.address') }}</view>
            <textarea v-model="memberForm.address" class="form-textarea" :placeholder="t('settings.enter_address')" />
          </view>

          <!-- 医保机构 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.medical_insurance') }}</view>
            <input
              v-model="memberForm.medical_insurance"
              class="form-input"
              :placeholder="t('settings.enter_medical_insurance')" />
          </view>

          <!-- 职业 -->
          <view class="form-row">
            <view class="form-label">{{ t('settings.profession') }}</view>
            <input v-model="memberForm.profession" class="form-input" :placeholder="t('settings.enter_profession')" />
          </view>
        </view>
      </view>
    </view>

    <!-- 固定底部提交按钮 -->
    <view class="fixed-bottom-btn">
      <button class="fill-btn" @click="goToNextStep">{{ t('medical.next_step') }}</button>
    </view>
  </view>
</template>

<script>
  import { useI18n } from 'vue-i18n'
  import { useUserStore } from '@/store/user.js'

  export default {
    data() {
      return {
        patientInfoCollapsed: false, // 患者信息折叠状态
        memberInfo: {}, // 会员信息
        memberForm: {
          id: '',
          username: '',
          first_name: '',
          last_name: '',
          date_of_birth: '',
          gender: '',
          address: '',
          medical_insurance: '',
          profession: '',
          mobile: '',
          signature: '',
          signature_url: ''
        },
        saving: false
      }
    },
    setup() {
      const { t } = useI18n()
      const userStore = useUserStore()

      // 动态设置页面标题以支持国际化
      if (typeof uni !== 'undefined' && uni.setNavigationBarTitle) {
        uni.setNavigationBarTitle({
          title: t('medical.patient_info')
        })
      }
      return { t, userStore }
    },
    onReady() {
      // 进入页面时设置国际化标题
      if (typeof this.t === 'function') {
        uni.setNavigationBarTitle({
          title: this.t('medical.patient_info')
        })
      }
    },

    computed: {
      userStore() {
        return useUserStore()
      },
      userInfo() {
        return this.userStore.userInfo
      },
      genderOptions() {
        return [this.t('settings.male'), this.t('settings.female')]
      },
      genderIndex() {
        const gender = this.memberForm.gender
        if (gender === 1 || gender === 'male') {
          return 0
        } else if (gender === 0 || gender === 'female') {
          return 1
        } else {
          return 0 // 默认值
        }
      }
    },

    onShow() {
      // 设置页面标题
      if (typeof this.t === 'function') {
        uni.setNavigationBarTitle({
          title: this.t('medical.patient_info')
        })
      }

      // 监听会员选择事件
      uni.$once('memberSelected', member => {
        this.memberInfo = member
        this.initMemberForm()
      })

      // 会员选择兜底 - 从本地存储恢复数据
      const memberKey = 'helper_selected_member'
      const localMember = uni.getStorageSync(memberKey)
      if (localMember && typeof localMember === 'object') {
        this.memberInfo = localMember
        this.initMemberForm()
        uni.removeStorageSync(memberKey)
      }
    },

    methods: {
      // 获取性别文本
      getGenderText(gender) {
        if (gender === 1 || gender === 'male') {
          return this.t('settings.male')
        } else if (gender === 0 || gender === 'female') {
          return this.t('settings.female')
        } else {
          return this.t('settings.not_set')
        }
      },

      // 跳转到下一步 - 病史记录页面
      goToNextStep() {
        // 验证用户信息
        if (!this.memberForm.last_name || !this.memberForm.last_name.trim()) {
          uni.showToast({
            title: this.t('settings.enter_last_name'),
            icon: 'error'
          })
          return
        }

        if (!this.memberForm.first_name || !this.memberForm.first_name.trim()) {
          uni.showToast({
            title: this.t('settings.enter_first_name'),
            icon: 'error'
          })
          return
        }

        if (!this.memberForm.mobile || !this.memberForm.mobile.trim()) {
          uni.showToast({
            title: this.t('settings.enter_mobile'),
            icon: 'error'
          })
          return
        }

        // 保存患者信息到本地存储
        const patientInfo = {
          patient_id: this.memberInfo && this.memberInfo.id ? this.memberInfo.id : null,
          patient_info: {
            ...this.memberForm,
            signature_url: this.memberForm.signature_url || this.memberInfo.signature_url || ''
          }
        }

        // 将患者信息存储到本地，供下一步页面使用
        uni.setStorageSync('medical_patient_info', patientInfo)

        // 跳转到病史记录页面
        uni.navigateTo({
          url: '/pages/medicine/medical-history'
        })
      },

      // 跳转到会员选择页面
      gotoMemberSelect() {
        const storageKey = 'helper_selected_member'
        uni.removeStorageSync(storageKey)
        uni.navigateTo({
          url: '/pages/order/member-select',
          events: {
            memberSelected: member => {
              this.memberInfo = member
              this.initMemberForm()
              uni.removeStorageSync(storageKey)
            }
          }
        })
      },

      // 初始化用户表单
      initMemberForm() {
        if (this.memberInfo && this.memberInfo.id) {
          this.memberForm = {
            id: this.memberInfo.id || '',
            username: this.memberInfo.username || this.memberInfo.name || '',
            first_name: this.memberInfo.first_name || '',
            last_name: this.memberInfo.last_name || '',
            date_of_birth: this.memberInfo.date_of_birth || '',
            gender: this.memberInfo.gender || '',
            address: this.memberInfo.address || '',
            medical_insurance: this.memberInfo.medical_insurance || '',
            profession: this.memberInfo.profession || '',
            mobile: this.memberInfo.mobile || this.memberInfo.member || '',
            signature: this.memberInfo.signature || '',
            signature_url: this.memberInfo.signature_url || ''
          }
        }
      },

      // 日期选择处理
      onDateChange(e) {
        this.memberForm.date_of_birth = e.detail.value
      },

      // 性别选择处理
      onGenderChange(e) {
        this.memberForm.gender = e.detail.value === 0 ? 1 : 0
      }
    }
  }
</script>

<style scoped>
  .container {
    background: #f7f7f7; /* Lighter background for the whole page */
    min-height: 100vh;
    padding-bottom: 140rpx;
    overflow-x: hidden;
    box-sizing: border-box;
  }

  .section {
    background: #fff; /* White background for the section */
    margin: 24rpx;
    border-radius: 16rpx;
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05); /* Softer, more subtle shadow */
    padding: 24rpx;
    display: flex;
    flex-direction: column;
    gap: 16rpx;
    max-width: calc(100% - 48rpx);
    box-sizing: border-box;
    overflow: hidden;
  }

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;
    cursor: pointer;
    user-select: none;
    padding-bottom: 16rpx; /* Add padding to bottom */
    border-bottom: 1rpx solid #eee; /* Light separator */
  }

  .section-title {
    font-size: 34rpx; /* Slightly smaller title */
    font-weight: bold;
    color: #333; /* Darker title color */
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 16rpx;
  }

  .member-btn {
    background: #007aff;
    color: #fff; /* Blue text color */
    border-radius: 30rpx; /* More rounded */
    padding: 0 24rpx;
    height: 60rpx; /* Taller button */
    line-height: 60rpx;
    font-size: 26rpx; /* Slightly smaller font */
    border: none;
    font-weight: 500;
  }

  .collapse-arrow {
    color: #999; /* Softer arrow color */
    font-size: 28rpx; /* Slightly larger arrow */
    margin-left: 12rpx;
    transform: rotate(0deg); /* Default state for down arrow, will be toggled by JS */
    transition: transform 0.3s ease;
  }

  /* Adjust arrow direction based on collapsed state */
  .section-header .collapse-arrow {
    transform: rotate(180deg); /* Up arrow when collapsed */
  }
  .section-header .collapse-arrow:not([v-show]) {
    /* If v-show hides it, it's not collapsed, so down arrow */
    transform: rotate(0deg);
  }

  .section-content {
    margin-top: 0; /* Remove top margin as header has padding */
  }

  .info-form {
    margin-top: 0;
  }

  .form-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #f0f0f0; /* Lighter border */
    flex-direction: row;
    margin-bottom: 0; /* Remove bottom margin, let padding handle spacing */
  }

  .form-row:last-child {
    border-bottom: none; /* No border for the last item */
  }

  .form-label {
    font-size: 28rpx;
    color: #333; /* Darker label color */
    font-weight: normal; /* Normal weight */
    min-width: 180rpx; /* Wider label area */
    margin-right: 32rpx; /* Increased right margin */
    flex-shrink: 0;
  }

  .form-input {
    flex: 1;
    font-size: 28rpx;
    color: #333;
    padding: 12rpx 0; /* Remove horizontal padding, border handles it visually */
    border: none; /* Remove border */
    border-radius: 0; /* Remove border-radius */
    background: transparent; /* Transparent background */
    min-width: 0;
    height: 60rpx;
    box-sizing: border-box;
    text-align: right; /* Align text to the right */
    padding-right: 16rpx; /* Add some right padding for placeholder text */
  }

  .form-input::placeholder {
    color: #999; /* Placeholder color */
  }

  .form-input:focus {
    outline: none; /* Remove outline */
  }

  .form-picker {
    flex: 1;
    display: flex;
    justify-content: flex-end; /* Align picker text to the right */
    align-items: center;
    padding: 12rpx 0; /* Remove horizontal padding */
    border: none; /* Remove border */
    border-radius: 0;
    background: transparent; /* Transparent background */
    font-size: 28rpx;
    color: #333;
    min-width: 0;
    height: 60rpx;
    box-sizing: border-box;
    padding-right: 16rpx; /* Add some right padding */
  }

  /* Style for placeholder text in picker */
  .form-picker.placeholder-text text:first-child {
    color: #999;
  }

  .form-picker text:first-child {
    flex: 1; /* Allow text to take space */
    text-align: right; /* Align text to the right */
    /* color: #999;  Removed this, handled by .placeholder-text */
  }

  .form-picker .arrow {
    /* Changed to be a custom arrow icon for more control, as per image */
    width: 24rpx; /* Adjust size as needed */
    height: 24rpx;
    margin-left: 12rpx;
    background-image: url('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"%3E%3Cpath fill="%23999" d="M7 10l5 5l5-5z"/%3E%3C/svg%3E'); /* Down arrow SVG */
    background-repeat: no-repeat;
    background-position: center;
    background-size: contain;
  }

  .form-textarea {
    flex: 1;
    padding: 12rpx 16rpx;
    border: 1rpx solid #eee; /* Light border for textarea */
    border-radius: 8rpx;
    background: #f9f9f9; /* Slightly off-white background for textarea */
    font-size: 28rpx;
    color: #333;
    min-width: 0;
    min-height: 80rpx;
    max-height: 160rpx; /* Allow more height for textarea */
    resize: vertical;
    box-sizing: border-box;
    line-height: 1.5;
  }

  .form-textarea::placeholder {
    color: #999;
  }

  .form-textarea:focus {
    border-color: #2196f3; /* Blue focus border */
    outline: none;
  }

  .fixed-bottom-btn {
    position: fixed;
    left: 0;
    right: 0;
    bottom: 0;
    background: #fff;
    padding: 24rpx 32rpx; /* More padding */
    z-index: 100;
    box-shadow: 0 -4rpx 12rpx rgba(0, 0, 0, 0.05); /* Softer shadow */
  }

  .fill-btn {
    width: 100%;
    background: #007aff; /* Gradient blue */
    color: #fff;
    border-radius: 40rpx; /* More rounded button */
    font-size: 32rpx; /* Larger font */
    height: 90rpx; /* Taller button */
    line-height: 90rpx;
    display: block;
    box-shadow: 0 4rpx 12rpx rgba(0, 150, 255, 0.2); /* Shadow for button */
  }

  /* The signature/consent sections are hidden as they are not in the provided image */
  .consent-declaration-section,
  .signature-section {
    display: none;
  }
</style>
