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

    @Test
    void drawAndEraseWhenStripesDoNotLineUpAndBReachesLastStripe() {
        assertDrawsAndErasesBit(130, 130, 2, 0, 3, 0);
        assertDrawsAndErasesBit(130, 130, 63, 0, 3, 0);
        assertDrawsAndErasesBit(130, 130, 64, 1, 3, 0);
        assertDrawsAndErasesBit(130, 130, 126, 1, 3, 0);
        assertDrawsAndErasesBit(300, 300, 190, 1, 3, 0);
    }

    @Test
    void drawAndEraseWhenStripesDoNotLineUpAndBEndsBeforeLastStripe() {
        assertDrawsAndErasesBit(200, 70, 0, 0, 60, 0);
        assertDrawsAndErasesBit(200, 70, 9, 1, 60, 0);
        assertDrawsAndErasesBit(200, 70, 63, 1, 60, 0);
        assertDrawsAndErasesBit(200, 70, 64, 1, 60, 0);
        assertDrawsAndErasesBit(200, 70, 69, 1, 60, 0);
    }

    @Test
    void drawAndEraseWhenStripesLineUp() {
        assertDrawsAndErasesBit(200, 130, 0, 0, 64, 0);
        assertDrawsAndErasesBit(200, 130, 65, 1, 64, 0);
        assertDrawsAndErasesBit(200, 130, 129, 1, 64, 0);
        assertDrawsAndErasesBit(200, 10, 5, 1, 64, 0);
        assertDrawsAndErasesBit(66, 200, 65, 1, 0, 0);
    }

    @Test
    void drawAndEraseWithNegativeXOffsetWhenStripesDoNotLineUpAndAReachesLastStripe() {
        assertDrawsAndErasesBit(130, 130, 5, 0, -3, 0);
        assertDrawsAndErasesBit(130, 130, 63, 1, -3, 0);
        assertDrawsAndErasesBit(130, 130, 66, 0, -3, 0);
        assertDrawsAndErasesBit(130, 130, 67, 1, -3, 0);
        assertDrawsAndErasesBit(130, 130, 129, 1, -3, 0);
        assertDrawsAndErasesBit(192, 192, 191, 1, -3, 0);
    }

    @Test
    void drawAndEraseWithNegativeXOffsetWhenStripesDoNotLineUpAndAEndsBeforeLastStripe() {
        assertDrawsAndErasesBit(70, 200, 60, 0, -60, 0);
        assertDrawsAndErasesBit(70, 200, 63, 1, -60, 0);
        assertDrawsAndErasesBit(70, 200, 69, 1, -60, 0);
        assertDrawsAndErasesBit(70, 200, 124, 1, -60, 0);
        assertDrawsAndErasesBit(70, 200, 129, 1, -60, 0);
    }

    @Test
    void drawAndEraseWithNegativeXOffsetWhenStripesLineUp() {
        assertDrawsAndErasesBit(130, 200, 64, 0, -64, 0);
        assertDrawsAndErasesBit(130, 200, 129, 1, -64, 0);
        assertDrawsAndErasesBit(130, 200, 193, 1, -64, 0);
        assertDrawsAndErasesBit(10, 200, 69, 1, -64, 0);
        assertDrawsAndErasesBit(200, 130, 70, 1, -64, 0);
    }

    @Test
    void drawAndEraseWithYOffset() {
        for (final int xOffset : new int[]{3, 64}) {
            assertDrawsAndErasesBit(200, 100, 5, 0, xOffset, 1);
            assertDrawsAndErasesBit(200, 100, 5, 1, xOffset, -1);
        }
        for (final int xOffset : new int[]{-3, -64}) {
            assertDrawsAndErasesBit(100, 200, 70, 0, xOffset, 1);
            assertDrawsAndErasesBit(100, 200, 70, 1, xOffset, -1);
        }
    }

    /**
     * Masks are 2 high. Draws b, which has only the bit at (bx, by), on an
     * empty mask, and erases it from a full one.
     */
    private static void assertDrawsAndErasesBit(final int aWidth, final int bWidth, final int bx, final int by,
                                                final int xOffset, final int yOffset) {
        final Bitmask b = new Bitmask(bWidth, 2);
        b.setBit(bx, by);
        final Bitmask expected = new Bitmask(aWidth, 2);
        expected.setBit(bx + xOffset, by + yOffset);

        final Bitmask drawn = new Bitmask(aWidth, 2);
        BitmaskModifier.draw(drawn, b, xOffset, yOffset);
        assertEquals(expected, drawn);

        final Bitmask erased = new Bitmask(aWidth, 2);
        erased.fill();
        BitmaskModifier.erase(erased, b, xOffset, yOffset);
        expected.invert();
        assertEquals(expected, erased);
    }

    @Test
    void drawAndEraseOnlyTheRowsOfB() {
        final Bitmask b = new Bitmask(70, 2);
        b.fill();
        for (final int xOffset : new int[]{3, 0, -3}) {
            final int columns = 70 - Math.abs(xOffset);
            final Bitmask a = new Bitmask(70, 4);
            BitmaskModifier.draw(a, b, xOffset, 1);
            assertEquals(2 * columns, a.countBits());
            a.fill();
            BitmaskModifier.erase(a, b, xOffset, 1);
            assertEquals(280 - 2 * columns, a.countBits());
        }
    }

    @Test
    void drawAndEraseWhenBSticksOutAboveAndBelow() {
        final Bitmask b = new Bitmask(70, 4);
        b.fill();
        for (final int xOffset : new int[]{3, 64}) {
            assertDrawnAndErasedBits(70, b, xOffset, 1);
            assertDrawnAndErasedBits(140, b, xOffset, -1);
            assertDrawnAndErasedBits(70, b, xOffset, -3);
        }
    }

    private static void assertDrawnAndErasedBits(final int expected, final Bitmask b, final int xOffset, final int yOffset) {
        final Bitmask a = new Bitmask(200, 2);
        BitmaskModifier.draw(a, b, xOffset, yOffset);
        assertEquals(expected, a.countBits());
        a.fill();
        BitmaskModifier.erase(a, b, xOffset, yOffset);
        assertEquals(400 - expected, a.countBits());
    }

    @Test
    void drawDoesNotSetBitsOutsideTheMask() {
        final Bitmask b = new Bitmask(200, 2);
        b.fill();
        for (final int xOffset : new int[]{3, 0, -3, -64}) {
            final Bitmask a = new Bitmask(66, 2);
            BitmaskModifier.draw(a, b, xOffset, 0);
            assertEquals(2 * (66 - Math.max(xOffset, 0)), a.countBits());
        }
        final Bitmask a = new Bitmask(66, 3);
        BitmaskModifier.draw(a, b, 65, 1);
        BitmaskModifier.draw(a, b, 65, -1);
        assertEquals(3, a.countBits());
    }
}
