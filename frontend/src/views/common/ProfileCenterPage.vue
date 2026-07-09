<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { computed, reactive, ref } from 'vue'
import { updatePassword } from '../../api/auth'
import { useAuthStore } from '../../store/auth'

const authStore = useAuthStore()
const pwdDrawer = ref(false)
const pwdForm = reactive({ password: '', confirm: '' })

const profileRows = computed(() => {
  const profile = authStore.profile
  if (!profile) return []
  const rows = [
    { label: '昵称', value: profile.nickname || '-' },
    { label: '手机号', value: profile.phone || '-' },
    { label: '当前角色', value: profile.role || '-' },
    { label: '状态', value: profile.status || '-' },
  ]

  if (profile.role === 'PLAYER') {
    rows.push(
      { label: '服务区域', value: profile.serviceRegion || '-' },
      { label: '服务标签', value: profile.serviceTags || '-' },
      { label: '价格', value: profile.pricePerHour ? `¥${profile.pricePerHour}/小时` : '-' },
      { label: '在线状态', value: profile.onlineStatus || '-' },
    )
  }

  if (profile.role === 'BOSS') {
    rows.push(
      { label: '可用余额', value: profile.availableBalance != null ? `¥${profile.availableBalance}` : '-' },
      { label: '累计消费', value: profile.totalIncome != null ? `¥${profile.totalIncome}` : '-' },
    )
  }

  return rows
})

async function submitPassword() {
  if (/\s/.test(pwdForm.password) || /\s/.test(pwdForm.confirm)) { ElMessage.warning('密码不能包含空格、Tab 或换行'); return }
  if (pwdForm.password.length < 6) { ElMessage.warning('密码至少 6 位'); return }
  if (pwdForm.password !== pwdForm.confirm) { ElMessage.warning('两次密码不一致'); return }
  await updatePassword(pwdForm.password)
  ElMessage.success('密码已修改')
  pwdDrawer.value = false
  pwdForm.password = ''
  pwdForm.confirm = ''
}
</script>

<template>
  <section class="panel page-section page-section--narrow">
    <div class="section-header">
      <div>
        <p class="eyebrow">Profile Center</p>
        <h2>个人中心</h2>
        <p class="muted">统一查看当前账号资料，按不同角色展示扩展信息。</p>
      </div>
      <el-button type="primary" @click="pwdDrawer = true">修改密码</el-button>
    </div>

    <div class="profile-grid-simple">
      <article v-for="row in profileRows" :key="row.label" class="profile-stat-card">
        <span class="muted">{{ row.label }}</span>
        <strong>{{ row.value }}</strong>
      </article>
    </div>

    <el-drawer v-model="pwdDrawer" title="修改密码" size="420px">
      <div class="stack-form">
        <el-input v-model="pwdForm.password" type="password" placeholder="新密码（至少 6 位）" show-password />
        <el-input v-model="pwdForm.confirm" type="password" placeholder="确认新密码" show-password />
        <el-button type="primary" @click="submitPassword">保存密码</el-button>
      </div>
    </el-drawer>
  </section>
</template>
