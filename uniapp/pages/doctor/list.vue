<template>
  <view class="container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input">
        <input 
          v-model="searchKeyword" 
          :placeholder="t('doctor.list.search_placeholder')" 
          class="search-field"
          @input="handleSearch"
        />
      </view>
    </view>

    <!-- 筛选条件 -->
    <view class="filter-bar">
      <view 
        class="filter-item" 
        :class="{ active: selectedDept === dept.key }" 
        v-for="dept in departments" 
        :key="dept.key"
        @tap="selectDept(dept.key)"
      >
        {{ dept.key === '' ? t(dept.label) : dept.label }}
      </view>
    </view>

    <!-- 医生列表 -->
    <view class="doctor-list">
      <view 
        class="doctor-item" 
        v-for="(doctor, index) in filteredDoctors" 
        :key="doctor.id" 
        @tap="goToDoctorDetail(doctor)"
      >
        <view class="doctor-avatar-container">
          <image :src="doctor.avatar" class="doctor-avatar"></image>
        </view>
        <view class="doctor-info">
          <view class="doctor-name-row">
            <text class="doctor-name">{{ doctor.name }}</text>
            <text class="doctor-title">{{ doctor.title }}</text>
          </view>
          <view class="doctor-dept">{{ doctor.department }}</view>
          <view class="doctor-specialty">{{ t('index.introduction') }}：{{ doctor.specialty }}</view>
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <view class="empty-state" v-if="filteredDoctors.length === 0">
      <text class="empty-text">{{ t('doctor.list.no_doctors') }}</text>
    </view>
  </view>
</template>

<script>
import { useI18n } from 'vue-i18n'
import { getDoctorList, getDoctorTypeList } from '@/api/user'

export default {
  setup() {
    const { t, locale } = useI18n()
    return { t, locale }
  },
  data() {
    return {
      searchKeyword: '',
      selectedDept: '',
      selectedDeptId: '', // 存储选中的医生类型ID
      doctorList: [],
      loading: false,
      departments: [
        { key: '', label: 'doctor.list.filter_all' }
      ]
    }
  },
  computed: {
    filteredDoctors() {
      // 直接返回医生列表，不再进行本地筛选
      return this.doctorList
    }
  },
  methods: {
    selectDept(dept) {
      this.selectedDept = dept
      // 找到对应的医生类型ID
      const selectedDeptData = this.departments.find(item => item.key === dept)
      this.selectedDeptId = selectedDeptData ? selectedDeptData.id : ''
      // 重新加载医生列表
      this.loadDoctorList()
    },
    handleSearch() {
      // 重新加载医生列表，传递搜索关键词
      this.loadDoctorList()
    },
    goToDoctorDetail(doctor) {
      uni.navigateTo({
        url: `/pages/doctor/detail?id=${doctor.id}`
      })
    },
    // 加载医生类型列表
    async loadDoctorTypes() {
      try {
        const res = await getDoctorTypeList()
        
        if (res.code === 200 && res.result && Array.isArray(res.result) && res.result.length > 0) {
          // 根据当前语言选择显示 label 或 value
          const currentLocale = uni.getStorageSync('userLanguage')
          
          // 只使用 status 为 true 的医生类型
          const activeTypes = res.result.filter(item => item.status === true)
          
          this.departments = [
            { key: '', label: 'doctor.list.filter_all', id: '' },
            ...activeTypes.map(item => ({
              key: item.label, // 使用 label 作为筛选值
              label: item.label,
              id: item.id // 保存医生类型ID
            }))
          ]
        } else {
          uni.showToast({
            title: '医生类型数据加载失败',
            icon: 'none'
          })
        }
      } catch (error) {
        console.error('加载医生类型失败', error)
        uni.showToast({
          title: '加载医生类型失败',
          icon: 'none'
        })
      }
    },
    // 加载医生列表
    async loadDoctorList() {
      try {
        this.loading = true
        const res = await getDoctorList({
          pageSize: 50,
          page: 1,
          name: this.searchKeyword,
          doctor_type: this.selectedDeptId
        })
        
        if (res.code === 200 && res.result && res.result.items) {
          this.doctorList = res.result.items.map(item => ({
            id: item.id,
            name: item.name,
            avatar: item.avatar_url || '/static/logo.png',
            title: item.doctor_type_name || '医师',
            department: item.clinic_name || '中医科',
            specialty: item.doctor_introduction || '中医诊疗',
          }))
        }
      } catch (error) {
        console.error('加载医生列表失败', error)
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        })
      } finally {
        this.loading = false
      }
    }
  },
  watch: {
    // 监听语言变化，重新加载医生类型数据
    '$i18n.locale': {
      handler(newLocale, oldLocale) {
        if (newLocale !== oldLocale) {
          this.loadDoctorTypes()
        }
      },
      immediate: false
    }
  },
  onLoad() {
    uni.setNavigationBarTitle({
      title: this.t('doctor.list.title')
    })
    this.loadDoctorTypes()
    this.loadDoctorList()
  }
}
</script>

