package lol.realcat.whisker;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import org.lwjgl.opengl.Display;

/** Swaps the video settings for the fastest ones, and puts yours back when switched off. */
final class Boost extends Module {
	private record Video(boolean vsync, int fpsLimit, boolean fancy, int smoothLighting, int clouds, int particles, boolean shadows, int viewDistance, boolean vbo) {}

	private static final Video FASTEST = new Video(false, (int) GameOptions.Option.FRAMERATE_LIMIT.getMax(), false, 0, 0, 2, false, 6, true);

	Boost() {
		super("boost", "Max FPS Mode", "Uses the fastest video settings. Turn it off to get yours back", Category.PERFORMANCE, false, NO_KEY);
	}

	@Override
	protected void onToggle() {
		Minecraft mc = Minecraft.getInstance();
		Path backup = mc.gameDir.toPath().resolve("config/whisker/video-before-boost.json");
		try {
			if (enabled()) {
				// An existing backup means boost was already on last session, so the current settings aren't yours.
				if (!Files.exists(backup)) Files.writeString(backup, new Gson().toJson(read(mc.options)));
				apply(mc, FASTEST);
			} else if (Files.exists(backup)) {
				apply(mc, new Gson().fromJson(Files.readString(backup), Video.class));
				Files.delete(backup);
			}
		} catch (IOException | RuntimeException e) {
			Whisker.LOGGER.error("Couldn't switch video settings", e);
		}
	}

	private static Video read(GameOptions o) {
		return new Video(o.vsync, o.fpsLimit, o.fancyGraphics, o.ambientOcclusion, o.cloudRenderMode, o.particles, o.entityShadows, o.viewDistance, o.useVbo);
	}

	private static void apply(Minecraft mc, Video v) {
		GameOptions o = mc.options;
		o.vsync = v.vsync;
		o.fpsLimit = v.fpsLimit;
		o.fancyGraphics = v.fancy;
		o.ambientOcclusion = v.smoothLighting;
		o.cloudRenderMode = v.clouds;
		o.particles = v.particles;
		o.entityShadows = v.shadows;
		o.viewDistance = v.viewDistance;
		o.useVbo = v.vbo;
		o.save();
		Display.setVSyncEnabled(v.vsync);
		if (mc.worldRenderer != null) mc.worldRenderer.reload();
	}
}
