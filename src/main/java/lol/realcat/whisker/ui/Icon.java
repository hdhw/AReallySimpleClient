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
			Map.entry("search", "O10.5 10.5 6.5M15.5 15.5L21 21"),
			Map.entry("back", "M15 5L8 12L15 19"),
			Map.entry("close", "M6 6L18 18M18 6L6 18"),
			Map.entry("plus", "M12 5L12 19M5 12L19 12"),
			Map.entry("check", "M5 13L10 18L20 7"),
			Map.entry("move", "M12 3L12 21M3 12L21 12M9 6L12 3L15 6M9 18L12 21L15 18M6 9L3 12L6 15M18 9L21 12L18 15"),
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
