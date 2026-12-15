package com.vet.histology.widget

import android.appwidget.AppWidgetProvider
import android.content.Context
import android.appwidget.AppWidgetManager

class HistologyAppWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        WidgetUpdateService.updateWidget(context)
    }
}