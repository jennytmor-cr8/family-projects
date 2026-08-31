import type { GameMode, RoundResult } from '../types/game';
import { Badge } from '../components/Badge';
import { BADGES } from '../data/badges';
import { biggestGapRound } from '../utils/scoring';
import { CATEGORY_LABELS } from '../types/game';

interface Props {
  rounds: RoundResult[];
  mode: GameMode;
  onPlayAgain: () => void;
  onHome: () => void;
}

export function Results({ rounds, mode, onPlayAgain, onHome }: Props) {
  const xp = rounds.reduce((sum, r) => sum + r.xp, 0);
  const good = rounds.filter((r) => r.wasProportional).length;
  const earned = BADGES.filter((b) => b.earned(rounds));
  const top = biggestGapRound(rounds);
  const categories = Array.from(new Set(rounds.map((r) => r.category)));

  return (
    <>
      <div className="card">
        <h1 className="question" style={{ fontSize: '1.6rem' }}>🎉 סיימת!</h1>
        <p className="hint" style={{ marginBottom: 16 }}>
          לא תמיד אפשר לשלוט בכמה משהו מעצבן אותנו. אבל אפשר להתאמן על מה עושים עם הכעס.
        </p>
        <div className="stat-grid">
          <div className="stat">
            <div className="stat-num">{xp}</div>
            <div className="stat-label">XP בסיבוב הזה</div>
          </div>
          <div className="stat">
            <div className="stat-num">{good}/{rounds.length}</div>
            <div className="stat-label">תגובות שהתאימו לאירוע</div>
          </div>
        </div>
        <div className="chip-row" style={{ marginTop: 12 }}>
          {categories.map((c) => (
            <span className="chip" key={c}>{CATEGORY_LABELS[c]}</span>
          ))}
        </div>
      </div>

      {top && (
        <div className="card">
          <h2 className="section-title">🔥 הרגע הכי מעניין שלך</h2>
          <p style={{ margin: '0 0 10px', lineHeight: 1.55 }}>
            <span aria-hidden="true">{top.emoji}</span> {top.scenarioText}
          </p>
          <div className="chip-row">
            <span className="chip">האירוע: {top.eventSeverity}</span>
            <span className="chip">אתה הרגשת: {top.emotionRating}</span>
            <span className="chip">פער: {top.gap}</span>
          </div>
          <div className="callout" style={{ marginTop: 12 }}>
            זה לא אומר שהרגש שלך לא בסדר. זה פשוט אומר שזה משהו ששווה לשים לב אליו.
          </div>
        </div>
      )}

      <div className="card">
        <h2 className="section-title">🎖️ מה פתחת הפעם</h2>
        {earned.length === 0 ? (
          <p className="hint">בסיבוב הזה לא נפתח badge חדש. יש עוד הרבה סיטואציות בדרך.</p>
        ) : (
          <div className="badge-grid">
            {earned.map((b) => (
              <Badge key={b.id} badge={b} />
            ))}
          </div>
        )}
      </div>

      <div className="btn-row">
        <button className="btn btn-secondary" onClick={onHome}>למסך הבית</button>
        <button className="btn btn-primary" onClick={onPlayAgain}>
          {mode === 'quick' ? 'עוד סיבוב מהיר' : 'עוד אתגר'}
        </button>
      </div>
    </>
  );
}
