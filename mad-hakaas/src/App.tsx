import { useState } from 'react';
import type { GameMode, RoundResult, StoredProgress } from './types/game';
import { Home } from './pages/Home';
import { Game } from './pages/Game';
import { Results } from './pages/Results';
import { Progress } from './pages/Progress';
import { ParentDashboard } from './pages/ParentDashboard';
import { addCategory, loadProgress, resetProgress, saveProgress } from './utils/storage';
import { BADGES } from './data/badges';

type View = 'home' | 'game' | 'results' | 'progress' | 'parent';

export default function App() {
  const [view, setView] = useState<View>('home');
  const [mode, setMode] = useState<GameMode>('quick');
  const [progress, setProgress] = useState<StoredProgress>(() => loadProgress());
  const [lastRounds, setLastRounds] = useState<RoundResult[]>([]);

  const startGame = (m: 'quick' | 'challenge') => {
    setMode(m);
    setView('game');
  };

  const finishGame = (rounds: RoundResult[], playedMode: GameMode) => {
    const earned = BADGES.filter((b) => b.earned(rounds)).map((b) => b.id);
    let categories = progress.categoriesPlayed;
    rounds.forEach((r) => {
      categories = addCategory(categories, r.category);
    });

    const next: StoredProgress = {
      totalXp: progress.totalXp + rounds.reduce((s, r) => s + r.xp, 0),
      roundsPlayed: progress.roundsPlayed + rounds.length,
      proportionalCount: progress.proportionalCount + rounds.filter((r) => r.wasProportional).length,
      gamesFinished: progress.gamesFinished + 1,
      challengesFinished: progress.challengesFinished + (playedMode === 'challenge' ? 1 : 0),
      categoriesPlayed: categories,
      badges: Array.from(new Set([...progress.badges, ...earned])),
      history: [...progress.history, ...rounds],
    };

    setProgress(next);
    saveProgress(next);
    setLastRounds(rounds);
    setView('results');
  };

  return (
    <main>
      {view === 'home' && (
        <Home
          totalXp={progress.totalXp}
          onStart={startGame}
          onProgress={() => setView('progress')}
          onParent={() => setView('parent')}
        />
      )}

      {view === 'game' && (
        <Game
          key={`${mode}-${progress.gamesFinished}`}
          mode={mode}
          totalXp={progress.totalXp}
          onFinish={finishGame}
          onExit={() => setView('home')}
        />
      )}

      {view === 'results' && (
        <Results
          rounds={lastRounds}
          mode={mode}
          onPlayAgain={() => setView('game')}
          onHome={() => setView('home')}
        />
      )}

      {view === 'progress' && <Progress progress={progress} onHome={() => setView('home')} />}

      {view === 'parent' && (
        <ParentDashboard
          progress={progress}
          onReset={() => setProgress(resetProgress())}
          onHome={() => setView('home')}
        />
      )}
    </main>
  );
}
