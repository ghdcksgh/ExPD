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
package com.shatteredpixel.shatteredpixeldungeon.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.GridContainer;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.List;

public class Pouch extends Bag implements GridContainer {

	//how large it is after each step
	public static final int[][] SIZES = { { 2, 2 }, { 3, 2 }, { 3, 3 }, { 4, 3 } };

	private int step = 0;

	{
		image = ItemSpriteSheet.BACKPACK;
	}

	public int step(){ return step; }

	public void grow(){ step = Math.min( step + 1, SIZES.length - 1 ); }

	@Override
	public boolean canHold( Item item ) { return false; }

	@Override
	public void grabItems( Bag container ) {}

	@Override
	public int packCols() { return SIZES[step][0]; }

	@Override
	public int packRows() { return SIZES[step][1]; }

	@Override
	public List<Item> contents() { return items; }

	@Override
	public String containerName() { return name(); }

	@Override
	public int[][] places() { return new int[][]{ { 0, 0, packCols(), packRows() } }; }

	//what may never lie in it
	public static boolean barred( Item item ){
		return item instanceof TestGun || item instanceof Magazine || item instanceof TestGrenade || item instanceof GunPart
				|| item instanceof Plate || item instanceof Helmet || item instanceof TestHeadset || item instanceof Bag;
	}

	@Override
	public String refuses( Item item ) {
		if (items.contains( item )) return null;
		if (barred( item )) return Messages.get( Pouch.class, "barred" );
		if (Dungeon.hero != null && Dungeon.hero.visibleEnemies() > 0) return Messages.get( Pouch.class, "enemy" );
		return null;
	}

	@Override
	public boolean fitsInside( Item item, int x, int y, boolean rotated ) {
		if (!item.takesCells() || refuses( item ) != null) return false;
		int w = rotated ? item.gridH() : item.gridW();
		int h = rotated ? item.gridW() : item.gridH();
		if (x < 0 || y < 0 || x + w > packCols() || y + h > packRows()) return false;
		for (Item i : items){
			if (i == item || i.gridX < 0) continue;
			if (x < i.gridX + i.gridWidth() && i.gridX < x + w && y < i.gridY + i.gridHeight() && i.gridY < y + h) return false;
		}
		return true;
	}

	@Override
	public boolean findSpotInside( Item item, boolean apply ) {
		boolean[] turns = item.gridW() == item.gridH() ? new boolean[]{ false } : new boolean[]{ false, true };
		for (boolean turned : turns) for (int y = 0; y < packRows(); y++) for (int x = 0; x < packCols(); x++){
			if (!fitsInside( item, x, y, turned )) continue;
			if (apply){
				item.gridX = x;
				item.gridY = y;
				item.gridRotated = turned;
			}
			return true;
		}
		return false;
	}

	private static final String STEP = "step";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STEP, step );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		step = bundle.getInt( STEP );
	}
}
