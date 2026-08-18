package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyTaskReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val database = AppDatabase.getInstance(context)
        CoroutineScope(Dispatchers.IO).launch {
            val pendingCount = database.todoTaskDao().getPendingTaskCount()
            if (pendingCount > 0) {
                TaskNotificationManager.sendIncompleteTasksNotification(context, pendingCount)
            }
        }
    }
}
