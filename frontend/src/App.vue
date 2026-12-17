<template>
  <router-view />
</template>

<script setup lang="ts">
// App 根组件
</script>

<style>
#app {
  width: 100%;
  min-height: 100vh;
}

/* 全局响应式字体大小 */
html {
  font-size: 14px;
}

/* 平板横屏 */
@media screen and (max-width: 1199px) {
  html {
    font-size: 13px;
  }
}

/* 平板竖屏 */
@media screen and (max-width: 991px) {
  html {
    font-size: 13px;
  }
}

/* 大手机横屏 */
@media screen and (max-width: 767px) {
  html {
    font-size: 12px;
  }
}

/* 手机竖屏 */
@media screen and (max-width: 575px) {
  html {
    font-size: 11px;
  }
}

/* 全局通用响应式间距 */
@media screen and (max-width: 767px) {
  .el-message-box {
    max-width: 90vw !important;
  }
  
  .el-dialog {
    width: 90vw !important;
  }
  
  .el-drawer {
    width: 100vw !important;
  }
}
</style>
