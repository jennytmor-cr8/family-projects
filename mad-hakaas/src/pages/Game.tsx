import { useMemo, useState, useEffect } from 'react';
import type { GameMode, ResponseOption, RoundResult, Scenario } from '../types/game';
import { GameHeader } from '../components/GameHeader';
import { ProgressBar } from '../components/ProgressBar';
import { ScenarioCard } from '../components/ScenarioCard';
import { RatingScale } from '../components/RatingScale';
import { ResponseOptions } from '../components/ResponseOptions';
import { FeedbackCard } from '../components/FeedbackCard';
import { buildRounds, shuffleOptions } from '../utils/random';
import { baseXp, gapOf, XP_REFLECTION, XP_VARIANT } from '../utils/scoring';

type Phase = 'emotion' | 'severity' | 'options' | 'reveal' | 'feedback' | 'variant' | 'reflection';

const CHANGE_LABELS: Record<string, string> = {
  intent: 'הכוונה',
  damage: 'הנזק',
  time: 'הזמן',
  place: 'המקום',
};

interface Props {
  mode: GameMode;
  totalXp: number;
  onFinish: (rounds: RoundResult[], mode: GameMode) => void;
  onExit: () => void;
}

export function Game({ mode, totalXp, onFinish, onExit }: Props) {
  const roundCount = mode === 'quick' ? 5 : 10;
  const scenarios = useMemo<Scenario[]>(() => buildRounds(roundCount), [roundCount]);

  const [index, setIndex] = useState(0);
  const [phase, setPhase] = useState<Phase>('emotion');
  const [emotion, setEmotion] = useState<number | null>(null);
  const [severity, setSeverity] = useState<number | null>(null);
  const [chosenIndex, setChosenIndex] = useState<number | null>(null);
  const [roundXp, setRoundXp] = useState(0);
  const [results, setResults] = useState<RoundResult[]>([]);
  const [reflectionPick, setReflectionPick] = useState<number | null>(null);
  const [variantPick, setVariantPick] = useState<string | null>(null);

  const scenario = scenarios[index];
  const options = useMemo<ResponseOption[]>(
    () => (scenario ? shuffleOptions(scenario.options) : []),
    [scenario],
  );

  // The "same event, different story" prompt only fires if an earlier round in
  // this session came from the same variant group.
  const seenSameGroup =
    !!scenario?.variantGroup &&
    results.some((r) => {
      const prev = scenarios.find((s) => s.id === r.scenarioId);
      return prev?.variantGroup === scenario.variantGroup;
    });

  useEffect(() => {
    if (phase !== 'reveal') return;
    const t = setTimeout(() => setPhase('feedback'), 1400);
    return () => clearTimeout(t);
  }, [phase]);

  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [index, phase]);

  if (!scenario) return null;

  const chosen = chosenIndex !== null ? options[chosenIndex] : null;

  const handleChoose = (i: number) => {
    setChosenIndex(i);
    const opt = options[i];
    const gap = gapOf(emotion ?? 0, scenario.eventSeverity);
    setRoundXp(baseXp(opt.isProportional, gap));
    setPhase('reveal');
  };

  const afterFeedback = () => {
    if (seenSameGroup && scenario.variantChange) {
      setPhase('variant');
      return;
    }
    if (scenario.reflection) {
      setPhase('reflection');
      return;
    }
    commitRound();
  };

  const commitRound = (extra: Partial<RoundResult> = {}, bonusXp = 0) => {
    if (!chosen || emotion === null || severity === null) return;
    const result: RoundResult = {
      scenarioId: scenario.id,
      scenarioText: scenario.scenario,
      emoji: scenario.emoji,
      category: scenario.category,
      eventSeverity: scenario.eventSeverity,
      emotionRating: emotion,
      chosenText: chosen.text,
      wasProportional: chosen.isProportional,
      wasPause: !!chosen.isPause || chosen.text.includes('רגע') || chosen.text.includes('לנשום'),
      gap: gapOf(emotion, scenario.eventSeverity),
      xp: roundXp + bonusXp,
      playedAt: Date.now(),
      ...extra,
    };
    const next = [...results, result];
    setResults(next);

    if (index + 1 >= scenarios.length) {
      onFinish(next, mode);
      return;
    }
    setIndex(index + 1);
    setPhase('emotion');
    setEmotion(null);
    setSeverity(null);
    setChosenIndex(null);
    setRoundXp(0);
    setReflectionPick(null);
    setVariantPick(null);
  };

  const sessionXp = results.reduce((sum, r) => sum + r.xp, 0);

  return (
    <>
      <GameHeader xp={totalXp + sessionXp} onExit={onExit} />
      <ProgressBar current={index} total={scenarios.length} />

      {(phase === 'emotion' || phase === 'severity' || phase === 'options') && (
        <ScenarioCard scenario={scenario} />
      )}

      {phase === 'emotion' && (
        <div className="card">
          <h2 className="question">כמה זה היה מעצבן אותך?</h2>
          <p className="hint">אין פה תשובה נכונה. רק מה שאתה מרגיש.</p>
          <RatingScale
            kind="emotion"
            value={emotion}
            onChange={setEmotion}
            lowLabel="כמעט לא מעצבן"
            highLabel="ממש ממש מעצבן"
            groupLabel="דרג כמה זה עצבן אותך, מ-1 עד 10"
          />
          <button
            className="btn btn-primary"
            style={{ marginTop: 10 }}
            disabled={emotion === null}
            onClick={() => setPhase('severity')}
          >
            המשך
          </button>
        </div>
      )}

      {phase === 'severity' && (
        <div className="card">
          <h2 className="question">ועכשיו שאלה אחרת: כמה הדבר הזה באמת חמור?</h2>
          <p className="hint">לא כמה אתה כועס — כמה האירוע עצמו גדול.</p>
          <RatingScale
            kind="event"
            value={severity}
            onChange={setSeverity}
            lowLabel="אירוע קטן"
            highLabel="אירוע ענק"
            groupLabel="דרג כמה האירוע עצמו גדול, מ-1 עד 10"
          />
          <div className="btn-row" style={{ marginTop: 10 }}>
            <button className="btn btn-ghost" onClick={() => setPhase('emotion')}>
              חזרה
            </button>
            <button
              className="btn btn-primary"
              disabled={severity === null}
              onClick={() => setPhase('options')}
            >
              המשך
            </button>
          </div>
        </div>
      )}

      {phase === 'options' && (
        <div className="card">
          <h2 className="question">אוקיי, אז מה עושים עכשיו?</h2>
          <p className="hint">בחר את התגובה שהכי מתאימה למה שקרה.</p>
          <ResponseOptions options={options} onChoose={handleChoose} chosenIndex={chosenIndex} />
        </div>
      )}

      {phase === 'reveal' && chosen && (
        <div className="card">
          <div className="splash">
            <div className="splash-emoji" aria-hidden="true">
              {chosen.isProportional ? '✨' : '🤔'}
            </div>
            <div className="splash-text">
              {chosen.isProportional ? 'בחירה טובה!' : 'בוא נחשוב על זה.'}
            </div>
          </div>
        </div>
      )}

      {phase === 'feedback' && chosen && emotion !== null && severity !== null && (
        <FeedbackCard
          scenario={scenario}
          emotion={emotion}
          severityGuess={severity}
          chosen={chosen}
          xpGained={roundXp}
          onContinue={afterFeedback}
          continueLabel={index + 1 >= scenarios.length ? 'לסיכום' : 'לסיבוב הבא'}
        />
      )}

      {phase === 'variant' && scenario.variantChange && (
        <div className="card">
          <h2 className="question">🔎 שים לב!</h2>
          <p className="hint">
            הסיפור נראה דומה לסיטואציה שכבר ראית, אבל משהו השתנה. מה השתנה?
          </p>
          <div className="options">
            {['intent', 'damage', 'time', 'place'].map((key) => (
              <button
                key={key}
                className={`option ${variantPick === key ? 'chosen' : ''}`}
                onClick={() => setVariantPick(key)}
                disabled={variantPick !== null}
              >
                <span className="option-key" aria-hidden="true">
                  {variantPick === key ? '●' : '○'}
                </span>
                <span>{CHANGE_LABELS[key]}</span>
              </button>
            ))}
          </div>
          {variantPick && (
            <>
              <div className="callout spot" style={{ marginTop: 14 }}>
                {variantPick === scenario.variantChange
                  ? `בול. מה שהשתנה זה ${CHANGE_LABELS[scenario.variantChange]} — ובגלל זה גם הדירוג של האירוע משתנה.`
                  : `מה שהשתנה כאן זה בעצם ${CHANGE_LABELS[scenario.variantChange]}. אותו סיפור בדיוק, אבל זה מזיז את הדירוג של האירוע.`}
              </div>
              <button
                className="btn btn-primary"
                onClick={() => {
                  const correct = variantPick === scenario.variantChange;
                  if (scenario.reflection) {
                    setRoundXp(roundXp + (correct ? XP_VARIANT : 0));
                    setPhase('reflection');
                  } else {
                    commitRound({ variantSpotted: correct }, correct ? XP_VARIANT : 0);
                  }
                }}
              >
                {index + 1 >= scenarios.length ? 'לסיכום' : 'לסיבוב הבא'}
              </button>
            </>
          )}
        </div>
      )}

      {phase === 'reflection' && scenario.reflection && (
        <div className="card">
          <h2 className="question">{scenario.reflection.question}</h2>
          <div className="options">
            {scenario.reflection.options.map((text, i) => (
              <button
                key={text}
                className={`option ${reflectionPick === i ? 'chosen' : ''}`}
                onClick={() => setReflectionPick(i)}
                disabled={reflectionPick !== null}
              >
                <span className="option-key" aria-hidden="true">
                  {reflectionPick === i ? '●' : '○'}
                </span>
                <span>{text}</span>
              </button>
            ))}
          </div>
          {reflectionPick !== null && (
            <>
              <div className="callout" style={{ marginTop: 14 }}>
                {scenario.reflection.note}
              </div>
              <button
                className="btn btn-primary"
                onClick={() => {
                  const correct = reflectionPick === scenario.reflection!.bestIndex;
                  commitRound(
                    {
                      reflectionCorrect: correct,
                      variantSpotted: variantPick
                        ? variantPick === scenario.variantChange
                        : undefined,
                    },
                    correct ? XP_REFLECTION : 0,
                  );
                }}
              >
                {index + 1 >= scenarios.length ? 'לסיכום' : 'לסיבוב הבא'}
              </button>
            </>
          )}
        </div>
      )}
    </>
  );
}
