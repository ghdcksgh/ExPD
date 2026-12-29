/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.items;

import java.util.List;

//Extract Pixel Dungeon: something with a grid of cells that items can be dragged into and out of, shown in its own
// window next to the inventory (WndPackView): a backpack carried inside the worn one, or a loot chest.
public interface GridContainer {

	//size of the grid, in cells
	int packCols();
	int packRows();

	//the items in it; each has its own cell (gridX, gridY, gridRotated)
	List<Item> contents();

	//window title
	String containerName();

	//can the item go in with its top-left corner on cell (x, y)?
	boolean fitsInside( Item item, int x, int y, boolean rotated );

	//the first free spot for the item: rows top to bottom, cells left to right, first as drawn and then
	// turned. If apply is true the item gets that spot.
	boolean findSpotInside( Item item, boolean apply );
	//--- for one whose cells are not a plain block (Vest); a point of its window is worked out in WndPackView

	//is there a cell here?
	default boolean isCell( int x, int y ){ return true; }

	//how far this row is moved to the right, in cells
	default float rowShift( int y ){ return 0; }

	//pixels of air above this row
	default int gapAbove( int y ){ return 0; }

	//its places, {x, y, w, h} in cells: each has a frame, and nothing lies across two. None: one plain block
	default int[][] places(){ return null; }

	//what is written in an empty place, or null
	default String placeName( int place ){ return null; }

	//the outline of what belongs in an empty place that one thing fills (filled), or null
	default com.watabou.noosa.Image placeOutline( int place ){ return null; }

	//what is written above this row, in its gap (gapAbove), or null
	default String header( int y ){ return null; }

	//does the one thing in this place fill all of it, as a gun on the hero does?
	default boolean filled( int place ){ return false; }

	//the cell an item held over (x, y) would go to
	default int[] snap( Item item, int x, int y ){ return new int[]{ x, y }; }

	//why this can never go in, to be told him, or null
	default String refuses( Item item ){ return null; }

	//the biggest pile of this one cell in here takes (TaxiFare: no more than the fare)
	default int most( Item item ){ return item.pileMax(); }
}
