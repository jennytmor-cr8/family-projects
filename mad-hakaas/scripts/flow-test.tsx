import { JSDOM } from 'jsdom';

const dom = new JSDOM('<!doctype html><html dir="rtl"><body><div id="root"></div></body></html>', {
  url: 'https://example.org/',
  pretendToBeVisual: true,
});

const g = globalThis as unknown as Record<string, unknown>;
g.window = dom.window;
g.document = dom.window.document;
Object.defineProperty(globalThis, 'navigator', { value: dom.window.navigator, configurable: true });
g.HTMLElement = dom.window.HTMLElement;
g.Node = dom.window.Node;
g.getComputedStyle = dom.window.getComputedStyle;
g.requestAnimationFrame = (cb: FrameRequestCallback) => setTimeout(() => cb(Date.now()), 0);
g.cancelAnimationFrame = (id: number) => clearTimeout(id);
g.IS_REACT_ACT_ENVIRONMENT = true;
dom.window.scrollTo = () => {};

const React = (await import('react')).default;
const { createRoot } = await import('react-dom/client');
const { act } = await import('react-dom/test-utils');
const App = (await import('../src/App')).default;

const errors: string[] = [];
const origError = console.error;
console.error = (...args: unknown[]) => {
  errors.push(String(args[0]));
  origError(...args);
};

const container = dom.window.document.getElementById('root')!;
const root = createRoot(container);

const flush = async (ms = 0) => {
  await act(async () => {
    await new Promise((r) => setTimeout(r, ms));
  });
};

const q = (sel: string) => Array.from(container.querySelectorAll<HTMLElement>(sel));
const byText = (sel: string, text: string) =>
  q(sel).find((el) => (el.textContent ?? '').includes(text));

const click = async (el: HTMLElement | undefined, what: string, wait = 0) => {
  if (!el) throw new Error(`לא נמצא אלמנט: ${what}`);
  await act(async () => {
    el.dispatchEvent(new dom.window.MouseEvent('click', { bubbles: true }));
  });
  await flush(wait);
};

await act(async () => {
  root.render(React.createElement(App));
});
await flush();

// ── Home ───────────────────────────────────────────────────────
if (!container.textContent?.includes('מד הכעס')) throw new Error('כותרת חסרה במסך הבית');
console.log('✓ מסך הבית נטען');

// ── Full 5-round quick game ────────────────────────────────────
await click(byText('button', 'סיבוב מהיר'), 'סיבוב מהיר');

let rounds = 0;
let variantSeen = 0;
let reflectionSeen = 0;

for (let guard = 0; guard < 60; guard++) {
  const text = container.textContent ?? '';

  if (text.includes('🎉 סיימת')) break;

  if (text.includes('כמה זה היה מעצבן אותך')) {
    const scale = q('.scale.emotion .scale-btn');
    if (scale.length !== 10) throw new Error('סולם הרגש לא תקין');
    await click(scale[7], 'רגש 8');
    if (!container.textContent?.includes('מאוד חזק')) throw new Error('תווית הסולם לא הופיעה');
    await click(byText('button', 'המשך'), 'המשך אחרי רגש');
    continue;
  }

  if (text.includes('כמה הדבר הזה באמת חמור')) {
    const scale = q('.scale.event .scale-btn');
    await click(scale[4], 'אירוע 5');
    await click(byText('button', 'המשך'), 'המשך אחרי אירוע');
    continue;
  }

  if (text.includes('אז מה עושים עכשיו')) {
    const opts = q('.options .option');
    if (opts.length !== 4) throw new Error(`ציפינו ל-4 אפשרויות, קיבלנו ${opts.length}`);
    await click(opts[rounds % 4], 'בחירת תגובה', 1700); // reveal animation
    continue;
  }

  if (text.includes('🎯 בוא נראה')) {
    if (!text.includes('הרגש שלך') || !text.includes('גודל האירוע')) {
      throw new Error('מד הכעס לא הוצג ב-feedback');
    }
    rounds++;
    await click(byText('button', 'לסיבוב הבא') ?? byText('button', 'לסיכום'), 'המשך מ-feedback');
    continue;
  }

  if (text.includes('🔎 שים לב')) {
    variantSeen++;
    await click(q('.options .option')[0], 'בחירת מה השתנה');
    await click(byText('button', 'לסיבוב הבא') ?? byText('button', 'לסיכום'), 'המשך מווריאנט');
    continue;
  }

  // reflection question
  const refl = q('.options .option');
  if (refl.length >= 3) {
    reflectionSeen++;
    await click(refl[0], 'בחירת רפלקציה');
    await click(byText('button', 'לסיבוב הבא') ?? byText('button', 'לסיכום'), 'המשך מרפלקציה');
    continue;
  }

  throw new Error('מסך לא מזוהה:\n' + text.slice(0, 200));
}

