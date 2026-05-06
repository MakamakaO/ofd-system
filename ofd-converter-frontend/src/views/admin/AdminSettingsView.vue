<template>
  <div class="space-y-6">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-75"></div>
      <div>
        <div class="glass-chip">
          <span class="h-2 w-2 rounded-full bg-brand-500"></span>
          管理后台
        </div>
        <h1 class="page-title">系统配置</h1>
        <p class="page-subtitle mt-2">
          配置文件保留策略，当前支持 7 天或 30 天。
        </p>
      </div>
    </section>

    <section class="workspace-panel max-w-2xl">
      <div>
        <div class="section-kicker">Retention Policy</div>
        <label class="field-label" for="expireDays">文件保留天数</label>
        <select id="expireDays" v-model="days" class="field-input">
          <option :value="7">7 天</option>
          <option :value="30">30 天</option>
        </select>
      </div>

      <div
        v-if="feedback.message"
        :class="
          feedback.type === 'error'
            ? 'border-red-100 bg-red-50 text-red-500'
            : 'border-emerald-100 bg-emerald-50 text-emerald-600'
        "
        class="mt-5 rounded-2xl border px-4 py-3 text-sm">
        {{ feedback.message }}
      </div>

      <div class="mt-6 flex flex-wrap gap-3">
        <button
          class="btn-primary"
          type="button"
          :disabled="saving"
          @click="save">
          {{ saving ? "保存中..." : "保存配置" }}
        </button>

        <button
          class="btn-secondary"
          type="button"
          :disabled="cleaning"
          @click="cleanExpiredFiles">
          {{ cleaning ? "清理中..." : "立即清理过期文件" }}
        </button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue";
import {
  cleanExpiredFilesApi,
  getFileExpireDaysApi,
  updateFileExpireDaysApi,
} from "../../api/admin";
import { confirmAction } from "../../utils/confirm";

const days = ref(30);
const saving = ref(false);
const cleaning = ref(false);
const feedback = ref({
  type: "",
  message: "",
});

const loadConfig = async () => {
  // 系统配置页初始化时先把后端当前保留策略拉下来，避免直接展示默认值误导管理员。
  const res = await getFileExpireDaysApi();
  days.value = res.data?.days || 30;
};

const save = async () => {
  try {
    saving.value = true;
    feedback.value = {
      type: "",
      message: "",
    };

    // 保留天数是全局配置，保存后会影响源文件和结果文件的过期时间计算。
    const res = await updateFileExpireDaysApi(days.value);
    if (res.code !== 200) {
      throw new Error(res.message || "保存失败");
    }

    feedback.value = {
      type: "success",
      message: "配置已保存，所有文件过期时间已重新计算",
    };
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "保存失败",
    };
  } finally {
    saving.value = false;
  }
};

const cleanExpiredFiles = async () => {
  const confirmed = confirmAction("确认立即清理所有过期文件吗？");
  if (!confirmed) {
    return;
  }

  try {
    cleaning.value = true;
    feedback.value = {
      type: "",
      message: "",
    };

    // 这里是人工触发一次清理动作，用来补充定时任务之外的即时维护能力。
    const res = await cleanExpiredFilesApi();
    if (res.code !== 200) {
      throw new Error(res.message || "清理失败");
    }

    feedback.value = {
      type: "success",
      message: "过期文件清理完成",
    };
  } catch (error) {
    feedback.value = {
      type: "error",
      message: error.response?.data?.message || error.message || "清理失败",
    };
  } finally {
    cleaning.value = false;
  }
};

onMounted(() => {
  loadConfig();
});
</script>
