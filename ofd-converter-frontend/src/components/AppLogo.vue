<template>
  <component
    :is="logoTag"
    :to="to"
    class="flex items-center gap-3"
    :class="to ? 'transition hover:opacity-90' : ''">
    <div class="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-brand-400 to-brand-600 text-white shadow-lg shadow-brand-200/70">
      <svg viewBox="0 0 24 24" class="h-6 w-6 fill-current" aria-hidden="true">
        <path d="M18.5 19h-12a5.5 5.5 0 1 1 .9-10.93A6.5 6.5 0 0 1 19.9 9.8 4.6 4.6 0 0 1 18.5 19Z" />
      </svg>
    </div>
    <div>
      <div class="text-xl font-semibold tracking-[-0.03em] text-slate-900">OFD Pro</div>
      <div class="text-sm text-slate-500">OFD 文档转换系统</div>
    </div>
  </component>
</template>

<script setup>
import { computed } from "vue";
import { RouterLink } from "vue-router";

const props = defineProps({
  to: {
    type: String,
    default: "",
  },
});

const logoTag = computed(() => (props.to ? RouterLink : "div"));
</script>
