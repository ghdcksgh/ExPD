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

//Extract Pixel Dungeon: a 12 gauge shell of buckshot: eight pellets, each its own way (RecoilAim)
public class Ammo12 extends Ammo {

	{
		image = ItemSpriteSheet.AMMO_12;
	}

	@Override
	public int roubles() { return 200; }

	@Override
	public float penetration() { return 3; }

	@Override
	public float armorDamage() { return 0.26f; }

	@Override
	public int damage() { return 5; }

	@Override
	public int pellets() { return 8; }
}
