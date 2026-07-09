<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import { getBossOrders, getBossRecords, getReviewTags } from '../../api/boss'
import { saveReview } from '../../api/player'

const orders = ref<any[]>([])
const records = ref<any[]>([])
const reviewTags = ref<any[]>([])
const reviewDrawer = ref(false)
const currentOrder = ref<any | null>(null)
const reviewForm = reactive({ rating: 5, tags: [] as string[], content: '' })

const totalConsumption = computed(() => orders.value.reduce((s, o) => s + Number(o.totalAmount || 0), 0))

async function loadData() {
  const [ordersResp, recordsResp, tagsResp] = await Promise.all([getBossOrders(), getBossRecords(), getReviewTags()])
  orders.value = ordersResp.data
  records.value = recordsResp.data
  reviewTags.value = tagsResp.data.filter((x: any) => x.enabled !== false)
}

function openReview(order: any) {
  currentOrder.value = order
  reviewForm.rating = 5
  reviewForm.tags = []
  reviewForm.content = ''
  reviewDrawer.value = true
}

async function submitReview() {
  if (!currentOrder.value) return
  if (!reviewForm.tags.length) { ElMessage.warning('请选择至少一个评价标签'); return }
  await saveReview({
    serviceRecordId: currentOrder.value.id,
    playerId: currentOrder.value.playerId,
    rating: reviewForm.rating,
    tags: reviewForm.tags.join(','),
    content: reviewForm.content.trim(),
  })
  ElMessage.success('评价已提交')
  reviewDrawer.value = false
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <section class="page-grid page-grid--admin">
    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Order History</p>
          <h2>我的订单记录</h2>
          <p class="muted">当前订单记录来自审核通过的服务记录，可对已完成订单评价。</p>
        </div>
        <strong class="money-cell">累计 ¥{{ totalConsumption.toFixed(2) }}</strong>
      </div>

      <div class="card-list">
        <article v-for="order in orders" :key="order.id" class="info-card info-card--wide">
          <div>
            <strong>{{ order.orderNo }}</strong>
            <p class="muted">{{ order.serviceType }} · {{ order.serviceHours }} 小时 · 陪玩 #{{ order.playerId }}</p>
            <p class="muted">服务时间：{{ order.serviceStartTime }} - {{ order.serviceEndTime }}</p>
          </div>
          <div class="action-col">
            <strong>¥{{ Number(order.totalAmount || 0).toFixed(2) }}</strong>
            <el-button size="small" type="primary" link @click="openReview(order)">评价</el-button>
          </div>
        </article>
        <p v-if="!orders.length" class="muted">暂无订单记录。</p>
      </div>
    </section>

    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Wallet Ledger</p>
          <h2>消费流水</h2>
        </div>
      </div>

      <div class="card-list">
        <article v-for="record in records" :key="record.id" class="info-card info-card--wide">
          <div>
            <strong>{{ record.description }}</strong>
            <p class="muted">{{ record.type }} · {{ record.createdAt }}</p>
          </div>
          <strong>¥{{ Number(record.amount || 0).toFixed(2) }}</strong>
        </article>
        <p v-if="!records.length" class="muted">暂无消费流水。</p>
      </div>
    </section>

    <el-drawer v-model="reviewDrawer" title="评价订单" size="420px">
      <div v-if="currentOrder" class="stack-form">
        <div class="profile-stat-card"><span class="muted">订单</span><strong>{{ currentOrder.orderNo }}</strong></div>
        <label class="field"><span>评分</span><el-rate v-model="reviewForm.rating" /></label>
        <label class="field">
          <span>评价标签</span>
          <el-select v-model="reviewForm.tags" multiple placeholder="选择标签" style="width: 100%">
            <el-option v-for="tag in reviewTags" :key="tag.id" :label="tag.tagName" :value="tag.tagName" />
          </el-select>
        </label>
        <label class="field"><span>评价内容</span><el-input v-model="reviewForm.content" type="textarea" :rows="4" placeholder="写下你的服务体验" /></label>
        <div class="action-row">
          <el-button @click="reviewDrawer = false">取消</el-button>
          <el-button type="primary" @click="submitReview">提交评价</el-button>
        </div>
      </div>
    </el-drawer>
  </section>
</template>

<style scoped>
.action-col { display: grid; justify-items: end; gap: 6px; }
</style>
