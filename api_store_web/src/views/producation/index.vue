<template>
  <div class="market-page">
    <section class="market-hero">
      <div class="hero-main">
        <span class="hero-badge">API Marketplace</span>
        <h1>发现适合你项目的数据接口</h1>
        <p>
          从推荐接口、热门分类到精准搜索，把天气、图像、工具服务等能力更快接进你的产品。
        </p>

        <div class="hero-search">
          <el-input
            v-model="inputData"
            class="search-input"
            placeholder="搜索 API 名称、功能或关键词"
            :prefix-icon="Search"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
            clearable />
          <el-button class="search-btn" type="primary" @click="handleSearch">搜索</el-button>
          <el-button class="filter-btn" plain @click="mobileFilterVisible = true">分类</el-button>
        </div>

        <div class="hero-chips">
          <span>{{ selectedLabel }}</span>
          <span>{{ goodsList.length }} 个结果</span>
          <span>{{ recommendHint }}</span>
        </div>
      </div>

      <div class="hero-side">
        <div class="hero-stat">
          <strong>{{ goodsList.length }}</strong>
          <span>当前结果</span>
        </div>
        <div class="hero-stat">
          <strong>{{ categoryCount }}</strong>
          <span>市场分类</span>
        </div>
        <div class="hero-stat">
          <strong>{{ totalTagCount }}</strong>
          <span>标签覆盖</span>
        </div>
      </div>
    </section>

    <section class="market-shell">
      <aside class="market-sidebar">
        <div class="sidebar-header">
          <div>
            <h3>分类导航</h3>
            <p>按场景或能力快速筛选接口</p>
          </div>
        </div>

        <el-scrollbar class="sidebar-scroll" max-height="100%">
          <div
            v-for="item in sortData"
            :key="item.value"
            class="sort-item"
            :class="{ active: selectedValue === item.value }"
            @click="selectedValue = item.value">
            <div class="sort-item-main">
              <span class="sort-label">{{ item.label }}</span>
              <span class="sort-badge" v-if="item.value === 'recommend'">精选</span>
            </div>
          </div>
        </el-scrollbar>
      </aside>

      <main class="market-main">
        <div class="toolbar-row">
          <div class="toolbar-copy">
            <h3>{{ selectedLabel }}</h3>
            <p>推荐你从简介、标签和接口类型快速判断是否值得接入。</p>
          </div>

          <div class="toolbar-actions">
            <el-button plain class="mobile-only" @click="mobileFilterVisible = true">查看分类</el-button>
            <el-button type="primary" class="publish-btn" @click="handlePublish">发布 API</el-button>
          </div>
        </div>

        <div v-if="featuredApi" class="featured-card">
          <div class="featured-copy">
            <span class="featured-tag">推荐接口</span>
            <h2>{{ featuredApi.title }}</h2>
            <p>{{ featuredApi.desc || '这个接口正在市场中获得更多关注。' }}</p>
            <div class="featured-meta">
              <span>{{ featuredApi.priceText }}</span>
              <span>{{ featuredApi.protocolType === 1 ? 'MCP' : (featuredApi.original?.requestMethod || 'API') }}</span>
              <span>{{ featuredApi.tags?.[0] || '精选能力' }}</span>
            </div>
            <router-link :to="`/Producation/${featuredApi.id}`" class="featured-link">
              查看详情
            </router-link>
          </div>
          <div class="featured-preview">
            <img :src="featuredApi.img || fallbackCover" :alt="featuredApi.title" />
          </div>
        </div>

        <div v-if="goodsList.length" class="card-grid">
          <router-link
            v-for="item in goodsList"
            :key="item.id"
            :to="`/Producation/${item.id}`"
            class="card-link">
            <article class="product-card">
              <div class="card-cover">
                <img class="card-thumb" :src="item.img || fallbackCover" :alt="item.title" />
                <span v-if="item.protocolType === 1" class="card-method mcp-badge">MCP</span>
                <span v-else class="card-method">{{ item.original?.requestMethod || 'API' }}</span>
              </div>

              <div class="card-body">
                <div class="card-header">
                  <h4 class="card-title">{{ item.title }}</h4>
                  <span class="card-price">{{ item.priceText }}</span>
                </div>
                <p class="card-desc">{{ item.desc || '暂无简介，点击进入查看完整说明。' }}</p>
              </div>

              <div class="card-footer">
                <div class="card-tags">
                  <el-tag
                    v-for="(tag, index) in item.tags.slice(0, 3)"
                    :key="index"
                    type="primary"
                    effect="light"
                    size="small">
                    {{ tag }}
                  </el-tag>
                  <span v-if="!item.tags.length" class="empty-tag">暂无标签</span>
                </div>
                <span class="card-link-tip">查看详情</span>
              </div>
            </article>
          </router-link>
        </div>

        <div v-else class="empty-state">
          <div class="empty-illustration">API</div>
          <h3>没有找到符合条件的接口</h3>
          <p>你可以更换关键词、切换分类，或者发布一个新的 API。</p>
          <div class="empty-actions">
            <el-button plain @click="resetSearch">清空筛选</el-button>
            <el-button type="primary" @click="handlePublish">发布 API</el-button>
          </div>
        </div>

        <el-pagination
          v-if="goodsList.length"
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          @current-change="GetApiData"
          class="pagination" />
      </main>
    </section>

    <el-drawer v-model="mobileFilterVisible" title="分类筛选" direction="ltr" size="260px">
      <div class="mobile-filter">
        <div
          v-for="item in sortData"
          :key="item.value"
          class="sort-item"
          :class="{ active: selectedValue === item.value }"
          @click="handleMobileSelect(item.value)">
          <div class="sort-item-main">
            <span class="sort-label">{{ item.label }}</span>
            <span class="sort-badge" v-if="item.value === 'recommend'">精选</span>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-button
      type="primary"
      class="publish-fab"
      :icon="Plus"
      circle
      @click="handlePublish">
      发布
    </el-button>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Plus } from '@element-plus/icons-vue'
