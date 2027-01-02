package com.laamella.bitmask;

/**
 * Various drawing tools that were separated from Bitmask to prevent bloat.
 */
public final class BitmaskModifier {
	private BitmaskModifier() {
		// can't instantiate
	}

	private static final int AND = 0;
	private static final int ERASE = 1;

	private static void apply(final Bitmask a, final Bitmask b, final int xOffset, final int yOffset, final int operation) {
		if (!a.overlapsBoundingRectangleOf(b, xOffset, yOffset)) {
			return;
		}
		// Find out what area in this bitmask will be combined with b
		int left = xOffset;
		int right = xOffset + b.getWidth();
		int top = yOffset;
		int bottom = yOffset + b.getHeight();
		if (left < 0) {
			left = 0;
		}
		if (right > a.getWidth()) {
			right = a.getWidth();
		}
		if (top < 0) {
			top = 0;
		}
		if (bottom > a.getHeight()) {
			bottom = a.getHeight();
		}
		for (int x = left; x < right; x++) {
			for (int y = top; y < bottom; y++) {
				final boolean aBit = a.getBit(x, y);
				final boolean bBit = b.getBit(x - xOffset, y - yOffset);
				boolean resultBit = switch (operation) {
					case AND -> aBit | bBit;
					case ERASE -> aBit & !bBit;
					default -> throw new IllegalArgumentException("Don't know operation " + operation);
				};
				if (resultBit) {
					a.setBit(x, y);
				} else {
					a.clearBit(x, y);
				}
			}
		}
	}

	/**
	 * Draws mask b onto mask a (bitwise OR): sets every bit in a that is set in
	 * b. Use this to combine several masks into one, so that a single overlap
	 * call tests all of them. The top left corner of b is placed at (xOffset,
	 * yOffset) in a. The offsets may be negative. Parts of b that fall outside a
	 * are ignored.
	 */
	public static void draw(final Bitmask a, final Bitmask b, final int xOffset, final int yOffset) {
		apply(a, b, xOffset, yOffset, AND);
	}

	/**
	 * Erases mask b from mask a: clears every bit in a that is set in b. The top
	 * left corner of b is placed at (xOffset, yOffset) in a. The offsets may be
	 * negative. Parts of b that fall outside a are ignored.
	 */
	public static void erase(final Bitmask a, final Bitmask b, final int xOffset, final int yOffset) {
		apply(a, b, xOffset, yOffset, ERASE);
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
