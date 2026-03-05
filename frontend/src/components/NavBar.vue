<template>
  <header class="navbar">
    <h1>{{ t('appTitle') }}</h1>
    <nav>
      <router-link to="/raw-materials">{{ t('nav.rawMaterials') }}</router-link>
      <router-link to="/products">{{ t('nav.products') }}</router-link>
      <router-link to="/plan">{{ t('nav.plan') }}</router-link>
    </nav>
    <select v-model="currentLocale">
      <option value="pt">{{ t('language.pt') }}</option>
      <option value="en">{{ t('language.en') }}</option>
    </select>
  </header>
</template>

<script setup>
import { useI18n } from 'vue-i18n';
import { computed } from 'vue';

const { t, locale } = useI18n();

const currentLocale = computed({
  get: () => locale.value,
  set: (val) => {
    locale.value = val;
  }
});
</script>

<style scoped>
.navbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0.75rem 1rem;
  background: #1f2937;
  color: #fff;
}

nav a {
  color: #e5e7eb;
  margin-right: 1rem;
  text-decoration: none;
}

nav a.router-link-active {
  font-weight: 600;
}

select {
  background: #111827;
  color: #fff;
  border-radius: 4px;
  padding: 0.25rem 0.5rem;
  border: 1px solid #4b5563;
}
</style>

