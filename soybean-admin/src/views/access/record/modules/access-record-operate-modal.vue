<script setup lang="ts">
import { ref, watch } from 'vue';
import type { SelectOption } from 'naive-ui';
import { fetchAddAccessRecord, fetchGetAllAccessDevices, fetchGetEmployeeList } from '@/service/api';
import { $t } from '@/locales';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';

defineOptions({
  name: 'AccessRecordOperateModal'
});

interface Emits {
  (e: 'submitted'): void;
}

const emit = defineEmits<Emits>();

const visible = defineModel<boolean>('visible', {
  default: false
});

const { formRef, validate, restoreValidation } = useNaiveForm();
const { defaultRequiredRule } = useFormRules();

const deviceOptions = ref<SelectOption[]>([]);

const employeeOptions = ref<SelectOption[]>([]);

const directionOptions: CommonType.Option<Api.SystemManage.AccessDirection, string>[] = [
  { label: '进', value: '1' },
  { label: '出', value: '2' }
];

const resultOptions: SelectOption[] = [
  { label: '成功', value: '1' },
  { label: '失败', value: '2' }
];

function formatNow() {
  const now = new Date();
  const pad = (value: number) => String(value).padStart(2, '0');

  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
}

const model = ref<Api.SystemManage.AccessRecordForm>(createDefaultModel());

function createDefaultModel(): Api.SystemManage.AccessRecordForm {
  return {
    deviceId: '',
    employeeId: null,
    recordTime: formatNow(),
    direction: '1',
    result: '1',
    credential: '',
    remark: ''
  };
}

const rules: Record<'deviceId' | 'employeeId', App.Global.FormRule> = {
  deviceId: defaultRequiredRule,
  employeeId: {
    type: 'number',
    required: true,
    message: '请选择打卡员工',
    trigger: ['blur', 'change']
  }
};

async function loadOptions() {
  const [deviceResult, employeeResult] = await Promise.all([
    fetchGetAllAccessDevices(),
    fetchGetEmployeeList({ current: 1, size: 100, keyword: null, status: null })
  ]);

  deviceOptions.value = (deviceResult.data || []).map(device => ({ label: device.name, value: device.deviceId }));

  employeeOptions.value = (employeeResult.data?.records || []).map(employee => ({
    label: `${employee.code} - ${employee.name}`,
    value: employee.id
  }));
}

function handleRecordTimeUpdate(value: string | [string, string] | null) {
  model.value.recordTime = typeof value === 'string' ? value : null;
}

function closeModal() {
  visible.value = false;
}

async function handleSubmit() {
  await validate();

  const payload: Api.SystemManage.AccessRecordForm = {
    ...model.value,
    recordTime: model.value.recordTime ? model.value.recordTime.replace(' ', 'T') : null
  };

  const { error } = await fetchAddAccessRecord(payload);

  if (error) return;

  window.$message?.success('新增成功');
  closeModal();
  emit('submitted');
}

watch(visible, () => {
  if (visible.value) {
    model.value = createDefaultModel();
    restoreValidation();
    loadOptions();
  }
});
</script>

<template>
  <NModal v-model:show="visible" title="新增打卡记录" preset="card" class="w-700px">
    <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" :label-width="90">
      <NGrid responsive="screen" item-responsive>
        <NFormItemGi span="24 m:12" label="门禁设备" path="deviceId">
          <NSelect v-model:value="model.deviceId" :options="deviceOptions" placeholder="请选择门禁设备" />
        </NFormItemGi>
        <NFormItemGi span="24 m:12" label="打卡员工" path="employeeId">
          <NSelect v-model:value="model.employeeId" :options="employeeOptions" placeholder="请选择打卡员工" filterable />
        </NFormItemGi>
        <NFormItemGi span="24 m:12" label="打卡时间" path="recordTime">
          <NDatePicker
            :formatted-value="model.recordTime ?? undefined"
            value-format="yyyy-MM-dd HH:mm:ss"
            type="datetime"
            clearable
            class="w-full"
            placeholder="请选择打卡时间"
            @update:formatted-value="handleRecordTimeUpdate"
          />
        </NFormItemGi>
        <NFormItemGi span="24 m:12" label="出入方向" path="direction">
          <NRadioGroup v-model:value="model.direction">
            <NRadio v-for="item in directionOptions" :key="item.value" :value="item.value" :label="item.label" />
          </NRadioGroup>
        </NFormItemGi>
        <NFormItemGi span="24 m:12" label="通行结果" path="result">
          <NSelect v-model:value="model.result" :options="resultOptions" placeholder="请选择通行结果" />
        </NFormItemGi>
        <NFormItemGi span="24 m:12" label="凭证号" path="credential">
          <NInput v-model:value="model.credential" placeholder="卡号 / 工号等" />
        </NFormItemGi>
        <NFormItemGi span="24" label="备注" path="remark">
          <NInput
            v-model:value="model.remark"
            type="textarea"
            :autosize="{ minRows: 2, maxRows: 4 }"
            placeholder="请输入备注"
          />
        </NFormItemGi>
      </NGrid>
    </NForm>
    <template #footer>
      <NSpace justify="end" :size="16">
        <NButton @click="closeModal">{{ $t('common.cancel') }}</NButton>
        <NButton type="primary" @click="handleSubmit">{{ $t('common.confirm') }}</NButton>
      </NSpace>
    </template>
  </NModal>
</template>

<style scoped></style>
