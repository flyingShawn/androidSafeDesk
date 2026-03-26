package com.grampus.hualauncherkai.island.model

import android.app.Application
import android.content.Context
import android.content.IntentFilter
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.Q
import android.os.UserHandle
import android.util.Log
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.SavedStateHandle
import com.google.android.material.tabs.TabLayout
import com.grampus.hualauncherkai.android.content.receiver
import com.grampus.hualauncherkai.island.IslandNameManager
import com.grampus.hualauncherkai.island.analytics.analytics
import com.grampus.hualauncherkai.island.data.LiveProfileStates
import com.grampus.hualauncherkai.island.data.LiveProfileStates.ProfileState
import com.grampus.hualauncherkai.island.mobile.R
import com.grampus.hualauncherkai.island.util.Users
import com.grampus.hualauncherkai.island.util.Users.Companion.ACTION_USER_INFO_CHANGED
import com.grampus.hualauncherkai.island.util.Users.Companion.isParentProfile
import com.grampus.hualauncherkai.island.util.Users.Companion.toId
import android.view.View
import kotlin.collections.get
import kotlin.collections.iterator

class MainViewModel(app: Application, state: SavedStateHandle): AppListViewModel(app, state) {

	private val mProfileStates = LiveProfileStates(app)

	fun initializeTabs(activity: FragmentActivity, tabs: TabLayout) {
		mTabs = tabs
		tabs.tabIconTint = null
		tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
			override fun onTabSelected(tab: TabLayout.Tab) = onTabSwitched(activity, tabs, tab)
			override fun onTabUnselected(tab: TabLayout.Tab) {}
			override fun onTabReselected(tab: TabLayout.Tab) {}})

		// Tab "Discovery" and "Mainland" are always present
		//tabs.addTab(tabs.newTab().setText(R.string.tab_discovery), /* setSelected */false)
		val discoveryTab = tabs.newTab().setText(R.string.tab_discovery)
		tabs.addTab(discoveryTab, false)
		// 隐藏第一个 tab
		discoveryTab.view?.visibility = View.GONE
		val currentProfile = currentProfile
		//tabs.addTab(tabs.newTab().setText(com.grampus.hualauncherkai.island.shared.R.string.mainland_name), /* setSelected */currentProfile.isParentProfile())
		val discoveryTab_1 = tabs.newTab().setText(com.grampus.hualauncherkai.island.shared.R.string.mainland_name)
		tabs.addTab(discoveryTab_1, false)
		discoveryTab_1.view?.visibility = View.GONE

		tabs.addTab(tabs.newTab().setText(com.grampus.hualauncherkai.island.shared.R.string.policyland_name), currentProfile.isParentProfile())

		for ((profile, name) in IslandNameManager.getAllNames(activity)) {
			val tab = tabs.newTab().setTag(profile).setText(name)
			mProfileStates.get(profile).observe(activity) { updateTabIconForProfileState(activity, tab, profile, it) }
			tabs.addTab(tab,/* setSelected = */profile == currentProfile) }
	}

	private fun updateTabIconForProfileState(context: Context, tab: TabLayout.Tab, profile: UserHandle, state: ProfileState) {
		if (tab.parent == null) return      // No longer in use
		Log.d(TAG, "Update tab icon for profile ${profile.toId()}: $state")
		val icon = context.getDrawable(R.drawable.ic_island_black_24dp)!!
		icon.setTint(context.getColor(if (state == ProfileState.UNAVAILABLE) R.color.state_frozen else R.color.state_alive))
		try { tab.icon = context.packageManager.getUserBadgedIcon(icon, profile) }
		// (Mostly "vivo" devices before Android Q) "SecurityException: You need MANAGE_USERS permission to: check if specified user a managed profile outside your profile group"
		catch (e: SecurityException) { if (SDK_INT >= Q) analytics().logAndReport(TAG, "Error getting user badged icon", e) }
	}

	override fun onCleared() {
		super.onCleared()
		application.unregisterReceiver(mIslandNameChangeObserver)
	}

	private val mIslandNameChangeObserver = receiver { intent ->
		val userId = intent.getIntExtra(Users.EXTRA_USER_HANDLE, Users.NULL_ID)
		val tab = mTabs?.run { (0 until tabCount).mapNotNull(::getTabAt).firstOrNull {
			(it.tag as? UserHandle)?.toId() == userId }}
		tab?.run { text = IslandNameManager.getAllNames(this@receiver)[tag] ?: return@run }
	}

	init {
		app.registerReceiver(mIslandNameChangeObserver, IntentFilter(ACTION_USER_INFO_CHANGED))
	}

	private var mTabs: TabLayout? = null
}

private const val TAG = "Island.MVM"