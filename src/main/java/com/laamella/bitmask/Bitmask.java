/*
 * Bitmask 1.7 - A pixel-perfect collision detection library.
 * 
 * Copyright (C) 2002-2005 Ulf Ekstrom
 * 
 * This library is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Library General Public License as published by
 * the Free Software Foundation; either version 2 of the License, or (at
 * your option) any later version.
 * 
 * This library is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Library
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU Library General Public License
 * along with this library; if not, write to the Free Foundation, Inc., 59
 * Temple Place, Suite 330, Boston, MA 02111-1307 USA
 */
package com.laamella.bitmask;

import org.jspecify.annotations.Nullable;

import java.awt.Point;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Objects;

/**
 * A Bitmask is a simple array of bits, which can be used for highly efficient
 * 2d collision detection. Set unoccupied areas to zero and occupied areas to
 * one and use the overlap*() functions to check for collisions.
 * <p>
 * For various ways to create bitmasks, see {@link BitmaskFactory}.
 */
public final class Bitmask implements Serializable {
    private static final long BITMASK_W_LEN = Long.SIZE;
    private static final long BITMASK_W_MASK = BITMASK_W_LEN - 1;
    private static final long[] BITMASK_N = {0x1L, 0x2L, 0x4L, 0x8L, 0x10L, 0x20L, 0x40L, 0x80L, 0x100L, 0x200L,
            0x400L, 0x800L, 0x1000L, 0x2000L, 0x4000L, 0x8000L, 0x10000L, 0x20000L, 0x40000L, 0x80000L, 0x100000L,
            0x200000L, 0x400000L, 0x800000L, 0x1000000L, 0x2000000L, 0x4000000L, 0x8000000L, 0x10000000L, 0x20000000L,
            0x40000000L, 0x80000000L, 0x100000000L, 0x200000000L, 0x400000000L, 0x800000000L, 0x1000000000L,
            0x2000000000L, 0x4000000000L, 0x8000000000L, 0x10000000000L, 0x20000000000L, 0x40000000000L,
            0x80000000000L, 0x100000000000L, 0x200000000000L, 0x400000000000L, 0x800000000000L, 0x1000000000000L,
            0x2000000000000L, 0x4000000000000L, 0x8000000000000L, 0x10000000000000L, 0x20000000000000L,
            0x40000000000000L, 0x80000000000000L, 0x100000000000000L, 0x200000000000000L, 0x400000000000000L,
            0x800000000000000L, 0x1000000000000000L, 0x2000000000000000L, 0x4000000000000000L, 0x8000000000000000L};
    private static final long ALL_BITS_SET = ~0L;

    private final int w, h;
    // Storage is column by column. BitmaskModifier uses it too.
    final long[] bits;

    /**
     * Creates a Bitmask of width w and height h, where w and h must both be
     * greater than 0. The mask is automatically cleared when created.
     *
     * @throws IllegalArgumentException
     *             when w or h is less than 1.
     */
    public Bitmask(final int w, final int h) {
        if (w < 1 || h < 1) {
            throw new IllegalArgumentException("Width and height must be greater than 0, but the size is " + w + "x" + h);
        }
        this.w = w;
        this.h = h;
        bits = new long[(int) (h * ((w - 1) / BITMASK_W_LEN + 1))];
        clear();
    }

    public int getWidth() {
        return w;
    }

    public int getHeight() {
        return h;
    }

    /** Clears all bits in the mask */
    public void clear() {
        Arrays.fill(bits, 0);
    }

    /** Sets all bits in the mask */
    public void fill() {
        final long len = sizeInLongs(w - 1, h);
        final long shift = BITMASK_W_LEN - (w % BITMASK_W_LEN);
        final long cmask = ALL_BITS_SET >>> shift;

        for (int pixel = 0; pixel < len; pixel++) {
            bits[pixel] = ALL_BITS_SET;
        }
        for (int pixel = (int) len; pixel < len + h; pixel++) {
            bits[pixel] = cmask;
        }
    }

    private long sizeInLongs(final int w, final int h) {
        return h * (w / BITMASK_W_LEN);
    }

