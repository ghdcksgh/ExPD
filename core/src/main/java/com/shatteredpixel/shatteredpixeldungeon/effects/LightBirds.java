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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class LightBirds extends Group {

	//where the birds of a level sit and which have gone; the level keeps and saves it
	public static class Perches {
		//per bird: left and top of its picture in pixels, whether it looks left, whether it flies off instead of going out
		public int[] at = new int[0];
		public boolean[] gone = new boolean[0];

		public void add( int x, int y, boolean flip, boolean flies ){
			int n = gone.length;
			int[] a = new int[(n+1)*4];
			System.arraycopy( at, 0, a, 0, at.length );
			a[n*4] = x; a[n*4+1] = y; a[n*4+2] = flip ? 1 : 0; a[n*4+3] = flies ? 1 : 0;
			at = a;
			boolean[] g = new boolean[n+1];
			System.arraycopy( gone, 0, g, 0, n );
			gone = g;
		}

		//a bird whose feet stand on this spot (pixels): the middle of its feet and the row they stand on
		public void sitAt( float feetX, float feetY, boolean flies ){
			add( Math.round( feetX ) - 7, Math.round( feetY ) - FEET, Random.Int( 2 ) == 0, flies );
		}

		public int size(){
			return gone.length;
		}

		public int left(){
			int n = 0;
			for (boolean g : gone) if (!g) n++;
			return n;
		}

		public void store( Bundle b, String key ){
			b.put( key, at );
			b.put( key + "_gone", gone );
		}

		public static Perches restore( Bundle b, String key ){
			Perches p = new Perches();
			if (b.contains( key )){
				p.at = b.getIntArray( key );
				p.gone = b.getBooleanArray( key + "_gone" );
			}
			return p;
		}
	}

	//the lowest row of the bird's feet in its frame
	public static final int FEET = 13;
	//this close (cells) and a bird goes
	public static final int NEAR = 2;
	private static final float FLY_SPEED = 70; //pixels a second, flying off

	private final Perches perches;
	//where those that fly off go (the hollow), or null: then all go out where they sit
	public PointF to;
	//now and then one flies past toward 'to' (floor 3, while the canary sleeps)
	public boolean passers;
	private float nextPass;

	public LightBirds( Perches perches, PointF to, boolean passers ){
		this.perches = perches;
		this.to = to;
		this.passers = passers;
		for (int i = 0; i < perches.size(); i++) if (!perches.gone[i]) add( new Bird( i ) );
		nextPass = Random.Float( 6, 12 );
	}

	@Override
	public void update() {
		super.update();
		if (!passers || to == null) return;
		Hero h = Dungeon.hero;
		if (h == null || h.sprite == null) return;
		PointF me = h.sprite.center();
		//not over the hollow itself: there they already circle
		if (Math.hypot( me.x - to.x, me.y - to.y ) < 150) return;
		nextPass -= Game.elapsed;
		if (nextPass > 0) return;
		nextPass = Random.Float( 18, 35 );
		//from somewhere beside the hero, on the side away from the hollow, over the hero toward it
		double toward = Math.atan2( to.y - me.y, to.x - me.x ), a = toward + Math.PI + Random.Float( -1.1f, 1.1f );
		PointF from = new PointF( me.x + (float) Math.cos( a ) * 90, me.y + (float) Math.sin( a ) * 70 - 20 );
		float far = (float) Math.hypot( to.x - from.x, to.y - from.y );
		BirdFlock.travel( from, to, Random.Int( 3 ) == 0 ? 2 : 1, far / FLY_SPEED, null );
	}

	private class Bird extends Image {
		final int i;
		float t, blinkAt;
		boolean leaving = false;

		Bird( int i ){
			super( Assets.Sprites.LIGHT_BIRD );
			this.i = i;
			frame( BirdFlock.film().get( 0 ) );
			x = perches.at[i*4];
			y = perches.at[i*4+1];
			flipHorizontal = perches.at[i*4+2] == 1;
			blinkAt = Random.Float( 1, 4 );
		}

		int cell(){
			int w = Dungeon.level.width();
			return (int) ((y + FEET) / 16) * w + (int) ((x + 7) / 16);
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			if (leaving){
				int f = 4 + (int) (t * 12);
				if (f > 9) killAndErase();
				else frame( BirdFlock.film().get( f ) );
				return;
			}
			if (t >= blinkAt){
				frame( BirdFlock.film().get( 1 ) );
				if (t >= blinkAt + 0.15f){
					frame( BirdFlock.film().get( 0 ) );
					t = 0;
					blinkAt = Random.Float( 1.5f, 5 );
				}
			}
			Hero h = Dungeon.hero;
			if (h != null && Dungeon.level != null && Dungeon.level.distance( h.pos, cell() ) <= NEAR) go();
		}

		void go(){
			perches.gone[i] = true;
			if (perches.at[i*4+3] == 1 && to != null){
				PointF from = new PointF( x + 8, y + 8 );
				float far = (float) Math.hypot( to.x - from.x, to.y - from.y );
				BirdFlock.one( from, to, far / FLY_SPEED );
				killAndErase();
			} else {
				leaving = true;
				t = 0;
				frame( BirdFlock.film().get( 4 ) );
			}
		}
	}
}
