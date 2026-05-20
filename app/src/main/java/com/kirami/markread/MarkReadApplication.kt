package com.kirami.markread

import android.app.Application
import com.kirami.markread.di.appModule
import com.kirami.markread.di.databaseModule
import com.kirami.markread.di.fileManagerModule
import com.kirami.markread.di.repositoryModule
import com.kirami.markread.di.useCaseModule
import com.kirami.markread.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class MarkReadApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (isDebug()) Timber.plant(Timber.DebugTree())
        startKoin {
            androidContext(this@MarkReadApplication)
            modules(databaseModule, fileManagerModule, repositoryModule, useCaseModule, viewModelModule, appModule)
        }
    }

    private fun isDebug(): Boolean = applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
}