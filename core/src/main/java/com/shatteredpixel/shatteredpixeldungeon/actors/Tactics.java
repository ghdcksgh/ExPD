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
package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.HashSet;

public class Tactics {

	//---- line of sight, the one rule for seeing and shooting ----
	// The game's own sight (ShadowCaster) is not quite two-way near wall corners: a can see b while b cannot see a.
	// Here a and b see each other if either one's sight reaches the other, and a round goes from one to the other
	// exactly when they see each other. So: what you see you can hit, and what can hit you can be seen, both ways.
	// Walls are taken as they are when first asked on a level, and anew once one of them changes: a door that opens or shuts (wallsMoved).

	private static Level losLevel;
	private static boolean[][] losNear, losFar;

	public static synchronized void wallsMoved( Level l ){
		if (losLevel == l) losLevel = null;
	}

	private static boolean[] whole;

	private static synchronized boolean shadow( int cell, int at, boolean far ){
		Level l = Dungeon.level;
		int w = l.width(), r = far ? ShadowCaster.MAX_DISTANCE : SIGHT, side = 2 * r + 1;
		int dx = at % w - cell % w + r, dy = at / w - cell / w + r;
		if (dx < 0 || dy < 0 || dx >= side || dy >= side) return false;
		if (losLevel != l || losNear == null || losNear.length != l.length()){
			losLevel = l;
			losNear = new boolean[l.length()][];
			losFar = new boolean[l.length()][];
		}
		boolean[][] cache = far ? losFar : losNear;
		if (cache[cell] == null){
			if (whole == null || whole.length != l.length()) whole = new boolean[l.length()];
			ShadowCaster.castShadow( cell % w, cell / w, w, whole, l.losBlocking, r );
			boolean[] seen = new boolean[side * side];
			for (int y = 0; y < side; y++) for (int x = 0; x < side; x++){
				int mx = cell % w + x - r, my = cell / w + y - r;
				if (mx >= 0 && my >= 0 && mx < w && my < l.height()) seen[x + side * y] = whole[mx + w * my];
			}
			cache[cell] = seen;
		}
		return cache[cell][dx + side * dy];
	}

	//do a and b see each other (and so can shoot each other)
	public static boolean los( int a, int b ){
		return !com.shatteredpixel.shatteredpixeldungeon.scenes.Smoke.between( a, b ) && open( a, b );
	}

