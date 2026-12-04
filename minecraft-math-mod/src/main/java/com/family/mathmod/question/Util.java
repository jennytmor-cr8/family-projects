package com.family.mathmod.question;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

final class Util {
    private Util() {}

    static int pick(Random r, int lo, int hi) {
        return lo + r.nextInt(hi - lo + 1);
    }

    static <T> T oneOf(Random r, List<T> list) {
        return list.get(r.nextInt(list.size()));
    }

    static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    static String plain(BigDecimal d) {
        BigDecimal s = d.stripTrailingZeros();
        if (s.scale() < 0) s = s.setScale(0);
        return s.toPlainString();
    }

    /** A numeric question: typed answer, or (30% of the time if allowed) multiple choice. */
    static Question numeric(Random r, String prompt, String expr, long answer, boolean allowChoice) {
        if (allowChoice && r.nextInt(10) < 3) {
            return new Question(prompt, expr, numericChoices(r, answer), Long.toString(answer));
        }
        return new Question(prompt, expr, List.of(), Long.toString(answer));
    }

    static List<String> numericChoices(Random r, long ans) {
        Set<Long> set = new LinkedHashSet<>();
        set.add(ans);
        List<Long> deltas = new ArrayList<>(List.of(1L, -1L, 2L, -2L, 10L, -10L, 5L, -5L, 100L, -100L));
        Collections.shuffle(deltas, r);
        for (long d : deltas) {
            if (set.size() >= 4) break;
            if (ans + d >= 0) set.add(ans + d);
        }
        while (set.size() < 4) set.add(ans + 1 + r.nextInt(30));
        List<String> out = new ArrayList<>();
        for (long v : set) out.add(Long.toString(v));
        Collections.shuffle(out, r);
        return out;
    }

    static Question choice(Random r, String prompt, String expr, String answer, List<String> options) {
        List<String> shuffled = new ArrayList<>(options);
        Collections.shuffle(shuffled, r);
        return new Question(prompt, expr, shuffled, answer);
    }
}
