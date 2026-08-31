interface Props {
  xp: number;
  onExit?: () => void;
}

export function GameHeader({ xp, onExit }: Props) {
  return (
    <div className="topbar">
      <div className="brand">
        <span className="brand-bolt" aria-hidden="true">⚡</span>
        <span>מד הכעס</span>
      </div>
      <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
        <span className="xp-chip">{xp} XP</span>
        {onExit && (
          <button className="btn btn-ghost" style={{ width: 'auto', padding: '6px 12px' }} onClick={onExit}>
            יציאה
          </button>
        )}
      </div>
    </div>
  );
}
