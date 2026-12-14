import { request } from '../request';

/** get drug category tree */
export function fetchGetDrugCategoryTree() {
  return request<Api.SystemManage.DrugCategory[]>({
    url: '/drugManage/getDrugCategoryTree',
    method: 'get'
  });
}

/** add drug category */
export function fetchAddDrugCategory(data: Api.SystemManage.DrugCategoryForm) {
  return request({
    url: '/drugManage/addDrugCategory',
    method: 'post',
    data
  });
}

/**
 * update drug category
 *
 * @param id drug category id
 * @param data drug category form
 */
export function fetchUpdateDrugCategory(id: number, data: Api.SystemManage.DrugCategoryForm) {
  return request({
    url: `/drugManage/updateDrugCategory/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete drug category
 *
 * @param id drug category id
 */
export function fetchDeleteDrugCategory(id: number) {
  return request({
    url: `/drugManage/deleteDrugCategory/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete drug category
 *
 * @param ids drug category ids
 */
export function fetchBatchDeleteDrugCategory(ids: number[]) {
  return request({
    url: '/drugManage/batchDeleteDrugCategory',
    method: 'post',
    data: ids
  });
}

/** get drug list */
export function fetchGetDrugList(params?: Api.SystemManage.DrugSearchParams) {
  return request<Api.SystemManage.DrugList>({
    url: '/drugManage/getDrugList',
    method: 'get',
    params
  });
}

/** add drug */
export function fetchAddDrug(data: Api.SystemManage.DrugForm) {
  return request({
    url: '/drugManage/addDrug',
    method: 'post',
    data
  });
}

/**
 * update drug
 *
 * @param id drug id
 * @param data drug form
 */
export function fetchUpdateDrug(id: number, data: Api.SystemManage.DrugForm) {
  return request({
    url: `/drugManage/updateDrug/${id}`,
    method: 'put',
    data
  });
}

/**
 * delete drug
 *
 * @param id drug id
 */
export function fetchDeleteDrug(id: number) {
  return request({
    url: `/drugManage/deleteDrug/${id}`,
    method: 'delete'
  });
}

/**
 * batch delete drug
 *
 * @param ids drug ids
 */
export function fetchBatchDeleteDrug(ids: number[]) {
  return request({
    url: '/drugManage/batchDeleteDrug',
    method: 'post',
    data: ids
  });
}
