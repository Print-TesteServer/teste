import { mount } from '@vue/test-utils';
import { createI18n } from 'vue-i18n';
import { nextTick } from 'vue';
import ProductListView from '../src/views/ProductListView.vue';
import pt from '../src/i18n/locales/pt.json';

vi.mock('../src/services/api', () => ({
  default: {
    get: vi.fn().mockResolvedValue({ data: [] }),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}));

describe('ProductListView', () => {
  function createWrapper() {
    const i18n = createI18n({
      legacy: false,
      locale: 'pt',
      messages: { pt }
    });

    return mount(ProductListView, {
      global: {
        plugins: [i18n]
      }
    });
  }

  it('displays products and their components in the table', async () => {
    const wrapper = createWrapper();

    // Ajusta o estado diretamente para focar na renderização da tabela
    wrapper.vm.items = [
      {
        id: 1,
        code: 'P1',
        name: 'Produto 1',
        price: 100,
        components: [{ rawMaterialId: 10, quantityPerUnit: 2 }]
      }
    ];
    wrapper.vm.rawMaterials = [{ id: 10, code: 'RM1', name: 'Aço' }];

    await nextTick();

    expect(wrapper.text()).toContain('P1');
    expect(wrapper.text()).toContain('Produto 1');
    expect(wrapper.text()).toContain('Aço (2)');
  });
});

