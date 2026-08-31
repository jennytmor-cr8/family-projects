import type { StoredProgress } from '../types/game';
import { CATEGORY_EMOJI, CATEGORY_LABELS } from '../types/game';
import { BADGES } from '../data/badges';
import { Badge } from '../components/Badge';

interface Props {
  progress: StoredProgress;
  onHome: () => void;
}

export function Progress({ progress, onHome }: Props) {
  const unlocked = new Set(progress.badges);
  const hasPlayed = progress.roundsPlayed > 0;

  return (
    <>
      <h1 className="hero-title" style={{ fontSize: '2rem', textAlign: 'center', margin: '10px 0 18px' }}>
        🏆 ההתקדמות שלי
      </h1>

      {!hasPlayed ? (
        <div className="card">
          <p className="empty">
            עוד לא שיחקת סיבוב.
            <br />
            תתחיל בסיבוב מהיר — זה לוקח כמה דקות.
          </p>
        </div>
      ) : (
        <>
          <div className="card">
            <div className="stat-grid">
              <div className="stat">
                <div className="stat-num">{progress.totalXp}</div>
                <div className="stat-label">XP סה"כ</div>
              </div>
              <div className="stat">
                <div className="stat-num">{progress.roundsPlayed}</div>
                <div className="stat-label">סיבובים ששיחקתי</div>
              </div>
              <div className="stat">
                <div className="stat-num">{progress.proportionalCount}</div>
                <div className="stat-label">תגובות שהתאימו לאירוע</div>
              </div>
              <div className="stat">
                <div className="stat-num">{progress.challengesFinished}</div>
                <div className="stat-label">אתגרים שסיימתי</div>
              </div>
            </div>
          </div>

          <div className="card">
            <h2 className="section-title">🗺️ איפה כבר שיחקתי</h2>
            <div className="chip-row">
              {progress.categoriesPlayed.length === 0 && <span className="chip">עוד כלום</span>}
              {progress.categoriesPlayed.map((c) => (
                <span className="chip" key={c}>
                  {CATEGORY_EMOJI[c]} {CATEGORY_LABELS[c]}
                </span>
              ))}
            </div>
          </div>
        </>
      )}

      <div className="card">
        <h2 className="section-title">🎖️ Badges</h2>
        <div className="badge-grid">
          {BADGES.map((b) => (
            <Badge key={b.id} badge={b} locked={!unlocked.has(b.id)} />
          ))}
        </div>
      </div>

      <button className="btn btn-secondary" onClick={onHome}>חזרה למסך הבית</button>
    </>
  );
}
