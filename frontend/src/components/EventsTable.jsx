import { useNavigate } from 'react-router-dom';
import EventBadge from './EventBadge';
import { fmtMeta } from '../api/analytics';

export default function EventsTable({
  events,
  onPageClick,
  onTypeClick,
  activePage,
  activeType,
  compact = false,
}) {
  const navigate = useNavigate();

  const handlePage = (page) => {
    if (onPageClick) onPageClick(page);
    else navigate(`/analytics/events?page=${encodeURIComponent(page)}`);
  };

  const handleType = (type) => {
    if (onTypeClick) onTypeClick(type);
    else navigate(`/analytics/events?type=${encodeURIComponent(type)}`);
  };

  return (
    <div className="table-scroll">
      <table className={`data-table raw-table${compact ? ' compact' : ''}`}>
        <thead>
          <tr>
            <th>ID</th>
            <th>Type</th>
            <th>Page</th>
            {!compact && <th>Metadata</th>}
            <th>Timestamp</th>
          </tr>
        </thead>
        <tbody>
          {events.map((ev) => (
            <tr key={ev.id} className="clickable-row" onClick={() => handlePage(ev.page)}>
              <td className="mono">{ev.id}</td>
              <td onClick={(e) => e.stopPropagation()}>
                <EventBadge
                  type={ev.eventType}
                  onClick={() => handleType(ev.eventType)}
                  active={activeType === ev.eventType}
                />
              </td>
              <td className="mono link-cell">{ev.page}</td>
              {!compact && <td className="meta-cell mono">{fmtMeta(ev.metadata)}</td>}
              <td className="time-cell">{new Date(ev.timestamp).toLocaleString()}</td>
            </tr>
          ))}
          {events.length === 0 && (
            <tr>
              <td colSpan={compact ? 4 : 5} className="empty-row">No events found</td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}
