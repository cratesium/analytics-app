import { useState, useCallback, useRef } from 'react';
import { Link } from 'react-router-dom';
import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { useAuth } from '../context/AuthContext';
import { usePolling } from '../hooks/usePolling';
import {
  fetchSummary, fetchTimeseries, fetchTopPages,
  fetchBreakdown, fetchRecentEvents, fmt,
} from '../api/analytics';
import { AnalyticsPage } from '../components/PageHeader';
import ExpandableOverview from '../components/ExpandableOverview';
import EventsTable from '../components/EventsTable';

export default function Dashboard() {
  const { user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [timeseries, setTimeseries] = useState([]);
  const [topPages, setTopPages] = useState([]);
  const [breakdown, setBreakdown] = useState([]);
  const [recent, setRecent] = useState([]);
  const [previewEvents, setPreviewEvents] = useState([]);
  const [expanded, setExpanded] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [lastUpdated, setLastUpdated] = useState(null);

  const loadCore = useCallback(async (silent = false) => {
    try {
      if (!silent) setLoading(true);
      setError('');
      const [sum, ts, tp, rec] = await Promise.all([
        fetchSummary(), fetchTimeseries(), fetchTopPages(), fetchRecentEvents(),
      ]);
      setSummary(sum);
      setTimeseries(ts);
      setTopPages(tp);
      setRecent(rec);
      setPreviewEvents(rec.slice(0, 8));
      setLastUpdated(new Date());
    } catch {
      if (!silent) setError('Failed to load analytics. Is the backend running?');
    } finally {
      if (!silent) setLoading(false);
    }
  }, []);

  const loadDetails = useCallback(async () => {
    setDetailLoading(true);
    try {
      const bd = await fetchBreakdown();
      setBreakdown(bd);
    } catch {
      setBreakdown([]);
    } finally {
      setDetailLoading(false);
    }
  }, []);

  const isFirstLoad = useRef(true);

  const pollCore = useCallback(async () => {
    const silent = !isFirstLoad.current;
    isFirstLoad.current = false;
    await loadCore(silent);
  }, [loadCore]);

  usePolling(pollCore, 10000);

  const handleToggle = async (key) => {
    const next = expanded === key ? null : key;
    setExpanded(next);
    if (next && breakdown.length === 0) await loadDetails();
  };

  return (
    <AnalyticsPage
      title="Dashboard"
      subtitle={`Welcome back${user?.name ? `, ${user.name}` : ''}${lastUpdated ? ` · Updated ${lastUpdated.toLocaleTimeString()}` : ''}`}
      actions={
        <Link to="/analytics/live" className="btn-secondary">Open Live Feed →</Link>
      }
    >
      {error && <div className="alert alert-error">{error}</div>}

      {loading ? (
        <div className="skeleton-row">{[1, 2, 3, 4].map((i) => <div key={i} className="skeleton-card" />)}</div>
      ) : (
        <ExpandableOverview
          summary={summary}
          expanded={expanded}
          onToggle={handleToggle}
          breakdown={breakdown}
          topPages={topPages}
          recent={recent}
          timeseries={timeseries}
          detailLoading={detailLoading}
          fmt={fmt}
        />
      )}

      <section className="section">
        <h2 className="section-title">Events Over Time</h2>
        <div className="chart-card">
          {loading ? <div className="skeleton-chart" /> : (
            <ResponsiveContainer width="100%" height={260}>
              <AreaChart data={timeseries} margin={{ top: 10, right: 20, left: 0, bottom: 0 }}>
                <defs>
                  <linearGradient id="chartGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#6366f1" stopOpacity={0.35} />
                    <stop offset="95%" stopColor="#6366f1" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255,255,255,.06)" />
                <XAxis dataKey="timestamp" tick={{ fill: '#64748b', fontSize: 11 }} axisLine={false} tickLine={false} />
                <YAxis tick={{ fill: '#64748b', fontSize: 11 }} axisLine={false} tickLine={false} />
                <Tooltip contentStyle={{ background: '#1c2230', border: '1px solid rgba(255,255,255,.1)', borderRadius: 10, color: '#e2e8f0' }} />
                <Area type="monotone" dataKey="count" stroke="#818cf8" strokeWidth={2.5} fill="url(#chartGradient)" dot={false} />
              </AreaChart>
            </ResponsiveContainer>
          )}
        </div>
      </section>

      <section className="section">
        <div className="section-header-row">
          <h2 className="section-title">Latest Events</h2>
          <Link to="/analytics/events" className="text-link">View all →</Link>
        </div>
        <div className="table-card">
          <EventsTable events={previewEvents} compact />
        </div>
      </section>

      <div className="quick-nav-grid">
        <Link to="/analytics/events" className="quick-nav-card">
          <span className="quick-nav-icon">📋</span>
          <span className="quick-nav-label">Events Explorer</span>
          <span className="quick-nav-desc">Filter & browse all raw events</span>
        </Link>
        <Link to="/analytics/pages" className="quick-nav-card">
          <span className="quick-nav-icon">📊</span>
          <span className="quick-nav-label">Page Analytics</span>
          <span className="quick-nav-desc">Top pages & visit breakdown</span>
        </Link>
        <Link to="/analytics/live" className="quick-nav-card">
          <span className="quick-nav-icon">🔴</span>
          <span className="quick-nav-label">Live Feed</span>
          <span className="quick-nav-desc">Real-time event stream</span>
        </Link>
      </div>
    </AnalyticsPage>
  );
}
