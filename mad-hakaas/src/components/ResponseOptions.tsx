import type { ResponseOption } from '../types/game';

interface Props {
  options: ResponseOption[];
  onChoose: (index: number) => void;
  chosenIndex?: number | null;
  disabled?: boolean;
}

const KEYS = ['א', 'ב', 'ג', 'ד', 'ה', 'ו'];

export function ResponseOptions({ options, onChoose, chosenIndex = null, disabled }: Props) {
  return (
    <div className="options">
      {options.map((opt, i) => (
        <button
          key={opt.text}
          type="button"
          className={`option ${chosenIndex === i ? 'chosen' : ''}`}
          onClick={() => !disabled && onChoose(i)}
          disabled={disabled}
        >
          <span className="option-key" aria-hidden="true">{KEYS[i]}</span>
          <span>{opt.text}</span>
        </button>
      ))}
    </div>
  );
}
