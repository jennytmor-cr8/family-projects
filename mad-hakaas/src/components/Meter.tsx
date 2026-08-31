interface Props {
  emotion: number;
  event: number;
}

/** The signature visual: two meters, one per question, side by side. */
export function Meter({ emotion, event }: Props) {
  return (
    <div className="meter">
      <div className="meter-row">
        <div className="meter-head">
          <span className="who">🔥 הרגש שלך</span>
          <span className="val" style={{ color: 'var(--ember-soft)' }}>{emotion}/10</span>
        </div>
        <div className="meter-track">
          <div className="meter-fill emotion" style={{ width: `${emotion * 10}%` }} />
        </div>
      </div>

      <div className="meter-row">
        <div className="meter-head">
          <span className="who">📏 גודל האירוע</span>
          <span className="val" style={{ color: 'var(--teal-soft)' }}>{event}/10</span>
        </div>
        <div className="meter-track">
          <div className="meter-fill event" style={{ width: `${event * 10}%` }} />
        </div>
        <div className="meter-ticks" aria-hidden="true">
          {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((n) => (
            <span key={n}>{n}</span>
          ))}
        </div>
      </div>
    </div>
  );
}
