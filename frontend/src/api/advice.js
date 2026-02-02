import { api } from './client.js';

/** GET /api/advice */
export async function getAdvice() {
  return api.get('/api/advice');
}
