import axios from 'axios';
import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import TreeFlow from '../components/TreeFlow.jsx';

export default function ShareTreePage() {
  const { key } = useParams();
  const [detail, setDetail] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const { data } = await axios.get(`/api/trees/share/${key}`);
        if (!cancelled) {
          setDetail(data);
        }
      } catch (e) {
        if (!cancelled) {
          setError(e.response?.data?.detail ?? 'Arbre introuvable ou lien invalide');
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [key]);

  if (error) {
    return (
      <div className="ft-app">
        <main className="container py-5">
          <div className="card ft-card border-0 mx-auto" style={{ maxWidth: 420 }}>
            <div className="card-body p-4 text-center">
              <div className="ft-ornament mb-2">🍂</div>
              <p className="text-danger mb-3">{error}</p>
              <Link to="/login" className="btn btn-primary">
                Se connecter
              </Link>
            </div>
          </div>
        </main>
      </div>
    );
  }

  if (!detail) {
    return (
      <div className="ft-app">
        <main className="container py-5">
          <div className="d-flex align-items-center gap-2 text-muted">
            <div className="spinner-border spinner-border-sm ft-spinner" role="status" />
            Chargement de l&apos;arbre partagé…
          </div>
        </main>
      </div>
    );
  }

  return (
    <div className="ft-app">
      <nav className="navbar ft-navbar">
        <div className="container">
          <span className="navbar-brand mb-0">
            <span className="ft-brand-icon" aria-hidden="true">
              🌿
            </span>
            {detail.tree.name}
            <span className="badge bg-secondary-subtle text-secondary ms-2 small fw-normal">lecture seule</span>
          </span>
          <Link to="/login" className="btn btn-outline-primary btn-sm">
            Connexion
          </Link>
        </div>
      </nav>
      <main className="container py-4 py-md-5">
        <div className="card ft-card border-0">
          <div className="card-header ft-card-header">
            <h1 className="h5 mb-0">Vue partagée</h1>
          </div>
          <div className="card-body p-3 p-md-4">
            <p className="ft-legend small mb-3">
              Visualisation en lecture seule — les coordonnées ne sont pas affichées.
            </p>
            <TreeFlow detail={detail} onSelectPerson={() => {}} />
          </div>
        </div>
      </main>
    </div>
  );
}
