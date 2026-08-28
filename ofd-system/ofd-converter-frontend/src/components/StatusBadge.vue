<template>
  <span :class="badgeClass" class="inline-flex items-center rounded-full border px-3 py-1 text-xs font-semibold shadow-[0_8px_18px_rgba(31,41,55,0.04)]">
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: {
    type: String,
    default: ''
  }
})

const normalizedStatus = computed(() => (props.status || '').toUpperCase())

const badgeClass = computed(() => {
  if (['SUCCESS', '成功'].includes(normalizedStatus.value)) {
    return 'border-emerald-200 bg-emerald-50 text-emerald-600'
  }

  if (['PROCESSING', 'WAITING', '排队中', '转换中'].includes(normalizedStatus.value)) {
    return 'border-blue-200 bg-blue-50 text-blue-600'
  }

  if (['EXPIRED', '已过期'].includes(normalizedStatus.value)) {
    return 'border-slate-200 bg-slate-50 text-slate-500'
  }

  if (['FAILED', '失败'].includes(normalizedStatus.value)) {
    return 'border-red-200 bg-red-50 text-red-500'
  }

  return 'border-slate-200 bg-slate-50 text-slate-600'
})

const label = computed(() => {
  const mapping = {
    WAITING: '排队中',
    PROCESSING: '转换中',
    SUCCESS: '成功',
    FAILED: '失败',
    EXPIRED: '已过期'
  }

  return mapping[normalizedStatus.value] || props.status || '未知'
})
</script>