import { sortPage, ApiList, ApiSearch, ApiRecommend } from '@/http/data/producation.js'

const router = useRouter()
const inputData = ref('')
const selectedValue = ref('')
const sortData = ref([])
const goodsList = ref([])
const currentPage = ref(1)
const pageSize = 20
const total = ref(0)
const mobileFilterVisible = ref(false)
const fallbackCover = 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=1200&q=80'

const selectedLabel = computed(() => {
  const current = sortData.value.find((item) => item.value === selectedValue.value)
  return current?.label || '全部接口'
})

const categoryCount = computed(() => Math.max(sortData.value.length - 1, 0))

const totalTagCount = computed(() =>
  goodsList.value.reduce((sum, item) => sum + item.tags.length, 0)
)

const featuredApi = computed(() => goodsList.value[0] || null)

const recommendHint = computed(() =>
  selectedValue.value === 'recommend' ? '精选推荐视图' : '按分类浏览中'
)

const formatApiPrice = (freeFlag, price) => {
  if (Number(freeFlag) === 1) return '免费'
  return `¥${Number(price || 0).toFixed(2)}`
}

const handlePublish = () => {
  router.push('/Publish')
}

const handleMobileSelect = (value) => {
  selectedValue.value = value
  mobileFilterVisible.value = false
}

const resetSearch = () => {
  inputData.value = ''
  selectedValue.value = 'recommend'
}

const handleSearch = () => {
  if (!inputData.value) {
    GetApiData()
    return
  }

  const params = {
    keyword: inputData.value
  }
  ApiSearch(params).then((res) => {
    let targetData = []
    if (Array.isArray(res)) {
      targetData = res
    } else if (res && Array.isArray(res.data)) {
      targetData = res.data
    }
    processRecords(targetData)
  })
}

const processRecords = (targetData) => {
  const records = targetData.map((r) => {
    let tags = []
    if (r.tags) {
      try {
        const cleanTags = r.tags.replace(/^\[|\]$/g, '').replace(/"/g, '')
        if (cleanTags) {
          tags = cleanTags.split(',').map((t) => t.trim())
        }
      } catch (e) {
        console.warn('Tags parse error:', e)
      }
    }

    return {
      id: r.apiId,
      title: r.apiName,
      desc: r.shortDesc,
      img: r.img,
      tags,
      priceText: formatApiPrice(r.freeFlag, r.price),
      protocolType: r.protocolType,
      original: r
    }
  })
  goodsList.value = records
  total.value = records.length
}

const GetApiData = () => {
  if (selectedValue.value === 'recommend') {
    ApiRecommend().then((res) => {
      let targetData = []
      if (Array.isArray(res)) {
        targetData = res
      } else if (res && Array.isArray(res.data)) {
        targetData = res.data
      }
      processRecords(targetData)
    })
  } else {
    const params = {
      categoryId: selectedValue.value
    }
    ApiList(params).then((res) => {
      let targetData = []
      if (Array.isArray(res)) {
        targetData = res
      } else if (res && Array.isArray(res.data)) {
        targetData = res.data
      }
      processRecords(targetData)
    })
  }
}

const GetSortData = () => {
  sortPage().then((res) => {
    let targetData = []
    if (Array.isArray(res)) {
      targetData = res
    } else if (res && Array.isArray(res.data)) {
      targetData = res.data
    }

    let records = []
    if (targetData.length) {
      records = targetData
        .sort((a, b) => (a.sortOrder ?? 0) - (b.sortOrder ?? 0))
        .map((r) => ({ value: r.categoryId, label: r.label }))
    }

    records.unshift({ value: 'recommend', label: '推荐接口' })
    sortData.value = records

    if (!selectedValue.value) {
      selectedValue.value = 'recommend'
    }
  })
}

watch(selectedValue, () => {
  currentPage.value = 1
  GetApiData()
})

onMounted(() => {
  GetSortData()
})
</script>

<style scoped>
.market-page {
  max-width: 1320px;
  margin: 88px auto 0;
  padding: 0 16px 36px;
}

.market-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.3fr) minmax(240px, 0.7fr);
  gap: 22px;
  padding: 32px;
  border-radius: 30px;
  background:
    radial-gradient(circle at top right, rgba(96, 165, 250, 0.22), transparent 28%),
    radial-gradient(circle at bottom left, rgba(14, 165, 233, 0.18), transparent 30%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(239, 246, 255, 0.92));
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.12);
  border: 1px solid rgba(148, 163, 184, 0.14);
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.1);
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.hero-main h1 {
  margin: 16px 0 12px;
  font-size: clamp(32px, 4vw, 46px);
  line-height: 1.08;
  color: #0f172a;
}

