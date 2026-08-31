interface Props {
  current: number;
  total: number;
}

export function ProgressBar({ current, total }: Props) {
  const pct = Math.min(100, Math.round((current / total) * 100));
  return (
    <>
      <div className="round-label">
        סיבוב {Math.min(current + 1, total)} מתוך {total}
      </div>
      <div
        className="progress"
        role="progressbar"
        aria-valuemin={0}
        aria-valuemax={total}
        aria-valuenow={current}
        aria-label="התקדמות במשחק"
      >
        <div className="progress-fill" style={{ width: `${pct}%` }} />
      </div>
    </>
  );
}
