<script setup lang="ts">
import { computed, shallowRef, watch } from 'vue';
import {
  fetchGetAllButtons,
  fetchGetRoleButtonAuth,
  fetchUpdateRoleButtonAuth
} from '@/service/api';
import { $t } from '@/locales';

defineOptions({
  name: 'ButtonAuthModal'
});

interface Props {
  /** the roleId */
  roleId: number;
}

const props = defineProps<Props>();

const visible = defineModel<boolean>('visible', {
  default: false
});

function closeModal() {
  visible.value = false;
}

const title = computed(() => $t('common.edit') + $t('page.manage.role.buttonAuth'));

const rawTree = shallowRef<Api.SystemManage.ButtonTree[]>([]);

function transformButtonTree(nodes: Api.SystemManage.ButtonTree[]): Api.SystemManage.ButtonTree[] {
  return nodes.map(node => ({
    ...node,
    label: node.i18nKey ? $t(node.i18nKey as App.I18n.I18nKey) : node.label,
    children: node.children?.length ? transformButtonTree(node.children) : undefined
  }));
}

const tree = computed(() => transformButtonTree(rawTree.value));

const checks = shallowRef<number[]>([]);

const loading = shallowRef(false);

async function getAllButtons() {
  const { error, data } = await fetchGetAllButtons();

  if (!error) {
    rawTree.value = data;
  }
}

async function getChecks() {
  const { error, data } = await fetchGetRoleButtonAuth(props.roleId);

  if (!error) {
    checks.value = data.buttonIds;
  }
}

async function handleSubmit() {
  loading.value = true;

  const { error } = await fetchUpdateRoleButtonAuth({
    roleId: props.roleId,
    buttonIds: checks.value.filter(id => id > 0)
  });

  loading.value = false;

  if (error) return;

  window.$message?.success($t('common.modifySuccess'));

  closeModal();
}

function init() {
  getAllButtons();
  getChecks();
}

watch(visible, val => {
  if (val) {
    init();
  }
});
</script>

<template>
  <NModal v-model:show="visible" :title="title" preset="card" class="w-480px">
    <NTree
      v-model:checked-keys="checks"
      :data="tree"
      key-field="id"
      block-line
      checkable
      expand-on-click
      virtual-scroll
      class="h-280px"
    />
    <template #footer>
      <NSpace justify="end">
        <NButton size="small" class="mt-16px" @click="closeModal">
          {{ $t('common.cancel') }}
        </NButton>
        <NButton type="primary" size="small" class="mt-16px" :loading="loading" @click="handleSubmit">
          {{ $t('common.confirm') }}
        </NButton>
      </NSpace>
    </template>
  </NModal>
</template>

<style scoped></style>
