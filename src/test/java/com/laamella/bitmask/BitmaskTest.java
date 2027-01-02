package com.laamella.bitmask;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import static com.laamella.bitmask.Tools.*;
import static org.junit.jupiter.api.Assertions.*;

public class BitmaskTest {
    private final Bitmask tenByTenBitmask = new Bitmask(10, 10);

    @Test
    void testDataSize1() {
        assertEquals(10, getBits(tenByTenBitmask).length);
    }

    @Test
    void testDataSize2() {
        assertEquals(3, getBits(new Bitmask(64, 3)).length);
    }

    @Test
    void testDataSize3() {
        assertEquals(6, getBits(new Bitmask(65, 3)).length);
    }

    @Test
    void testDataSize4() {
        assertEquals(6, getBits(new Bitmask(128, 3)).length);
    }

    @Test
    void testEmptyAfterConstruction() {
        assertEquals(0, tenByTenBitmask.countBits());
    }

    @Test
    void sizesBelow1AreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Bitmask(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Bitmask(3, 0));
        assertThrows(IllegalArgumentException.class, () -> new Bitmask(-5, 3));
        assertThrows(IllegalArgumentException.class, () -> new Bitmask(-200, 3));
        assertThrows(IllegalArgumentException.class, () -> new Bitmask(-200, -3));
    }

    @Test
    void coordinatesOutsideTheMaskAreRejected() {
        assertCoordinatesAreRejected(new Bitmask(10, 1), 12, 0);
        assertCoordinatesAreRejected(new Bitmask(10, 1), 10, 0);
        assertCoordinatesAreRejected(new Bitmask(64, 1), -1, 0);
        assertCoordinatesAreRejected(new Bitmask(100, 3), 0, 3);
        assertCoordinatesAreRejected(new Bitmask(100, 3), 64, -1);
        assertCoordinatesAreRejected(new Bitmask(10, 1), 0, 1);
    }

    private static void assertCoordinatesAreRejected(final Bitmask bitmask, final int x, final int y) {
        assertThrows(IndexOutOfBoundsException.class, () -> bitmask.getBit(x, y));
        assertThrows(IndexOutOfBoundsException.class, () -> bitmask.setBit(x, y));
        assertThrows(IndexOutOfBoundsException.class, () -> bitmask.clearBit(x, y));
        assertEquals(0, bitmask.countBits());
    }

    @Test
    void testGetSetBit1() {
        assertFalse(tenByTenBitmask.getBit(3, 6));
        tenByTenBitmask.setBit(3, 6);
        assertTrue(tenByTenBitmask.getBit(3, 6));
    }

    @Test
    void testGetSetBit2() {
        final Bitmask bitMask = new Bitmask(64, 2);
        assertFalse(bitMask.getBit(63, 0));
        bitMask.setBit(63, 0);
        assertTrue(bitMask.getBit(63, 0));
    }

    @Test
    void testGetSetBit3() {
        assertFalse(tenByTenBitmask.getBit(0, 1));
        tenByTenBitmask.setBit(0, 1);
        assertTrue(tenByTenBitmask.getBit(0, 1));
    }

    @Test
    void testSetClearBit1() {
        tenByTenBitmask.setBit(2, 1);
        assertTrue(tenByTenBitmask.getBit(2, 1));
        tenByTenBitmask.clearBit(2, 1);
        assertFalse(tenByTenBitmask.getBit(2, 1));
    }

    @Test
    void hashCodeOfEqualMasksIsEqual() {
        final Bitmask a = new Bitmask(70, 2);
        final Bitmask b = new Bitmask(70, 2);
        a.setBit(69, 1);
        b.setBit(69, 1);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hashCodeDependsOnBits() {
        final Bitmask a = new Bitmask(70, 2);
        final Bitmask b = new Bitmask(70, 2);
        a.setBit(69, 1);
        b.setBit(68, 1);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void hashCodeDependsOnSize() {
        assertNotEquals(new Bitmask(2, 15).hashCode(), new Bitmask(4, 15).hashCode());
        assertNotEquals(new Bitmask(2, 15).hashCode(), new Bitmask(15, 2).hashCode());
    }

    @Test
    void testFill() {
        final Bitmask bitMask = new Bitmask(200, 3);
        bitMask.fill();
        assertEquals(600, bitMask.countBits());
    }

    @Test
    void testInvert1() {
        final Bitmask bitMask = new Bitmask(200, 3);
        bitMask.invert();
        assertEquals(600, bitMask.countBits());
        bitMask.invert();
        assertEquals(0, bitMask.countBits());
    }

    @Test
    void testInvert2() {
        final Bitmask bitMask = new Bitmask(200, 3);
        bitMask.setBit(0, 2);
        bitMask.setBit(199, 0);
        bitMask.invert();
        assertEquals(598, bitMask.countBits());
        bitMask.invert();
        assertEquals(2, bitMask.countBits());
    }

    @Test
    void fillAndInvertWhenWidthIsExactlyOneStripe() {
        final Bitmask bitmask = new Bitmask(64, 2);
        bitmask.fill();
        assertEquals(128, bitmask.countBits());
        bitmask.invert();
        assertEquals(0, bitmask.countBits());
        bitmask.invert();
        assertEquals(128, bitmask.countBits());
    }

    @Test
    void clearClearsAllBits() {
        final Bitmask bitmask = new Bitmask(200, 3);
        bitmask.fill();
        bitmask.clear();
        assertEquals(0, bitmask.countBits());
    }

    @Test
    void clearBitInSecondStripe() {
        final Bitmask bitmask = new Bitmask(130, 2);
        bitmask.setBit(70, 1);
        bitmask.clearBit(70, 1);
        assertEquals(0, bitmask.countBits());
    }

    @Test
    void masksWithDifferentBitsAreNotEqual() {
        assertEquals(bitmaskWithBits(70, 2, 69, 1), bitmaskWithBits(70, 2, 69, 1));
        assertNotEquals(bitmaskWithBits(70, 2, 69, 1), bitmaskWithBits(70, 2, 68, 1));
        assertNotEquals(bitmaskWithBits(70, 2, 0, 0), bitmaskWithBits(70, 2));
    }

    @Test
    void masksWithDifferentSizesAreNotEqual() {
        assertNotEquals(new Bitmask(2, 3), new Bitmask(3, 2));
        assertNotEquals(new Bitmask(2, 3), new Bitmask(3, 3));
        assertNotEquals(new Bitmask(2, 3), new Bitmask(2, 2));
    }

    @Test
    void serializedMaskIsEqualAfterReading() throws IOException, ClassNotFoundException {
        final Bitmask bitmask = bitmaskWithBits(70, 2, 0, 0, 69, 1);
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(bitmask);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            assertEquals(bitmask, in.readObject());
        }
    }

    @Test
    void testOverlap1() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        bitMask1.setBit(0, 0);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        bitMask2.setBit(0, 0);
        assertTrue(bitMask1.overlaps(bitMask2, 0, 0));
    }

    @Test
    void testOverlap2() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        bitMask1.setBit(0, 0);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        bitMask2.setBit(0, 0);
        assertFalse(bitMask1.overlaps(bitMask2, 1, 0));
    }

    @Test
    void testOverlap3() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        bitMask1.setBit(0, 0);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        bitMask2.setBit(0, 0);
        assertFalse(bitMask1.overlaps(bitMask2, -1, 0));
    }

    @Test
    void testOverlap4() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        bitMask1.setBit(0, 0);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        bitMask2.setBit(0, 0);
        assertFalse(bitMask1.overlaps(bitMask2, 0, 1));
    }

    @Test
    void testOverlap5() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        bitMask1.setBit(0, 0);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        bitMask2.setBit(0, 0);
        assertFalse(bitMask1.overlaps(bitMask2, 0, -1));
    }

    @Test
    void testOverlap6() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        bitMask1.setBit(0, 0);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        assertFalse(bitMask1.overlaps(bitMask2, 0, 0));
    }

    @Test
    void testOverlap7() {
        final Bitmask bitMask1 = new Bitmask(1, 1);
        final Bitmask bitMask2 = new Bitmask(1, 1);
        bitMask2.setBit(0, 0);
        assertFalse(bitMask1.overlaps(bitMask2, 0, 0));
    }

    @Test
    void testOverlap8() {
        final Bitmask bitMask1 = new Bitmask(2, 2);
        final Bitmask bitMask2 = new Bitmask(10, 10);
        bitMask1.fill();
        bitMask2.fill();
        bitMask2.clearBit(2, 2);
        bitMask2.clearBit(2, 3);
        bitMask2.clearBit(3, 2);
        bitMask2.clearBit(3, 3);
        assertFalse(bitMask1.overlaps(bitMask2, -2, -2));
    }

    @Test
    void testOverlap9() {
        final Bitmask bitMask1 = new Bitmask(2, 2);
        final Bitmask bitMask2 = new Bitmask(10, 10);
        bitMask1.fill();
        bitMask2.fill();
        bitMask2.clearBit(2, 2);
        bitMask2.clearBit(2, 3);
        bitMask2.clearBit(3, 2);
        bitMask2.clearBit(3, 3);
        assertTrue(bitMask1.overlaps(bitMask2, -3, -2));
    }

    @Test
    void testOverlap10() {
        final Bitmask bitMask1 = new Bitmask(2, 2);
        final Bitmask bitMask2 = new Bitmask(10, 10);
        bitMask1.fill();
        bitMask2.fill();
        bitMask2.clearBit(2, 2);
        bitMask2.clearBit(2, 3);
        bitMask2.clearBit(3, 2);
        bitMask2.clearBit(3, 3);
        assertFalse(bitMask2.overlaps(bitMask1, -2, -2));
    }

    @Test
    void testOverlap11() {
        final Bitmask bitMask1 = makeOnOffPatternBitmask(1000, 10);
        final Bitmask bitMask2 = makeOnOffPatternBitmask(1000, 10);
        bitMask2.invert();
        assertFalse(bitMask2.overlaps(bitMask1, 0, 0));
    }

    @Test
    void testOverlap12() {
        final Bitmask bitMask1 = makeOnOffPatternBitmask(1000, 10);
        final Bitmask bitMask2 = makeOnOffPatternBitmask(1000, 10);
        bitMask2.invert();
        assertFalse(bitMask2.overlaps(bitMask1, 1, 1));
    }

    @Test
    void testOverlap13() {
        final Bitmask bitMask1 = makeOnOffPatternBitmask(1000, 10);
        final Bitmask bitMask2 = makeOnOffPatternBitmask(1000, 10);
        bitMask2.invert();
        assertFalse(bitMask2.overlaps(bitMask1, 1, -1));
    }

    @Test
    void testOverlap14() {
        final Bitmask bitMask1 = makeOnOffPatternBitmask(1000, 10);
        final Bitmask bitMask2 = makeOnOffPatternBitmask(1000, 10);
        bitMask2.invert();
        assertTrue(bitMask2.overlaps(bitMask1, 1, 0));
    }

    @Test
    void overlapsWhenStripesDoNotLineUpAndBReachesLastStripe() {
        assertTrue(singleBitsOverlap(130, 5, 1, 130, 2, 1, 3, 0));
        assertTrue(singleBitsOverlap(130, 66, 1, 130, 63, 1, 3, 0));
        assertTrue(singleBitsOverlap(130, 129, 1, 130, 126, 1, 3, 0));
        assertFalse(singleBitsOverlap(130, 66, 1, 130, 62, 1, 3, 0));
    }

    @Test
    void overlapsWhenStripesDoNotLineUpAndBEndsBeforeLastStripe() {
        assertTrue(singleBitsOverlap(200, 60, 1, 10, 0, 1, 60, 0));
        assertTrue(singleBitsOverlap(200, 69, 1, 10, 9, 1, 60, 0));
        assertFalse(singleBitsOverlap(200, 69, 1, 10, 8, 1, 60, 0));
        assertTrue(singleBitsOverlap(200, 125, 1, 70, 65, 1, 60, 0));
    }

    @Test
    void overlapsWhenStripesLineUp() {
        assertTrue(singleBitsOverlap(130, 129, 1, 70, 65, 1, 64, 0));
        assertFalse(singleBitsOverlap(130, 129, 1, 70, 64, 1, 64, 0));
        assertTrue(singleBitsOverlap(130, 70, 0, 10, 6, 1, 64, -1));
    }

    private static boolean singleBitsOverlap(final int aWidth, final int ax, final int ay,
                                             final int bWidth, final int bx, final int by,
                                             final int xOffset, final int yOffset) {
        return bitmaskWithBits(aWidth, 2, ax, ay).overlaps(bitmaskWithBits(bWidth, 2, bx, by), xOffset, yOffset);
    }

    @Test
    void overlapsBoundingRectangleOfAtTheEdges() {
        final Bitmask a = new Bitmask(10, 10);
        final Bitmask b = new Bitmask(4, 4);
        assertFalse(a.overlapsBoundingRectangleOf(b, 10, 0));
        assertTrue(a.overlapsBoundingRectangleOf(b, 9, 0));
        assertFalse(a.overlapsBoundingRectangleOf(b, -4, 0));
        assertTrue(a.overlapsBoundingRectangleOf(b, -3, 0));
        assertFalse(a.overlapsBoundingRectangleOf(b, 0, 10));
        assertTrue(a.overlapsBoundingRectangleOf(b, 0, 9));
        assertFalse(a.overlapsBoundingRectangleOf(b, 0, -4));
        assertTrue(a.overlapsBoundingRectangleOf(b, 0, -3));
    }

    @Test
    void overlapPosAndOverlapAreaWhenBIsTwoStripesWideAndEndsBeforeLastStripe() {
        assertEquals(new Point(125, 1),
                bitmaskWithBits(200, 2, 125, 1).overlapPos(bitmaskWithBits(70, 2, 65, 1), 60, 0));
        assertEquals(2, bitmaskWithBits(200, 2, 125, 1, 60, 0)
                .overlapArea(bitmaskWithBits(70, 2, 65, 1, 0, 0), 60, 0));
    }

    @Test
    void overlapAreaOfFilledMasks() {
        final Bitmask a = new Bitmask(70, 2);
        a.fill();
        final Bitmask b = new Bitmask(70, 2);
        b.fill();
        assertEquals(140, a.overlapArea(b, 0, 0));
        assertEquals(14, a.overlapArea(b, 63, 0));
        assertEquals(12, a.overlapArea(b, 64, 0));
        assertEquals(5, a.overlapArea(b, 65, 1));
        assertEquals(12, a.overlapArea(b, -64, 0));
        assertEquals(0, a.overlapArea(b, 70, 0));
        assertEquals(0, a.overlapArea(b, 0, -2));
    }

    @Test
    void overlapAreaWhenStripesDoNotLineUpAndBReachesLastStripe() {
        final Bitmask a = new Bitmask(130, 2);
        final Bitmask b = new Bitmask(130, 2);
        // These match at xoffset 3
        a.setBit(3, 0);
        b.setBit(0, 0);
        a.setBit(66, 1);
        b.setBit(63, 1);
        a.setBit(67, 0);
        b.setBit(64, 0);
        a.setBit(129, 1);
        b.setBit(126, 1);
        // These do not
        a.setBit(63, 0);
        b.setBit(62, 0);
        assertEquals(4, a.overlapArea(b, 3, 0));
    }

    @Test
    void overlapAreaWhenStripesDoNotLineUpAndBEndsBeforeLastStripe() {
        final Bitmask a = new Bitmask(200, 1);
        a.setBit(60, 0);
        a.setBit(61, 0);
        a.setBit(69, 0);
        final Bitmask b = new Bitmask(10, 1);
        b.setBit(0, 0);
        b.setBit(2, 0);
        b.setBit(9, 0);
        assertEquals(2, a.overlapArea(b, 60, 0));
    }

    @Test
    void overlapAreaWhenStripesLineUp() {
        final Bitmask a = new Bitmask(130, 1);
        a.setBit(64, 0);
        a.setBit(65, 0);
        a.setBit(129, 0);
        final Bitmask b = new Bitmask(70, 1);
        b.setBit(0, 0);
        b.setBit(2, 0);
        b.setBit(65, 0);
        assertEquals(2, a.overlapArea(b, 64, 0));
    }

    @Test
    void overlapAreaWithNegativeOffsets() {
        final Bitmask a = new Bitmask(70, 3);
        a.setBit(0, 0);
        a.setBit(1, 1);
        final Bitmask b = new Bitmask(70, 3);
        b.setBit(65, 1);
        b.setBit(66, 2);
        assertEquals(2, a.overlapArea(b, -65, -1));
        assertEquals(0, a.overlapArea(b, -65, 0));
    }

    @Test
    void overlapAreaWithOnlyYOffsetNegative() {
        final Bitmask a = new Bitmask(3, 3);
        a.setBit(1, 0);
        final Bitmask b = new Bitmask(3, 3);
        b.setBit(0, 1);
        assertEquals(1, a.overlapArea(b, 1, -1));
    }

    @Test
    void overlapPosWhenStripesDoNotLineUpAndBReachesLastStripe() {
        // At xoffset 3: in the first stripe of a, across a stripe boundary, and in the last stripe of a
        assertEquals(new Point(5, 1), overlapPosOfSingleBits(130, 130, 5, 1, 2, 1, 3, 0));
        assertEquals(new Point(66, 1), overlapPosOfSingleBits(130, 130, 66, 1, 63, 1, 3, 0));
        assertEquals(new Point(129, 1), overlapPosOfSingleBits(130, 130, 129, 1, 126, 1, 3, 0));
        assertEquals(new Point(131, 1), overlapPosOfSingleBits(140, 130, 131, 1, 128, 1, 3, 0));
        assertNull(overlapPosOfSingleBits(130, 130, 66, 1, 62, 1, 3, 0));
        assertNull(overlapPosOfSingleBits(130, 130, 70, 1, 63, 1, 3, 0));
    }

    @Test
    void overlapPosWhenStripesDoNotLineUpAndBEndsBeforeLastStripe() {
        assertEquals(new Point(60, 1), overlapPosOfSingleBits(200, 10, 60, 1, 0, 1, 60, 0));
        assertEquals(new Point(69, 1), overlapPosOfSingleBits(200, 10, 69, 1, 9, 1, 60, 0));
        assertNull(overlapPosOfSingleBits(200, 10, 69, 1, 8, 1, 60, 0));
    }

    @Test
    void overlapPosWhenStripesLineUp() {
        assertEquals(new Point(66, 1), overlapPosOfSingleBits(130, 70, 66, 1, 2, 1, 64, 0));
        assertEquals(new Point(129, 1), overlapPosOfSingleBits(130, 70, 129, 1, 65, 1, 64, 0));
        assertNull(overlapPosOfSingleBits(130, 70, 129, 1, 64, 1, 64, 0));
    }

    @Test
    void overlapPosWithYOffset() {
        assertEquals(new Point(1, 2), overlapPosOfSingleBits(3, 3, 1, 2, 0, 1, 1, 1));
        assertEquals(new Point(1, 1), overlapPosOfSingleBits(3, 3, 1, 1, 0, 2, 1, -1));
    }

    @Test
    void overlapPosWithNegativeXOffset() {
        assertEquals(new Point(2, 1), overlapPosOfSingleBits(70, 70, 2, 1, 67, 2, -65, -1));
        assertEquals(new Point(2, 2), overlapPosOfSingleBits(70, 70, 2, 2, 67, 1, -65, 1));
        assertNull(overlapPosOfSingleBits(70, 70, 2, 1, 67, 2, -65, 0));
    }

    @Test
    void overlapPosWhenMasksDoNotTouch() {
        assertNull(overlapPosOfSingleBits(3, 3, 2, 2, 0, 0, 3, 0));
        assertNull(overlapPosOfSingleBits(3, 3, 2, 2, 0, 0, 64, 0));
        assertNull(overlapPosOfSingleBits(3, 3, 0, 0, 2, 2, -3, 0));
        assertNull(overlapPosOfSingleBits(3, 3, 2, 2, 0, 0, 0, 3));
        assertNull(overlapPosOfSingleBits(3, 3, 0, 0, 2, 2, 0, -3));
    }

    /**
     * Calls overlapPos on two masks of height 3 that have one bit set each.
     */
    private static Point overlapPosOfSingleBits(final int aWidth, final int bWidth, final int ax, final int ay,
                                                final int bx, final int by, final int xoffset, final int yoffset) {
        final Bitmask a = new Bitmask(aWidth, 3);
        a.setBit(ax, ay);
        final Bitmask b = new Bitmask(bWidth, 3);
        b.setBit(bx, by);
        return a.overlapPos(b, xoffset, yoffset);
    }

    @Test
    void overlapMaskWhenStripesDoNotLineUpAndBReachesLastStripe() {
        final Bitmask a = bitmaskWithBits(140, 2, 5, 0, 66, 1, 67, 1, 70, 0, 129, 0, 131, 0);
        final Bitmask b = bitmaskWithBits(130, 3, 2, 0, 63, 0, 63, 1, 64, 1, 126, 0, 128, 0);
        assertEquals(bitmaskWithBits(140, 2, 5, 0, 66, 1, 67, 1, 129, 0, 131, 0), a.overlapMask(b, 3, 0));
    }

    @Test
    void overlapMaskWhenStripesDoNotLineUpAndBEndsBeforeLastStripe() {
        final Bitmask a = bitmaskWithBits(200, 2, 60, 0, 61, 0, 64, 0, 70, 1, 124, 0, 129, 0);
        final Bitmask b = bitmaskWithBits(70, 3, 0, 0, 2, 0, 4, 0, 63, 1, 64, 0, 69, 0);
        assertEquals(bitmaskWithBits(200, 2, 60, 0, 64, 0, 124, 0, 129, 0), a.overlapMask(b, 60, 0));
        final Bitmask a2 = bitmaskWithBits(200, 2, 123, 1, 127, 1);
        assertEquals(bitmaskWithBits(200, 2, 123, 1), a2.overlapMask(b, 60, 0));
    }

    @Test
    void overlapMaskWhenStripesLineUp() {
        final Bitmask a = bitmaskWithBits(130, 2, 64, 0, 65, 0, 129, 1);
        final Bitmask b = bitmaskWithBits(70, 3, 0, 0, 2, 0, 65, 1);
        assertEquals(bitmaskWithBits(130, 2, 64, 0, 129, 1), a.overlapMask(b, 64, 0));
    }

    @Test
    void overlapMaskWithNegativeXOffsetWhenStripesDoNotLineUpAndAReachesLastStripe() {
        final Bitmask a = bitmaskWithBits(140, 2, 2, 0, 61, 0, 61, 1, 64, 0, 126, 0, 132, 0);
        final Bitmask b = bitmaskWithBits(140, 3, 5, 0, 63, 1, 64, 0, 67, 0, 129, 0, 135, 0);
        assertEquals(bitmaskWithBits(140, 2, 2, 0, 61, 0, 64, 0, 126, 0, 132, 0), a.overlapMask(b, -3, 0));
        final Bitmask a2 = bitmaskWithBits(192, 2, 188, 1, 189, 1);
        final Bitmask b2 = bitmaskWithBits(192, 3, 191, 1);
        assertEquals(bitmaskWithBits(192, 2, 188, 1), a2.overlapMask(b2, -3, 0));
    }

    @Test
    void overlapMaskWithNegativeXOffsetWhenStripesDoNotLineUpAndAEndsBeforeLastStripe() {
        final Bitmask a = bitmaskWithBits(70, 2, 0, 0, 4, 0, 5, 1, 64, 0, 69, 0);
        final Bitmask b = bitmaskWithBits(200, 3, 60, 0, 63, 1, 64, 0, 124, 0, 129, 0);
        assertEquals(bitmaskWithBits(70, 2, 0, 0, 4, 0, 64, 0, 69, 0), a.overlapMask(b, -60, 0));
    }

    @Test
    void overlapMaskWithNegativeXOffsetWhenStripesLineUp() {
        final Bitmask a = bitmaskWithBits(70, 2, 0, 0, 1, 0, 65, 1);
        final Bitmask b = bitmaskWithBits(130, 3, 64, 0, 66, 0, 129, 1);
        assertEquals(bitmaskWithBits(70, 2, 0, 0, 65, 1), a.overlapMask(b, -64, 0));
    }

    @Test
    void overlapMaskWithYOffset() {
        final Bitmask a = bitmaskWithBits(3, 3, 0, 1, 2, 1);
        final Bitmask b = bitmaskWithBits(3, 3, 1, 0, 1, 2);
        assertEquals(bitmaskWithBits(3, 3, 2, 1), a.overlapMask(b, 1, 1));
        assertEquals(bitmaskWithBits(3, 3, 2, 1), a.overlapMask(b, 1, -1));
        assertEquals(bitmaskWithBits(3, 3, 0, 1), a.overlapMask(b, -1, 1));
        assertEquals(bitmaskWithBits(3, 3, 0, 1), a.overlapMask(b, -1, -1));
    }

    @Test
    void overlapMaskIsEmptyWhenMasksDoNotTouch() {
        final Bitmask a = new Bitmask(3, 3);
        a.fill();
        final Bitmask empty = new Bitmask(3, 3);
        assertEquals(empty, a.overlapMask(a, 3, 0));
        assertEquals(empty, a.overlapMask(a, 64, 0));
        assertEquals(empty, a.overlapMask(a, -64, 0));
        assertEquals(empty, a.overlapMask(a, 0, 3));
        assertEquals(empty, a.overlapMask(a, 0, -3));
    }

    /**
     * Makes a mask with bits set at the given x, y pairs.
     */
    private static Bitmask bitmaskWithBits(final int width, final int height, final int... xys) {
        final Bitmask bitmask = new Bitmask(width, height);
        for (int i = 0; i < xys.length; i += 2) {
            bitmask.setBit(xys[i], xys[i + 1]);
        }
        return bitmask;
    }
}
