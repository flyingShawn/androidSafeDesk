package com.grampus.hualauncherkai.island

import android.app.Application
import com.grampus.hualauncherkai.island.analytics.CrashReport

/**
 * For singleton instance purpose only.
 *
 * Created by Oasis on 2018/1/3.
 */
class IslandApplication : Application() {

//	companion object {
//		@JvmStatic fun get() = sInstance
//
//		lateinit var sInstance: IslandApplication
//	}

	companion object {
		@JvmStatic
		lateinit var sInstance: Application
			private set

		@JvmStatic fun get() = sInstance

		@JvmStatic
		fun init(application: Application) {
			sInstance = application
			CrashReport.initCrashHandler()
		}
	}

	init {
		sInstance = this
		CrashReport.initCrashHandler()
	}
}