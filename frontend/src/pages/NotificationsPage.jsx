import { useEffect, useState } from 'react';
import AppShell from '../components/AppShell.jsx';
import { listChatMessages, listChatThreads, sendChatMessage } from '../api/client.js';

export default function NotificationsPage({ onLogout }) {
  const [threads, setThreads] = useState([]);
  const [activeThreadId, setActiveThreadId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [newMsg, setNewMsg] = useState('');
  const [sending, setSending] = useState(false);
  const [loading, setLoading] = useState(true);

  async function refreshThreads() {
    setLoading(true);
    try {
      const data = await listChatThreads();
      setThreads(data);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    refreshThreads();
  }, []);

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

  return (
    <AppShell title="Notifications & Chat" onLogout={onLogout}>
      <div className="card ft-card border-0">
        <div className="card-header ft-card-header d-flex justify-content-between align-items-center">
          <h2 className="h5 mb-0">Demandes et notifications reçues</h2>
          <button type="button" className="btn btn-sm btn-outline-primary" onClick={refreshThreads}>
            Actualiser
          </button>
        </div>
        <div className="card-body">
          <div className="row g-3">
            <div className="col-md-4">
              {loading && <div className="text-muted small">Chargement...</div>}
              {!loading && threads.length === 0 && <div className="text-muted small">Aucune notification pour le moment.</div>}
              <div className="list-group">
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
            <div className="col-md-8">
              <div className="border rounded p-3" style={{ minHeight: 260, maxHeight: 420, overflowY: 'auto' }}>
                {messages.length === 0 && <div className="text-muted small">Sélectionnez une notification pour ouvrir le chat.</div>}
                {messages.map((m) => (
                  <div key={m.id} className="small mb-2">
                    <strong>{m.senderEmail}:</strong> {m.content}
                  </div>
                ))}
              </div>
              <div className="d-flex gap-2 mt-2">
                <input
                  className="form-control"
                  placeholder="Répondre..."
                  value={newMsg}
                  onChange={(e) => setNewMsg(e.target.value)}
                  disabled={!activeThreadId}
                />
                <button type="button" className="btn btn-primary" disabled={!activeThreadId || sending} onClick={sendMessage}>
                  Envoyer
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </AppShell>
  );
}
