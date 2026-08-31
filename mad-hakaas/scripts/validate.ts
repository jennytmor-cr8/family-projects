import { SCENARIOS } from '../src/data/scenarios';
import { buildRounds } from '../src/utils/random';

let errors = 0;
const fail = (m: string) => { console.log('❌ ' + m); errors++; };

const ids = new Set<string>();
for (const s of SCENARIOS) {
  if (ids.has(s.id)) fail(`duplicate id ${s.id}`);
  ids.add(s.id);
  if (s.options.length !== 4) fail(`${s.id}: ${s.options.length} options`);
  const prop = s.options.filter((o) => o.isProportional).length;
  if (prop !== 1) fail(`${s.id}: ${prop} proportional options`);
  if (s.eventSeverity < 1 || s.eventSeverity > 10) fail(`${s.id}: bad severity`);
  const [lo, hi] = s.reasonableEmotionRange;
  if (lo < 1 || hi > 10 || lo > hi) fail(`${s.id}: bad emotion range`);
  if (!s.scenario.trim() || !s.emoji) fail(`${s.id}: empty text`);
  for (const o of s.options) {
    if (!o.text.trim() || !o.explanation.trim()) fail(`${s.id}: empty option`);
  }
  if (s.reflection) {
    if (s.reflection.options.length < 3) fail(`${s.id}: short reflection`);
    if (s.reflection.bestIndex >= s.reflection.options.length) fail(`${s.id}: bad bestIndex`);
  }
  if (s.variantGroup && !s.variantChange) fail(`${s.id}: variant without change`);
}

console.log(`scenarios: ${SCENARIOS.length}`);
const cats = new Map<string, number>();
SCENARIOS.forEach((s) => cats.set(s.category, (cats.get(s.category) ?? 0) + 1));
console.log('by category:', Object.fromEntries(cats));
const lvls = new Map<number, number>();
SCENARIOS.forEach((s) => lvls.set(s.level, (lvls.get(s.level) ?? 0) + 1));
console.log('by level:', Object.fromEntries(lvls));
const groups = new Map<string, number>();
SCENARIOS.filter((s) => s.variantGroup).forEach((s) => groups.set(s.variantGroup!, (groups.get(s.variantGroup!) ?? 0) + 1));
console.log('variant groups:', Object.fromEntries(groups));
const reflCount = SCENARIOS.filter((s) => s.reflection).length;
console.log(`reflection questions: ${reflCount} (${Math.round((reflCount / SCENARIOS.length) * 100)}%)`);

// round building
for (let n = 0; n < 400; n++) {
  const rounds = buildRounds(10);
  if (rounds.length !== 10) fail(`buildRounds(10) returned ${rounds.length}`);
  if (new Set(rounds.map((r) => r.id)).size !== rounds.length) fail('duplicate scenario in a session');
  const c = new Set(rounds.map((r) => r.category)).size;
  if (c < 5) fail(`only ${c} categories in a 10-round game`);
  const levels = rounds.map((r) => r.level);
  if (levels.some((l, i) => i > 0 && l < levels[i - 1])) fail('levels not ascending');
}
for (let n = 0; n < 400; n++) {
  const rounds = buildRounds(5);
  if (rounds.length !== 5) fail(`buildRounds(5) returned ${rounds.length}`);
  if (new Set(rounds.map((r) => r.id)).size !== 5) fail('duplicate in quick game');
  if (new Set(rounds.map((r) => r.category)).size < 3) fail('too few categories in quick game');
}

// position of the proportional option should not be fixed
const { shuffleOptions } = await import('../src/utils/random');
const positions = [0, 0, 0, 0];
for (let n = 0; n < 4000; n++) {
  const s = SCENARIOS[n % SCENARIOS.length];
  const idx = shuffleOptions(s.options).findIndex((o) => o.isProportional);
  positions[idx]++;
}
console.log('proportional option position spread:', positions);
if (positions.some((p) => p < 700)) fail('option shuffle is skewed');

console.log(errors === 0 ? '\n✅ all data checks passed' : `\n${errors} problems`);
process.exit(errors === 0 ? 0 : 1);
