import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/analytics/events', label: 'Events' },
  { to: '/analytics/pages', label: 'Pages' },
  { to: '/analytics/live', label: 'Live' },
];

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const initial = user?.name
    ? user.name[0].toUpperCase()
    : user?.email?.[0]?.toUpperCase() ?? '?';

  const isActive = (path) =>
    path === '/dashboard'
      ? location.pathname === '/dashboard'
      : location.pathname.startsWith(path);

  return (
    <nav className="navbar">
      <div className="navbar-brand">
        <div className="navbar-logo">A</div>
        <span className="navbar-title">Analytics</span>
      </div>
      <div className="navbar-links">
        {user && (
          <>
            <div className="nav-items">
              {NAV_ITEMS.map(({ to, label }) => (
                <Link key={to} to={to} className={`nav-link${isActive(to) ? ' active' : ''}`}>
                  {label}
                  {to === '/analytics/live' && <span className="nav-live-dot" />}
                </Link>
              ))}
            </div>
            <div className="navbar-user">
              <div className="user-avatar">{initial}</div>
              <span className="user-name">{user.name || user.email}</span>
              <button className="btn-logout" onClick={handleLogout}>Logout</button>
            </div>
          </>
        )}
      </div>
    </nav>
  );
}
