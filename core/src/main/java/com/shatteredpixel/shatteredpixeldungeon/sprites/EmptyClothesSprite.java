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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

//Extract Pixel Dungeon: drawn in art/monsters (anim.js has the frames, export.html writes the sheet)
public class EmptyClothesSprite extends MobSprite {

	public EmptyClothesSprite() {
		super();

		texture( Assets.Sprites.EMPTY_CLOTHES );

		TextureFilm frames = new TextureFilm( texture, 20, 18 );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 1, 2, 1 );

		run = new Animation( 6, true );
		run.frames( frames, 3, 4, 5, 6 );

		attack = new Animation( 10, false );
		attack.frames( frames, 7, 7, 8, 8, 9, 0 );

		die = new Animation( 6, false );
		die.frames( frames, 10, 11, 12 );

		play( idle );
	}

	//scraps of cloth instead of blood
	@Override
	public int blood() {
		return 0xFF62758A;
	}
}
