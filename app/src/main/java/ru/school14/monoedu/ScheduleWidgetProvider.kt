package ru.school14.monoedu

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private data class Bell(val startMin: Int, val endMin: Int, val label: String)

        private val BELLS = listOf(
            Bell(8 * 60, 8 * 60 + 40, "1 урок • 08:00–08:40"),
            Bell(8 * 60 + 50, 9 * 60 + 30, "2 урок • 08:50–09:30"),
            Bell(9 * 60 + 45, 10 * 60 + 25, "3 урок • 09:45–10:25"),
            Bell(10 * 60 + 40, 11 * 60 + 20, "4 урок • 10:40–11:20"),
            Bell(11 * 60 + 35, 12 * 60 + 15, "5 урок • 11:35–12:15"),
            Bell(12 * 60 + 25, 13 * 60 + 5, "6 урок • 12:25–13:05"),
            Bell(13 * 60 + 15, 13 * 60 + 55, "7 урок • 13:15–13:55")
        )

        private val LESSONS = mapOf(
            Calendar.MONDAY to listOf("Разговоры о важном", "Алгебра", "Русский язык", "История", "Физика", "Английский язык"),
            Calendar.TUESDAY to listOf("Геометрия", "Литература", "Биология", "География", "Физкультура", "Информатика"),
            Calendar.WEDNESDAY to listOf("Алгебра", "Русский язык", "Физика", "Обществознание", "Английский язык", "Труд"),
            Calendar.THURSDAY to listOf("Геометрия", "Русский язык", "История", "Биология", "ИЗО / Музыка", "Физкультура"),
            Calendar.FRIDAY to listOf("Алгебра", "Литература", "География", "Английский язык", "Вероятность", "Классный час")
        )

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val cal = Calendar.getInstance()
            val day = cal.get(Calendar.DAY_OF_WEEK)
            val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val dayLessons = LESSONS[day]

            var statusText = "Выходной"
            var timerText = "Уроков нет"

            if (dayLessons != null) {
                val count = dayLessons.size
                val firstStart = BELLS[0].startMin
                val lastEnd = BELLS[count - 1].endMin

                when {
                    nowMin < firstStart -> {
                        statusText = dayLessons[0]
                        timerText = "1 урок в 08:00 (через ${firstStart - nowMin} мин)"
                    }
                    nowMin >= lastEnd -> {
                        statusText = "Уроки окончены"
                        timerText = "Свободное время"
                    }
                    else -> {
                        for (i in 0 until count) {
                            val b = BELLS[i]
                            if (nowMin in b.startMin until b.endMin) {
                                statusText = dayLessons[i]
                                timerText = "До конца урока: ${b.endMin - nowMin} мин"
                                break
                            }
                            if (i + 1 < count && nowMin in b.endMin until BELLS[i + 1].startMin) {
                                statusText = "Перемена → ${dayLessons[i + 1]}"
                                timerText = "До звонка: ${BELLS[i + 1].startMin - nowMin} мин"
                                break
                            }
                        }
                    }
                }
            }

            views.setTextViewText(R.id.widget_status, statusText)
            views.setTextViewText(R.id.widget_timer, timerText)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
