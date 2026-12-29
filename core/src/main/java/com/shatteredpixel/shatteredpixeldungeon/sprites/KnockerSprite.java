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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Knocker;
import com.shatteredpixel.shatteredpixeldungeon.effects.KnockLight;
import com.shatteredpixel.shatteredpixeldungeon.effects.RockGleam;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

//Extract Pixel Dungeon: drawn in art/monsters (floor3_pick.js and floor3_anim.js have the frames, floor3_export.html writes the sheet).
// Not to be seen while it is in the rock
public class KnockerSprite extends LightSprite {

	//on its way out of the rock or back into it
	private boolean leaping = false;

	public KnockerSprite() {
		super();

		texture( Assets.Sprites.KNOCKER );

		TextureFilm frames = new TextureFilm( texture, 44, 36 );

		idle = new Animation( 5, true );
		idle.frames( frames, 0, 1, 2, 3 );

		run = new Animation( 8, true );
		run.frames( frames, 4, 5 );

		attack = new Animation( 14, false );
		attack.frames( frames, 6, 6, 7, 8, 8, 9 );

		die = new Animation( 8, false );
		die.frames( frames, 10, 11, 12 );

		shadowWidth = 0.27f;
		shadowHeight = 0.12f;

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		WarnedCells.of( ch );
		RockGleam.of( (Knocker) ch );
		if (((Knocker) ch).knocking()) knock();
	}

	public void knock(){
		KnockLight.of( (Knocker) ch );
	}

	public void leap( int from, int to, final int cell, final Callback done ){
		leaping = true;
		place( from );
		alpha( 0.5f );
		parent.add( new AlphaTweener( this, 1, 0.2f ) );
		play( run );
		jump( from, to, 6, 0.2f, new Callback() {
			@Override
			public void call() {
				leaping = false;
				attack( cell, new Callback() {
					@Override
					public void call() {
						idle();
						done.call();
					}
				} );
			}
		} );
	}

	public void dive( int from, int to, final Callback done ){
		leaping = true;
		play( run );
		parent.add( new AlphaTweener( this, 0.3f, 0.25f ) );
		jump( from, to, 6, 0.25f, new Callback() {
			@Override
			public void call() {
				leaping = false;
				alpha( 1 );
				idle();
				done.call();
			}
		} );
	}

	@Override
	public void update() {
		super.update();
		if (ch instanceof Knocker && ch.isAlive()){
			visible = leaping || !ch.hidden() && Dungeon.level.heroFOV[ch.pos];
		}
	}

	//the game makes every monster in sight visible again whenever the hero takes a step: in the rock that must not show, not
	// even for a moment
	@Override
	public void draw() {
		if (leaping || ch == null || !ch.isAlive() || !ch.hidden()) super.draw();
	}

	//the pick floats in the middle of a larger frame
	@Override
	public PointF worldToCamera( int cell ) {
		return super.worldToCamera( cell ).offset( 0, 2 );
	}

	@Override
	public float bodyX() {
		return x + 14;
	}

	@Override
	public float bodyY() {
		return y + 7;
	}

	@Override
	public float bodyWidth() {
		return 16;
	}
}
