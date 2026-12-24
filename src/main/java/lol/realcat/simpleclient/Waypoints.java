package lol.realcat.simpleclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;

/** Places you marked, kept per server and per singleplayer world. */
public final class Waypoints {
	public record Point(String name, int x, int y, int z, int dimension, String color) {
		public double distance(double fromX, double fromY, double fromZ) {
			return Math.sqrt(Math.pow(x + 0.5 - fromX, 2) + Math.pow(y - fromY, 2) + Math.pow(z + 0.5 - fromZ, 2));
		}
	}

	static final String DEATH = "Last death";
	public static final int MAX = 100, NAME = 24;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Map<String, List<Point>> all = new TreeMap<>();
	private static Path file;

	private Waypoints() {}

	static void load(Path from) {
		file = from;
		all = new TreeMap<>();
		if (!Files.exists(from)) return;
		try {
			JsonObject read = new JsonParser().parse(Files.readString(from)).getAsJsonObject();
			for (var place : read.entrySet()) {
				List<Point> points = new ArrayList<>();
				for (JsonElement p : place.getValue().getAsJsonArray()) points.add(point(p.getAsJsonObject()));
				all.put(place.getKey(), points);
			}
		} catch (IOException | RuntimeException e) {
			SimpleClient.LOGGER.error("Couldn't read your waypoints. The file is kept as {}.broken", from, e);
			try {
				Files.copy(from, from.resolveSibling(from.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e2) {
				// Without a copy the only one there is must not be written over.
				file = null;
			}
		}
	}

	private static Point point(JsonObject o) {
		String color = o.get("color").getAsString();
		return new Point(o.get("name").getAsString(), o.get("x").getAsInt(), o.get("y").getAsInt(), o.get("z").getAsInt(), o.get("dimension").getAsInt(),
				Arrays.asList(Colors.NAMES).contains(color) ? color : "White");
	}

	private static JsonObject json() {
		JsonObject out = new JsonObject();
		all.forEach((place, points) -> {
			JsonArray list = new JsonArray();
			for (Point p : points) {
				JsonObject o = new JsonObject();
				o.addProperty("name", p.name);
				o.addProperty("x", p.x);
				o.addProperty("y", p.y);
				o.addProperty("z", p.z);
				o.addProperty("dimension", p.dimension);
				o.addProperty("color", p.color);
				list.add(o);
			}
			if (!points.isEmpty()) out.add(place, list);
		});
		return out;
	}

	private static void save() {
		if (file == null) return;
		try {
			Files.createDirectories(file.getParent());
			Path fresh = file.resolveSibling(file.getFileName() + ".new");
			Files.writeString(fresh, GSON.toJson(json()));
			Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			SimpleClient.LOGGER.error("Couldn't save your waypoints", e);
		}
	}

	/** What the current world is saved under. */
	static String place() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.isSingleplayer()) return "world " + mc.getServer().getWorldSaveName();
		return mc.getCurrentServerEntry() == null ? "server" : mc.getCurrentServerEntry().ip.toLowerCase(Locale.ROOT);
	}

	/** Every waypoint of this world, in all its dimensions. */
	public static List<Point> here() {
		return all.isEmpty() ? List.of() : all.getOrDefault(place(), List.of());
	}

	/** The ones to show: switched on, and in the dimension you're in. */
	public static List<Point> shown() {
		if (!Modules.WAYPOINTS.enabled()) return List.of();
		List<Point> here = here();
		if (here.isEmpty()) return here;
		int dimension = Minecraft.getInstance().player.dimension;
		return here.stream().filter(p -> p.dimension == dimension).toList();
	}

	/** Marks where you stand. Without a name it gets a number. */
	public static void add(String name) {
		List<Point> points = all.computeIfAbsent(place(), k -> new ArrayList<>());
		if (points.size() >= MAX) {
			Toasts.show("That's " + MAX + " waypoints. Delete one first");
			return;
		}
		String clean = name.strip().isEmpty() ? free(points) : name.strip();
		points.add(at(clean.substring(0, Math.min(NAME, clean.length())), Colors.NAMES[1 + points.size() % (Colors.NAMES.length - 2)]));
		save();
		Toasts.show(clean + " saved");
	}

	private static String free(List<Point> points) {
		for (int i = 1; ; i++) {
			String name = "Waypoint " + i;
			if (points.stream().noneMatch(p -> p.name.equals(name))) return name;
		}
	}

	private static Point at(String name, String color) {
		var me = Minecraft.getInstance().player;
		return new Point(name, (int) Math.floor(me.x), (int) Math.floor(me.y), (int) Math.floor(me.z), me.dimension, color);
	}

	/** Only the last death is kept. */
	static void died() {
		if (!Modules.WAYPOINTS.enabled() || !Modules.WAYPOINT_DEATH.get()) return;
		List<Point> points = all.computeIfAbsent(place(), k -> new ArrayList<>());
		points.removeIf(p -> p.name.equals(DEATH));
		points.add(at(DEATH, "Red"));
		save();
	}

	public static void remove(Point p) {
		here().remove(p);
		save();
	}

	public static void recolor(Point p) {
		List<Point> points = here();
		int i = points.indexOf(p);
		if (i < 0) return;
		points.set(i, new Point(p.name, p.x, p.y, p.z, p.dimension, Colors.NAMES[(Arrays.asList(Colors.NAMES).indexOf(p.color) + 1) % Colors.NAMES.length]));
		save();
	}
}
