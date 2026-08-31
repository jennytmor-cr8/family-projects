import type { StoredProgress, Category } from '../types/game';

const KEY = 'mad-hakaas:progress:v1';

/**
 * localStorage is not available in every embedding context (sandboxed iframes,
 * private modes). Fall back to memory so the game never crashes.
 */
let memoryFallback: string | null = null;

function safeGet(): string | null {
  try {
    return window.localStorage.getItem(KEY);
  } catch {
    return memoryFallback;
  }
}

function safeSet(value: string): void {
  memoryFallback = value;
  try {
    window.localStorage.setItem(KEY, value);
  } catch {
    /* memory fallback already holds it */
  }
}

export const EMPTY_PROGRESS: StoredProgress = {
  totalXp: 0,
  roundsPlayed: 0,
  proportionalCount: 0,
  gamesFinished: 0,
  challengesFinished: 0,
  categoriesPlayed: [],
  badges: [],
  history: [],
};

export function loadProgress(): StoredProgress {
  const raw = safeGet();
  if (!raw) return { ...EMPTY_PROGRESS };
  try {
    const parsed = JSON.parse(raw) as Partial<StoredProgress>;
    return {
      ...EMPTY_PROGRESS,
      ...parsed,
      categoriesPlayed: parsed.categoriesPlayed ?? [],
      badges: parsed.badges ?? [],
      history: parsed.history ?? [],
    };
  } catch {
    return { ...EMPTY_PROGRESS };
  }
}

export function saveProgress(p: StoredProgress): void {
  const trimmed: StoredProgress = { ...p, history: p.history.slice(-120) };
  safeSet(JSON.stringify(trimmed));
}

export function resetProgress(): StoredProgress {
  const fresh = { ...EMPTY_PROGRESS };
  safeSet(JSON.stringify(fresh));
  return fresh;
}

export function addCategory(list: Category[], cat: Category): Category[] {
  return list.includes(cat) ? list : [...list, cat];
}
