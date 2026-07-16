package com.sakthisaran.freedon

import android.app.Application
import timber.log.Timber
import java.util.LinkedList

class FreedomApp : Application() {
    companion object {
        val memoryLogs = LinkedList<String>()
        private const val MAX_LOGS = 1000
        
        fun addLog(log: String) {
            synchronized(memoryLogs) {
                if (memoryLogs.size >= MAX_LOGS) {
                    memoryLogs.removeFirst()
                }
                memoryLogs.addLast(log)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        // Always plant MemoryTree so user can read logs from the app
        Timber.plant(object : Timber.Tree() {
            override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                val time = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.US).format(java.util.Date())
                val formattedLog = "[$time] ${tag ?: "LOG"}: $message"
                addLog(formattedLog)
            }
        })
    }
}
