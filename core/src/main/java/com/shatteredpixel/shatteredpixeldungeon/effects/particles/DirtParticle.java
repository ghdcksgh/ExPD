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
package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Random;

public class DirtParticle extends PixelParticle {

	public static final Emitter.Factory CHIPS = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((DirtParticle) emitter.recycle( DirtParticle.class )).chip( x, y );
		}
	};

	public static final Emitter.Factory HAZE = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((DirtParticle) emitter.recycle( DirtParticle.class )).haze( x, y );
		}
	};

	private static final int[] EARTH = { 0x8F8177, 0x6D6059, 0x4A4046, 0xA39586 };
	private static final int[] DUST = { 0xA59A90, 0x8E837B, 0x7A706B };

	private boolean haze;

	private void chip( float x, float y ){
		revive();
		haze = false;
		this.x = x;
		this.y = y;
		color( EARTH[Random.Int( EARTH.length )] );
		size( Random.Int( 3 ) == 0 ? 2 : 1 );
		speed.set( Random.Float( -34, 34 ), Random.Float( -62, -26 ) );
		acc.set( 0, 190 );
		//back on the ground
		left = lifespan = -speed.y / acc.y * 2 + 0.06f;
	}

	private void haze( float x, float y ){
		revive();
		haze = true;
		this.x = x;
		this.y = y;
		color( DUST[Random.Int( DUST.length )] );
		size( Random.Int( 2, 5 ) );
		speed.set( Random.Float( -20, 20 ), Random.Float( -7, 1 ) );
		acc.set( -speed.x * 1.1f, 0 );
		left = lifespan = Random.Float( 0.45f, 0.8f );
	}

	@Override
	public void update() {
		super.update();
		float p = left / lifespan;
		am = haze ? 0.42f * p : Math.min( 1, p * 4 );
	}
}
