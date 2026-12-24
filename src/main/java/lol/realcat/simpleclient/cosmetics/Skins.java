package lol.realcat.simpleclient.cosmetics;

import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import lol.realcat.simpleclient.SimpleClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.SkinImageProcessor;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.resource.Identifier;

/** Skins from your own PNGs, worn at once. Only this game draws them: your account, the server and other players keep your real one. */
public final class Skins {
	/** {@code thin} is what the picture looks made for. */
	public record Skin(Identifier texture, boolean thin) {}

	record Picture(BufferedImage image, boolean thin) {}

	public static final List<String> ARMS = List.of("Auto", "Classic", "Slim");
	private static final String WORN = "skin", ARM = "skin_arms", EVERYONE = "skin_everyone";
	private static final Map<String, Skin> LOADED = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	/** When each file was last changed, so only new ones are read. */
	private static final Map<Path, Long> SEEN = new HashMap<>();
	private static volatile boolean picking;
	private static boolean trying;
	private static Skin tried;
	/** What went wrong last, or an empty text. */
	public static String notice = "";

	private Skins() {}

	public static Path folder() {
		return SimpleClient.folder.resolve("skins");
	}

	public static List<String> names() {
		return new ArrayList<>(LOADED.keySet());
	}

	public static Skin get(String name) {
		return name == null ? null : LOADED.get(name);
	}

	/** The name of the skin in use, or null for your own. */
	public static String wornName() {
		String name = SimpleClient.profiles.cosmetics.get(WORN);
		return get(name) == null ? null : name;
	}

	/** What this player should be drawn with, or null to leave them alone. */
	public static Skin on(ClientPlayerEntity player) {
		if (player != Minecraft.getInstance().player && !everyone()) return null;
		return trying ? tried : get(SimpleClient.profiles.cosmetics.get(WORN));
	}

	/** Runs something as if {@code name} were worn. Null is your own skin. */
	public static void tryOn(String name, Runnable draw) {
		trying = true;
		tried = get(name);
		try {
			draw.run();
		} finally {
			trying = false;
		}
	}

	public static void wear(String name) {
		put(WORN, name);
		notice = "";
	}

	public static boolean everyone() {
		return SimpleClient.profiles.cosmetics.containsKey(EVERYONE);
	}

	public static void everyone(boolean on) {
		put(EVERYONE, on ? "on" : null);
	}

	public static String arms() {
		String saved = SimpleClient.profiles.cosmetics.get(ARM);
		return saved != null && ARMS.contains(saved) ? saved : ARMS.getFirst();
	}

	public static void arms(String kind) {
		put(ARM, kind.equals(ARMS.getFirst()) ? null : kind);
	}

	public static boolean slim(Skin skin) {
		return arms().equals("Auto") ? skin.thin : arms().equals("Slim");
	}

	private static void put(String key, String value) {
		if (value == null) SimpleClient.profiles.cosmetics.remove(key);
		else SimpleClient.profiles.cosmetics.put(key, value);
		SimpleClient.save();
	}

	/** The skin from your account, for showing it in the menu. */
	public static Skin own() {
		var mc = Minecraft.getInstance();
		if (mc.player == null) return new Skin(DefaultSkinUtils.getDefaultSkin(mc.getSession().getProfile().getId()), false);
		Skin[] out = new Skin[1];
		tryOn(null, () -> out[0] = new Skin(mc.player.getSkinTextureLocation(), mc.player.getModelType().equals("slim")));
		return out[0];
	}

