package lol.realcat.simpleclient;

import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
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

	/** Where pictures go. Only tests change it, so they leave yours alone. */
	static Clipboard clipboard;

	/** Puts a picture on the clipboard. Windows can take a moment to accept it, so the game doesn't wait. */
	public static void copy(BufferedImage image) {
		Thread.ofPlatform().daemon().start(() -> {
			try {
				(clipboard == null ? Toolkit.getDefaultToolkit().getSystemClipboard() : clipboard).setContents(new Transferable() {
					@Override
					public DataFlavor[] getTransferDataFlavors() {
						return new DataFlavor[] {DataFlavor.imageFlavor};
					}

					@Override
					public boolean isDataFlavorSupported(DataFlavor kind) {
						return kind.equals(DataFlavor.imageFlavor);
					}

					@Override
					public Object getTransferData(DataFlavor kind) {
						return image;
					}
				}, null);
			} catch (IllegalStateException | HeadlessException e) {
				SimpleClient.LOGGER.warn("Couldn't copy the screenshot, another program is using the clipboard", e);
			}
		});
	}
}
