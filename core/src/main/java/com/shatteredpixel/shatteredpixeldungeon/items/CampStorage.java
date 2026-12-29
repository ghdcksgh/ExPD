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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.CampLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.List;

public class CampStorage implements OpenBox {

	public static final int COLS = 10, ROWS = 30;

	private final ArrayList<Item> items = new ArrayList<>();

	@Override
	public int packCols() { return COLS; }

	@Override
	public int packRows() { return ROWS; }

	@Override
	public List<Item> contents() { return items; }

	@Override
	public String containerName() { return Messages.get( CampLevel.class, "storage_name" ); }

	@Override
	public boolean inReach() {
		return Dungeon.level instanceof CampLevel && Dungeon.hero != null && CampLevel.nearStorage( Dungeon.hero.pos );
	}

	private boolean[][] occupied( Item ignore ){
		boolean[][] taken = new boolean[COLS][ROWS];
		for (Item i : items){
			if (i == ignore || i.gridX < 0) continue;
			for (int x = i.gridX; x < i.gridX + i.gridWidth(); x++){
				for (int y = i.gridY; y < i.gridY + i.gridHeight(); y++){
					if (x < COLS && y >= 0 && y < ROWS) taken[x][y] = true;
				}
			}
		}
		return taken;
	}

	//anything that takes cells, except the backpack the hero is wearing
	private static boolean takes( Item item ){
		return item.takesCells() && !(Dungeon.hero != null && item == Dungeon.hero.belongings.pack);
	}

	private static boolean free( boolean[][] taken, Item item, int x, int y, boolean rotated ){
		int w = rotated ? item.gridH() : item.gridW();
		int h = rotated ? item.gridW() : item.gridH();
		if (x < 0 || y < 0 || x + w > COLS || y + h > ROWS) return false;
		for (int cx = x; cx < x + w; cx++){
			for (int cy = y; cy < y + h; cy++){
				if (taken[cx][cy]) return false;
			}
		}
		return true;
	}

	@Override
	public boolean fitsInside( Item item, int x, int y, boolean rotated ) {
		return takes( item ) && free( occupied( item ), item, x, y, rotated );
	}

	@Override
	public boolean findSpotInside( Item item, boolean apply ) {
		if (!takes( item )) return false;
		boolean[][] taken = occupied( item );
		for (int turn = 0; turn < (item.gridW() == item.gridH() ? 1 : 2); turn++){
			for (int y = 0; y < ROWS; y++){
				for (int x = 0; x < COLS; x++){
					if (!free( taken, item, x, y, turn == 1 )) continue;
					if (apply){
						item.gridX = x;
						item.gridY = y;
						item.gridRotated = turn == 1;
					}
					return true;
				}
			}
		}
		return false;
	}

	private static final String ITEMS = "camp_storage";

	public void storeInBundle( Bundle bundle ){
		bundle.put( ITEMS, items );
	}

	public void restoreFromBundle( Bundle bundle ){
		items.clear();
		if (!bundle.contains( ITEMS )) return; //a save from before there was a storage
		for (Bundlable b : bundle.getCollection( ITEMS )){
			if (b instanceof Item) items.add( (Item) b );
		}
		//a thing that has grown since the save was made and now lies over its neighbour goes to a free place
		for (Item i : items){
			if (i.gridX >= 0 && !free( occupied( i ), i, i.gridX, i.gridY, i.gridRotated )) findSpotInside( i, true );
		}
	}
}
