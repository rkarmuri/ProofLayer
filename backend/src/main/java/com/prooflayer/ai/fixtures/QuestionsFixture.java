package com.prooflayer.ai.fixtures;

import com.prooflayer.verification.domain.QuestionType;

import java.util.List;

public record QuestionsFixture(List<Item> questions) {

    public record Item(int sequence, QuestionType questionType, String skillName, String text) {
    }
}
