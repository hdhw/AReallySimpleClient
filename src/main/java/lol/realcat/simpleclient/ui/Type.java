package lol.realcat.simpleclient.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.resource.Identifier;

/** Text styles for the menus. Letters are painted at the size they are shown, so they are sharp at every scale. */
public enum Type {
	SMALL("Segoe UI", 7.6f), BODY("Segoe UI", 8.6f), STRONG("Segoe UI Semibold", 8.8f), TITLE("Segoe UI Semibold", 14), LOGO("Segoe UI Semibold", 25),
	/** Letters in the world, which don't follow the size of the window. */
	LYRIC("Segoe UI Black", 26);

	/** Says how each letter looks. It returns the colour and puts how far down the letter is moved in {@code move[0]}. */
	public interface Letter {
		int at(int index, double[] move);
	}


	private static final int SHEET = 1024;

	private record Glyph(int x, int y, double advance) {}

	/** Every letter used so far at one size. */
	private static final class Sheet {
		final Font font, fallback;
		final FontMetrics metrics, fallbackMetrics;
		final Graphics2D pen;
		final BufferedImage image = new BufferedImage(SHEET, SHEET, BufferedImage.TYPE_INT_ARGB);
		final DynamicTexture texture = new DynamicTexture(SHEET, SHEET);
		final Map<Character, Glyph> glyphs = new HashMap<>();
		final Identifier id;
		final int cell, pad, base, cap;

		Sheet(String name, int size) {
			// Fonts a computer doesn't have turn into Java's plain sans-serif.
			font = new Font(name, Font.PLAIN, size);
			fallback = new Font(Font.SANS_SERIF, Font.PLAIN, size);
			pen = image.createGraphics();
			pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			pen.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
			pen.setColor(Color.WHITE);
			metrics = pen.getFontMetrics(font);
			fallbackMetrics = pen.getFontMetrics(fallback);
			pad = 2 + size / 8;
			base = pad + (int) Math.ceil(size * 1.1);
			cell = pad * 2 + (int) Math.ceil(size * 1.45);
			cap = (int) Math.round(font.createGlyphVector(pen.getFontRenderContext(), "H").getVisualBounds().getHeight());
			id = Ui.upload("font" + name + size, texture);
		}

		boolean add(char c) {
			if (glyphs.containsKey(c)) return false;
			int columns = SHEET / cell;
			// shortcut: a full sheet starts over, fine until one string has more different letters than fit (about 100 at 4K).
			if (glyphs.size() == columns * columns) {
				glyphs.clear();
				BufferedImage blank = new BufferedImage(SHEET, SHEET, BufferedImage.TYPE_INT_ARGB);
				image.setData(blank.getRaster());
			}
			boolean known = font.canDisplay(c);
			int x = glyphs.size() % columns * cell, y = glyphs.size() / columns * cell;
			pen.setFont(known ? font : fallback);
			pen.setClip(x, y, cell, cell);
			pen.drawString(String.valueOf(c), x + pad, y + base);
			glyphs.put(c, new Glyph(x, y, (known ? metrics : fallbackMetrics).getStringBounds(String.valueOf(c), pen).getWidth()));
			return true;
		}

		void ready(String text) {
			boolean changed = false;
			// A sheet that fills up halfway starts over and loses the first letters, so go around once more.
			for (int round = 0; round < 2; round++) for (int i = 0; i < text.length(); i++) changed |= add(text.charAt(i));
			if (!changed) return;
			image.getRGB(0, 0, SHEET, SHEET, texture.getPixels(), 0, SHEET);
			texture.upload();
			Ui.smooth();
		}
	}

	private static final Map<Long, Sheet> SHEETS = new HashMap<>();
	private final String font;
	private final float size;

	Type(String font, float size) {
		this.font = font;
		this.size = size;
	}

	private float unit() {
		return this == LYRIC ? 48 / size : Ui.unit();
	}

	private Sheet sheet(String text) {
		int px = Math.max(6, Math.round(size * unit()));
		Sheet sheet = SHEETS.computeIfAbsent((long) ordinal() << 32 | px, k -> {
			Sheet s = new Sheet(font, px);
			s.ready(" !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[]_abcdefghijklmnopqrstuvwxyz|");
			return s;
		});
		sheet.ready(text);
		return sheet;
	}

	private static double width(Sheet s, String text) {
		double w = 0;
		for (int i = 0; i < text.length(); i++) w += s.glyphs.get(text.charAt(i)).advance;
		return w;
	}

	public double width(String text) {
		return width(sheet(text), text) / unit();
	}

	/** Draws text with its capitals centred on {@code middle}. */
	public void draw(String text, double x, double middle, int color) {
		if (text.isEmpty()) return;
		Sheet s = sheet(text);
		float u = Ui.unit();
		int tint = Ui.fade(color);
		double pen = Math.round(x * u);
		long top = Math.round(middle * u + s.cap / 2.0) - s.base;
		BufferBuilder out = Ui.begin(s.id);
		for (int i = 0; i < text.length(); i++) {
			Glyph g = s.glyphs.get(text.charAt(i));
			Ui.quad(out, (Math.round(pen) - s.pad) / u, top / u, s.cell / u, s.cell / u, g.x / (double) SHEET, g.y / (double) SHEET,
					(g.x + s.cell) / (double) SHEET, (g.y + s.cell) / (double) SHEET, tint);
			pen += g.advance;
		}
		Ui.end();
	}

	/** Draws text letter by letter, each with its own colour and height. */
	public void letters(String text, double x, double middle, Letter style) {
		if (text.isEmpty()) return;
		Sheet s = sheet(text);
		float u = unit();
		double pen = x, top = middle + (s.cap / 2.0 - s.base) / u;
		double[] move = new double[1];
		BufferBuilder out = Ui.begin(s.id);
		for (int i = 0; i < text.length(); i++) {
			Glyph g = s.glyphs.get(text.charAt(i));
			int color = style.at(i, move);
			Ui.quad(out, pen - s.pad / u, top + move[0], s.cell / u, s.cell / u, g.x / (double) SHEET, g.y / (double) SHEET,
					(g.x + s.cell) / (double) SHEET, (g.y + s.cell) / (double) SHEET, color);
			pen += g.advance / u;
		}
		Ui.end();
	}

	public void center(String text, double x, double w, double middle, int color) {
		draw(text, x + (w - width(text)) / 2, middle, color);
	}

	void right(String text, double right, double middle, int color) {
		draw(text, right - width(text), middle, color);
	}

	public String fit(String text, double room) {
		if (width(text) <= room) return text;
		int n = text.length();
		while (n > 0 && width(text.substring(0, n) + "...") > room) n--;
		return text.substring(0, n).stripTrailing() + "...";
	}

	/** As much of the start as fits. */
	String head(String text, double room) {
		int n = text.length();
		while (n > 0 && width(text.substring(0, n)) > room) n--;
		return text.substring(0, n);
	}

	/** Breaks text into at most {@code max} lines. */
	public List<String> wrap(String text, double room, int max) {
		List<String> lines = new ArrayList<>();
		String line = "", rest = text;
		while (!rest.isEmpty()) {
			int space = rest.indexOf(' ');
			String word = space < 0 ? rest : rest.substring(0, space);
			if (!line.isEmpty() && width(line + " " + word) > room) {
				if (lines.size() == max - 1) {
					lines.add(fit(line + " " + rest, room));
					return lines;
				}
				lines.add(line);
				line = "";
			}
			line = line.isEmpty() ? word : line + " " + word;
			rest = space < 0 ? "" : rest.substring(space + 1);
		}
		lines.add(line);
		return lines;
	}
}