	/** Reads skins that are new or changed in the folder, and forgets deleted ones. */
	public static void reload() {
		List<Path> files;
		try {
			Files.createDirectories(folder());
			try (Stream<Path> all = Files.list(folder())) {
				files = all.filter(f -> f.toString().toLowerCase().endsWith(".png")).toList();
			}
		} catch (IOException e) {
			SimpleClient.LOGGER.error("Couldn't read the skins folder", e);
			return;
		}
		for (Path gone : List.copyOf(SEEN.keySet())) if (!files.contains(gone)) {
			SEEN.remove(gone);
			free(LOADED.remove(name(gone)));
		}
		for (Path file : files) {
			try {
				long changed = Files.getLastModifiedTime(file).toMillis();
				if (Long.valueOf(changed).equals(SEEN.put(file, changed))) continue;
				free(LOADED.remove(name(file)));
				Picture p = read(file);
				LOADED.put(name(file), new Skin(Minecraft.getInstance().getTextureManager().register("simpleclient_skin", new DynamicTexture(p.image)), p.thin));
			} catch (IOException e) {
				SimpleClient.LOGGER.warn("Skipped skin {}: {}", file.getFileName(), e.getMessage());
			}
		}
	}

	private static void free(Skin old) {
		if (old != null) ((DynamicTexture) Minecraft.getInstance().getTextureManager().get(old.texture)).clearGlId();
	}

	private static String name(Path file) {
		String name = file.getFileName().toString();
		return name.substring(0, name.length() - 4);
	}

	/** Copies a PNG into the skins folder and puts it on. Problems are said in words you can show. */
	public static void add(Path file) throws IOException {
		read(file);
		String name = file.getFileName().toString().replaceFirst("(?i)\\.png$", "");
		Path to = folder().resolve(name + ".png");
		// Never writes over a different skin that happens to have the same name.
		for (int i = 2; Files.exists(to) && Files.mismatch(file, to) != -1; i++) to = folder().resolve(name + " " + i + ".png");
		Files.createDirectories(folder());
		if (!Files.exists(to)) Files.copy(file, to);
		reload();
		wear(name(to));
	}

	/** Opens the Windows file picker. The game keeps running behind it. */
	public static void pick() {
		if (picking) return;
		picking = true;
		notice = "";
		Thread window = new Thread(() -> {
			try {
				FileDialog dialog = new FileDialog((Frame) null, "Pick a skin", FileDialog.LOAD);
				dialog.setFile("*.png");
				dialog.setAlwaysOnTop(true);
				dialog.setVisible(true);
				File[] chosen = dialog.getFiles();
				dialog.dispose();
				if (chosen.length > 0) Minecraft.getInstance().executeTask((Runnable) () -> {
					try {
						add(chosen[0].toPath());
					} catch (IOException e) {
						notice = e.getMessage();
					}
				});
			} catch (RuntimeException | Error e) {
				SimpleClient.LOGGER.error("Couldn't open the file picker", e);
				notice = "Couldn't open the file window. Use Folder.";
			} finally {
				picking = false;
			}
		}, "Skin picker");
		window.setDaemon(true);
		window.start();
	}

	/** Checks the header first, so a huge picture is turned down before it is unpacked. */
	static Picture read(Path file) throws IOException {
		byte[] head;
		try (var in = Files.newInputStream(file)) {
			head = in.readNBytes(24);
		}
		if (head.length < 24 || ByteBuffer.wrap(head).getLong() != 0x89504E470D0A1A0AL) throw new IOException("That isn't a PNG picture.");
		int w = ByteBuffer.wrap(head).getInt(16), h = ByteBuffer.wrap(head).getInt(20);
		if (w != 64 || h != 64 && h != 32) throw new IOException("Skins are 64x64 or 64x32. This is " + w + "x" + h + ".");
		BufferedImage raw;
		try {
			raw = ImageIO.read(file.toFile());
		} catch (IOException | RuntimeException e) {
			raw = null;
		}
		if (raw == null) throw new IOException("That PNG is damaged.");
		// Slim arms leave the last two columns of the classic arm empty.
		boolean thin = h == 64;
		for (int x = 54; x < 56; x++) for (int y = 20; thin && y < 32; y++) thin = raw.getRGB(x, y) >>> 24 == 0;
		// The game's own clean-up: turns old skins into new ones and fills holes in the body.
		return new Picture(new SkinImageProcessor().process(raw), thin);
	}
}
