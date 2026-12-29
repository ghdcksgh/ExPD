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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Overseer;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.DirtParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//Extract Pixel Dungeon: drawn in art/monsters (overseer_anim.js has the frames, overseer_motion.html writes the sheet).
// The frames leave room for the pickaxe on all sides, also on the ground in front: the body is 13 columns in the middle and
// stands BELOW pixels above the lower edge.
// Blows are drawn for five ways: beside, in front to the side, in front, behind to the side, behind. The frame is turned over
// for the left.
public class OverseerSprite extends MobSprite {

	private static final int W = 50, H = 48, BELOW = 12;
	//where the pickaxe goes into the ground, in the frame
	private static final int[][] TIP = { {43, 33}, {38, 43}, {25, 44}, {39, 19}, {30, 17} };

	private final Animation raise, slam, wind, spin, blow;
	private final Animation[] hits = new Animation[5], down = new Animation[5], stuck = new Animation[5];

	public OverseerSprite() {
		super();

		texture( Assets.Sprites.OVERSEER );

		TextureFilm frames = new TextureFilm( texture, W, H );

		idle = new Animation( 3, true );
		idle.frames( frames, 0, 1, 2, 1 );

		run = new Animation( 7, true );
		run.frames( frames, 3, 4, 5, 6 );

		for (int d = 0; d < 5; d++){
			hits[d] = new Animation( 14, false );
			hits[d].frames( frames, 7, 7, 8, 9+d, 9+d, 9+d );

			down[d] = new Animation( 8, false );
			down[d].frames( frames, 18+d, 18+d, 23+2*d );

			stuck[d] = new Animation( 3, true );
			stuck[d].frames( frames, 23+2*d, 23+2*d, 24+2*d );
		}
		attack = hits[0];

		raise = new Animation( 4, true );
		raise.frames( frames, 14, 15 );

		//up to the moment it meets the ground
		slam = new Animation( 14, false );
		slam.frames( frames, 16, 16, 16, 17 );

		wind = new Animation( 4, true );
		wind.frames( frames, 33, 34 );

		spin = new Animation( 24, false );
		spin.frames( frames, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46 );

		blow = new Animation( 5, true );
		blow.frames( frames, 47, 48 );

		die = new Animation( 6, false );
		die.frames( frames, 49, 50, 51 );

		//the shadow belongs under its feet, not at the lower edge
		shadowOffset = 0.25f - BELOW * (1 - shadowHeight);

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		Overseer o = (Overseer) ch;
		if (o.aim() != -1 && (o.warnedCells() != null || o.isStuck())) turnTo( ch.pos, o.aim() );
		idle();
		WarnedCells.of( ch );
	}

	//which of the five ways this cell lies
	private int way( int cell ){
		int w = Dungeon.level.width(), dx = cell % w - ch.pos % w, dy = cell / w - ch.pos / w;
		if (dy == 0) return 0;
		return dy > 0 ? (dx == 0 ? 2 : 1) : (dx == 0 ? 4 : 3);
	}

	@Override
	public void idle() {
		if (!(ch instanceof Overseer)){
			super.idle();
			return;
		}
		Overseer o = (Overseer) ch;
		play( o.raising() ? raise : o.winding() ? wind : o.isStuck() && o.aim() != -1 ? stuck[way( o.aim() )] : o.whistling() ? blow : idle );
	}

	@Override
	public synchronized void attack( int cell, Callback callback ) {
		attack = hits[way( cell )];
		super.attack( cell, callback );
	}

	//calls back at the moment the pickaxe meets the ground
	public synchronized void slam( int cell, Callback done ){
		animCallback = done;
		turnTo( ch.pos, cell );
		play( slam );
	}

	public synchronized void landed( int cell ){
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
			}
		};
		play( down[way( cell )] );
	}

	//earth flies up where the pickaxe went in
	public void dig( int cell ){
		int[] tip = TIP[way( cell )];
		PointF at = worldToCamera( ch.pos );
		at.offset( flipHorizontal ? W - tip[0] : tip[0], tip[1] );
		Emitter e = GameScene.emitter();
		if (e == null) return;
		e.pos( at.x - 2, at.y - 1, 4, 2 );
		e.burst( DirtParticle.CHIPS, 14 );
		Emitter h = GameScene.emitter();
		h.pos( at.x - 6, at.y - 3, 12, 4 );
		h.burst( DirtParticle.HAZE, 12 );
	}

	public synchronized void spin( Callback done ){
		animCallback = done;
		play( spin );
	}

	@Override
	public PointF worldToCamera( int cell ) {
		return super.worldToCamera( cell ).offset( 0, BELOW );
	}

	//the health bar and the signs over its head belong to the body, not to the wide frame
	@Override
	public float bodyX() {
		return x + 16;
	}

	@Override
	public float bodyY() {
		return y + 13;
	}

	@Override
	public float bodyWidth() {
		return 18;
	}

	//scraps of cloth instead of blood
	@Override
	public int blood() {
		return 0xFF4A5C78;
	}
}
