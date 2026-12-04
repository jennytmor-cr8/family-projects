package com.family.mathmod.question;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

import static com.family.mathmod.question.Util.*;

/**
 * Generates questions. Pure Java (no Minecraft classes) so it can be unit-tested anywhere.
 * Difficulty follows school grades 1-6: a grade is drawn uniformly from 1..maxGrade.
 */
public final class QuestionFactory {
    private QuestionFactory() {}

    public static Question generate(Topic topic, Random r, int maxGrade) {
        int g = pick(r, 1, Math.max(1, Math.min(6, maxGrade)));
        return switch (topic) {
            case ADD_SUB -> addSub(r, g);
            case MULT_DIV -> multDiv(r, g);
            case FRACTIONS -> fractions(r, g);
            case GEOMETRY -> geometry(r, g);
        };
    }

    // ---------------------------------------------------------------- add / sub

    static Question addSub(Random r, int g) {
        if (g == 6 && r.nextInt(3) == 0) return decimalAddSub(r);
        int max = switch (g) {
            case 1 -> 20;
            case 2 -> 100;
            case 3 -> 1000;
            case 4 -> 10000;
            default -> 100000;
        };
        boolean add = r.nextBoolean();
        long a, b, res;
        if (add) {
            a = pick(r, 1, max - 1);
            b = pick(r, 1, (int) (max - a));
            res = a + b;
        } else {
            a = pick(r, 2, max);
            b = pick(r, 1, (int) a - 1);
            res = a - b;
        }
        if (g <= 3 && r.nextInt(4) == 0) {
            // missing number
            if (add) return numeric(r, "השלימו את המספר החסר", "? + " + b + " = " + res, a, true);
            return numeric(r, "השלימו את המספר החסר", a + " - ? = " + res, b, true);
        }
        return numeric(r, "פתרו את התרגיל", a + (add ? " + " : " - ") + b + " = ?", res, true);
    }

    private static Question decimalAddSub(Random r) {
        BigDecimal a = BigDecimal.valueOf(pick(r, 100, 9999), 2);
        BigDecimal b = BigDecimal.valueOf(pick(r, 100, 9999), 2);
        boolean add = r.nextBoolean();
        if (!add && a.compareTo(b) < 0) {
            BigDecimal t = a; a = b; b = t;
        }
        BigDecimal res = add ? a.add(b) : a.subtract(b);
        return new Question("פתרו את התרגיל",
                a.toPlainString() + (add ? " + " : " - ") + b.toPlainString() + " = ?",
                List.of(), plain(res));
    }

    // ---------------------------------------------------------------- mult / div

    static Question multDiv(Random r, int g) {
        int aLo, aHi, bLo, bHi;
        switch (g) {
            case 1, 2 -> { aLo = 1; aHi = 5; bLo = 1; bHi = 5; }
            case 3 -> { aLo = 1; aHi = 10; bLo = 1; bHi = 10; }
            case 4 -> { aLo = 11; aHi = 99; bLo = 2; bHi = 9; }
            case 5 -> { aLo = 12; aHi = 40; bLo = 11; bHi = 30; }
            default -> { aLo = 100; aHi = 999; bLo = 2; bHi = 9; }
        }
        int a = pick(r, aLo, aHi), b = pick(r, bLo, bHi);
        int p = a * b;
        return switch (r.nextInt(3)) {
            case 0 -> numeric(r, "פתרו את התרגיל", a + " × " + b + " = ?", p, true);
            case 1 -> numeric(r, "פתרו את התרגיל", p + " ÷ " + b + " = ?", a, true);
            default -> numeric(r, "השלימו את המספר החסר", "? × " + b + " = " + p, a, true);
        };
    }

    // ---------------------------------------------------------------- fractions & percent

    private record Gen(int minGrade, Function<Random, Question> fn) {}

    static Question fractions(Random r, int g) {
        List<Gen> gens = List.of(
                new Gen(1, Fractions::fractionOfNumber),
                new Gen(3, Fractions::compare),
                new Gen(4, Fractions::equivalent),
                new Gen(4, Fractions::addSameDenominator),
                new Gen(5, Fractions::percentOf),
                new Gen(5, Fractions::fractionToPercent),
                new Gen(6, Fractions::addUnlike));
        List<Gen> ok = new ArrayList<>();
        for (Gen x : gens) if (x.minGrade <= g) ok.add(x);
        return oneOf(r, ok).fn.apply(r);
    }