.hero-main p {
  max-width: 720px;
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: #475569;
}

.hero-search {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-top: 24px;
  max-width: 760px;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  height: 50px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 0 0 1px rgba(148, 163, 184, 0.16) inset;
}

.search-btn,
.filter-btn,
.publish-btn {
  height: 50px;
  border-radius: 16px;
  padding: 0 22px;
}

.hero-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.hero-chips span {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.16);
  color: #334155;
  font-size: 13px;
}

.hero-side {
  display: grid;
  gap: 14px;
}

.hero-stat {
  padding: 20px 22px;
  border-radius: 22px;
  background: rgba(15, 23, 42, 0.88);
  color: #f8fafc;
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.16);
}

.hero-stat strong {
  display: block;
  font-size: 30px;
  line-height: 1;
  margin-bottom: 8px;
}

.hero-stat span {
  font-size: 13px;
  color: rgba(226, 232, 240, 0.84);
}

.market-shell {
  display: grid;
  grid-template-columns: 250px minmax(0, 1fr);
  gap: 20px;
  margin-top: 24px;
}

.market-sidebar {
  padding: 20px 0;
  border-radius: 28px;
  background: rgba(248, 250, 252, 0.92);
  border: 1px solid rgba(226, 232, 240, 0.88);
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.06);
  min-height: 560px;
}

.sidebar-header {
  padding: 0 20px 16px;
  border-bottom: 1px solid rgba(226, 232, 240, 0.88);
}

.sidebar-header h3 {
  margin: 0;
  font-size: 18px;
  color: #0f172a;
}

.sidebar-header p {
  margin: 6px 0 0;
  font-size: 13px;
  color: #64748b;
  line-height: 1.6;
}

.sidebar-scroll {
  padding-top: 10px;
}

.sort-item {
  margin: 0 12px 10px;
  padding: 12px 14px;
  border-radius: 16px;
  cursor: pointer;
  transition: transform 0.2s ease, background-color 0.2s ease, box-shadow 0.2s ease;
}

.sort-item:hover {
  transform: translateX(4px);
  background: rgba(226, 232, 240, 0.58);
}

.sort-item.active {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.12), rgba(14, 165, 233, 0.1));
  box-shadow: 0 12px 22px rgba(37, 99, 235, 0.08);
}

.sort-item-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.sort-label {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}

.sort-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 9px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.12);
  color: #2563eb;
  font-size: 11px;
  font-weight: 700;
}

.market-main {
  padding: 24px;
  border-radius: 30px;
  background: rgba(248, 250, 252, 0.94);
  border: 1px solid rgba(226, 232, 240, 0.88);
  box-shadow: 0 18px 48px rgba(15, 23, 42, 0.06);
  min-height: 560px;
}

.toolbar-row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: center;
}

.toolbar-copy h3 {
  margin: 0;
  font-size: 22px;
  color: #0f172a;
}

.toolbar-copy p {
  margin: 8px 0 0;
  color: #64748b;
  font-size: 13px;
  line-height: 1.7;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.featured-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 280px;
  gap: 20px;
  align-items: stretch;
  margin-top: 24px;
  padding: 22px;
  border-radius: 24px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.18), transparent 28%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(239, 246, 255, 0.92));
  border: 1px solid rgba(191, 219, 254, 0.9);
}

.featured-tag {
  display: inline-flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.1);
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
}

.featured-copy h2 {
  margin: 14px 0 10px;
  font-size: 28px;
  color: #0f172a;
}

.featured-copy p {
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
  color: #475569;
}

.featured-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.featured-meta span {
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(148, 163, 184, 0.16);
  color: #334155;
  font-size: 12px;
}

