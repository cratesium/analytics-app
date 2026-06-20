import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import EventsPage from './pages/EventsPage';
import PagesAnalytics from './pages/PagesAnalytics';
import RealtimePage from './pages/RealtimePage';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/dashboard" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />
          <Route path="/analytics/events" element={<ProtectedRoute><EventsPage /></ProtectedRoute>} />
          <Route path="/analytics/pages" element={<ProtectedRoute><PagesAnalytics /></ProtectedRoute>} />
          <Route path="/analytics/live" element={<ProtectedRoute><RealtimePage /></ProtectedRoute>} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
