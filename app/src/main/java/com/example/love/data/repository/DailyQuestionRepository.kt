package com.example.love.data.repository

object DailyQuestionRepository {

    private val questions = listOf(
        "Что ты ценишь во мне сегодня?",
        "В какой момент ты чувствовал(а) мою поддержку?",
        "О чём ты давно хотел(а) поговорить?",
        "Что тебе сегодня во мне понравилось?",
        "Чего ты ждёшь от нашего разговора сегодня?",
        "Какой момент недели запомнился тебе с нами двумя?",
        "Что бы ты хотел(а) услышать от меня чаще?",
        "В чём ты чувствуешь мою заботу?",
        "О чём ты мечтаешь в наших отношениях?",
        "Что тебя обрадовало во мне на этой неделе?"
    )

    /** Вопрос дня по индексу дня года (повторяется год за годом). */
    fun getQuestionOfTheDay(dayOfYear: Int): String {
        return questions[dayOfYear % questions.size]
    }

    /** Вопрос по сохранённому индексу (для "следующий вопрос"). */
    fun getQuestionByIndex(index: Int): String {
        val safe = if (questions.isEmpty()) 0 else (index % questions.size).coerceAtLeast(0)
        return questions[safe]
    }

    fun getAllQuestions(): List<String> = questions
}
