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

/** 分组节点在分组内按钮全选时自动勾选，保持与菜单树一致的级联表现 */
function expandChecks(ids: number[]): number[] {
  const checkedIds = new Set(ids);

  const walk = (nodes: Api.SystemManage.ButtonTree[]) => {
    for (const node of nodes) {
      if (!node.children?.length) continue;

      walk(node.children);

      const allChecked = node.children.every(child => checkedIds.has(child.id));
      if (allChecked) {
        checkedIds.add(node.id);
      } else {
        checkedIds.delete(node.id);
      }
    }
  };

  walk(rawTree.value);

  return [...checkedIds];
}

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

async function init() {
  await Promise.all([getAllButtons(), getChecks()]);

  checks.value = expandChecks(checks.value);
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
      cascade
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
