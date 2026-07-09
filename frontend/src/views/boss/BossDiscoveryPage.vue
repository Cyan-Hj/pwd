<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getPlayers } from '../../api/player'

const router = useRouter()
const loading = ref(false)
const cards = ref<any[]>([])
const keyword = ref('')
const sortBy = ref<'default' | 'price-asc' | 'price-desc' | 'rating'>('default')

const filteredCards = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  let list = cards.value.filter((item) => {
    if (!text) return true
    const source = [item.nickname, item.bio, ...(item.serviceTags || [])].join(' ').toLowerCase()
    return source.includes(text)
  })
  if (sortBy.value === 'price-asc') list = [...list].sort((a, b) => (a.pricePerHour || 0) - (b.pricePerHour || 0))
  if (sortBy.value === 'price-desc') list = [...list].sort((a, b) => (b.pricePerHour || 0) - (a.pricePerHour || 0))
  if (sortBy.value === 'rating') list = [...list].sort((a, b) => (b.rating || 0) - (a.rating || 0))
  return list
})

const stats = computed(() => ({
  total: cards.value.length,
  online: cards.value.filter(c => c.onlineStatus === 'ONLINE').length,
  avgPrice: cards.value.length
    ? Math.round(cards.value.reduce((s, c) => s + Number(c.pricePerHour || 0), 0) / cards.value.length)
    : 0,
}))

onMounted(async () => {
  loading.value = true
  try { cards.value = (await getPlayers()).data } finally { loading.value = false }
})

function openProfile(id: number) {
  router.push(`/boss/discovery/${id}`)
}
</script>

<template>
  <section class="page-grid discovery">
    <div class="panel hero-strip">
      <div>
        <p class="eyebrow">Discovery · 服务者索引</p>
        <h2>陪玩<em>展示</em></h2>
        <p class="muted hero-strip__lead">
          浏览服务者资料、试音、评价与价格区间 · 选中后联系平台客服人工安排服务。
        </p>
        <div class="hero-strip__meta">
          <span><strong class="num">{{ stats.total }}</strong> 位服务者</span>
          <span><strong class="num">{{ stats.online }}</strong> 在线</span>
          <span>均价 <strong class="num">¥{{ stats.avgPrice }}</strong>/h</span>
        </div>
      </div>
      <div class="hero-strip__controls">
        <el-input v-model="keyword" placeholder="搜索昵称、简介、标签" clearable size="large" />
        <el-select v-model="sortBy" size="large">
          <el-option label="默认排序" value="default" />
          <el-option label="价格 · 低到高" value="price-asc" />
          <el-option label="价格 · 高到低" value="price-desc" />
          <el-option label="评分最高" value="rating" />
        </el-select>
      </div>
    </div>

    <div class="boss-card-grid" v-loading="loading">
      <article
        v-for="(card, i) in filteredCards"
        :key="card.id"
        class="panel boss-card"
        :style="{ animationDelay: `${i * 45}ms` }"
        @click="openProfile(card.id)"
      >
        <div class="boss-card__idx">{{ String(i + 1).padStart(2, '0') }}</div>
        <div class="boss-card__top">
          <div class="boss-card__avatar">{{ (card.nickname || '?').slice(0, 1) }}</div>
          <div class="boss-card__ident">
            <strong>{{ card.nickname || '未命名服务者' }}</strong>
            <p class="muted">
              {{ card.levelName || '未分级' }}
              <span :class="['boss-card__online', card.onlineStatus === 'ONLINE' ? 'is-on' : '']">
                {{ card.onlineStatus === 'ONLINE' ? '● 在线' : '○ 离线' }}
              </span>
            </p>
          </div>
        </div>

        <p class="boss-card__bio">{{ card.bio || '这个服务者还没有填写简介。' }}</p>

        <div class="boss-card__tags">
          <span v-for="tag in card.serviceTags" :key="tag" class="tag-chip">{{ tag }}</span>
          <span v-if="!(card.serviceTags && card.serviceTags.length)" class="tag-chip">待补充标签</span>
        </div>

        <div class="boss-card__meta">
          <span class="muted">{{ card.totalOrders || 0 }} 单 · ★ {{ card.rating || 0 }}</span>
          <strong>¥{{ card.pricePerHour || 0 }}/h</strong>
        </div>
      </article>

      <div v-if="!filteredCards.length && !loading" class="discovery__empty">
        <p class="eyebrow">No Match</p>
        <h3>没有找到匹配的服务者</h3>
        <p class="muted">调整搜索关键词或清空筛选条件试试。</p>
      </div>
    </div>
  </section>
</template>

<style scoped>
.discovery { position: relative; z-index: 1; }

.hero-strip {
  padding: 30px 32px 26px !important;
  background:
    radial-gradient(ellipse 500px 300px at 100% 0%, rgba(217, 74, 42, 0.08), transparent 60%),
    linear-gradient(180deg, var(--bg-panel), var(--bg-panel-alt)) !important;
}
.hero-strip h2 em {
  font-style: italic;
  color: var(--vermilion);
  font-variation-settings: 'opsz' 144, 'SOFT' 60, 'WONK' 1;
}
.hero-strip__lead { margin-top: 8px; max-width: 520px; }

.hero-strip__meta {
  display: flex;
  gap: 24px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px dashed var(--border-hair);
  font-family: 'JetBrains Mono', ui-monospace, monospace;
  font-size: 11.5px;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--text-3);
}
.hero-strip__meta strong { color: var(--vermilion-lo); font-family: var(--font-mono); font-size: 15px; margin-right: 4px; }

.hero-strip__controls {
  display: grid;
  gap: 10px;
  align-content: end;
  min-width: 240px;
}

.boss-card { animation: cardIn 500ms cubic-bezier(0.16, 1, 0.3, 1) both; }
@keyframes cardIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.boss-card__idx {
  position: absolute;
  top: 12px;
  right: 16px;
  font-family: var(--font-display);
  font-size: 12px;
  font-weight: 400;
  color: var(--text-4);
  letter-spacing: 0.14em;
}

.boss-card__ident strong { font-size: 15px; letter-spacing: -0.01em; }
.boss-card__ident .muted { font-size: 12px; margin-top: 2px; display: flex; align-items: center; gap: 8px; }

.boss-card__online {
  font-family: var(--font-mono);
  font-size: 10.5px;
  letter-spacing: 0.12em;
  color: var(--text-4);
  text-transform: uppercase;
}
.boss-card__online.is-on { color: var(--moss); }

.discovery__empty {
  grid-column: 1 / -1;
  padding: 60px 20px;
  text-align: center;
  border: 1px dashed var(--border-line);
  border-radius: var(--r-lg);
  background: var(--bg-panel);
}
.discovery__empty h3 { font-family: var(--font-display); font-size: 24px; font-weight: 400; margin: 8px 0; }
</style>
