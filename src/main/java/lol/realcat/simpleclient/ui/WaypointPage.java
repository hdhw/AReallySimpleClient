package lol.realcat.simpleclient.ui;

import java.util.List;
import lol.realcat.simpleclient.Colors;
import lol.realcat.simpleclient.Modules;
import lol.realcat.simpleclient.SimpleClient;
import lol.realcat.simpleclient.Waypoints;
import net.minecraft.client.Minecraft;

/** The places you marked in this world. */
final class WaypointPage {
	private static final int ROW = 24;
	private final MenuScreen menu;
	/** The one whose delete button was clicked once. */
	private Waypoints.Point sure;

	WaypointPage(MenuScreen menu) {
		this.menu = menu;
	}

	void draw() {
		int x = menu.px + MenuScreen.PAD, w = menu.pw - MenuScreen.PAD * 2, from = menu.top + 34;
		var me = Minecraft.getInstance().player;
		if (me == null) {
			Type.BODY.center("Waypoints belong to a world. Join one first.", x, w, (menu.top + menu.bottom) / 2.0, Ui.MUTED);
			return;
		}
		var name = menu.field("waypoint", Waypoints.NAME);
		menu.input(name, null, "Name for where you stand", x, menu.top + 8, w - 74, 18);
		menu.button("Add here", null, x + w - 70, menu.top + 8, 70, 18, true, () -> {
			Waypoints.add(name.getText());
			name.setText("");
		});
		List<Waypoints.Point> points = List.copyOf(Waypoints.here());
		if (points.isEmpty()) {
			String key = Modules.WAYPOINTS.key == 0 ? "Add one here, or give Waypoints a key." : "Add one here, or press " + SimpleClient.keyName(Modules.WAYPOINTS.key) + " in the game.";
			Type.BODY.center("No waypoints in this world yet. " + key, x, w, from + 50, Ui.MUTED);
			return;
		}
		double y = menu.list("waypoints", x - 4, from, w + 6, menu.bottom - from - 4, points.size() * ROW + 4);
		for (Waypoints.Point p : points) {
			if (y < menu.bottom && y + ROW > from) row(p, x, y, w, p.dimension() == me.dimension ? (int) p.distance(me.x, me.y, me.z) + " m" : dimension(p.dimension()));
			y += ROW;
		}
		menu.endList("waypoints", Ui.PANEL);
	}

	private void row(Waypoints.Point p, double x, double y, double w, String away) {
		double middle = y + ROW / 2.0;
		menu.swatch(x, middle - 5.5, 11, Colors.of(p.color()), Ui.PANEL, false, menu.area(x - 2, middle - 8, 15, 16, () -> Waypoints.recolor(p)));
		Type.BODY.draw(Type.BODY.fit(p.name(), 130), x + 20, middle, Ui.TEXT);
		Type.SMALL.draw(p.x() + ", " + p.y() + ", " + p.z(), x + 158, middle, Ui.MUTED);
		Type.SMALL.right(away, x + w - 64, middle, Ui.MUTED);
		boolean asked = p.equals(sure);
		menu.button(asked ? "Sure?" : "Delete", null, x + w - 54, y + 4, 54, 16, asked, () -> {
			if (asked) Waypoints.remove(p);
			sure = asked ? null : p;
		});
	}

	private static String dimension(int id) {
		return id == -1 ? "Nether" : id == 1 ? "The End" : "Overworld";
	}
}
