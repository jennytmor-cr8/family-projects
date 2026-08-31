import { useState } from 'react';
import type { StoredProgress } from '../types/game';
import { CATEGORY_LABELS } from '../types/game';

interface Props {
  progress: StoredProgress;
  onReset: () => void;
  onHome: () => void;
}

export function ParentDashboard({ progress, onReset, onHome }: Props) {
  const [answer, setAnswer] = useState('');
  const [open, setOpen] = useState(false);
  const [error, setError] = useState(false);
  const [confirmReset, setConfirmReset] = useState(false);

  if (!open) {
    return (
      <div className="card">
        <h1 className="question">👨‍👩‍👦 מסך למבוגר</h1>
        <p className="hint">כדי להיכנס, כמה זה 7 + 5?</p>
        <input
          className="gate-input"
          inputMode="numeric"
          value={answer}
          aria-label="תשובה לשאלת הכניסה"
          onChange={(e) => {
            setAnswer(e.target.value);
            setError(false);
          }}
          onKeyDown={(e) => {
            if (e.key === 'Enter') {
              if (answer.trim() === '12') setOpen(true);
              else setError(true);
            }
          }}
        />
        {error && <div className="callout think">לא זה. נסו שוב.</div>}
        <div className="btn-row">
          <button className="btn btn-ghost" onClick={onHome}>חזרה</button>
          <button
            className="btn btn-primary"
            onClick={() => (answer.trim() === '12' ? setOpen(true) : setError(true))}
          >
            כניסה
          </button>
        </div>
      </div>
    );
  }

  const history = [...progress.history].reverse();

  return (
    <>
      <div className="card">
        <h1 className="question">👨‍👩‍👦 מסך למבוגר</h1>
        <p className="parent-note">
          כאן מופיעה היסטוריית המשחק מהמכשיר הזה בלבד. זה לא כלי אבחון ואין כאן ציון —
          רק תיעוד של מה הוצג ומה נבחר, כדי שיהיה על מה לדבר.
        </p>
        <div className="stat-grid" style={{ marginTop: 14 }}>
          <div className="stat">
            <div className="stat-num">{progress.roundsPlayed}</div>
            <div className="stat-label">סיבובים</div>
          </div>
          <div className="stat">
            <div className="stat-num">{progress.proportionalCount}</div>
            <div className="stat-label">תגובות פרופורציונליות</div>
          </div>
        </div>
      </div>

      <div className="card">
        <h2 className="section-title">היסטוריה מקומית</h2>
        {history.length === 0 && <p className="empty">אין עדיין היסטוריה.</p>}
        {history.map((r, i) => (
          <div className="history-item" key={`${r.scenarioId}-${r.playedAt}-${i}`}>
            <div className="meta">
              {CATEGORY_LABELS[r.category]} · {new Date(r.playedAt).toLocaleString('he-IL')}
            </div>
            <div style={{ marginTop: 4 }}>
              {r.emoji} {r.scenarioText}
            </div>
            <div className="row">
              <span className="pill event">דירוג האירוע במשחק: {r.eventSeverity}</span>
              <span className="pill emotion">הרגש שדורג: {r.emotionRating}</span>
              <span className={`pill ${r.wasProportional ? 'ok' : 'mid'}`}>
                {r.wasProportional ? 'תגובה פרופורציונלית' : 'תגובה חזקה מהאירוע'}
              </span>
            </div>
            <div style={{ marginTop: 6 }} className="meta">
              נבחר: {r.chosenText}
            </div>
          </div>
        ))}
      </div>

      <div className="card">
        {!confirmReset ? (
          <button className="btn btn-ghost" onClick={() => setConfirmReset(true)}>
            איפוס היסטוריה
          </button>
        ) : (
          <>
            <p className="parent-note">למחוק את כל ההיסטוריה, ה-XP וה-badges מהמכשיר הזה?</p>
            <div className="btn-row" style={{ marginTop: 10 }}>
              <button className="btn btn-ghost" onClick={() => setConfirmReset(false)}>ביטול</button>
              <button
                className="btn btn-primary"
                onClick={() => {
                  onReset();
                  setConfirmReset(false);
                }}
              >
                כן, למחוק
              </button>
            </div>
          </>
        )}
      </div>

      <button className="btn btn-secondary" onClick={onHome}>חזרה למסך הבית</button>
    </>
  );
}
