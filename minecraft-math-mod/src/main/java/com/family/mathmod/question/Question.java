package com.family.mathmod.question;

import java.math.BigDecimal;
import java.util.List;

/**
 * One question. If {@code choices} is empty the player types the answer,
 * otherwise they pick one of the choices.
 *
 * @param prompt Hebrew instruction (right-to-left)
 * @param expr   optional left-to-right expression such as "12 + 7 = ?" (may be empty)
 */
public record Question(String prompt, String expr, List<String> choices, String answer) {

    public boolean isChoice() {
        return !choices.isEmpty();
    }

    public boolean check(String given) {
        if (given == null) return false;
        String g = normalize(given);
        if (g.isEmpty()) return false;
        String a = normalize(answer);
        if (g.equals(a)) return true;
        try {
            return new BigDecimal(g).compareTo(new BigDecimal(a)) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static String normalize(String s) {
        return s.trim().replace(',', '.').replace(" ", "").replace("%", "");
    }
}
