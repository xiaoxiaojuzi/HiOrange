/**
 * 喂养记录 API（按类型：母乳、配方奶、尿布、睡眠）。与后端复数资源路径对应。
 */
import { api } from './client.js';

const TYPES = {
  breastfeeding: '/api/breastfeedings',
  formula: '/api/formulas',
  diaper: '/api/diapers',
  sleep: '/api/sleeps',
};

function base(type) {
  const path = TYPES[type];
  if (!path) throw new Error(`Unknown event type: ${type}`);
  return path;
}

/** GET 列表（返回 items，兼容旧字段 events） */
export async function getList(type) {
  const res = await api.get(base(type));
  return res.items ?? res.events ?? [];
}

/** POST 新增 */
export async function create(type, body) {
  return api.post(base(type), body);
}

/** GET 单条 */
export async function getOne(type, id) {
  return api.get(`${base(type)}/${id}`);
}

/** PATCH 更新 */
export async function update(type, id, body) {
  return api.patch(`${base(type)}/${id}`, body);
}

/** DELETE 删除 */
export async function remove(type, id) {
  return api.delete(`${base(type)}/${id}`);
}

export const EVENT_TYPES = Object.keys(TYPES);
