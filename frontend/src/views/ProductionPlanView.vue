<template>
  <section class="page">
    <h2>{{ t('plan.title') }}</h2>

    <div class="card">
      <button
        type="button"
        @click="loadPlan"
        :disabled="loading"
      >
        <span v-if="loading">{{ t('plan.loading') || 'Loading...' }}</span>
        <span v-else>{{ t('plan.calculate') }}</span>
      </button>
      <p v-if="error" class="error">
        {{ error }}
      </p>
    </div>

    <div v-if="items.length" class="card card--table">
      <table>
        <thead>
          <tr>
            <th>{{ t('plan.product') }}</th>
            <th>{{ t('plan.unitPrice') }}</th>
            <th>{{ t('plan.quantity') }}</th>
            <th>{{ t('plan.totalValue') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.productId">
            <td>
              {{ item.productCode }} - {{ item.productName }}
              <ul v-if="item.materials && item.materials.length">
                <li
                  v-for="m in item.materials"
                  :key="`${item.productId}-${m.rawMaterialId}`"
                >
                  {{ m.rawMaterialCode }} - {{ m.rawMaterialName }}
                  ({{ m.quantityPerUnit }} / {{ t('plan.perUnit') || 'per unit' }})
                </li>
              </ul>
            </td>
            <td>{{ formatMoney(item.unitPrice) }}</td>
            <td>{{ item.quantityToProduce }}</td>
            <td>{{ formatMoney(item.totalValue) }}</td>
          </tr>
        </tbody>
      </table>

      <p class="overall-total">
        {{ t('plan.overallTotal') }}:
        <strong>{{ formatMoney(overallTotal) }}</strong>
      </p>
    </div>

    <div v-else-if="hasLoaded && !error" class="card">
      <p>
        {{ t('plan.noItems') }}
      </p>
      <p>
        {{ t('plan.noItemsHint') }}
      </p>
    </div>
  </section>
</template>

<script setup>
import { ref } from 'vue';
import { useI18n } from 'vue-i18n';
import api from '../services/api';

const { t } = useI18n();

const items = ref([]);
const overallTotal = ref(0);
const loading = ref(false);
const error = ref('');
const hasLoaded = ref(false);

async function loadPlan() {
  loading.value = true;
  error.value = '';
  try {
    const { data } = await api.get('/production-plan');
    items.value = data;
    overallTotal.value = data.reduce(
      (sum, item) => sum + Number(item.totalValue),
      0
    );
    hasLoaded.value = true;
  } catch (e) {
    // Log para ajudar a enxergar mensagens detalhadas do backend
    console.error('Erro ao carregar plano de produção', e?.response?.data || e);
    error.value =
      e?.response?.data?.message ||
      t('plan.error') ||
      'Failed to load production plan. Please try again.';
  } finally {
    loading.value = false;
  }
}

function formatMoney(value) {
  const num = Number(value) || 0;
  return num.toFixed(2);
}
</script>

