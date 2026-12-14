<script setup lang="tsx">
import { onMounted, ref } from 'vue';
import type { SelectOption, TreeSelectOption } from 'naive-ui';
import { NButton, NPopconfirm, NTag } from 'naive-ui';
import { useBoolean } from '@sa/hooks';
import {
  fetchBatchDeleteDrug,
  fetchDeleteDrug,
  fetchGetDrugCategoryTree,
  fetchGetDrugList
} from '@/service/api';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';
import { useAuth } from '@/hooks/business/auth';
import { defaultTransform, useNaivePaginatedTable } from '@/hooks/common/table';
import DrugOperateModal from './modules/drug-operate-modal.vue';

const appStore = useAppStore();

const { hasAuth } = useAuth();

const { bool: modalVisible, setTrue: openModal } = useBoolean();

const operateType = ref<NaiveUI.TableOperateType>('add');

/** the editing drug data */
const editingData = ref<Api.SystemManage.Drug | null>(null);

/** the checked row keys of table */
const checkedRowKeys = ref<number[]>([]);

const prescriptionRecord: Record<Api.SystemManage.DrugPrescriptionType, string> = {
  '1': '处方药',
  '2': '非处方药'
};

const statusRecord: Record<Api.Common.EnableStatus, string> = {
  '1': '启用',
  '2': '停用'
};

const prescriptionOptions: SelectOption[] = [
  { label: '处方药', value: '1' },
  { label: '非处方药', value: '2' }
];

const statusOptions: SelectOption[] = [
  { label: '启用', value: '1' },
  { label: '停用', value: '2' }
];

/** drug category tree options used by search form */
const categoryOptions = ref<TreeSelectOption[]>([]);

function toCategoryOptions(nodes: Api.SystemManage.DrugCategory[]): TreeSelectOption[] {
  return nodes.map(node => ({
    label: node.name,
    key: node.id,
    children: node.children && node.children.length > 0 ? toCategoryOptions(node.children) : undefined
  }));
}

async function loadCategories() {
  const { data, error } = await fetchGetDrugCategoryTree();

  if (error) return;

  categoryOptions.value = toCategoryOptions(data || []);
}

