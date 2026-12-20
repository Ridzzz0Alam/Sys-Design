package com.sysdesign.app.data.content

import com.sysdesign.app.data.model.Question

/** 120 original system design questions, 24 per topic, tagged by difficulty with per-option rationales. */
object QuestionBank {

    val all: List<Question> get() = shuffledAll

    private val shuffledAll: List<Question> by lazy {
        (coreTopicQuestions + systemTopicQuestions).map { it.shuffled() }
    }

    val byId: Map<String, Question> by lazy { all.associateBy { it.id } }

    /**
     * Options and their rationales are written with the answer in a fixed slot for readability;
     * shuffle them deterministically in lockstep per question so the right answer lands in
     * different slots while optionNotes stay aligned with options.
     */
    private fun Question.shuffled(): Question {
        val order = options.indices.shuffled(kotlin.random.Random(id.hashCode()))
        return copy(
            options = order.map { options[it] },
            answer = order.indexOf(answer),
            optionNotes = if (optionNotes.size == options.size) order.map { optionNotes[it] } else optionNotes,
        )
    }
}
