package com.example.love.widget

import android.content.Context
import com.example.love.ui.home.RomanticWidgetType
import android.content.SharedPreferences

private const val PREFS_NAME = "love_romantic_widget"
private const val KEY_PREFIX_TYPE = "widget_type_"
private const val KEY_CALENDAR_TITLE = "widget_calendar_title"
private const val KEY_CALENDAR_DATE = "widget_calendar_date"
private const val KEY_JAR_TEXT = "widget_jar_text"
private const val KEY_GOAL_TEXT = "widget_goal_text"
private const val KEY_GOAL_STEP = "widget_goal_step"
private const val KEY_QUESTION_TEXT = "widget_question_text"

object RomanticWidgetPrefs {

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getWidgetType(context: Context, appWidgetId: Int): RomanticWidgetType? {
        val name = prefs(context).getString(KEY_PREFIX_TYPE + appWidgetId, null) ?: return null
        return runCatching { RomanticWidgetType.valueOf(name) }.getOrNull()
    }

    fun setWidgetType(context: Context, appWidgetId: Int, type: RomanticWidgetType) {
        prefs(context).edit().putString(KEY_PREFIX_TYPE + appWidgetId, type.name).apply()
    }

    fun removeWidgetType(context: Context, appWidgetId: Int) {
        prefs(context).edit().remove(KEY_PREFIX_TYPE + appWidgetId).apply()
    }

    // Контент виджетов (общий для всех экземпляров типа)
    fun getCalendarTitle(context: Context): String =
        prefs(context).getString(KEY_CALENDAR_TITLE, null).orEmpty()

    fun getCalendarDate(context: Context): String =
        prefs(context).getString(KEY_CALENDAR_DATE, null).orEmpty()

    fun setCalendar(context: Context, title: String, date: String) {
        prefs(context).edit()
            .putString(KEY_CALENDAR_TITLE, title)
            .putString(KEY_CALENDAR_DATE, date)
            .apply()
    }

    fun getJarText(context: Context): String =
        prefs(context).getString(KEY_JAR_TEXT, null).orEmpty()

    fun setJarText(context: Context, text: String) {
        prefs(context).edit().putString(KEY_JAR_TEXT, text).apply()
    }

    fun getGoalText(context: Context): String =
        prefs(context).getString(KEY_GOAL_TEXT, null).orEmpty()

    fun getGoalStep(context: Context): String =
        prefs(context).getString(KEY_GOAL_STEP, null).orEmpty()

    fun setGoal(context: Context, goal: String, step: String) {
        prefs(context).edit()
            .putString(KEY_GOAL_TEXT, goal)
            .putString(KEY_GOAL_STEP, step)
            .apply()
    }

    fun getQuestionText(context: Context): String =
        prefs(context).getString(KEY_QUESTION_TEXT, null).orEmpty()

    fun setQuestionText(context: Context, text: String) {
        prefs(context).edit().putString(KEY_QUESTION_TEXT, text).apply()
    }
}