	//the same for a round, which goes through smoke
	private static boolean open( int a, int b ){
		if (a == b) return true;
		Level l = Dungeon.level;
		if (l == null || a < 0 || b < 0 || a >= l.length() || b >= l.length()) return false;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.blocks( a, b )) return false;
		if (l.losBlocking[a] && !upOnWall( a ) || l.losBlocking[b] && !upOnWall( b )) return false;
		// height: down in the construction pit one sees, and is seen by, only those at its edge
		if (l.heightBlocks( a, b )) return false;
		//(over garden walls too, from a window: the line alone)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( a ) != null || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( b ) != null) return TestGun.lineClear( a, b );
		//(as far off as only a scope shows: the line alone)
		if (!inSight( a, b, ShadowCaster.MAX_DISTANCE )) return TestGun.lineClear( a, b );
		boolean far = !inSight( a, b );
		// and the straight line between them clears the walls (TestGun.lineClear): the game's sight alone saw
		// round wall ends
		return (shadow( a, b, far ) || shadow( b, a, far )) && TestGun.lineClear( a, b );
	}

	//someone climbing over a garden wall is in the open while he is up there
	private static boolean upOnWall( int cell ){
		return Dungeon.level.headWall( cell ) && Actor.findChar( cell ) != null || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( cell ) != null;
	}

	//---- leaning ----

	//how wide the leaning strip is: at f cells ahead it reaches LEAN_WIDTH * f cells to each side (rounded down):
	// one cell wide up to 3 cells ahead, three cells wide from 4 to 7, five from 8
	private static final float LEAN_WIDTH = 0.25f;

	//which way the hero faces, each -1, 0 or 1: the way he last stepped, aimed, threw or watched. 0, 0: not known
	// yet (every wall counts). He only leans out at a wall ahead of him or at his side, never one at his back.
	private static int faceX = 0, faceY = 0;
	private static int lastHeroPos = -1;
	private static final int[][] UNIT = { {0, -1}, {1, 0}, {0, 1}, {-1, 0} };

	//the hero turns from `from` toward `to`; if that changes where he can lean, what he sees is worked out again
	public static void face( int from, int to, boolean refresh ){
		if (Dungeon.level == null || from == to) return;
		int w = Dungeon.level.width();
		aim( to % w - from % w, to / w - from / w, true );
		int x = Integer.signum( to % w - from % w ), y = Integer.signum( to / w - from / w );
		if (x == faceX && y == faceY) return;
		faceX = x;
		faceY = y;
		changed();
		if (refresh && Dungeon.hero != null){
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	//is `to`, beside him at `from`, straight ahead of him
	public static boolean faces( int from, int to ){
		return (faceX != 0 || faceY != 0) && to == from + faceX + faceY * Dungeon.level.width();
	}

	//that way, as a difference of cells; 0: not known
	public static int facing(){
		return Dungeon.level == null ? 0 : faceX + faceY * Dungeon.level.width();
	}

	public static int facingX(){ return faceX; }
	public static int facingY(){ return faceY; }

	public static float frontX(){ return aimed ? aimX : faceX; }
	public static float frontY(){ return aimed ? aimY : faceY; }

	//back on his feet somewhere else: facing nowhere in particular
	public static void forgetFacing(){
		faceX = faceY = 0;
		lastHeroPos = -1;
		aimed = false;
		pointing = 0;
		lookedOn = null;
	}

	//each way the hero at pos leans: { the side cell he leans into, the step straight ahead }
	public static ArrayList<int[]> leans( int pos ){
		return leans( pos, faceX, faceY );
	}

	public static ArrayList<int[]> leans( int pos, int faceX, int faceY ){
		ArrayList<int[]> leans = new ArrayList<>();
		Level l = Dungeon.level;
		if (l == null || pos < 0 || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( pos ) != null) return leans;
		int w = l.width();
		int[] dirs = { -w, 1, w, -1 };
		for (int i = 0; i < 4; i++){
			int ahead = dirs[i];
			if (!l.losBlocking[pos + ahead]) continue;
			//a wall behind him (he faces away from it) is not one he leans out at
			if ((faceX != 0 || faceY != 0) && UNIT[i][0] * faceX + UNIT[i][1] * faceY < 0) continue;
			for (int side : new int[]{ dirs[(i + 1) % 4], dirs[(i + 3) % 4] }){
				int lean = pos + side;
				if (l.losBlocking[lean] || !l.passable[lean]) continue;
				if (l.losBlocking[lean + ahead]) continue;
				leans.add( new int[]{ lean, ahead } );
			}
		}
		return leans;
	}

	//the side cells the hero at pos leans into
	public static ArrayList<Integer> leanCells( int pos ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int[] lean : leans( pos )){
			if (!cells.contains( lean[0] )) cells.add( lean[0] );
		}
		return cells;
	}

	public static boolean sameWall( int a, int b ){
		Level l = Dungeon.level;
		int w = l.width();
		if (a == b || a % w != b % w && a / w != b / w) return false;
		int step = (a % w == b % w ? w : 1) * (b > a ? 1 : -1);
		if (!l.losBlocking[a + step] || !l.losBlocking[b - step]) return false;
		int walls = 0, all = 0;
		for (int c = a + step; c != b; c += step){
			all++;
			if (l.losBlocking[c]) walls++;
		}
		return walls * 2 > all;
	}

	//is cell inside the cone seen leaning into the side cell lean, looking the way of the step ahead
	public static boolean inCone( int lean, int ahead, int cell ){
		int w = Dungeon.level.width();
		int ax = ahead == 1 ? 1 : ahead == -1 ? -1 : 0, ay = ahead == w ? 1 : ahead == -w ? -1 : 0;
		int cx = cell % w - lean % w, cy = cell / w - lean / w;
		int f = cx * ax + cy * ay;
		int s = cx * ay - cy * ax;
		return f >= 1 && Math.abs( s ) <= LEAN_WIDTH * f;
	}

	//Level.updateFieldOfView: make the hero's sight two-way (los: he also sees whoever's sight reaches him), and add
	// what he sees leaning out at his corners
	public static void addLeanSight( Char c, boolean[] fieldOfView, boolean[] blocking, int distance ){
		if (!(c instanceof Hero)) return;
		int w = Dungeon.level.width(), h = fieldOfView.length / w, far = Math.min( distance, ShadowCaster.MAX_DISTANCE );
		for (int y = Math.max( 0, c.pos / w - far ); y <= Math.min( h - 1, c.pos / w + far ); y++) for (int x = Math.max( 0, c.pos % w - far ); x <= Math.min( w - 1, c.pos % w + far ); x++){
			int i = y * w + x;
			if (blocking[i]) continue;
			if (fieldOfView[i] || inSight( c.pos, i, distance )) fieldOfView[i] = los( c.pos, i );
		}
		//(at a window: nothing of the house below, whose ground floor lies behind him on the map)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( c ) != null) for (int y = Math.max( 0, c.pos / w - far - 1 ); y <= Math.min( h - 1, c.pos / w + far + 1 ); y++) for (int x = Math.max( 0, c.pos % w - far - 1 ); x <= Math.min( w - 1, c.pos % w + far + 1 ); x++)
			if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( c ).behind( y * w + x )) fieldOfView[y * w + x] = false;
			//(the fronts of the houses round what he sees of the street, their windows and doors too)
			else if (!blocking[y * w + x] && los( c.pos, y * w + x )) for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int k = y * w + x + n;
				if (k >= 0 && k < fieldOfView.length && !fieldOfView[k] && !Dungeon.level.apart( k ) && (blocking[k] || Dungeon.level.glass( k ) || Dungeon.level.map[k] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR) && Actor.findChar( k ) == null) fieldOfView[k] = true;
			}
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob instanceof GunnerDummy && leanSees( (GunnerDummy) mob, c.pos ) && inSight( c.pos, mob.pos, distance )){
				fieldOfView[mob.pos] = true;
			}
		}
		//from a high window farther all round, through a scope farther the way it points
		int bare = distance < range() ? distance : bare(), most = distance < range() ? distance : farthest();
		if (most > distance){
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow up = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( c );
			for (int y = Math.max( 0, c.pos / w - most ); y <= Math.min( h - 1, c.pos / w + most ); y++) for (int x = Math.max( 0, c.pos % w - most ); x <= Math.min( w - 1, c.pos % w + most ); x++){
				int i = y * w + x;
				if (fieldOfView[i] || blocking[i] || inSight( c.pos, i, distance ) || !inSight( c.pos, i, most )) continue;
				if (!inSight( c.pos, i, bare ) && !com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim.thatWay( c.pos, i, most )) continue;
				if (!los( c.pos, i )) continue;
				fieldOfView[i] = true;
				//(and the walls that stand round it)
				for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
					int k = i + n;
					if (k >= 0 && k < fieldOfView.length && blocking[k] && !Dungeon.level.apart( k ) && (up == null || up.ahead( k ) > 0)) fieldOfView[k] = true;
				}
			}
		}
		ArrayList<int[]> leans = leans( c.pos );
		if (leans.isEmpty()) return;
		//the same rule as being seen leaning out (exposedTo): in the strip, and in sight of the cell he leans into
		for (int[] lean : leans){
			for (int y = Math.max( 0, lean[0] / w - far ); y <= Math.min( h - 1, lean[0] / w + far ); y++) for (int x = Math.max( 0, lean[0] % w - far ); x <= Math.min( w - 1, lean[0] % w + far ); x++){
				int i = y * w + x;
				if (!fieldOfView[i] && inCone( lean[0], lean[1], i ) && inSight( lean[0], i, distance ) && los( lean[0], i ) && !sameWall( c.pos, i )){
					fieldOfView[i] = true;
				}
			}
		}
	}

	public static boolean leanSees( GunnerDummy g, int heroPos ){
		return g.leanSeen( heroPos ) != null;
	}

	//where a shot from pos at target leaves from: his own cell if the way is clear, else a corner he leans out of
	public static int shotFrom( int pos, int target ){
		if (clear( pos, target ) || sameWall( pos, target )) return pos;
		for (int[] lean : leans( pos )){
			if (inCone( lean[0], lean[1], target ) && clear( lean[0], target )) return lean[0];
		}
		return pos;
	}

	private static boolean clear( int from, int to ){
		return los( from, to );
	}

	//---- rounds and low cover ----

	//low cover: a cell that cannot be walked through but can be seen and shot over (a statue for now)
	public static boolean lowCover( int cell ){
		Level l = Dungeon.level;
		//(glass is none: a round breaks it and goes on)
		return l.solid[cell] && !l.losBlocking[cell] && !l.glass( cell );
	}

	//where a round from `from` toward `to` stops: the first wall on the way (a cell that blocks sight), else `to`.
	// Low cover does not stop it.
	public static int traceShot( int from, int to ){
		if (from == to || open( from, to )) return to;
		//not in sight of each other: it stops at a wall on the way
		Level l = Dungeon.level;
		int w = l.width();
		float x = from % w, y = from / w, tx = to % w, ty = to / w;
		float len = (float)Math.hypot( tx - x, ty - y );
		int n = (int)Math.ceil( len / 0.05f );
		int last = from;
		for (int i = 1; i <= n; i++){
			float t = i / (float)n;
			int c = Math.round( x + (tx - x) * t ) + w * Math.round( y + (ty - y) * t );
			if (c == last) continue;
			if (l.losBlocking[c]) return c;
			if (!open( from, c )) break;
			last = c;
		}
		//the straight line slipped past the corner but sight does not: the first wall on the cell line
		Ballistica b = new Ballistica( from, to, Ballistica.STOP_TARGET );
		for (int i = 1; i < b.path.size(); i++){
			int c = b.path.get( i );
			if (l.losBlocking[c]) return c;
		}
		return last;
	}

	public static final float LEAN_BLOCKS = 0.75f, COVER_BLOCKS = 0.6f;

	public static final float COVER_MID = 0.3f;

	public static boolean behindCover( int from, int target ){
		return coverBefore( from, target ) >= 0;
	}

	//the low cover that hides him from there, or -1
	public static int coverBefore( int from, int target ){
		// from higher ground one sees over low cover and hits what is behind it
		if (Dungeon.level.looksDownOn( from, target )) return -1;
		//(at a window: the sill)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( target ) != null) return target;
		//(from a window: whatever hides the most of him, if anything does)
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow up = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( from );
		if (up != null){
			up.hidden( target, lowBefore( from, target ) );
			return com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.hiddenBy;
		}
		return lowBefore( from, target );
	}

	//how often what coverBefore gives stops a round on its way to him: low cover hides him up to the chest; from a window it is as much as is really hidden (AtWindow.hidden)
	public static float coverStops( int from, int target ){
		int by = coverBefore( from, target );
		if (by < 0) return 0;
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow up = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( target ) != null ? null : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( from );
		return up == null ? COVER_BLOCKS : Math.min( LEAN_BLOCKS, COVER_BLOCKS * up.hidden( target, lowBefore( from, target ) ) / com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.LOW );
	}

	public static final float OFF_GUARD = 0.33f;

	public static float offGuard( Char ch ){
		return ch instanceof GunnerDummy && ((GunnerDummy) ch).unwary() ? OFF_GUARD : 1f;
	}

	private static int lowBefore( int from, int target ){
		int w = Dungeon.level.width();
		float sx = from % w - target % w, sy = from / w - target / w;
		float sl = (float)Math.hypot( sx, sy );
		if (sl < 1.5f) return -1;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			if (!lowCover( target + n )) continue;
			float cx = (target + n) % w - target % w, cy = (target + n) / w - target / w;
			//on the shooter's side of him, and the line through the middle of it
			if (cx * sx + cy * sy <= 0) continue;
			if (Math.abs( cx * sy - cy * sx ) / sl <= COVER_MID) return target + n;
		}
		return -1;
	}

	//(Trial.corners) how much of him in `target`, across the line of fire, walls hide from someone at `from` who sees his middle (0 to 1); hiddenBy: the wall
	// that hides the most of it, -1 if none. The one nearer the corner is hidden more, as it is: whoever is deep in the room shows more of himself
	public static int hiddenBy = -1;
	private static final float BODY = 0.4f;
	private static final int PARTS = 9;
	private static final float CORNER_GRAZE = 0.1f;
	//(never most of the rounds of someone in plain sight)
	private static final float CORNER_BLOCKS = 0.6f;

	private static boolean hugs( int cell, int wall ){
		Level l = Dungeon.level;
		int w = l.width(), dx = wall % w - cell % w, dy = wall / w - cell / w;
		if (Math.abs( dx ) > 1 || Math.abs( dy ) > 1) return false;
		return dx == 0 || dy == 0 || l.losBlocking[cell + dx] || l.losBlocking[cell + dy * w];
	}

	public static synchronized float hidden( int from, int target ){
		hiddenBy = -1;
		Level l = Dungeon.level;
		int w = l.width();
		float fx = from % w, fy = from / w, dx = target % w - fx, dy = target / w - fy, d = (float)Math.hypot( dx, dy );
		if (d < 1.5f) return 0;
		float px = -dy / d, py = dx / d;
		int stopped = 0, most = 0;
		java.util.HashMap<Integer, Integer> by = new java.util.HashMap<>();
		for (int i = 0; i < PARTS; i++){
			float o = BODY * (2f * i / (PARTS - 1) - 1), tx = dx + px * o, ty = dy + py * o;
			int n = (int)Math.ceil( d / 0.05f );
			for (int s = 1; s < n; s++){
				float x = fx + tx * s / n, y = fy + ty * s / n;
				int cx = Math.round( x ), cy = Math.round( y ), c = cx + w * cy;
				//(walls a little smaller than their cells on the open sides, as for a round that grazes one)
				if (c == from || c == target || c < 0 || c >= l.length() || !l.losBlocking[c] || !hugs( target, c ) || !TestGun.wallStops( c, x - cx, y - cy, CORNER_GRAZE )) continue;
				stopped++;
				int k = (by.containsKey( c ) ? by.get( c ) : 0) + 1;
				by.put( c, k );
				if (k > most){
					most = k;
					hiddenBy = c;
				}
				break;
			}
		}
		return stopped / (float)PARTS;
	}

	//how often a round that would reach him there goes into that corner instead
	public static synchronized float cornerStops( int from, int target ){
		if (!com.shatteredpixel.shatteredpixeldungeon.levels.Trial.corners()) return 0f;
		hiddenBy = -1;
		//in a doorway nothing hides him: the worst place to stand, as anyone knows who has played an FPS
		if (FUNNEL && inDoorway( target )) return 0f;
		float hides = Math.min( CORNER_BLOCKS, hidden( from, target ) );
		int by = hiddenBy;
		//(not past a wall the other one stands at: that one has the better of it)
		if (hides < PEEK && peeks( from, target ) && (hides > 0 || hidden( target, from ) <= 0)){
			//(the corner he came round is what hid him one step before)
			hidden( from, Actor.findChar( target ).previousPos );
			if (hiddenBy < 0) hiddenBy = by;
			return PEEK;
		}
		hiddenBy = by;
		return hides;
	}

	public static float PEEK = 0.5f;
	public static boolean FUNNEL = true;

	private static boolean peeks( int from, int target ){
		Char ch = Actor.findChar( target );
		if (ch == null || ch.previousPos < 0 || ch.previousPos == target || !Dungeon.level.adjacent( ch.previousPos, target )) return false;
		//(not out of a doorway: he went through it)
		return !inDoorway( ch.previousPos ) && !clear( ch.previousPos, from ) && clear( target, from ) && wallAhead( from, target );
	}

	private static boolean wallAhead( int from, int target ){
		int w = Dungeon.level.width();
		double sx = from % w - target % w, sy = from / w - target / w, d = Math.hypot( sx, sy );
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int c = target + n;
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.losBlocking[c]) continue;
			double cx = c % w - target % w, cy = c / w - target / w;
			if ((cx * sx + cy * sy) / d / Math.hypot( cx, cy ) > .5) return true;
		}
		return false;
	}

	//walls right and left of him, or before and behind
	public static boolean inDoorway( int cell ){
		Level l = Dungeon.level;
		int w = l.width();
		if (cell < w || cell >= l.length() - w) return false;
		return l.solid[cell - 1] && l.losBlocking[cell - 1] && l.solid[cell + 1] && l.losBlocking[cell + 1]
				|| l.solid[cell - w] && l.losBlocking[cell - w] && l.solid[cell + w] && l.losBlocking[cell + w];
	}

	public static final float SHOWN = 1f / 3;

	//how far to the side of (sx, sy) of the middle of him in `target` (cells) a round from `from` through (x, y) comes to him
	private static float across( int from, float x, float y, int target, float sx, float sy ){
		int w = Dungeon.level.width();
		float fx = from % w, fy = from / w, dx = target % w - fx, dy = target / w - fy, d = (float)Math.hypot( dx, dy );
		if (d < 0.01f) return 0;
		float px = -dy / d, py = dx / d, on = ((x - fx) * dx + (y - fy) * dy) / d;
		if (on < 0.01f) return 0;
		float o = d * ((x - fx) * px + (y - fy) * py) / on;
		return px * sx + py * sy >= 0 ? o : -o;
	}

	//does the wall he leans past (lean: the side cell) take a round sent through (x, y)
	public static boolean leanTakes( int from, float x, float y, int target, int lean ){
		int w = Dungeon.level.width();
		return across( from, x, y, target, lean % w - target % w, lean / w - target / w ) < 0.5f - SHOWN;
	}

	//and the corner that hides a part of him in `target`, who is in plain sight
	public static synchronized boolean cornerTakes( int from, float x, float y, int target ){
		float hides = cornerStops( from, target );
		if (hides <= 0 || hiddenBy < 0) return false;
		int w = Dungeon.level.width();
		//(which side of the line of fire that wall is on)
		return across( from, x, y, target, hiddenBy % w - target % w + (from % w - target % w) * 0.001f, hiddenBy / w - target / w + (from / w - target / w) * 0.001f ) > 0.5f - hides;
	}

	//what is between them: low cover, else the corner that hides part of him, else the wall right beside him
	public static int stopper( int from, int target ){
		int by = coverBefore( from, target );
		if (by < 0 && cornerStops( from, target ) > 0) by = hiddenBy;
		return by < 0 ? wallBefore( from, target ) : by;
	}

	//the wall beside him nearest the line to `from` (the corner he leans past), or -1: what stops a round that does not reach him
	public static int wallBefore( int from, int target ){
		int w = Dungeon.level.width(), best = -1;
		float sx = from % w - target % w, sy = from / w - target / w, most = 0.01f;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int c = target + n;
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.losBlocking[c]) continue;
			float cx = c % w - target % w, cy = c / w - target / w;
			float along = (cx * sx + cy * sy) / (float)Math.hypot( cx, cy );
			if (along > most){
				most = along;
				best = c;
			}
		}
		return best;
	}

	//how much of the hero at heroPos someone at cell sees: 2 all of him (in the open), 1 only what leans out at a
	// corner (the wall still covers him: half cover), 0 nothing. The same rule as what the hero sees, both ways.
	// Everyone sees as far as the hero does (SIGHT, the level's view distance) and in the same round shape as his
	// field of view (ShadowCaster's rounding): if you can see him, he can see you.
	public static final int SIGHT = 8;

	public static int range(){
		return Math.max( SIGHT, Dungeon.level.viewDistance );
	}

	//is `b` within sight range of `a` (walls not counted), the same circle the hero's field of view makes
	public static boolean inSight( int a, int b ){
		return inSight( a, b, SIGHT );
	}

	//the same within `range` (a stunned head sees less far: sightOf)
	public static boolean inSight( int a, int b, int range ){
		int w = Dungeon.level.width();
		int dx = Math.abs( a % w - b % w ), dy = Math.abs( a / w - b / w );
		int major = Math.max( dx, dy ), minor = Math.min( dx, dy );
		if (major > range) return false;
		if (range > ShadowCaster.MAX_DISTANCE) return dx * dx + dy * dy <= (range + .5f) * (range + .5f);
		return major == 0 || minor <= ShadowCaster.rounding[range][major];
	}

	//how far ch sees: range, less with a stunned head (Concussion) or HALO-9 working (NarrowSight)
	public static int sightOf( Char ch ){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dazzled.on( ch )) return com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dazzled.SIGHT;
		return com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.on( ch ) || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.NarrowSight.on( ch )
				? Math.min( SIGHT, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.SIGHT ) : range();
	}

	//how far the hero sees with his bare eyes: farther from a high window, but not with a stunned head
	public static int bare(){
		int d = sightOf( Dungeon.hero );
		return d < range() || !Dungeon.level.farSight() ? d : d + com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.higher( Dungeon.hero );
	}

	//and through the scope that is up, the way it points; else the same
	public static int farthest(){
		int d = bare();
		com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart.Scope glass = com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim.glass();
		if (glass == null || !Dungeon.level.farSight() || sightOf( Dungeon.hero ) < range()) return d;
		//(by night only what stands in some light is seen that far off: Eyes.night)
		return Math.max( d, glass.sees + com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.higher( Dungeon.hero ) );
	}

	public static int exposedTo( int heroPos, int cell ){
		if (!inSight( heroPos, cell, range() )) return 0;
		if (clear( cell, heroPos )) return 2;
		if (sameWall( heroPos, cell )) return 0;
		for (int[] lean : leans( heroPos )){
			if (inCone( lean[0], lean[1], cell ) && clear( lean[0], cell )) return 1;
		}
		return 0;
	}

	//---- enemies ----

	//bumped whenever an enemy starts or stops watching, so the floor is drawn again
	public static int version = 0;

	public static void changed(){
		version++;
	}

	//an enemy that listens: a shot, a blast or a stone at that cell (hear), the hero's steps and the like (hearStep)
	public interface Listener {
		void hear( int at );
		void hearStep( int at );
	}

	//the hero fired, or something blew up: enemies within `cells` hear where (TestGun.noise)
	public static void heard( int at, int cells ){
		//(the doctor's ability: Hush)
		boolean hushed = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.covers( at );
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel) ((com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel) Dungeon.level).shotFired( hushed );
		if (hushed) return;
		//(rain on the roofs and the street)
		cells = Math.round( cells * Sky.now().heard );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof Listener) || Dungeon.level.distance( at, mob.pos ) > cells) continue;
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant) mob).hearShot( at );
			else ((Listener) mob).hear( at );
		}
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) ((com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) Dungeon.level).heardOnFloors( at, cells );
	}

	//one of the others fired: only the infected come for it (Raider.infected)
	public static void drawn( Char by, int cells ){
		if (!(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel)) return;
		cells = Math.round( cells * Sky.now().heard );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant && mob.isAlive() && Dungeon.level.distance( by.pos, mob.pos ) <= cells) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant) mob).drawnBy( by );
		}
	}

	//something small landed there (Pebble): heard round walls by those within `cells`, in a circle (the lit cells of PebbleAim), who
	// go and look
	public static void landed( int at, int cells ){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.covers( at )) return;
		boolean[] heard = SoundCloud.circle( at, cells );
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (mob instanceof Listener && mob.isAlive() && heard[mob.pos]) ((Listener) mob).hear( at );
		}
	}

	//the hero put a magazine in: heard as an enemy's reload is (SoundCloud.RELOAD, round walls); those that hear it and
	// do not see him get a rough idea where he is
	public static void heroReloaded( Hero hero ){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.on()) return;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof Listener) || !mob.isAlive()) continue;
			if (SoundCloud.steps( hero.pos, mob.pos, SoundCloud.reach( SoundCloud.RELOAD, mob ) ) < 0) continue;
			((Listener) mob).hearStep( hero.pos );
		}
	}

	public static void heroGroaned( Hero hero ){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.on()) return;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof Listener) || !mob.isAlive()) continue;
			if (SoundCloud.steps( hero.pos, mob.pos, SoundCloud.reach( SoundCloud.GROAN, mob ) ) < 0) continue;
			((Listener) mob).hearStep( hero.pos );
		}
	}

	//the hero operating on himself (Hero.operating): heard as quietly as a step (SoundCloud.SURGERY)
	public static void heroOperated( Hero hero ){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.on()) return;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof Listener) || !mob.isAlive()) continue;
			if (SoundCloud.steps( hero.pos, mob.pos, SoundCloud.reach( SoundCloud.SURGERY, mob ) ) < 0) continue;
			((Listener) mob).hearStep( hero.pos );
		}
	}

	public static final float MUZZLE_HALF = 12.5f;
	private static final float COS_MUZZLE = (float)Math.cos( Math.toRadians( MUZZLE_HALF + 0.1f ) );
	private static float aimX = 1, aimY = 0;
	private static boolean aimed = false;
	//he keeps his gun pointed that way for so many steps more (HeroSprite)
	private static int pointing = 0;
	private static final int KEEP_POINTING = 3;
	//what he saw from where he last stood
	private static Level lookedOn = null;
	private static HashSet<Integer> looked = new HashSet<>();

	private static void aim( float dx, float dy, boolean covers ){
		float d = (float)Math.hypot( dx, dy );
		if (d == 0) return;
		aimX = dx / d;
		aimY = dy / d;
		aimed = covers;
	}

	//is `to` within the muzzle at `from`, held the way (x, y)
	public static boolean covers( int from, float x, float y, int to ){
		int w = Dungeon.level.width();
		float dx = to % w - from % w, dy = to / w - from / w;
		float d = (float)Math.hypot( dx, dy );
		return d > 0 && (dx * x + dy * y) / d >= COS_MUZZLE;
	}

	//is `to` no more than so many degrees off the way (x, y) from `from`
	public static boolean within( int from, float x, float y, int to, float degrees ){
		int w = Dungeon.level.width();
		float dx = to % w - from % w, dy = to / w - from / w;
		float d = (float)Math.hypot( dx, dy );
		return d > 0 && (dx * x + dy * y) / d >= Math.cos( Math.toRadians( degrees ) );
	}

	public static float aimX(){ return aimX; }
	public static float aimY(){ return aimY; }

	//does he hold his gun out that way now
	public static boolean pointing(){
		return aimed && pointing > 0;
	}

	private static final double OPENING_GAP = 12;

	//degrees, 0 to 360
	private static double way( int from, int to ){
		int w = Dungeon.level.width();
		double a = Math.toDegrees( Math.atan2( to / w - from / w, to % w - from % w ) );
		return a < 0 ? a + 360 : a;
	}

	private static double turn( double from, double to ){
		return to >= from ? to - from : to - from + 360;
	}

	private static HashSet<Integer> lookFrom( int pos ){
		HashSet<Integer> seen = new HashSet<>();
		Level l = Dungeon.level;
		int w = l.width(), h = l.height(), r = range();
		for (int y = Math.max( 0, pos / w - r ); y <= Math.min( h - 1, pos / w + r ); y++) for (int x = Math.max( 0, pos % w - r ); x <= Math.min( w - 1, pos % w + r ); x++){
			int c = x + w * y;
			if (c != pos && !l.losBlocking[c] && exposedTo( pos, c ) > 0) seen.add( c );
		}
		return seen;
	}

	//he stepped from `from`: where his gun points now, and which enemies he came upon with it already on them
	private static void turnMuzzle( Hero hero, int from ){
		Level l = Dungeon.level;
		int w = l.width();
		boolean step = from != -1 && l.adjacent( from, hero.pos ), known = lookedOn == l && step;
		HashSet<Integer> before = looked, now = lookFrom( hero.pos );
		looked = now;
		lookedOn = l;
		if (pointing > 0) pointing--;
		if (!step || l.noGuns() || hero.belongings.gunInHand() == null){
			aimed = false;
			pointing = 0;
			return;
		}
		//someone he had in sight already: his gun stays on the nearest one
		Mob on = null;
		for (Mob mob : l.mobs.toArray( new Mob[0] )){
			if (mob.alignment != Char.Alignment.ENEMY || !mob.isAlive() || !l.heroFOV[mob.pos] || !los( hero.pos, mob.pos )) continue;
			if (on == null || l.trueDistance( hero.pos, mob.pos ) < l.trueDistance( hero.pos, on.pos )) on = mob;
		}
		if (on != null){
			aim( on.pos % w - hero.pos % w, on.pos / w - hero.pos / w, true );
			pointing = KEEP_POINTING;
		} else {
			//what this step opened. Out in the streets a corner behind him may open a little as well as the door before him: each opening by
			// itself (OPENING_GAP degrees of nothing new between them), and his gun goes to the nearest. How wide that one is decides
			ArrayList<Integer> opened = new ArrayList<>();
			//(the cells right beside him are left out: one alone would be 45 degrees wide)
			if (known) for (int c : now) if (!before.contains( c ) && c != from && !l.adjacent( c, hero.pos ) && inSight( hero.pos, c )) opened.add( c );
			final int at = hero.pos;
			java.util.Collections.sort( opened, new java.util.Comparator<Integer>() {
				@Override
				public int compare( Integer a, Integer b ){
					return Double.compare( way( at, a ), way( at, b ) );
				}
			} );
			int n = opened.size(), start = 0;
			//from the first cell after a gap round to the next gap
			for (int i = 0; i < n; i++) if (turn( way( at, opened.get( (i + n - 1) % n ) ), way( at, opened.get( i ) ) ) > OPENING_GAP || n == 1){
				start = i;
				break;
			}
			float nearest = Float.MAX_VALUE;
			for (int i = 0; i < n; ){
				double first = way( at, opened.get( (start + i) % n ) ), wide = 0;
				float close = Float.MAX_VALUE;
				int cells = 0;
				do {
					int c = opened.get( (start + i) % n );
					if (cells > 0) wide += turn( way( at, opened.get( (start + i + n - 1) % n ) ), way( at, c ) );
					close = Math.min( close, l.trueDistance( at, c ) );
					cells++;
					i++;
				} while (i < n && turn( way( at, opened.get( (start + i + n - 1) % n ) ), way( at, opened.get( (start + i) % n ) ) ) <= OPENING_GAP);
				if (close >= nearest) continue;
				nearest = close;
				double mid = Math.toRadians( first + wide / 2 );
				boolean covers = wide <= 2 * MUZZLE_HALF;
				aim( (float)Math.cos( mid ), (float)Math.sin( mid ), covers );
				if (covers && cells > 2 && l.shootsBack()) pointing = KEEP_POINTING;
			}
		}
		//the nearest enemy he just came upon, his gun on it
		GunnerDummy first = null;
		if (known && aimed) for (Mob mob : l.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy) || !mob.isAlive() || before.contains( mob.pos ) || !now.contains( mob.pos ) && !leanSees( (GunnerDummy) mob, hero.pos )) continue;
			if (!covers( hero.pos, aimX, aimY, mob.pos )) continue;
			if (first == null || l.trueDistance( hero.pos, mob.pos ) < l.trueDistance( hero.pos, first.pos )) first = (GunnerDummy) mob;
		}
		if (first != null && !com.shatteredpixel.shatteredpixeldungeon.levels.Trial.oldMuzzle()) first.outdrawn = true;
	}

	//would an enemy he sees shoot him at once if he stepped there (TacticsOverlay)
	public static boolean deadly( int cell ){
		if (com.shatteredpixel.shatteredpixeldungeon.levels.Trial.oldMuzzle()) return false;
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy) || !Dungeon.level.heroFOV[mob.pos]) continue;
			GunnerDummy g = (GunnerDummy) mob;
			if (g.isAlive() && g.aimsAt( cell ) && !g.aimsAt( Dungeon.hero.pos ) && (exposedTo( cell, g.pos ) > 0 || leanSees( g, cell ))) return true;
		}
		return false;
	}

	//the hero just stepped: an enemy with its gun on that cell, and seeing him there, shoots at once
	private static void heroMoved( Hero hero ){
		//a step turns him the way he stepped (a jump elsewhere does not)
		int from = lastHeroPos;
		if (from != -1 && Dungeon.level.adjacent( from, hero.pos )) face( from, hero.pos, false );
		lastHeroPos = hero.pos;
		turnMuzzle( hero, from );
		//his steps are heard as an enemy's are (the same reach round walls): enemies near enough, that do not see him,
		// get a rough idea where he is
		if (!com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.on()) for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof Listener) || !mob.isAlive()) continue;
			if (SoundCloud.steps( hero.pos, mob.pos, SoundCloud.reach( hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SugarRush.class ) != null ? SoundCloud.HEAVY : SoundCloud.STEP, mob ) + com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.louder( hero ) ) < 0) continue;
			((Listener) mob).hearStep( hero.pos );
		}
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy)) continue;
			GunnerDummy g = (GunnerDummy) mob;
			if (com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel.onStairs()) break;
			if (!g.watching || g.react || !g.aimsAt( hero.pos ) || (exposedTo( hero.pos, g.pos ) == 0 && !leanSees( g, hero.pos ))) continue;
			g.react = true;
			g.timeToNow();
			hero.interrupt();
			TestGun.notice( g.pos );
		}
		//about to walk into one's aim that he can see: he stops before it, however far he was going
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[hero.pos + n] && deadly( hero.pos + n )){
			hero.interrupt();
			break;
		}
	}

	//---- watching ----

	public static int watchRange( TestGun gun ){
		return gun == null ? 0 : Math.min( range(), gun.effectiveRange() );
	}
	private static final float COS_HALF = (float)Math.cos( Math.toRadians( 10 ) );

	private static TestGun watchGun;
	private static int watchPos = -1;
	private static float dirX, dirY;
	//the shot to fire as soon as the hero has his turn: the gun and the enemy
	public static TestGun shotGun;
	public static Char shotAt;

	public static boolean watching(){
		Hero hero = Dungeon.hero;
		return watchGun != null && hero != null && hero.isAlive() && hero.pos == watchPos && hero.belongings.gunInHand() == watchGun;
	}

	public static void startWatch( TestGun gun, int toward ){
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		float dx = toward % w - hero.pos % w, dy = toward / w - hero.pos / w;
		float len = (float)Math.hypot( dx, dy );
		if (len == 0) return;
		watchGun = gun;
		watchPos = hero.pos;
		float[] to = evenWay( dx, dy );
		dirX = to[0];
		dirY = to[1];
	}

	private static final int[][] EVEN = { {1, 0}, {3, 1}, {2, 1}, {3, 2}, {1, 1} };

	private static float[] evenWay( float dx, float dy ){
		float x = Math.abs( dx ), y = Math.abs( dy ), best = -1, bx = 1, by = 0;
		for (int[] e : EVEN){
			float len = (float)Math.hypot( e[0], e[1] ), k = (Math.max( x, y ) * e[0] + Math.min( x, y ) * e[1]) / len;
			if (k > best){
				best = k;
				bx = e[0] / len;
				by = e[1] / len;
			}
		}
		if (y > x){
			float k = bx;
			bx = by;
			by = k;
		}
		return new float[]{ dx < 0 ? -bx : bx, dy < 0 ? -by : by };
	}

	public static void stopWatch(){
		watchGun = null;
		watchPos = -1;
	}

	//the way it would be if he began now, while he is asked which way (TestGun.watcher): where the mouse is, or the way he guards already, or faces
	public static float[] wouldWatch(){
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		float dx = 0, dy = 0;
		if (com.watabou.utils.DeviceCompat.isDesktop() && !com.shatteredpixel.shatteredpixeldungeon.ui.WatchIndicator.pointedAt){
			com.watabou.utils.PointF at = com.watabou.input.PointerEvent.currentHoverPos();
			com.watabou.utils.PointF p = com.watabou.noosa.Camera.main.screenToCamera( (int) at.x, (int) at.y );
			int S = com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.SIZE;
			dx = (int) Math.floor( p.x / S ) - hero.pos % w;
			dy = (int) Math.floor( p.y / S ) - hero.pos / w;
		}
		if (dx == 0 && dy == 0 && watching()) return new float[]{ dirX, dirY };
		if (dx == 0 && dy == 0 && facing() != 0){
			int to = hero.pos + facing();
			dx = to % w - hero.pos % w;
			dy = to / w - hero.pos / w;
		}
		if (dx == 0 && dy == 0) dx = hero.sprite != null && hero.sprite.flipHorizontal ? -1 : 1;
		return evenWay( dx, dy );
	}

	public static float watchX(){ return dirX; }
	public static float watchY(){ return dirY; }

	public static boolean inFan( int cell ){
		return watching() && inFan( cell, watchPos, dirX, dirY, watchRange( watchGun ) );
	}

	//would it be, guarding from `from` that way? (TacticsOverlay, while he is asked)
	public static boolean inFan( int cell, int from, float toX, float toY, int far ){
		if (cell == from || cell < 0) return false;
		Level l = Dungeon.level;
		int w = l.width();
		float dx = cell % w - from % w, dy = cell / w - from / w;
		float d = (float)Math.hypot( dx, dy );
		if (!inSight( from, cell, far )) return false;
		//(close by, where 10 degrees are less than a cell: the cells the line itself touches, so that nobody slips through aslant)
		float along = dx * toX + dy * toY;
		if (along <= 0 || along / d < COS_HALF - 0.001f && Math.abs( dx * toY - dy * toX ) > 0.72f) return false;
		if (!l.heroFOV[cell] || l.solid[cell]) return false;
		if (clear( from, cell )) return true;
		int before = from + Math.round( toX ) + Math.round( toY ) * w;
		return before >= 0 && before < l.length() && l.losBlocking[before] && exposedTo( from, cell ) > 0;
	}

	private static final float STEP_FALL = 0.24f;

	//Char.move: someone has just stepped onto a cell
	public static void moved( Char ch ){
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null) return;
		com.shatteredpixel.shatteredpixeldungeon.levels.Trial.moved( ch );
		if (ch == hero){
			//(guarding ends with the first step, and does not come back by itself on the same cell)
			if (watchGun != null && hero.pos != watchPos) stopWatch();
			heroMoved( hero );
			return;
		}
		//an unseen enemy's steps are heard (SoundCloud): a mutant's are louder
		if (ch.alignment == Char.Alignment.ENEMY){
			boolean heavy = ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
			SoundCloud.heard( ch, heavy ? SoundCloud.HEAVY : SoundCloud.STEP );
			//(and by the ear: which way, and how far, is for him to tell)
			String step = Dungeon.level.stepSound( ch.pos );
			if (!ch.flying && SoundCloud.audible( ch, heavy ? SoundCloud.HEAVY : SoundCloud.STEP ))
				com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.playAt( step == null ? Assets.Sounds.STEP : step, ch.pos, heavy ? 0.75f : 0.5f, STEP_FALL, com.watabou.utils.Random.Float( 0.93f, 1.03f ) );
		}
		if (!watching() || shotAt != null || ch.alignment != Char.Alignment.ENEMY) return;
		if (!inFan( ch.pos )) return;

		//it stops there: the hero's turn comes now, and it goes to the shot (GameScene side: TacticsOverlay)
		hero.interrupt();
		hero.timeToNow();
		shotGun = watchGun;
		shotAt = ch;
		Sample.INSTANCE.play( Assets.Sounds.ALERT, 0.4f, 1.2f ); //his own
	}
}
