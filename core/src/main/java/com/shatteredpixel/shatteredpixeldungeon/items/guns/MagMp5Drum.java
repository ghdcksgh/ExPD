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
package com.shatteredpixel.shatteredpixeldungeon.items.guns;


//Extract Pixel Dungeon: the MP5's drum of 50, 2x2 cells
public class MagMp5Drum extends MagMp5 {

	@Override public String art()         { return "mp5_50"; }
	@Override public int onGun()          { return 1; }
	@Override public int ergo()           { return -9; }

	@Override
	public int value() { return 40; }

	@Override
	public int capacity() {
		return 50;
	}
}