if (rounds !== 5) throw new Error(`שוחקו ${rounds} סיבובים במקום 5`);
console.log(`✓ סיבוב מהיר הושלם (${rounds} סיבובים, ${variantSeen} מסכי "מה השתנה", ${reflectionSeen} שאלות רפלקציה)`);

const summary = container.textContent ?? '';
if (!summary.includes('הרגע הכי מעניין שלך')) throw new Error('חסר "הרגע הכי מעניין"');
if (!summary.includes('XP')) throw new Error('חסר XP בסיכום');
console.log('✓ מסך הסיכום תקין');

// ── localStorage persisted ─────────────────────────────────────
const stored = dom.window.localStorage.getItem('mad-hakaas:progress:v1');
if (!stored) throw new Error('לא נשמר progress ב-localStorage');
const parsed = JSON.parse(stored);
if (parsed.roundsPlayed !== 5) throw new Error('roundsPlayed שגוי');
if (parsed.history.length !== 5) throw new Error('היסטוריה לא נשמרה');
console.log(`✓ localStorage נשמר (XP=${parsed.totalXp}, badges=${parsed.badges.length})`);

// ── Progress screen ────────────────────────────────────────────
await click(byText('button', 'למסך הבית'), 'חזרה הביתה');
await click(byText('button', 'ההתקדמות שלי'), 'ההתקדמות שלי');
if (!container.textContent?.includes('ההתקדמות שלי')) throw new Error('מסך ההתקדמות לא נטען');
if (container.textContent?.includes('רמת הכעס שלך')) throw new Error('הופיע מדד אסור');
console.log('✓ מסך ההתקדמות תקין');

// ── Parent gate ────────────────────────────────────────────────
await click(byText('button', 'חזרה למסך הבית'), 'חזרה');
await click(byText('button', 'למבוגר'), 'למבוגר');
const input = container.querySelector('input') as HTMLInputElement;
await act(async () => {
  const setter = Object.getOwnPropertyDescriptor(dom.window.HTMLInputElement.prototype, 'value')!.set!;
  setter.call(input, '11');
  input.dispatchEvent(new dom.window.Event('input', { bubbles: true }));
});
await click(byText('button', 'כניסה'), 'כניסה שגויה');
if (!container.textContent?.includes('לא זה')) throw new Error('שער המבוגר קיבל תשובה שגויה');
await act(async () => {
  const setter = Object.getOwnPropertyDescriptor(dom.window.HTMLInputElement.prototype, 'value')!.set!;
  setter.call(input, '12');
  input.dispatchEvent(new dom.window.Event('input', { bubbles: true }));
});
await click(byText('button', 'כניסה'), 'כניסה נכונה');
if (!container.textContent?.includes('היסטוריה מקומית')) throw new Error('מסך המבוגר לא נפתח');
if (!container.textContent?.includes('דירוג האירוע במשחק')) throw new Error('חסרים נתוני היסטוריה');
console.log('✓ מסך המבוגר תקין (כולל שער 7+5)');

// reset
await click(byText('button', 'איפוס היסטוריה'), 'איפוס');
await click(byText('button', 'כן, למחוק'), 'אישור מחיקה');
const after = JSON.parse(dom.window.localStorage.getItem('mad-hakaas:progress:v1')!);
if (after.roundsPlayed !== 0 || after.history.length !== 0) throw new Error('האיפוס לא עבד');
console.log('✓ איפוס ההיסטוריה עובד');

const realErrors = errors.filter((e) => !e.includes('ReactDOMTestUtils') && !e.includes('act('));
if (realErrors.length) {
  console.log('⚠ console errors:', realErrors.slice(0, 3));
  process.exit(1);
}
console.log('\n✅ כל הזרימות עברו בהצלחה, ללא שגיאות קונסול');
