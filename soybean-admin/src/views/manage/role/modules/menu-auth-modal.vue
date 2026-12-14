<script setup lang="ts">
import { computed, shallowRef, watch } from 'vue';
import {
  fetchGetAllPages,
  fetchGetMenuTree,
  fetchGetRoleMenuAuth,
  fetchUpdateRoleMenuAuth
} from '@/service/api';
import { $t } from '@/locales';

defineOptions({
  name: 'MenuAuthModal'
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

const title = computed(() => $t('common.edit') + $t('page.manage.role.menuAuth'));

/** home route name of the role */
const home = shallowRef('');

const pages = shallowRef<string[]>([]);

const pageSelectOptions = computed(() => {
  const opts: CommonType.Option[] = pages.value.map(page => ({
    label: page,
    value: page
  }));

  return opts;
});

const rawTree = shallowRef<Api.SystemManage.MenuTree[]>([]);

function transformMenuTree(nodes: Api.SystemManage.MenuTree[]): Api.SystemManage.MenuTree[] {
  return nodes.map(node => ({
    ...node,
    label: node.i18nKey ? $t(node.i18nKey as App.I18n.I18nKey) : node.label,
    children: node.children?.length ? transformMenuTree(node.children) : undefined
  }));
}

const tree = computed(() => transformMenuTree(rawTree.value));

const checks = shallowRef<number[]>([]);

/**
 * 父级菜单的勾选状态由子菜单决定：子菜单全选时自动勾选父级，
 * 避免只取消父级、子菜单仍勾选导致菜单继续出现
 */
function expandChecks(ids: number[]): number[] {
  const checkedIds = new Set(ids);

  const walk = (nodes: Api.SystemManage.MenuTree[]) => {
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

async function getAuth() {
  const { error, data } = await fetchGetRoleMenuAuth(props.roleId);

  if (!error) {
    checks.value = data.menuIds;
    home.value = data.home;
  }
}

async function getPages() {
  const { error, data } = await fetchGetAllPages();

  if (!error) {
    pages.value = data;
  }
}

async function getTree() {
  const { error, data } = await fetchGetMenuTree();

  if (!error) {
    rawTree.value = data;
  }
}

async function handleSubmit() {
  loading.value = true;

  const { error } = await fetchUpdateRoleMenuAuth({
    roleId: props.roleId,
    menuIds: checks.value,
    home: home.value
  });

  loading.value = false;

  if (error) return;

  window.$message?.success($t('common.modifySuccess'));

  closeModal();
}

async function init() {
  await Promise.all([getAuth(), getPages(), getTree()]);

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
    <div class="flex-y-center gap-16px pb-12px">
      <div>{{ $t('page.manage.menu.home') }}</div>
      <NSelect v-model:value="home" :options="pageSelectOptions" size="small" class="w-160px" />
    </div>
    <NTree
      v-model:checked-keys="checks"
      :data="tree"
      key-field="id"
      checkable
      cascade
      expand-on-click
      virtual-scroll
      block-line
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
