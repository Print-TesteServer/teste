import { mount } from '@vue/test-utils';
import { createI18n } from 'vue-i18n';
import NavBar from '../src/components/NavBar.vue';
import pt from '../src/i18n/locales/pt.json';
import en from '../src/i18n/locales/en.json';

describe('NavBar', () => {
  function createWrapper() {
    const i18n = createI18n({
      legacy: false,
      locale: 'pt',
      fallbackLocale: 'en',
      messages: { pt, en }
    });

    return {
      i18n,
      wrapper: mount(NavBar, {
        global: {
          plugins: [i18n],
          stubs: {
            'router-link': {
              template: '<a><slot /></a>'
            }
          }
        }
      })
    };
  }

  it('renders app title and navigation links', () => {
    const { wrapper } = createWrapper();

    expect(wrapper.text()).toContain(pt.appTitle);
    expect(wrapper.text()).toContain(pt.nav.rawMaterials);
    expect(wrapper.text()).toContain(pt.nav.products);
    expect(wrapper.text()).toContain(pt.nav.plan);
  });

  it('changes locale when select changes', async () => {
    const { wrapper, i18n } = createWrapper();

    const select = wrapper.find('select');
    await select.setValue('en');

    expect(i18n.global.locale.value).toBe('en');
  });
});

