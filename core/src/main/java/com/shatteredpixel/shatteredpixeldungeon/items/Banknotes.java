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

import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Banknotes extends Item {

	public static final int MAX_STACK = 999;

	{
		image = ItemSpriteSheet.BANKNOTES;
		stackable = true;
	}

	public Banknotes() {
		this( 1 );
	}

	public Banknotes( int amount ) {
		quantity = amount;
	}

	@Override
	public ItemGrade grade() {
		return ItemGrade.JANHEUN;
	}

	//bundles join a pile only while it stays within one cell's limit
	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && quantity + item.quantity() <= MAX_STACK;
	}

	@Override
	public boolean pilesWith( Item item ) {
		return item instanceof Banknotes;
	}

	@Override
	public int pileMax() {
		return MAX_STACK;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return quantity;
	}

	//picked up: fills the piles already there first, then takes a cell of its own. With no room for all of it, the rest stays where it was (false)
	@Override
	public boolean collect( Bag container ) {
		if (!container.items.contains( this )){
			for (Item i : container){
				if (!(i instanceof Banknotes) || i == this) continue;
				int move = Math.min( quantity, MAX_STACK - i.quantity() );
				i.quantity( i.quantity() + move );
				quantity -= move;
				if (quantity == 0) break;
			}
		}
		return quantity == 0 || super.collect( container );
	}
}
