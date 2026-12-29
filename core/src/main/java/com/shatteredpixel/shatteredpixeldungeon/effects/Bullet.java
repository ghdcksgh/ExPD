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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Bullet extends Image {

	//world pixels a second (45 cells), and the longest the streak gets
	//(one array, kept: TextureCache knows the picture by it)
	private static final int[] COLORS = { 0x00FFA040, 0x99FFB450, 0xFFFFF4C8 };
	private static final float SPEED = 45 * 16, LENGTH = 14;

	private final PointF from, dir;
	private final float way;
	private final boolean dust;
	private float gone = 0;
	//over the dark of the night (TestGun.showRound), where no fog hides it: seen only where he sees
	public boolean overNight = false;

	//dust: it stops at a wall or the ground, not in someone
	public Bullet( PointF from, PointF to, boolean dust ){
		super( TextureCache.createGradient( COLORS ) );
		this.from = from;
		this.dust = dust;
		way = (float)Math.max( 0.01, Math.hypot( to.x - from.x, to.y - from.y ) );
		dir = new PointF( (to.x - from.x) / way, (to.y - from.y) / way );
		origin.set( 0, height / 2 );
		angle = (float)Math.toDegrees( Math.atan2( dir.y, dir.x ) );
		stretch();
	}

	//from its tail to its head
	private void stretch(){
		float head = Math.min( gone, way ), tail = Math.max( 0, gone - LENGTH );
		scale.set( Math.max( 0, head - tail ) / width, 1f / height );
		x = from.x + dir.x * tail;
		y = from.y + dir.y * tail - origin.y;
		if (overNight) visible = MuzzleFlash.seenAt( from.x + dir.x * head, from.y + dir.y * head );
	}

	@Override
	public void update() {
		super.update();
		boolean flying = gone < way;
		gone += Game.elapsed * SPEED;
		if (flying && gone >= way && dust){
			Emitter e = GameScene.emitter();
			if (e != null){
				e.pos( from.x + dir.x * way, from.y + dir.y * way );
				back = dir;
				e.burst( DUST, 5 );
			}
		}
		if (gone - LENGTH >= way) killAndErase();
		else stretch();
	}

	//seconds a round takes from one point to another (world)
	public static float time( PointF from, PointF to ){
		return (float)Math.hypot( to.x - from.x, to.y - from.y ) / SPEED;
	}

	public static class Landings {
		private final ArrayList<Float> left = new ArrayList<>();
		private final ArrayList<Callback> what = new ArrayList<>();

		public void add( float time, Callback c ){
			left.add( time );
			what.add( c );
		}

		public void update(){
			for (int i = 0; i < left.size(); i++) left.set( i, left.get( i ) - Game.elapsed );
			for (int i = 0; i < left.size(); i++){
				if (left.get( i ) <= 0){
					left.remove( i );
					what.remove( i-- ).call();
				}
			}
		}

		public boolean isEmpty(){
			return left.isEmpty();
		}

		public void clear(){
			left.clear();
			what.clear();
		}
	}

	//the way the round came, for the dust it throws up
	private static PointF back = new PointF( 1, 0 );

	private static final Emitter.Factory DUST = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((Dust)emitter.recycle( Dust.class )).reset( x, y, index );
		}
	};

	public static class Dust extends PixelParticle.Shrinking {
		public void reset( float x, float y, int index ){
			revive();
			this.x = x;
			this.y = y;
			//one spark, the rest dust
			color( index == 0 ? 0xFFD880 : index % 2 == 0 ? 0xB4ADA0 : 0x8C867C );
			size = index == 0 ? 1.5f : Random.Float( 1f, 2f );
			left = lifespan = Random.Float( 0.2f, 0.4f );
			float s = Random.Float( 12, 30 );
			speed.set( -back.x * s + Random.Float( -14, 14 ), -back.y * s + Random.Float( -22, 4 ) );
			acc.set( 0, 90 );
		}
	}
}
