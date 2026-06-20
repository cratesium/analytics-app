const STAT_CONFIG = [
  {
    key: 'totalEvents',
    label: 'Total Events',
    icon: '⚡',
    color: '#6366f1',
    bg: 'rgba(99,102,241,.15)',
    hint: 'Click to see breakdown by event type',
  },
  {
    key: 'uniquePages',
    label: 'Unique Pages',
    icon: '📄',
    color: '#34d399',
    bg: 'rgba(52,211,153,.12)',
    hint: 'Click to see top visited pages',
  },
  {
    key: 'eventsToday',
    label: 'Events Today',
    icon: '📈',
    color: '#60a5fa',
    bg: 'rgba(96,165,250,.12)',
    hint: 'Click to see today\'s recent events',
  },
  {
    key: 'eventsThisWeek',
    label: 'Events This Week',
    icon: '📅',
    color: '#fbbf24',
    bg: 'rgba(251,191,36,.12)',
    hint: 'Click to see daily trend this week',
  },
];

function BreakdownBars({ items, total, labelKey = 'eventType', valueKey = 'count' }) {
  return (
    <div className="detail-bars">
      {items.map((item) => {
        const val = item[valueKey] ?? item.visits;
        const label = item[labelKey] ?? item.page;
        const pct = total > 0 ? Math.round((val / total) * 100) : 0;
        return (
          <div key={label} className="detail-bar-row">
            <div className="detail-bar-label">
              <span>{label}</span>
              <span className="detail-bar-val">{val.toLocaleString()} ({pct}%)</span>
            </div>
            <div className="detail-bar-track">
              <div className="detail-bar-fill" style={{ width: `${pct}%` }} />
            </div>
          </div>
        );
      })}
    </div>
  );
}

function StatDetailPanel({ statKey, breakdown, topPages, recent, timeseries, loading }) {
  if (loading) return <div className="stat-detail-loading">Loading details…</div>;

  if (statKey === 'totalEvents') {
    const total = breakdown.reduce((s, b) => s + b.count, 0);
    return (
      <div className="stat-detail">
        <p className="stat-detail-title">Breakdown by event type</p>
        <BreakdownBars items={breakdown} total={total} />
      </div>
    );
  }

  if (statKey === 'uniquePages') {
    const total = topPages.reduce((s, p) => s + p.visits, 0);
    return (
      <div className="stat-detail">
        <p className="stat-detail-title">Top pages by visits</p>
        <BreakdownBars items={topPages.slice(0, 8)} total={total} labelKey="page" valueKey="visits" />
      </div>
    );
  }

  if (statKey === 'eventsToday') {
    const today = new Date().toDateString();
    const todayEvents = recent.filter((e) => new Date(e.timestamp).toDateString() === today);
    return (
      <div className="stat-detail">
        <p className="stat-detail-title">Recent events today ({todayEvents.length})</p>
        {todayEvents.length === 0 ? (
          <p className="stat-detail-empty">No events recorded yet today.</p>
        ) : (
          <ul className="detail-list">
            {todayEvents.slice(0, 6).map((e) => (
              <li key={e.id}>
                <span className={`badge badge-${e.eventType}`}>{e.eventType}</span>
                <span className="mono">{e.page}</span>
                <span className="time-cell">{new Date(e.timestamp).toLocaleTimeString()}</span>
              </li>
            ))}
          </ul>
        )}
      </div>
    );
  }

  if (statKey === 'eventsThisWeek') {
    const weekData = timeseries.slice(-7);
    const max = Math.max(...weekData.map((d) => d.count), 1);
    return (
      <div className="stat-detail">
        <p className="stat-detail-title">Daily events (last 7 days)</p>
        <div className="week-bars">
          {weekData.map((d) => (
            <div key={d.timestamp} className="week-bar-col">
              <div className="week-bar-track">
                <div className="week-bar-fill" style={{ height: `${(d.count / max) * 100}%` }} />
              </div>
              <span className="week-bar-count">{d.count}</span>
              <span className="week-bar-label">{d.timestamp.slice(5)}</span>
            </div>
          ))}
        </div>
      </div>
    );
  }

  return null;
}

export default function ExpandableOverview({
  summary,
  expanded,
  onToggle,
  breakdown,
  topPages,
  recent,
  timeseries,
  detailLoading,
  fmt,
}) {
  return (
    <section className="section">
      <div className="section-header-row">
        <h2 className="section-title">Overview</h2>
        <span className="live-badge"><span className="live-dot" /> Live · refreshes every 10s</span>
      </div>
      <div className="stats-grid">
        {STAT_CONFIG.map(({ key, label, icon, color, bg, hint }) => {
          const isOpen = expanded === key;
          return (
            <div key={key} className={`stat-card-wrap${isOpen ? ' expanded' : ''}`}>
              <button
                type="button"
                className={`stat-card stat-card-btn${isOpen ? ' active' : ''}`}
                style={{ '--accent-color': color, '--icon-bg': bg }}
                onClick={() => onToggle(key)}
                aria-expanded={isOpen}
              >
                <div className="stat-icon">{icon}</div>
                <div className="stat-body">
                  <div className="stat-value">{fmt(summary?.[key])}</div>
                  <div className="stat-label">{label}</div>
                  <div className="stat-hint">{isOpen ? 'Click to collapse' : hint}</div>
                </div>
                <span className="stat-chevron">{isOpen ? '▲' : '▼'}</span>
              </button>
              {isOpen && (
                <div className="stat-expand-panel">
                  <StatDetailPanel
                    statKey={key}
                    breakdown={breakdown}
                    topPages={topPages}
                    recent={recent}
                    timeseries={timeseries}
                    loading={detailLoading}
                  />
                </div>
              )}
            </div>
          );
        })}
      </div>
    </section>
  );
}
