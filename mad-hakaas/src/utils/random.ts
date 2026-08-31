import { SCENARIOS } from '../data/scenarios';
import type { Category, ResponseOption, Scenario } from '../types/game';

export function shuffle<T>(items: readonly T[]): T[] {
  const out = items.slice();
  for (let i = out.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [out[i], out[j]] = [out[j], out[i]];
  }
  return out;
}

export function shuffleOptions(options: ResponseOption[]): ResponseOption[] {
  return shuffle(options);
}

/**
 * Builds a round list:
 *  - no repeats inside a session
 *  - at least 5 categories for a 10-round game (3 for a 5-round game)
 *  - difficulty climbs: level 1 first, level 3 last
 */
export function buildRounds(count: number): Scenario[] {
  const minCategories = count >= 10 ? 5 : 3;
  const byLevel = [1, 2, 3].map((lvl) => shuffle(SCENARIOS.filter((s) => s.level === lvl)));

  const first = Math.round(count * 0.4);
  const second = Math.round(count * 0.35);
  const targets = [first, second, count - first - second];


  const picked: Scenario[] = [];
  const usedCategories = new Set<Category>();

  // Seed every game with two versions of the same event, so the child gets to
  // notice that the story changed while the event stayed the same.
  const groups = Array.from(
    new Set(SCENARIOS.filter((s) => s.variantGroup).map((s) => s.variantGroup as string)),
  );
  if (groups.length > 0 && count >= 4) {
    const group = shuffle(groups)[0];
    const pair = shuffle(SCENARIOS.filter((s) => s.variantGroup === group)).slice(0, 2);
    pair.forEach((s) => {
      picked.push(s);
      usedCategories.add(s.category);
    });
  }

  const take = (pool: Scenario[], n: number) => {
    for (let i = 0; i < n && picked.length < count; i++) {
      const fresh = pool.find((s) => !picked.includes(s) && !usedCategories.has(s.category));
      const any = pool.find((s) => !picked.includes(s));
      const chosen = fresh ?? any;
      if (!chosen) return;
      picked.push(chosen);
      usedCategories.add(chosen.category);
    }
  };

  byLevel.forEach((pool, i) => take(pool, targets[i]));

  const rest = shuffle(SCENARIOS.filter((s) => !picked.includes(s)));
  let ri = 0;
  while (picked.length < count && ri < rest.length) {
    const next = rest[ri++];
    picked.push(next);
    usedCategories.add(next.category);
  }

  if (usedCategories.size < minCategories) {
    const missing = shuffle(SCENARIOS.filter((s) => !usedCategories.has(s.category)));
    for (const cand of missing) {
      if (usedCategories.size >= minCategories) break;
      const dupIndex = picked.findIndex(
        (s, idx) => idx > 0 && picked.filter((p) => p.category === s.category).length > 1,
      );
      if (dupIndex === -1) break;
      const removed = picked[dupIndex];
      picked[dupIndex] = cand;
      usedCategories.add(cand.category);
      if (!picked.some((p) => p.category === removed.category)) usedCategories.delete(removed.category);
    }
  }

  return picked.slice(0, count).sort((a, b) => a.level - b.level);
}
