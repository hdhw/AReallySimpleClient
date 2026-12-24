package lol.realcat.simpleclient;

import java.util.List;
import java.util.function.Function;
import lol.realcat.simpleclient.ui.Ui;
import net.minecraft.client.Minecraft;

/** One or more lines of text, such as "144 FPS". */
public final class TextHud extends HudModule {
	private final Function<Minecraft, List<String>> source;
	private final List<String> sample;
	private List<String> lines = List.of();
	private int textWidth;

	/** {@code source} returns no lines to hide the element. It only runs in a world. */
	public TextHud(String id, String name, String description, boolean enabled, double x, double y, List<String> sample, Function<Minecraft, List<String>> source) {
		super(id, name, description, enabled, x, y);
		this.sample = sample;
		this.source = source;
	}

	@Override
	public void tick(Minecraft mc) {
		List<String> next = source.apply(mc);
		if (next.equals(lines)) return;
		lines = next;
		textWidth = widest(next);
	}

	private static int widest(List<String> lines) {
		return lines.stream().mapToInt(Ui.font()::getWidth).max().orElse(0);
	}

	@Override
	public boolean hasContent() {
		return !lines.isEmpty();
	}

	@Override
	public int width() {
		return (lines.isEmpty() ? widest(sample) : textWidth) + 8;
	}

	@Override
	public int height() {
		return (lines.isEmpty() ? sample : lines).size() * 10 + 5;
	}

	@Override
	protected void draw(boolean preview) {
		if (background.get()) Ui.panel(0, 0, width(), height(), Ui.HUD_BACKGROUND);
		int ink = Colors.of(color.get()), y = 4;
		for (String line : lines.isEmpty() ? sample : lines) {
			Ui.shadowText(line, 4, y, ink);
			y += 10;
		}
	}
}
