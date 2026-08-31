import type { RoundResult, Scenario } from '../types/game';

export const XP_PROPORTIONAL = 100;
export const XP_TRIED = 25;
export const XP_SMALL_GAP = 50;
export const XP_REFLECTION = 75;
export const XP_VARIANT = 75;

export const SCALE_LABELS: Record<number, string> = {
  1: 'כמעט כלום',
  2: 'קצת',
  3: 'מעצבן',
  4: 'די מעצבן',
  5: 'ממש מעצבן',
  6: 'די חזק',
  7: 'חזק',
  8: 'מאוד חזק',
  9: 'ענק',
  10: 'ממש ממש גדול',
};

export function gapOf(emotion: number, severity: number): number {
  return Math.abs(emotion - severity);
}

export interface GapCopy {
  emoji: string;
  headline: string;
}

export function gapCopy(gap: number): GapCopy {
  if (gap <= 1) return { emoji: '🎯', headline: 'ממש קרוב!' };
  if (gap <= 3) return { emoji: '👍', headline: 'די קרוב.' };
  if (gap <= 5) return { emoji: '🤔', headline: 'יש כאן פער מעניין.' };
  return { emoji: '🧠', headline: 'הרגש והאירוע נמצאים במקומות מאוד שונים. בוא נחשוב למה.' };
}

/** The non-judgmental sentence about emotion vs. event. */
export function emotionCopy(scenario: Scenario, emotion: number): string {
  const [low, high] = scenario.reasonableEmotionRange;
  if (emotion > high) {
    return 'וואו, זה ממש הפעיל אותך. זה קורה. עכשיו בוא נבדוק אם התגובה מתאימה לגודל של האירוע.';
  }
  if (emotion < low) {
    return 'יכול להיות שאתה פשוט לא לוקח את זה כל כך קשה. גם זה בסדר גמור.';
  }
  if (emotion >= 8) {
    return 'הרגש שלך יכול להיות 9, ועדיין אפשר לבחור תגובה רגועה. שני הדברים לא סותרים.';
  }
  return 'הרגש שלך והאירוע די מדברים באותה שפה כאן.';
}

export function baseXp(wasProportional: boolean, gap: number): number {
  let xp = wasProportional ? XP_PROPORTIONAL : XP_TRIED;
  if (gap <= 2) xp += XP_SMALL_GAP;
  return xp;
}

export function biggestGapRound(rounds: RoundResult[]): RoundResult | null {
  if (rounds.length === 0) return null;
  return rounds.reduce((best, r) => (r.gap > best.gap ? r : best), rounds[0]);
}