    /** Fraction helpers, nested so the generators above stay readable. */
    static final class Fractions {
        static Question fractionOfNumber(Random r) {
            int d = oneOf(r, List.of(2, 2, 4, 3, 5, 10));
            int num = d == 2 || d == 4 ? 1 : pick(r, 1, d - 1);
            if (d == 4 && r.nextBoolean()) num = pick(r, 1, 3);
            int k = pick(r, 1, 10);
            int n = d * k;
            return numeric(r, "חשבו את השבר מהמספר", num + "/" + d + " × " + n + " = ?", (long) num * k, true);
        }

        static Question compare(Random r) {
            int d = pick(r, 3, 12);
            int x = pick(r, 1, d - 1), y;
            do { y = pick(r, 1, d - 1); } while (y == x);
            String f1, f2, big;
            if (r.nextBoolean()) { // same denominator
                f1 = x + "/" + d; f2 = y + "/" + d; big = x > y ? f1 : f2;
            } else { // same numerator: the smaller denominator is the bigger fraction
                int d2;
                do { d2 = pick(r, 3, 12); } while (d2 == d);
                int n = pick(r, 1, Math.min(d, d2) - 1);
                f1 = n + "/" + d; f2 = n + "/" + d2; big = d < d2 ? f1 : f2;
            }
            return choice(r, "איזה שבר גדול יותר?", "", big, List.of(f1, f2));
        }

        static Question equivalent(Random r) {
            int d = pick(r, 2, 6), n = pick(r, 1, d - 1), k = pick(r, 2, 5);
            return numeric(r, "השלימו שבר שווה ערך", n + "/" + d + " = ?/" + (d * k), (long) n * k, true);
        }

        static Question addSameDenominator(Random r) {
            int d = pick(r, 4, 12);
            int n1 = pick(r, 1, d - 2), n2 = pick(r, 1, d - 1 - n1);
            return fractionChoice(r, "חברו את השברים", n1 + "/" + d + " + " + n2 + "/" + d + " = ?", n1 + n2, d);
        }

        static Question addUnlike(Random r) {
            for (int tries = 0; tries < 50; tries++) {
                int d1 = pick(r, 2, 6), k = pick(r, 2, 3), d2 = d1 * k;
                int n1 = pick(r, 1, d1 - 1), n2 = pick(r, 1, d2 - 1);
                int num = n1 * k + n2;
                if (num >= d2) continue;
                return fractionChoice(r, "חברו את השברים", n1 + "/" + d1 + " + " + n2 + "/" + d2 + " = ?", num, d2);
            }
            return fractionChoice(r, "חברו את השברים", "1/2 + 1/4 = ?", 3, 4);
        }

        /** Multiple-choice fraction question; the answer is stored reduced. */
        private static Question fractionChoice(Random r, String prompt, String expr, int num, int den) {
            // num/den may be given unreduced; reduce first.
            int gg = gcd(num, den);
            num /= gg; den /= gg;
            String answer = num + "/" + den;
            Set<String> set = new LinkedHashSet<>();
            set.add(answer);
            int[][] cands = {{num + 1, den}, {Math.max(1, num - 1), den}, {num, den + 1}, {num + 1, den + 1},
                    {num, Math.max(2, den - 1)}, {num + 2, den}, {num, den + 2}};
            List<int[]> shuffled = new ArrayList<>(List.of(cands));
            Collections.shuffle(shuffled, r);
            for (int[] c : shuffled) {
                if (set.size() >= 4) break;
                if (c[0] <= 0 || c[1] <= 0) continue;
                int g2 = gcd(c[0], c[1]);
                int cn = c[0] / g2, cd = c[1] / g2;
                if (cn == num && cd == den) continue; // equals the answer
                set.add(cn + "/" + cd);
            }
            int extra = 3;
            while (set.size() < 4) set.add((num + extra++) + "/" + (den + 7));
            return choice(r, prompt, expr, answer, new ArrayList<>(set));
        }

        static Question percentOf(Random r) {
            int p = oneOf(r, List.of(10, 20, 25, 50, 75, 5));
            int step = 100 / gcd(p, 100);
            int n = step * pick(r, 1, 10);
            return numeric(r, "חשבו את האחוז מהמספר", p + "% × " + n + " = ?", (long) p * n / 100, true);
        }

        static Question fractionToPercent(Random r) {
            int d = oneOf(r, List.of(2, 4, 5, 10, 20, 25));
            int n = pick(r, 1, d - 1);
            return numeric(r, "המירו שבר לאחוזים", n + "/" + d + " = ?%", (long) n * 100 / d, true);
        }
    }

