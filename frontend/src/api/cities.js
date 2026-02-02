import { api } from './client.js';

/** GET /api/cities */
export async function getCities() {
  return api.get('/api/cities');
}
