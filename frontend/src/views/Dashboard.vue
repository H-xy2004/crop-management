<template>
  <div>
    <!-- Stats -->
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="6" v-for="s in stats" :key="s.label">
        <el-card shadow="hover" :body-style="{ padding:'20px', display:'flex', alignItems:'center', gap:'16px' }">
          <div class="stat-ico" :style="{ background: s.color }">
            <el-icon :size="24"><component :is="s.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-num">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Charts -->
    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="12">
        <el-card><h4>近7天生长的株高趋势</h4><div ref="heightChart" style="height:260px"></div></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><h4>各生长阶段作物分布</h4><div ref="stageChart" style="height:260px"></div></el-card>
      </el-col>
    </el-row>

    <!-- Recent Records -->
    <el-card>
      <template #header><span style="font-weight:600">最近生长记录</span></template>
      <el-table :data="recentRecords" stripe size="small" v-if="recentRecords.length">
        <el-table-column prop="recordDate" label="日期" width="100" />
        <el-table-column prop="crop" label="作物" width="90" />
        <el-table-column prop="stage" label="阶段" width="90" />
        <el-table-column prop="height" label="株高(cm)" width="90" />
        <el-table-column prop="leafColor" label="叶色" width="70" />
        <el-table-column prop="note" label="备注" min-width="200" show-overflow-tooltip />
      </el-table>
      <el-empty v-else description="暂无数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from "vue";
import { getDashboardStats } from "@/api";
import * as echarts from "echarts";

const stats = ref([]);
const recentRecords = ref([]);
const heightChart = ref(null);
const stageChart = ref(null);

onMounted(async () => {
  const res = await getDashboardStats();
  if (res.code === 200) {
    const d = res.data;
    stats.value = [
      { label: "农田地块数", value: d.fieldCount, icon: "MapLocation", color: "linear-gradient(135deg,#0f9d58,#34a853)" },
      { label: "生长记录数", value: d.recordCount, icon: "DataLine", color: "linear-gradient(135deg,#1a73e8,#4285f4)" },
      { label: "病虫害预警", value: d.pestCount, icon: "WarningFilled", color: "linear-gradient(135deg,#f57c00,#fb8c00)" },
      { label: "待处理预警", value: d.pendingPestCount, icon: "Clock", color: "linear-gradient(135deg,#d32f2f,#ef5350)" },
    ];
    recentRecords.value = d.recentRecords || [];
    nextTick(() => {
      drawHeightChart(d.recentRecords);
      drawStageChart(d.stageDistribution);
    });
  }
});

function drawHeightChart(records) {
  if (!heightChart.value) return;
  const c = echarts.init(heightChart.value);
  const dates = (records || []).map(r => r.recordDate).reverse();
  const heights = (records || []).map(r => r.height).reverse();
  c.setOption({
    tooltip: { trigger: "axis" },
    grid: { top: 20, right: 20, bottom: 30, left: 50 },
    xAxis: { type: "category", data: dates, axisLabel: { fontSize: 11 } },
    yAxis: { type: "value", name: "cm" },
    series: [{
      type: "line", smooth: true, data: heights,
      lineStyle: { color: "#1a73e8", width: 3 },
      areaStyle: { color: "rgba(26,115,232,.12)" },
      symbol: "circle", symbolSize: 6,
    }],
  });
  window.addEventListener("resize", () => c.resize());
}

function drawStageChart(distribution) {
  if (!stageChart.value) return;
  const c = echarts.init(stageChart.value);
  const keys = Object.keys(distribution || {});
  const vals = Object.values(distribution || {});
  c.setOption({
    tooltip: { trigger: "item" },
    series: [{
      type: "pie", radius: ["45%", "70%"],
      data: keys.map((k, i) => ({ name: k, value: vals[i] })),
      label: { show: true, formatter: "{b}: {c}" },
      color: ["#4caf50", "#2196f3", "#ff9800", "#f44336", "#9c27b0"],
    }],
  });
  window.addEventListener("resize", () => c.resize());
}
</script>

<style scoped>
.stat-ico {
  width: 50px; height: 50px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0;
}
.stat-num { font-size: 28px; font-weight: 700; color: #1a1a2e; }
.stat-label { font-size: 12px; color: #999; margin-top: 2px; }
h4 { font-size: 14px; color: #555; margin-bottom: 12px; font-weight: 600; }
</style>