<style scoped lang="scss">
.container {
  padding: 20rpx;
  background: #f5f5f5;
  min-height: 100vh;
}

// 搜索栏样式
.search-bar {
  margin-bottom: 20rpx;
  
  .search-input {
    display: flex;
    align-items: center;
    background: #fff;
    border-radius: 50rpx;
    padding: 20rpx 30rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
    
    .search-icon {
      width: 32rpx;
      height: 32rpx;
      margin-right: 20rpx;
    }
    
    .search-field {
      flex: 1;
      font-size: 28rpx;
      color: #333;
    }
  }
}

// 筛选条件
.filter-bar {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
  overflow-x: auto;
  
  .filter-item {
    padding: 12rpx 24rpx;
    background: #fff;
    border-radius: 30rpx;
    font-size: 24rpx;
    color: #666;
    white-space: nowrap;
    border: 1rpx solid #e0e0e0;
    transition: all 0.3s;
    
    &.active {
      background: #00adef;
      color: #fff;
      border-color: #00adef;
    }
  }
}

// 医生列表样式
.doctor-list {
  .doctor-item {
    display: flex;
    align-items: flex-start;
    padding: 30rpx;
    margin-bottom: 20rpx;
    background: #fff;
    border-radius: 16rpx;
    box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
    transition: all 0.3s;
    
    &:last-child {
      margin-bottom: 0;
    }
    
    &:active {
      transform: translateY(-2rpx);
      box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.12);
    }
    
    .doctor-avatar-container {
      position: relative;
      margin-right: 24rpx;
      flex-shrink: 0;
      
      .doctor-avatar {
        width: 120rpx;
        height: 120rpx;
        border-radius: 50%;
      }
    }
    
    .doctor-info {
      flex: 1;
      
      .doctor-name-row {
        display: flex;
        align-items: center;
        margin-bottom: 12rpx;
        
        .doctor-name {
          font-size: 32rpx;
          font-weight: bold;
          color: #333;
          margin-right: 16rpx;
        }
        
        .doctor-title {
          font-size: 24rpx;
          color: #00adef;
          background: rgba(0, 173, 239, 0.1);
          padding: 4rpx 12rpx;
          border-radius: 20rpx;
        }
      }
      
      .doctor-dept {
        font-size: 24rpx;
        color: #999;
        margin-bottom: 12rpx;
        line-height: 1.4;
      }
      
      .doctor-specialty {
        font-size: 22rpx;
        color: #666;
        line-height: 1.5;
      }
    }
  }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  
  .empty-icon {
    width: 120rpx;
    height: 120rpx;
    margin-bottom: 20rpx;
    opacity: 0.5;
  }
  
  .empty-text {
    font-size: 28rpx;
    color: #999;
  }
}
</style>
