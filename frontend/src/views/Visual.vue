<template>
  <div>
    <div class="page-header">
      <div><h2>数据可视化</h2><p>通过多维度图表展示生长指标趋势，将分散的记录转化为可对比、可追溯的数据资产</p></div>
    </div>

    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="12">
        <el-card><h4>株高变化趋势图</h4><div ref="vc1" style="height:280px"></div></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><h4>土壤湿度变化趋势图</h4><div ref="vc2" style="height:280px"></div></el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-bottom:20px">
      <el-col :span="12">
        <el-card><h4>叶色分布统计</h4><div ref="vc3" style="height:260px"></div></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><h4>病虫害预警统计</h4><div ref="vc4" style="height:260px"></div></el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header><span style="font-weight:600">生长记录明细表</span></template>
      <el-table :data="records" stripe size="small" height="300" v-if="records.length">
        <el-table-column prop="recordDate" label="日期" width="100" />
        <el-table-column prop="crop" label="作物" width="80" />
        <el-table-column prop="stage" label="阶段" width="80" />
        <el-table-column prop="height" label="株高(cm)" width="80" />
        <el-table-column prop="leafColor" label="叶色" width="70" />
        <el-table-column prop="soilHumidity" label="湿度(%)" width="80" />
        <el-table-column prop="note" label="备注" min-width="200" show-overflow-tooltip />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from "vue";
import { getGrowthList, getPestList } from "@/api";
import * as echarts from "echarts";

const records = ref([]);
const vc1 = ref(null); const vc2 = ref(null);
const vc3 = ref(null); const vc4 = ref(null);

onMounted(async () => {
  const [gr, pr] = await Promise.all([getGrowthList(null), getPestList("", "")]);
  if (gr.code === 200) records.value = gr.data;
  nextTick(() => {
    drawHeightTrend(gr.data);
    drawHumidityTrend(gr.data);
    drawLeafColor(gr.data);
    drawPestStats(pr.data);
  });
});

function drawHeightTrend(data) {
  if (!data || !vc1.value) return;
  const c = echarts.init(vc1.value);
  const sorted = [...data].reverse();
  c.setOption({
    tooltip: { trigger: "axis" },
    legend: { data: ["株高"], bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: { type: "category", data: sorted.map(r => r.recordDate), axisLabel: { rotate: 30, fontSize: 10 } },
    yAxis: { type: "value", name: "cm" },
    series: [{
      name: "株高", type: "line", smooth: true,
      data: sorted.map(r => r.height),
      lineStyle: { color: "#1a73e8", width: 3 },
      areaStyle: { color: "rgba(26,115,232,.12)" },
      symbol: "circle", symbolSize: 6,
    }],
  });
  window.addEventListener("resize", () => c.resize());
}

function drawHumidityTrend(data) {
  if (!data || !vc2.value) return;
  const c = echarts.init(vc2.value);
  const sorted = [...data].reverse();
  c.setOption({
    tooltip: { trigger: "axis" },
    legend: { data: ["土壤湿度"], bottom: 0 },
    grid: { top: 20, right: 20, bottom: 40, left: 50 },
    xAxis: { type: "category", data: sorted.map(r => r.recordDate), axisLabel: { rotate: 30, fontSize: 10 } },
    yAxis: { type: "value", name: "%", max: 100 },
    series: [{
      name: "土壤湿度", type: "line", smooth: true,
      data: sorted.map(r => r.soilHumidity),
      lineStyle: { color: "#34a853", width: 3 },
      areaStyle: { color: "rgba(52,168,83,.12)" },
      symbol: "circle", symbolSize: 6,
    }],
  });
  window.addEventListener("resize", () => c.resize());
}

function drawLeafColor(data) {
  if (!data || !vc3.value) return;
  const c = echarts.init(vc3.value);
  const map = {};
  data.forEach(r => { map[r.leafColor] = (map[r.leafColor] || 0) + 1; });
  c.setOption({
    tooltip: { trigger: "item" },
    series: [{
      type: "pie", radius: ["40%", "65%"],
      data: Object.entries(map).map(([k, v]) => ({ name: k, value: v })),
      color: ["#66bb6a", "#2e7d32", "#c0ca33", "#fdd835"],
      label: { show: true, formatter: "{b}: {c}" },
    }],
  });
  window.addEventListener("resize", () => c.resize());
}

function drawPestStats(data) {
  if (!data || !vc4.value) return;
  const c = echarts.init(vc4.value);
  const map = {};
  data.forEach(r => { map[r.severity] = (map[r.severity] || 0) + 1; });
  c.setOption({
    tooltip: { trigger: "axis" },
    grid: { top: 20, right: 20, bottom: 30, left: 50 },
    xAxis: { type: "category", data: Object.keys(map) },
    yAxis: { type: "value" },
    series: [{
      type: "bar", data: Object.values(map),
      itemStyle: {
        color: (p) => {
          const cs = { "轻度": "#66bb6a", "中度": "#ffa726", "重度": "#ef5350" };
          return cs[p.name] || "#aaa";
        },
        borderRadius: [4, 4, 0, 0],
      },
    }],
  });
  window.addEventListener("resize", () => c.resize());
}
</script>

<style scoped>
h4 { font-size: 14px; color: #555; margin-bottom: 12px; font-weight: 600; }
</style>
