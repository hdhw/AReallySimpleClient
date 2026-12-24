package lol.realcat.simpleclient.cosmetics;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.cosmetics.Cosmetic.Dyed;
import lol.realcat.simpleclient.cosmetics.Cosmetic.Skin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.world.World;

/** Everything you can wear. Only you can see it: nothing is sent to servers or other players. */
public final class Cosmetics {
	public enum Slot { CAPE, HAT, FACE, WINGS, TAIL, AURA, PET }

	/** The colours on offer besides an item's own. */
	public static final int[] DYES = {0xE5484D, 0xFF8A4C, 0xFFC94D, 0x5FD068, 0x35C6B8, 0x4D8DFF, 0x9A6BFF, 0xFF7EB6, 0x5A5566};

	private static final List<Cosmetic> CAPES = new ArrayList<>(), HATS = new ArrayList<>(), FACES = new ArrayList<>(), WINGS = new ArrayList<>(), TAILS = new ArrayList<>(), AURAS = new ArrayList<>(), PETS = new ArrayList<>();
	/** What the menu is trying on you while the mouse is over it. */
	private static Slot tryingSlot;
	private static Cosmetic trying;

	private Cosmetics() {}

	public static List<Cosmetic> in(Slot slot) {
		return switch (slot) {
			case CAPE -> CAPES;
			case HAT -> HATS;
			case FACE -> FACES;
			case WINGS -> WINGS;
			case TAIL -> TAILS;
			case AURA -> AURAS;
			case PET -> PETS;
		};
	}

	/** What is worn in a slot, or null. */
	public static Cosmetic worn(Slot slot) {
		if (slot == tryingSlot) return trying;
		String id = SimpleClient.profiles.cosmetics.get(slot.name());
		if (id != null) for (Cosmetic c : in(slot)) if (c.id().equals(id)) return c;
		return null;
	}

	/** Runs something as if {@code c} were worn, without changing your profile. */
	public static void tryOn(Slot slot, Cosmetic c, Runnable draw) {
		tryingSlot = slot;
		trying = c;
		try {
			draw.run();
		} finally {
			tryingSlot = null;
			trying = null;
		}
	}

	public static void toggle(Slot slot, Cosmetic c) {
		if (worn(slot) == c) SimpleClient.profiles.cosmetics.remove(slot.name());
		else SimpleClient.profiles.cosmetics.put(slot.name(), c.id());
		SimpleClient.save();
	}

	/** Faces, tails and auras share some ids with other kinds. The older kinds keep the keys they were saved under. */
	private static String colorKey(Cosmetic c) {
		return "color:" + (c instanceof Cosmetic.Face || c instanceof Cosmetic.Tail || c instanceof Cosmetic.Aura ? c.getClass().getSimpleName() + ":" : "") + c.id();
	}

	public static int colorOf(Cosmetic c) {
		String saved = SimpleClient.profiles.cosmetics.get(colorKey(c));
		if (saved != null) for (int dye : DYES) if (saved.equals(Integer.toHexString(dye))) return dye;
		return c.color();
	}

	/** Recolours an item. Its own colour resets it. */
	public static void dye(Cosmetic c, int rgb) {
		if (rgb == c.color()) SimpleClient.profiles.cosmetics.remove(colorKey(c));
		else SimpleClient.profiles.cosmetics.put(colorKey(c), Integer.toHexString(rgb));
		SimpleClient.save();
	}

	public static Path capeFolder() {
		return SimpleClient.folder.resolve("capes");
	}

