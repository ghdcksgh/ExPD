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

//Extract Pixel Dungeon: a strip of ten rounds for the SKS. It never stays in the gun: its rounds are pushed down into it (InnerGun.reload)
public class ClipSks extends Magazine {

	{
		image = ItemSpriteSheet.CLIP_SKS;
	}

	@Override
	public int value() { return 6; }

	@Override
	public int capacity() {
		return 10;
	}

	@Override
	public Class<? extends Ammo> ammo() {
		return Ammo762.class;
	}

	@Override
	public float stepDelay() {
		return 0.13f * roundsPerTurn();
	}

	@Override
	public void playRounds( int n, boolean in ) {
		Mag9.playRounds( n, in, 0.13f, 0.9f );
	}

	@Override
	public int image() {
		return fillLevel() == 3 ? ItemSpriteSheet.CLIP_SKS : ItemSpriteSheet.CLIP_SKS_LESS + 2 - fillLevel();
	}

	@Override
	public int gridW() { return 2; }

	@Override
	public Image gridIcon() {
		return new Image( Assets.Sprites.GUNS_INV, 96 + 32 * (3 - fillLevel()), 16, 32, 16 );
	}
}
