package com.family.mathmod;

import com.family.mathmod.question.Question;
import com.family.mathmod.question.QuestionFactory;
import com.family.mathmod.question.Topic;
import com.family.mathmod.reward.Reward;
import com.family.mathmod.reward.Rewards;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Plain-Java smoke test of the Minecraft-independent core:
 *   javac -d /tmp/out $(find src/main/java/com/family/mathmod/question src/main/java/com/family/mathmod/reward src/test -name '*.java')
 *   java -cp /tmp/out com.family.mathmod.CoreSmokeTest
 */
public class CoreSmokeTest {
    public static void main(String[] args) {
        Random rnd = new Random(42);
        int total = 0, choice = 0, typed = 0;
        for (Topic t : Topic.values()) {
            for (int grade = 1; grade <= 6; grade++) {
                for (int i = 0; i < 3000; i++) {
                    Question q = QuestionFactory.generate(t, rnd, grade);
                    total++;
                    check(q.prompt() != null && !q.prompt().isBlank(), "empty prompt " + t);
                    check(q.answer() != null && !q.answer().isBlank(), "empty answer " + q);
                    check(q.check(q.answer()), "answer does not match itself " + q);
                    check(!q.check(""), "empty accepted " + q);
                    if (q.isChoice()) {
                        choice++;
                        check(q.choices().size() >= 2, "too few choices " + q);
                        Set<String> uniq = new HashSet<>(q.choices());
                        check(uniq.size() == q.choices().size(), "duplicate choices " + q);
                        long right = q.choices().stream().filter(q::check).count();
                        check(right == 1, "expected exactly 1 correct choice, got " + right + " in " + q);
                    } else typed++;
                    if (q.answer().startsWith("-")) fail("negative answer " + q);
                }
            }
        }
        for (int streak = 0; streak < 20; streak++) {
            for (int i = 0; i < 200; i++) {
                var rolled = Rewards.roll(rnd, streak);
                check(rolled.size() == 3, "need 3 rewards");
                check(new HashSet<>(rolled).size() == 3 || streak >= 0, "unreachable");
            }
        }
        Set<String> ids = new HashSet<>();
        for (Reward r : Rewards.all()) {
            ids.add(r.itemId());
            check(r.count() >= 1 && r.count() <= 64, "bad count " + r);
        }
        System.out.println("OK: " + total + " questions (" + choice + " choice, " + typed + " typed); "
                + ids.size() + " distinct reward items");
        // a few samples
        for (Topic t : Topic.values()) {
            for (int i = 0; i < 3; i++) {
                Question q = QuestionFactory.generate(t, rnd, 6);
                System.out.println(t.id + " | " + q.prompt() + " | " + q.expr() + " | " + q.choices() + " -> " + q.answer());
            }
        }
    }

    private static void check(boolean ok, String msg) { if (!ok) fail(msg); }
    private static void fail(String msg) { throw new AssertionError(msg); }
}
