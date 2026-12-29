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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
import com.watabou.noosa.TextureFilm;

public class MutantSprite extends MobSprite {

	private static final int COLS = 256 / 12;

	public MutantSprite() {
		super();
		dress( 0 );
	}

	@Override
	public void link( Char ch ) {
		if (ch instanceof Mutant) dress( ((Mutant) ch).clothes );
		super.link( ch );
	}

	private void dress( int clothes ){
		texture( "sprites/mutant.png" );
		TextureFilm frames = new TextureFilm( texture, 12, 14 );
		int o = clothes * COLS;

		idle = new Animation( 2, true );
		idle.frames( frames, o, o, o, o + 1 );

		run = new Animation( 12, true );
		run.frames( frames, o + 2, o + 3, o + 4, o + 5, o + 6, o + 7 );

		attack = new Animation( 12, false );
		attack.frames( frames, o, o + 8, o + 9 );

		die = new Animation( 15, false );
		die.frames( frames, o, o + 10, o + 11, o + 12, o + 13 );

		play( idle );
	}
}