	public static void load() {
		cape("midnight", "Midnight", 0x5B45A8, true, CapeArt::midnight);
		cape("cat_face", "Big Cat", 0x5A5068, true, CapeArt::catFace);
		cape("yarn", "Yarn", 0xFF6F91, true, CapeArt::yarn);
		cape("moon_cat", "Moon Cat", 0x5566C8, true, CapeArt::moonCat);
		cape("galaxy", "Galaxy", 0x8A4DFF, true, CapeArt::galaxy);
		cape("aurora", "Aurora", 0x4DF0B0, true, CapeArt::aurora);
		cape("sunset", "Sunset", 0xFF8A5C, true, CapeArt::sunset);
		cape("synthwave", "Synthwave", 0xFF4FB4, true, CapeArt::synthwave);
		cape("sakura", "Sakura", 0xFF9EC0, true, CapeArt::sakura);
		cape("koi", "Koi Pond", 0xFF7A3D, true, CapeArt::koi);
		cape("ocean", "Ocean", 0x2F8FD8, true, CapeArt::ocean);
		cape("lava", "Lava", 0xFF5A1F, true, CapeArt::lava);
		cape("snowfall", "Snowfall", 0x6FA8DC, true, CapeArt::snowfall);
		cape("glass", "Stained Glass", 0x4D8DFF, true, CapeArt::stainedGlass);
		cape("royal", "Royal", 0x7A1F3D, false, CapeArt::royal);
		cape("paw", "Paw Print", 0xFFB38A, false, CapeArt::paw);
		cape("calico", "Calico", 0xE08A3C, false, CapeArt::calico);
		cape("rainbow", "Rainbow", 0x6FB4FF, true, CapeArt::rainbow);
		cape("code_rain", "Code Rain", 0x3DE07A, true, CapeArt::codeRain);
		cape("thunder", "Thunderstorm", 0x6A78B8, true, CapeArt::thunder);
		cape("autumn", "Autumn", 0xF08A3C, true, CapeArt::autumn);
		cape("hearts", "Heartbeat", 0xFF5F8F, true, CapeArt::hearts);
		cape("checker", "Checkered", 0xF4EEE4, true, CapeArt::checker);
		cape("fireflies", "Fireflies", 0xE8F26B, true, CapeArt::fireflies);
		cape("city", "City Night", 0xC05A9C, true, CapeArt::city);
		cape("fishbones", "Fishbones", 0x4FA3C8, true, CapeArt::fishbones);
		cape("honeycomb", "Honeycomb", 0xFFB52E, true, CapeArt::honeycomb);
		cape("watermelon", "Watermelon", 0xF2505D, false, CapeArt::watermelon);
		cape("circuit", "Circuit Board", 0x2FD9A0, true, CapeArt::circuit);
		cape("plaid", "Plaid", 0xD0454C, false, CapeArt::plaid);
		cape("bamboo", "Bamboo", 0x5FA84E, true, CapeArt::bamboo);
		cape("candy", "Candy Cane", 0xE5394B, true, CapeArt::candy);
		cape("rainy", "Rainy Window", 0x5C8DFF, true, CapeArt::rain);
		cape("disco", "Dance Floor", 0xB04DFF, true, CapeArt::disco);
		loadCustomCapes();

		hat("cat_ears", "Cat Ears", 0x6A5C78, Hats::catEars);
		hat("calico_ears", "Calico Ears", 0xE8944A, Ears::calico);
		hat("fold_ears", "Folded Ears", 0x9AA0AE, Ears::fold);
		hat("ribbon_ears", "Ribbon Ears", 0xFF5F8F, Ears::ribbon);
		hat("neon_ears", "Neon Ears", 0x5CF2FF, Ears::neon);
		hat("lynx_ears", "Lynx Ears", 0xC99A66, Ears::lynx);
		hat("fox_ears", "Fox Ears", 0xE8762C, Ears::fox);
		hat("wolf_ears", "Wolf Ears", 0x7C8294, Ears::wolf);
		hat("bear_ears", "Bear Ears", 0x8A5A3A, Ears::bear);
		hat("mouse_ears", "Mouse Ears", 0x8E8A9A, Ears::mouse);
		hat("sleepy_cat", "Sleepy Cat", 0xE8944A, Hats::sleepyCat);
		hat("headphones", "Cat Headset", 0xFF8AC4, Hats::headphones);
		hat("crown", "Crown", 0xFFC23D, Hats::crown);
		hat("top_hat", "Top Hat", 0x2F2B38, Hats::topHat);
		hat("witch", "Witch Hat", 0x4B3480, Hats::witch);
		hat("santa", "Santa Hat", 0xD8313A, Hats::santa);
		hat("halo", "Halo", 0xFFE68A, Hats::halo);
		hat("horns", "Horns", 0x8E2A36, Hats::horns);
		hat("flowers", "Flower Crown", 0xFF8FB5, Hats::flowers);
		hat("straw", "Straw Hat", 0xE5484D, Hats::straw);
		hat("propeller", "Propeller Cap", 0xE5484D, Hats::propeller);
		hat("mushroom", "Mushroom", 0xD94436, Hats::mushroom);
		hat("frog", "Frog", 0x6CC24A, Hats::frog);
		hat("bunny", "Bunny Ears", 0xF6EEE8, Hats::bunny);
		hat("unicorn", "Unicorn", 0xFF8AC4, Hats::unicorn);
		hat("fishbowl", "Fishbowl", 0xFF8A3A, Hats::fishbowl);
		hat("duck", "Rubber Duck", 0xFFD43B, Hats::duck);
		hat("viking", "Viking", 0x9AA3B5, Hats::viking);
		hat("pirate", "Pirate", 0x2E2A3A, Hats::pirate);
		hat("cowboy", "Cowboy", 0x9A6238, Hats::cowboy);
		hat("chef", "Chef", 0xF7F3EC, Hats::chef);
		hat("beanie", "Beanie", 0x4D8DFF, Hats::beanie);
		hat("pumpkin", "Jack-o'-lantern", 0xF08A24, Hats::pumpkin);
		hat("cone", "Traffic Cone", 0xFF6A2A, Hats::cone);
		hat("cupcake", "Cupcake", 0xFFA6CF, Hats::cupcake);
		hat("graduate", "Graduation Cap", 0x2E2A3A, Hats::graduate);
		hat("antennae", "Antennae", 0x8CFF9A, Hats::antennae);
		hat("party", "Party Hat", 0xFF5FA0, Hats::party);

		face("shades", "Shades", 0x2A2633, Faces::shades);
		face("round", "Round Glasses", 0xD9A441, Faces::round);
		face("heart_glasses", "Heart Glasses", 0xFF5F8F, Faces::hearts);
		face("pixel", "Pixel Shades", 0x17141D, Faces::pixel);
		face("visor", "Cyber Visor", 0x3DE0FF, Faces::visor);
		face("monocle", "Monocle", 0xE8B84A, Faces::monocle);
		face("whiskers", "Whiskers", 0xF6EEE8, Faces::whiskers);
		face("cat_mouth", ":3", 0x3A2A33, Faces::catMouth);
		face("star_eyes", "Star Eyes", 0xFFD24D, Faces::starEyes);
		face("blush", "Blush", 0xFF8FA3, Faces::blush);
		face("fish", "Fresh Catch", 0x6FA8C8, Faces::fish);
		face("moustache", "Moustache", 0x5A3826, Faces::moustache);
		face("eyepatch", "Eye Patch", 0x2A2633, Faces::eyepatch);
		face("bandana", "Bandana", 0xD8313A, Faces::bandana);

		wings("dragon", "Dragon", 0x8A3FA8, WingArt::dragon);
		wings("angel", "Angel", 0xBFD4FF, WingArt::angel);
		wings("ember", "Phoenix", 0xE8451F, WingArt::phoenix);
		wings("butterfly", "Butterfly", 0x3FA0FF, WingArt::butterfly);
		wings("fairy", "Fairy", 0xC79BFF, WingArt::fairy);
		wings("starlight", "Starlight", 0x4A4FC0, WingArt::starlight);
		wings("crystal", "Crystal", 0x5CD8F0, WingArt::crystal);
		wings("bat", "Bat", 0x7A5E96, WingArt::bat);
		wings("raven", "Raven", 0x3E3A52, WingArt::raven);
		wings("mecha", "Mecha", 0x3DE0FF, WingArt::mecha);
		wings("leaf", "Autumn Leaf", 0xD9582B, WingArt::leaf);
		wings("moth", "Moth", 0xA8714A, WingArt::moth);

		tail("cat", "Cat", 0x6A5C78, Tails::cat);
		tail("tabby", "Tabby", 0xD98A4A, Tails::tabby);
		tail("fox", "Fox", 0xE8762C, Tails::fox);
		tail("kitsune", "Kitsune", 0xFF6A3D, Tails::kitsune);
		tail("husky", "Husky", 0x5E6678, Tails::husky);
		tail("red_panda", "Red Panda", 0xB5482A, Tails::redPanda);
		tail("bunny", "Bunny", 0xF6EEE8, Tails::bunny);
		tail("dragon", "Dragon", 0x8A3FA8, Tails::dragon);
		tail("devil", "Devil", 0xC2263A, Tails::devil);
		tail("rainbow", "Unicorn", 0xFF7EB6, Tails::rainbow);

		aura("hearts", "Hearts", 0xFF5F8F, Auras::hearts);
		aura("stars", "Stars", 0xFFD24D, Auras::stars);
		aura("circle", "Magic Circle", 0x9A6BFF, Auras::circle);
		aura("flames", "Ring of Fire", 0xFF6A2A, Auras::flames);
		aura("fireflies", "Fireflies", 0xF2F07A, Auras::fireflies);
		aura("petals", "Petals", 0xFF9EC0, Auras::petals);
		aura("snow", "Snowfall", 0x9FD0FF, Auras::snow);
		aura("fish", "School of Fish", 0xFF8A3A, Auras::fish);
		aura("notes", "Music", 0x5CC8FF, Auras::notes);
		aura("coins", "Paw Coins", 0xFFC233, Auras::coins);
		aura("rain_cloud", "Rain Cloud", 0xB9C0D4, Auras::rainCloud);

		model("calico_cat", "Calico Cat", 0xE8944A, false, PetArt::calico);
		animal("black_cat", "Tuxedo Cat", w -> cat(new OcelotEntity(w), 1));
		animal("ginger_cat", "Ginger Cat", w -> cat(new OcelotEntity(w), 2));
		animal("siamese_cat", "Siamese Cat", w -> cat(new OcelotEntity(w), 3));
		model("mini_dragon", "Mini Dragon", 0x7A4FD0, true, PetArt::dragon);
		model("fox", "Fox", 0xE8762C, false, PetArt::fox);
		model("ghost", "Ghost", 0xDCD6FF, true, PetArt::ghost);
		model("slime", "Slime", 0x6FD45A, false, PetArt::slime);
		model("penguin", "Penguin", 0x3A4560, false, PetArt::penguin);
		model("bee", "Bee", 0xFFC233, true, PetArt::bee);
		model("axolotl", "Axolotl", 0xFFB3C9, true, PetArt::axolotl);
		model("red_panda", "Red Panda", 0xC8552B, false, PetArt::redPanda);
		model("duckling", "Duckling", 0xFFD95C, false, PetArt::duck);
		model("turtle", "Turtle", 0x5E9E57, false, PetArt::turtle);
		model("jellyfish", "Jellyfish", 0xC79BFF, true, PetArt::jellyfish);
		model("owl", "Owl", 0x8A6A4C, true, PetArt::owl);
		model("tree_frog", "Tree Frog", 0x6CC24A, false, PetArt::frog);
		animal("puppy", "Puppy", w -> {
			WolfEntity wolf = baby(new WolfEntity(w));
			wolf.setTamed(true);
			return wolf;
		});
		animal("bunny", "Bunny", w -> {
			RabbitEntity rabbit = new RabbitEntity(w);
			rabbit.setVariant(1);
			return rabbit;
		});
		animal("piglet", "Piglet", w -> baby(new PigEntity(w)));
		animal("chick", "Chick", w -> baby(new ChickenEntity(w)));
	}

