import { useState, useCallback, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell,
} from 'recharts';
import { usePolling } from '../hooks/usePolling';
import { fetchTopPages, fetchBreakdown, fmt } from '../api/analytics';
import { AnalyticsPage } from '../components/PageHeader';

const BAR_COLORS = ['#6366f1', '#818cf8', '#a78bfa', '#34d399', '#60a5fa', '#fbbf24', '#fb7185', '#94a3b8'];

export default function PagesAnalytics() {
  const navigate = useNavigate();
  const [topPages, setTopPages] = useState([]);
  const [breakdown, setBreakdown] = useState([]);
  const [loading, setLoading] = useState(true);
  const [lastUpdated, setLastUpdated] = useState(null);

  const load = useCallback(async (silent = false) => {
    try {
      if (!silent) setLoading(true);
      const [tp, bd] = await Promise.all([fetchTopPages(), fetchBreakdown()]);
      setTopPages(tp);
      setBreakdown(bd);
      setLastUpdated(new Date());
    } catch {
      setTopPages([]);
      setBreakdown([]);
    } finally {
      if (!silent) setLoading(false);
    }
  }, []);

  const isFirstLoad = useRef(true);

  const poll = useCallback(async () => {
    const silent = !isFirstLoad.current;
    isFirstLoad.current = false;
    await load(silent);
  }, [load]);

  usePolling(poll, 10000);

  const chartData = topPages.map((p) => ({
    name: p.page.replace(/^\//, '') || '/',
    fullPath: p.page,
    visits: p.visits,
  }));

  const totalVisits = topPages.reduce((s, p) => s + p.visits, 0);

  return (
    <AnalyticsPage
      title="Page Analytics"
      subtitle={`Traffic breakdown by page${lastUpdated ? ` · Updated ${lastUpdated.toLocaleTimeString()}` : ''}`}
      actions={<span className="live-badge"><span className="live-dot" /> Auto-refresh 10s</span>}
    >
      <div className="stats-inline">
        <span className="stats-inline-item">Pages tracked: <strong>{fmt(topPages.length)}</strong></span>
        <span className="stats-inline-item">Total visits: <strong>{fmt(totalVisits)}</strong></span>
      </div>

      <section className="section">
        <h2 className="section-title">Visits by Page</h2>
        <div className="chart-card">
          {loading ? <div className="skeleton-chart" /> : chartData.length === 0 ? (
            <p className="empty-row">No page data yet</p>
          ) : (
            <ResponsiveContainer width="100%" height={320}>
              <BarChart data={chartData} margin={{ top: 10, right: 20, left: 0, bottom: 60 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,.06)" />
                <XAxis dataKey="name" tick={{ fill: '#64748b', fontSize: 10 }} angle={-35} textAnchor="end" interval={0} height={70} />
                <YAxis tick={{ fill: '#64748b', fontSize: 11 }} axisLine={false} tickLine={false} />
                <Tooltip
                  contentStyle={{ background: '#1c2230', border: '1px solid rgba(255,255,255,.1)', borderRadius: 10, color: '#e2e8f0' }}
                  formatter={(val) => [val, 'Visits']}
                  labelFormatter={(_, payload) => payload?.[0]?.payload?.fullPath ?? ''}
                />
                <Bar
                  dataKey="visits"
                  radius={[6, 6, 0, 0]}
                  cursor="pointer"
                  onClick={(data) => navigate(`/analytics/events?page=${encodeURIComponent(data.fullPath)}`)}
                >
                  {chartData.map((_, i) => (
                    <Cell key={i} fill={BAR_COLORS[i % BAR_COLORS.length]} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          )}
          <p className="chart-hint">Click a bar to filter events by that page</p>
        </div>
      </section>

      <div className="bottom-grid">
        <section className="section">
          <h2 className="section-title">Top Pages</h2>
          <div className="table-card">
            {loading ? <div className="skeleton-table" /> : (
              <table className="data-table">
                <thead><tr><th>#</th><th>Page</th><th>Visits</th><th>Share</th></tr></thead>
                <tbody>
                  {topPages.map((p, i) => (
                    <tr
                      key={p.page}
                      className="clickable-row"
                      onClick={() => navigate(`/analytics/events?page=${encodeURIComponent(p.page)}`)}
                    >
                      <td className="rank">{i + 1}</td>
                      <td className="mono link-cell">{p.page}</td>
                      <td className="visits-cell">{p.visits}</td>
                      <td className="time-cell">{totalVisits ? Math.round((p.visits / totalVisits) * 100) : 0}%</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </section>

        <section className="section">
          <h2 className="section-title">Event Types</h2>
          <div className="table-card">
            {loading ? <div className="skeleton-table" /> : (
              <table className="data-table">
                <thead><tr><th>Type</th><th>Count</th><th>Action</th></tr></thead>
                <tbody>
                  {breakdown.map((b) => (
                    <tr
                      key={b.eventType}
                      className="clickable-row"
                      onClick={() => navigate(`/analytics/events?type=${encodeURIComponent(b.eventType)}`)}
                    >
                      <td><span className={`badge badge-${b.eventType}`}>{b.eventType}</span></td>
                      <td className="visits-cell">{b.count}</td>
                      <td className="link-cell">View events →</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </section>
      </div>
    </AnalyticsPage>
  );
}
