import { Navigate, Route, Routes } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { setAuthToken } from './api/client.js';
import { clearToken, getToken, saveToken } from './auth/storage.js';
import LoginPage from './pages/LoginPage.jsx';
import RegisterPage from './pages/RegisterPage.jsx';
import DashboardPage from './pages/DashboardPage.jsx';
import NotificationsPage from './pages/NotificationsPage.jsx';
import TreePage from './pages/TreePage.jsx';
import ShareTreePage from './pages/ShareTreePage.jsx';

function useSession() {
  const [token, setToken] = useState(() => getToken());

  useEffect(() => {
    setAuthToken(token);
  }, [token]);

  const login = (t) => {
    saveToken(t);
    setToken(t);
  };

  const logout = () => {
    clearToken();
    setToken(null);
  };

  return { token, login, logout, isAuthed: Boolean(token) };
}

function PrivateRoute({ isAuthed, children }) {
  if (!isAuthed) {
    return <Navigate to="/login" replace />;
  }
  return children;
}

export default function App() {
  const session = useSession();

  return (
    <div className="min-vh-100">
      <Routes>
        <Route path="/login" element={<LoginPage onLoggedIn={session.login} />} />
        <Route path="/register" element={<RegisterPage onRegistered={session.login} />} />
        <Route
          path="/"
          element={
            <PrivateRoute isAuthed={session.isAuthed}>
              <DashboardPage onLogout={session.logout} />
            </PrivateRoute>
          }
        />
        <Route
          path="/notifications"
          element={
            <PrivateRoute isAuthed={session.isAuthed}>
              <NotificationsPage onLogout={session.logout} />
            </PrivateRoute>
          }
        />
        <Route
          path="/trees/:id"
          element={
            <PrivateRoute isAuthed={session.isAuthed}>
              <TreePage onLogout={session.logout} />
            </PrivateRoute>
          }
        />
        <Route path="/public/tree/:key" element={<ShareTreePage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </div>
  );
}
