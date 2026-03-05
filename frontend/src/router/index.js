import { createRouter, createWebHistory } from 'vue-router';
import RawMaterialListView from '../views/RawMaterialListView.vue';
import ProductListView from '../views/ProductListView.vue';
import ProductionPlanView from '../views/ProductionPlanView.vue';

const routes = [
  { path: '/', redirect: '/plan' },
  { path: '/raw-materials', component: RawMaterialListView },
  { path: '/products', component: ProductListView },
  { path: '/plan', component: ProductionPlanView }
];

export default createRouter({
  history: createWebHistory(),
  routes
});

