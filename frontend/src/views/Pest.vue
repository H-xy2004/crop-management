<template>
  <div>
    <div class="page-header">
      <div><h2>病虫害预警管理</h2><p>发现异常及时上报，跟踪处置进展形成管理闭环</p></div>
      <el-button type="warning" @click="showAddDialog">+ 上报预警</el-button>
    </div>

    <el-card style="margin-bottom:16px">
      <el-form :inline="true" size="small">
        <el-form-item label="状态">
          <el-select v-model="statusFilter" clearable placeholder="全部状态" @change="loadData" style="width:120px">
            <el-option label="待处理" value="待处理" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已解决" value="已解决" />
          </el-select>
        </el-form-item>
        <el-form-item label="程度">
          <el-select v-model="severityFilter" clearable placeholder="全部程度" @change="loadData" style="width:120px">
            <el-option label="轻度" value="轻度" />
            <el-option label="中度" value="中度" />
            <el-option label="重度" value="重度" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <div v-for="p in pests" :key="p.id" class="pest-card">
      <div class="pest-header">
        <div style="display:flex;align-items:center;gap:10px">
          <strong>{{ p.crop }}</strong>
          <el-tag :type="sevType(p.severity)" size="small">{{ p.severity }}</el-tag>
          <el-tag :type="stType(p.status)" size="small">{{ p.status }}</el-tag>
        </div>
        <span style="font-size:12px;color:#999">{{ p.reportDate }}</span>
      </div>
      <div style="display:flex;gap:16px;margin-top:10px">
        <div class="photo-placeholder"><el-icon :size="24"><Picture /></el-icon></div>
        <div style="flex:1">
          <p class="pest-symptom">{{ p.symptom }}</p>
          <div class="pest-meta">
            <span>上报人: {{ p.reporter }}</span>
            <span>处置进展: {{ p.progress || "-" }}</span>
          </div>
          <div class="pest-actions" style="margin-top:8px">
            <el-button size="small" @click="showEditDialog(p)">更新状态</el-button>
            <el-button size="small" type="danger" @click="handleDelete(p.id)">删除</el-button>
            <el-tag v-if="p.fieldName" type="info" size="small">{{ p.fieldName }}</el-tag>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="!pests.length" description="暂无预警" />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '更新预警状态' : '上报病虫害预警'" width="550px">
      <el-form :model="form" label-width="100px">
        <el-form-item v-if="!isEdit" label="关联农田">
          <el-select v-model="form.fieldId" style="width:100%">
            <el-option v-for="f in fields" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!isEdit" label="作物品种"><el-input v-model="form.crop" /></el-form-item>
        <el-form-item v-if="!isEdit" label="症状描述"><el-input v-model="form.symptom" type="textarea" :rows="3" /></el-form-item>
        <el-form-item v-if="!isEdit" label="严重程度">
          <el-radio-group v-model="form.severity">
            <el-radio value="轻度">轻度</el-radio>
            <el-radio value="中度">中度</el-radio>
            <el-radio value="重度">重度</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="isEdit" label="处置状态">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="待处理" value="待处理" />
            <el-option label="处理中" value="处理中" />
            <el-option label="已解决" value="已解决" />
          </el-select>
        </el-form-item>
        <el-form-item label="处置进展"><el-input v-model="form.progress" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { getPestList, addPest, updatePest, deletePest, getFieldList, getField } from "@/api";
import { ElMessage, ElMessageBox } from "element-plus";

const pests = ref([]);
const fields = ref([]);
const statusFilter = ref("");
const severityFilter = ref("");
const dialogVisible = ref(false);
const isEdit = ref(false);
const form = ref({ fieldId: null, crop: "", symptom: "", severity: "中度", status: "待处理", progress: "" });

function sevType(v) { return { "轻度": "success", "中度": "warning", "重度": "danger" }[v] || "info"; }
function stType(v) { return { "待处理": "warning", "处理中": "primary", "已解决": "success" }[v] || "info"; }

async function loadData() {
  const [pestRes, fieldRes] = await Promise.all([
    getPestList(statusFilter.value, severityFilter.value),
    getFieldList(),
  ]);
  if (pestRes.code === 200) {
    const fieldMap = {};
    if (fieldRes.code === 200) {
      fieldRes.data.forEach(f => { fieldMap[f.id] = f.name; });
      fields.value = fieldRes.data;
    }
    pests.value = pestRes.data.map(p => ({ ...p, fieldName: fieldMap[p.fieldId] || "" }));
  }
}
onMounted(loadData);

function showAddDialog() {
  isEdit.value = false;
  form.value = { fieldId: null, crop: "", symptom: "", severity: "中度", status: "待处理", progress: "" };
  dialogVisible.value = true;
}
function showEditDialog(row) {
  isEdit.value = true;
  form.value = { id: row.id, status: row.status, progress: row.progress };
  dialogVisible.value = true;
}
async function handleSave() {
  const fn = isEdit.value ? updatePest : addPest;
  const payload = isEdit.value
    ? { id: form.value.id, status: form.value.status, progress: form.value.progress }
    : { ...form.value, reportDate: new Date().toISOString().slice(0,10) };
  const res = await fn(payload);
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? "更新成功" : "上报成功");
    dialogVisible.value = false;
    loadData();
  }
}
async function handleDelete(id) {
  await ElMessageBox.confirm("确认删除该预警？", "提示", { type: "warning" });
  const res = await deletePest(id);
  if (res.code === 200) { ElMessage.success("删除成功"); loadData(); }
}
</script>

<style scoped>
.pest-card {
  background: #fff; border-radius: 12px; padding: 16px;
  margin-bottom: 12px; border: 1px solid #eee;
}
.pest-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,.08); }
.pest-header { display: flex; justify-content: space-between; align-items: center; }
.photo-placeholder {
  width: 100px; height: 70px; background: #f5f5f5; border-radius: 8px;
  display: flex; align-items: center; justify-content: center; color: #ccc; flex-shrink: 0;
}
.pest-symptom { font-size: 13px; color: #666; line-height: 1.7; margin-bottom: 8px; }
.pest-meta { display: flex; gap: 20px; font-size: 12px; color: #999; }
</style>
