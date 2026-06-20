import { useState, useCallback, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { usePolling } from '../hooks/usePolling';
import { fetchEvents, fmt } from '../api/analytics';
import { AnalyticsPage } from '../components/PageHeader';
import EventsTable from '../components/EventsTable';

export default function EventsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [events, setEvents] = useState([]);
  const [pagination, setPagination] = useState({ page: 0, size: 20, totalElements: 0, totalPages: 0 });
  const [filter, setFilter] = useState({
    eventType: searchParams.get('type') || '',
    page: searchParams.get('page') || '',
  });
  const [loading, setLoading] = useState(true);
  const [lastUpdated, setLastUpdated] = useState(null);

  const loadEvents = useCallback(async (pageNum = 0, silent = false) => {
    try {
      if (!silent) setLoading(true);
      const params = { page_number: pageNum, page_size: pagination.size };
      if (filter.eventType) params.type = filter.eventType;
      if (filter.page) params.page = filter.page;
      const data = await fetchEvents(params);
      setEvents(data.content || []);
      setPagination((p) => ({
        ...p,
        page: data.number ?? pageNum,
        totalElements: data.totalElements ?? 0,
        totalPages: data.totalPages ?? 0,
      }));
      setLastUpdated(new Date());
    } catch {
      setEvents([]);
    } finally {
      if (!silent) setLoading(false);
    }
  }, [filter, pagination.size]);

  useEffect(() => {
    loadEvents(0);
    setSearchParams((prev) => {
      const next = new URLSearchParams(prev);
      if (filter.eventType) next.set('type', filter.eventType);
      else next.delete('type');
      if (filter.page) next.set('page', filter.page);
      else next.delete('page');
      return next;
    }, { replace: true });
  }, [filter]);

  usePolling(() => loadEvents(pagination.page, true), 10000);

  return (
    <AnalyticsPage
      title="Events Explorer"
      subtitle={`Browse and filter all events${lastUpdated ? ` · Updated ${lastUpdated.toLocaleTimeString()}` : ''}`}
      actions={<span className="live-badge"><span className="live-dot" /> Auto-refresh 10s</span>}
    >
      <div className="stats-inline">
        <span className="stats-inline-item">Total matching: <strong>{fmt(pagination.totalElements)}</strong></span>
      </div>

      <section className="section">
        <div className="table-card">
          <div className="filter-bar">
            <select
              className="filter-select"
              value={filter.eventType}
              onChange={(e) => setFilter({ ...filter, eventType: e.target.value })}
            >
              <option value="">All types</option>
              <option value="page_view">page_view</option>
              <option value="click">click</option>
              <option value="custom">custom</option>
            </select>
            <input
              className="filter-input"
              placeholder="Filter by page path..."
              value={filter.page}
              onChange={(e) => setFilter({ ...filter, page: e.target.value })}
            />
            {(filter.eventType || filter.page) && (
              <button className="btn-secondary" onClick={() => setFilter({ eventType: '', page: '' })}>
                Clear filters
              </button>
            )}
          </div>
          {loading ? <div className="skeleton-table" style={{ margin: '1rem' }} /> : (
            <EventsTable
              events={events}
              activePage={filter.page}
              activeType={filter.eventType}
              onPageClick={(page) => setFilter((f) => ({ ...f, page }))}
              onTypeClick={(type) => setFilter((f) => ({ ...f, eventType: type }))}
            />
          )}
          <div className="pagination">
            <button className="page-btn" disabled={pagination.page === 0} onClick={() => loadEvents(pagination.page - 1)}>← Prev</button>
            <span className="page-info">
              Page {pagination.page + 1} of {pagination.totalPages || 1} · {pagination.totalElements} rows
            </span>
            <button className="page-btn" disabled={pagination.page + 1 >= pagination.totalPages} onClick={() => loadEvents(pagination.page + 1)}>Next →</button>
          </div>
        </div>
      </section>
    </AnalyticsPage>
  );
}
