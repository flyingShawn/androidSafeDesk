package com.grampus.hualauncherkai.island

// 1. 注释所有Firebase相关导入
// import com.google.firebase.remoteconfig.FirebaseRemoteConfig
// import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
// import com.google.firebase.remoteconfig.internal.ConfigFetchHandler
// import com.firebase.island.hualauncherkai.FirebaseWrapper
import com.grampus.hualauncherkai.island.shared.BuildConfig

/**
 * Remotely configurable values
 *
 * Created by Oasis on 2016/5/26.
 */
enum class Config(private val key: String, private val default: String) {
	IS_REMOTE("is_remote", ""),
	URL_PLAY_ALPHA("url_play_alpha", "https://groups.google.com/g/islandroid"),
	URL_FAQ("url_faq", "https://island.grampus.hualauncherkai.com/faq"),
	URL_SETUP("url_setup", "https://island.grampus.hualauncherkai.com/setup"),
	URL_SETUP_MANAGED_MAINLAND("url_setup_god_mode", "https://island.grampus.hualauncherkai.com/setup#activate-managed-mainland"),
	URL_SETUP_TROUBLESHOOTING("url_setup_trouble", "https://island.grampus.hualauncherkai.com/faq"),
	PERMISSION_REQUEST_ALLOWED_APPS("permission_allowed_apps", "com.grampus.hualauncherkai.greenify,com.grampus.hualauncherkai.nevo");

	// 2. 注释Firebase调用，直接返回默认值（核心修改）
	// fun get(): String = FirebaseRemoteConfig.getInstance().getString(key).ifEmpty { default }
	fun get(): String = default // 直接返回本地默认值，不再从Firebase获取

	companion object {

		// 3. 注释isRemote()方法中的Firebase调用，返回固定值
		// @JvmStatic fun isRemote(): Boolean {
		// 	val value = FirebaseRemoteConfig.getInstance().getValue(IS_REMOTE.key)
		// 	return value.source == FirebaseRemoteConfig.VALUE_SOURCE_REMOTE
		// }
		@JvmStatic fun isRemote(): Boolean = false // 固定返回false，模拟无远程配置

		// 4. 注释companion object中的Firebase初始化代码
		// init {
		// 	FirebaseWrapper.init()
		// 	val settings = FirebaseRemoteConfigSettings.Builder().setMinimumFetchIntervalInSeconds(
		// 		if (BuildConfig.DEBUG) 30 else ConfigFetchHandler.DEFAULT_MINIMUM_FETCH_INTERVAL_IN_SECONDS)
		// 	FirebaseRemoteConfig.getInstance().apply {
		// 		setConfigSettingsAsync(settings.build()).addOnCompleteListener { fetchAndActivate() }}
		// }
	}
}