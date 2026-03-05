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
  gap: 1.75rem;
  padding: 0.85rem 1.5rem;
  background: radial-gradient(circle at top left, #1d4ed8 0, #111827 40%, #020617 100%);
  color: #fff;
  box-shadow: 0 18px 35px rgba(15, 23, 42, 0.65);
}

.navbar h1 {
  font-size: 1.1rem;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  white-space: nowrap;
}

nav {
  display: flex;
  gap: 0.5rem;
}

nav a {
  color: #e5e7eb;
  padding: 0.4rem 0.9rem;
  border-radius: 999px;
  text-decoration: none;
  font-size: 0.9rem;
  transition:
    background-color 140ms ease-out,
    color 140ms ease-out,
    transform 140ms ease-out;
}

nav a.router-link-active {
  background-color: rgba(248, 250, 252, 0.18);
  color: #f9fafb;
  font-weight: 600;
  transform: translateY(-1px);
}

select {
  background: rgba(15, 23, 42, 0.85);
  color: #fff;
  border-radius: 4px;
  padding: 0.3rem 0.7rem;
  border: 1px solid rgba(148, 163, 184, 0.6);
  font-size: 0.85rem;
}

@media (max-width: 768px) {
  .navbar {
    flex-wrap: wrap;
    justify-content: center;
    row-gap: 0.75rem;
  }

  .navbar h1 {
    width: 100%;
    text-align: center;
  }

  nav {
    order: 3;
  }
}
</style>

