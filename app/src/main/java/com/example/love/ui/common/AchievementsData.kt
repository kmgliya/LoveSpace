package com.example.love.ui.common

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val isUnlocked: Boolean = false
)

object AchievementsData {
    val all = listOf(
        Achievement("first_star",    "Первая звезда",   "Выполнено первое задание",            "🌟"),
        Achievement("constellation", "Созвездие",       "Первая стадия пройдена полностью",    "✨"),
        Achievement("double_star",   "Двойная звезда",  "Оба выполнили задание в один день",   "💫"),
        Achievement("meteor",        "Метеор",          "3 задания за один день",              "🌠"),
        Achievement("survived",      "Пережили грозу",  "Первый закрытый конфликт",            "🌧"),
        Achievement("no_stopkran",   "Детокс",          "Неделя без нажатия Стоп-крана",       "📵"),
        Achievement("tradition",     "Традиция",        "3 свидания подряд в одно время",      "🗓"),
        Achievement("capsule",       "Капсула",         "Записали видео-послание",             "📦"),
        Achievement("navigators",    "Навигаторы",      "Все 5 созвездий зажжены",             "🌌"),
        Achievement("legend",        "Легенда",         "Пройдены все стадии",                 "💎")
    )
}

