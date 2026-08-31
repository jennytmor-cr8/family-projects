import type { Category, RoundResult } from '../types/game';

export interface BadgeDef {
  id: string;
  emoji: string;
  title: string;
  description: string;
  /** Earned when this returns true for the rounds of a finished game. */
  earned: (rounds: RoundResult[]) => boolean;
}

const countCategory = (rounds: RoundResult[], cat: Category) =>
  rounds.filter((r) => r.category === cat).length;

export const BADGES: BadgeDef[] = [
  {
    id: 'bullseye',
    emoji: '🏹',
    title: 'קלעת בול',
    description: 'בחרת תגובות שמתאימות לסיטואציה.',
    earned: (r) => r.filter((x) => x.wasProportional).length >= Math.ceil(r.length * 0.6),
  },
  {
    id: 'detective',
    emoji: '🧠',
    title: 'בלש הנסיבות',
    description: 'זיהית שהכוונה משנה את התמונה.',
    earned: (r) => r.some((x) => x.reflectionCorrect) || r.some((x) => x.variantSpotted),
  },
  {
    id: 'console',
    emoji: '🎮',
    title: 'שומר הקונסולה',
    description: 'התמודדת עם תסכול במשחק.',
    earned: (r) => r.some((x) => x.category === 'gaming' && x.wasProportional),
  },
  {
    id: 'dndmaster',
    emoji: '🐉',
    title: 'מאסטר D&D',
    description: 'התמודדת עם משהו שלא הלך לפי התוכנית.',
    earned: (r) => r.some((x) => x.category === 'dnd' && x.wasProportional),
  },
  {
    id: 'pause',
    emoji: '🧘',
    title: 'עצור-חשוב-פעל',
    description: 'זיהית מתי כדאי לקחת רגע לפני התגובה.',
    earned: (r) => r.some((x) => x.wasPause && x.wasProportional),
  },
  {
    id: 'force',
    emoji: '⚡',
    title: 'שליטה בכוח',
    description: 'הרגשת חזק מאוד ובכל זאת בחרת תגובה מדודה.',
    earned: (r) => r.some((x) => x.emotionRating >= 8 && x.wasProportional),
  },
  {
    id: 'explorer',
    emoji: '🧭',
    title: 'חוקר עולמות',
    description: 'שיחקת בהרבה סוגי סיטואציות שונות.',
    earned: (r) => new Set(r.map((x) => x.category)).size >= 5,
  },
  {
    id: 'family',
    emoji: '🏠',
    title: 'שלום בית',
    description: 'התמודדת יפה עם משהו שקרה במשפחה.',
    earned: (r) => countCategory(r, 'family') > 0 && r.some((x) => x.category === 'family' && x.wasProportional),
  },
];

export const BADGE_BY_ID: Record<string, BadgeDef> = Object.fromEntries(
  BADGES.map((b) => [b.id, b]),
);
