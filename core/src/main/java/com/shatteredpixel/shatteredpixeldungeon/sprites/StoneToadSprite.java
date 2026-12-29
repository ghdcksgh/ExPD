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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.StoneToad;
import com.shatteredpixel.shatteredpixeldungeon.effects.ToadTongue;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//Extract Pixel Dungeon: drawn in art/monsters (floor2_anim.js has the frames, floor2_export.html writes the sheet)
public class StoneToadSprite extends MobSprite {

	private final Animation open;

	public StoneToadSprite() {
		super();

		texture( Assets.Sprites.STONE_TOAD );

		TextureFilm frames = new TextureFilm( texture, 24, 18 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 8, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 10, false );
		attack.frames( frames, 6, 7, 7, 8 );

		die = new Animation( 8, false );
		die.frames( frames, 9, 10, 11 );

		//mouth open before the tongue comes
		open = new Animation( 4, true );
		open.frames( frames, 12, 13 );

		zap = new Animation( 12, false );
		zap.frames( frames, 13, 13, 12, 12, 8 );

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		int[] cells = ((StoneToad) ch).warnedCells();
		if (cells != null) turnTo( ch.pos, cells[0] );
		idle();
		WarnedCells.of( ch );
	}

	@Override
	public void idle() {
		if (ch instanceof StoneToad && ((StoneToad) ch).mouthOpen()) play( open );
		else super.idle();
	}

	//done: when the tongue is all the way out
	public void lash( int cell, Callback done ){
		zap( cell );
		PointF from = new PointF( x + (flipHorizontal ? width() - 15 : 15), y + 11 );
		PointF to = DungeonTilemap.tileCenterToWorld( cell );
		to.y -= 3;
		parent.add( new ToadTongue( from, to, done ) );
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == zap) idle();
	}

	//chips of stone
	@Override
	public int blood() {
		return 0xFF8A8378;
	}
}
