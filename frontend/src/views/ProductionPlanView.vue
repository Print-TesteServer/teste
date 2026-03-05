<template>
  <section>
    <h2>{{ t('plan.title') }}</h2>
    <button type="button" @click="loadPlan">{{ t('plan.calculate') }}</button>

    <table v-if="items.length">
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

    <p v-if="items.length">
      {{ t('plan.overallTotal') }}:
      <strong>{{ formatMoney(overallTotal) }}</strong>
    </p>
  </section>
</template>

<script setup>
import { ref } from 'vue';
import { useI18n } from 'vue-i18n';
import api from '../services/api';

const { t } = useI18n();

const items = ref([]);
const overallTotal = ref(0);

async function loadPlan() {
  const { data } = await api.get('/production-plan');
  items.value = data;
  overallTotal.value = data.reduce((sum, item) => sum + Number(item.totalValue), 0);
}

function formatMoney(value) {
  const num = Number(value) || 0;
  return num.toFixed(2);
}
</script>

