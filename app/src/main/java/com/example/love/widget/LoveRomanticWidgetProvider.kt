package com.example.love.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.love.R
import com.example.love.ui.home.RomanticWidgetType

open class LoveRomanticWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            RomanticWidgetPrefs.removeWidgetType(context, id)
        }
    }

    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val type = RomanticWidgetPrefs.getWidgetType(context, appWidgetId) ?: return
        val views = when (type) {
            RomanticWidgetType.Calendar -> buildCalendarViews(context)
            RomanticWidgetType.Jar -> buildJarViews(context)
            RomanticWidgetType.Goal -> buildGoalViews(context)
            RomanticWidgetType.Question -> buildQuestionViews(context)
        }
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun buildCalendarViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_romantic_calendar)
        val title = RomanticWidgetPrefs.getCalendarTitle(context)
        val date = RomanticWidgetPrefs.getCalendarDate(context)
        views.setTextViewText(R.id.widget_title, title.ifEmpty { context.getString(R.string.widget_calendar_empty) })
        views.setTextViewText(R.id.widget_date, date)
        setClickToOpenApp(context, views, R.id.widget_root)
        return views
    }

    private fun buildJarViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_romantic_jar)
        val text = RomanticWidgetPrefs.getJarText(context)
        views.setTextViewText(R.id.widget_quote, text.ifEmpty { context.getString(R.string.widget_jar_empty) })
        setClickToOpenApp(context, views, R.id.widget_root)
        return views
    }

    private fun buildGoalViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_romantic_goal)
        val goal = RomanticWidgetPrefs.getGoalText(context)
        val step = RomanticWidgetPrefs.getGoalStep(context)
        views.setTextViewText(R.id.widget_goal, goal.ifEmpty { context.getString(R.string.widget_goal_empty) })
        views.setTextViewText(R.id.widget_step, step)
        setClickToOpenApp(context, views, R.id.widget_root)
        return views
    }

    private fun buildQuestionViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_romantic_question)
        val text = RomanticWidgetPrefs.getQuestionText(context)
        views.setTextViewText(R.id.widget_question, text.ifEmpty { context.getString(R.string.widget_question_empty) })
        setClickToOpenApp(context, views, R.id.widget_root)
        return views
    }

    private fun setClickToOpenApp(context: Context, views: RemoteViews, viewId: Int) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        if (intent != null) {
            views.setOnClickPendingIntent(viewId, android.app.PendingIntent.getActivity(context, 0, intent, android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE))
        }
    }

    companion object {
        fun requestUpdateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val providerClasses = listOf(
                CalendarWidgetProvider::class.java,
                JarWidgetProvider::class.java,
                GoalWidgetProvider::class.java,
                QuestionWidgetProvider::class.java
            )
            providerClasses.forEach { clazz ->
                val ids = manager.getAppWidgetIds(android.content.ComponentName(context, clazz))
                if (ids.isNotEmpty()) {
                    context.sendBroadcast(android.content.Intent(context, clazz).apply {
                        action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    })
                }
            }
        }
    }
}
