import { api } from './client.js';

/** GET /api/settings */
export async function getSettings() {
  return api.get('/api/settings');
}

/** PUT /api/settings */
export async function putSettings(body) {
  return api.put('/api/settings', body);
}
