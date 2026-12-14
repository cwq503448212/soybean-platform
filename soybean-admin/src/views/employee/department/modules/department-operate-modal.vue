<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import type { SelectOption, TreeSelectOption } from 'naive-ui';
import { fetchAddDepartment, fetchUpdateDepartment } from '@/service/api';
import { $t } from '@/locales';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';

defineOptions({
  name: 'DepartmentOperateModal'
});

interface Props {
  /** the type of operation */
  operateType: 'add' | 'addChild' | 'edit';
  /** the edit row data */
  rowData?: Api.SystemManage.Department | null;
  /** the department tree used by parent select */
  departmentTree: Api.SystemManage.Department[];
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

const title = computed(() => (props.operateType === 'edit' ? '编辑部门' : '新增部门'));

const statusOptions: SelectOption[] = [
  { label: '启用', value: '1' },
  { label: '禁用', value: '2' }
];

type Model = Api.SystemManage.DepartmentForm;

const model = ref(createDefaultModel());

function createDefaultModel(): Model {
  return {
    parentId: 0,
    name: '',
    code: '',
    leader: '',
    phone: '',
    order: 0,
    status: '1',
    remark: ''
  };
}

const rules: Record<'name', App.Global.FormRule> = {
  name: defaultRequiredRule
};

/** the parent department options, the current department and its descendants are excluded */
const parentOptions = computed<TreeSelectOption[]>(() => toOptions(props.departmentTree, props.operateType === 'edit' ? props.rowData?.id : undefined));

function toOptions(nodes: Api.SystemManage.Department[], excludeId?: number): TreeSelectOption[] {
  return nodes
    .filter(node => node.id !== excludeId)
    .map(node => ({
      label: node.name,
      key: node.id,
      children: node.children && node.children.length > 0 ? toOptions(node.children, excludeId) : undefined
    }));
}

function handleInitModel() {
  model.value = createDefaultModel();

  if (props.operateType === 'addChild' && props.rowData) {
    model.value.parentId = props.rowData.id;

    return;
  }

  if (props.operateType !== 'edit' || !props.rowData) return;

  const { parentId, name, code, leader, phone, order, status, remark } = props.rowData;

  Object.assign(model.value, {
    parentId,
    name,
    code,
    leader,
    phone,
    order,
    status,
    remark
  });
}

function closeModal() {
  visible.value = false;
}

async function handleSubmit() {
  await validate();

  const payload: Api.SystemManage.DepartmentForm = {
    ...model.value,
    parentId: model.value.parentId ?? 0
  };

  const { error } =
    props.operateType === 'edit' && props.rowData
      ? await fetchUpdateDepartment(props.rowData.id, payload)
      : await fetchAddDepartment(payload);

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
      <NFormItem label="部门名称" path="name">
        <NInput v-model:value="model.name" placeholder="请输入部门名称" />
      </NFormItem>
      <NFormItem label="上级部门" path="parentId">
        <NTreeSelect
          v-model:value="model.parentId"
          :options="parentOptions"
          placeholder="不选择则为顶级部门"
          clearable
          class="w-full"
        />
      </NFormItem>
      <NFormItem label="部门编码" path="code">
        <NInput v-model:value="model.code" placeholder="请输入部门编码" />
      </NFormItem>
      <NFormItem label="负责人" path="leader">
        <NInput v-model:value="model.leader" placeholder="请输入负责人" />
      </NFormItem>
      <NFormItem label="联系电话" path="phone">
        <NInput v-model:value="model.phone" placeholder="请输入联系电话" />
      </NFormItem>
      <NFormItem label="排序" path="order">
        <NInputNumber v-model:value="model.order" class="w-full" :min="0" placeholder="请输入排序" />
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
