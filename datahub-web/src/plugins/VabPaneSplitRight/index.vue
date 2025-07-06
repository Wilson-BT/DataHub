<template>
  <vab-tabs layout="vertical" class="sheet-tabs" />
  <vab-pane-split class="pane-split-right" ratio="4/1" horizontal @resize="resize">
    <template #one>
      <div class="pane-split-up">
        <vab-editor class="vab-editor" v-model="editSql" />
      </div>
    </template>
    <template #two>
      <div class="pane-split-down">C</div>
    </template>
  </vab-pane-split>
</template>
<script setup lang="ts">
defineOptions({
  name: 'VabPaneSplitRight',
})
const editSql = ref('')

</script>
<style scoped lang="scss">

</style>
