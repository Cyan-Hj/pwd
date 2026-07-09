<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import { getMe } from '../../api/auth'
import { createWithdrawal, getMyWithdrawals } from '../../api/player'

const records = ref<any[]>([])
const balance = ref(0)

const maxWithdraw = computed(() => Math.max(balance.value, 0.01))
const form = reactive({
  amount: 0,
  remark: '',
})

const pendingAmount = computed(() => records.value
  .filter(r => r.status === 'PENDING')
  .reduce((sum, r) => sum + Number(r.amount || 0), 0))

async function loadData() {
  const [profileResp, withdrawResp] = await Promise.all([getMe(), getMyWithdrawals()])
  balance.value = Number(profileResp.data.availableBalance || 0)
  records.value = withdrawResp.data
}

async function submit() {
  if (Number(form.amount) <= 0) { ElMessage.warning('请输入有效提现金额'); return }
  if (Number(form.amount) > balance.value) { ElMessage.warning('提现金额不能超过可提现余额'); return }
  await createWithdrawal({ amount: form.amount, remark: form.remark.trim() })
  ElMessage.success('提现申请已提交')
  form.amount = 0
  form.remark = ''
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <section class="page-grid page-grid--admin">
    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Withdrawal</p>
          <h2>申请提现</h2>
          <p class="muted">提交后进入管理员审核；审核驳回会自动退回可提现余额。</p>
        </div>
      </div>

      <div class="kpi-bar">
        <article class="stat-card">
          <p class="eyebrow">AVAILABLE · 可提现</p>
          <h2 class="num">¥{{ balance.toFixed(2) }}</h2>
        </article>
        <article class="stat-card">
          <p class="eyebrow">PENDING · 审核中</p>
          <h2 class="num">¥{{ pendingAmount.toFixed(2) }}</h2>
        </article>
      </div>

      <div class="stack-form">
        <label class="field">
          <span>提现金额</span>
          <el-input-number v-model="form.amount" :min="0.01" :max="maxWithdraw" :precision="2" style="width: 100%" />
        </label>
        <label class="field"><span>备注说明</span><el-input v-model="form.remark" placeholder="备注说明" /></label>
        <el-button type="primary" :disabled="balance <= 0" @click="submit">提交提现申请</el-button>
      </div>
    </section>

    <section class="panel page-section">
      <div class="section-header">
        <div>
          <p class="eyebrow">Request History</p>
          <h2>提现记录</h2>
        </div>
      </div>

      <div class="card-list">
        <article v-for="record in records" :key="record.id" class="info-card info-card--wide">
          <div>
            <strong>¥{{ Number(record.amount || 0).toFixed(2) }}</strong>
            <p class="muted">{{ record.status }} · {{ record.createdAt }}</p>
            <p class="muted">{{ record.remark || '无备注' }}</p>
          </div>
        </article>
        <p v-if="!records.length" class="muted">暂无提现记录。</p>
      </div>
    </section>
  </section>
</template>
