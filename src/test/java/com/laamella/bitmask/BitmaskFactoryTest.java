package com.laamella.bitmask;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

import static com.laamella.bitmask.Tools.readStringResource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;

public class BitmaskFactoryTest {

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
