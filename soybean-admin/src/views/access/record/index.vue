<script setup lang="tsx">
import { onMounted, ref } from 'vue';
import type { SelectOption } from 'naive-ui';
import { NButton, NPopconfirm, NTag } from 'naive-ui';
import { useBoolean } from '@sa/hooks';
import {
  fetchBatchDeleteAccessRecord,
  fetchDeleteAccessRecord,
  fetchGetAccessRecordList,
  fetchGetAllAccessDevices
} from '@/service/api';
import { $t } from '@/locales';
import { useAppStore } from '@/store/modules/app';
import { useAuth } from '@/hooks/business/auth';
import { defaultTransform, useNaivePaginatedTable } from '@/hooks/common/table';
import AccessRecordOperateModal from './modules/access-record-operate-modal.vue';

interface SearchParams {
  current: number;
  size: number;
  deviceId: string | null;
  keyword: string | null;
  result: string | null;
  direction: string | null;
  startDate: string | null;
  endDate: string | null;
}

const appStore = useAppStore();

const { hasAuth } = useAuth();

const { bool: modalVisible, setTrue: openModal } = useBoolean();

/** the checked row keys of table */
const checkedRowKeys = ref<number[]>([]);

const directionRecord: Record<Api.SystemManage.AccessDirection, string> = {
  '1': '进',
  '2': '出'
};

const resultRecord: Record<Api.SystemManage.AccessResult, string> = {
  '1': '成功',
  '2': '失败'
};

const resultOptions: SelectOption[] = [
  { label: '成功', value: '1' },
  { label: '失败', value: '2' }
];

const directionOptions: SelectOption[] = [
  { label: '进', value: '1' },
  { label: '出', value: '2' }
];

/** access device options */
const deviceOptions = ref<SelectOption[]>([]);

async function loadDevices() {
  const { data, error } = await fetchGetAllAccessDevices();

  if (error) return;

  deviceOptions.value = (data || []).map(device => ({ label: device.name, value: device.deviceId }));
}

const searchParams = ref<SearchParams>({
  current: 1,
  size: 10,
  deviceId: null,
  keyword: null,
  result: null,
  direction: null,
  startDate: null,
  endDate: null
});

