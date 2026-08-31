# ⚡ מד הכעס

משחק וובי בעברית לילדים בני ~10, לתרגול ההבחנה בין **עוצמת האירוע**, **עוצמת הרגש** ו**עוצמת התגובה**.

המסר המרכזי: *מותר להרגיש כעס חזק. השאלה היא איזו תגובה מתאימה למה שקרה.*

## הרצה מקומית

```bash
npm install
npm run dev      # http://localhost:5173
npm run build    # יוצר dist/index.html - קובץ HTML יחיד ועצמאי
npm run preview
```

`npm run build` מייצר **קובץ אחד** (`dist/index.html`) עם כל ה-JS וה-CSS בפנים. אפשר לפתוח אותו
בדאבל-קליק, לשלוח בוואטסאפ, או להעלות לכל שרת סטטי.

## בדיקות

```bash
npx esbuild scripts/validate.ts --bundle --platform=node --format=esm --outfile=validate.mjs && node validate.mjs
npx esbuild scripts/flow-test.tsx --bundle --platform=node --format=esm --external:jsdom --loader:.css=empty --outfile=flow.mjs && node flow.mjs
```

- `validate.ts` — בודק את כל 69 הסיטואציות (4 אפשרויות לכל אחת, בדיוק אחת פרופורציונלית, טווחים
  תקינים), 800 הרצות של בניית סבבים (אין כפילויות, לפחות 5 קטגוריות ב-10 סיבובים, רמות עולות),
  ופיזור המיקום של התשובה הנכונה על 4000 ערבובים.
- `flow-test.tsx` — משחק משחק שלם ב-jsdom: שני הסולמות, בחירת תגובה, feedback, מסך "מה השתנה",
  שאלת רפלקציה, סיכום, מסך התקדמות, שער המבוגר ואיפוס היסטוריה.
- `challenge-test.tsx` — אותו דבר במצב אתגר (10 סיבובים).

## מבנה

```
src/
  components/   GameHeader, ProgressBar, ScenarioCard, RatingScale,
                ResponseOptions, FeedbackCard, Meter, Badge
  data/         scenarios.ts (69 סיטואציות), badges.ts
  pages/        Home, Game, Results, Progress, ParentDashboard
  types/        game.ts
  utils/        scoring.ts, storage.ts, random.ts
  App.tsx, main.tsx, styles.css
```

הדאטה מופרד לחלוטין מה-UI. אין לוגיקה של סיטואציה ספציפית בתוך קומפוננטה.

## הוספת סיטואציה

מוסיפים אובייקט ל-`src/data/scenarios.ts`:

```ts
{
  id: 'fam-something',
  category: 'family',          // family | friends | school | clubs | gaming | dnd | stuff
  level: 2,                    // 1 קל | 2 בינוני | 3 tricky
  emoji: '🎮',
  scenario: 'תיאור הסיטואציה.',
  eventSeverity: 5,            // דירוג reference של המשחק, 1-10
  reasonableEmotionRange: [3, 8],
  options: [ /* 4 אפשרויות, בדיוק אחת עם isProportional: true */ ],
  reflection: { /* אופציונלי */ },
  variantGroup: 'pencil',      // אופציונלי - "אותו אירוע, סיפור אחר"
  variantChange: 'intent',
}
```

אחר כך מריצים את `validate.ts` - הוא יתפוס אפשרויות חסרות, שתי תשובות "נכונות", טווחים לא הגיוניים.

## הערות

- **localStorage** עטוף ב-try/catch עם נפילה לזיכרון, כי בהטמעה בתוך iframe מסונדבק הדפדפן חוסם
  אותו. ב-`npm run dev` ובפתיחה מקומית של הקובץ השמירה עובדת רגיל ונשמרת בין רענונים.
- **רענון באמצע משחק** מחזיר למסך הבית. הבחירה הזאת מכוונת: לא רציתי שסיבוב חצי-גמור יישמר
  ויחזיר את הילד לאמצע feedback. ההתקדמות המצטברת (XP, badges, היסטוריה) נשמרת רק בסוף סיבוב מלא.
- **המשחק אינו כלי אבחון.** אין ציון רגשי, אין "רמת כעס", ואין שום מדד שמתאר את הילד. מסך המבוגר
  מציג תיעוד בלבד: מה הוצג, איך דורג, מה נבחר.
