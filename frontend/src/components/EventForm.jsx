import { useState } from 'react';
import * as eventsApi from '../api/events.js';

const TYPE_FIELDS = {
  breastfeeding: [
    { name: 'startTime', label: '开始时间', type: 'datetime-local', required: true },
    { name: 'endTime', label: '结束时间', type: 'datetime-local', required: true },
    { name: 'durationLeft', label: '左边时长(分钟)', type: 'number', required: true },
    { name: 'durationRight', label: '右边时长(分钟)', type: 'number', required: true },
  ],
  formula: [
    { name: 'startTime', label: '开始时间', type: 'datetime-local', required: true },
    { name: 'endTime', label: '结束时间', type: 'datetime-local', required: true },
    { name: 'amount', label: '奶量(ml)', type: 'number', required: true },
  ],
  diaper: [
    { name: 'changeTime', label: '更换时间', type: 'datetime-local', required: true },
    { name: 'status', label: '状态', type: 'select', options: ['poop', 'pee', 'both'], required: true },
    { name: 'redBottom', label: '红屁屁', type: 'checkbox', required: true },
    { name: 'poopColor', label: '臭臭颜色', type: 'text' },
    { name: 'poopShape', label: '臭臭形状', type: 'text' },
  ],
  sleep: [
    { name: 'startTime', label: '开始时间', type: 'datetime-local', required: true },
    { name: 'endTime', label: '结束时间', type: 'datetime-local', required: true },
  ],
};

function toIsoLocal(v) {
  if (!v) return v;
  const d = new Date(v);
  if (isNaN(d.getTime())) return v;
  return d.toISOString().slice(0, 19);
}

export default function EventForm({ type, onCreated }) {
  const fields = TYPE_FIELDS[type] || [];
  const [form, setForm] = useState(() => {
    const o = {};
    fields.forEach((f) => {
      if (f.type === 'checkbox') o[f.name] = false;
      else o[f.name] = '';
    });
    return o;
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  const handleChange = (name, value) => {
    setForm((prev) => ({ ...prev, [name]: value }));
    setError(null);
  };

  const buildBody = () => {
    const body = {};
    fields.forEach((f) => {
      let v = form[f.name];
      if (f.type === 'number') v = v === '' ? undefined : Number(v);
      if (f.type === 'checkbox') v = Boolean(v);
      if (f.name === 'startTime' || f.name === 'endTime' || f.name === 'changeTime') {
        v = v ? new Date(v).toISOString() : v;
      }
      if (v !== undefined && v !== '') body[f.name] = v;
    });
    return body;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      await eventsApi.create(type, buildBody());
      setForm((prev) => {
        const o = {};
        fields.forEach((f) => {
          if (f.type === 'checkbox') o[f.name] = false;
          else o[f.name] = '';
        });
        return o;
      });
      onCreated?.();
    } catch (e) {
      const msg = e.data?.errors ? e.data.errors.join('；') : (e.message || '提交失败');
      setError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form className="event-form" onSubmit={handleSubmit}>
      <h2>新增</h2>
      {fields.map((f) => (
        <label key={f.name}>
          {f.label}
          {f.type === 'select' && (
            <select
              value={form[f.name]}
              onChange={(e) => handleChange(f.name, e.target.value)}
              required={f.required}
            >
              <option value="">请选择</option>
              {(f.options || []).map((opt) => (
                <option key={opt} value={opt}>{opt}</option>
              ))}
            </select>
          )}
          {f.type === 'checkbox' && (
            <input
              type="checkbox"
              checked={!!form[f.name]}
              onChange={(e) => handleChange(f.name, e.target.checked)}
            />
          )}
          {f.type !== 'select' && f.type !== 'checkbox' && (
            <input
              type={f.type}
              value={form[f.name] ?? ''}
              onChange={(e) => handleChange(f.name, e.target.value)}
              required={f.required}
            />
          )}
        </label>
      ))}
      {error && <p className="error">{error}</p>}
      <button type="submit" disabled={submitting}>{submitting ? '提交中…' : '添加'}</button>
    </form>
  );
}

export { TYPE_FIELDS, toIsoLocal };
