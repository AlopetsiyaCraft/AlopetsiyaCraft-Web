package ru.alopetsiyacraft.app

import android.app.Application
import ru.alopetsiyacraft.app.widget.SummaryUpdateWorker

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        // Виджет обновляется раз в 30 минут, даже если приложение не открывали.
        SummaryUpdateWorker.schedule(this)
    }
}
