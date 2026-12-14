<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import type { SelectOption } from 'naive-ui';
import { fetchAddAccessDevice, fetchUpdateAccessDevice } from '@/service/api';
import { $t } from '@/locales';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';

defineOptions({
  name: 'AccessDeviceOperateModal'
});

interface Props {
  /** the type of operation */
  operateType: NaiveUI.TableOperateType;
  /** the edit row data */
  rowData?: Api.SystemManage.AccessDevice | null;
}

const props = defineProps<Props>();

interface Emits {
  (e: 'submitted'): void;
}

const emit = defineEmits<Emits>();

const visible = defineModel<boolean>('visible', {
  default: false
});

const { formRef, validate, restoreValidation } = useNaiveForm();
const { defaultRequiredRule } = useFormRules();

const title = computed(() => (props.operateType === 'add' ? '新增门禁' : '编辑门禁'));

const statusOptions: SelectOption[] = [
  { label: '启用', value: '1' },
  { label: '禁用', value: '2' }
];

type Model = Api.SystemManage.AccessDeviceForm;

const model = ref(createDefaultModel());

function createDefaultModel(): Model {
  return {
    name: '',
    location: '',
    status: '1',
    remark: ''
  };
}

const rules: Record<'name', App.Global.FormRule> = {
  name: defaultRequiredRule
};

function handleInitModel() {
  model.value = createDefaultModel();

  if (props.operateType !== 'edit' || !props.rowData) return;

  const { name, location, status, remark } = props.rowData;

  Object.assign(model.value, {
    name,
    location,
    status,
    remark
  });
}

function closeModal() {
  visible.value = false;
}

async function handleSubmit() {
  await validate();

  const { error } =
    props.operateType === 'edit' && props.rowData
      ? await fetchUpdateAccessDevice(props.rowData.id, model.value)
      : await fetchAddAccessDevice(model.value);

  if (error) return;

  window.$message?.success(props.operateType === 'edit' ? '修改成功' : '新增成功');
  closeModal();
  emit('submitted');
}

watch(visible, () => {
  if (visible.value) {
    handleInitModel();
    restoreValidation();
  }
});
</script>

<template>
  <NModal v-model:show="visible" :title="title" preset="card" class="w-600px">
    <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" :label-width="90">
      <NFormItem v-if="operateType === 'edit' && rowData" label="门禁长 ID">
        <NInput :value="rowData.deviceId" readonly />
      </NFormItem>
      <NFormItem label="门禁名称" path="name">
        <NInput v-model:value="model.name" placeholder="请输入门禁名称" />
      </NFormItem>
      <NFormItem label="安装位置" path="location">
        <NInput v-model:value="model.location" placeholder="请输入安装位置" />
      </NFormItem>
      <NFormItem label="状态" path="status">
        <NSelect v-model:value="model.status" :options="statusOptions" placeholder="请选择状态" />
      </NFormItem>
      <NFormItem label="备注" path="remark">
        <NInput
          v-model:value="model.remark"
          type="textarea"
          :autosize="{ minRows: 2, maxRows: 4 }"
          placeholder="请输入备注"
        />
      </NFormItem>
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
