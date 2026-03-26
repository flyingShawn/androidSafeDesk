package com.grampus.hualauncherkai.island.provisioning;

import com.grampus.hualauncherkai.android.os.Loopers;
import com.grampus.hualauncherkai.island.engine.BuildConfig;
import com.grampus.hualauncherkai.island.util.DevicePolicies;
import com.grampus.hualauncherkai.island.util.ProfileUser;
import com.grampus.hualauncherkai.island.util.Users;
import com.grampus.hualauncherkai.pattern.PseudoContentProvider;
import com.grampus.hualauncherkai.perf.Performances;
import com.grampus.hualauncherkai.perf.Stopwatch;

/**
 * Perform incremental provision
 *
 * Created by Oasis on 2017/11/21.
 */
public class AutoIncrementalProvision extends PseudoContentProvider {

	@Override public boolean onCreate() {
		final Stopwatch stopwatch = Performances.startUptimeStopwatch();
		if (Users.isParentProfile()) {
			Loopers.addIdleTask(() -> IslandProvisioning.startOwnerUserPostProvisioningIfNeeded(context()));
		} else if (new DevicePolicies(context()).isProfileOwner()) {	// False if profile is not enabled yet. (during the broadcast ACTION_PROFILE_PROVISIONING_COMPLETE)
			final Thread thread = new Thread(this::startInProfile);
			thread.setPriority(Thread.MIN_PRIORITY);
			thread.start();
		}
		if (BuildConfig.DEBUG) Performances.check(stopwatch, 5, "IncPro.MainThread");
		return false;
	}

	@ProfileUser private void startInProfile() {
		final Stopwatch stopwatch = Performances.startUptimeStopwatch();
		IslandProvisioning.performIncrementalProfileOwnerProvisioningIfNeeded(context());
		if (BuildConfig.DEBUG) Performances.check(stopwatch, 10, "IncPro.WorkerThread");
	}
}
