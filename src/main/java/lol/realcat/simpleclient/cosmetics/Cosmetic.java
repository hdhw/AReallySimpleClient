package lol.realcat.simpleclient.cosmetics;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

public sealed interface Cosmetic {
	String id();

	String name();

	/** The colour it comes in, or -1 if it can't be recoloured. */
	default int color() {
		return -1;
	}

	/** Something built in a chosen colour. Kept until the colour changes, and only built once it is first seen. */
	final class Dyed<T> {
		private final IntFunction<T> make;
		private final Consumer<T> discard;
		private T made;
		private int color;

		Dyed(IntFunction<T> make, Consumer<T> discard) {
			this.make = make;
			this.discard = discard;
		}

		T in(int rgb) {
			if (made != null && color == rgb) return made;
			if (made != null) discard.accept(made);
			color = rgb;
			return made = make.apply(rgb);
		}
	}

	/** A cape texture. Built-in ones hold several frames side by side; your own PNGs use the normal cape layout. */
	record Skin(Identifier texture, int frames, boolean ownPng) {
		private int frame() {
			return (int) (Shape.Motion.clock() / 2.5f) % frames;
		}

		public double left() {
			return ownPng ? 1 / 64.0 : frame() / (double) frames;
		}

		public double right() {
			return ownPng ? 11 / 64.0 : (frame() + 1) / (double) frames;
		}

		public double top() {
			return ownPng ? 1 / 32.0 : 0;
		}

		public double bottom() {
			return ownPng ? 17 / 32.0 : 1;
		}
	}

	record Cape(String id, String name, int color, Dyed<Skin> look) implements Cosmetic {
		public Skin skin() {
			return look.in(Cosmetics.colorOf(this));
		}
	}

	record Hat(String id, String name, int color, Dyed<Shape> look) implements Cosmetic {
		public Shape shape() {
			return look.in(Cosmetics.colorOf(this));
		}
	}

	/** Something on your face. It moves with your head. */
	record Face(String id, String name, int color, Dyed<Shape> look) implements Cosmetic {
		public Shape shape() {
			return look.in(Cosmetics.colorOf(this));
		}
	}

	/** Something that floats around you. */
	record Aura(String id, String name, int color, Dyed<Shape> look) implements Cosmetic {
		public Shape shape() {
			return look.in(Cosmetics.colorOf(this));
		}
	}

	/** Hangs from the small of your back. */
	record Tail(String id, String name, int color, Dyed<Shape> look) implements Cosmetic {
		public Shape shape() {
			return look.in(Cosmetics.colorOf(this));
		}
	}

	record Wings(String id, String name, int color, Dyed<Shape> look) implements Cosmetic {
		public Shape shape() {
			return look.in(Cosmetics.colorOf(this));
		}
	}

	/** {@code spawn} makes the animal that does the walking. With a {@code look}, that is drawn in its place. */
	record Pet(String id, String name, int color, Function<World, MobEntity> spawn, Dyed<Shape> look, boolean flies) implements Cosmetic {
		/** The model to draw, or null to draw the animal itself. */
		public Shape shape() {
			return look == null ? null : look.in(Cosmetics.colorOf(this));
		}
	}
}