const searchParams = ref<Api.SystemManage.DrugSearchParams>({
  current: 1,
  size: 10,
  keyword: null,
  categoryId: null,
  prescriptionType: null,
  status: null
});

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetDrugList(searchParams.value),
  transform: response => defaultTransform(response),
  onPaginationParamsChange: params => {
    searchParams.value.current = params.page;
    searchParams.value.size = params.pageSize;
  },
  columns: () => [
    {
      type: 'selection',
      align: 'center',
      width: 48
    },
    {
      key: 'index',
      title: $t('common.index'),
      align: 'center',
      width: 64,
      render: (_, index) => index + 1
    },
    {
      key: 'drugCode',
      title: '药品编码',
      align: 'center',
      width: 120
    },
    {
      key: 'name',
      title: '药品名称',
      align: 'center',
      minWidth: 160
    },
    {
      key: 'commonName',
      title: '通用名',
      align: 'center',
      minWidth: 140
    },
    {
      key: 'category',
      title: '所属分类',
      align: 'center',
      minWidth: 120
    },
    {
      key: 'status',
      title: '状态',
      align: 'center',
      width: 90,
      render: row => {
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
      key: 'dosageForm',
      title: '剂型',
      align: 'center',
      width: 100
    },
    {
      key: 'spec',
      title: '规格',
      align: 'center',
      minWidth: 140
    },
    {
      key: 'unit',
      title: '单位',
      align: 'center',
      width: 80
    },
    {
      key: 'prescriptionType',
      title: '处方类型',
      align: 'center',
      width: 110,
      render: row => {
        if (!row.prescriptionType) {
          return null;
        }

        const tagMap: Record<Api.SystemManage.DrugPrescriptionType, NaiveUI.ThemeColor> = {
          '1': 'warning',
          '2': 'primary'
        };

        return <NTag type={tagMap[row.prescriptionType]}>{prescriptionRecord[row.prescriptionType]}</NTag>;
      }
    },
    {
      key: 'manufacturer',
      title: '生产厂家',
      align: 'center',
      minWidth: 180,
      ellipsis: { tooltip: true }
    },
    {
      key: 'approvalNo',
      title: '批准文号',
      align: 'center',
      minWidth: 160
    },
    {
      key: 'price',
      title: '参考单价',
      align: 'center',
      width: 110,
      render: row => (row.price === null || row.price === undefined ? null : `¥${Number(row.price).toFixed(2)}`)
    },
    {
      key: 'remark',
      title: '备注',
      align: 'center',
      minWidth: 160,
      ellipsis: { tooltip: true }
    },
    {
      key: 'operate',
      title: $t('common.operate'),
      align: 'center',
      width: 140,
      render: row => (
        <div class="flex-center gap-8px">
          {hasAuth('drug:edit') && (
            <NButton type="primary" ghost size="small" onClick={() => handleEdit(row)}>
              {$t('common.edit')}
            </NButton>
          )}
          {hasAuth('drug:delete') && (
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
  ]
});

function handleAdd() {
  operateType.value = 'add';
  editingData.value = null;

  openModal();
}

function handleEdit(item: Api.SystemManage.Drug) {
  operateType.value = 'edit';
  editingData.value = { ...item };

  openModal();
}

async function handleBatchDelete() {
  const { error } = await fetchBatchDeleteDrug(checkedRowKeys.value.map(Number));

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  checkedRowKeys.value = [];

  await getData();
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteDrug(id);

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  await getData();
}

function resetSearch() {
  searchParams.value.keyword = null;
  searchParams.value.categoryId = null;
  searchParams.value.prescriptionType = null;
  searchParams.value.status = null;

  getDataByPage();
}

function search() {
  getDataByPage();
}

onMounted(loadCategories);
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <NCard :bordered="false" size="small" class="card-wrapper">
      <NCollapse>
        <NCollapseItem :title="$t('common.search')" name="drug-search">
          <NForm :model="searchParams" label-placement="left" :label-width="80">
            <NGrid responsive="screen" item-responsive>
              <NFormItemGi span="24 s:12 m:6" label="关键字" path="keyword" class="pr-24px">
                <NInput
                  v-model:value="searchParams.keyword"
                  placeholder="编码 / 名称 / 通用名 / 厂家"
                  clearable
                />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="所属分类" path="categoryId" class="pr-24px">
                <NTreeSelect
                  v-model:value="searchParams.categoryId"
                  :options="categoryOptions"
                  placeholder="请选择分类"
                  clearable
                  class="w-full"
                />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="处方类型" path="prescriptionType" class="pr-24px">
                <NSelect
                  v-model:value="searchParams.prescriptionType"
                  :options="prescriptionOptions"
                  placeholder="请选择处方类型"
                  clearable
                />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="状态" path="status" class="pr-24px">
                <NSelect
                  v-model:value="searchParams.status"
                  :options="statusOptions"
                  placeholder="请选择状态"
                  clearable
                />
              </NFormItemGi>
              <NFormItemGi span="24" class="pr-24px">
                <NSpace class="w-full" justify="end">
                  <NButton @click="resetSearch">
                    <template #icon>
                      <icon-ic-round-refresh class="text-icon" />
                    </template>
                    {{ $t('common.reset') }}
                  </NButton>
                  <NButton type="primary" ghost @click="search">
                    <template #icon>
                      <icon-ic-round-search class="text-icon" />
                    </template>
                    {{ $t('common.search') }}
                  </NButton>
                </NSpace>
              </NFormItemGi>
            </NGrid>
          </NForm>
        </NCollapseItem>
      </NCollapse>
    </NCard>
    <NCard title="药品档案" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          :disabled-delete="checkedRowKeys.length === 0"
          :loading="loading"
          @refresh="getData"
        >
          <template #default>
            <NButton v-if="hasAuth('drug:add')" size="small" ghost type="primary" @click="handleAdd">
              <template #icon>
                <icon-ic-round-plus class="text-icon" />
              </template>
              {{ $t('common.add') }}
            </NButton>
            <NPopconfirm v-if="hasAuth('drug:delete')" @positive-click="handleBatchDelete">
              <template #trigger>
                <NButton size="small" ghost type="error" :disabled="checkedRowKeys.length === 0">
                  <template #icon>
                    <icon-ic-round-delete class="text-icon" />
                  </template>
                  {{ $t('common.batchDelete') }}
                </NButton>
              </template>
              {{ $t('common.confirmDelete') }}
            </NPopconfirm>
          </template>
        </TableHeaderOperation>
      </template>
      <NDataTable
        v-model:checked-row-keys="checkedRowKeys"
        :columns="columns"
        :data="data"
        size="small"
        :flex-height="!appStore.isMobile"
        :scroll-x="1900"
        :loading="loading"
        remote
        :row-key="row => row.id"
        :pagination="mobilePagination"
        class="sm:h-full"
      />
      <DrugOperateModal
        v-model:visible="modalVisible"
        :operate-type="operateType"
        :row-data="editingData"
        @submitted="getDataByPage"
      />
    </NCard>
  </div>
</template>

<style scoped></style>
