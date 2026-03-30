import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import AppShell from '../components/AppShell.jsx';
import PersonModal from '../components/PersonModal.jsx';
import TreeFlow from '../components/TreeFlow.jsx';
import {
  createPerson,
  createRelationship,
  deletePerson,
  getPerson,
  getTree,
  listChatMessages,
  listChatThreads,
  notifyPossibleMatch,
  searchUsers,
  sendChatMessage,
  share,
  treeInsights,
  updatePerson,
} from '../api/client.js';

function InsightsModal({ open, data, onClose }) {
  const [q, setQ] = useState('');
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [threads, setThreads] = useState([]);
  const [activeThreadId, setActiveThreadId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [newMsg, setNewMsg] = useState('');
  const [sending, setSending] = useState(false);

  useEffect(() => {
    if (!open) {
      setQ('');
      setResults([]);
      setLoading(false);
      setThreads([]);
      setActiveThreadId(null);
      setMessages([]);
      setNewMsg('');
      setSending(false);
    }
  }, [open]);

  useEffect(() => {
    if (!open) {
      return;
    }
    listChatThreads().then(setThreads).catch(() => setThreads([]));
  }, [open]);

  if (!open || !data) {
    return null;
  }
  const row = (title, items) => (
    <div className="mb-3">
      <h6 className="fw-semibold text-secondary text-uppercase small mb-2">{title}</h6>
      {(items ?? []).length === 0 ? (
        <p className="text-muted small mb-0">—</p>
      ) : (
        <ul className="small mb-0 ps-3">
          {(items ?? []).map((x) => (
            <li key={x} className="mb-1">
              {x}
            </li>
          ))}
        </ul>
      )}
    </div>
  );

  async function doSearch() {
    if (!q || q.trim().length < 2) {
      setResults([]);
      return;
    }
    setLoading(true);
    try {
      const found = await searchUsers(q.trim());
      setResults(found);
    } finally {
      setLoading(false);
    }
  }

  async function openThread(threadId) {
    setActiveThreadId(threadId);
    const msgs = await listChatMessages(threadId);
    setMessages(msgs);
  }

  async function sendMessage() {
    if (!activeThreadId || !newMsg.trim()) {
      return;
    }
    setSending(true);
    try {
      await sendChatMessage(activeThreadId, newMsg.trim());
      setNewMsg('');
      await openThread(activeThreadId);
    } finally {
      setSending(false);
    }
  }

  async function notifyOwner(match) {
    try {
      const thread = await notifyPossibleMatch({
        targetUserId: match.ownerUserId,
        targetTreeId: match.otherTreeId,
        sourcePersonLabel: match.personLabel,
        targetPersonLabel: match.otherPersonLabel,
      });
      window.alert(`Notification envoyee a ${match.ownerEmail}.`);
      const ts = await listChatThreads();
      setThreads(ts);
      await openThread(thread.id);
    } catch (e) {
      window.alert(e.response?.data?.detail ?? "Impossible d'envoyer la notification");
    }
  }

  return (
    <div
      className="ft-modal-backdrop"
      role="presentation"
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onClose();
        }
      }}
    >
      <div className="ft-modal ft-modal-wide modal-content border-0" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2 className="modal-title">Analyse généalogique</h2>
          <button type="button" className="btn-close" aria-label="Fermer" onClick={onClose} />
        </div>
        <div className="modal-body">
          {row('Suggestions de relations', data.relationshipSuggestions)}
          {row('Liens peut-être manquants', data.missingLinks)}
          {row('Pistes entre arbres', data.commonAncestorHints)}
          {row('Qualité des données', data.dataQualityNotes)}
          {(data.potentialMatches ?? []).length > 0 && (
            <div className="mb-3">
              <h6 className="fw-semibold text-secondary text-uppercase small mb-2">Matches potentiels (Niveau 1)</h6>
              <ul className="small mb-0 ps-3">
                {(data.potentialMatches ?? []).map((m, idx) => (
                  <li key={`${m.otherTreeId}-${idx}`} className="mb-2">
                    {m.personLabel} ↔ {m.otherPersonLabel} ({m.confidence}, score {m.score}) - {m.otherTreeName} (ID{" "}
                    {m.otherTreeId}) - contact: {m.ownerEmail}
                    <button type="button" className="btn btn-sm btn-outline-primary ms-2" onClick={() => notifyOwner(m)}>
                      Informer le titulaire
                    </button>
                  </li>
                ))}
              </ul>
            </div>
          )}
          {(data.contactSuggestions ?? []).length > 0 && (
            <div className="mb-3">
              <h6 className="fw-semibold text-secondary text-uppercase small mb-2">Contacts suggérés</h6>
              <ul className="small mb-0 ps-3">
                {(data.contactSuggestions ?? []).map((u) => (
                  <li key={u.id} className="mb-1">
                    {u.email}
                  </li>
                ))}
              </ul>
            </div>
          )}
          <div className="mt-3 border rounded-3 p-3 bg-light-subtle">
            <h6 className="fw-semibold text-secondary text-uppercase small mb-2">Rechercher un utilisateur à contacter</h6>
            <div className="d-flex gap-2">
              <input
                className="form-control form-control-sm"
                placeholder="Email utilisateur..."
                value={q}
                onChange={(e) => setQ(e.target.value)}
              />
              <button type="button" className="btn btn-sm btn-outline-primary" onClick={doSearch} disabled={loading}>
                {loading ? '...' : 'Chercher'}
              </button>
            </div>
            {results.length > 0 && (
              <ul className="small mt-2 mb-0 ps-3">
                {results.map((u) => (
                  <li key={u.id}>{u.email}</li>
                ))}
              </ul>
            )}
          </div>
          <div className="mt-3 border rounded-3 p-3">
            <h6 className="fw-semibold text-secondary text-uppercase small mb-2">Chat simple</h6>
            <div className="row g-2">
              <div className="col-md-5">
                <div className="list-group small">
                  {threads.length === 0 && <div className="text-muted">Aucun chat pour le moment.</div>}
                  {threads.map((t) => (
                    <button
                      key={t.id}
                      type="button"
                      className={`list-group-item list-group-item-action ${activeThreadId === t.id ? 'active' : ''}`}
                      onClick={() => openThread(t.id)}
                    >
                      {t.peerEmail}
                    </button>
                  ))}
                </div>
              </div>
              <div className="col-md-7">
                <div className="border rounded p-2" style={{ minHeight: 140, maxHeight: 220, overflowY: 'auto' }}>
                  {messages.length === 0 && <div className="text-muted small">Selectionne un chat.</div>}
                  {messages.map((m) => (
                    <div key={m.id} className="small mb-2">
                      <strong>{m.senderEmail}:</strong> {m.content}
                    </div>
                  ))}
                </div>
                <div className="d-flex gap-2 mt-2">
                  <input
                    className="form-control form-control-sm"
                    placeholder="Ecrire un message..."
                    value={newMsg}
                    onChange={(e) => setNewMsg(e.target.value)}
                    disabled={!activeThreadId}
                  />
                  <button type="button" className="btn btn-sm btn-primary" disabled={!activeThreadId || sending} onClick={sendMessage}>
                    Envoyer
                  </button>
                </div>
              </div>
            </div>
          </div>
          {data.aiNarrative && (
            <div className="mt-3">
              <h6 className="fw-semibold text-secondary text-uppercase small mb-2">Narratif IA</h6>
              <pre className="bg-light border rounded-3 p-3 small mb-0 text-wrap" style={{ whiteSpace: 'pre-wrap' }}>
                {data.aiNarrative}
              </pre>
            </div>
          )}
        </div>
        <div className="modal-footer border-0 pt-0">
          <button type="button" className="btn btn-primary" onClick={onClose}>
            Fermer
          </button>
        </div>
      </div>
    </div>
  );
}

