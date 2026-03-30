import { useEffect, useState } from 'react';

const emptyForm = {
  firstName: '',
  lastName: '',
  usualName: '',
  birthDate: '',
  birthDateApprox: '',
  gender: 'MALE',
  alive: true,
  birthPlace: '',
  contact: '',
  imageUrl: '',
};

function toDateInputValue(value) {
  if (value == null || value === '') {
    return '';
  }
  if (typeof value === 'string') {
    return value.length >= 10 ? value.slice(0, 10) : '';
  }
  return '';
}

function optionalString(s) {
  if (s == null) {
    return undefined;
  }
  const t = String(s).trim();
  return t === '' ? undefined : t;
}

async function fileToDataUrl(file) {
  return await new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result);
    reader.onerror = () => reject(new Error('Lecture du fichier impossible'));
    reader.readAsDataURL(file);
  });
}

async function compressImageForApi(file) {
  const src = await fileToDataUrl(file);
  const img = await new Promise((resolve, reject) => {
    const x = new Image();
    x.onload = () => resolve(x);
    x.onerror = () => reject(new Error("Format d'image non supporté"));
    x.src = src;
  });

  const canvas = document.createElement('canvas');
  const maxSide = 640;
  const ratio = Math.min(maxSide / img.width, maxSide / img.height, 1);
  canvas.width = Math.max(1, Math.round(img.width * ratio));
  canvas.height = Math.max(1, Math.round(img.height * ratio));
  const ctx = canvas.getContext('2d');
  if (!ctx) {
    throw new Error("Impossible d'initialiser le canvas");
  }
  ctx.drawImage(img, 0, 0, canvas.width, canvas.height);

  let quality = 0.82;
  let dataUrl = canvas.toDataURL('image/jpeg', quality);
  while (dataUrl.length > 180000 && quality > 0.35) {
    quality -= 0.08;
    dataUrl = canvas.toDataURL('image/jpeg', quality);
  }
  if (dataUrl.length > 180000) {
    throw new Error("Image trop grande. Essaie une photo moins lourde.");
  }
  return dataUrl;
}

