<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import type { SelectOption, TreeSelectOption } from 'naive-ui';
import { fetchAddEmployee, fetchGetDepartmentTree, fetchUpdateEmployee } from '@/service/api';
import { $t } from '@/locales';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';

defineOptions({
  name: 'EmployeeOperateModal'
});

interface Props {
  /** the type of operation */
  operateType: NaiveUI.TableOperateType;
  /** the edit row data */
  rowData?: Api.SystemManage.Employee | null;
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
const { defaultRequiredRule, patternRules } = useFormRules();

const title = computed(() => (props.operateType === 'add' ? '新增员工' : '编辑员工'));

const sexOptions: CommonType.Option<Api.SystemManage.EmployeeSex, string>[] = [
  { label: '男', value: '1' },
  { label: '女', value: '2' }
];

const statusOptions: SelectOption[] = [
  { label: '有效', value: '1' },
  { label: '无效', value: '2' }
];

/** department tree options */
const departmentOptions = ref<TreeSelectOption[]>([]);

function toDepartmentOptions(nodes: Api.SystemManage.Department[]): TreeSelectOption[] {
  return nodes.map(node => ({
    label: node.name,
    key: node.id,
    children: node.children && node.children.length > 0 ? toDepartmentOptions(node.children) : undefined
  }));
}

async function loadDepartments() {
  const { data, error } = await fetchGetDepartmentTree();

  if (error) return;

  departmentOptions.value = toDepartmentOptions(data || []);
}

type Model = Api.SystemManage.EmployeeForm;

const model = ref(createDefaultModel());

function createDefaultModel(): Model {
  return {
    code: '',
    name: '',
    sex: '1',
    age: null,
    idcard: '',
    phone: '',
    email: '',
    departmentId: null,
    position: '',
    hireDate: null,
    status: '1',
    remark: ''
  };
}

type RuleKey = Extract<keyof Model, 'code' | 'name' | 'age' | 'phone'>;

const rules: Record<RuleKey, App.Global.FormRule> = {
  code: defaultRequiredRule,
  name: defaultRequiredRule,
  age: {
    type: 'number',
    min: 0,
    max: 150,
    message: '年龄需在 0 - 150 之间',
    trigger: ['input', 'blur']
  },
  phone: patternRules.phone
};

function handleInitModel() {
  model.value = createDefaultModel();

  if (props.operateType !== 'edit' || !props.rowData) return;

  const { code, name, sex, age, idcard, phone, email, departmentId, position, hireDate, status, remark } = props.rowData;

  Object.assign(model.value, {
    code,
    name,
    sex,
    age,
    idcard,
    phone,
    email,
    departmentId,
    position,
    hireDate,
    status,
    remark
  });
}

function handleHireDateUpdate(value: string | [string, string] | null) {
  model.value.hireDate = typeof value === 'string' ? value : null;
}

function closeModal() {
  visible.value = false;
}

async function handleSubmit() {
  await validate();

  const { error } =
    props.operateType === 'edit' && props.rowData
      ? await fetchUpdateEmployee(props.rowData.id, model.value)
      : await fetchAddEmployee(model.value);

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

onMounted(loadDepartments);

</script>

<template>
  <NModal v-model:show="visible" :title="title" preset="card" class="w-800px">
    <NScrollbar class="h-480px pr-20px">
      <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" :label-width="100">
        <NGrid responsive="screen" item-responsive>
          <NFormItemGi span="24 m:12" label="工号" path="code">
            <NInput v-model:value="model.code" placeholder="请输入工号" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="姓名" path="name">
            <NInput v-model:value="model.name" placeholder="请输入姓名" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="性别" path="sex">
            <NRadioGroup v-model:value="model.sex">
              <NRadio v-for="item in sexOptions" :key="item.value" :value="item.value" :label="item.label" />
            </NRadioGroup>
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="年龄" path="age">
            <NInputNumber v-model:value="model.age" class="w-full" :min="0" :max="150" placeholder="请输入年龄" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="身份证号" path="idcard">
            <NInput v-model:value="model.idcard" placeholder="请输入身份证号" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="手机号" path="phone">
            <NInput v-model:value="model.phone" placeholder="请输入手机号" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="邮箱" path="email">
            <NInput v-model:value="model.email" placeholder="请输入邮箱" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="部门" path="departmentId">
            <NTreeSelect
              v-model:value="model.departmentId"
              :options="departmentOptions"
              placeholder="请选择部门"
              clearable
              class="w-full"
            />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="职位" path="position">
            <NInput v-model:value="model.position" placeholder="请输入职位" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="入职日期" path="hireDate">
            <NDatePicker
              :formatted-value="model.hireDate ?? undefined"
              value-format="yyyy-MM-dd"
              type="date"
              clearable
              class="w-full"
              placeholder="请选择入职日期"
              @update:formatted-value="handleHireDateUpdate"
            />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="状态" path="status">
            <NSelect v-model:value="model.status" :options="statusOptions" placeholder="请选择状态" />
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
    </NScrollbar>
    <template #footer>
      <NSpace justify="end" :size="16">
        <NButton @click="closeModal">{{ $t('common.cancel') }}</NButton>
        <NButton type="primary" @click="handleSubmit">{{ $t('common.confirm') }}</NButton>
      </NSpace>
    </template>
  </NModal>
</template>

<style scoped></style>
