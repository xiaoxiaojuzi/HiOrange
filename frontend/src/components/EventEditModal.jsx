import { useEffect, useState } from 'react';
import * as eventsApi from '../api/events.js';
import { TYPE_FIELDS, toIsoLocal } from './EventForm.jsx';

export default function EventEditModal({ type, id, onClose, onUpdated }) {
  const [item, setItem] = useState(null);
  const [form, setForm] = useState({});
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  const fields = TYPE_FIELDS[type] || [];

  useEffect(() => {
    let cancelled = false;
    eventsApi.getOne(type, id).then((data) => {
      if (!cancelled) {
        setItem(data);
        const o = {};
        fields.forEach((f) => {
          let v = data[f.name];
          if (f.type === 'datetime-local' && v) {
            const d = new Date(v);
            if (!isNaN(d.getTime())) {
              const y = d.getFullYear(), m = String(d.getMonth() + 1).padStart(2, '0'), day = String(d.getDate()).padStart(2, '0');
              const h = String(d.getHours()).padStart(2, '0'), min = String(d.getMinutes()).padStart(2, '0');
              v = `${y}-${m}-${day}T${h}:${min}`;
            }
          }
          o[f.name] = v ?? (f.type === 'checkbox' ? false : '');
        });
        setForm(o);
      }
    }).catch((e) => {
      if (!cancelled) setError(e.message || '加载失败');
    }).finally(() => {
      if (!cancelled) setLoading(false);
    });
    return () => { cancelled = true; };
  }, [type, id]);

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
      await eventsApi.update(type, id, buildBody());
      onUpdated?.();
      onClose?.();
    } catch (e) {
      const msg = e.data?.errors ? e.data.errors.join('；') : (e.message || '保存失败');
      setError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <div className="modal"><p>加载中…</p></div>;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h2>编辑</h2>
        <form onSubmit={handleSubmit}>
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
          <div className="modal-actions">
            <button type="button" onClick={onClose}>取消</button>
            <button type="submit" disabled={submitting}>{submitting ? '保存中…' : '保存'}</button>
          </div>
        </form>
      </div>
    </div>
  );
}
