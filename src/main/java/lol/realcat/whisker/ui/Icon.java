package lol.realcat.whisker.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.StringTokenizer;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;

/** Line icons on a 24 by 24 grid. M, L, Q and Z are move, line, curve and close; O is a circle (x y r), R a rounded box (x y w h r), and a leading F fills the shape. */
final class Icon {
	private static final Map<String, String> SHAPES = Map.ofEntries(
			Map.entry("Mods", "R3 3 8 8 2R13 3 8 8 2R3 13 8 8 2R13 13 8 8 2"),
			Map.entry("Wardrobe", "M2.5 18.5L21.5 18.5M7 18L6 5Q12 3.5 18 5L17 18M6.7 13L17.3 13"),
			Map.entry("CAPE", "M8 3L16 3L19 21Q12 17.5 5 21ZM8 3Q12 6 16 3"),
			Map.entry("HAT", "M2.5 18.5L21.5 18.5M7 18L6 5Q12 3.5 18 5L17 18M6.7 13L17.3 13"),
			Map.entry("FACE", "R2.5 9 8 7 2.5R13.5 9 8 7 2.5M10.5 11.5Q12 10.5 13.5 11.5"),
			Map.entry("WINGS", "M12 8Q8 2 2 4Q2 11 6 13Q5 17 9 18Q12 16 12 11Q12 16 15 18Q19 17 18 13Q22 11 22 4Q16 2 12 8"),
			Map.entry("TAIL", "M4 20.5Q13 22 15 16Q17.5 9 13.5 5.5Q10 3 8.5 6.5M4 17Q10.5 18 11.8 14.5Q13.5 9.5 11.5 8Q10 6.8 8.5 6.5M4 17L4 20.5"),
			Map.entry("mini_you", "O12 5 2.8M12 8L12 14.5M6.5 10.5L12 9.5L17.5 6.5M12 14.5L8 20.5M12 14.5L16.5 19M2.5 5Q3 9 5 10M21.5 13Q21 9 19.5 8"),
			Map.entry("AURA", "M12 3L13.6 9.4L20 11L13.6 12.6L12 19L10.4 12.6L4 11L10.4 9.4ZM19 16L19 21M16.5 18.5L21.5 18.5"),
			Map.entry("PET", "O6 10 1.8O10 6 1.8O14.5 6 1.8O18.5 10 1.8M12.2 11Q8 14 7.5 17.5Q8 20.5 12.2 19Q16.5 20.5 17 17.5Q16.5 14 12.2 11"),
			Map.entry("shuffle", "M3 7L7 7Q10 7 12 12Q14 17 17 17L21 17M3 17L7 17Q10 17 12 12Q14 7 17 7L21 7M18.5 4.5L21 7L18.5 9.5M18.5 14.5L21 17L18.5 19.5"),
			Map.entry("fps", "M4 18Q2 6 12 5Q22 6 20 18M12 15L16 9.5"),
			Map.entry("cps", "R6.5 3 11 18 5.5M12 3L12 10M6.5 10L17.5 10"),
			Map.entry("ping", "M4 20L4 16M9.3 20L9.3 12M14.6 20L14.6 8M20 20L20 4"),
			Map.entry("reach", "M3 21L21 3M15 3L21 3L21 9M7 13L10.5 16.5M11 9L13 11"),
			Map.entry("combo", "M4 7L9 12L4 17M10 7L15 12L10 17M16 7L21 12L16 17"),
			Map.entry("coords", "M12 21Q5 14 5 9.5Q5 3 12 3Q19 3 19 9.5Q19 14 12 21ZO12 9.5 2.4"),
			Map.entry("potions", "M9 3L15 3M10 3L10 9Q4.5 12 4.5 16Q4.5 21 12 21Q19.5 21 19.5 16Q19.5 12 14 9L14 3M5 15L19 15"),
			Map.entry("clock", "O12 12 8.5M12 7L12 12L15.5 14"),
			Map.entry("speed", "M3 8L13 8Q17 8 17 5.5Q17 3.5 14.8 3.5M3 12L19 12M3 16L12 16Q15.5 16 15.5 18.5Q15.5 20.5 13.5 20.5"),
			Map.entry("direction", "O12 12 9M15.5 8.5L13.5 13.5L8.5 15.5L10.5 10.5Z"),
			Map.entry("server", "R3 4 18 7 2R3 13 18 7 2M7 7.5L8 7.5M7 16.5L8 16.5"),
			Map.entry("playtime", "M6 3L18 3M6 21L18 21M7 3Q7 9 12 12Q17 15 17 21M17 3Q17 9 12 12Q7 15 7 21"),
			Map.entry("memory", "R6 6 12 12 2M9 6L9 3M15 6L15 3M9 21L9 18M15 21L15 18M6 9L3 9M6 15L3 15M21 9L18 9M21 15L18 15"),
			Map.entry("healing", "R3 3 18 18 5M12 7.5L12 16.5M7.5 12L16.5 12"),
			Map.entry("keystrokes", "R9 3 6 6 1.5R2 11 6 6 1.5R9 11 6 6 1.5R16 11 6 6 1.5M5 21L19 21"),
			Map.entry("armor", "M8 3L3 6L5 11L7 10L7 21L17 21L17 10L19 11L21 6L16 3Q12 7 8 3Z"),
			Map.entry("crosshair", "M12 3L12 9M12 15L12 21M3 12L9 12M15 12L21 12"),
			Map.entry("hit_marker", "M5 5L9.5 9.5M19 5L14.5 9.5M5 19L9.5 14.5M19 19L14.5 14.5"),
			Map.entry("hit_color", "M12 3Q5 11 5 15Q5 21 12 21Q19 21 19 15Q19 11 12 3ZM9 15Q9 17.5 11.5 18"),
			Map.entry("hit_particles", "M9 4L10.4 9.6L16 11L10.4 12.4L9 18L7.6 12.4L2 11L7.6 9.6ZM18 3L18 7M16 5L20 5M18.5 15L18.5 20M16 17.5L21 17.5"),
			Map.entry("kill_effect", "M5 12Q2 12 2.5 9Q3 6.5 6 6.5Q7 3 11.5 3Q16 3 17 6.5Q21 6 21.5 9Q22 12 18.5 12M13 9L9.5 15L14 15L11 21"),
			Map.entry("low_fire", "M12 21Q5 21 5 15Q5 11 9 8Q9 11 11 11Q13 8 11 3Q19 7 19 15Q19 21 12 21Z"),
			Map.entry("kill_say", "M4 4L20 4L20 16L11 16L6 20.5L6 16L4 16ZM9 8L15 12M15 8L9 12"),
			Map.entry("auto_gg", "M7 3L17 3L17 9Q17 14 12 14Q7 14 7 9ZM7 5L3.5 5Q3.5 10 7.5 10M17 5L20.5 5Q20.5 10 16.5 10M12 14L12 18M8 20.5L16 20.5"),
			Map.entry("name_ping", "M5 17L19 17Q17 15 17 10Q17 4.5 12 4.5Q7 4.5 7 10Q7 15 5 17ZM10 20Q12 21.5 14 20M12 4.5L12 2.5"),
			Map.entry("chat_time", "M4 4L20 4L20 16L11 16L6 20.5L6 16L4 16ZM12 6.8L12 10.5L14.5 12"),
			Map.entry("tab_ping", "R3 4 18 16 3M7 9L12 9M7 14L12 14M16 9L17 9M16 14L17 14"),
			Map.entry("block_outline", "M12 3L20 7.5L20 16.5L12 21L4 16.5L4 7.5ZM4 7.5L12 12L20 7.5M12 12L12 21"),
			Map.entry("time_changer", "M20 14Q15 16 11.5 12.5Q8 9 10 4Q3 6 3.5 13Q5 20.5 12.5 20.5Q18 20 20 14ZM17 3L17 7M15 5L19 5"),
			Map.entry("clear_weather", "O8.5 8.5 3.5M8.5 1.8L8.5 2.8M1.8 8.5L2.8 8.5M3.8 3.8L4.5 4.5M13.2 3.8L12.5 4.5M9 20L18 20Q21.5 20 21.5 16.8Q21.5 13.8 18.3 13.8Q17.3 11 14.2 11Q10.8 11 10.2 14.5Q6.5 14.3 6.5 17.3Q6.5 20 9 20"),
			Map.entry("lyrics_pill", "R2.5 7 19 10 5M7.5 10.5L7.5 13.5M10.5 9.5L10.5 14.5M13.5 12L17.5 12"),
			Map.entry("lyrics", "M9 17.5L9 5L19 3L19 15.5O6.5 17.5 2.5O16.5 15.5 2.5"),
			Map.entry("emotes", "O12 4.5 2.4M12 8L12 14M4.5 5.5L12 9.5L19.5 12M12 14L7.5 21M12 14L17 20.5"),
			Map.entry("trail", "O18.5 6 2.5M15 9Q10 9 9 13Q8 17 3 17M17 11Q13 12 12 16Q11 20 6 20.5"),
			Map.entry("shot_trails", "O18 6 3M14.5 9.5L4 20M12 7L6 13M17 12L11 18"),
			Map.entry("jump_rings", "M12 14L12 3M8 7L12 3L16 7M7 13Q3 14.5 3 16.5Q3 20 12 20Q21 20 21 16.5Q21 14.5 17 13"),
			Map.entry("sparkles", "M10 3L11.8 9.2L18 11L11.8 12.8L10 19L8.2 12.8L2 11L8.2 9.2ZM19 3L19 7M17 5L21 5M19 16L19 20M17 18L21 18"),
			Map.entry("sky", "M3 21L9.5 14.5M6 21L11 16M3 17L8 12M15 3L16.8 7.2L21 9L16.8 10.8L15 15L13.2 10.8L9 9L13.2 7.2Z"),
			Map.entry("pet_talk", "M3 4L21 4L21 16L12 16L7 20.5L7 16L3 16ZM8 10L8.4 10M12 10L12.4 10M16 10L16.4 10"),
			Map.entry("hit_sound", "M4 9.5L8 9.5L13 5L13 19L8 14.5L4 14.5ZM16 9Q18.5 12 16 15M18.5 6.5Q23 12 18.5 17.5"),
			Map.entry("click_pulse", "O12 12 2.5O12 12 6O12 12 9.8"),
			Map.entry("hand_view", "M20 4L13 5L6 12L12 18L19 11ZM9 15L4 20M4.5 15.5L8.5 19.5"),
			Map.entry("item_physics", "M12 3L18 6L18 11L12 14L6 11L6 6ZM6 6L12 9L18 6M12 9L12 14M3 20.5L21 20.5M8 17.5L16 17.5"),
			Map.entry("motion_blur", "O15.5 12 5.5M2.5 8L8 8M4.5 12L7.5 12M2.5 16L8 16"),
			Map.entry("stretch", "R3 6 18 12 2M10 12L6 12M8 10L6 12L8 14M14 12L18 12M16 10L18 12L16 14"),
			Map.entry("Profiles", "O12 8 4M4 20.5Q4 14.5 12 14.5Q20 14.5 20 20.5"),
			Map.entry("search", "O10.5 10.5 6.5M15.5 15.5L21 21"),
			Map.entry("settings", "M3 7L11 7M17 7L21 7O14 7 3M3 17L7 17M13 17L21 17O10 17 3"),
			Map.entry("back", "M15 5L8 12L15 19"),
			Map.entry("close", "M6 6L18 18M18 6L6 18"),
			Map.entry("plus", "M12 5L12 19M5 12L19 12"),
			Map.entry("check", "M5 13L10 18L20 7"),
			Map.entry("copy", "R9 9 11 11 2.5M5.5 15Q4 15 4 13L4 6Q4 4 6 4L13 4Q15 4 15 5.5"),
			Map.entry("paste", "R5 5 14 16 2.5R9 3 6 4 1.5"),
			Map.entry("move", "M12 3L12 21M3 12L21 12M9 6L12 3L15 6M9 18L12 21L15 18M6 9L3 12L6 15M18 9L21 12L18 15"),
			Map.entry("toggle_sprint", "M5 5L12 12L5 19M12 5L19 12L12 19"),
			Map.entry("toggle_sneak", "M5 5L12 12L19 5M5 12L12 19L19 12"),
			Map.entry("hit_delay", "O12 13.5 7.5M12 13.5L12 9M9.5 2.5L14.5 2.5"),
			Map.entry("block_hit", "M12 3L20 6L20 11Q20 18 12 21Q4 18 4 11L4 6Z"),
			Map.entry("hurt_cam", "M12 20.5Q3 14 3 8.5Q3 4 7.5 4Q10.5 4 12 7Q13.5 4 16.5 4Q21 4 21 8.5Q21 14 12 20.5Z"),
			Map.entry("zoom", "O10.5 10.5 6.5M15.5 15.5L21 21M7.8 10.5L13.2 10.5M10.5 7.8L10.5 13.2"),
			Map.entry("freelook", "M4 12Q4 4 12 4Q17 4 19 8M19.5 3.5L19 8L14.5 7.5M20 12Q20 20 12 20Q7 20 5 16M4.5 20.5L5 16L9.5 16.5"),
			Map.entry("fullbright", "O12 12 4M12 2L12 4M12 20L12 22M2 12L4 12M20 12L22 12M5 5L6.3 6.3M17.7 17.7L19 19M5 19L6.3 17.7M17.7 6.3L19 5"),
			Map.entry("scoreboard", "R4 3 16 18 3M8 8L16 8M8 12L16 12M8 16L12 16"),
			Map.entry("boost", "M13 2L4.5 14L11 14L10 22L19.5 10L13 10Z"),
			Map.entry("entity_distance", "M3 12L21 12M7 8L3 12L7 16M17 8L21 12L17 16"),
			Map.entry("cat", "FM3.5 24Q3 16.5 7.4 13Q4.6 11 5 6.5L5.6 1.4L9.4 4Q12 3.3 14.6 4L18.4 1.4L19 6.5Q19.4 11 16.6 13Q21 16.5 20.5 24Z"),
			Map.entry("tail", "M3 21Q12 23 15 17Q18 10 13 6Q10 4 9 7"));
	private static final Map<String, Identifier> PAINTED = new HashMap<>();

