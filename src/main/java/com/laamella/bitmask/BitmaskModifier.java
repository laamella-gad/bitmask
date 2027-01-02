package com.laamella.bitmask;

/**
 * Various drawing tools that were separated from Bitmask to prevent bloat.
 */
public final class BitmaskModifier {
    private BitmaskModifier() {
        // can't instantiate
    }

    private static final int STRIPE_WIDTH = Long.SIZE;
    private static final int STRIPE_MASK = STRIPE_WIDTH - 1;

    /**
     * Draws mask b onto mask a (bitwise OR): sets every bit in a that is set in
     * b. Use this to combine several masks into one, so that a single overlap
     * call tests all of them. The top left corner of b is placed at (xOffset,
     * yOffset) in a. The offsets may be negative. Parts of b that fall outside a
     * are ignored.
     * <p>
     * a and b must be different masks, because b is read while a is changed. To
     * draw a mask onto itself, pass a.copy() as b.
     */
    public static void draw(final Bitmask a, final Bitmask b, final int xOffset, final int yOffset) {
        if (!a.overlapsBoundingRectangleOf(b, xOffset, yOffset)) {
            return;
        }
        if (xOffset >= 0) {
            int aEntry = a.getHeight() * (xOffset / STRIPE_WIDTH);
            int aEnd;
            int bEntry;
            if (yOffset >= 0) {
                aEntry += yOffset;
                aEnd = aEntry + Math.min(b.getHeight(), a.getHeight() - yOffset);
                bEntry = 0;
            } else {
                aEnd = aEntry + Math.min(b.getHeight() + yOffset, a.getHeight());
                bEntry = -yOffset;
            }
            final int shift = xOffset & STRIPE_MASK;
            if (shift != 0) {
                final int rshift = STRIPE_WIDTH - shift;
                final int astripes = (a.getWidth() - 1) / STRIPE_WIDTH - xOffset / STRIPE_WIDTH;
                final int bstripes = (b.getWidth() - 1) / STRIPE_WIDTH + 1;
                if (bstripes > astripes) { /* zig-zag .. zig */
                    for (int i = 0; i < astripes; i++) {
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] << shift;
                        }
                        aEntry += a.getHeight();
                        aEnd += a.getHeight();
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] >>> rshift;
                        }
                        bEntry += b.getHeight();
                    }
                    for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                        a.bits[ap] |= b.bits[bp] << shift;
                    }
                } else { /* zig-zag */
                    for (int i = 0; i < bstripes; i++) {
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] << shift;
                        }
                        aEntry += a.getHeight();
                        aEnd += a.getHeight();
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] >>> rshift;
                        }
                        bEntry += b.getHeight();
                    }
                }
            } else { /* the stripes line up */
                final int stripes = (Math.min(b.getWidth(), a.getWidth() - xOffset) - 1) / STRIPE_WIDTH + 1;
                for (int i = 0; i < stripes; i++) {
                    for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                        a.bits[ap] |= b.bits[bp];
                    }
                    aEntry += a.getHeight();
                    aEnd += a.getHeight();
                    bEntry += b.getHeight();
                }
            }
        } else {
            // Look at it from the other side: the position of a relative to b.
            final int axOffset = -xOffset;
            final int ayOffset = -yOffset;
            int bEntry = b.getHeight() * (axOffset / STRIPE_WIDTH);
            int bEnd;
            int aEntry;
            if (ayOffset >= 0) {
                bEntry += ayOffset;
                bEnd = bEntry + Math.min(a.getHeight(), b.getHeight() - ayOffset);
                aEntry = 0;
            } else {
                bEnd = bEntry + Math.min(a.getHeight() + ayOffset, b.getHeight());
                aEntry = -ayOffset;
            }
            final int shift = axOffset & STRIPE_MASK;
            if (shift != 0) {
                final int rshift = STRIPE_WIDTH - shift;
                final int bstripes = (b.getWidth() - 1) / STRIPE_WIDTH - axOffset / STRIPE_WIDTH;
                final int astripes = (a.getWidth() - 1) / STRIPE_WIDTH + 1;
                if (astripes > bstripes) { /* zig-zag .. zig */
                    for (int i = 0; i < bstripes; i++) {
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] >>> shift;
                        }
                        bEntry += b.getHeight();
                        bEnd += b.getHeight();
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] << rshift;
                        }
                        aEntry += a.getHeight();
                    }
                    for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                        a.bits[ap] |= b.bits[bp] >>> shift;
                    }
                } else { /* zig-zag */
                    for (int i = 0; i < astripes; i++) {
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] >>> shift;
                        }
                        bEntry += b.getHeight();
                        bEnd += b.getHeight();
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] |= b.bits[bp] << rshift;
                        }
                        aEntry += a.getHeight();
                    }
                }
            } else { /* the stripes line up */
                final int stripes = (Math.min(a.getWidth(), b.getWidth() - axOffset) - 1) / STRIPE_WIDTH + 1;
                for (int i = 0; i < stripes; i++) {
                    for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                        a.bits[ap] |= b.bits[bp];
                    }
                    bEntry += b.getHeight();
                    bEnd += b.getHeight();
                    aEntry += a.getHeight();
                }
            }
        }
        // Clear the bits outside a (to the right), if we may have drawn there.
        if (xOffset + b.getWidth() > a.getWidth()) {
            final long edgeMask = ~0L >>> (-a.getWidth() & STRIPE_MASK);
            final int lastStripe = (a.getWidth() - 1) / STRIPE_WIDTH * a.getHeight();
            final int end = lastStripe + Math.min(a.getHeight(), b.getHeight() + yOffset);
            for (int ap = lastStripe + Math.max(yOffset, 0); ap < end; ap++) {
                a.bits[ap] &= edgeMask;
            }
        }
    }

    /**
     * Erases mask b from mask a: clears every bit in a that is set in b. The top
     * left corner of b is placed at (xOffset, yOffset) in a. The offsets may be
     * negative. Parts of b that fall outside a are ignored.
     * <p>
     * a and b must be different masks, because b is read while a is changed. To
     * erase a mask from itself, pass a.copy() as b.
     */
    public static void erase(final Bitmask a, final Bitmask b, final int xOffset, final int yOffset) {
        if (!a.overlapsBoundingRectangleOf(b, xOffset, yOffset)) {
            return;
        }
        if (xOffset >= 0) {
            int aEntry = a.getHeight() * (xOffset / STRIPE_WIDTH);
            int aEnd;
            int bEntry;
            if (yOffset >= 0) {
                aEntry += yOffset;
                aEnd = aEntry + Math.min(b.getHeight(), a.getHeight() - yOffset);
                bEntry = 0;
            } else {
                aEnd = aEntry + Math.min(b.getHeight() + yOffset, a.getHeight());
                bEntry = -yOffset;
            }
            final int shift = xOffset & STRIPE_MASK;
            if (shift != 0) {
                final int rshift = STRIPE_WIDTH - shift;
                final int astripes = (a.getWidth() - 1) / STRIPE_WIDTH - xOffset / STRIPE_WIDTH;
                final int bstripes = (b.getWidth() - 1) / STRIPE_WIDTH + 1;
                if (bstripes > astripes) { /* zig-zag .. zig */
                    for (int i = 0; i < astripes; i++) {
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] << shift);
                        }
                        aEntry += a.getHeight();
                        aEnd += a.getHeight();
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] >>> rshift);
                        }
                        bEntry += b.getHeight();
                    }
                    for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                        a.bits[ap] &= ~(b.bits[bp] << shift);
                    }
                } else { /* zig-zag */
                    for (int i = 0; i < bstripes; i++) {
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] << shift);
                        }
                        aEntry += a.getHeight();
                        aEnd += a.getHeight();
                        for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] >>> rshift);
                        }
                        bEntry += b.getHeight();
                    }
                }
            } else { /* the stripes line up */
                final int stripes = (Math.min(b.getWidth(), a.getWidth() - xOffset) - 1) / STRIPE_WIDTH + 1;
                for (int i = 0; i < stripes; i++) {
                    for (int ap = aEntry, bp = bEntry; ap < aEnd; ap++, bp++) {
                        a.bits[ap] &= ~b.bits[bp];
                    }
                    aEntry += a.getHeight();
                    aEnd += a.getHeight();
                    bEntry += b.getHeight();
                }
            }
        } else {
            // Look at it from the other side: the position of a relative to b.
            final int axOffset = -xOffset;
            final int ayOffset = -yOffset;
            int bEntry = b.getHeight() * (axOffset / STRIPE_WIDTH);
            int bEnd;
            int aEntry;
            if (ayOffset >= 0) {
                bEntry += ayOffset;
                bEnd = bEntry + Math.min(a.getHeight(), b.getHeight() - ayOffset);
                aEntry = 0;
            } else {
                bEnd = bEntry + Math.min(a.getHeight() + ayOffset, b.getHeight());
                aEntry = -ayOffset;
            }
            final int shift = axOffset & STRIPE_MASK;
            if (shift != 0) {
                final int rshift = STRIPE_WIDTH - shift;
                final int bstripes = (b.getWidth() - 1) / STRIPE_WIDTH - axOffset / STRIPE_WIDTH;
                final int astripes = (a.getWidth() - 1) / STRIPE_WIDTH + 1;
                if (astripes > bstripes) { /* zig-zag .. zig */
                    for (int i = 0; i < bstripes; i++) {
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] >>> shift);
                        }
                        bEntry += b.getHeight();
                        bEnd += b.getHeight();
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] << rshift);
                        }
                        aEntry += a.getHeight();
                    }
                    for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                        a.bits[ap] &= ~(b.bits[bp] >>> shift);
                    }
                } else { /* zig-zag */
                    for (int i = 0; i < astripes; i++) {
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] >>> shift);
                        }
                        bEntry += b.getHeight();
                        bEnd += b.getHeight();
                        for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                            a.bits[ap] &= ~(b.bits[bp] << rshift);
                        }
                        aEntry += a.getHeight();
                    }
                }
            } else { /* the stripes line up */
                final int stripes = (Math.min(a.getWidth(), b.getWidth() - axOffset) - 1) / STRIPE_WIDTH + 1;
                for (int i = 0; i < stripes; i++) {
                    for (int ap = aEntry, bp = bEntry; bp < bEnd; ap++, bp++) {
                        a.bits[ap] &= ~b.bits[bp];
                    }
                    bEntry += b.getHeight();
                    bEnd += b.getHeight();
                    aEntry += a.getHeight();
                }
            }
        }
    }

    /**
     * Return a new scaled Bitmask, with dimensions w x h. The algorithm makes
     * no attempt at smoothing the result. If either w or h is less than one, a
     * clear 1x1 mask is returned.
     */
    public static Bitmask scale(final Bitmask source, final int scaledWidth, final int scaledHeight) {
        if (scaledWidth < 1 || scaledHeight < 1) {
            return new Bitmask(1, 1);
        }
        final Bitmask newMask = new Bitmask(scaledWidth, scaledHeight);
        final double xFactor = (double) source.getWidth() / scaledWidth;
        final double yFactor = (double) source.getHeight() / scaledHeight;
        for (int x = 0; x < scaledWidth; x++) {
            for (int y = 0; y < scaledHeight; y++) {
                if (source.getBit((int) ((x + 0.5) * xFactor), (int) ((y + 0.5) * yFactor))) {
                    newMask.setBit(x, y);
                }
            }
        }
        return newMask;
    }

    /**
     * Convolve b into a, drawing the output into o, shifted by offset. This
     * checks all offsets at which a and b can overlap at once: if offset is 0
     * and o was empty, then the (x,y) bit of o will be set if and only if
     * a.overlaps(b, x - b.getWidth() + 1, y - b.getHeight() + 1) returns true.
     *
     * <pre>
     * Modifies bits o[xoffset ... xoffset + a->w + b->w - 1)
     *                  [yoffset ... yoffset + a->h + b->h - 1).
     * </pre>
     * <p>
     * o must be a different mask from a and b, because a and b are read while o
     * is changed.
     */
    public static void convolve(final Bitmask a, final Bitmask b, final Bitmask o, int xoffset, int yoffset) {
        xoffset += b.getWidth() - 1;
        yoffset += b.getHeight() - 1;
        for (int y = 0; y < b.getHeight(); y++) {
            for (int x = 0; x < b.getWidth(); x++) {
                if (b.getBit(x, y)) {
                    draw(o, a, xoffset - x, yoffset - y);
                }
            }
        }
    }
}