    /** Flips all bits in the mask */
    public void invert() {
        final long len = sizeInLongs(w - 1, h);
        final long shift = BITMASK_W_LEN - (w % BITMASK_W_LEN);
        final long cmask = ALL_BITS_SET >>> shift;

        for (int pixel = 0; pixel < len; pixel++) {
            bits[pixel] = ~bits[pixel];
        }
        for (int pixel = (int) len; pixel < len + h; pixel++) {
            bits[pixel] = cmask & ~bits[pixel];
        }
    }

    /** Counts the bits in the mask */
    public int countBits() {
        int total = 0;
        for (long pixel = 0; pixel < (h * ((w - 1) / BITMASK_W_LEN + 1)); pixel++) {
            total += Long.bitCount(bits[(int) pixel]);

        }
        return total;
    }

    /**
     * @return true if the bit at (x,y) is set. Coordinates start at (0,0)
     * @throws IndexOutOfBoundsException
     *             when (x,y) is outside the mask.
     */
    public boolean getBit(final int x, final int y) {
        checkCoordinates(x, y);
        return (bits[(int) (x / BITMASK_W_LEN * h + y)] & BITMASK_N[(int) (x & BITMASK_W_MASK)]) != 0;
    }

    /**
     * Sets the bit at (x,y)
     *
     * @throws IndexOutOfBoundsException
     *             when (x,y) is outside the mask.
     */
    public void setBit(final int x, final int y) {
        checkCoordinates(x, y);
        bits[(int) (x / BITMASK_W_LEN * h + y)] |= BITMASK_N[(int) (x & BITMASK_W_MASK)];
    }

    /**
     * Clears the bit at (x,y)
     *
     * @throws IndexOutOfBoundsException
     *             when (x,y) is outside the mask.
     */
    public void clearBit(final int x, final int y) {
        checkCoordinates(x, y);
        bits[(int) (x / BITMASK_W_LEN * h + y)] &= ~BITMASK_N[(int) (x & BITMASK_W_MASK)];
    }

    private void checkCoordinates(final int x, final int y) {
        Objects.checkIndex(x, w);
        Objects.checkIndex(y, h);
    }

    /**
     * A crude bounding rectangle overlap check. All other overlap methods have
     * a call to this built in.
     *
     * @param b
     *            another bitmask.
     * @param xOffset
     *            relative position of bitmask b.
     * @param yOffset
     *            relative position of bitmask b.
     * @return whether the bitmask bounding rectangles overlap.
     */
    public boolean overlapsBoundingRectangleOf(final Bitmask b, final int xOffset, final int yOffset) {
        return !(xOffset >= w || yOffset >= h || b.h + yOffset <= 0 || b.w + xOffset <= 0);
    }

