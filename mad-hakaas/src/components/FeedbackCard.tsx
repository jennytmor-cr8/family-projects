import type { ResponseOption, Scenario } from '../types/game';
import { Meter } from './Meter';
import { emotionCopy, gapCopy } from '../utils/scoring';

interface Props {
  scenario: Scenario;
  emotion: number;
  severityGuess: number;
  chosen: ResponseOption;
  xpGained: number;
  onContinue: () => void;
  continueLabel: string;
}

export function FeedbackCard({
  scenario,
  emotion,
  severityGuess,
  chosen,
  xpGained,
  onContinue,
  continueLabel,
}: Props) {
  const gap = Math.abs(emotion - scenario.eventSeverity);
  const copy = gapCopy(gap);
  const guessGap = Math.abs(severityGuess - scenario.eventSeverity);

  return (
    <div className="card">
      <h2 className="question">🎯 בוא נראה</h2>

      <Meter emotion={emotion} event={scenario.eventSeverity} />

      <div className="gap-pill">
        <span aria-hidden="true">{copy.emoji}</span>
        <span>{copy.headline}</span>
      </div>

      <div className="callout">{emotionCopy(scenario, emotion)}</div>

      <div className="callout spot">
        <strong>איך דירגת את גודל האירוע: </strong>
        {severityGuess}/10. במשחק הוא מסומן {scenario.eventSeverity}/10
        {guessGap <= 1 ? ' — קלעת כמעט בדיוק.' : guessGap <= 3 ? ' — די קרוב.' : ' — אתה רואה את זה אחרת, וזה בסדר. זו נקודת התחלה לשיחה, לא אמת מוחלטת.'}
      </div>

      <div className={`callout ${chosen.isProportional ? 'good' : 'think'}`}>
        <strong>{chosen.isProportional ? '✨ התגובה שבחרת מתאימה. ' : '🤔 בוא נחשוב על זה. '}</strong>
        <span className="chosen-line">
          בחרת: <b>{chosen.text}</b>
        </span>
        <div style={{ marginTop: 6 }}>{chosen.explanation}</div>
      </div>

      {scenario.note && <div className="callout">{scenario.note}</div>}

      <div className="xp-gain">+{xpGained} XP</div>

      <button className="btn btn-primary" style={{ marginTop: 14 }} onClick={onContinue}>
        {continueLabel}
      </button>
    </div>
  );
}
