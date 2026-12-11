package com.nekonaru.pedeef.data

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

/** Home screen widget listing the most recent PDFs, each opening the viewer. */
class RecentFilesWidget : AppWidgetProvider() {
  override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
    for (id in appWidgetIds) update(context, appWidgetManager, id)
  }

  companion object {
    fun refresh(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val ids = manager.getAppWidgetIds(ComponentName(context, RecentFilesWidget::class.java))
      for (id in ids) update(context, manager, id)
    }

    private fun update(context: Context, manager: AppWidgetManager, id: Int) {
      val views = RemoteViews(context.packageName, com.nekonaru.pedeef.R.layout.widget_recent)
      val recent = RecentFiles.list(context, 3)
      val s = com.nekonaru.pedeef.i18n.stringsFor(Settings.load(context).language, java.util.Locale.getDefault().language)
      val rows = listOf(
        com.nekonaru.pedeef.R.id.widget_row1,
        com.nekonaru.pedeef.R.id.widget_row2,
        com.nekonaru.pedeef.R.id.widget_row3,
      )
      rows.forEachIndexed { i, rowId ->
        val entry = recent.getOrNull(i)
        if (entry == null) {
          views.setViewVisibility(rowId, View.GONE)
          return@forEachIndexed
        }
        views.setViewVisibility(rowId, View.VISIBLE)
        views.setTextViewText(rowId, entry.name)
        val intent = Intent(RecentShortcuts.ACTION_OPEN_RECENT)
          .putExtra(RecentShortcuts.EXTRA_PATH, entry.file.absolutePath)
          .setClass(context, com.nekonaru.pedeef.MainActivity::class.java)
        val pending = PendingIntent.getActivity(
          context,
          i,
          intent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(rowId, pending)
      }
      if (recent.isEmpty()) {
        views.setViewVisibility(com.nekonaru.pedeef.R.id.widget_row1, View.VISIBLE)
        views.setTextViewText(com.nekonaru.pedeef.R.id.widget_row1, s.widgetEmpty)
        views.setViewVisibility(com.nekonaru.pedeef.R.id.widget_row2, View.GONE)
        views.setViewVisibility(com.nekonaru.pedeef.R.id.widget_row3, View.GONE)
      }
      runCatching { manager.updateAppWidget(id, views) }
    }
  }
}