    /**
     * Returns true if the masks overlap with the given offset. The overlap
     * tests uses the following offsets (which may be negative):
     *
     * <pre>
     * +----+----------..
     * |this| yoffset
     * |  +-+----------..
     * +--|b
     * |xoffset
     * |  |
     * :  :
     * </pre>
     */
    public boolean overlaps(Bitmask b, int xoffset, int yoffset) {
        Bitmask a = this;

        if (!overlapsBoundingRectangleOf(b, xoffset, yoffset)) {
            return false;
        }

        while (true) {
            if (xoffset >= 0) {

                long a_entry;
                long a_end;
                long b_entry;

                if (yoffset >= 0) {
                    a_entry = a.h * (xoffset / BITMASK_W_LEN) + yoffset;
                    a_end = a_entry + Math.min(b.h, a.h - yoffset);
                    b_entry = 0;
                } else {
                    a_entry = a.h * (xoffset / BITMASK_W_LEN);
                    a_end = a_entry + Math.min(b.h + yoffset, a.h);
                    b_entry = -yoffset;
                }
                long shift;
                shift = xoffset & BITMASK_W_MASK;
                if (shift != 0) {

                    final long rshift = BITMASK_W_LEN - shift;
                    final long astripes = ((a.w - 1)) / BITMASK_W_LEN - xoffset / BITMASK_W_LEN;
                    final long bstripes = ((b.w - 1)) / BITMASK_W_LEN + 1;

                    if (bstripes > astripes) { /* zig-zag .. zig */
                        for (long i = 0; i < astripes; i++) {
                            for (long ap = a_entry, app = ap + a.h, bp = b_entry; ap < a_end; ) {
                                if (((a.bits[(int) ap++] >>> shift) & b.bits[(int) bp]) != 0
                                        || ((a.bits[(int) app++] << rshift) & b.bits[(int) bp++]) != 0) {
                                    return true;
                                }
                            }
                            a_entry += a.h;
                            a_end += a.h;
                            b_entry += b.h;
                        }
                        for (long ap = a_entry, bp = b_entry; ap < a_end; ) {
                            if (((a.bits[(int) ap++] >>> shift) & b.bits[(int) bp++]) != 0) {
                                return true;
                            }
                        }
                        return false;
                    }
                    // zig-zag
                    for (long i = 0; i < bstripes; i++) {
                        for (long ap = a_entry, app = ap + a.h, bp = b_entry; ap < a_end; ) {
                            if (((a.bits[(int) ap++] >>> shift) & b.bits[(int) bp]) != 0
                                    || ((a.bits[(int) app++] << rshift) & b.bits[(int) bp++]) != 0) {
                                return true;
                            }
                        }
                        a_entry += a.h;
                        a_end += a.h;
                        b_entry += b.h;
                    }
                    return false;
                }
                // xoffset is a multiple of the stripe width, and the above routines wont work
                final long astripes = (Math.min(b.w, a.w - xoffset) - 1) / BITMASK_W_LEN + 1;
                for (long i = 0; i < astripes; i++) {
                    for (long ap = a_entry, bp = b_entry; ap < a_end; ) {
                        if ((a.bits[(int) ap++] & b.bits[(int) bp++]) != 0) {
                            return true;
                        }
                    }
                    a_entry += a.h;
                    a_end += a.h;
                    b_entry += b.h;
                }
                return false;
            }
            final Bitmask c = a;
            a = b;
            b = c;
            xoffset *= -1;
            yoffset *= -1;
        }
    }

