import { useState, useCallback, useRef } from 'react';
import { usePolling } from '../hooks/usePolling';
import { fetchSummary, fetchRecentEvents, fmt } from '../api/analytics';
import { AnalyticsPage } from '../components/PageHeader';
import EventsTable from '../components/EventsTable';

export default function RealtimePage() {
  const [summary, setSummary] = useState(null);
  const [events, setEvents] = useState([]);
  const [lastUpdated, setLastUpdated] = useState(null);
  const [newCount, setNewCount] = useState(0);
  const prevTopId = useRef(null);

  const load = useCallback(async () => {
    try {
      const [sum, recent] = await Promise.all([fetchSummary(), fetchRecentEvents()]);
      setSummary(sum);

      if (prevTopId.current && recent[0]?.id > prevTopId.current) {
        setNewCount((c) => c + recent.filter((e) => e.id > prevTopId.current).length);
      }
      if (recent[0]) prevTopId.current = recent[0].id;

      setEvents(recent);
      setLastUpdated(new Date());
    } catch {
      // silent on poll errors
    }
  }, []);

  usePolling(load, 3000);

  return (
    <AnalyticsPage
      title="Live Feed"
      subtitle="Real-time event stream · polls API every 3 seconds"
      actions={
        <div className="live-header-actions">
          <span className="live-badge live-badge-pulse"><span className="live-dot" /> LIVE</span>
          {newCount > 0 && <span className="new-events-badge">+{newCount} new</span>}
        </div>
      }
    >
      <div className="live-stats-row">
        <div className="live-stat-pill">
          <span className="live-stat-label">Total Events</span>
          <span className="live-stat-value">{fmt(summary?.totalEvents)}</span>
        </div>
        <div className="live-stat-pill">
          <span className="live-stat-label">Today</span>
          <span className="live-stat-value">{fmt(summary?.eventsToday)}</span>
        </div>
        <div className="live-stat-pill">
          <span className="live-stat-label">This Week</span>
          <span className="live-stat-value">{fmt(summary?.eventsThisWeek)}</span>
        </div>
        <div className="live-stat-pill">
          <span className="live-stat-label">Last sync</span>
          <span className="live-stat-value live-stat-time">
            {lastUpdated ? lastUpdated.toLocaleTimeString() : '—'}
          </span>
        </div>
      </div>

      <section className="section">
        <h2 className="section-title">Latest 20 Events</h2>
        <div className="table-card live-table">
          <EventsTable events={events} compact />
        </div>
      </section>
    </AnalyticsPage>
  );
}
