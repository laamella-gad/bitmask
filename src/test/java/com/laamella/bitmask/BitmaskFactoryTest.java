package com.laamella.bitmask;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DirectColorModel;
import java.awt.image.IndexColorModel;
import java.io.IOException;

import static com.laamella.bitmask.Tools.readStringResource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

public class BitmaskFactoryTest {

    @Test
    void emptyBitmaskHasRequestedSize() {
        assertEquals("...\n...\n", BitmaskFactory.createEmptyBitmask(3, 2).toString());
    }

    @Test
    void alphaThresholdOfImageThatIsNotSquare() {
        final BufferedImage image = new BufferedImage(3, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(1, 0, 63 << 24);
        image.setRGB(2, 0, 64 << 24);
        image.setRGB(0, 1, 255 << 24);
        assertEquals("..o\no..\n", BitmaskFactory.createBitmaskFromAlphaChannel(image, 0.25).toString());
    }

    @Test
    void testAlpha05() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/circle_with_alpha.png"));
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAlphaChannel(image, 0.5);
        assertEquals(readStringResource("/circle_with_alpha_at_0.5.txt"), bitmask.toString());
    }

    @Test
    void testAlpha0() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/circle_with_alpha.png"));
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAlphaChannel(image, 0);
        assertEquals(readStringResource("/circle_with_alpha_at_0.txt"), bitmask.toString());
    }

    @Test
    void testAlpha1() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/circle_with_alpha.png"));
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAlphaChannel(image, 1);
        assertEquals(readStringResource("/circle_with_alpha_at_1.txt"), bitmask.toString());
    }

    @Test
    void testNoAlphaBreaks() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/color_keyed.gif"));
        try {
            BitmaskFactory.createBitmaskFromAlphaChannel(image, 1);
        } catch (final IllegalArgumentException exception) {
            return;
        }
        fail("");
    }

    @Test
    void alphaOf16Bits() {
        final ColorModel colorModel = new ComponentColorModel(ColorSpace.getInstance(ColorSpace.CS_sRGB), true, false,
                Transparency.TRANSLUCENT, DataBuffer.TYPE_USHORT);
        final BufferedImage image = createImage(colorModel, 3);
        image.getRaster().setPixel(0, 0, new int[]{0, 0, 0, 655}); // 1%
        image.getRaster().setPixel(1, 0, new int[]{0, 0, 0, 26214}); // 40%
        image.getRaster().setPixel(2, 0, new int[]{0, 0, 0, 39321}); // 60%
        assertEquals("..o\n", BitmaskFactory.createBitmaskFromAlphaChannel(image, 0.5).toString());
    }

    @Test
    void alphaOf4Bits() {
        final BufferedImage image = createImage(new DirectColorModel(16, 0x0f00, 0x00f0, 0x000f, 0xf000), 3);
        image.getRaster().setPixel(0, 0, new int[]{0, 0, 0, 0});
        image.getRaster().setPixel(1, 0, new int[]{0, 0, 0, 7});
        image.getRaster().setPixel(2, 0, new int[]{0, 0, 0, 15});
        assertEquals("..o\n", BitmaskFactory.createBitmaskFromAlphaChannel(image, 0.5).toString());
    }

    @Test
    void alphaOfPaletteImage() {
        final byte[] gray = {0, (byte) 255};
        final int transparentIndex = 0;
        final BufferedImage image = createImage(new IndexColorModel(8, 2, gray, gray, gray, transparentIndex), 3);
        image.getRaster().setSample(1, 0, 0, 1);
        assertEquals(".o.\n", BitmaskFactory.createBitmaskFromAlphaChannel(image, 0.5).toString());
    }

    private static BufferedImage createImage(final ColorModel colorModel, final int width) {
        return new BufferedImage(colorModel, colorModel.createCompatibleWritableRaster(width, 1), false, null);
    }

    @Test
    void testColorKeyWhite() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/color_keyed.gif"));
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromColorKey(image, Color.WHITE);
        assertEquals(readStringResource("/color_keyed_white.txt"), bitmask.toString());
    }

    @Test
    void testColorKeyRed() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/color_keyed.gif"));
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromColorKey(image, new Color(232, 20, 20));
        assertEquals(readStringResource("/color_keyed_red.txt"), bitmask.toString());
    }

    @Test
    void colorKeyComparesRedGreenAndBlue() {
        final BufferedImage image = new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, 0x102030);
        image.setRGB(1, 0, 0x112030);
        image.setRGB(2, 0, 0x102130);
        image.setRGB(0, 1, 0x102031);
        image.setRGB(1, 1, 0x102030);
        image.setRGB(2, 1, 0x102030);
        assertEquals(".oo\no..\n",
                BitmaskFactory.createBitmaskFromColorKey(image, new Color(0x102030)).toString());
    }

    @Test
    void testColorKeyBlack() throws IOException {
        final BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/color_keyed.gif"));
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromColorKey(image, Color.BLACK);
        assertEquals(readStringResource("/color_keyed_black.txt"), bitmask.toString());
    }

    @Test
    void asciiArtWithAllKindsOfLineEnds() {
        assertEquals("oo\n.o\n", BitmaskFactory.createBitmaskFromAsciiArt("oo\n.o\n", 'o').toString());
        assertEquals("oo\n.o\n", BitmaskFactory.createBitmaskFromAsciiArt("oo\r\n.o\r\n", 'o').toString());
        assertEquals("oo\n.o\n", BitmaskFactory.createBitmaskFromAsciiArt("oo\r.o\r", 'o').toString());
        assertEquals("oo\n.o\n", BitmaskFactory.createBitmaskFromAsciiArt("oo\n.o", 'o').toString());
    }

    @Test
    void emptyAsciiArtIsRejected() {
        assertAsciiArtIsRejected("");
        assertAsciiArtIsRejected("\n");
    }

    @Test
    void asciiArtWithUnequalLinesIsRejected() {
        assertAsciiArtIsRejected("o\nooo");
        assertAsciiArtIsRejected("o\n" + "o".repeat(65));
        assertAsciiArtIsRejected("ooo\no");
        assertAsciiArtIsRejected("oo\n\noo");
        assertAsciiArtIsRejected("\noo");
    }

    private static void assertAsciiArtIsRejected(final String art) {
        assertThrows(IllegalArgumentException.class, () -> BitmaskFactory.createBitmaskFromAsciiArt(art, 'o'));
    }
}
