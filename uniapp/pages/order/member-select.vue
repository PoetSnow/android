<template>
  <view class="member-select-container">
    <!-- 搜索框 -->
    <view class="search-bar">
      <input
        v-model="search"
        :placeholder="t('order_member.search_member_placeholder')"
        class="search-input"
        @confirm="onSearch" />
    </view>

    <!-- 列表 -->
    <scroll-view scroll-y class="member-list" @scrolltolower="loadMore">
      <view v-for="item in filteredList" :key="item.id" class="member-card" @click="selectMember(item)">
        <view class="member-name">{{ item.name || item.username }}</view>
        <view class="member-birthday">
          {{ t('order_member.birthday') }}
          {{ item.date_of_birth || t('order_member.not_filled') }}
        </view>
      </view>

      <view v-if="loading" class="loading">{{ t('common.loading') }}</view>
      <view v-if="!hasMore && !loading" class="no-more">{{ t('order_member.no_more') }}</view>
    </scroll-view>
  </view>
</template>

<script setup>
  import { ref, computed, onMounted } from 'vue'
  import { useI18n } from 'vue-i18n'
  import { onLoad } from '@dcloudio/uni-app'
  import { getMembers } from '@/api/user.js'

  const { t } = useI18n()

  // 状态
  const search = ref('')
  const page = ref(1)
  const pageSize = ref(10)
  const loading = ref(false)
  const hasMore = ref(true)
  const memberList = ref([])

  // 计算属性
  const filteredList = computed(() => memberList.value)

  // 初始化
  const initList = async () => {
    page.value = 1
    hasMore.value = true
    memberList.value = []
    await loadMore()
  }
  // 生命周期
  onLoad(options => {
    uni.setNavigationBarTitle({ title: t('order_member.member_list') })
  })

  // 加载更多
  const loadMore = async () => {
    if (!hasMore.value || loading.value) return
    loading.value = true
    try {
      const res = await getMembers({
        page: page.value,
        pageSize: pageSize.value,
        name: search.value
      })
      const list = res.result?.items || []
      if (page.value === 1) {
        memberList.value = list
      } else {
        memberList.value = memberList.value.concat(list)
      }
      if (list.length < pageSize.value) {
        hasMore.value = false
      } else {
        page.value++
      }
    } catch (e) {
      hasMore.value = false
    }
    loading.value = false
  }

  // 选择会员
  const selectMember = item => {
    uni.setStorageSync('helper_selected_member', item)
    uni.$emit('memberSelected', item)

    const pages = getCurrentPages()
    if (pages.length <= 1) {
      uni.reLaunch({ url: '/pages/order/index' })
    } else {
      uni.navigateBack()
    }
  }

  // 搜索
  const onSearch = async () => {
    page.value = 1
    hasMore.value = true
    memberList.value = []
    await loadMore()
  }

  // 生命周期
  onMounted(() => {
    initList()
  })
</script>

<style scoped>
  .member-select-container {
    padding: 0 0 20px 0;
    background: #f7f7f7;
    min-height: 100vh;
  }

  .search-bar {
    padding: 16px 16px 8px 16px; /* 左右16px，与list一致 */
    background: #fff;
  }

  .search-input {
    width: 100%;
    height: 36px;
    border-radius: 18px;
    border: 1px solid #ddd;
    padding: 0 16px;
    font-size: 16px;
    background: #f9f9f9;
    box-sizing: border-box;
  }

  .member-list {
    padding: 8px 0; /* 上下8px，左右0，交给card控制 */
  }

  .member-card {
    background: #fff;
    border-radius: 8px;
    margin: 0 16px 12px 16px; /* 左右16px与search-bar一致，底部12px */
    padding: 16px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    cursor: pointer;
    transition: box-shadow 0.2s;
    width: calc(100% - 32px);
    box-sizing: border-box;
  }

  .member-card:active {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }

  .member-name {
    font-size: 18px;
    font-weight: bold;
    margin-bottom: 6px;
  }

  .member-birthday {
    color: #888;
    font-size: 14px;
  }

  .loading,
  .no-more {
    text-align: center;
    color: #888;
    padding: 12px 0;
    font-size: 14px;
  }
</style>
