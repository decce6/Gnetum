package me.decce.gnetum;

import java.util.Arrays;

public class TileMask {
	public static final int TILE_SIZE = 16;
	private static final int PADDING = 1;

	private int columns;
	private int rows;
	private boolean[] tiles = new boolean[0];
	private boolean all;
	private int[] rects = new int[16];
	private int rectCount;
	private boolean rectsDirty = true;
	// Rect index last extended or added by a run starting at each column; validated on read, never reset
	private int[] openRect = new int[0];

	public void resize(int guiWidth, int guiHeight) {
		columns = (guiWidth + TILE_SIZE - 1) / TILE_SIZE;
		rows = (guiHeight + TILE_SIZE - 1) / TILE_SIZE;
		tiles = new boolean[columns * rows];
		openRect = new int[columns];
		all = true;
		rectsDirty = true;
	}

	public void clear() {
		Arrays.fill(tiles, false);
		all = false;
		rectsDirty = true;
	}

	public void markAll() {
		all = true;
	}

	public void mark(int x, int y, int width, int height) {
		if (all || width <= 0 || height <= 0) {
			return;
		}
		int c0 = Math.max(0, Math.floorDiv(x - PADDING, TILE_SIZE));
		int r0 = Math.max(0, Math.floorDiv(y - PADDING, TILE_SIZE));
		int c1 = Math.min(columns - 1, Math.floorDiv(x + width + PADDING - 1, TILE_SIZE));
		int r1 = Math.min(rows - 1, Math.floorDiv(y + height + PADDING - 1, TILE_SIZE));
		if (c0 > c1 || r0 > r1) {
			return;
		}
		rectsDirty = true;
		for (int r = r0; r <= r1; r++) {
			Arrays.fill(tiles, r * columns + c0, r * columns + c1 + 1, true);
		}
	}

	public boolean isAll() {
		return all;
	}

	public int columns() {
		return columns;
	}

	public int rows() {
		return rows;
	}

	public boolean isMarked(int column, int row) {
		return all || tiles[row * columns + column];
	}

	/**
	 * Marked tiles merged into rectangles, packed as column0, row0, column1, row1 (end exclusive).
	 * Read {@link #rectCount()} rectangles. Only meaningful when {@link #isAll()} is false.
	 */
	public int[] rects() {
		if (rectsDirty) {
			buildRects();
		}
		return rects;
	}

	public int rectCount() {
		if (rectsDirty) {
			buildRects();
		}
		return rectCount;
	}

	private void buildRects() {
		rectsDirty = false;
		rectCount = 0;
		for (int row = 0; row < rows; row++) {
			int column = 0;
			while (column < columns) {
				if (!tiles[row * columns + column]) {
					column++;
					continue;
				}
				int start = column;
				while (column < columns && tiles[row * columns + column]) {
					column++;
				}
				extendOrAdd(start, row, column);
			}
		}
	}

	private void extendOrAdd(int column0, int row, int column1) {
		int open = openRect[column0];
		if (open < rectCount) {
			int i = open * 4;
			if (rects[i] == column0 && rects[i + 2] == column1 && rects[i + 3] == row) {
				rects[i + 3] = row + 1;
				return;
			}
		}
		if (rectCount * 4 == rects.length) {
			rects = Arrays.copyOf(rects, rects.length * 2);
		}
		openRect[column0] = rectCount;
		int i = rectCount++ * 4;
		rects[i] = column0;
		rects[i + 1] = row;
		rects[i + 2] = column1;
		rects[i + 3] = row + 1;
	}
}
