import axios from 'axios';

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '/api';

const api = axios.create({
  baseURL: apiBaseUrl,
});

export function setAuthToken(token) {
  if (token) {
    api.defaults.headers.common.Authorization = `Bearer ${token}`;
  } else {
    delete api.defaults.headers.common.Authorization;
  }
}

export async function register(payload) {
  const { data } = await api.post('/auth/register', payload);
  return data;
}

export async function login(payload) {
  const { data } = await api.post('/auth/login', payload);
  return data;
}

export async function listTrees() {
  const { data } = await api.get('/trees');
  return data;
}

export async function getTree(id) {
  const { data } = await api.get(`/trees/${id}`);
  return data;
}

export async function getTreeByShareKey(key) {
  const { data } = await api.get(`/trees/share/${key}`);
  return data;
}

export async function createTree(payload) {
  const { data } = await api.post('/trees', payload);
  return data;
}

export async function createPerson(payload) {
  const { data } = await api.post('/persons', payload);
  return data;
}

export async function updatePerson(id, payload) {
  const { data } = await api.put(`/persons/${id}`, payload);
  return data;
}

export async function deletePerson(id) {
  await api.delete(`/persons/${id}`);
}

export async function getPerson(id) {
  const { data } = await api.get(`/persons/${id}`);
  return data;
}

export async function listRelationships(personId) {
  const { data } = await api.get(`/relationships/${personId}`);
  return data;
}

export async function createRelationship(payload) {
  const { data } = await api.post('/relationships', payload);
  return data;
}

export async function share(payload) {
  const { data } = await api.post('/share', payload);
  return data;
}

export async function treeInsights(treeId, body) {
  const { data } = await api.post(`/trees/${treeId}/ai/insights`, body ?? {});
  return data;
}

export async function searchUsers(query) {
  const { data } = await api.get('/users/search', { params: { q: query } });
  return data;
}

export async function notifyPossibleMatch(payload) {
  const { data } = await api.post('/chat/notify', payload);
  return data;
}

export async function listChatThreads() {
  const { data } = await api.get('/chat/threads');
  return data;
}

export async function listChatMessages(threadId) {
  const { data } = await api.get(`/chat/threads/${threadId}/messages`);
  return data;
}

export async function sendChatMessage(threadId, content) {
  const { data } = await api.post(`/chat/threads/${threadId}/messages`, { content });
  return data;
}

export default api;
