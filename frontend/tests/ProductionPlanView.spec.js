import { mount } from '@vue/test-utils';
import { createI18n } from 'vue-i18n';
import ProductionPlanView from '../src/views/ProductionPlanView.vue';
import pt from '../src/i18n/locales/pt.json';

vi.mock('../src/services/api', () => ({
  default: {
    get: vi.fn().mockResolvedValue({
      data: [
        {
          productId: 1,
          productCode: 'P1',
          productName: 'Product 1',
          unitPrice: 100,
          quantityToProduce: 2,
          totalValue: 200
        }
      ]
    })
  }
}));

describe('ProductionPlanView', () => {
  it('renders plan returned by API', async () => {
    const i18n = createI18n({
      legacy: false,
      locale: 'pt',
      messages: { pt }
    });

    const wrapper = mount(ProductionPlanView, {
      global: {
        plugins: [i18n]
      }
    });

    await wrapper.find('button').trigger('click');
    await Promise.resolve();

    const text = wrapper.text().replace(/\u00a0/g, ' ');

    expect(text).toContain('Product 1');
    expect(text).toContain('R$ 200,00');
  });
});