export default function TreePage({ onLogout }) {
  const { id } = useParams();
  const [detail, setDetail] = useState(null);
  const [error, setError] = useState('');
  const [personModal, setPersonModal] = useState({ open: false, mode: 'create', person: null });
  const [relOpen, setRelOpen] = useState(false);
  const [relType, setRelType] = useState('PARENT');
  const [p1, setP1] = useState('');
  const [p2, setP2] = useState('');
  const [relStartDate, setRelStartDate] = useState('');
  const [relEndDate, setRelEndDate] = useState('');
  const [insightLang, setInsightLang] = useState('fr');
  const [insights, setInsights] = useState(null);

  const refresh = useCallback(async () => {
    setError('');
    try {
      const d = await getTree(id);
      setDetail(d);
    } catch (e) {
      setError(e.response?.data?.detail ?? "Impossible de charger l'arbre");
    }
  }, [id]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  async function handlePersonSave(mode, payload, editPersonId) {
    if (mode === 'create') {
      await createPerson(payload);
    } else {
      const pid = editPersonId ?? personModal.person?.id;
      if (!pid) {
        throw new Error('Identifiant de la personne manquant');
      }
      await updatePerson(pid, payload);
    }
    await refresh();
  }

  async function openEditWithFetch(summary) {
    try {
      const full = await getPerson(summary.id);
      setPersonModal({ open: true, mode: 'edit', person: full });
    } catch (e) {
      setPersonModal({ open: true, mode: 'edit', person: summary });
    }
  }

  async function handleDeletePerson() {
    if (!personModal.person?.id) {
      return false;
    }
    if (!window.confirm('Supprimer cette personne et ses relations ?')) {
      return false;
    }
    await deletePerson(personModal.person.id);
    await refresh();
    return true;
  }

  async function addRelationship(e) {
    e.preventDefault();
    const hasEndDate = relEndDate && relEndDate.trim() !== '';
    await createRelationship({
      type: relType,
      person1Id: p1,
      person2Id: p2,
      startDate: relStartDate || undefined,
      endDate: relEndDate || undefined,
      active: !hasEndDate,
    });
    setRelOpen(false);
    setP1('');
    setP2('');
    setRelStartDate('');
    setRelEndDate('');
    await refresh();
  }

  async function copyShareLink() {
    try {
      const res = await share({ action: 'TREE_LINK', treeId: Number(id) });
      const url = `${window.location.origin}/public/tree/${res.key}`;
      await navigator.clipboard.writeText(url);
      window.alert(`Lien copié :\n${url}`);
    } catch (e) {
      window.alert(e.response?.data?.detail ?? "Impossible de créer le lien (droits d'édition requis)");
    }
  }

  async function runInsights() {
    try {
      const data = await treeInsights(Number(id), { language: insightLang });
      setInsights(data);
    } catch (e) {
      window.alert(e.response?.data?.detail ?? 'Analyse indisponible');
    }
  }

  if (error) {
    return (
      <AppShell title="Arbre" onLogout={onLogout}>
        <div className="alert alert-danger">{error}</div>
        <Link to="/" className="btn btn-outline-primary">
          Retour au tableau de bord
        </Link>
      </AppShell>
    );
  }

  if (!detail) {
    return (
      <AppShell title="Arbre" onLogout={onLogout}>
        <div className="d-flex align-items-center gap-2 text-muted">
          <div className="spinner-border spinner-border-sm ft-spinner" role="status" />
          Chargement…
        </div>
      </AppShell>
    );
  }

  return (
    <AppShell title={detail.tree.name} onLogout={onLogout}>
      <div className="card ft-card border-0 mb-4">
        <div className="card-body py-3">
          <div className="row g-3 align-items-center">
            <div className="col-md-6">
              <Link to="/" className="btn btn-link text-decoration-none ps-0 fw-semibold">
                ← Tableau de bord
              </Link>
              <span className={`ms-2 badge rounded-pill ${detail.tree.isPublic ? 'ft-badge-public' : 'ft-badge-private'}`}>
                {detail.tree.isPublic ? 'Public' : 'Privé'}
              </span>
            </div>
            <div className="col-md-6">
              <div className="d-flex flex-wrap gap-2 justify-content-md-end ft-toolbar">
                <button
                  type="button"
                  className="btn btn-outline-primary btn-sm"
                  onClick={() => setPersonModal({ open: true, mode: 'create', person: null })}
                >
                  + Personne
                </button>
                <button type="button" className="btn btn-outline-primary btn-sm" onClick={() => setRelOpen(true)}>
                  + Relation
                </button>
                <button type="button" className="btn btn-outline-secondary btn-sm" onClick={copyShareLink}>
                  Partager
                </button>
                <button type="button" className="btn btn-secondary btn-sm text-white" onClick={runInsights}>
                  Analyse IA
                </button>
                <select
                  className="form-select form-select-sm"
                  style={{ width: 140 }}
                  value={insightLang}
                  onChange={(e) => setInsightLang(e.target.value)}
                  title="Langue de l'analyse IA"
                >
                  <option value="fr">IA: Français</option>
                  <option value="ar">IA: العربية</option>
                </select>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="card ft-card border-0">
        <div className="card-header ft-card-header">
          <h2 className="h5 mb-0">Visualisation</h2>
        </div>
        <div className="card-body p-3 p-md-4">
          <p className="ft-legend small mb-3">
            <span className="me-2">🟣 Mariage</span>
            <span className="me-2">🟢 Fratrie</span>
            <span>Gris animé : parent → enfant · Cliquez un nœud pour modifier</span>
          </p>
          <TreeFlow detail={detail} onSelectPerson={(p) => openEditWithFetch(p)} />
        </div>
      </div>

      <PersonModal
        open={personModal.open}
        mode={personModal.mode}
        treeId={Number(id)}
        person={personModal.person}
        onClose={() => setPersonModal({ open: false, mode: 'create', person: null })}
        onSave={handlePersonSave}
        onDelete={personModal.mode === 'edit' && personModal.person?.id ? handleDeletePerson : null}
      />

      {relOpen && (
        <div
          className="ft-modal-backdrop"
          role="presentation"
          onClick={(e) => {
            if (e.target === e.currentTarget) {
              setRelOpen(false);
            }
          }}
        >
          <div className="ft-modal modal-content border-0" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2 className="modal-title">Nouvelle relation</h2>
              <button type="button" className="btn-close" aria-label="Fermer" onClick={() => setRelOpen(false)} />
            </div>
            <form onSubmit={addRelationship} className="modal-body d-flex flex-column gap-3">
              <div>
                <label className="form-label fw-semibold">Type</label>
                <select className="form-select" value={relType} onChange={(e) => setRelType(e.target.value)}>
                  <option value="PARENT">Parent (1 = parent, 2 = enfant)</option>
                  <option value="MARRIAGE">Mariage</option>
                  <option value="SIBLING">Frère / sœur (ordre indifférent)</option>
                </select>
              </div>
              <div>
                <label className="form-label fw-semibold">Personne 1</label>
                <select className="form-select" value={p1} onChange={(e) => setP1(e.target.value)} required>
                  <option value="">Choisir…</option>
                  {detail.persons.map((x) => (
                    <option key={x.id} value={x.id}>
                      {x.usualName || `${x.firstName} ${x.lastName}`}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="form-label fw-semibold">Personne 2</label>
                <select className="form-select" value={p2} onChange={(e) => setP2(e.target.value)} required>
                  <option value="">Choisir…</option>
                  {detail.persons.map((x) => (
                    <option key={x.id} value={x.id}>
                      {x.usualName || `${x.firstName} ${x.lastName}`}
                    </option>
                  ))}
                </select>
              </div>
              {relType === 'MARRIAGE' && (
                <>
                  <div>
                    <label className="form-label fw-semibold">Date de mariage</label>
                    <input
                      type="date"
                      className="form-control"
                      value={relStartDate}
                      onChange={(e) => setRelStartDate(e.target.value)}
                    />
                  </div>
                  <div>
                    <label className="form-label fw-semibold">Date de divorce (si existante)</label>
                    <input
                      type="date"
                      className="form-control"
                      value={relEndDate}
                      onChange={(e) => setRelEndDate(e.target.value)}
                    />
                  </div>
                </>
              )}
              <div className="modal-footer border-0 px-0 pb-0 pt-2">
                <button type="button" className="btn btn-outline-secondary" onClick={() => setRelOpen(false)}>
                  Annuler
                </button>
                <button type="submit" className="btn btn-primary">
                  Enregistrer
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <InsightsModal open={Boolean(insights)} data={insights} onClose={() => setInsights(null)} />
    </AppShell>
  );
}
