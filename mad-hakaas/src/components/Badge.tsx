import type { BadgeDef } from '../data/badges';

interface Props {
  badge: BadgeDef;
  locked?: boolean;
}

export function Badge({ badge, locked }: Props) {
  return (
    <div className={`badge ${locked ? 'locked' : ''}`}>
      <span className="badge-emoji" aria-hidden="true">{badge.emoji}</span>
      <div>
        <div className="badge-title">{badge.title}</div>
        <div className="badge-desc">{locked ? 'עוד לא נפתח' : badge.description}</div>
      </div>
    </div>
  );
}