export default function PersonModal({ open, mode, treeId, person, onClose, onSave, onDelete }) {
  const [form, setForm] = useState(emptyForm);
  const [saveError, setSaveError] = useState('');

  useEffect(() => {
    if (!open) {
      return;
    }
    setSaveError('');
    if (mode === 'edit' && person) {
      setForm({
        firstName: person.firstName ?? '',
        lastName: person.lastName ?? '',
        usualName: person.usualName ?? '',
        birthDate: toDateInputValue(person.birthDate),
        birthDateApprox: person.birthDateApprox ?? '',
        gender: person.gender === 'FEMALE' ? 'FEMALE' : 'MALE',
        alive: Boolean(person.alive),
        birthPlace: person.birthPlace ?? '',
        contact: person.contact ?? '',
        imageUrl: person.imageUrl ?? '',
      });
    } else {
      setForm(emptyForm);
    }
  }, [open, mode, person]);

  if (!open) {
    return null;
  }

  function update(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleImageImport(e) {
    const file = e.target.files?.[0];
    if (!file) {
      return;
    }
    try {
      const imageUrl = await compressImageForApi(file);
      update('imageUrl', imageUrl);
      setSaveError('');
    } catch (err) {
      setSaveError(err.message || "Import de l'image impossible");
    } finally {
      e.target.value = '';
    }
  }

  function buildPayload(includeTreeId) {
    const birth = toDateInputValue(form.birthDate);
    const base = {
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      usualName: optionalString(form.usualName),
      birthDate: birth || undefined,
      birthDateApprox: optionalString(form.birthDateApprox),
      gender: form.gender,
      alive: form.alive,
      birthPlace: optionalString(form.birthPlace),
      contact: optionalString(form.contact),
      imageUrl: optionalString(form.imageUrl),
    };
    if (includeTreeId) {
      return { treeId, ...base };
    }
    return base;
  }

  async function submit(e) {
    e.preventDefault();
    setSaveError('');
    try {
      if (mode === 'create') {
        await onSave('create', buildPayload(true));
      } else {
        const editId = person?.id;
        if (!editId) {
          setSaveError('Identifiant de la personne manquant. Fermez et rouvrez la fiche.');
          return;
        }
        await onSave('edit', buildPayload(false), editId);
      }
      onClose();
    } catch (err) {
      const d = err.response?.data;
      const msg =
        (typeof d?.detail === 'string' && d.detail) ||
        (Array.isArray(d?.errors) && d.errors.map((x) => x?.message || x).join('; ')) ||
        err.message ||
        'Enregistrement impossible';
      setSaveError(msg);
    }
  }

  return (
    <div
      className="ft-modal-backdrop"
      role="presentation"
      onClick={(ev) => {
        if (ev.target === ev.currentTarget) {
          onClose();
        }
      }}
    >
      <div className="ft-modal modal-content border-0" role="dialog" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2 className="modal-title">{mode === 'create' ? 'Ajouter une personne' : 'Modifier la personne'}</h2>
          <button type="button" className="btn-close" aria-label="Fermer" onClick={onClose} />
        </div>
        <form onSubmit={submit} className="modal-body d-flex flex-column gap-3">
          {saveError && <div className="alert alert-danger py-2 mb-0">{saveError}</div>}
          <div className="row g-3">
            <div className="col-sm-6">
              <label className="form-label fw-semibold">Prénom</label>
              <input
                className="form-control"
                value={form.firstName}
                onChange={(e) => update('firstName', e.target.value)}
                required
              />
            </div>
            <div className="col-sm-6">
              <label className="form-label fw-semibold">Nom</label>
              <input
                className="form-control"
                value={form.lastName}
                onChange={(e) => update('lastName', e.target.value)}
                required
              />
            </div>
          </div>
          <div>
            <label className="form-label fw-semibold">Nom d&apos;usage</label>
            <input className="form-control" value={form.usualName} onChange={(e) => update('usualName', e.target.value)} />
          </div>
          <div className="row g-3">
            <div className="col-sm-6">
              <label className="form-label fw-semibold">Date de naissance</label>
              <input type="date" className="form-control" value={form.birthDate} onChange={(e) => update('birthDate', e.target.value)} />
            </div>
            <div className="col-sm-6">
              <label className="form-label fw-semibold">Naissance approx.</label>
              <input
                className="form-control"
                value={form.birthDateApprox}
                onChange={(e) => update('birthDateApprox', e.target.value)}
                placeholder="ex. vers 1960"
              />
            </div>
          </div>
          <div className="row g-3">
            <div className="col-sm-6">
              <label className="form-label fw-semibold">Genre</label>
              <select className="form-select" value={form.gender} onChange={(e) => update('gender', e.target.value)}>
                <option value="MALE">Homme</option>
                <option value="FEMALE">Femme</option>
              </select>
            </div>
            <div className="col-sm-6">
              <label className="form-label fw-semibold">Statut</label>
              <select
                className="form-select"
                value={form.alive ? 'alive' : 'deceased'}
                onChange={(e) => update('alive', e.target.value === 'alive')}
              >
                <option value="alive">Vivant(e)</option>
                <option value="deceased">Décédé(e)</option>
              </select>
            </div>
          </div>
          <div>
            <label className="form-label fw-semibold">Lieu de naissance</label>
            <input className="form-control" value={form.birthPlace} onChange={(e) => update('birthPlace', e.target.value)} />
          </div>
          <div>
            <label className="form-label fw-semibold">Contact (propriétaire / éditeurs)</label>
            <input className="form-control" value={form.contact} onChange={(e) => update('contact', e.target.value)} />
          </div>
          <div>
            <label className="form-label fw-semibold">URL de l&apos;image</label>
            <input className="form-control" value={form.imageUrl} onChange={(e) => update('imageUrl', e.target.value)} />
          </div>
          <div>
            <label className="form-label fw-semibold">Importer une image (local)</label>
            <input type="file" className="form-control" accept="image/*" onChange={handleImageImport} />
            <div className="form-text">Photos iPhone/Android acceptées, compression auto avant enregistrement.</div>
          </div>
          {form.imageUrl && (
            <div className="d-flex align-items-center gap-3">
              <img
                src={form.imageUrl}
                alt="Aperçu"
                style={{ width: 56, height: 56, borderRadius: '50%', objectFit: 'cover', border: '1px solid rgba(45,106,79,.25)' }}
              />
              <button type="button" className="btn btn-sm btn-outline-secondary" onClick={() => update('imageUrl', '')}>
                Retirer l&apos;image
              </button>
            </div>
          )}
          <div className="modal-footer border-0 px-0 pb-0 pt-2 flex-wrap gap-2">
            <button type="submit" className="btn btn-primary">
              Enregistrer
            </button>
            <button type="button" className="btn btn-outline-secondary" onClick={onClose}>
              Annuler
            </button>
            {mode === 'edit' && onDelete && (
              <button
                type="button"
                className="btn btn-outline-danger ms-auto"
                onClick={async () => {
                  const done = await onDelete();
                  if (done) {
                    onClose();
                  }
                }}
              >
                Supprimer
              </button>
            )}
          </div>
        </form>
      </div>
    </div>
  );
}
