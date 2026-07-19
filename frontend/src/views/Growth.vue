<template>
  <div>
    <div class="page-header">
      <div><h2>作物生长记录管理</h2><p>按农田和生长阶段录入作物生长状态数据</p></div>
      <el-button type="primary" @click="showAddDialog">+ 新增记录</el-button>
    </div>

    <el-card style="margin-bottom:16px">
      <el-form :inline="true" size="small">
        <el-form-item label="农田筛选">
          <el-select v-model="fieldFilter" clearable placeholder="全部农田" @change="loadData" style="width:180px">
            <el-option v-for="f in fields" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="records" stripe size="small" v-loading="loading">
        <el-table-column prop="recordDate" label="日期" width="100" />
        <el-table-column prop="crop" label="作物" width="90" />
        <el-table-column prop="stage" label="生长阶段" width="90" />
        <el-table-column prop="height" label="株高(cm)" width="80" />
        <el-table-column prop="leafColor" label="叶色" width="70" />
        <el-table-column prop="soilHumidity" label="湿度(%)" width="80" />
        <el-table-column prop="fertilizer" label="施肥记录" width="130" show-overflow-tooltip />
        <el-table-column prop="irrigation" label="灌溉记录" width="110" show-overflow-tooltip />
        <el-table-column prop="note" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑记录' : '新增生长记录'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="关联农田">
          <el-select v-model="form.fieldId" style="width:100%">
            <el-option v-for="f in fields" :key="f.id" :label="f.name" :value="f.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="作物品种"><el-input v-model="form.crop" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生长阶段">
              <el-select v-model="form.stage" style="width:100%">
                <el-option label="播种期" value="播种期" />
                <el-option label="苗期" value="苗期" />
                <el-option label="生长期" value="生长期" />
                <el-option label="成熟期" value="成熟期" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="株高(cm)">
              <el-input-number v-model="form.height" :min="0" :step="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="叶色">
              <el-select v-model="form.leafColor" style="width:100%">
                <el-option label="嫩绿" value="嫩绿" />
                <el-option label="深绿" value="深绿" />
                <el-option label="黄绿" value="黄绿" />
                <el-option label="枯黄" value="枯黄" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="湿度(%)">
              <el-input-number v-model="form.soilHumidity" :min="0" :max="100" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="施肥记录"><el-input v-model="form.fertilizer" /></el-form-item>
        <el-form-item label="灌溉记录"><el-input v-model="form.irrigation" /></el-form-item>
        <el-form-item label="记录日期">
          <el-date-picker v-model="form.recordDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="form.note" type="textarea" :rows="2" /></el-form-item>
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
import { getGrowthList, addGrowth, updateGrowth, deleteGrowth, getFieldList } from "@/api";
import { ElMessage, ElMessageBox } from "element-plus";

const records = ref([]);
const fields = ref([]);
const loading = ref(false);
const fieldFilter = ref(null);
const dialogVisible = ref(false);
const isEdit = ref(false);
const form = ref({ fieldId: null, crop: "", stage: "生长期", height: 0, leafColor: "深绿", soilHumidity: 50, fertilizer: "", irrigation: "", recordDate: "", note: "" });

async function loadData() {
  loading.value = true;
  const [recRes, fieldRes] = await Promise.all([
    getGrowthList(fieldFilter.value),
    getFieldList(),
  ]);
  if (recRes.code === 200) records.value = recRes.data;
  if (fieldRes.code === 200) fields.value = fieldRes.data;
  loading.value = false;
}
onMounted(loadData);

function showAddDialog() {
  isEdit.value = false;
  const today = new Date().toISOString().slice(0,10);
  form.value = { fieldId: null, crop: "", stage: "生长期", height: 0, leafColor: "深绿", soilHumidity: 50, fertilizer: "", irrigation: "", recordDate: today, note: "" };
  dialogVisible.value = true;
}
function showEditDialog(row) {
  isEdit.value = true;
  form.value = { ...row };
  dialogVisible.value = true;
}
async function handleSave() {
  const fn = isEdit.value ? updateGrowth : addGrowth;
  const res = await fn(isEdit.value ? form.value : { ...form.value });
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? "更新成功" : "添加成功");
    dialogVisible.value = false;
    loadData();
  }
}
async function handleDelete(id) {
  await ElMessageBox.confirm("确认删除该记录？", "提示", { type: "warning" });
  const res = await deleteGrowth(id);
  if (res.code === 200) { ElMessage.success("删除成功"); loadData(); }
}
</script>
