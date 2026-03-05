<template>
  <section>
    <h2>{{ t('products.title') }}</h2>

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

      <button type="submit">{{ t('rawMaterials.save') }}</button>
    </form>

    <table>
      <thead>
        <tr>
          <th>{{ t('products.code') }}</th>
          <th>{{ t('products.name') }}</th>
          <th>{{ t('products.price') }}</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="p in items" :key="p.id" @click="edit(p)">
          <td>{{ p.code }}</td>
          <td>{{ p.name }}</td>
          <td>{{ p.price }}</td>
          <td>
            <button type="button" @click.stop="remove(p.id)">
              {{ t('rawMaterials.delete') }}
            </button>
          </td>
        </tr>
      </tbody>
    </table>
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

async function load() {
  const [productsRes, rawMaterialsRes] = await Promise.all([
    api.get('/products'),
    api.get('/raw-materials')
  ]);
  items.value = productsRes.data;
  rawMaterials.value = rawMaterialsRes.data;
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
    price: p.price,
    components: p.components ? p.components.map((c) => ({ ...c })) : []
  };
}

async function save() {
  const validComponents = form.value.components.filter(
    (c) => c.rawMaterialId && Number(c.quantityPerUnit) > 0
  );
  if (validComponents.length === 0) {
    alert(
      t('products.mustHaveComponent') ||
        'Product must have at least one component with quantity > 0.'
    );
    return;
  }
  form.value.components = validComponents;
  if (form.value.id) {
    await api.put(`/products/${form.value.id}`, form.value);
  } else {
    await api.post('/products', form.value);
  }
  form.value = structuredClone(emptyForm);
  await load();
}

async function remove(id) {
  await api.delete(`/products/${id}`);
  await load();
}

onMounted(load);
</script>

