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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Extract Pixel Dungeon: what an M18 leaves: a round cloud of smoke, CELLS of them within a turn, that stands for LASTS turns and then thins from its rim. Nobody sees through it, only the cell beside him when he is in it
// himself or beside it; rounds go through as if it were not there (Tactics.los, Level.updateFieldOfView). Walls stop it. As a burning grenade it is not kept in a save
public class Smoke extends Actor {

	//(rim: the cells within this far of its middle, straight across: 21 of them)
	private static final float RIM = 2.3f, CORE = 1.5f;
	public static final int LASTS = 15;
	private static final int THINS = 2;

	private static final java.util.List<Smoke> all = new java.util.concurrent.CopyOnWriteArrayList<>();

	public final int cell;
	private volatile ArrayList<Integer> cells = new ArrayList<>();
	private int age = 0;
	private Cloud cloud;

	{
		//before the hero, when it is his turn at the same moment
		actPriority = HERO_PRIO + 1;
	}

	private Smoke( int cell ){ this.cell = cell; }

	public static void at( int cell ){
		Smoke s = new Smoke( cell );
		all.add( s );
		s.spread( CORE );
		Actor.addDelayed( s, TICK );
		Game.runOnRenderThread( () -> GameScene.effectOverFog( s.cloud = s.new Cloud() ) );
		changed();
	}

	//the cells it would fill, going off there
	public static boolean fills( int at, int cell ){
		return near( at, cell, RIM ) && (at == cell || TestGun.lineClear( at, cell )) && !Dungeon.level.solid[cell];
	}

	private static boolean near( int at, int cell, float far ){
		int w = Dungeon.level.width(), dx = at % w - cell % w, dy = at / w - cell / w;
		return dx * dx + dy * dy <= far * far;
	}

	//over open floor from its middle, round corners only as far as it is wide
	private void spread( float far ){
		Level l = Dungeon.level;
		ArrayList<Integer> cells = new ArrayList<>();
		cells.add( cell );
		for (int i = 0; i < cells.size(); i++) for (int n : PathFinder.NEIGHBOURS4){
			int c = cells.get( i ) + n;
			if (c < 0 || c >= l.length() || cells.contains( c ) || !near( cell, c, far ) || l.losBlocking[c] || l.glassShut( c )) continue;
			cells.add( c );
		}
		this.cells = cells;
	}

	private static void changed(){
		Tactics.changed();
		Dungeon.observe();
	}

	@Override
	protected boolean act() {
		age++;
		if (age >= LASTS){
			all.remove( this );
			Actor.remove( this );
			changed();
			return true;
		}
		spread( age > LASTS - THINS ? CORE : RIM );
		changed();
		spend( TICK );
		return true;
	}

	public static void clearAll(){ all.clear(); }

	public static boolean any(){ return !all.isEmpty(); }

	public static boolean in( int cell ){
		for (Smoke s : all) if (s.cells.contains( cell )) return true;
		return false;
	}

	//is there smoke between them. Side by side they see each other in the thick of it
	public static boolean between( int a, int b ){
		if (all.isEmpty() || Dungeon.level.distance( a, b ) <= 1) return false;
		if (in( a ) || in( b )) return true;
		int w = Dungeon.level.width(), n = 2 * Dungeon.level.distance( a, b );
		float ax = a % w, ay = a / w, dx = b % w - ax, dy = b / w - ay;
		for (int i = 1; i < n; i++) if (in( Math.round( ax + dx * i / n ) + w * Math.round( ay + dy * i / n ) )) return true;
		return false;
	}

	//walls and smoke: what his field of view is cast against
	public static boolean[] thicken( boolean[] blocking, boolean[] into ){
		if (blocking != into) System.arraycopy( blocking, 0, into, 0, into.length );
		for (Smoke s : all) for (int c : s.cells) into[c] = true;
		return into;
	}

	//(what he sees of the cloud is its outside, not who is in it)
	public static void veil( int from, boolean[] fieldOfView ){
		for (Smoke s : all) for (int c : s.cells) if (Dungeon.level.distance( from, c ) > 1) fieldOfView[c] = false;
	}

	//---- how it looks: one body of smoke, not many: the puffs on its cells run into each other, and the light from the upper left falls on all of it. Slowly rolling, some pictures a second

