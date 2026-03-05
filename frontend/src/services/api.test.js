import { describe, expect, it } from 'vitest';
import api from './api';

describe('api', () => {
  it('uses relative /api baseURL (works in dev proxy and nginx)', () => {
    expect(api.defaults.baseURL).toBe('/api');
  });
});

