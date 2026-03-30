# Deploy rapide sur Render

Ce projet se déploie en 2 services:
- Backend Spring Boot (`backend`)
- Frontend Vite statique (`frontend`)

## 1) Backend (Web Service)

1. Sur Render: **New +** -> **Web Service**
2. Connecter ton repo GitHub
3. Configurer:
   - **Root Directory**: `backend`
   - **Environment**: `Docker`
   - **Dockerfile Path**: `backend/Dockerfile`
4. Variables d'environnement backend:
   - `SERVER_PORT=8080`
   - `JWT_SECRET=<une-cle-longue-et-secrete-64+>`
   - `DB_HOST=<host postgres render>`
   - `DB_PORT=5432`
   - `DB_NAME=<db name>`
   - `DB_USER=<db user>`
   - `DB_PASSWORD=<db password>`
   - `OPENAI_API_KEY=<optionnel>`
   - `OPENAI_MODEL=gpt-4o-mini` (optionnel)
   - `APP_CORS_ALLOWED_ORIGINS=https://<frontend>.onrender.com`

> Note: dans ce projet, la config CORS vient de `app.cors.allowed-origins`.
> Si tu veux plusieurs origines, ajoute-les dans la config Render via YAML ou via fichier `application.yml` de prod.

## 2) Base de données Postgres Render

1. **New +** -> **PostgreSQL**
2. Créer l'instance
3. Récupérer les paramètres (host, db, user, password)
4. Les reporter dans les variables backend ci-dessus

## 3) Frontend (Static Site)

1. Sur Render: **New +** -> **Static Site**
2. Connecter le même repo
3. Configurer:
   - **Root Directory**: `frontend`
   - **Build Command**: `npm ci && npm run build`
   - **Publish Directory**: `dist`
4. Variable d'environnement frontend:
   - `VITE_API_BASE_URL=https://<backend>.onrender.com/api`

## 4) Vérification

- Ouvre l'URL frontend
- Crée un compte, connecte-toi
- Crée un arbre + une personne
- Teste `Analyse IA`
- Teste le bouton `Informer le titulaire` et la page `Notifications`

## 5) Important (persistant)

En production Render, la persistance est assurée par PostgreSQL.
La config H2 locale (`application-local.yml`) sert uniquement au dev local.
