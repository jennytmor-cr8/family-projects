import type { Scenario } from '../types/game';
import { CATEGORY_EMOJI, CATEGORY_LABELS } from '../types/game';

interface Props {
  scenario: Scenario;
}

export function ScenarioCard({ scenario }: Props) {
  return (
    <div className="card">
      <span className="tag">
        <span aria-hidden="true">{CATEGORY_EMOJI[scenario.category]}</span>
        {CATEGORY_LABELS[scenario.category]}
      </span>
      <div className="scenario-emoji" aria-hidden="true">{scenario.emoji}</div>
      <p className="scenario-text">{scenario.scenario}</p>
    </div>
  );
}
