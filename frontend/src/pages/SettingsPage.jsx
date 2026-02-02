import { useEffect, useState } from 'react';
import { getSettings, putSettings } from '../api/settings.js';
import { getCities } from '../api/cities.js';

export default function SettingsPage() {
  const [defaultAddress, setDefaultAddress] = useState('');
  const [cities, setCities] = useState([]);
  const [defaultCityName, setDefaultCityName] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      try {
        setError(null);
        const [settingsRes, citiesRes] = await Promise.all([
          getSettings().catch((e) => (e.status === 404 ? { defaultAddress: null } : Promise.reject(e))),
          getCities(),
        ]);
        if (cancelled) return;
        setDefaultAddress(settingsRes?.defaultAddress ?? '');
        setCities(citiesRes?.cities ?? []);
        setDefaultCityName(citiesRes?.defaultCity ?? '');
      } catch (e) {
        if (!cancelled) setError(e.message || '加载失败');
      } finally {
        if (!cancelled) setLoading(false);
      }
    }
    load();
    return () => { cancelled = true; };
  }, []);

  const handleSave = async () => {
    setSaving(true);
    setError(null);
    try {
      await putSettings({ defaultAddress: defaultAddress || null });
    } catch (e) {
      const msg = e.data?.errors ? e.data.errors.join('；') : (e.message || '保存失败');
      setError(msg);
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <div className="page">加载中…</div>;
  return (
    <div className="page">
      <h1>设置</h1>
      <p>默认地址（城市）</p>
      <select
        value={defaultAddress}
        onChange={(e) => setDefaultAddress(e.target.value)}
        aria-label="默认城市"
      >
        <option value="">请选择</option>
        {cities.map((c) => (
          <option key={c.name} value={c.name}>{c.name}</option>
        ))}
      </select>
      {error && <p className="error">{error}</p>}
      <button onClick={handleSave} disabled={saving}>{saving ? '保存中…' : '保存'}</button>
    </div>
  );
}
