package com.family.mathmod;

import com.family.mathmod.question.Question;
import com.family.mathmod.question.Topic;
import com.family.mathmod.reward.Reward;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Per-player server-side state (kept in memory; reset when the server restarts). */
class PlayerState {
    final Set<Topic> topics = EnumSet.noneOf(Topic.class);
    int streak = 0;
    int ticksLeft = -1;
    int qid = 0;
    int pendingAge = 0;
    Question pendingQuestion;
    List<Reward> pendingRewards;

    boolean busy() {
        return pendingQuestion != null || pendingRewards != null;
    }

    List<Topic> topicList() {
        return new ArrayList<>(topics);
    }
}
