package com.example.love.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.example.love.R
import com.example.love.ui.home.RomanticWidgetType

/**
 * Базовая конфигурация виджета. Тип задаётся в дочерних классах.
 */
abstract class RomanticWidgetConfigActivity : Activity() {

    protected abstract val widgetType: RomanticWidgetType

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appWidgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        RomanticWidgetPrefs.setWidgetType(this, appWidgetId, widgetType)

        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId))

        val views = buildViews(appWidgetId)
        AppWidgetManager.getInstance(this).updateAppWidget(appWidgetId, views)
        finish()
    }

    private fun buildViews(appWidgetId: Int): RemoteViews {
        val layoutId = when (widgetType) {
            RomanticWidgetType.Calendar -> R.layout.widget_romantic_calendar
            RomanticWidgetType.Jar -> R.layout.widget_romantic_jar
            RomanticWidgetType.Goal -> R.layout.widget_romantic_goal
            RomanticWidgetType.Question -> R.layout.widget_romantic_question
        }
        val views = RemoteViews(packageName, layoutId)
        when (widgetType) {
            RomanticWidgetType.Calendar -> {
                views.setTextViewText(R.id.widget_title, RomanticWidgetPrefs.getCalendarTitle(this).ifEmpty { getString(R.string.widget_calendar_empty) })
                views.setTextViewText(R.id.widget_date, RomanticWidgetPrefs.getCalendarDate(this))
            }
            RomanticWidgetType.Jar -> views.setTextViewText(R.id.widget_quote, RomanticWidgetPrefs.getJarText(this).ifEmpty { getString(R.string.widget_jar_empty) })
            RomanticWidgetType.Goal -> {
                views.setTextViewText(R.id.widget_goal, RomanticWidgetPrefs.getGoalText(this).ifEmpty { getString(R.string.widget_goal_empty) })
                views.setTextViewText(R.id.widget_step, RomanticWidgetPrefs.getGoalStep(this))
            }
            RomanticWidgetType.Question -> views.setTextViewText(R.id.widget_question, RomanticWidgetPrefs.getQuestionText(this).ifEmpty { getString(R.string.widget_question_empty) })
        }
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            views.setOnClickPendingIntent(R.id.widget_root, android.app.PendingIntent.getActivity(this, appWidgetId, launchIntent, android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE))
        }
        return views
    }
}

class RomanticWidgetConfigCalendarActivity : RomanticWidgetConfigActivity() {
    override val widgetType = RomanticWidgetType.Calendar
}

class RomanticWidgetConfigJarActivity : RomanticWidgetConfigActivity() {
    override val widgetType = RomanticWidgetType.Jar
}

class RomanticWidgetConfigGoalActivity : RomanticWidgetConfigActivity() {
    override val widgetType = RomanticWidgetType.Goal
}

class RomanticWidgetConfigQuestionActivity : RomanticWidgetConfigActivity() {
    override val widgetType = RomanticWidgetType.Question
}
