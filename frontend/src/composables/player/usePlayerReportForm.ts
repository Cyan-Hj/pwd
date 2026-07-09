// 报单表单：游戏专用模板 — 订单类型(陪玩单/护航单) × 服务人数(单/双)
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createServiceRecord, updateRejectedServiceRecord } from '../../api/player'

export type OrderType = 'COMPANION' | 'ESCORT'
export type ServiceMode = 'SOLO' | 'DUO'
export type CustomerType = 'SCATTER' | 'REGULAR'

export interface ReportFormState {
  gameName: string
  orderType: OrderType
  serviceMode: ServiceMode
  bossInfo: string
  dispatcherId: number | undefined
  playerId: number | undefined
  teammateId: number | undefined
  serviceType: string
  orderLevel: string
  pricePerHour: number
  serviceHours: number
  serviceStartTime: string
  serviceEndTime: string
  escortItemId: number | undefined
  escortTotalAmount: number
  escortPlayerAmount: number
  serviceContent: string
  precaution: string
  screenshotUrls: string
}

function createInitialForm(): ReportFormState {
  return {
    gameName: '三角洲行动',
    orderType: 'COMPANION',
    serviceMode: 'SOLO',
    bossInfo: '',
    dispatcherId: undefined,
    playerId: undefined,
    teammateId: undefined,
    serviceType: '三角洲行动',
    orderLevel: '',
    pricePerHour: 0,
    serviceHours: 1,
    serviceStartTime: '',
    serviceEndTime: '',
    escortItemId: undefined,
    escortTotalAmount: 0,
    escortPlayerAmount: 0,
    serviceContent: '',
    precaution: '',
    screenshotUrls: '',
  }
}

export function usePlayerReportForm() {
  const form = reactive<ReportFormState>(createInitialForm())
  const editingRecordId = ref<number | null>(null)

  const isCompanion = computed(() => form.orderType === 'COMPANION')
  const isEscort = computed(() => form.orderType === 'ESCORT')
  const isDuo = computed(() => form.serviceMode === 'DUO')

  /** 消费金额：陪玩单 = 单价 × 时长，护航单 = 手动输入 */
  const totalAmount = computed(() => {
    if (isEscort.value) return form.escortTotalAmount
    return Number(form.pricePerHour || 0) * Number(form.serviceHours || 0)
  })

  /** 到手金额：陪玩单留在此计算（提交时根据平台费率重算），护航单手输 */
  const playerAmount = computed(() => {
    if (isEscort.value) return form.escortPlayerAmount
    return totalAmount.value
  })

  function validate(): string {
    if (!form.gameName) return '请选择游戏'
    if (!form.bossInfo.trim()) return '请填写老板名字'
    if (!form.playerId) return '请确认陪玩师ID'
    if (!form.screenshotUrls) return '请上传证明截图'
    if (isDuo.value && !form.teammateId) return '双人模式请选择队友'
    if (isCompanion.value) {
      if (!form.orderLevel) return '请选择接单等级'
      if (Number(form.pricePerHour) <= 0) return '请填写有效单价'
      if (Number(form.serviceHours) <= 0) return '请填写有效服务时长'
      if (!form.serviceStartTime || !form.serviceEndTime) return '请选择服务开始和结束时间'
      if (new Date(form.serviceEndTime).getTime() <= new Date(form.serviceStartTime).getTime()) return '结束时间必须晚于开始时间'
    }
    if (isEscort.value) {
      if (!form.escortItemId) return '请选择服务项目'
      if (Number(form.escortTotalAmount) <= 0) return '请填写有效订单价格'
      if (Number(form.escortPlayerAmount) <= 0) return '请填写有效到手金额'
    }
    return ''
  }

  function reset() {
    Object.assign(form, createInitialForm())
    editingRecordId.value = null
  }

  async function submit() {
    const err = validate()
    if (err) { ElMessage.warning(err); return false }

    const payload: Record<string, unknown> = {
      bossInfo: form.bossInfo.trim(),
      bossId: null,
      playerId: form.playerId,
      teammateId: isDuo.value ? form.teammateId : null,
      gameName: form.gameName,
      orderType: form.orderType,
      serviceMode: form.serviceMode,
      serviceType: form.serviceType,
      escortItemId: isEscort.value ? form.escortItemId : null,
      serviceContent: form.serviceContent.trim() || '三角洲行动服务',
      orderLevel: isCompanion.value ? form.orderLevel : '',
      pricePerHour: isCompanion.value ? form.pricePerHour : 0,
      serviceHours: isCompanion.value ? form.serviceHours : 0,
      serviceStartTime: isCompanion.value ? form.serviceStartTime : new Date().toISOString().slice(0, 19),
      serviceEndTime: isCompanion.value ? form.serviceEndTime : new Date().toISOString().slice(0, 19),
      totalAmount: isEscort.value ? form.escortTotalAmount : totalAmount.value,
      escortTotalAmount: isEscort.value ? form.escortTotalAmount : null,
      escortPlayerAmount: isEscort.value ? form.escortPlayerAmount : null,
      precaution: form.precaution.trim(),
      dispatcherId: form.dispatcherId || null,
      customerType: 'SCATTER' as const,
      screenshotUrls: form.screenshotUrls,
      submitMode: 'FINAL' as const,
      parentRecordId: null,
    }

    if (editingRecordId.value) {
      await updateRejectedServiceRecord(editingRecordId.value, payload)
      ElMessage.success('报单已重新提交审核')
    } else {
      await createServiceRecord(payload)
      ElMessage.success('报单已提交，等待审核')
    }
    reset()
    return true
  }

  return { form, editingRecordId, isCompanion, isEscort, isDuo, totalAmount, playerAmount, submit, reset }
}
