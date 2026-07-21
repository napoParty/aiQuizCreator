<script setup lang="ts">
</script>

<template>
  <header class="app-header">
    <h1>AI問題作成ツール</h1>
    <p class="mock-notice">
      ※ これはモックアップです。認証・権限管理は実装されておらず、作成者ロールでのアクセスを前提としています。
    </p>
  </header>
</template>

<style scoped>
.app-header {
  background: #1a237e;
  color: white;
  padding: 1rem 2rem;
  margin-bottom: 2rem;
}

.app-header h1 {
  margin: 0;
  font-size: 1.5rem;
}

.mock-notice {
  margin: 0.5rem 0 0;
  font-size: 0.8rem;
  opacity: 0.8;
  background: rgba(255, 255, 255, 0.1);
  padding: 0.3rem 0.6rem;
  border-radius: 4px;
  display: inline-block;
}
</style>
