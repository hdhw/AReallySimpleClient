package lol.realcat.simpleclient;

import java.awt.GraphicsEnvironment;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Pylon switches desktop windows off at launch, which breaks the file picker and the folder buttons. */
public final class Desktop implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		if (!System.getProperty("os.name").startsWith("Windows")) return;
		System.setProperty("java.awt.headless", "false");
		// Java remembers the first answer, so this also holds if Pylon comes later.
		GraphicsEnvironment.isHeadless();
	}
}
