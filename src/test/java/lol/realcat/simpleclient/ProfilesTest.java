package lol.realcat.simpleclient;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProfilesTest {
	@TempDir Path dir;
	Module zoom;
	Setting.Num amount;
	Setting.Choice style;
	Profiles profiles;

	@BeforeEach
	void setUp() throws IOException {
		zoom = new Module("zoom", "Zoom", "", Module.Category.VISUAL, true, 67);
		amount = zoom.add(new Setting.Num("Amount", 4, 2, 10, 0.5));
		style = zoom.add(new Setting.Choice("Style", "Smooth", "Instant"));
		profiles = new Profiles(dir, List.of(zoom));
		profiles.start();
	}

	@Test
	void settingsFromBeforeTheRenameMoveOver() throws IOException {
		Path config = dir.resolve("config"), old = config.resolve("whisker"), now = config.resolve("areallysimpleclient");
		assertEquals(now, SimpleClient.folder(config));
		Files.createDirectories(old.resolve("skins"));
		Files.writeString(old.resolve("skins/me.png"), "mine");
		assertEquals(now, SimpleClient.folder(config));
		assertEquals("mine", Files.readString(now.resolve("skins/me.png")));
		assertFalse(Files.exists(old));
		Files.createDirectories(old);
		assertEquals(now, SimpleClient.folder(config));
		assertEquals("mine", Files.readString(now.resolve("skins/me.png")));
	}

	@Test
	void switchingKeepsEachProfilesState() throws IOException {
		profiles.switchTo("BedWars");
		zoom.setEnabled(false);
		amount.set(7.6);
		profiles.cosmetics.put("cape", "midnight");
		profiles.switchTo("Default");
		assertTrue(zoom.enabled());
		assertEquals(4, amount.get());
		assertTrue(profiles.cosmetics.isEmpty());
		profiles.switchTo("BedWars");
		assertFalse(zoom.enabled());
		assertEquals(7.5, amount.get());
		assertEquals("midnight", profiles.cosmetics.get("cape"));
	}

	@Test
	void activeProfileSurvivesRestart() throws IOException {
		profiles.switchTo("SkyWars");
		Profiles next = new Profiles(dir, List.of(zoom));
		next.start();
		assertEquals("SkyWars", next.active());
	}

	@Test
	void badValuesFallBack() throws IOException {
		profiles.importJson("{\"modules\":{\"zoom\":{\"enabled\":\"yes\",\"key\":\"x\",\"settings\":{\"Amount\":999,\"Style\":\"nope\"}}}}");
		assertTrue(zoom.enabled());
		assertEquals(67, zoom.key);
		assertEquals(10, amount.get());
		assertEquals("Smooth", style.get());
		assertThrows(IOException.class, () -> profiles.importJson("not json"));
		assertThrows(IOException.class, () -> profiles.importJson("{}"));
	}

	@Test
	void brokenFileIsKept() throws IOException {
		Files.writeString(dir.resolve("Default.json"), "{oops");
		new Profiles(dir, List.of(zoom)).start();
		assertEquals("{oops", Files.readString(dir.resolve("Default.json.broken")));
	}

	@Test
	void namesCannotEscapeTheFolder() {
		assertFalse(Profiles.validName("../evil"));
		assertFalse(Profiles.validName(""));
		assertFalse(Profiles.validName("a/b"));
		assertTrue(Profiles.validName("Bed Wars"));
	}
}
