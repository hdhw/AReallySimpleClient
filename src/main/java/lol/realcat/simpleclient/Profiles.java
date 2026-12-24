package lol.realcat.simpleclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Named sets of module states and cosmetics, one JSON file each. */
public final class Profiles {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path dir;
	private final List<Module> modules;
	/** Equipped cosmetic id per slot. */
	public final Map<String, String> cosmetics = new LinkedHashMap<>();
	private String active = "Default";

	public Profiles(Path dir, List<Module> modules) {
		this.dir = dir;
		this.modules = modules;
	}

	public String active() {
		return active;
	}

	public void start() throws IOException {
		Files.createDirectories(dir);
		Path marker = dir.resolve("active.txt");
		if (Files.exists(marker)) {
			String name = Files.readString(marker).strip();
			if (validName(name)) active = name;
		}
		if (Files.exists(file(active))) read(active);
		else save();
	}

	public List<String> names() throws IOException {
		try (Stream<Path> files = Files.list(dir)) {
			List<String> names = new ArrayList<>(files.map(p -> p.getFileName().toString())
					.filter(n -> n.endsWith(".json")).map(n -> n.substring(0, n.length() - 5)).sorted().toList());
			if (!names.contains(active)) names.add(active);
			return names;
		}
	}

	/** Saves the current profile, then loads the named one. A new name starts as a copy. */
	public void switchTo(String name) throws IOException {
		if (!validName(name)) throw new IOException("Use letters, numbers, spaces, - or _ (32 max)");
		save();
		active = name;
		if (Files.exists(file(name))) read(name);
		save();
	}

	public void save() throws IOException {
		write(file(active), export());
		write(dir.resolve("active.txt"), active);
	}

	public String export() {
		JsonObject root = new JsonObject(), mods = new JsonObject(), worn = new JsonObject();
		for (Module m : modules) mods.add(m.id, m.save());
		cosmetics.forEach(worn::addProperty);
		root.add("modules", mods);
		root.add("cosmetics", worn);
		return GSON.toJson(root);
	}

	public void importJson(String json) throws IOException {
		JsonObject root;
		try {
			root = GSON.fromJson(json, JsonObject.class);
		} catch (JsonParseException e) {
			throw new IOException("That isn't an AReallySimpleClient profile", e);
		}
		if (root == null || !(root.get("modules") instanceof JsonObject mods)) throw new IOException("That isn't an AReallySimpleClient profile");
		for (Module m : modules) m.load(mods.get(m.id) instanceof JsonObject o ? o : new JsonObject());
		cosmetics.clear();
		if (root.get("cosmetics") instanceof JsonObject worn)
			for (var e : worn.entrySet()) if (e.getValue() instanceof JsonPrimitive p) cosmetics.put(e.getKey(), p.getAsString());
	}

	private void read(String name) throws IOException {
		try {
			importJson(Files.readString(file(name)));
		} catch (IOException e) {
			// Keep the broken file so the next save doesn't wipe someone's setup.
			Files.move(file(name), dir.resolve(name + ".json.broken"), StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private Path file(String name) {
		return dir.resolve(name + ".json");
	}

	static boolean validName(String name) {
		return name.matches("[A-Za-z0-9_-][A-Za-z0-9 _-]{0,30}[A-Za-z0-9_-]|[A-Za-z0-9_-]");
	}

	private static void write(Path target, String text) throws IOException {
		Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
		Files.writeString(tmp, text);
		Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
	}
}
