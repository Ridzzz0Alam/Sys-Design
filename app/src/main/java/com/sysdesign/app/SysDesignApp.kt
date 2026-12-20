package com.sysdesign.app

import android.app.Application
import com.sysdesign.app.data.ProgressRepository
import com.sysdesign.app.data.local.LocalStore
import com.sysdesign.app.data.remote.RoadmapStore
import com.sysdesign.app.data.remote.SyncApi
import com.sysdesign.app.notify.Notifications
import com.sysdesign.app.notify.ReminderScheduler
import com.sysdesign.app.work.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

/** Simple manual dependency container (no annotation processing needed). */
class AppContainer(app: Application) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val store = LocalStore(File(app.filesDir, "sys_design_state.json"))
    val api = SyncApi()
    val roadmap = RoadmapStore(File(app.filesDir, "roadmap_resources.json"))
    val repository = ProgressRepository(app, store, api, appScope)
}

class SysDesignApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notifications.createChannels(this)
        val settings = container.store.state.value.settings
        if (container.store.state.value.onboarded) {
            ReminderScheduler.scheduleAll(this, settings)
        }
        SyncWorker.schedulePeriodic(this, settings)
    }
}

val android.content.Context.container: AppContainer
    get() = (applicationContext as SysDesignApp).container
