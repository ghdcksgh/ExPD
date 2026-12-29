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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class Silver extends Item {

	public static final int MAX_STACK = 999;

	{
		image = ItemSpriteSheet.SILVER_COIN;
		stackable = true;
	}

	public Silver() {
		this( 1 );
	}

	public Silver( int amount ) {
		quantity = amount;
	}

	@Override
	public ItemGrade grade() {
		return ItemGrade.JANHEUN;
	}

	//coins join a pile only while it stays within one cell's limit
	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && quantity + item.quantity() <= MAX_STACK;
	}

	@Override
	public boolean pilesWith( Item item ) {
		return item instanceof Silver;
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

	//picked up: fills the piles already there first, then takes a cell of its own. If there is no room for all of
	// it, what is left over stays where it was (false)
	@Override
	public boolean collect( Bag container ) {
		if (!container.items.contains( this )){
			for (Item i : container){
				if (!(i instanceof Silver) || i == this) continue;
				int move = Math.min( quantity, MAX_STACK - i.quantity() );
				i.quantity( i.quantity() + move );
				quantity -= move;
			}
		}
		return super.collect( container );
	}

	private static ArrayList<Silver> piles( Hero hero ){
		ArrayList<Silver> piles = new ArrayList<>();
		//goes through the bags and packs inside the backpack too
		for (Item i : hero.belongings.backpack) if (i instanceof Silver) piles.add( (Silver) i );
		return piles;
	}

	//how many coins the hero carries
	public static int carried( Hero hero ){
		int sum = 0;
		for (Silver s : piles( hero )) sum += s.quantity();
		return sum;
	}

	//takes this many coins from the hero, the smallest piles first. False (and nothing taken) if there are too few
	public static boolean spend( Hero hero, int amount ){
		if (carried( hero ) < amount) return false;
		ArrayList<Silver> piles = piles( hero );
		piles.sort( (a, b) -> a.quantity() - b.quantity() );
		for (Silver s : piles){
			if (amount <= 0) break;
			int take = Math.min( amount, s.quantity() );
			amount -= take;
			if (take == s.quantity()) s.detachAll( hero.belongings.backpack );
			else                      s.quantity( s.quantity() - take );
		}
		updateQuickslot();
		return true;
	}
}
