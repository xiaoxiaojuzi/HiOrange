import { useEffect, useState } from 'react';
import * as eventsApi from '../api/events.js';
import EventForm from '../components/EventForm.jsx';
import EventList from '../components/EventList.jsx';

const TYPE_LABELS = {
  breastfeeding: '母乳',
  formula: '配方奶',
  diaper: '尿布',
  sleep: '睡眠',
};

export default function EventsPage() {
  const [activeType, setActiveType] = useState('breastfeeding');
  const [list, setList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [editingId, setEditingId] = useState(null);

  const loadList = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await eventsApi.getList(activeType);
      setList(data);
    } catch (e) {
      setError(e.message || '加载失败');
      setList([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadList();
  }, [activeType]);

  const handleCreated = () => {
    loadList();
  };

  const handleUpdated = () => {
    setEditingId(null);
    loadList();
  };

  const handleDeleted = () => {
    setEditingId(null);
    loadList();
  };

  return (
    <div className="page">
      <h1>喂养记录</h1>
      <div className="tabs">
        {eventsApi.EVENT_TYPES.map((t) => (
          <button
            key={t}
            className={activeType === t ? 'active' : ''}
            onClick={() => setActiveType(t)}
          >
            {TYPE_LABELS[t]}
          </button>
        ))}
      </div>
      {error && <p className="error">{error}</p>}
      <EventForm type={activeType} onCreated={handleCreated} />
      {loading ? <p>加载中…</p> : (
        <EventList
          type={activeType}
          items={list}
          onEdit={(id) => setEditingId(id)}
          onDeleted={handleDeleted}
          editingId={editingId}
          onUpdated={handleUpdated}
        />
      )}
    </div>
  );
}
