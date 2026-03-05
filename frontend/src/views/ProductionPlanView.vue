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
          <tr
            v-for="item in items"
            :key="item.productId"
            :class="{ 'row--best': bestItem && item.productId === bestItem.productId }"
          >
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
      <p v-if="bestItem" class="best-product">
        {{ t('plan.bestProduct') }}:
        <strong>
          {{ bestItem.productCode }} - {{ bestItem.productName }}
        </strong>
        ({{ t('plan.totalValue') }}: {{ formatMoney(bestItem.totalValue) }})
      </p>
      <p
        v-if="
          bestItem &&
          blockedBestProduct &&
          Number(blockedBestProduct.price) > Number(bestItem.unitPrice)
        "
        class="blocked-product"
      >
        {{ t('plan.blockedBetterProduct') }}:
        <strong>
          {{ blockedBestProduct.code }} - {{ blockedBestProduct.name }}
        </strong>
        ({{ t('plan.unitPrice') }}: {{ formatMoney(blockedBestProduct.price) }})
        <span v-if="blockedBestMaterials && blockedBestMaterials.length">
          —
          {{ t('plan.missingMaterials') }}:
          {{
            blockedBestMaterials
              .map((m) => m.code || m.name || '')
              .filter(Boolean)
              .join(', ')
          }}
        </span>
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
import { ref, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import api from '../services/api';

const { t } = useI18n();

const items = ref([]);
const overallTotal = ref(0);
const loading = ref(false);
const error = ref('');
const hasLoaded = ref(false);
const blockedBestProduct = ref(null);
const blockedBestMaterials = ref([]);

const bestItem = computed(() => {
  if (!items.value.length) {
    return null;
  }
  return items.value.reduce(
    (best, item) =>
      Number(item.totalValue) > Number(best.totalValue) ? item : best,
    items.value[0]
  );
});

async function loadPlan() {
  loading.value = true;
  error.value = '';
  try {
    const [planRes, productsRes, rawMaterialsRes] = await Promise.all([
      api.get('/production-plan'),
      api.get('/products'),
      api.get('/raw-materials')
    ]);

    items.value = planRes.data;
    overallTotal.value = planRes.data.reduce(
      (sum, item) => sum + Number(item.totalValue),
      0
    );

    computeBlockedBest(productsRes.data, rawMaterialsRes.data);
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

const currencyFormatter = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL'
});

function formatMoney(value) {
  const num = Number(value) || 0;
  return currencyFormatter.format(num);
}

function computeBlockedBest(products, rawMaterials) {
  const blocked = [];

  products.forEach((p) => {
    if (!p.components || !p.components.length) {
      return;
    }

    let canProduce = true;
    const missing = [];

    p.components.forEach((c) => {
      const rawMaterialId =
        c.rawMaterialId ?? (c.rawMaterial && c.rawMaterial.id);
      const quantityPerUnit = Number(c.quantityPerUnit || 0);

      if (!rawMaterialId || quantityPerUnit <= 0) {
        canProduce = false;
        return;
      }

      const rm = rawMaterials.find((r) => r.id === rawMaterialId);
      if (!rm) {
        canProduce = false;
        return;
      }

      const stock = Number(rm.stockQuantity || 0);
      if (stock < quantityPerUnit) {
        canProduce = false;
        missing.push({ code: rm.code, name: rm.name });
      }
    });

    if (!canProduce) {
      blocked.push({ product: p, missingMaterials: missing });
    }
  });

  if (!blocked.length) {
    blockedBestProduct.value = null;
    blockedBestMaterials.value = [];
    return;
  }

  const mostValuable = blocked.reduce((best, entry) =>
    Number(entry.product.price) > Number(best.product.price) ? entry : best
  );

  blockedBestProduct.value = mostValuable.product;
  blockedBestMaterials.value = mostValuable.missingMaterials || [];
}
</script>

