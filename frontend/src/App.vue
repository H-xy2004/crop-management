<template>
  <router-view />
</template>

<script setup>
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; font-family: "Microsoft YaHei", "PingFang SC", "Helvetica Neue", sans-serif; }

.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 20px;
}
.page-header h2 { font-size: 20px; font-weight: 700; color: #1a1a2e; }
.page-header p { font-size: 13px; color: #999; margin-top: 4px; }
</style>
