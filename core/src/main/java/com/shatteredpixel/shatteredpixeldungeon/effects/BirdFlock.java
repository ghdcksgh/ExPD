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
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class BirdFlock extends Group {

	public static final int SIZE = 16;
	private static TextureFilm film;

	public static TextureFilm film(){
		if (film == null) film = new TextureFilm( Assets.Sprites.LIGHT_BIRD, SIZE, SIZE );
		return film;
	}

	private static final int TRAVEL = 0, CIRCLE = 1, AWAY = 2;

	private class Bird extends Image {
		int kind;
		float t, dur, delay, flap;
		//from, the bend of the way, to
		float ax, ay, bx, by, cx, cy;
		//circling: middle, radii, angle, speed
		float mx, my, rx, ry, ang, spin;
		float lastX;
		boolean done;

		Bird(){
			super( Assets.Sprites.LIGHT_BIRD );
			frame( film().get( 2 ) );
			origin.set( SIZE/2f, SIZE/2f );
			flap = Random.Float( 1 );
		}

		void at( float px, float py ){
			flipHorizontal = px < lastX - 0.01f || (px == lastX && flipHorizontal);
			lastX = px;
			x = px - SIZE/2f;
			y = py - SIZE/2f;
		}

		@Override
		public void update() {
			super.update();
			if (done) return;
			t += Game.elapsed;
			frame( film().get( 2 + (int)((t + flap) * 9) % 2 ) );
			if (kind == CIRCLE){
				ang += spin * Game.elapsed;
				at( mx + (float)Math.cos( ang )*rx, my + (float)Math.sin( ang )*ry - 6 );
				alpha( Math.min( 1, t*2 ) );
				return;
			}
			float u = (t - delay) / dur;
			if (u < 0){
				visible = kind != TRAVEL || delay <= 0;
				return;
			}
			visible = true;
			if (u >= 1){
				done = true;
				visible = false;
				left--;
				if (left == 0) finished();
				return;
			}
			float v = kind == AWAY ? u : u*u*(3 - 2*u);
			float q = 1 - v;
			at( q*q*ax + 2*q*v*bx + v*v*cx, q*q*ay + 2*q*v*by + v*v*cy );
			alpha( kind == AWAY ? 1 - u*u : u > 0.8f ? (1 - u) * 5 : 1 );
		}
	}

	private int left = 0;
	private Callback then;

	private BirdFlock(){
	}

	private static BirdFlock make(){
		BirdFlock f = new BirdFlock();
		GameScene.addEffects( f );
		return f;
	}

	private void finished(){
		if (then != null){
			Callback c = then;
			then = null;
			c.call();
		}
		killAndErase();
	}

	private Bird bird(){
		Bird b = new Bird();
		add( b );
		left++;
		return b;
	}

	//n birds fly from one place to another and go out there; then is called when the last has arrived
	public static BirdFlock travel( PointF from, PointF to, int n, float time, Callback then ){
		BirdFlock f = make();
		f.then = then;
		for (int i = 0; i < n; i++) f.way( f.bird(), from.x + Random.Float( -14, 14 ), from.y + Random.Float( -12, 10 ),
				to.x + Random.Float( -6, 6 ), to.y + Random.Float( -6, 4 ), time * Random.Float( 0.75f, 1f ), Random.Float( 0, time*0.15f ) );
		return f;
	}

	private void way( Bird b, float x0, float y0, float x1, float y1, float time, float delay ){
		b.kind = TRAVEL;
		b.ax = x0; b.ay = y0;
		b.cx = x1; b.cy = y1;
		//a bend to one side and upwards, so the way is never a straight line
		float dx = x1 - x0, dy = y1 - y0, side = Random.Float( -0.35f, 0.35f );
		b.bx = (x0 + x1)/2 - dy*side;
		b.by = (y0 + y1)/2 + dx*side - Random.Float( 8, 24 );
		b.dur = Math.max( 0.2f, time );
		b.delay = delay;
		b.lastX = x0;
		b.at( x0, y0 );
		b.visible = delay <= 0;
	}

	//n birds circle round a place until gather or scatter is called
	public static BirdFlock circle( PointF middle, float rx, float ry, int n ){
		BirdFlock f = make();
		for (int i = 0; i < n; i++){
			Bird b = f.bird();
			b.kind = CIRCLE;
			b.mx = middle.x;
			b.my = middle.y + Random.Float( -8, 8 );
			b.rx = rx * Random.Float( 0.7f, 1.1f );
			b.ry = ry * Random.Float( 0.7f, 1.1f );
			b.ang = i * 6.2832f / n + Random.Float( -0.3f, 0.3f );
			b.spin = Random.Float( 0.9f, 1.4f );
			b.at( b.mx + (float)Math.cos( b.ang )*b.rx, b.my + (float)Math.sin( b.ang )*b.ry );
		}
		return f;
	}

	//the circling birds fly into one place and go out there, one after another
	public void gather( PointF to, float time, Callback then ){
		this.then = then;
		int i = 0;
		for (Object o : members.toArray()){
			if (!(o instanceof Bird) || ((Bird) o).done) continue;
			Bird b = (Bird) o;
			b.t = 0;
			way( b, b.x + SIZE/2f, b.y + SIZE/2f, to.x + Random.Float( -4, 4 ), to.y + Random.Float( -4, 4 ), time * Random.Float( 0.6f, 1f ), i++ * time * 0.12f );
			b.visible = true;
		}
		if (left == 0) finished();
	}

	public static BirdFlock one( PointF from, PointF to, float time ){
		BirdFlock f = make();
		f.way( f.bird(), from.x, from.y, to.x + Random.Float( -6, 6 ), to.y + Random.Float( -6, 4 ), time, 0 );
		return f;
	}

	//all birds fly off in every direction and fade
	public static BirdFlock away( PointF from, int n, Callback then ){
		BirdFlock f = make();
		f.then = then;
		for (int i = 0; i < n; i++){
			Bird b = f.bird();
			float a = Random.Float( 6.2832f ), r = Random.Float( 70, 130 );
			f.way( b, from.x + Random.Float( -16, 16 ), from.y + Random.Float( -14, 10 ),
					from.x + (float)Math.cos( a )*r, from.y + (float)Math.sin( a )*r*0.7f - 30, Random.Float( 1.1f, 1.8f ), Random.Float( 0, 0.25f ) );
			b.kind = AWAY;
		}
		return f;
	}

	//the whole flock goes out at once, without flying anywhere (when the floor is left)
	public void fadeOut(){
		then = null;
		killAndErase();
	}
}