    /**
     * Like {@link #overlaps(Bitmask, int, int)}, but gives a point of
     * intersection. When there are more, it is not specified which one is given.
     *
     * @return a point where both masks have a bit set, in the coordinates of this
     *         mask, or null if there is no overlap.
     */
    public @Nullable Point overlapPos(final Bitmask b, final int xoffset, int yoffset) {
        final Bitmask a = this;

        if (!overlapsBoundingRectangleOf(b, xoffset, yoffset)) {
            return null;
        }

        if (xoffset >= 0) {
            final long xbase = xoffset / BITMASK_W_LEN; /* first stripe from mask a */
            long a_entry;
            long a_end;
            long b_entry;

            if (yoffset >= 0) {
                a_entry = a.h * xbase + yoffset;
                a_end = a_entry + Math.min(b.h, a.h - yoffset);
                b_entry = 0;
            } else {
                a_entry = a.h * xbase;
                a_end = a_entry + Math.min(b.h + yoffset, a.h);
                b_entry = -yoffset;
                yoffset = 0; /* relied on below */
            }
            final long shift = xoffset & BITMASK_W_MASK;
            if (shift != 0) {
                final long rshift = BITMASK_W_LEN - shift;
                final long astripes = (a.w - 1) / BITMASK_W_LEN - xoffset / BITMASK_W_LEN;
                final long bstripes = (b.w - 1) / BITMASK_W_LEN + 1;

                if (bstripes > astripes) { /* zig-zag .. zig */
                    for (long i = 0; i < astripes; i++) {
                        for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                            final long overlap = a.bits[(int) ap] & (b.bits[(int) bp] << shift);
                            if (overlap != 0) {
                                return pointInStripe(xbase + i, overlap, ap - a_entry + yoffset);
                            }
                        }
                        a_entry += a.h;
                        a_end += a.h;
                        for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                            final long overlap = a.bits[(int) ap] & (b.bits[(int) bp] >>> rshift);
                            if (overlap != 0) {
                                return pointInStripe(xbase + i + 1, overlap, ap - a_entry + yoffset);
                            }
                        }
                        b_entry += b.h;
                    }
                    for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                        final long overlap = a.bits[(int) ap] & (b.bits[(int) bp] << shift);
                        if (overlap != 0) {
                            return pointInStripe(xbase + astripes, overlap, ap - a_entry + yoffset);
                        }
                    }
                    return null;
                }
                // zig-zag
                for (long i = 0; i < bstripes; i++) {
                    for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                        final long overlap = a.bits[(int) ap] & (b.bits[(int) bp] << shift);
                        if (overlap != 0) {
                            return pointInStripe(xbase + i, overlap, ap - a_entry + yoffset);
                        }
                    }
                    a_entry += a.h;
                    a_end += a.h;
                    for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                        final long overlap = a.bits[(int) ap] & (b.bits[(int) bp] >>> rshift);
                        if (overlap != 0) {
                            return pointInStripe(xbase + i + 1, overlap, ap - a_entry + yoffset);
                        }
                    }
                    b_entry += b.h;
                }
                return null;
            }
            // xoffset is a multiple of the stripe width, and the above routines wont work
            final long astripes = (Math.min(b.w, a.w - xoffset) - 1) / BITMASK_W_LEN + 1;
            for (long i = 0; i < astripes; i++) {
                for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                    final long overlap = a.bits[(int) ap] & b.bits[(int) bp];
                    if (overlap != 0) {
                        return pointInStripe(xbase + i, overlap, ap - a_entry + yoffset);
                    }
                }
                a_entry += a.h;
                a_end += a.h;
                b_entry += b.h;
            }
            return null;
        }
        final Point point = b.overlapPos(a, -xoffset, -yoffset);
        if (point != null) {
            point.translate(xoffset, yoffset);
        }
        return point;
    }

    /** The point for the lowest set bit of a row in a stripe. */
    private static Point pointInStripe(final long stripe, final long row, final long y) {
        return new Point((int) (stripe * BITMASK_W_LEN + Long.numberOfTrailingZeros(row)), (int) y);
    }

    /**
     * Returns the number of overlapping 'pixels'. The offsets work the same as
     * in {@link #overlaps(Bitmask, int, int)}.
     */
    public int overlapArea(Bitmask b, int xoffset, int yoffset) {
        Bitmask a = this;
        int count = 0;

        if (!overlapsBoundingRectangleOf(b, xoffset, yoffset)) {
            return 0;
        }

        while (true) {
            if (xoffset >= 0) {

                long a_entry;
                long a_end;
                long b_entry;

                if (yoffset >= 0) {
                    a_entry = a.h * (xoffset / BITMASK_W_LEN) + yoffset;
                    a_end = a_entry + Math.min(b.h, a.h - yoffset);
                    b_entry = 0;
                } else {
                    a_entry = a.h * (xoffset / BITMASK_W_LEN);
                    a_end = a_entry + Math.min(b.h + yoffset, a.h);
                    b_entry = -yoffset;
                }
                final long shift = xoffset & BITMASK_W_MASK;
                if (shift != 0) {
                    final long rshift = BITMASK_W_LEN - shift;
                    final long astripes = (a.w - 1) / BITMASK_W_LEN - xoffset / BITMASK_W_LEN;
                    final long bstripes = (b.w - 1) / BITMASK_W_LEN + 1;

                    if (bstripes > astripes) { /* zig-zag .. zig */
                        for (long i = 0; i < astripes; i++) {
                            for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                                count += Long.bitCount(((a.bits[(int) ap] >>> shift) | (a.bits[(int) (ap + a.h)] << rshift))
                                        & b.bits[(int) bp]);
                            }
                            a_entry += a.h;
                            a_end += a.h;
                            b_entry += b.h;
                        }
                        for (long ap = a_entry, bp = b_entry; ap < a_end; ) {
                            count += Long.bitCount((a.bits[(int) ap++] >>> shift) & b.bits[(int) bp++]);
                        }
                        return count;
                    }
                    // zig-zag
                    for (long i = 0; i < bstripes; i++) {
                        for (long ap = a_entry, bp = b_entry; ap < a_end; ap++, bp++) {
                            count += Long.bitCount(((a.bits[(int) ap] >>> shift) | (a.bits[(int) (ap + a.h)] << rshift))
                                    & b.bits[(int) bp]);
                        }
                        a_entry += a.h;
                        a_end += a.h;
                        b_entry += b.h;
                    }
                    return count;
                }
                // xoffset is a multiple of the stripe width, and the above routines wont work
                final long astripes = (Math.min(b.w, a.w - xoffset) - 1) / BITMASK_W_LEN + 1;
                for (long i = 0; i < astripes; i++) {
                    for (long ap = a_entry, bp = b_entry; ap < a_end; ) {
                        count += Long.bitCount(a.bits[(int) ap++] & b.bits[(int) bp++]);
                    }
                    a_entry += a.h;
                    a_end += a.h;
                    b_entry += b.h;
                }
                return count;
            }
            final Bitmask c = a;
            a = b;
            b = c;
            xoffset *= -1;
            yoffset *= -1;
        }
    }

    /**
     * Returns the overlap of two masks. A bitwise AND. The offsets work the same
     * as in {@link #overlaps(Bitmask, int, int)}.
     *
     * @return a new mask with the size and coordinates of this mask, in which the
     *         bits are set that are set in both masks.
     */
    public Bitmask overlapMask(final Bitmask b, int xoffset, int yoffset) {
        final Bitmask a = this;
        final Bitmask c = new Bitmask(w, h);

        if (!overlapsBoundingRectangleOf(b, xoffset, yoffset)) {
            return c;
        }

        // When the stripes do not line up, every stripe of c is written twice, hence the |=
        if (xoffset >= 0) {
            long a_entry;
            long a_end;
            long b_entry;
            long c_entry;

            if (yoffset >= 0) {
                a_entry = a.h * (xoffset / BITMASK_W_LEN) + yoffset;
                c_entry = c.h * (xoffset / BITMASK_W_LEN) + yoffset;
                a_end = a_entry + Math.min(b.h, a.h - yoffset);
                b_entry = 0;
            } else {
                a_entry = a.h * (xoffset / BITMASK_W_LEN);
                c_entry = c.h * (xoffset / BITMASK_W_LEN);
                a_end = a_entry + Math.min(b.h + yoffset, a.h);
                b_entry = -yoffset;
            }
            final long shift = xoffset & BITMASK_W_MASK;
            if (shift != 0) {
                final long rshift = BITMASK_W_LEN - shift;
                final long astripes = (a.w - 1) / BITMASK_W_LEN - xoffset / BITMASK_W_LEN;
                final long bstripes = (b.w - 1) / BITMASK_W_LEN + 1;

                if (bstripes > astripes) { /* zig-zag .. zig */
                    for (long i = 0; i < astripes; i++) {
                        for (long ap = a_entry, bp = b_entry, cp = c_entry; ap < a_end; ap++, bp++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] << shift);
                        }
                        a_entry += a.h;
                        c_entry += c.h;
                        a_end += a.h;
                        for (long ap = a_entry, bp = b_entry, cp = c_entry; ap < a_end; ap++, bp++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] >>> rshift);
                        }
                        b_entry += b.h;
                    }
                    for (long ap = a_entry, bp = b_entry, cp = c_entry; ap < a_end; ap++, bp++, cp++) {
                        c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] << shift);
                    }
                } else { /* zig-zag */
                    for (long i = 0; i < bstripes; i++) {
                        for (long ap = a_entry, bp = b_entry, cp = c_entry; ap < a_end; ap++, bp++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] << shift);
                        }
                        a_entry += a.h;
                        c_entry += c.h;
                        a_end += a.h;
                        for (long ap = a_entry, bp = b_entry, cp = c_entry; ap < a_end; ap++, bp++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] >>> rshift);
                        }
                        b_entry += b.h;
                    }
                }
            } else { /* xoffset is a multiple of the stripe width, and the above routines wont work */
                final long astripes = (Math.min(b.w, a.w - xoffset) - 1) / BITMASK_W_LEN + 1;
                for (long i = 0; i < astripes; i++) {
                    for (long ap = a_entry, bp = b_entry, cp = c_entry; ap < a_end; ap++, bp++, cp++) {
                        c.bits[(int) cp] = a.bits[(int) ap] & b.bits[(int) bp];
                    }
                    a_entry += a.h;
                    c_entry += c.h;
                    a_end += a.h;
                    b_entry += b.h;
                }
            }
        } else {
            xoffset *= -1;
            yoffset *= -1;

            long a_entry;
            long b_entry;
            long b_end;
            long c_entry;

            if (yoffset >= 0) {
                b_entry = b.h * (xoffset / BITMASK_W_LEN) + yoffset;
                b_end = b_entry + Math.min(a.h, b.h - yoffset);
                a_entry = 0;
                c_entry = 0;
            } else {
                b_entry = b.h * (xoffset / BITMASK_W_LEN);
                b_end = b_entry + Math.min(a.h + yoffset, b.h);
                a_entry = -yoffset;
                c_entry = -yoffset;
            }
            final long shift = xoffset & BITMASK_W_MASK;
            if (shift != 0) {
                final long rshift = BITMASK_W_LEN - shift;
                final long astripes = (b.w - 1) / BITMASK_W_LEN - xoffset / BITMASK_W_LEN;
                final long bstripes = (a.w - 1) / BITMASK_W_LEN + 1;

                if (bstripes > astripes) { /* zig-zag .. zig */
                    for (long i = 0; i < astripes; i++) {
                        for (long bp = b_entry, ap = a_entry, cp = c_entry; bp < b_end; bp++, ap++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] >>> shift);
                        }
                        b_entry += b.h;
                        b_end += b.h;
                        for (long bp = b_entry, ap = a_entry, cp = c_entry; bp < b_end; bp++, ap++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] << rshift);
                        }
                        a_entry += a.h;
                        c_entry += c.h;
                    }
                    for (long bp = b_entry, ap = a_entry, cp = c_entry; bp < b_end; bp++, ap++, cp++) {
                        c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] >>> shift);
                    }
                } else { /* zig-zag */
                    for (long i = 0; i < bstripes; i++) {
                        for (long bp = b_entry, ap = a_entry, cp = c_entry; bp < b_end; bp++, ap++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] >>> shift);
                        }
                        b_entry += b.h;
                        b_end += b.h;
                        for (long bp = b_entry, ap = a_entry, cp = c_entry; bp < b_end; bp++, ap++, cp++) {
                            c.bits[(int) cp] |= a.bits[(int) ap] & (b.bits[(int) bp] << rshift);
                        }
                        a_entry += a.h;
                        c_entry += c.h;
                    }
                }
            } else { /* xoffset is a multiple of the stripe width, and the above routines wont work */
                final long astripes = (Math.min(a.w, b.w - xoffset) - 1) / BITMASK_W_LEN + 1;
                for (long i = 0; i < astripes; i++) {
                    for (long bp = b_entry, ap = a_entry, cp = c_entry; bp < b_end; bp++, ap++, cp++) {
                        c.bits[(int) cp] = a.bits[(int) ap] & b.bits[(int) bp];
                    }
                    a_entry += a.h;
                    c_entry += c.h;
                    b_end += b.h;
                    b_entry += b.h;
                }
            }
        }
        return c;
    }

    /**
     * @return a copy of this bitmask. Changing the copy does not change this
     *         bitmask, and the other way around.
     */
    public Bitmask copy() {
        final Bitmask copy = new Bitmask(w, h);
        System.arraycopy(bits, 0, copy.bits, 0, bits.length);
        return copy;
    }

    /**
     * @return an ASCII art representation of the content of this Bitmask.
     */
    public String toString() {
        final StringBuilder dump = new StringBuilder();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                dump.append(getBit(x, y) ? 'o' : '.');
            }
            dump.append("\n");
        }
        return dump.toString();
    }

    /**
     * {@inheritDoc}
     */
    public boolean equals(final @Nullable Object obj) {
        if (!(obj instanceof Bitmask otherBitmask)) {
            return false;
        }
        if (w != otherBitmask.w || h != otherBitmask.h) {
            return false;
        }
        for (int i = 0; i < bits.length; i++) {
            if (bits[i] != otherBitmask.bits[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * The hash code depends on the size and the bits, so it changes when the
     * mask changes. Do not change a mask while it is a key in a hash map or an
     * element of a hash set.
     */
    public int hashCode() {
        return 31 * (31 * w + h) + Arrays.hashCode(bits);
    }
}
