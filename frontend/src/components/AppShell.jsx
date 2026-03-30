import { Link } from 'react-router-dom';

export default function AppShell({ title, onLogout, children }) {
  return (
    <div className="ft-app">
      <nav className="navbar navbar-expand-md navbar-light ft-navbar sticky-top">
        <div className="container">
          <span className="navbar-brand mb-0">
            <span className="ft-brand-icon" aria-hidden="true">
              🌳
            </span>
            {title}
          </span>
          <button
            className="navbar-toggler border-0 shadow-none"
            type="button"
            data-bs-toggle="collapse"
            data-bs-target="#ftNav"
            aria-controls="ftNav"
            aria-expanded="false"
            aria-label="Menu"
          >
            <span className="navbar-toggler-icon" />
          </button>
          <div className="collapse navbar-collapse justify-content-end" id="ftNav">
            <ul className="navbar-nav gap-md-2 align-items-md-center">
              <li className="nav-item">
                <Link className="nav-link" to="/">
                  Tableau de bord
                </Link>
              </li>
              <li className="nav-item">
                <Link className="nav-link" to="/notifications">
                  Notifications
                </Link>
              </li>
              {onLogout && (
                <li className="nav-item">
                  <button type="button" className="btn btn-outline-primary btn-sm ms-md-2 mt-2 mt-md-0" onClick={onLogout}>
                    Déconnexion
                  </button>
                </li>
              )}
            </ul>
          </div>
        </div>
      </nav>
      <main className="container py-4 py-md-5 flex-grow-1">{children}</main>
    </div>
  );
}
