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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;

public class StandInRifle extends MagGun {

	{
		image = ItemSpriteSheet.AK74M;
	}

	@Override public int damage()      { return 10; }
	@Override public int baseSure()        { return 5; }
	@Override public Family family()   { return Family.ASSAULT_RIFLE; }
	@Override public int rpm()         { return 650; }
	@Override public int baseErgonomics()  { return 50; }
	@Override public int baseAccuracy()    { return 50; }
	@Override public int baseNoise()       { return 10; }
	@Override public float holdTime()  { return 0.3f; }
	@Override public float baseVertical()   { return 0.3f; }
	@Override public float baseHorizontal() { return 0.15f; }

	@Override
	public Class<? extends Magazine> magazine() {
		return StandInMag.class;
	}

	@Override
	public int gridW() { return 3; }

	@Override
	public int gridH() { return 1; }

	@Override
	public Image gridIcon() {
		return new Image( Assets.Sprites.GUNS_INV, 0, 0, 48, 16 );
	}

	@Override
	public void playShot() {
		playRound( 0, 1 );
	}

	@Override
	public void playRound( int i, int n ) {
		playRifle( i, n );
	}
}
