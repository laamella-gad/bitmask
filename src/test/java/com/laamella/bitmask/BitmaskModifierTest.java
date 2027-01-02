package com.laamella.bitmask;

import org.junit.jupiter.api.Test;

import static com.laamella.bitmask.Tools.readStringResource;
import static org.junit.jupiter.api.Assertions.*;

public class BitmaskModifierTest {
    @Test
    void testScaleDown() {
        final String pattern = readStringResource("/test_pattern.txt");
        final String scaledPattern = readStringResource("/scaled_down_test_pattern.txt");
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt(pattern, 'o');
        final Bitmask actual = BitmaskModifier.scale(bitmask, 10, 10);
        assertEquals(scaledPattern, actual.toString());
    }

    @Test
    void testScaleEqual() {
        final String pattern = readStringResource("/test_pattern.txt");
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt(pattern, 'o');
        final Bitmask actual = BitmaskModifier.scale(bitmask, bitmask.getWidth(), bitmask.getHeight());
        assertEquals(pattern + "\n", actual.toString());
    }

    @Test
    void testScaleUp() {
        final String pattern = readStringResource("/test_pattern.txt");
        final String scaledPattern = readStringResource("/scaled_up_test_pattern.txt");
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt(pattern, 'o');
        final Bitmask actual = BitmaskModifier.scale(bitmask, 100, 63);
        assertEquals(scaledPattern, actual.toString());
    }

    @Test
    void scaleWithOneSizeBelow1() {
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt("oo\noo", 'o');
        assertEquals(".\n", BitmaskModifier.scale(bitmask, 0, 5).toString());
        assertEquals(".\n", BitmaskModifier.scale(bitmask, 5, 0).toString());
    }

    @Test
    void testScaleTo0() {
        final String pattern = readStringResource("/test_pattern.txt");
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt(pattern, 'o');
        final Bitmask actual = BitmaskModifier.scale(bitmask, 0, 0);
        assertEquals(1, actual.getWidth());
        assertEquals(1, actual.getHeight());
        assertFalse(actual.getBit(0, 0));
    }

    @Test
    void testCopyConstructorCreatesEqualBitmasks() {
        final String pattern = readStringResource("/test_pattern.txt");
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt(pattern, 'o');
        final Bitmask bitmask2 = new Bitmask(bitmask);
        assertEquals(bitmask.toString(), bitmask2.toString());
    }

    @Test
    void testCopyConstructorDoesNotShareData() {
        final String pattern = readStringResource("/test_pattern.txt");
        final Bitmask bitmask = BitmaskFactory.createBitmaskFromAsciiArt(pattern, 'o');
        final Bitmask bitmask2 = new Bitmask(bitmask);
        bitmask.setBit(0, 0);
        assertNotEquals(bitmask.toString(), bitmask2.toString());
    }

    @Test
    void testDrawAt0_0() {
        final Bitmask bitmask1 = Tools.createBitmaskFromResource("/test_pattern.txt");
        final Bitmask bitmask2 = Tools.makeOnOffPatternBitmask(10, 10);
        final Bitmask expected = Tools.createBitmaskFromResource("/draw_at_0_0.txt");
        BitmaskModifier.draw(bitmask1, bitmask2, 0, 0);
        assertEquals(expected, bitmask1);
    }

    @Test
    void drawLargeBitmaskOnTop() {
        final Bitmask a = BitmaskFactory.createBitmaskFromAsciiArt("o.\n..", 'o');
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("oooo\no.oo\no..o\noooo", 'o');
        BitmaskModifier.draw(a, b, -1, -1);
        assertEquals("oo\n..\n", a.toString());
    }

    @Test
    void eraseLargeBitmaskOnTop() {
        final Bitmask a = BitmaskFactory.createBitmaskFromAsciiArt("oo\no.", 'o');
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("oooo\no.oo\no..o\noooo", 'o');
        BitmaskModifier.erase(a, b, -1, -1);
        assertEquals("o.\no.\n", a.toString());
    }

    @Test
    void drawPastTheRightEdge() {
        final Bitmask a = new Bitmask(66, 1);
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("ooo", 'o');
        BitmaskModifier.draw(a, b, 64, 0);
        assertEquals(2, a.countBits());
    }

    @Test
    void eraseAcrossStripes() {
        final Bitmask a = new Bitmask(66, 1);
        a.fill();
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("oo", 'o');
        BitmaskModifier.erase(a, b, 63, 0);
        assertEquals("o".repeat(63) + "..o\n", a.toString());
    }

    @Test
    void eraseClearsOnlyBitsThatAreSetInB() {
        final Bitmask a = BitmaskFactory.createBitmaskFromAsciiArt("oo..", 'o');
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("o.o.", 'o');
        BitmaskModifier.erase(a, b, 0, 0);
        assertEquals(".o..\n", a.toString());
    }

    @Test
    void eraseWithOffset() {
        final Bitmask a = BitmaskFactory.createBitmaskFromAsciiArt("ooo\no.o\nooo", 'o');
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("oo\noo", 'o');
        BitmaskModifier.erase(a, b, 1, 1);
        assertEquals("ooo\no..\no..\n", a.toString());
        BitmaskModifier.erase(a, b, -1, -1);
        assertEquals(".oo\no..\no..\n", a.toString());
    }

    @Test
    void convolveDrawsIntoOutput() {
        final Bitmask a = BitmaskFactory.createBitmaskFromAsciiArt("o..\n..o", 'o');
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("oo\n.o", 'o');
        final Bitmask o = new Bitmask(4, 3);
        BitmaskModifier.convolve(a, b, o, 0, 0);
        assertEquals("o...\nooo.\n..oo\n", o.toString());
        assertEquals("o..\n..o\n", a.toString());
        assertEquals("oo\n.o\n", b.toString());
    }

    @Test
    void convolveWithOffset() {
        final Bitmask a = BitmaskFactory.createBitmaskFromAsciiArt("o..\n..o", 'o');
        final Bitmask b = BitmaskFactory.createBitmaskFromAsciiArt("oo\n.o", 'o');
        final Bitmask o1 = new Bitmask(5, 5);
        BitmaskModifier.convolve(a, b, o1, 1, 2);
        assertEquals(".....\n.....\n.o...\n.ooo.\n...oo\n", o1.toString());
        final Bitmask o2 = new Bitmask(3, 2);
        BitmaskModifier.convolve(a, b, o2, -1, -1);
        assertEquals("oo.\n.oo\n", o2.toString());
    }
}
