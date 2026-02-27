<template>
  <view class="product-select-container">
    <!-- 搜索框 -->
    <view class="search-bar">
      <input
        v-model="search"
        :placeholder="t('order_proudct.search_placeholder')"
        class="search-input"
        @confirm="onSearch" />
    </view>

    <!-- 产品列表 -->
    <scroll-view scroll-y class="product-list-scroll" @scrolltolower="loadMore">
      <view class="product-grid">
        <view v-for="item in filteredList" :key="item.id" class="product-card" @click="selectProduct(item)">
          <image :src="item.show_img" class="product-img" />
          <view class="product-title">{{ item.name }}</view>
          <view class="product-meta">
            <text class="product-price">￥{{ item.price }}</text>
            <text class="product-duration"> {{ item.duration }}{{ t('order_proudct.minute') }} </text>
          </view>
          <view class="product-title">{{ getProductTypeName(item.type) }}</view>
        </view>
      </view>

      <!-- 底部提示 -->
      <view v-if="loading" class="loading">{{ t('common.loading') }}</view>
      <view v-if="!hasMore && !loading" class="no-more">
        {{ t('order_proudct.no_more') }}
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
  import { ref, reactive, computed } from 'vue'
  import { onLoad } from '@dcloudio/uni-app'
  import { getProducts } from '@/api/order.js'
  import { useI18n } from 'vue-i18n'
  const { t } = useI18n()
  // 搜索关键字
  const search = ref('')
  // 分页
  const page = ref(1)
  const pageSize = 6
  // 状态
  const loading = ref(false)
  const hasMore = ref(true)
  // 列表数据
  const productList = ref([])
  // 类型（从路由参数传入）
  const type = ref(null)

  // 生命周期
  onLoad(options => {
    if (options.type) {
      type.value = options.type
    }
    uni.setNavigationBarTitle({ title: t('order.product_list') })
    initList()
  })

  // 计算属性：产品列表
  const filteredList = computed(() => {
    return productList.value
  })

  // 初始化
  const initList = async () => {
    page.value = 1
    hasMore.value = true
    productList.value = []
    await loadMore()
  }

  // 加载更多
  const loadMore = async () => {
    if (!hasMore.value || loading.value) return
    loading.value = true
    try {
      const res = await getProducts({
        page: page.value,
        pageSize,
        name: search.value,
        type: type.value
      })
      const list = res.result.items || []
      if (page.value === 1) {
        productList.value = list
      } else {
        productList.value = productList.value.concat(list)
      }
      if (list.length < pageSize) {
        hasMore.value = false
      } else {
        page.value++
      }
    } catch (e) {
      hasMore.value = false
    }
    loading.value = false
  }

  // 搜索
  const onSearch = async () => {
    page.value = 1
    hasMore.value = true
    productList.value = []
    await loadMore()
  }

  // 选择产品
  const selectProduct = item => {
    uni.setStorageSync('helper_selected_product', item)
    uni.$emit('productSelected', item)
    const pages = getCurrentPages()
    if (pages.length <= 1) {
      uni.reLaunch({
        url: '/pages/order/index'
      })
    } else {
      uni.navigateBack()
    }
  }

  // 获取产品类型名
  const getProductTypeName = typeCode => {
    switch (typeCode) {
      case 0:
        return t('order.tips1')
      case 1:
        return t('order.tips2')
      default:
        return t('order.tips3')
    }
  }
</script>

<style scoped>
  .product-select-container {
    padding: 0 0 20px 0;
    background: #f7f7f7;
    min-height: 100vh;
  }
  .search-bar {
    padding: 16px 16px 8px 16px;
    background: #fff;
  }
  .search-input {
    width: 100%;
    height: 36px;
    border-radius: 18px;
    border: 1px solid #ddd;
    box-sizing: border-box;
    padding: 0 16px;
    font-size: 16px;
    background: #f9f9f9;
    outline: none;
  }
  .product-list-scroll {
    height: calc(100vh - 60px);
    padding-top: 12px;
  }
  .product-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
    padding: 0 12px;
  }
  .product-card {
    background: #fff;
    border-radius: 10px;
    padding: 12px 8px 8px 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    display: flex;
    flex-direction: column;
    align-items: center;
    cursor: pointer;
    transition: box-shadow 0.2s;
  }
  .product-card:active {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }
  .product-img {
    width: 100px;
    height: 66px;
    object-fit: cover;
    border-radius: 6px;
    margin-bottom: 8px;
  }
  .product-title {
    font-size: 16px;
    color: #333;
    font-weight: 500;
    text-align: center;
    margin-bottom: 4px;
  }
  .product-meta {
    display: flex;
    justify-content: center;
    gap: 12px;
    font-size: 14px;
    color: #888;
  }
  .product-price {
    color: #e54d42;
    font-weight: bold;
  }
  .product-duration {
    color: #007aff;
  }
  .loading,
  .no-more {
    text-align: center;
    color: #888;
    padding: 12px 0;
    font-size: 14px;
  }
</style>
