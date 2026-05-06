<template>
  <div class="space-y-6">
    <section class="workspace-hero">
      <div class="hero-orb -left-8 top-0 h-24 w-24 opacity-80"></div>
      <div class="hero-orb right-12 top-10 h-32 w-32 opacity-70"></div>
      <div
        class="relative flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <div class="glass-chip">
            <span class="h-2 w-2 rounded-full bg-brand-500"></span>
            用户工作台
          </div>
          <h1 class="page-title">系统概览</h1>
          <p class="page-subtitle mt-2">
            基于现有文件与转换记录生成的数据视图，帮助你快速把握系统运行状态。
          </p>
        </div>

        <button
          class="btn-secondary"
          type="button"
          :disabled="loading"
          @click="reloadCurrentPage">
          {{ loading ? "刷新中..." : "刷新数据" }}
        </button>
      </div>
    </section>

    <section class="grid gap-5 xl:grid-cols-3">
      <article
        v-for="item in statCards"
        :key="item.label"
        class="data-card">
        <div class="flex items-center justify-between">
          <div>
            <div class="section-kicker">
              {{ item.label }}
            </div>
            <div
              class="mt-4 text-4xl font-semibold tracking-[-0.04em] text-slate-900">
              {{ item.value }}
            </div>
            <div class="mt-3 text-sm text-slate-500">
              {{ item.description }}
            </div>
          </div>
          <div
            :class="item.color"
            class="flex h-14 w-14 items-center justify-center rounded-3xl text-lg font-semibold">
            {{ item.icon }}
          </div>
        </div>
      </article>
    </section>

    <section class="workspace-grid">
      <article class="workspace-panel">
        <div class="hero-orb -right-8 top-8 h-24 w-24 opacity-50"></div>
        <div class="mb-6">
          <div class="section-kicker">Distribution</div>
          <h2 class="text-xl font-semibold text-slate-900">文件格式分布</h2>
          <p class="mt-2 text-sm text-slate-500">
            当前文件中心内的主要格式占比。
          </p>
        </div>
        <div class="h-80">
          <BaseChart :option="formatOption" />
        </div>
      </article>

      <article class="workspace-panel">
        <div class="hero-orb -left-10 bottom-8 h-24 w-24 opacity-50"></div>
        <div class="mb-6">
          <div class="section-kicker">Trend</div>
          <h2 class="text-xl font-semibold text-slate-900">
            最近 7 天转换趋势
          </h2>
          <p class="mt-2 text-sm text-slate-500">
            按记录创建时间统计，便于观察近期任务活跃度。
          </p>
        </div>
        <div class="h-80">
          <BaseChart :option="trendOption" />
        </div>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { listFilesApi } from "../api/file";
import { listRecordsApi } from "../api/record";
import BaseChart from "../components/BaseChart.vue";
import { formatFileSize, formatPercentage } from "../utils/format";
import { reloadCurrentPage } from "../utils/page";

const loading = ref(false);
const records = ref([]);
const files = ref([]);

const statCards = computed(() => {
  // 首页统计完全由当前用户自己的任务记录和文件记录计算，不依赖单独的统计接口。
  const totalRecords = records.value.length;
  const totalStorage = files.value.reduce(
    (sum, item) => sum + (item.fileSize || 0),
    0,
  );
  const successCount = records.value.filter(
    (item) => item.convertStatus === "SUCCESS",
  ).length;
  const successRate = totalRecords ? (successCount / totalRecords) * 100 : 0;

  return [
    {
      label: "总转换记录",
      value: totalRecords.toLocaleString(),
      description: "包含所有已提交并生成历史的转换任务",
      icon: "T",
      color: "bg-brand-50 text-brand-600",
    },
    {
      label: "当前存储空间",
      value: formatFileSize(totalStorage),
      description: "源文件与结果文件体积总和",
      icon: "S",
      color: "bg-blue-50 text-blue-600",
    },
    {
      label: "成功率",
      value: formatPercentage(successRate),
      description: "按转换历史中的成功记录占比计算",
      icon: "✓",
      color: "bg-emerald-50 text-emerald-600",
    },
  ];
});

const formatOption = computed(() => {
  // 饼图数据直接从文件列表实时聚合，格式越多，图表会自动扩展。
  const counts = files.value.reduce((result, item) => {
    const key = (item.fileExt || "unknown").toUpperCase();
    result[key] = (result[key] || 0) + 1;
    return result;
  }, {});

  const seriesData = Object.entries(counts).map(([name, value]) => ({
    name,
    value,
  }));

  return {
    tooltip: {
      trigger: "item",
    },
    color: ["#4F5BD5", "#6C7CFF", "#2F80ED", "#34C759", "#FF5252", "#94A3B8"],
    series: [
      {
        type: "pie",
        radius: ["48%", "72%"],
        itemStyle: {
          borderRadius: 12,
          borderColor: "#ffffff",
          borderWidth: 4,
        },
        label: {
          color: "#475569",
        },
        data: seriesData.length ? seriesData : [{ name: "暂无数据", value: 1 }],
      },
    ],
  };
});

const trendOption = computed(() => {
  const labels = [];
  const valueMap = {};
  const now = new Date();

  // 先补齐最近 7 天的日期，再把历史记录落进去，保证折线图不会断轴。
  for (let index = 6; index >= 0; index -= 1) {
    const date = new Date(now);
    date.setDate(now.getDate() - index);
    const key = `${date.getMonth() + 1}/${date.getDate()}`;
    labels.push(key);
    valueMap[key] = 0;
  }

  records.value.forEach((item) => {
    if (!item.createTime) {
      return;
    }

    const date = new Date(item.createTime);
    const key = `${date.getMonth() + 1}/${date.getDate()}`;
    if (key in valueMap) {
      valueMap[key] += 1;
    }
  });

  return {
    tooltip: {
      trigger: "axis",
    },
    grid: {
      left: 36,
      right: 20,
      top: 20,
      bottom: 30,
    },
    xAxis: {
      type: "category",
      data: labels,
      axisLine: {
        lineStyle: {
          color: "#dbe3f1",
        },
      },
      axisLabel: {
        color: "#7b849f",
      },
    },
    yAxis: {
      type: "value",
      splitLine: {
        lineStyle: {
          color: "#edf2f7",
        },
      },
      axisLabel: {
        color: "#7b849f",
      },
    },
    series: [
      {
        data: labels.map((label) => valueMap[label]),
        type: "line",
        smooth: true,
        symbolSize: 8,
        lineStyle: {
          color: "#4F5BD5",
          width: 3,
        },
        itemStyle: {
          color: "#4F5BD5",
        },
        areaStyle: {
          color: "rgba(79, 91, 213, 0.08)",
        },
      },
    ],
  };
});

const loadDashboard = async () => {
  try {
    loading.value = true;

    // 文件与历史并行拉取，减少首页等待时间。
    const [fileRes, recordRes] = await Promise.all([
      listFilesApi({
        pageNum: 1,
        pageSize: 100,
      }),
      listRecordsApi({
        pageNum: 1,
        pageSize: 100,
      }),
    ]);

    files.value = fileRes.data?.records || [];
    records.value = recordRes.data?.records || [];
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadDashboard();
});
</script>