	private static final int[] TONES = { 0xE9EAE6, 0xDADCD9, 0xC9CCCB, 0xB7BBBC, 0xA5A9AC };
	//(so many pixels round its middle; how wide a puff is)
	private static final int HALF = 60;
	private static final float PUFF = 15f, EDGE = 0.16f, FRAME = 0.14f;

	private class Cloud extends Image {

		private class Puff { int cell; float in, ox, oy, turns, size; }

		private final ArrayList<Puff> puffs = new ArrayList<>();
		private final Pixmap map = new Pixmap( 2 * HALF, 2 * HALF, Pixmap.Format.RGBA8888 );
		private final SmartTexture look = new SmartTexture( map );
		private final float[] thick = new float[(2 * HALF + 4) * (2 * HALF + 4)];
		private float t = Random.Float( 9 ), next = 0;

		private Cloud(){
			super();
			map.setBlending( Pixmap.Blending.None );
			texture( look );
			int w = Dungeon.level.width(), S = DungeonTilemap.SIZE;
			x = (cell % w + .5f) * S - HALF;
			y = (cell / w + .5f) * S - HALF - 2;
			paint();
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			boolean alive = all.contains( Smoke.this );
			ArrayList<Integer> now = alive ? cells : new ArrayList<Integer>();
			next:
			for (int c : now){
				for (Puff f : puffs) if (f.cell == c) continue next;
				Puff f = new Puff();
				f.cell = c;
				f.ox = Random.Float( -3, 3 );
				f.oy = Random.Float( -3, 3 );
				f.turns = Random.Float( 6.28f );
				f.size = Random.Float( .85f, 1.15f );
				puffs.add( f );
			}
			for (Puff f : puffs.toArray( new Puff[0] )){
				f.in = Math.min( 1, f.in + Game.elapsed * (now.contains( f.cell ) ? 1.5f : -.9f) );
				if (f.in <= 0) puffs.remove( f );
			}
			if (!alive && puffs.isEmpty()){
				killAndErase();
				look.delete();
				return;
			}
			if ((next -= Game.elapsed) > 0) return;
			next = FRAME;
			paint();
		}

		private void paint(){
			int w = Dungeon.level.width(), S = DungeonTilemap.SIZE, me = Dungeon.hero.pos, n = 2 * HALF + 4;
			int mx = cell % w, my = cell / w;
			java.util.Arrays.fill( thick, 0 );
			for (Puff f : puffs){
				//(what he cannot see of it is not there)
				if (Dungeon.level.distance( me, f.cell ) > 1 && !(Tactics.inSight( me, f.cell, Tactics.range() ) && TestGun.lineClear( me, f.cell ))) continue;
				float k = .5f + .5f * f.in, r = PUFF * f.size * (.6f + .4f * f.in);
				float px = HALF + 2 + (f.cell % w - mx) * S * k + f.ox + 1.6f * (float) Math.sin( t * .6f + f.turns ), py = HALF + 2 + (f.cell / w - my) * S * k + f.oy + 1.4f * (float) Math.cos( t * .5f + f.turns * 2 );
				for (int y = Math.max( 0, (int) (py - r) ); y <= Math.min( n - 1, py + r ); y++) for (int x = Math.max( 0, (int) (px - r) ); x <= Math.min( n - 1, px + r ); x++){
					float d = ((x - px) * (x - px) + (y - py) * (y - py)) / (r * r);
					if (d < 1) thick[y * n + x] += (1 - d) * (1 - d) * f.in;
				}
			}
			float hx = HALF + (me % w - mx) * S, hy = HALF + (me / w - my) * S;
			for (int y = 0; y < 2 * HALF; y++) for (int x = 0; x < 2 * HALF; x++){
				int i = (y + 2) * n + x + 2;
				int c = 0;
				if (thick[i] > EDGE){
					//(how it slopes toward the light; dimmer at its lower rim)
					float lit = thick[i + 2 + 2 * n] - thick[i - 2 - 2 * n];
					int tone = Math.max( 0, Math.min( TONES.length - 1, Math.round( 1.7f - 3.4f * lit + (thick[i] < .4f ? .5f : 0) ) ) );
					//(thin about him, so that he sees himself)
					double d = Math.hypot( x - hx, y - hy ) + 7 * (thick[i] - .9f);
					c = TONES[tone] << 8 | (d < 10 ? 0x40 : d > 24 ? 0xF0 : 0x40 + 0x2C * (int) ((d - 6) / 4.5));
				}
				map.drawPixel( x, y, c );
			}
			look.bitmap( map );
		}
	}
}
