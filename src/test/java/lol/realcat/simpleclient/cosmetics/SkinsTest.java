package lol.realcat.simpleclient.cosmetics;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SkinsTest {
	@TempDir Path dir;

	private Path png(BufferedImage image) throws IOException {
		Path file = dir.resolve("skin.png");
		ImageIO.write(image, "png", file.toFile());
		return file;
	}

	private String refusal(Path file) {
		return assertThrows(IOException.class, () -> Skins.read(file)).getMessage();
	}

	@Test
	void tellsSlimArmsFromClassicOnes() throws IOException {
		assertTrue(Skins.read(png(SkinArt.hoodie(0xFF8A4C, 0xFFE0C0, true, false))).thin());
		assertFalse(Skins.read(png(SkinArt.hoodie(0xFF8A4C, 0xFFE0C0, false, false))).thin());
	}

	@Test
	void turnsOldSkinsIntoNewOnes() throws IOException {
		var p = Skins.read(png(SkinArt.hoodie(0x4D8DFF, 0xFFFFFF, false, true)));
		assertFalse(p.thin());
		assertEquals(64, p.image().getHeight());
		assertNotEquals(0, p.image().getRGB(20, 53) >>> 24, "the second leg is filled in");
	}

	@Test
	void picturesWithNoClearPixelsAreClassic() throws IOException {
		var solid = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
		assertFalse(Skins.read(png(solid)).thin());
	}

	@Test
	void saysWhatIsWrong() throws IOException {
		assertEquals("Skins are 64x64 or 64x32. This is 100x40.", refusal(png(new BufferedImage(100, 40, BufferedImage.TYPE_INT_ARGB))));
		Path text = Files.writeString(dir.resolve("notes.png"), "this is not a picture, just some words");
		assertEquals("That isn't a PNG picture.", refusal(text));
		assertEquals("That isn't a PNG picture.", refusal(Files.write(dir.resolve("empty.png"), new byte[0])));
		byte[] whole = Files.readAllBytes(png(SkinArt.hoodie(0, 0, false, false)));
		assertEquals("That PNG is damaged.", refusal(Files.write(dir.resolve("half.png"), java.util.Arrays.copyOf(whole, 60))));
	}
}
