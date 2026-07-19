import axios from "axios";
import { ElMessage } from "element-plus";

const api = axios.create({
  baseURL: "/api",
  timeout: 15000,
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");
  if (token) {
    config.headers.Authorization = "Bearer " + token;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res.data,
  (err) => {
    if (err.response && err.response.status === 401) {
      localStorage.removeItem("token");
      window.location.href = "/login";
    }
    ElMessage.error(err.response?.data?.msg || "请求失败");
    return Promise.reject(err);
  }
);

export function login(data) { return api.post("/user/login", data); }
export function register(data) { return api.post("/user/register", data); }
export function getUserInfo() { return api.get("/user/info"); }
export function getUserList() { return api.get("/user/list"); }
export function adminUpdateUser(data) { return api.post("/user/admin/update", data); }
export function deleteUser(id) { return api.delete("/user/admin/delete/" + id); }

export function getFieldList() { return api.get("/field/list"); }
export function getField(id) { return api.get("/field/" + id); }
export function addField(data) { return api.post("/field/add", data); }
export function updateField(data) { return api.put("/field/update", data); }
export function deleteField(id) { return api.delete("/field/delete/" + id); }

export function getGrowthList(fieldId) { return api.get("/growth/list", { params: { fieldId } }); }
export function getGrowth(id) { return api.get("/growth/" + id); }
export function addGrowth(data) { return api.post("/growth/add", data); }
export function updateGrowth(data) { return api.put("/growth/update", data); }
export function deleteGrowth(id) { return api.delete("/growth/delete/" + id); }

export function getPestList(status, severity) { return api.get("/pest/list", { params: { status, severity } }); }
export function getPest(id) { return api.get("/pest/" + id); }
export function addPest(data) { return api.post("/pest/add", data); }
export function updatePest(data) { return api.put("/pest/update", data); }
export function deletePest(id) { return api.delete("/pest/delete/" + id); }

export function getDashboardStats() { return api.get("/dashboard/stats"); }

export default api;
