import { useEffect, useState } from 'react';
import * as eventsApi from '../api/events.js';
import EventEditModal from './EventEditModal.jsx';

const TYPE_LABELS = {
  breastfeeding: '母乳',
  formula: '配方奶',
  diaper: '尿布',
  sleep: '睡眠',
};

function formatField(type, item) {
  if (type === 'breastfeeding') {
    return `${item.startTime?.slice(0, 16) || '-'} 左${item.durationLeft ?? '-'}min 右${item.durationRight ?? '-'}min`;
  }
  if (type === 'formula') {
    return `${item.startTime?.slice(0, 16) || '-'} ${item.amount ?? '-'}ml`;
  }
  if (type === 'diaper') {
    return `${item.changeTime?.slice(0, 16) || '-'} ${item.status ?? '-'} ${item.redBottom ? '红屁屁' : ''}`;
  }
  if (type === 'sleep') {
    return `${item.startTime?.slice(0, 16) || '-'} ~ ${item.endTime?.slice(0, 16) || '-'}`;
  }
  return item.id;
}

export default function EventList({ type, items, onEdit, onDeleted, editingId, onUpdated }) {
  const [deletingId, setDeletingId] = useState(null);

  const handleDelete = async (id) => {
    if (!confirm('确定删除？')) return;
    setDeletingId(id);
    try {
      await eventsApi.remove(type, id);
      onDeleted?.();
    } catch (e) {
      alert(e.message || '删除失败');
    } finally {
      setDeletingId(null);
    }
  };

  if (!items?.length) return <p>暂无记录</p>;

  return (
    <>
      <ul className="event-list">
        {items.map((item) => (
          <li key={item.id}>
            <span>{formatField(type, item)}</span>
            <button type="button" onClick={() => onEdit?.(item.id)}>编辑</button>
            <button type="button" onClick={() => handleDelete(item.id)} disabled={deletingId === item.id}>
              {deletingId === item.id ? '删除中…' : '删除'}
            </button>
          </li>
        ))}
      </ul>
      {editingId && (
        <EventEditModal
          type={type}
          id={editingId}
          onClose={() => onEdit?.(null)}
          onUpdated={onUpdated}
        />
      )}
    </>
  );
}
