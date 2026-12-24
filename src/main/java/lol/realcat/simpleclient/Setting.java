package lol.realcat.simpleclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;

/** A value the mod menu can edit and a profile can store. */
public abstract sealed class Setting<T> {
	public final String name;
	public final T fallback;
	protected T value;

	private Setting(String name, T fallback) {
		this.name = name;
		this.fallback = fallback;
		this.value = fallback;
	}

	public T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	abstract JsonElement save();

	/** Profiles can be pasted in from other people, so a bad value falls back instead of throwing. */
	abstract void load(JsonElement json);

	public static final class Bool extends Setting<Boolean> {
		public Bool(String name, boolean fallback) {
			super(name, fallback);
		}

		@Override
		JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		void load(JsonElement json) {
			value = json instanceof JsonPrimitive p && p.isBoolean() ? p.getAsBoolean() : fallback;
		}
	}

	public static final class Num extends Setting<Double> {
		public final double min, max, step;

		public Num(String name, double fallback, double min, double max, double step) {
			super(name, fallback);
			this.min = min;
			this.max = max;
			this.step = step;
		}

		@Override
		public void set(Double v) {
			if (v.isNaN()) return;
			value = Math.clamp(min + Math.round((v - min) / step) * step, min, max);
		}

		@Override
		JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		void load(JsonElement json) {
			value = fallback;
			if (json instanceof JsonPrimitive p && p.isNumber()) set(p.getAsDouble());
		}
	}

	/** Something you type. */
	public static final class Text extends Setting<String> {
		public static final int MAX = 200;

		public Text(String name, String fallback) {
			super(name, fallback);
		}

		@Override
		public void set(String v) {
			value = v.substring(0, Math.min(v.length(), MAX));
		}

		@Override
		JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		void load(JsonElement json) {
			value = fallback;
			if (json instanceof JsonPrimitive p && p.isString()) set(p.getAsString());
		}
	}

	public static final class Choice extends Setting<String> {
		public final List<String> options;

		public Choice(String name, String... options) {
			super(name, options[0]);
			this.options = List.of(options);
		}

		public Choice(String name, String fallback, String[] options) {
			super(name, fallback);
			this.options = List.of(options);
		}

		public void next() {
			value = options.get((options.indexOf(value) + 1) % options.size());
		}

		@Override
		JsonElement save() {
			return new JsonPrimitive(value);
		}

		@Override
		void load(JsonElement json) {
			value = json instanceof JsonPrimitive p && options.contains(p.getAsString()) ? p.getAsString() : fallback;
		}
	}
}
