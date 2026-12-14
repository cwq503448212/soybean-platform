<script setup lang="tsx">
import { onMounted, ref } from 'vue';
import { NButton, NPopconfirm, NTag } from 'naive-ui';
import { useBoolean } from '@sa/hooks';
import { fetchDeleteDict, fetchGetDictTree } from '@/service/api';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';
import { useAuth } from '@/hooks/business/auth';
import DictOperateModal from './modules/dict-operate-modal.vue';

const appStore = useAppStore();

const { hasAuth } = useAuth();

const { bool: modalVisible, setTrue: openModal } = useBoolean();

const loading = ref(false);

/** the dict tree data */
const data = ref<Api.SystemManage.Dict[]>([]);

const operateType = ref<'add' | 'addChild' | 'edit'>('add');

/** the editing dict data */
const editingData = ref<Api.SystemManage.Dict | null>(null);

const statusRecord: Record<Api.Common.EnableStatus, string> = {
  '1': '启用',
  '2': '禁用'
};

async function getData() {
  loading.value = true;

  const { data: tree, error } = await fetchGetDictTree();

  loading.value = false;

  if (error) return;

  data.value = tree || [];
}

const columns = [
  {
    key: 'name',
    title: '字典名称',
    align: 'left' as const,
    minWidth: 180
  },
  {
    key: 'code',
    title: '字典编码',
    align: 'center' as const,
    width: 140
  },
  {
    key: 'value',
    title: '字典值',
    align: 'center' as const,
    width: 140
  },
  {
    key: 'order',
    title: '排序',
    align: 'center' as const,
    width: 80
  },
  {
    key: 'status',
    title: '状态',
    align: 'center' as const,
    width: 90,
    render: (row: Api.SystemManage.Dict) => {
      if (!row.status) {
        return null;
      }

      const tagMap: Record<Api.Common.EnableStatus, NaiveUI.ThemeColor> = {
        '1': 'success',
        '2': 'warning'
      };

      return <NTag type={tagMap[row.status]}>{statusRecord[row.status]}</NTag>;
    }
  },
  {
    key: 'remark',
    title: '备注',
    align: 'center' as const,
    minWidth: 160,
    ellipsis: { tooltip: true }
  },
  {
    key: 'operate',
    title: $t('common.operate'),
    align: 'center' as const,
    width: 230,
    render: (row: Api.SystemManage.Dict) => (
      <div class="flex-center gap-8px">
        {hasAuth('dict:add') && (
          <NButton type="primary" ghost size="small" onClick={() => handleAddChild(row)}>
            新增子字典
          </NButton>
        )}
        {hasAuth('dict:edit') && (
          <NButton type="primary" ghost size="small" onClick={() => handleEdit(row)}>
            {$t('common.edit')}
          </NButton>
        )}
        {hasAuth('dict:delete') && (
          <NPopconfirm onPositiveClick={() => handleDelete(row.id)}>
            {{
              default: () => $t('common.confirmDelete'),
              trigger: () => (
                <NButton type="error" ghost size="small">
                  {$t('common.delete')}
                </NButton>
              )
            }}
          </NPopconfirm>
        )}
      </div>
    )
  }
];

function handleAdd() {
  operateType.value = 'add';
  editingData.value = null;

  openModal();
}

function handleAddChild(item: Api.SystemManage.Dict) {
  operateType.value = 'addChild';
  editingData.value = { ...item };

  openModal();
}

function handleEdit(item: Api.SystemManage.Dict) {
  operateType.value = 'edit';
  editingData.value = { ...item };

  openModal();
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteDict(id);

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  await getData();
}

onMounted(getData);
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <NCard title="字典管理" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation :loading="loading" @refresh="getData">
          <template #default>
            <NButton v-if="hasAuth('dict:add')" size="small" ghost type="primary" @click="handleAdd">
              <template #icon>
                <icon-ic-round-plus class="text-icon" />
              </template>
              {{ $t('common.add') }}
            </NButton>
          </template>
        </TableHeaderOperation>
      </template>
      <NDataTable
        :columns="columns"
        :data="data"
        size="small"
        :flex-height="!appStore.isMobile"
        :scroll-x="1100"
        :loading="loading"
        :row-key="row => row.id"
        default-expand-all
        :pagination="false"
        class="sm:h-full"
      />
      <DictOperateModal
        v-model:visible="modalVisible"
        :operate-type="operateType"
        :row-data="editingData"
        :dict-tree="data"
        @submitted="getData"
      />
    </NCard>
  </div>
</template>

<style scoped></style>
