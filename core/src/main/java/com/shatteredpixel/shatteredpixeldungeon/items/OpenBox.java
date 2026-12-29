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

//Extract Pixel Dungeon: a container that stands somewhere on the map and is not the hero's: a loot chest or the camp's storage.
// Its window opens next to the inventory and stays open only while the hero stands beside it.
public interface OpenBox extends GridContainer {

	boolean inReach();

	//--- one at which something is done with what lies in it (TaxiFare): a line under its cells, and a button under that, bright when it can be done

	default String note(){ return null; }
	default String action(){ return null; }
	default boolean ready(){ return false; }
	default void act(){}
}
