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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.LightDrop;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

//Extract Pixel Dungeon: drawn in art/monsters (floor3_anim.js has the frames, floor3_export.html writes the sheet)
public class LightDropSprite extends LightSprite {

	private final Animation swell, fade;

	public LightDropSprite() {
		super();

		texture( Assets.Sprites.LIGHT_DROP );

		TextureFilm frames = new TextureFilm( texture, 32, 32 );

		idle = new Animation( 4, true );
		idle.frames( frames, 0, 1, 2, 3 );

		run = idle.clone();
		attack = idle.clone();

		swell = new Animation( 6, true );
		swell.frames( frames, 4, 5, 6, 7, 6, 7 );

		die = new Animation( 14, false );
		die.frames( frames, 8, 9, 10, 11 );

		fade = new Animation( 14, false );
		fade.frames( frames, 0 );

		shadowWidth = 0.3f;
		shadowHeight = 0.12f;

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		WarnedCells.of( ch );
		idle();
	}

	@Override
	public void idle() {
		if (ch instanceof LightDrop && ((LightDrop) ch).swollen()) play( swell );
		else super.idle();
	}

	//killed before it burst: it only fades
	@Override
	public void die() {
		if (ch instanceof LightDrop && !((LightDrop) ch).bursting()) die = fade;
		super.die();
	}

	//the drop floats in the middle of a larger frame
	@Override
	public PointF worldToCamera( int cell ) {
		return super.worldToCamera( cell ).offset( 0, 4 );
	}

	@Override
	public float bodyX() {
		return x + 9;
	}

	@Override
	public float bodyY() {
		return y + (curAnim == swell ? 9 : 12);
	}

	@Override
	public float bodyWidth() {
		return 14;
	}
}
