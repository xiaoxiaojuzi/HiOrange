import { useState } from 'react';
import { getAdvice } from '../api/advice.js';

export default function AdvicePage() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState(null);

  const handleAsk = async () => {
    setLoading(true);
    setError(null);
    setResult(null);
    try {
      const data = await getAdvice();
      setResult(data);
    } catch (e) {
      setError(e.message || e.data?.detail || '请求失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page">
      <h1>外出建议</h1>
      <button onClick={handleAsk} disabled={loading}>
        {loading ? '查询中…' : '现在能出门吗？'}
      </button>
      {error && <p className="error">{error}</p>}
      {result && (
        <div className="advice-result">
          <p className={result.canGoOut ? 'can-go' : 'cannot-go'}>
            {result.canGoOut ? '可以出门' : '不建议出门'}
          </p>
          {result.reasons?.length > 0 && (
            <ul>
              {result.reasons.map((r, i) => <li key={i}>{r}</li>)}
            </ul>
          )}
        </div>
      )}
    </div>
  );
}
