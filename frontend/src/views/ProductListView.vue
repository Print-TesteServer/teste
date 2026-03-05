<template>
  <section class="page">
    <h2>{{ t('products.title') }}</h2>

    <div class="card">
      <form @submit.prevent="save">
        <input v-model="form.code" :placeholder="t('products.code')" required />
        <input v-model="form.name" :placeholder="t('products.name')" required />
        <input
          v-model.number="form.price"
          type="number"
          step="0.01"
          :placeholder="t('products.price')"
          required
        />

        <h3>{{ t('products.components') }}</h3>
        <div v-for="(c, index) in form.components" :key="index" class="component-row">
          <select v-model.number="c.rawMaterialId">
            <option disabled value="">{{ t('products.rawMaterial') }}</option>
            <option v-for="rm in rawMaterials" :key="rm.id" :value="rm.id">
              {{ rm.name }}
            </option>
          </select>
          <input
            v-model.number="c.quantityPerUnit"
            type="number"
            min="0.01"
            step="0.01"
            :placeholder="t('products.quantityPerUnit')"
          />
          <button type="button" @click="removeComponent(index)">x</button>
        </div>
        <button type="button" @click="addComponent">+</button>

        <p v-if="formError" class="form-error">
          {{ formError }}
        </p>

        <button type="submit">{{ t('rawMaterials.save') }}</button>
      </form>
    </div>

    <div class="card card--table">
      <table>
        <thead>
          <tr>
            <th>{{ t('products.code') }}</th>
            <th>{{ t('products.name') }}</th>
            <th>{{ t('products.availability') }}</th>
            <th>{{ t('products.components') }}</th>
            <th>{{ t('products.price') }}</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in items" :key="p.id">
            <td>{{ p.code }}</td>
            <td>{{ p.name }}</td>
            <td>
              <span
                :class="[
                  'badge',
                  hasSufficientMaterials(p) ? 'badge--ok' : 'badge--low'
                ]"
              >
                {{
                  hasSufficientMaterials(p)
                    ? t('products.canProduce')
                    : t('products.cannotProduce')
                }}
              </span>
            </td>
            <td>
              <ul v-if="p.components && p.components.length">
                <li
                  v-for="c in p.components"
                  :key="`${p.id}-${c.rawMaterialId}`"
                >
                  {{
                    (rawMaterials.find((rm) => rm.id === c.rawMaterialId)?.name ||
                      c.rawMaterialId) + ` (${c.quantityPerUnit})`
                  }}
                </li>
              </ul>
            </td>
            <td>{{ formatMoney(p.price) }}</td>
            <td>
              <button type="button" @click="edit(p)">
                {{ t('products.edit') }}
              </button>
              <button type="button" @click="remove(p.id)">
                {{ t('rawMaterials.delete') }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import api from '../services/api';

const { t } = useI18n();

const items = ref([]);
const rawMaterials = ref([]);

const emptyForm = {
  id: null,
  code: '',
  name: '',
  price: 0,
  components: []
};

const form = ref(structuredClone(emptyForm));
const formError = ref('');

const currencyFormatter = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL'
});

function formatMoney(value) {
  const num = Number(value) || 0;
  return currencyFormatter.format(num);
}

async function load() {
  const [productsRes, rawMaterialsRes] = await Promise.all([
    api.get('/products'),
    api.get('/raw-materials')
  ]);
  items.value = productsRes.data;
  rawMaterials.value = rawMaterialsRes.data;
}

function hasSufficientMaterials(product) {
  if (!product.components || !product.components.length) {
    return false;
  }
  return product.components.every((c) => {
    const rawMaterialId =
      c.rawMaterialId ?? (c.rawMaterial && c.rawMaterial.id);
    const quantityPerUnit = Number(c.quantityPerUnit || 0);
    if (!rawMaterialId || quantityPerUnit <= 0) {
      return false;
    }
    const rm = rawMaterials.value.find((r) => r.id === rawMaterialId);
    if (!rm) {
      return false;
    }
    const stock = Number(rm.stockQuantity || 0);
    return stock >= quantityPerUnit;
  });
}

function addComponent() {
  form.value.components.push({ rawMaterialId: '', quantityPerUnit: 0 });
}

function removeComponent(index) {
  form.value.components.splice(index, 1);
}

function edit(p) {
  form.value = {
    id: p.id,
    code: p.code,
    name: p.name,
    price: Number(p.price),
    components: (p.components || []).map((c) => ({
      rawMaterialId:
        c.rawMaterialId ?? (c.rawMaterial && c.rawMaterial.id) ?? null,
      quantityPerUnit: Number(c.quantityPerUnit)
    }))
  };
}

async function save() {
  const validComponents = form.value.components.filter(
    (c) => c.rawMaterialId && Number(c.quantityPerUnit) > 0
  );
  if (validComponents.length === 0) {
    formError.value =
      t('products.mustHaveComponent') ||
      'Product must have at least one component with quantity > 0.';
    return;
  }
  formError.value = '';
  form.value.components = validComponents;
  try {
    if (form.value.id) {
      await api.put(`/products/${form.value.id}`, form.value);
    } else {
      await api.post('/products', form.value);
    }
    form.value = structuredClone(emptyForm);
    await load();
  } catch (err) {
    // Exibe detalhe também no console para facilitar o diagnóstico
    console.error('Erro ao salvar produto', err?.response?.data || err);
    alert(
      err?.response?.data?.message ||
        t('products.saveError') ||
        'Erro ao salvar produto.'
    );
  }
}

async function remove(id) {
  if (
    !confirm(
      t('products.confirmDelete') ||
        'Tem certeza que deseja excluir este produto?'
    )
  ) {
    return;
  }
  try {
    await api.delete(`/products/${id}`);
    await load();
  } catch (err) {
    // Exibe detalhe também no console para facilitar o diagnóstico
    console.error('Erro ao excluir produto', err?.response?.data || err);
    alert(
      err?.response?.data?.message ||
        t('products.deleteError') ||
        'Erro ao excluir produto.'
    );
  }
}

onMounted(load);
</script>

