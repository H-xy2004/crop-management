import { createRouter, createWebHistory } from "vue-router";
import Login from "@/views/Login.vue";
import Layout from "@/views/Layout.vue";
import Dashboard from "@/views/Dashboard.vue";
import Field from "@/views/Field.vue";
import Growth from "@/views/Growth.vue";
import Pest from "@/views/Pest.vue";
import Visual from "@/views/Visual.vue";
import User from "@/views/User.vue";

const routes = [
  { path: "/login", component: Login },
  {
    path: "/",
    component: Layout,
    redirect: "/dashboard",
    children: [
      { path: "dashboard", component: Dashboard },
      { path: "field", component: Field },
      { path: "growth", component: Growth },
      { path: "pest", component: Pest },
      { path: "visual", component: Visual },
      { path: "user", component: User },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem("token");
  if (to.path !== "/login" && !token) {
    next("/login");
  } else {
    next();
  }
});

export default router;
