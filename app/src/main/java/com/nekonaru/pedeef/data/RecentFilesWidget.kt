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
    // Walking the file tree must not run on the main thread.
    val pending = goAsync()
    Thread {
      try {
        for (id in appWidgetIds) update(context, appWidgetManager, id)
      } finally {
        pending.finish()
      }
    }.start()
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
      val settings = Settings.load(context)
      val s = com.nekonaru.pedeef.i18n.stringsFor(settings.language, java.util.Locale.getDefault().language)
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
        // With the app lock on, the widget must not print document names.
        views.setTextViewText(rowId, if (settings.appLockEnabled) s.widgetLocked else entry.name)
        val intent = Intent(RecentShortcuts.ACTION_OPEN_RECENT)
          .putExtra(RecentShortcuts.EXTRA_PATH, entry.file.absolutePath)
          // PendingIntent identity ignores extras: the path must also be in the data URI.
          .setData(android.net.Uri.parse("pedeef://recent/" + android.net.Uri.encode(entry.file.absolutePath)))
          .setClass(context, com.nekonaru.pedeef.MainActivity::class.java)
        val pending = PendingIntent.getActivity(
          context,
          // Unique per widget instance and row, or one widget's row opens another widget's file.
          id * 10 + i,
          intent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(rowId, pending)
      }
      if (recent.isEmpty()) {
        views.setViewVisibility(com.nekonaru.pedeef.R.id.widget_row1, View.VISIBLE)
        views.setTextViewText(com.nekonaru.pedeef.R.id.widget_row1, s.widgetEmpty)
        // Do not leave the previous file clickable behind the empty label.
        views.setOnClickPendingIntent(com.nekonaru.pedeef.R.id.widget_row1, null)
        views.setViewVisibility(com.nekonaru.pedeef.R.id.widget_row2, View.GONE)
        views.setViewVisibility(com.nekonaru.pedeef.R.id.widget_row3, View.GONE)
      }
      runCatching { manager.updateAppWidget(id, views) }
    }
  }
}