    // ---------------------------------------------------------------- geometry & measures

    static Question geometry(Random r, int g) {
        List<Gen> gens = List.of(
                new Gen(1, Geo::sides),
                new Gen(2, Geo::perimeter),
                new Gen(3, Geo::areaRect),
                new Gen(3, Geo::areaSquare),
                new Gen(3, Geo::units),
                new Gen(3, Geo::angleType),
                new Gen(4, Geo::thirdAngle),
                new Gen(5, Geo::areaTriangle),
                new Gen(6, Geo::circle),
                new Gen(6, Geo::volume));
        List<Gen> ok = new ArrayList<>();
        for (Gen x : gens) if (x.minGrade <= g) ok.add(x);
        return oneOf(r, ok).fn.apply(r);
    }

    static final class Geo {
        static Question sides(Random r) {
            String[] names = {"למשולש", "לריבוע", "למלבן", "למחומש", "למשושה", "למתומן"};
            int[] n = {3, 4, 4, 5, 6, 8};
            int i = r.nextInt(names.length);
            return numeric(r, "כמה צלעות יש " + names[i] + "?", "", n[i], true);
        }

        static Question perimeter(Random r) {
            int a = pick(r, 2, 15), b = pick(r, 2, 15);
            return numeric(r, "מהו ההיקף של מלבן שאורכו " + a + " ורוחבו " + b + "?", "", 2L * (a + b), true);
        }

        static Question areaRect(Random r) {
            int a = pick(r, 2, 12), b = pick(r, 2, 12);
            return numeric(r, "מהו השטח של מלבן שאורכו " + a + " ורוחבו " + b + "?", "", (long) a * b, true);
        }

        static Question areaSquare(Random r) {
            int a = pick(r, 2, 15);
            return numeric(r, "מהו השטח של ריבוע שאורך צלעו " + a + "?", "", (long) a * a, true);
        }

        static Question units(Random r) {
            String[][] u = {
                    {"מטרים", "סנטימטרים", "100"},
                    {"קילומטרים", "מטרים", "1000"},
                    {"קילוגרמים", "גרמים", "1000"},
                    {"שעות", "דקות", "60"},
                    {"דקות", "שניות", "60"},
                    {"ליטרים", "מיליליטרים", "1000"}};
            String[] x = oneOf(r, List.of(u));
            int q = pick(r, 2, 9), f = Integer.parseInt(x[2]);
            return numeric(r, "המירו " + q + " " + x[0] + " ל" + x[1], "", (long) q * f, true);
        }

        static Question angleType(Random r) {
            int deg = oneOf(r, List.of(30, 45, 60, 80, 90, 100, 120, 135, 150, 170, 180));
            String ans = deg < 90 ? "חדה" : deg == 90 ? "ישרה" : deg < 180 ? "קהה" : "שטוחה";
            return choice(r, "איזו זווית היא זווית של " + deg + " מעלות?", "", ans,
                    List.of("חדה", "ישרה", "קהה", "שטוחה"));
        }

        static Question thirdAngle(Random r) {
            int a = pick(r, 30, 80), b = pick(r, 30, 80);
            return numeric(r, "במשולש שתי זוויות הן " + a + " ו-" + b + " מעלות. כמה מעלות הזווית השלישית?",
                    "", 180 - a - b, true);
        }

        static Question areaTriangle(Random r) {
            int b, h;
            do { b = pick(r, 2, 20); h = pick(r, 2, 20); } while ((b * h) % 2 != 0);
            return numeric(r, "מהו השטח של משולש שבסיסו " + b + " וגובהו " + h + "?", "", (long) b * h / 2, true);
        }

        static Question circle(Random r) {
            int rad = pick(r, 1, 10);
            BigDecimal res = BigDecimal.valueOf(2 * rad).multiply(new BigDecimal("3.14")).setScale(2, RoundingMode.HALF_UP);
            return new Question("מהו ההיקף של עיגול שרדיוסו " + rad + "? (π = 3.14)", "", List.of(), plain(res));
        }

        static Question volume(Random r) {
            int a = pick(r, 2, 9), b = pick(r, 2, 9), c = pick(r, 2, 9);
            return numeric(r, "מהו הנפח של תיבה שאורכה " + a + ", רוחבה " + b + " וגובהה " + c + "?", "", (long) a * b * c, true);
        }
    }
}
