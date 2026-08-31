interface Props {
  totalXp: number;
  onStart: (mode: 'quick' | 'challenge') => void;
  onProgress: () => void;
  onParent: () => void;
}

export function Home({ totalXp, onStart, onProgress, onParent }: Props) {
  const bars = [42, 68, 96, 74, 52, 80, 60];
  return (
    <>
      <div className="hero">
        <div className="hero-meter" aria-hidden="true">
          {bars.map((h, i) => (
            <span
              key={i}
              className="hero-bar"
              style={{ height: h, animationDelay: `${i * 0.12}s` }}
            />
          ))}
        </div>
        <h1 className="hero-title">
          <span className="bolt" aria-hidden="true">⚡</span> מד הכעס
        </h1>
        <p className="hero-sub">
          משחק שבו לומדים משהו חשוב: אפשר לכעוס מאוד ועדיין לבחור מה לעשות.
        </p>
        {totalXp > 0 && <span className="xp-chip">{totalXp} XP עד עכשיו</span>}
      </div>

      <div className="menu">
        <button className="btn btn-primary" onClick={() => onStart('quick')}>
          ⚡ סיבוב מהיר — 5 סיטואציות
        </button>
        <button className="btn btn-secondary" onClick={() => onStart('challenge')}>
          🏆 אתגר — 10 סיטואציות
        </button>
        <button className="btn btn-ghost" onClick={onProgress}>
          📊 ההתקדמות שלי
        </button>
      </div>
      <p className="menu-note">הכל נשמר במכשיר הזה. אין צורך בחשבון.</p>

      <button className="adult-link" onClick={onParent}>
        👨‍👩‍👦 למבוגר
      </button>
    </>
  );
}
