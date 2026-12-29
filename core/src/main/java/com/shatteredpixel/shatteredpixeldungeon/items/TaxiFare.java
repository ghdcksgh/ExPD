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
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.List;

public class TaxiFare implements OpenBox {

	private final BayLevel level;
	private final int taxi;
	public final ArrayList<Item> notes = new ArrayList<>();
	public boolean gone = false;

	public TaxiFare( BayLevel level, int taxi ){
		this.level = level;
		this.taxi = taxi;
	}

	public int paid(){
		int n = 0;
		for (Item i : notes) n += i.quantity();
		return n;
	}

	@Override
	public int packCols() { return 1; }

	@Override
	public int packRows() { return 1; }

	@Override
	public List<Item> contents() { return notes; }

	@Override
	public String containerName() { return Messages.get( TaxiFare.class, "name" ); }

	@Override
	public boolean inReach() { return !gone && Dungeon.level == level && Dungeon.hero != null && level.atWay( Dungeon.hero.pos, taxi ); }

	@Override
	public String refuses( Item item ) { return item instanceof Banknotes ? null : Messages.get( TaxiFare.class, "only" ); }

	@Override
	public int most( Item item ) { return BayLevel.taxiPrice(); }

	@Override
	public boolean fitsInside( Item item, int x, int y, boolean rotated ) {
		return item instanceof Banknotes && x == 0 && y == 0 && (notes.isEmpty() || notes.get( 0 ) == item);
	}

	@Override
	public boolean findSpotInside( Item item, boolean apply ) {
		if (!fitsInside( item, 0, 0, false )) return false;
		if (apply){
			item.gridX = item.gridY = 0;
			item.gridRotated = false;
		}
		return true;
	}

	@Override
	public String note() { return Messages.get( TaxiFare.class, "price", BayLevel.taxiPrice() ); }

	@Override
	public String action() { return Messages.get( TaxiFare.class, "go" ); }

	@Override
	public boolean ready() { return paid() >= BayLevel.taxiPrice() && Dungeon.hero.hands(); }

	@Override
	public void act() {
		if (!inReach() || !ready()) return;
		gone = true;
		notes.clear();
	}
}
