import { mount } from '@vue/test-utils';
import { createI18n } from 'vue-i18n';
import { nextTick } from 'vue';
import RawMaterialListView from '../src/views/RawMaterialListView.vue';
import pt from '../src/i18n/locales/pt.json';

vi.mock('../src/services/api', () => ({
  default: {
    get: vi.fn().mockResolvedValue({
      data: [
        { id: 1, code: 'RM1', name: 'Aço', stockQuantity: 10 },
        { id: 2, code: 'RM2', name: 'Plástico', stockQuantity: 5 }
      ]
    }),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}));

describe('RawMaterialListView', () => {
  function createWrapper() {
    const i18n = createI18n({
      legacy: false,
      locale: 'pt',
      messages: { pt }
    });

    return mount(RawMaterialListView, {
      global: {
        plugins: [i18n]
      }
    });
  }

  it('loads and displays raw materials on mount', async () => {
    const wrapper = createWrapper();

    await nextTick();
    await nextTick();

    expect(wrapper.text()).toContain('RM1');
    expect(wrapper.text()).toContain('Aço');
    expect(wrapper.text()).toContain('RM2');
    expect(wrapper.text()).toContain('Plástico');
  });

  it('fills form when clicking edit', async () => {
    const wrapper = createWrapper();

    await nextTick();
    await nextTick();

    const editButtons = wrapper.findAll('button');
    const editButton = editButtons.find((b) =>
      b.text().includes(pt.rawMaterials.edit)
    );
    await editButton.trigger('click');

    const codeInput = wrapper.find(
      `input[placeholder="${pt.rawMaterials.code}"]`
    );
    const nameInput = wrapper.find(
      `input[placeholder="${pt.rawMaterials.name}"]`
    );

    expect(codeInput.element.value).toBe('RM1');
    expect(nameInput.element.value).toBe('Aço');
  });
});

