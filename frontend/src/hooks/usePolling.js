import { useEffect, useRef, useCallback } from 'react';

export function usePolling(fetchFn, intervalMs = 10000, enabled = true) {
  const fetchRef = useRef(fetchFn);
  fetchRef.current = fetchFn;

  const tick = useCallback(async () => {
    try {
      await fetchRef.current();
    } catch {
      // caller handles errors in fetchFn
    }
  }, []);

  useEffect(() => {
    if (!enabled) return undefined;
    tick();
    const id = setInterval(tick, intervalMs);
    return () => clearInterval(id);
  }, [tick, intervalMs, enabled]);
}
