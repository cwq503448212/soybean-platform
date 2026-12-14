<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import type { SelectOption, TreeSelectOption } from 'naive-ui';
import { fetchAddDrug, fetchGetDrugCategoryTree, fetchUpdateDrug } from '@/service/api';
import { $t } from '@/locales';
import { useFormRules, useNaiveForm } from '@/hooks/common/form';

defineOptions({
  name: 'DrugOperateModal'
});

interface Props {
  /** the type of operation */
  operateType: NaiveUI.TableOperateType;
  /** the edit row data */
  rowData?: Api.SystemManage.Drug | null;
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

const title = computed(() => (props.operateType === 'add' ? '新增药品' : '编辑药品'));

const dosageFormOptions: SelectOption[] = [
  { label: '片剂', value: '片剂' },
  { label: '胶囊', value: '胶囊' },
  { label: '颗粒剂', value: '颗粒剂' },
  { label: '口服液', value: '口服液' },
  { label: '注射液', value: '注射液' },
  { label: '软膏', value: '软膏' },
  { label: '滴眼液', value: '滴眼液' },
  { label: '喷雾剂', value: '喷雾剂' },
  { label: '其他', value: '其他' }
];

const unitOptions: SelectOption[] = [
  { label: '盒', value: '盒' },
  { label: '瓶', value: '瓶' },
  { label: '支', value: '支' },
  { label: '袋', value: '袋' },
  { label: '板', value: '板' },
  { label: '片', value: '片' }
];

const prescriptionOptions: CommonType.Option<Api.SystemManage.DrugPrescriptionType, string>[] = [
  { label: '处方药', value: '1' },
  { label: '非处方药', value: '2' }
];

const statusOptions: SelectOption[] = [
  { label: '启用', value: '1' },
  { label: '停用', value: '2' }
];

/** drug category tree options */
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

type Model = Api.SystemManage.DrugForm;

const model = ref(createDefaultModel());

function createDefaultModel(): Model {
  return {
    drugCode: '',
    name: '',
    commonName: '',
    categoryId: null,
    dosageForm: null,
    spec: '',
    unit: null,
    manufacturer: '',
    approvalNo: '',
    prescriptionType: '1',
    price: null,
    status: '1',
    remark: ''
  };
}

type RuleKey = Extract<keyof Model, 'drugCode' | 'name' | 'categoryId'>;

const rules: Record<RuleKey, App.Global.FormRule> = {
  drugCode: defaultRequiredRule,
  name: defaultRequiredRule,
  categoryId: defaultRequiredRule
};

function handleInitModel() {
  model.value = createDefaultModel();

  if (props.operateType !== 'edit' || !props.rowData) return;

  const {
    drugCode,
    name,
    commonName,
    categoryId,
    dosageForm,
    spec,
    unit,
    manufacturer,
    approvalNo,
    prescriptionType,
    price,
    status,
    remark
  } = props.rowData;

  Object.assign(model.value, {
    drugCode,
    name,
    commonName,
    categoryId,
    dosageForm,
    spec,
    unit,
    manufacturer,
    approvalNo,
    prescriptionType,
    price,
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
      ? await fetchUpdateDrug(props.rowData.id, model.value)
      : await fetchAddDrug(model.value);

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

onMounted(loadCategories);
</script>

<template>
  <NModal v-model:show="visible" :title="title" preset="card" class="w-800px">
    <NScrollbar class="h-480px pr-20px">
      <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" :label-width="100">
        <NGrid responsive="screen" item-responsive>
          <NFormItemGi span="24 m:12" label="药品编码" path="drugCode">
            <NInput v-model:value="model.drugCode" placeholder="请输入药品编码" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="药品名称" path="name">
            <NInput v-model:value="model.name" placeholder="请输入药品名称" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="通用名" path="commonName">
            <NInput v-model:value="model.commonName" placeholder="请输入通用名" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="所属分类" path="categoryId">
            <NTreeSelect
              v-model:value="model.categoryId"
              :options="categoryOptions"
              placeholder="请选择分类"
              clearable
              class="w-full"
            />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="剂型" path="dosageForm">
            <NSelect
              v-model:value="model.dosageForm"
              :options="dosageFormOptions"
              placeholder="请选择剂型"
              clearable
            />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="规格" path="spec">
            <NInput v-model:value="model.spec" placeholder="例如 0.5g*24片" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="单位" path="unit">
            <NSelect v-model:value="model.unit" :options="unitOptions" placeholder="请选择单位" clearable />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="生产厂家" path="manufacturer">
            <NInput v-model:value="model.manufacturer" placeholder="请输入生产厂家" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="批准文号" path="approvalNo">
            <NInput v-model:value="model.approvalNo" placeholder="请输入批准文号" />
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="处方类型" path="prescriptionType">
            <NRadioGroup v-model:value="model.prescriptionType">
              <NRadio
                v-for="item in prescriptionOptions"
                :key="item.value"
                :value="item.value"
                :label="item.label"
              />
            </NRadioGroup>
          </NFormItemGi>
          <NFormItemGi span="24 m:12" label="参考单价" path="price">
            <NInputNumber
              v-model:value="model.price"
              class="w-full"
              :min="0"
              :precision="2"
              placeholder="请输入参考单价"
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
