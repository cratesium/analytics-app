import api from '../api/axios';

export async function fetchSummary() {
  const { data } = await api.get('/analytics/summary');
  return data;
}

export async function fetchTimeseries(granularity = 'day') {
  const { data } = await api.get('/analytics/timeseries', { params: { granularity } });
  return data;
}

export async function fetchTopPages() {
  const { data } = await api.get('/analytics/top-pages');
  return data;
}

export async function fetchBreakdown() {
  const { data } = await api.get('/analytics/breakdown');
  return data;
}

export async function fetchRecentEvents() {
  const { data } = await api.get('/analytics/recent');
  return data;
}

export async function fetchEvents(params) {
  const { data } = await api.get('/analytics/events', { params });
  return data;
}

export function fmt(n) {
  return n !== undefined && n !== null ? n.toLocaleString() : '—';
}

export function fmtMeta(meta) {
  return meta ? JSON.stringify(meta) : '—';
}
