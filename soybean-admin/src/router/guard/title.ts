import type { Router } from 'vue-router';
import { useTitle } from '@vueuse/core';
import { $t } from '@/locales';

const APP_TITLE = import.meta.env.VITE_APP_TITLE;

export function createDocumentTitleGuard(router: Router) {
  router.afterEach(to => {
    const { i18nKey, title } = to.meta;

    const pageTitle = i18nKey ? $t(i18nKey) : title;

    const documentTitle = pageTitle ? `${APP_TITLE} - ${pageTitle}` : APP_TITLE;

    useTitle(documentTitle);
  });
}
