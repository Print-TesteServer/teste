<template>
  <section class="page">
    <h2>{{ t('rawMaterials.title') }}</h2>

    <div class="card">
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
    </div>

    <div class="card card--table">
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
          <tr v-for="rm in items" :key="rm.id">
            <td>{{ rm.code }}</td>
            <td>{{ rm.name }}</td>
            <td>{{ rm.stockQuantity }}</td>
            <td>
              <button type="button" @click="edit(rm)">
                {{ t('rawMaterials.edit') }}
              </button>
              <button type="button" @click="remove(rm.id)">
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
  try {
    if (form.value.id) {
      await api.put(`/raw-materials/${form.value.id}`, form.value);
    } else {
      await api.post('/raw-materials', form.value);
    }
    form.value = { id: null, code: '', name: '', stockQuantity: 0 };
    await load();
  } catch (err) {
    // Exibe detalhe também no console para facilitar o diagnóstico
    console.error('Erro ao salvar matéria-prima', err?.response?.data || err);
    alert(
      err?.response?.data?.message ||
        t('rawMaterials.saveError') ||
        'Erro ao salvar matéria-prima.'
    );
  }
}

async function remove(id) {
  if (
    !confirm(
      t('rawMaterials.confirmDelete') ||
        'Tem certeza que deseja excluir esta matéria-prima?'
    )
  ) {
    return;
  }
  try {
    await api.delete(`/raw-materials/${id}`);
    await load();
  } catch (err) {
    // Exibe detalhe também no console para facilitar o diagnóstico
    console.error('Erro ao excluir matéria-prima', err?.response?.data || err);
    alert(
      err?.response?.data?.message ||
        t('rawMaterials.deleteError') ||
        'Erro ao excluir matéria-prima.'
    );
  }
}

onMounted(load);
</script>