const { columns, columnChecks, data, getData, getDataByPage, loading, mobilePagination } = useNaivePaginatedTable({
  api: () => fetchGetAccessRecordList(searchParams.value),
  transform: response => defaultTransform(response),
  onPaginationParamsChange: params => {
    searchParams.value.current = params.page ?? 1;
    searchParams.value.size = params.pageSize ?? 10;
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
      key: 'employeeCode',
      title: '工号',
      align: 'center',
      width: 110
    },
    {
      key: 'employeeName',
      title: '姓名',
      align: 'center',
      width: 100
    },
    {
      key: 'deviceName',
      title: '门禁设备',
      align: 'center',
      minWidth: 130
    },
    {
      key: 'deviceId',
      title: '门禁长 ID',
      align: 'center',
      width: 280,
      ellipsis: { tooltip: true }
    },
    {
      key: 'recordTime',
      title: '打卡时间',
      align: 'center',
      width: 180,
      render: row => (row.recordTime ? row.recordTime.replace('T', ' ').slice(0, 19) : null)
    },
    {
      key: 'direction',
      title: '出入方向',
      align: 'center',
      width: 90,
      render: row => {
        if (!row.direction) {
          return null;
        }

        const tagMap: Record<Api.SystemManage.AccessDirection, NaiveUI.ThemeColor> = {
          '1': 'success',
          '2': 'info'
        };

        return <NTag type={tagMap[row.direction]}>{directionRecord[row.direction]}</NTag>;
      }
    },
    {
      key: 'result',
      title: '通行结果',
      align: 'center',
      width: 90,
      render: row => {
        if (!row.result) {
          return null;
        }

        const tagMap: Record<Api.SystemManage.AccessResult, NaiveUI.ThemeColor> = {
          '1': 'success',
          '2': 'error'
        };

        return <NTag type={tagMap[row.result]}>{resultRecord[row.result]}</NTag>;
      }
    },
    {
      key: 'credential',
      title: '凭证号',
      align: 'center',
      width: 130
    },
    {
      key: 'remark',
      title: '备注',
      align: 'center',
      minWidth: 150,
      ellipsis: { tooltip: true }
    },
    {
      key: 'operate',
      title: $t('common.operate'),
      align: 'center',
      width: 100,
      render: row => (
        <div class="flex-center">
          {hasAuth('access_record:delete') && (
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
  openModal();
}

async function handleBatchDelete() {
  const { error } = await fetchBatchDeleteAccessRecord(checkedRowKeys.value.map(Number));

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  checkedRowKeys.value = [];

  await getData();
}

async function handleDelete(id: number) {
  const { error } = await fetchDeleteAccessRecord(id);

  if (error) return;

  window.$message?.success($t('common.deleteSuccess'));

  await getData();
}

function handleDateRangeUpdate(value: string | [string, string] | null) {
  if (Array.isArray(value)) {
    searchParams.value.startDate = value[0];
    searchParams.value.endDate = value[1];
  } else {
    searchParams.value.startDate = null;
    searchParams.value.endDate = null;
  }
}

function resetSearch() {
  searchParams.value.deviceId = null;
  searchParams.value.keyword = null;
  searchParams.value.result = null;
  searchParams.value.direction = null;
  searchParams.value.startDate = null;
  searchParams.value.endDate = null;

  getDataByPage();
}

function search() {
  getDataByPage();
}

onMounted(loadDevices);
</script>

<template>
  <div class="min-h-500px flex-col-stretch gap-16px overflow-hidden lt-sm:overflow-auto">
    <NCard :bordered="false" size="small" class="card-wrapper">
      <NCollapse>
        <NCollapseItem :title="$t('common.search')" name="access-record-search">
          <NForm :model="searchParams" label-placement="left" :label-width="80">
            <NGrid responsive="screen" item-responsive>
              <NFormItemGi span="24 s:12 m:6" label="门禁设备" path="deviceId" class="pr-24px">
                <NSelect v-model:value="searchParams.deviceId" :options="deviceOptions" placeholder="请选择门禁" clearable />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="人员" path="keyword" class="pr-24px">
                <NInput v-model:value="searchParams.keyword" placeholder="姓名 / 工号 / 凭证号" clearable />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="通行结果" path="result" class="pr-24px">
                <NSelect v-model:value="searchParams.result" :options="resultOptions" placeholder="请选择结果" clearable />
              </NFormItemGi>
              <NFormItemGi span="24 s:12 m:6" label="出入方向" path="direction" class="pr-24px">
                <NSelect v-model:value="searchParams.direction" :options="directionOptions" placeholder="请选择方向" clearable />
              </NFormItemGi>
              <NFormItemGi span="24 m:12" label="打卡日期" path="dateRange" class="pr-24px">
                <NDatePicker
                  type="daterange"
                  value-format="yyyy-MM-dd"
                  clearable
                  class="w-full"
                  @update:formatted-value="handleDateRangeUpdate"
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
    <NCard title="门禁记录" :bordered="false" size="small" class="card-wrapper sm:flex-1-hidden">
      <template #header-extra>
        <TableHeaderOperation
          v-model:columns="columnChecks"
          :disabled-delete="checkedRowKeys.length === 0"
          :loading="loading"
          @refresh="getData"
        >
          <template #default>
            <NButton v-if="hasAuth('access_record:add')" size="small" ghost type="primary" @click="handleAdd">
              <template #icon>
                <icon-ic-round-plus class="text-icon" />
              </template>
              新增打卡
            </NButton>
            <NPopconfirm v-if="hasAuth('access_record:delete')" @positive-click="handleBatchDelete">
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
      <AccessRecordOperateModal v-model:visible="modalVisible" @submitted="getDataByPage" />
    </NCard>
  </div>
</template>

<style scoped></style>
