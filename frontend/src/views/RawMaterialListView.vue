<template>
  <section>
    <h2>{{ t('rawMaterials.title') }}</h2>

    <form @submit.prevent="save">
      <input v-model="form.code" :placeholder="t('rawMaterials.code')" required />
      <input v-model="form.name" :placeholder="t('rawMaterials.name')" required />
      <input
        v-model.number="form.stockQuantity"
        type="number"
        min="0"
        step="1"
        :placeholder="t('rawMaterials.stockQuantity')"
        required
      />
      <button type="submit">{{ t('rawMaterials.save') }}</button>
    </form>

    <table>
      <thead>
        <tr>
          <th>{{ t('rawMaterials.code') }}</th>
          <th>{{ t('rawMaterials.name') }}</th>
          <th>{{ t('rawMaterials.stockQuantity') }}</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="rm in items" :key="rm.id" @click="edit(rm)">
          <td>{{ rm.code }}</td>
          <td>{{ rm.name }}</td>
          <td>{{ rm.stockQuantity }}</td>
          <td>
            <button type="button" @click.stop="remove(rm.id)">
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
const form = ref({
  id: null,
  code: '',
  name: '',
  stockQuantity: 0
});

async function load() {
  const { data } = await api.get('/raw-materials');
  items.value = data;
}

function edit(rm) {
  form.value = { ...rm };
}

async function save() {
  const qty = Number(form.value.stockQuantity);
  if (!Number.isInteger(qty) || qty < 0) {
    alert(
      t('rawMaterials.invalidStockQuantity') ||
        'Stock quantity must be a non-negative integer.'
    );
    return;
  }
  form.value.stockQuantity = qty;
  if (form.value.id) {
    await api.put(`/raw-materials/${form.value.id}`, form.value);
  } else {
    await api.post('/raw-materials', form.value);
  }
  form.value = { id: null, code: '', name: '', stockQuantity: 0 };
  await load();
}

async function remove(id) {
  await api.delete(`/raw-materials/${id}`);
  await load();
}

onMounted(load);
</script>

