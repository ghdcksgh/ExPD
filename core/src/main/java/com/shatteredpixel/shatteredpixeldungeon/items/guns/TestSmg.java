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

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//Extract Pixel Dungeon: TEMPORARY submachine gun for the shooting range. Fast and light: little recoil up, but much
// sideways (horizontalRecoil), at random: short bursts are the answer.
// Placeholder picture: the spirit bow.
public class TestSmg extends TestGun {

	{
		image = ItemSpriteSheet.SPIRIT_BOW;
	}

	@Override public int damage()      { return 7; }
	@Override public int baseSure()        { return 3; }
	@Override public Family family()   { return Family.SMG; }
	@Override public int rpm()         { return 900; }
	@Override public int baseErgonomics()  { return 70; }
	@Override public int baseAccuracy()    { return 45; }
	@Override public int baseNoise()       { return 8; }
	@Override public float holdTime()  { return 0.2f; }
	@Override public float baseVertical()   { return 0.1f; }
	@Override public float baseHorizontal() { return 0.35f; }
	@Override public int watchRounds() { return 2; }
}