	private Icon() {}

	static void draw(String name, double x, double y, double size, int color) {
		float u = Ui.unit();
		int px = Math.max(4, (int) Math.round(size * u));
		Identifier id = PAINTED.computeIfAbsent(name + px, k -> {
			BufferedImage image = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
			paint(name, image.createGraphics(), 0, 0, px, Color.WHITE);
			// Clear pixels still need the right colour, or smoothing darkens the edges.
			for (int j = 0; j < px; j++) for (int i = 0; i < px; i++) image.setRGB(i, j, image.getRGB(i, j) | 0xFFFFFF);
			return Ui.upload("icon_" + name.toLowerCase(java.util.Locale.ROOT) + px, new DynamicTexture(image));
		});
		BufferBuilder out = Ui.begin(id);
		Ui.quad(out, Ui.snap(x), Ui.snap(y), px / u, px / u, 0, 0, 1, 1, Ui.fade(color));
		Ui.end();
	}

	static void paint(String name, Graphics2D g, double x, double y, double size, Color color) {
		String shape = SHAPES.get(name);
		Path2D path = path(shape);
		path.transform(new AffineTransform(size / 24, 0, 0, size / 24, x, y));
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g.setColor(color);
		g.setStroke(new BasicStroke((float) ((name.equals("tail") ? 3.4 : 1.9) * size / 24), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		if (shape.startsWith("F")) g.fill(path);
		else g.draw(path);
	}

	private static Path2D path(String shape) {
		Path2D p = new Path2D.Double();
		StringTokenizer in = new StringTokenizer(shape.replaceAll("([A-Z])", " $1 "));
		while (in.hasMoreTokens()) {
			switch (in.nextToken()) {
				case "M" -> p.moveTo(next(in), next(in));
				case "L" -> p.lineTo(next(in), next(in));
				case "Q" -> p.quadTo(next(in), next(in), next(in), next(in));
				case "Z" -> p.closePath();
				case "O" -> {
					double x = next(in), y = next(in), r = next(in);
					p.append(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2), false);
				}
				case "R" -> {
					double x = next(in), y = next(in), w = next(in), h = next(in), r = next(in);
					p.append(new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2), false);
				}
				default -> {}
			}
		}
		return p;
	}

	private static double next(StringTokenizer in) {
		return Double.parseDouble(in.nextToken());
	}
}
