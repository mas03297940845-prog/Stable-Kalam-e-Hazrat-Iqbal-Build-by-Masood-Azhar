package com.example.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class UnlockRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_USER_PRESENT && WidgetRefreshPrefs.isAutoRefreshOnUnlock(context)) {
            SherAppWidgetProvider.updateAllWidgets(context)
        }
    }
}
