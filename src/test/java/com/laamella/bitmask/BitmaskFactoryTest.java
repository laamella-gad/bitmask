package com.laamella.bitmask;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

import static com.laamella.bitmask.Tools.readStringResource;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
