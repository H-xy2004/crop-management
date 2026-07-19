<template>
  <div>
    <div class="page-header">
      <div><h2>农田管理</h2><p>管理农田地块信息，支持添加、编辑、删除操作</p></div>
      <el-button type="primary" @click="showAddDialog">+ 新增农田</el-button>
    </div>

    <el-card>
      <el-table :data="fields" stripe size="small" v-loading="loading">
        <el-table-column prop="name" label="农田名称" width="140" />
        <el-table-column prop="location" label="地理位置" width="200" show-overflow-tooltip />
        <el-table-column prop="area" label="面积(亩)" width="90" />
        <el-table-column prop="soilType" label="土壤类型" width="90" />
        <el-table-column prop="crop" label="当前作物" width="100" />
        <el-table-column prop="stage" label="生长阶段" width="90" />
        <el-table-column prop="note" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑农田' : '新增农田'" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="农田名称">
          <el-input v-model="form.name" placeholder="请输入农田名称" />
        </el-form-item>
        <el-form-item label="地理位置">
          <el-input v-model="form.location" placeholder="请输入地理位置" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="面积(亩)">
              <el-input-number v-model="form.area" :min="0.1" :step="0.5" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="土壤类型">
              <el-select v-model="form.soilType" style="width:100%">
                <el-option label="砂土" value="砂土" />
                <el-option label="壤土" value="壤土" />
                <el-option label="黏土" value="黏土" />
                <el-option label="砂壤土" value="砂壤土" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.note" type="textarea" :rows="2" />
        </el-form-item>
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
import { getFieldList, addField, updateField, deleteField } from "@/api";
import { ElMessage, ElMessageBox } from "element-plus";

const fields = ref([]);
const loading = ref(false);
const dialogVisible = ref(false);
const isEdit = ref(false);
const form = ref({ name: "", location: "", area: 1, soilType: "壤土", note: "" });

async function loadData() {
  loading.value = true;
  const res = await getFieldList();
  if (res.code === 200) fields.value = res.data;
  loading.value = false;
}
onMounted(loadData);

function showAddDialog() {
  isEdit.value = false;
  form.value = { name: "", location: "", area: 1, soilType: "壤土", note: "" };
  dialogVisible.value = true;
}
function showEditDialog(row) {
  isEdit.value = true;
  form.value = { ...row };
  dialogVisible.value = true;
}
async function handleSave() {
  const fn = isEdit.value ? updateField : addField;
  const res = await fn(isEdit.value ? form.value : { ...form.value });
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? "更新成功" : "添加成功");
    dialogVisible.value = false;
    loadData();
  }
}
async function handleDelete(id) {
  await ElMessageBox.confirm("确认删除该农田？", "提示", { type: "warning" });
  const res = await deleteField(id);
  if (res.code === 200) { ElMessage.success("删除成功"); loadData(); }
}
</script>
