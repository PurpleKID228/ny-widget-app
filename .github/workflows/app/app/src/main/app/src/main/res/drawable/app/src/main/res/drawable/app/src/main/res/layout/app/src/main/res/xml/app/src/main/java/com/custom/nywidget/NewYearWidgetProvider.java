package com.custom.nywidget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.util.Calendar;
import java.util.Locale;

public class NewYearWidgetProvider extends AppWidgetProvider {

    private static final String ACTION_UPDATE = "com.custom.nywidget.ACTION_UPDATE";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
        scheduleNextUpdate(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_UPDATE.equals(intent.getAction()) || Intent.ACTION_TIME_CHANGED.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, NewYearWidgetProvider.class));
            onUpdate(context, manager, ids);
        }
    }

    @Override
    public void onDisabled(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(getUpdateIntent(context));
        }
    }

    private static void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);

        Calendar now = Calendar.getInstance();
        int nextYear = now.get(Calendar.YEAR) + 1;

        Calendar target = Calendar.getInstance();
        target.set(nextYear, Calendar.JANUARY, 1, 0, 0, 0);
        target.set(Calendar.MILLISECOND, 0);

        long diff = target.getTimeInMillis() - now.getTimeInMillis();

        if (diff <= 0) {
            views.setTextViewText(R.id.tv_title, "С НОВЫМ " + nextYear + " ГОДОМ!");
            views.setTextViewText(R.id.tv_days, "00");
            views.setTextViewText(R.id.tv_hours, "00");
            views.setTextViewText(R.id.tv_mins, "00");
        } else {
            long days = diff / (1000L * 60 * 60 * 24);
            long hours = (diff / (1000L * 60 * 60)) % 24;
            long mins = (diff / (1000L * 60)) % 60;

            views.setTextViewText(R.id.tv_title, "ДО " + nextYear + " ГОДА");
            views.setTextViewText(R.id.tv_days, String.format(Locale.US, "%02d", days));
            views.setTextViewText(R.id.tv_hours, String.format(Locale.US, "%02d", hours));
            views.setTextViewText(R.id.tv_mins, String.format(Locale.US, "%02d", mins));
        }

        // Обновление по нажатию на виджет
        views.setOnClickPendingIntent(R.id.widget_root, getUpdateIntent(context));

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }

    private static void scheduleNextUpdate(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            long nextMinute = ((System.currentTimeMillis() / 60000L) + 1) * 60000L;
            alarmManager.set(AlarmManager.RTC, nextMinute, getUpdateIntent(context));
        }
    }

    private static PendingIntent getUpdateIntent(Context context) {
        Intent intent = new Intent(context, NewYearWidgetProvider.class);
        intent.setAction(ACTION_UPDATE);
        return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
