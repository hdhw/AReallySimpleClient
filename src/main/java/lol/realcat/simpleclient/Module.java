package lol.realcat.simpleclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;

/** One switchable feature in the mod menu. */
public class Module {
	public enum Category { HUD, PVP, CHAT, FUN, VISUAL, PERFORMANCE, TOOLS }

	public static final int NO_KEY = 0;

	public final String id, name, description;
	public final Category category;
	public final List<Setting<?>> settings = new ArrayList<>();
	public final int defaultKey;
	private final boolean defaultEnabled;
	private boolean enabled;
	public int key;
	/** The key works while held, instead of switching the module on and off. */
	public boolean holdKey;
	/** What the key does instead of switching the module on and off, if anything. */
	public Runnable press;

	public Module(String id, String name, String description, Category category, boolean enabled, int key) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
		this.defaultEnabled = enabled;
		this.enabled = enabled;
		this.defaultKey = key;
		this.key = key;
	}

	public <S extends Setting<?>> S add(S setting) {
		settings.add(setting);
		return setting;
	}

	public boolean enabled() {
		return enabled;
	}

	public void setEnabled(boolean on) {
		if (enabled == on) return;
		enabled = on;
		onToggle();
	}

	protected void onToggle() {}

	public JsonObject save() {
		JsonObject o = new JsonObject();
		o.addProperty("enabled", enabled);
		o.addProperty("key", key);
		JsonObject values = new JsonObject();
		for (Setting<?> s : settings) values.add(s.name, s.save());
		o.add("settings", values);
		return o;
	}

	public void load(JsonObject o) {
		JsonObject values = o.get("settings") instanceof JsonObject v ? v : new JsonObject();
		for (Setting<?> s : settings) s.load(values.get(s.name));
		key = (int) number(o.get("key"), defaultKey);
		setEnabled(o.get("enabled") instanceof JsonPrimitive p && p.isBoolean() ? p.getAsBoolean() : defaultEnabled);
	}

	/** Puts every setting, the key and the position back to how they came. */
	public void reset() {
		load(new JsonObject());
	}

	protected static double number(JsonElement json, double fallback) {
		if (!(json instanceof JsonPrimitive p) || !p.isNumber()) return fallback;
		double d = p.getAsDouble();
		return Double.isFinite(d) ? d : fallback;
	}
}
