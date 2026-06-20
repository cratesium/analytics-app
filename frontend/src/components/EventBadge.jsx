export default function EventBadge({ type, onClick, active }) {
  const cls = ['page_view', 'click', 'custom'].includes(type)
    ? `badge badge-${type}` : 'badge badge-default';
  const clickable = onClick ? ' badge-clickable' : '';
  const activeCls = active ? ' badge-active' : '';
  return (
    <span
      className={`${cls}${clickable}${activeCls}`}
      onClick={onClick}
      role={onClick ? 'button' : undefined}
      tabIndex={onClick ? 0 : undefined}
      onKeyDown={onClick ? (e) => e.key === 'Enter' && onClick() : undefined}
    >
      {type}
    </span>
  );
}
