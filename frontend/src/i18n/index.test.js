import { describe, expect, it } from 'vitest';
import i18n from './index';

describe('i18n', () => {
  it('defaults to Portuguese locale and has fallback', () => {
    expect(i18n.global.locale.value).toBe('pt');
    expect(i18n.global.fallbackLocale.value).toBe('en');
  });
});

