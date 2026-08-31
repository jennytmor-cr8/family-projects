import { useRef } from 'react';
import { SCALE_LABELS } from '../utils/scoring';

type Kind = 'emotion' | 'event';

interface Props {
  kind: Kind;
  value: number | null;
  onChange: (value: number) => void;
  lowLabel: string;
  highLabel: string;
  groupLabel: string;
}

const NUMBERS = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10];

export function RatingScale({ kind, value, onChange, lowLabel, highLabel, groupLabel }: Props) {
  const wrapRef = useRef<HTMLDivElement>(null);
  const dragging = useRef(false);

  // Dragging across the scale picks numbers, like a slider.
  const pickFromPoint = (x: number, y: number) => {
    const el = document.elementFromPoint(x, y) as HTMLElement | null;
    const n = el?.closest<HTMLElement>('[data-n]')?.dataset.n;
    if (n) onChange(Number(n));
  };

  const handleKey = (e: React.KeyboardEvent, n: number) => {
    let next: number | null = null;
    if (e.key === 'ArrowRight' || e.key === 'ArrowDown') next = Math.max(1, n - 1);
    if (e.key === 'ArrowLeft' || e.key === 'ArrowUp') next = Math.min(10, n + 1);
    if (e.key === 'Home') next = 1;
    if (e.key === 'End') next = 10;
    if (next === null) return;
    e.preventDefault();
    onChange(next);
    const el = wrapRef.current?.querySelector<HTMLButtonElement>(`[data-n="${next}"]`);
    el?.focus();
  };

  return (
    <div>
      <div
        className={`scale ${kind}`}
        role="radiogroup"
        aria-label={groupLabel}
        ref={wrapRef}
        onPointerDown={(e) => {
          dragging.current = true;
          pickFromPoint(e.clientX, e.clientY);
        }}
        onPointerMove={(e) => {
          if (dragging.current) pickFromPoint(e.clientX, e.clientY);
        }}
        onPointerUp={() => (dragging.current = false)}
        onPointerLeave={() => (dragging.current = false)}
        onPointerCancel={() => (dragging.current = false)}
        style={{ touchAction: 'none' }}
      >
        {NUMBERS.map((n) => (
          <button
            key={n}
            type="button"
            data-n={n}
            role="radio"
            aria-checked={value === n}
            aria-label={`${n} - ${SCALE_LABELS[n]}`}
            tabIndex={value === n || (value === null && n === 1) ? 0 : -1}
            className="scale-btn"
            onClick={() => onChange(n)}
            onKeyDown={(e) => handleKey(e, n)}
          >
            {n}
          </button>
        ))}
      </div>
      <div className="scale-ends">
        <span>1 · {lowLabel}</span>
        <span>10 · {highLabel}</span>
      </div>
      <div className={`scale-readout ${kind}`} aria-live="polite" key={value ?? 0}>
        {value ? `${value} — ${SCALE_LABELS[value]}` : ''}
      </div>
    </div>
  );
}
