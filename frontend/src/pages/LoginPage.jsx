import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '../api/client.js';

export default function LoginPage({ onLoggedIn }) {
  const nav = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  async function onSubmit(e) {
    e.preventDefault();
    setError('');
    try {
      const res = await login({ email, password });
      onLoggedIn(res.token);
      nav('/');
    } catch (err) {
      setError(err.response?.data?.detail ?? 'Connexion impossible');
    }
  }

  return (
    <div className="ft-auth-wrap">
      <div className="ft-auth-panel">
        <div className="ft-auth-hero">
          <div className="ft-ornament" aria-hidden="true">
            🌿
          </div>
          <h1 className="ft-heading">Family Tree</h1>
          <p>Retrouvez vos racines, une branche à la fois.</p>
        </div>
        <div className="card ft-card border-0">
          <div className="card-header ft-card-header">
            <h2 className="h5 mb-0">Connexion</h2>
          </div>
          <div className="card-body p-4">
            <form onSubmit={onSubmit} className="d-flex flex-column gap-3">
              <div>
                <label htmlFor="email" className="form-label fw-semibold">
                  E-mail
                </label>
                <input
                  id="email"
                  type="email"
                  className="form-control form-control-lg"
                  autoComplete="username"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  placeholder="vous@exemple.com"
                />
              </div>
              <div>
                <label htmlFor="password" className="form-label fw-semibold">
                  Mot de passe
                </label>
                <input
                  id="password"
                  type="password"
                  className="form-control form-control-lg"
                  autoComplete="current-password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
              </div>
              {error && <div className="alert alert-danger py-2 mb-0">{error}</div>}
              <button type="submit" className="btn btn-primary btn-lg w-100">
                Continuer
              </button>
              <p className="text-center text-muted small mb-0">
                Pas encore de compte ?{' '}
                <Link to="/register" className="fw-semibold">
                  Créer un compte
                </Link>
              </p>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}