	private static void cape(String id, String name, int color, boolean moves, IntFunction<CapeArt.Art> art) {
		int frames = moves ? CapeArt.FRAMES : 1;
		CAPES.add(new Cosmetic.Cape(id, name, color, new Dyed<>(rgb -> skin(CapeArt.paint(frames, art.apply(rgb)), frames, false),
				old -> ((DynamicTexture) Minecraft.getInstance().getTextureManager().get(old.texture())).clearGlId())));
	}

	private static Skin skin(BufferedImage image, int frames, boolean ownPng) {
		return new Skin(Minecraft.getInstance().getTextureManager().register("simpleclient_cape", new DynamicTexture(image)), frames, ownPng);
	}

	private static void hat(String id, String name, int color, IntFunction<Shape> make) {
		HATS.add(new Cosmetic.Hat(id, name, color, new Dyed<>(make, Shape::free)));
	}

	private static void face(String id, String name, int color, IntFunction<Shape> make) {
		FACES.add(new Cosmetic.Face(id, name, color, new Dyed<>(make, Shape::free)));
	}

	private static void tail(String id, String name, int color, IntFunction<Shape> make) {
		TAILS.add(new Cosmetic.Tail(id, name, color, new Dyed<>(make, Shape::free)));
	}

	private static void aura(String id, String name, int color, IntFunction<Shape> make) {
		AURAS.add(new Cosmetic.Aura(id, name, color, new Dyed<>(make, Shape::free)));
	}

