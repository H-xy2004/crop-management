<template>
  <div>
    <div class="page-header">
      <div><h2>用户管理</h2><p>管理用户账号，支持角色权限控制，区分管理员和普通用户的功能权限</p></div>
      <el-button type="primary" @click="showAddDialog">+ 新增用户</el-button>
    </div>

    <el-card>
      <el-table :data="users" stripe size="small" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.role === '管理员' ? 'danger' : 'primary'" size="small">{{ row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === '正常' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="450px">
      <el-form :model="form" label-width="80px">
        <el-form-item v-if="!isEdit" label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="管理员" value="管理员" />
            <el-option label="普通用户" value="普通用户" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="正常" value="正常" />
            <el-option label="禁用" value="禁用" />
          </el-select>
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
import { getUserList, register, adminUpdateUser, deleteUser } from "@/api";
import { ElMessage, ElMessageBox } from "element-plus";

const users = ref([]);
const loading = ref(false);
const dialogVisible = ref(false);
const isEdit = ref(false);
const form = ref({ username: "", password: "", realName: "", phone: "", role: "普通用户", status: "正常" });

async function loadData() {
  loading.value = true;
  const res = await getUserList();
  if (res.code === 200) users.value = res.data;
  loading.value = false;
}
onMounted(loadData);

function showAddDialog() {
  isEdit.value = false;
  form.value = { username: "", password: "123456", realName: "", phone: "", role: "普通用户", status: "正常" };
  dialogVisible.value = true;
}
function showEditDialog(row) {
  isEdit.value = true;
  form.value = { id: row.id, username: row.username, realName: row.realName, phone: row.phone, role: row.role, status: row.status };
  dialogVisible.value = true;
}
async function handleSave() {
  let res;
  if (isEdit.value) {
    res = await adminUpdateUser(form.value);
  } else {
    res = await register(form.value);
  }
  if (res.code === 200) {
    ElMessage.success(isEdit.value ? "更新成功" : "新增成功");
    dialogVisible.value = false;
    loadData();
  }
}
async function handleDelete(id) {
  await ElMessageBox.confirm("确认删除该用户？", "提示", { type: "warning" });
  const res = await deleteUser(id);
  if (res.code === 200) { ElMessage.success("删除成功"); loadData(); }
}
</script>
