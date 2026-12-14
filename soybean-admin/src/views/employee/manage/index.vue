<script setup lang="tsx">
import { ref } from 'vue';
import type { SelectOption } from 'naive-ui';
import { NButton, NPopconfirm, NTag } from 'naive-ui';
import { useBoolean } from '@sa/hooks';
import { fetchBatchDeleteEmployee, fetchDeleteEmployee, fetchGetEmployeeList } from '@/service/api';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';
import { useAuth } from '@/hooks/business/auth';
import { defaultTransform, useNaivePaginatedTable } from '@/hooks/common/table';
import EmployeeOperateModal from './modules/employee-operate-modal.vue';

const appStore = useAppStore();

const { hasAuth } = useAuth();

const { bool: modalVisible, setTrue: openModal } = useBoolean();

const operateType = ref<NaiveUI.TableOperateType>('add');

/** the editing employee data */
const editingData = ref<Api.SystemManage.Employee | null>(null);

/** the checked row keys of table */
const checkedRowKeys = ref<number[]>([]);

const sexRecord: Record<Api.SystemManage.EmployeeSex, string> = {
  '1': '男',
  '2': '女'
};

const statusRecord: Record<Api.Common.EnableStatus, string> = {
  '1': '有效',
  '2': '无效'
};

const statusOptions: SelectOption[] = [
  { label: '有效', value: '1' },
  { label: '无效', value: '2' }
];

const searchParams = ref<Api.SystemManage.EmployeeSearchParams>({
  current: 1,
  size: 10,
  keyword: null,
  status: null
});

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetEmployeeList(searchParams.value),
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
      key: 'code',
      title: '工号',
      align: 'center',
      width: 110
    },
    {
      key: 'name',
      title: '姓名',
      align: 'center',
      width: 100
    },
    {
      key: 'sex',
      title: '性别',
      align: 'center',
      width: 80,
      render: row => {
        if (!row.sex) {
          return null;
        }

        const tagMap: Record<Api.SystemManage.EmployeeSex, NaiveUI.ThemeColor> = {
          '1': 'primary',
          '2': 'error'
        };

        return <NTag type={tagMap[row.sex]}>{sexRecord[row.sex]}</NTag>;
      }
    },
    {
      key: 'age',
      title: '年龄',
      align: 'center',
      width: 70,
      render: row => row.age ?? null
    },
    {
      key: 'idcard',
      title: '身份证号',
      align: 'center',
      width: 190
    },
    {
      key: 'phone',
      title: '手机号',
      align: 'center',
      width: 130
    },
    {
      key: 'department',
      title: '部门',
      align: 'center',
      minWidth: 120
    },
    {
      key: 'position',
      title: '职位',
      align: 'center',
      minWidth: 120
    },
    {
      key: 'hireDate',
      title: '入职日期',
      align: 'center',
      width: 120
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
          {hasAuth('employee:edit') && (
            <NButton type="primary" ghost size="small" onClick={() => handleEdit(row)}>
              {$t('common.edit')}
            </NButton>
          )}
          {hasAuth('employee:delete') && (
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

function handleEdit(item: Api.SystemManage.Employee) {
  operateType.value = 'edit';
  editingData.value = { ...item };

  openModal();
}

async function handleBatchDelete() {
  const { error } = await fetchBatchDeleteEmployee(checkedRowKeys.value.map(Number));

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  checkedRowKeys.value = [];

  await getData();
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteEmployee(id);

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  await getData();
}

function resetSearch() {
  searchParams.value.keyword = null;
  searchParams.value.status = null;

  getDataByPage();
}

function search() {
  getDataByPage();
}
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <NCard :bordered="false" size="small" class="card-wrapper">
      <NCollapse>
        <NCollapseItem :title="$t('common.search')" name="employee-search">
          <NForm :model="searchParams" label-placement="left" :label-width="80">
            <NGrid responsive="screen" item-responsive>
              <NFormItemGi span="24 s:12 m:6" label="关键字" path="keyword" class="pr-24px">
                <NInput v-model:value="searchParams.keyword" placeholder="工号 / 姓名 / 手机号" clearable />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="是否有效" path="status" class="pr-24px">
                <NSelect
                  v-model:value="searchParams.status"
                  :options="statusOptions"
                  placeholder="请选择是否有效"
                  clearable
                />
              </NFormItemGi>
              <NFormItemGi span="24 m:12" class="pr-24px">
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
    <NCard title="员工管理" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          :disabled-delete="checkedRowKeys.length === 0"
          :loading="loading"
          @refresh="getData"
        >
          <template #default>
            <NButton v-if="hasAuth('employee:add')" size="small" ghost type="primary" @click="handleAdd">
              <template #icon>
                <icon-ic-round-plus class="text-icon" />
              </template>
              {{ $t('common.add') }}
            </NButton>
            <NPopconfirm v-if="hasAuth('employee:delete')" @positive-click="handleBatchDelete">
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
        :scroll-x="1600"
        :loading="loading"
        remote
        :row-key="row => row.id"
        :pagination="mobilePagination"
        class="sm:h-full"
      />
      <EmployeeOperateModal
        v-model:visible="modalVisible"
        :operate-type="operateType"
        :row-data="editingData"
        @submitted="getDataByPage"
      />
    </NCard>
  </div>
</template>

<style scoped></style>
