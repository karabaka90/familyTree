import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AppShell from '../components/AppShell.jsx';
import { createTree, listTrees } from '../api/client.js';

export default function DashboardPage({ onLogout }) {
  const [trees, setTrees] = useState([]);
  const [name, setName] = useState('');
  const [isPublic, setIsPublic] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  async function refresh() {
    setLoading(true);
    try {
      const data = await listTrees();
      setTrees(data);
    } catch (e) {
      setError('Impossible de charger les arbres');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refresh();
  }, []);

  async function onCreate(e) {
    e.preventDefault();
    setError('');
    try {
      await createTree({ name, isPublic });
      setName('');
      setIsPublic(false);
      await refresh();
    } catch (err) {
      setError(err.response?.data?.detail ?? 'Création impossible');
    }
  }

  return (
    <AppShell title="Vos arbres" onLogout={onLogout}>
      <div className="row g-4">
        <div className="col-lg-5">
          <div className="card ft-card h-100 border-0">
            <div className="card-header ft-card-header">
              <h2 className="h5 mb-0">Nouvel arbre</h2>
            </div>
            <div className="card-body p-4">
              <form onSubmit={onCreate} className="d-flex flex-column gap-3">
                <div>
                  <label htmlFor="tname" className="form-label fw-semibold">
                    Nom de l&apos;arbre
                  </label>
                  <input
                    id="tname"
                    className="form-control"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    required
                    maxLength={200}
                    placeholder="Ex. Famille Martin"
                  />
                </div>
                <div>
                  <label htmlFor="pub" className="form-label fw-semibold">
                    Visibilité
                  </label>
                  <select
                    id="pub"
                    className="form-select"
                    value={isPublic ? 'public' : 'private'}
                    onChange={(e) => setIsPublic(e.target.value === 'public')}
                  >
                    <option value="private">Privé</option>
                    <option value="public">Public (tout utilisateur connecté peut voir)</option>
                  </select>
                </div>
                {error && <div className="alert alert-danger py-2 mb-0">{error}</div>}
                <button type="submit" className="btn btn-primary">
                  Créer l&apos;arbre
                </button>
              </form>
            </div>
          </div>
        </div>
        <div className="col-lg-7">
          <div className="card ft-card h-100 border-0">
            <div className="card-header ft-card-header d-flex justify-content-between align-items-center flex-wrap gap-2">
              <h2 className="h5 mb-0">Arbres accessibles</h2>
              {loading && (
                <div className="spinner-border spinner-border-sm ft-spinner" role="status">
                  <span className="visually-hidden">Chargement…</span>
                </div>
              )}
            </div>
            <div className="card-body p-0">
              {!loading && trees.length === 0 && (
                <p className="text-muted p-4 mb-0">Aucun arbre pour le moment. Créez-en un à gauche.</p>
              )}
              {trees.length > 0 && (
                <ul className="list-group list-group-flush ft-tree-list rounded-0">
                  {trees.map((t) => (
                    <li
                      key={t.id}
                      className="list-group-item d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-2"
                    >
                      <Link to={`/trees/${t.id}`} className="text-decoration-none text-body fw-semibold flex-grow-1">
                        {t.name}
                      </Link>
                      <span className={`badge rounded-pill ${t.isPublic ? 'ft-badge-public' : 'ft-badge-private'}`}>
                        {t.isPublic ? 'Public' : 'Privé'}
                      </span>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        </div>
      </div>
    </AppShell>
  );
}
