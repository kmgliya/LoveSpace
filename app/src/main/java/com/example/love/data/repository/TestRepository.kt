package com.example.love.data.repository

import com.example.love.data.model.RelationshipStage
import com.example.love.data.model.TestAnswerOption
import com.example.love.data.model.TestQuestion

object TestRepository {

    fun getQuestions(): List<TestQuestion> {
        return listOf(
            // Блок 1: Время вместе
            TestQuestion(
                id = 1,
                text = "Как давно вы вместе?",
                options = listOf(
                    opt("До 6 месяцев", RelationshipStage.SPARK),
                    opt("6–18 месяцев", RelationshipStage.LANDING),
                    opt("1,5–3 года", RelationshipStage.TURBULENCE),
                    opt("3–7 лет", RelationshipStage.FOUNDATION),
                    opt("Больше 7 лет", RelationshipStage.HARMONY),
                )
            ),

            // Блок 2: Ощущения
            TestQuestion(
                id = 2,
                text = "Когда ты думаешь о партнёре, что чувствуешь в первую очередь?",
                options = listOf(
                    opt("Бабочки в животе, хочу быть рядом всегда", RelationshipStage.SPARK),
                    opt("Тепло, но уже без «бабочек»", RelationshipStage.LANDING),
                    opt("Иногда раздражение, иногда нежность", RelationshipStage.TURBULENCE),
                    opt("Спокойствие и уверенность", RelationshipStage.FOUNDATION),
                    opt("Глубокая привязанность и принятие", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 3,
                text = "Как часто вы ссоритесь?",
                options = listOf(
                    opt("Почти никогда, всё идеально", RelationshipStage.SPARK),
                    opt("Начинаем замечать раздражение", RelationshipStage.LANDING),
                    opt("Конфликты случаются и бывают сильными", RelationshipStage.TURBULENCE),
                    opt("Научились решать споры", RelationshipStage.FOUNDATION),
                    opt("Конфликты редки, решаем спокойно", RelationshipStage.HARMONY),
                )
            ),

            // Блок 3: Знание друг друга
            TestQuestion(
                id = 4,
                text = "Знаешь ли ты, что бесит партнёра в быту?",
                options = listOf(
                    opt("Не особо, ещё узнаём друг друга", RelationshipStage.SPARK),
                    opt("Знаю пару вещей", RelationshipStage.LANDING),
                    opt("Знаю хорошо, иногда это и проблема", RelationshipStage.TURBULENCE),
                    opt("Знаю и умею с этим работать", RelationshipStage.FOUNDATION),
                    opt("Знаю наизусть и принимаю полностью", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 5,
                text = "Вы обсуждали совместное будущее (жильё, дети, планы)?",
                options = listOf(
                    opt("Нет, рано", RelationshipStage.SPARK),
                    opt("Намекали, но серьёзно не говорили", RelationshipStage.LANDING),
                    opt("Пытались, но это вызвало споры", RelationshipStage.TURBULENCE),
                    opt("Обсудили и договорились", RelationshipStage.FOUNDATION),
                    opt("Живём по этим договорённостям", RelationshipStage.HARMONY),
                )
            ),

            // Блок 4: Быт и пространство
            TestQuestion(
                id = 6,
                text = "Вы живёте вместе?",
                options = listOf(
                    opt("Нет", RelationshipStage.SPARK, RelationshipStage.LANDING),
                    opt("Иногда ночуем друг у друга", RelationshipStage.LANDING),
                    opt("Недавно съехались", RelationshipStage.TURBULENCE),
                    opt("Живём вместе больше года", RelationshipStage.FOUNDATION),
                    opt("Давно, всё устоялось", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 7,
                text = "Есть ли у вас распределение бытовых обязанностей?",
                options = listOf(
                    opt("Нет, не нужно пока", RelationshipStage.SPARK),
                    opt("Как-то само складывается", RelationshipStage.LANDING),
                    opt("Есть, но часто возникают споры", RelationshipStage.TURBULENCE),
                    opt("Договорились и в основном соблюдаем", RelationshipStage.FOUNDATION),
                    opt("Всё работает как система", RelationshipStage.HARMONY),
                )
            ),

            // Блок 5: Кризисы
            TestQuestion(
                id = 8,
                text = "Был ли момент, когда вы чуть не расстались?",
                options = listOf(
                    opt("Нет", RelationshipStage.SPARK, RelationshipStage.LANDING),
                    opt("Были мысли, но не говорили вслух", RelationshipStage.LANDING, RelationshipStage.TURBULENCE),
                    opt("Да, был серьёзный кризис", RelationshipStage.TURBULENCE),
                    opt("Да, пережили и стали ближе", RelationshipStage.FOUNDATION, RelationshipStage.HARMONY),
                    opt("Да, пережили и стали сильнее", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 9,
                text = "Как вы миритесь после ссор?",
                options = listOf(
                    opt("Ссор почти нет", RelationshipStage.SPARK),
                    opt("Один идёт на уступки", RelationshipStage.LANDING),
                    opt("Сложно, иногда долго обижаемся", RelationshipStage.TURBULENCE),
                    opt("Умеем говорить о чувствах", RelationshipStage.FOUNDATION),
                    opt("Есть свои ритуалы примирения", RelationshipStage.HARMONY),
                )
            ),

            // Блок 6: Глубина
            TestQuestion(
                id = 10,
                text = "Вы знаете главные страхи и мечты друг друга?",
                options = listOf(
                    opt("Только начинаем узнавать", RelationshipStage.SPARK),
                    opt("Знаем поверхностно", RelationshipStage.LANDING),
                    opt("Знаем, но редко обсуждаем", RelationshipStage.TURBULENCE),
                    opt("Обсуждали глубоко", RelationshipStage.FOUNDATION),
                    opt("Это основа наших отношений", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 11,
                text = "Есть ли у вас общие ценности (семья, деньги, религия, воспитание детей)?",
                options = listOf(
                    opt("Не обсуждали", RelationshipStage.SPARK),
                    opt("Частично совпадают", RelationshipStage.LANDING),
                    opt("Есть противоречия", RelationshipStage.TURBULENCE),
                    opt("В основном совпадают", RelationshipStage.FOUNDATION),
                    opt("Полностью осознаны и совместимы", RelationshipStage.HARMONY),
                )
            ),

            // Блок 7: Самоощущение в паре
            TestQuestion(
                id = 12,
                text = "Чувствуешь ли ты себя собой рядом с партнёром?",
                options = listOf(
                    opt("Ещё немного стараюсь понравиться", RelationshipStage.SPARK),
                    opt("В основном да", RelationshipStage.LANDING),
                    opt("Иногда теряю себя в конфликтах", RelationshipStage.TURBULENCE),
                    opt("Да, и это ценю", RelationshipStage.FOUNDATION),
                    opt("Полностью, это главное в наших отношениях", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 13,
                text = "Как вы проводите время отдельно?",
                options = listOf(
                    opt("Скучаем и постоянно на связи", RelationshipStage.SPARK),
                    opt("Стараемся быть чаще вместе", RelationshipStage.LANDING),
                    opt("Иногда напрягает «слияние»", RelationshipStage.TURBULENCE),
                    opt("Ценим и личное время, и совместное", RelationshipStage.FOUNDATION),
                    opt("Здоровый баланс, давно выстроен", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 14,
                text = "Есть ли у вас традиции или ритуалы как пары?",
                options = listOf(
                    opt("Нет пока", RelationshipStage.SPARK),
                    opt("Появляются первые", RelationshipStage.LANDING),
                    opt("Есть, но нестабильно", RelationshipStage.TURBULENCE),
                    opt("Да, несколько устоявшихся", RelationshipStage.FOUNDATION),
                    opt("Много, они часть нашей идентичности", RelationshipStage.HARMONY),
                )
            ),
            TestQuestion(
                id = 15,
                text = "Что сейчас точнее всего описывает ваши отношения?",
                options = listOf(
                    opt("Влюблённость и искра", RelationshipStage.SPARK),
                    opt("Привыкаем друг к другу, учимся быть парой", RelationshipStage.LANDING),
                    opt("Много напряжения, но хотим разобраться", RelationshipStage.TURBULENCE),
                    opt("Надёжность и поддержка", RelationshipStage.FOUNDATION),
                    opt("Близость, спокойствие и принятие", RelationshipStage.HARMONY),
                )
            )
        )
    }

    fun calculateStage(answers: Map<Int, Int>): RelationshipStage {
        return calculateStageFromAnswers(answers, getQuestions())
    }

    fun calculateStageFromBothPartners(p1: Map<Int, Int>, p2: Map<Int, Int>): RelationshipStage {
        val questions = getQuestions()
        val totalScores = mutableMapOf<RelationshipStage, Int>().withDefault { 0 }
        totalScores.addScores(calculateScores(p1, questions))
        totalScores.addScores(calculateScores(p2, questions))
        return decideStage(totalScores)
    }

    private fun calculateStageFromAnswers(answers: Map<Int, Int>, questions: List<TestQuestion>): RelationshipStage {
        if (answers.isEmpty()) return RelationshipStage.SPARK
        val scores = calculateScores(answers, questions)
        return decideStage(scores.toMutableMap())
    }

    private fun calculateScores(answers: Map<Int, Int>, questions: List<TestQuestion>): Map<RelationshipStage, Int> {
        val qById = questions.associateBy { it.id }
        val scores = mutableMapOf<RelationshipStage, Int>().withDefault { 0 }

        answers.forEach { (qId, optionIndex) ->
            val q = qById[qId] ?: return@forEach
            val opt = q.options.getOrNull(optionIndex) ?: return@forEach
            opt.scores.forEach { (stage, inc) ->
                scores[stage] = (scores.getValue(stage) + inc)
            }
        }
        return scores
    }

    private fun MutableMap<RelationshipStage, Int>.addScores(other: Map<RelationshipStage, Int>) {
        other.forEach { (stage, v) -> this[stage] = (this.getOrDefault(stage, 0) + v) }
    }

    private fun decideStage(scores: MutableMap<RelationshipStage, Int>): RelationshipStage {
        // Выбираем стадию с максимальным количеством баллов.
        // В случае равенства не возвращаем всегда SPARK (первый элемент),
        // а берём самую "позднюю" стадию из кандидатов.
        val ordered = RelationshipStage.values().toList()
        val maxScore = ordered.maxOfOrNull { scores.getOrDefault(it, 0) } ?: 0
        val candidates = ordered.filter { scores.getOrDefault(it, 0) == maxScore }
        return candidates.lastOrNull() ?: RelationshipStage.SPARK
    }

    private fun opt(text: String, vararg stages: RelationshipStage): TestAnswerOption {
        val scores = stages.associateWith { 1 }
        return TestAnswerOption(text = text, scores = scores)
    }
}