.featured-link {
  display: inline-flex;
  align-items: center;
  margin-top: 18px;
  font-weight: 600;
  color: #2563eb;
  text-decoration: none;
}

.featured-preview img {
  width: 100%;
  height: 100%;
  min-height: 220px;
  object-fit: cover;
  border-radius: 20px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  margin-top: 24px;
}

.card-link {
  text-decoration: none;
}

.product-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.98);
  border: 1px solid rgba(226, 232, 240, 0.88);
  box-shadow: 0 12px 26px rgba(15, 23, 42, 0.06);
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.product-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 20px 36px rgba(15, 23, 42, 0.1);
}

.card-cover {
  position: relative;
  padding: 10px;
}

.card-thumb {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 16px;
  display: block;
}

.card-method {
  position: absolute;
  top: 22px;
  left: 22px;
  display: inline-flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.72);
  color: #f8fafc;
  font-size: 11px;
  font-weight: 700;
  backdrop-filter: blur(10px);
}

.mcp-badge {
  background: rgba(5, 150, 105, 0.85);
  color: #fff;
}

.card-body {
  padding: 6px 18px 0;
  flex: 1;
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.card-title {
  margin: 0;
  font-size: 18px;
  line-height: 1.4;
  color: #0f172a;
}

.card-price {
  flex: 0 0 auto;
  padding: 6px 10px;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.08);
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
  line-height: 1.2;
}

.card-desc {
  margin: 10px 0 0;
  font-size: 13px;
  color: #64748b;
  line-height: 1.75;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 14px;
  padding: 18px;
}

.card-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.empty-tag,
.card-link-tip {
  font-size: 12px;
  color: #94a3b8;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 70px 20px 40px;
}

.empty-illustration {
  width: 96px;
  height: 96px;
  border-radius: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  color: #fff;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 20px;
}

.empty-state h3 {
  margin: 0;
  font-size: 24px;
  color: #0f172a;
}

.empty-state p {
  max-width: 420px;
  margin: 12px 0 0;
  color: #64748b;
  line-height: 1.8;
}

.empty-actions {
  display: flex;
  gap: 12px;
  margin-top: 22px;
}

.pagination {
  margin-top: 28px;
  display: flex;
  justify-content: center;
}

.mobile-filter {
  padding: 8px 0;
}

.mobile-only {
  display: none;
}

.publish-fab {
  position: fixed;
  right: 34px;
  bottom: 34px;
  width: 62px;
  height: 62px;
  font-size: 24px;
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.28);
  z-index: 100;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.publish-fab:hover {
  transform: translateY(-4px) scale(1.05);
}

:deep(.publish-fab .el-icon) {
  margin-bottom: 2px;
  font-size: 20px;
}

.publish-fab :deep(span) {
  font-size: 12px;
  margin-left: 0 !important;
}

@media (max-width: 1180px) {
  .card-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 1024px) {
  .market-hero,
  .market-shell,
  .featured-card {
    grid-template-columns: 1fr;
  }

  .market-sidebar {
    display: none;
  }

  .mobile-only,
  .filter-btn {
    display: inline-flex;
  }
}

@media (max-width: 768px) {
  .market-page {
    padding: 0 12px 28px;
  }

  .market-hero,
  .market-main {
    padding: 20px;
  }

  .hero-search,
  .toolbar-row,
  .toolbar-actions {
    flex-direction: column;
    align-items: stretch;
  }

  .hero-search .el-button,
  .toolbar-actions .el-button,
  .empty-actions .el-button {
    width: 100%;
  }

  .card-grid {
    grid-template-columns: 1fr;
  }

  .hero-copy h1 {
    font-size: 34px;
    line-height: 1.2;
  }

  .hero-tags,
  .category-list {
    flex-wrap: nowrap;
    overflow-x: auto;
    padding-bottom: 4px;
    scrollbar-width: none;
  }

  .hero-tags::-webkit-scrollbar,
  .category-list::-webkit-scrollbar {
    display: none;
  }

  .hero-tags span,
  .category-item {
    flex: 0 0 auto;
  }

  .featured-card,
  .card-footer {
    align-items: stretch;
  }

  .card-footer {
    flex-direction: column;
  }

  .card-thumb {
    height: 190px;
  }

  .publish-fab {
    right: 22px;
    bottom: 22px;
  }
}

@media (max-width: 480px) {
  .market-page {
    padding: 0 8px 24px;
  }

  .market-hero,
  .market-main {
    padding: 16px;
    border-radius: 18px;
  }

  .hero-copy h1 {
    font-size: 28px;
  }

  .featured-copy h2 {
    font-size: 22px;
  }

  .empty-actions {
    width: 100%;
    flex-direction: column;
  }
}
</style>
