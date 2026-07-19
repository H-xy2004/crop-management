import { defineStore } from "pinia";
import { getUserInfo } from "@/api";

export const useUserStore = defineStore("user", {
  state: () => ({
    userId: null,
    username: "",
    realName: "",
    role: "",
    token: localStorage.getItem("token") || "",
  }),
  actions: {
    setUser(data) {
      this.userId = data.userId;
      this.username = data.username;
      this.realName = data.realName || data.username;
      this.role = data.role;
      this.token = data.token;
      if (data.token) localStorage.setItem("token", data.token);
    },
    logout() {
      this.userId = null;
      this.username = "";
      this.realName = "";
      this.role = "";
      this.token = "";
      localStorage.removeItem("token");
    },
    async fetchUserInfo() {
      try {
        const res = await getUserInfo();
        if (res.code === 200) {
          Object.assign(this, res.data);
        }
      } catch (e) { /* ignore */ }
    },
  },
});
