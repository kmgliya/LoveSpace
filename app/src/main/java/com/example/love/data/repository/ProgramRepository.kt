package com.example.love.data.repository

import com.example.love.data.model.DevelopmentProgram
import com.example.love.data.model.ProgramExercise
import com.example.love.data.model.RelationshipStage

object ProgramRepository {
    fun getProgramForStage(stage: RelationshipStage): DevelopmentProgram? {
        return when (stage) {

            // ✦ Созвездие Близнецы ♊
            RelationshipStage.SPARK -> DevelopmentProgram(
                fromStage = RelationshipStage.SPARK,
                toStage = RelationshipStage.LANDING,
                exercises = listOf(
                    ProgramExercise(
                        "Карта личности",
                        "Каждый заполняет анкету: любимое, что бесит, как утешить, мечты. Оба должны заполнить 100%."
                    ),
                    ProgramExercise(
                        "10 моментов",
                        "Добавьте 10 фото в общую галерею с подписью «Что я чувствовал в этот момент»."
                    ),
                    ProgramExercise(
                        "7 дней вопросов",
                        "Отвечайте на вопрос дня 7 дней подряд вместе с партнёром — не пропускайте ни одного дня."
                    ),
                    ProgramExercise(
                        "Свидание 2.0",
                        "Устройте свидание, где каждый расскажет о себе что-то, чего партнёр ещё не знает."
                    ),
                    ProgramExercise(
                        "Список желаний",
                        "Напишите по 5 вещей, которые хотите попробовать вместе. Сравните списки."
                    )
                )
            )

            // ✦ Созвездие Лира 🎵
            RelationshipStage.LANDING -> DevelopmentProgram(
                fromStage = RelationshipStage.LANDING,
                toStage = RelationshipStage.TURBULENCE,
                exercises = listOf(
                    ProgramExercise(
                        "Наши границы",
                        "Совместно заполните список Да / Нет / Может быть по быту, досугу и общению."
                    ),
                    ProgramExercise(
                        "Викторина правды",
                        "Пройдите 20 вопросов — угадывайте ответы друг друга. Не угадали — открывается чат для обсуждения."
                    ),
                    ProgramExercise(
                        "День без прикрас",
                        "Проведите день вместе без планов — в обычной домашней обстановке, как есть."
                    ),
                    ProgramExercise(
                        "Честный разговор",
                        "Назовите по 3 вещи, которые иногда раздражают — без обид, в формате игры."
                    ),
                    ProgramExercise(
                        "Ожидания vs реальность",
                        "Каждый пишет, чего ожидал от отношений и что вышло иначе. Обсудите без оценок."
                    )
                )
            )

            // ✦ Созвездие Феникс 🦅
            RelationshipStage.TURBULENCE -> DevelopmentProgram(
                fromStage = RelationshipStage.TURBULENCE,
                toStage = RelationshipStage.FOUNDATION,
                exercises = listOf(
                    ProgramExercise(
                        "Стоп-кран",
                        "Используйте кнопку «Стоп-кран» во время реального конфликта хотя бы 1 раз. Выдержите паузу 15 минут."
                    ),
                    ProgramExercise(
                        "Переводчик обиды",
                        "Напишите по 3 фразы, которые говорите в ссоре. ИИ переведёт их на человеческий язык."
                    ),
                    ProgramExercise(
                        "Карта триггеров",
                        "Запишите, что запускает конфликт у каждого: конкретные слова, ситуации, тон голоса."
                    ),
                    ProgramExercise(
                        "Письмо без отправки",
                        "Напишите партнёру о боли, которую чувствуете. Не отправляйте сразу — перечитайте через день."
                    ),
                    ProgramExercise(
                        "Ритуал примирения",
                        "Придумайте свой ритуал: жест, слово или объятие, которое означает «мы снова вместе»."
                    )
                )
            )

            // ✦ Созвездие Орион ⚔️
            RelationshipStage.FOUNDATION -> DevelopmentProgram(
                fromStage = RelationshipStage.FOUNDATION,
                toStage = RelationshipStage.HARMONY,
                exercises = listOf(
                    ProgramExercise(
                        "Контракт ценностей",
                        "Совместно напишите 10 правил вашей пары. Оба подписывают — оба соблюдают."
                    ),
                    ProgramExercise(
                        "Биржа дел",
                        "Распределите бытовые задачи и ведите учёт 30 дней. За выполнение — баллы и награды."
                    ),
                    ProgramExercise(
                        "Финансовый разговор",
                        "Обсудите и зафиксируйте подход к деньгам: совместный бюджет, раздельный или смешанный."
                    ),
                    ProgramExercise(
                        "Карта мечты",
                        "Опишите совместное будущее через 5 лет: где живёте, чем занимаетесь, какие вы."
                    ),
                    ProgramExercise(
                        "Неделя благодарности",
                        "7 дней подряд каждый пишет партнёру, за что благодарен именно сегодня."
                    )
                )
            )

            // ✦ Созвездие Лебедь 🦢
            RelationshipStage.HARMONY -> DevelopmentProgram(
                fromStage = RelationshipStage.HARMONY,
                toStage = RelationshipStage.HARMONY,
                exercises = listOf(
                    ProgramExercise(
                        "Капсула времени",
                        "Запишите видео-послание друг другу — оно откроется ровно через год."
                    ),
                    ProgramExercise(
                        "Глубокие диалоги",
                        "Отвечайте на философский вопрос вместе раз в неделю — 12 вопросов, 3 месяца глубины."
                    ),
                    ProgramExercise(
                        "Манифест пары",
                        "Напишите текст: «Кто мы как пара, во что верим, зачем мы вместе». Сохраните."
                    ),
                    ProgramExercise(
                        "Ежегодный ритуал",
                        "Придумайте традицию, которую будете повторять каждый год в один и тот же день."
                    ),
                    ProgramExercise(
                        "Письма в будущее",
                        "Напишите письма себе и партнёру «Нам через 10 лет». Спрячьте и не читайте раньше срока."
                    )
                )
            )
        }
    }
}