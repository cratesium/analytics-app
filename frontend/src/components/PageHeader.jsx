import AppLayout from './AppLayout';

export default function PageHeader({ title, subtitle, actions }) {
  return (
    <div className="dashboard-header">
      <div>
        <h1 className="dashboard-title">{title}</h1>
        {subtitle && <p className="dashboard-subtitle">{subtitle}</p>}
      </div>
      {actions && <div className="header-actions">{actions}</div>}
    </div>
  );
}

export function AnalyticsPage({ title, subtitle, actions, children }) {
  return (
    <AppLayout>
      <PageHeader title={title} subtitle={subtitle} actions={actions} />
      {children}
    </AppLayout>
  );
}
