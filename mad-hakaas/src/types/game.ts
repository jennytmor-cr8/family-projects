export type Category =
  | 'family'
  | 'friends'
  | 'school'
  | 'clubs'
  | 'gaming'
  | 'dnd'
  | 'stuff';

export type Level = 1 | 2 | 3;

/** What changed between two near-identical scenarios. */
export type ChangeFactor = 'intent' | 'damage' | 'time' | 'place';

export interface ResponseOption {
  text: string;
  isProportional: boolean;
  /** Shown after the choice - short, non-judgmental. */
  explanation: string;
  /** Marks a "stop and breathe first" style answer (used for a badge). */
  isPause?: boolean;
}

export interface ReflectionQuestion {
  question: string;
  options: string[];
  /** Index of the answer the game considers most on-point. */
  bestIndex: number;
  /** Shown whatever the child picks. */
  note: string;
}

export interface Scenario {
  id: string;
  category: Category;
  level: Level;
  emoji: string;
  scenario: string;
  /** Reference rating of the event itself, 1-10. Not an absolute truth. */
  eventSeverity: number;
  reasonableEmotionRange: [number, number];
  options: ResponseOption[];
  reflection?: ReflectionQuestion;
  /** Scenarios sharing a group are the "same event, different story" family. */
  variantGroup?: string;
  /** For variant scenarios: what actually changed vs. the other versions. */
  variantChange?: ChangeFactor;
  /** One-line takeaway shown on the feedback card. */
  note?: string;
}

export interface RoundResult {
  scenarioId: string;
  scenarioText: string;
  emoji: string;
  category: Category;
  eventSeverity: number;
  emotionRating: number;
  chosenText: string;
  wasProportional: boolean;
  wasPause: boolean;
  gap: number;
  xp: number;
  reflectionCorrect?: boolean;
  variantSpotted?: boolean;
  playedAt: number;
}

export type GameMode = 'quick' | 'challenge' | 'free';

export interface StoredProgress {
  totalXp: number;
  roundsPlayed: number;
  proportionalCount: number;
  gamesFinished: number;
  challengesFinished: number;
  categoriesPlayed: Category[];
  badges: string[];
  history: RoundResult[];
}

export const CATEGORY_LABELS: Record<Category, string> = {
  family: 'משפחה',
  friends: 'חברים',
  school: 'בית ספר',
  clubs: 'חוגים',
  gaming: 'גיימינג',
  dnd: 'D&D',
  stuff: 'דברים שחשובים לי',
};

export const CATEGORY_EMOJI: Record<Category, string> = {
  family: '🏠',
  friends: '🧑‍🤝‍🧑',
  school: '🎒',
  clubs: '🏀',
  gaming: '🎮',
  dnd: '🐉',
  stuff: '🧩',
};