	private static void wings(String id, String name, int color, IntFunction<Shape> make) {
		WINGS.add(new Cosmetic.Wings(id, name, color, new Dyed<>(make, Shape::free)));
	}

	private static void animal(String id, String name, Function<World, MobEntity> spawn) {
		PETS.add(new Cosmetic.Pet(id, name, -1, spawn, null, false));
	}

	private static void model(String id, String name, int color, boolean flies, IntFunction<Shape> make) {
		PETS.add(new Cosmetic.Pet(id, name, color, w -> cat(new OcelotEntity(w), 0), new Dyed<>(make, Shape::free), flies));
	}

	private static OcelotEntity cat(OcelotEntity cat, int variant) {
		cat.setTamed(true);
		cat.setCatVariant(variant);
		return cat;
	}

	private static <A extends AnimalEntity> A baby(A animal) {
		animal.setBreedingAge(-24000);
		return animal;
	}

	/** Any PNG in the capes folder shaped like a normal cape texture (twice as wide as tall). */
	private static void loadCustomCapes() {
		try {
			Files.createDirectories(capeFolder());
			try (Stream<Path> files = Files.list(capeFolder())) {
				for (Path file : files.filter(f -> f.toString().toLowerCase().endsWith(".png")).sorted().toList()) loadCustomCape(file);
			}
		} catch (IOException e) {
			SimpleClient.LOGGER.error("Couldn't read the capes folder", e);
		}
	}

	private static void loadCustomCape(Path file) throws IOException {
		String name = file.getFileName().toString();
		name = name.substring(0, name.length() - 4);
		BufferedImage image = Files.size(file) > 8 << 20 ? null : ImageIO.read(file.toFile());
		if (image == null || image.getWidth() != image.getHeight() * 2 || image.getWidth() > 2048) {
			SimpleClient.LOGGER.warn("Skipped cape {}: it needs to be a PNG twice as wide as it is tall, up to 2048x1024", file.getFileName());
			return;
		}
		Skin skin = skin(image, 1, true);
		CAPES.add(new Cosmetic.Cape("custom:" + name, name, -1, new Dyed<>(rgb -> skin, old -> {})));
	}
}
