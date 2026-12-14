<script setup lang="ts">
defineOptions({
  name: 'EmployeeCard'
});
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <NCard title="员工卡管理" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <NEmpty description="空白页，待开发" class="mt-80px" />
    </NCard>
  </div>
</template>

<style scoped></style>
