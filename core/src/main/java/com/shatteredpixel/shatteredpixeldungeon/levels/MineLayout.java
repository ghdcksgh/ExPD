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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MineLayout {

	public static final int N = 66, MID = 33;

	//what a cell is
	public static final int ROCK = 0, GAL = 1, TUN = 2, CAVE = 3, WOOD = 4, FLAG = 5, WATER = 6, SHAFT = 7, DOOR = 8, LOCK = 9,
		//only on floor 3 (VeinLayout)
		CORE = 10, SPRING = 11, SHARDS = 12, OLD = 13;
	//what a wall is made of
	public static final int L_ROCK = 0, L_WOOD = 1, L_STONE = 2;

	private static final int SLUICE_W = 9, SLUICE_H = 7, SLUICE_X = 2, SLUICE_Y = MID - SLUICE_H/2;

	private static final int MAXWEAK = 9, MINWEAK = 7;

	static final int[][] N4 = { {1,0}, {-1,0}, {0,1}, {0,-1} };
	static final int[][] N8 = { {1,0}, {-1,0}, {0,1}, {0,-1}, {1,1}, {1,-1}, {-1,1}, {-1,-1} };

	public int[][] K = new int[N][N], ST = new int[N][N], R = new int[N][N];
	public boolean[][] RAIL = new boolean[N][N], PUD = new boolean[N][N], solid = new boolean[N][N];
	//what can be examined on each cell: Thing ordinal, or -1
	public int[][] info = new int[N][N];

	//things drawn: {Thing, x, y (pixels, top left), depth, pixel row above which it hides whoever is behind it or -1}
	public ArrayList<int[]> things = new ArrayList<>();
	//{x, y, reach (all in tenths of a cell), colour: 0 lamp, 1 crystal or sky, 2 daylight}
	public ArrayList<int[]> lights = new ArrayList<>();
	//{across an up-down way?, from, to, at, cracked?}: from and to count across the way
	public ArrayList<int[]> beams = new ArrayList<>();
	//{cell, LootChest.Kind}
	public ArrayList<int[]> chests = new ArrayList<>();
	//the sewer under the sluice room: side (-1 or 1), first x, y, length. Empty in the older mines that had no such room
	public int[] drain = {};
	//cells the empty cart runs over, from where it stands to where it ends up
	public int[] cartPath;
	//which of them is the door it breaks
	public int cartDoor;
	//down: the stairs to floor 3; in the room at the bottom of the shaft its door
	public int lever = -1, start = -1, down = -1, landing = -1;
	public int seed;
	public int[] oil = {}, piles = {}, drums = {}, lanterns = {};
	public int crystal = -1;
	//on which side the railing round the shaft is broken: 0 east, 1 south, 2 west, 3 north, or -1
	public int gap = -1;
	//this is the room at the bottom of the shaft, not a mine
	public boolean bottom = false;
	//rooms no monster starts in: x, y, width, height of each
	public int[] quiet = {};

	public static class Room {
		public String tag;
		public int x, y, w, h, cx, cy, kind, dx, dy;
		boolean lock;
		public ArrayList<int[]> doors = new ArrayList<>(), cells = new ArrayList<>();
	}
	public ArrayList<Room> rooms = new ArrayList<>();
	private final ArrayList<int[]> ring = new ArrayList<>();
	private final ArrayList<ArrayList<int[]>> spokes = new ArrayList<>();
	private final ArrayList<int[]> tunnels = new ArrayList<>();
	public ArrayList<int[]> weak = new ArrayList<>(); //x, y, up-down?, wide?

	//--- chance, the same as in the mock

	int state;

	double r(){
		state += 0x6D2B79F5;
		int s = state;
		int t = (s ^ s >>> 15) * (1 | s);
		t = (t + (t ^ t >>> 7) * (61 | t)) ^ t;
		return ((t ^ t >>> 14) & 0xFFFFFFFFL) / 4294967296.0;
	}

	int ri( int a, int b ){
		return a + (int) Math.floor( r() * (b - a + 1) );
	}

	<T> List<T> shuf( List<T> a ){
		for (int i = a.size() - 1; i > 0; i--){
			int j = (int) Math.floor( r() * (i + 1) );
			T t = a.get( i );
			a.set( i, a.get( j ) );
			a.set( j, t );
		}
		return a;
	}

	static double hash( int x, int y, int s ){
		int h = x * 374761393 + y * 668265263 + (s + 1) * 1442695041;
		h = (h ^ (h >>> 13)) * 1274126177;
		return ((h ^ (h >>> 16)) & 0xFFFFFFFFL) / 4294967296.0;
	}

	static double hyp( double a, double b ){
		return Math.sqrt( a*a + b*b );
	}

	//--- cells

	static boolean on( int x, int y ){ return x >= 0 && y >= 0 && x < N && y < N; }
	static boolean inb( int x, int y ){ return x > 0 && y > 0 && x < N-1 && y < N-1; }
	public boolean open( int x, int y ){ return on( x, y ) && K[y][x] != ROCK; }
	public int kind( int x, int y ){ return on( x, y ) ? K[y][x] : ROCK; }
	//the very edge of a map cannot be walked on in the game
	boolean walk( int x, int y ){ return inb( x, y ) && K[y][x] != ROCK && K[y][x] != SHAFT && !solid[y][x]; }

	//how many cells can be walked to from the start, without those blocked
	int reach( boolean[][] block ){
		boolean[][] seen = new boolean[N][N];
		int[] q = new int[N*N];
		int n = 1;
		q[0] = start;
		seen[start / N][start % N] = true;
		for (int i = 0; i < n; i++){
			for (int[] d : N4){
				int X = q[i] % N + d[0], Y = q[i] / N + d[1];
				if (!walk( X, Y ) || seen[Y][X] || (block != null && block[Y][X])) continue;
				seen[Y][X] = true;
				q[n++] = Y*N + X;
			}
		}
		return n;
	}

	//steps from the start to the lift's room: the elite guards it, so it must not be the hero's neighbour
	public int stepsToLift(){
		Room lf = byTag( "lift" );
		int[] dist = new int[N*N], q = new int[N*N];
		int n = 1;
		q[0] = start;
		dist[start] = 1;
		for (int i = 0; i < n; i++){
			int x = q[i] % N, y = q[i] / N;
			if (x >= lf.x && x < lf.x + lf.w && y >= lf.y && y < lf.y + lf.h) return dist[q[i]] - 1;
			for (int[] d : N4){
				int c = (y+d[1])*N + x + d[0];
				if (!walk( x+d[0], y+d[1] ) || dist[c] > 0) continue;
				dist[c] = dist[q[i]] + 1;
				q[n++] = c;
			}
		}
		return 0;
	}

	int total(){
		int n = 0;
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (walk( x, y )) n++;
		return n;
	}

	private void wide( int x, int y ){
		for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++){
			if (inb( x+i, y+j ) && K[y+j][x+i] != SHAFT) K[y+j][x+i] = GAL;
		}
	}

	private int[] depths(){
		ArrayList<Integer> a = new ArrayList<>();
		a.add( ri( 9, 19 ) );
		while (a.size() < 3){
			int d = ri( 9, 19 ), p = a.get( a.size() - 1 );
			if (Math.abs( d - p ) >= 4) a.add( d );
			else if (r() < .12) a.add( p );
		}
		return new int[]{ a.get( 0 ), a.get( 1 ), a.get( 2 ) };
	}

	private int[] cut(){
		int a = ri( MID-10, MID-4 );
		return new int[]{ a, ri( MID+4, MID+10 ) };
	}

	private static int far( int d ){ return N - 1 - d; }

	private static void pts( ArrayList<int[]> P, int... v ){
		for (int i = 0; i < v.length; i += 2) P.add( new int[]{ v[i], v[i+1] } );
	}

	public boolean hasSluice(){ return drain.length > 0; }

	//the sluice room's water; false if it cannot get out
	private boolean sewer( Room sluice ){
		//the sluice room's water runs through its side wall to the edge of the map
		for (int y = sluice.y+1; y < sluice.y+sluice.h-1; y++) for (int x = sluice.x+1; x < sluice.x+sluice.w-1; x++){
			if (Math.abs( y - sluice.cy ) <= 1) K[y][x] = WATER;
		}
		for (int d : sluice.cx < N/2 ? new int[]{-1, 1} : new int[]{1, -1}){
			int a = d < 0 ? sluice.x : sluice.x + sluice.w - 1, n = d < 0 ? a + 1 : N - a;
			if (n > 7) continue;
			boolean ok = true;
			for (int i = 0; i < n && ok; i++) for (int j = -2; j <= 2 && ok; j++){
				int x = a + d*i;
				ok = K[sluice.cy+j][x] == ROCK && (i == 0 || R[sluice.cy+j][x] < 0);
			}
			if (!ok) continue;
			for (int i = 0; i < n; i++){
				int x = a + d*i;
				for (int j = -3; j <= 2; j++) ST[sluice.cy+j][x] = L_STONE;
				for (int j = -1; j <= 1; j++) K[sluice.cy+j][x] = WATER;
			}
			drain = new int[]{d, a, sluice.cy, n};
			break;
		}
		return hasSluice();
	}

	//makes one layout; false if something found no place. holeX, holeY: the village's broken floor lies above here, or -1
	public boolean generate( int seed, int holeX, int holeY ){
		this.seed = seed;
		state = seed*7919 + 13;
		for (int[] a : R) Arrays.fill( a, -1 );
		for (int[] a : info) Arrays.fill( a, -1 );

		//1. the cave with the shaft
		for (int y = MID-10; y < MID+11; y++) for (int x = MID-12; x < MID+13; x++){
			double a = Math.atan2( y-MID, x-MID ), w = 1 + .10*Math.sin( a*3 + seed ) + .07*Math.sin( a*5 + seed*2. );
			if (hyp( (x-MID)/8.4, (y-MID)/6.6 ) < w) K[y][x] = CAVE;
			if (hyp( (x-MID)/4.3, (y-MID)/2.9 ) < 1) K[y][x] = SHAFT;
		}

		gap = ri( 0, 3 );
		fence();

		//2. the gallery round it: each side bends twice and lies at a different distance from the edge
		int[] top = depths(), rig = depths(), bot = depths(), lef;
		do lef = depths(); while (lef[1] < SLUICE_X+SLUICE_W+3 || lef[1] > SLUICE_X+SLUICE_W+6);
		ArrayList<int[]> P = new ArrayList<>();
		int[] c = cut();
		pts( P, lef[0],top[0], c[0],top[0], c[0],top[1], c[1],top[1], c[1],top[2], far( rig[0] ),top[2] );
		c = cut();
		pts( P, far( rig[0] ),c[0], far( rig[1] ),c[0], far( rig[1] ),c[1], far( rig[2] ),c[1], far( rig[2] ),far( bot[2] ) );
		c = cut();
		pts( P, c[1],far( bot[2] ), c[1],far( bot[1] ), c[0],far( bot[1] ), c[0],far( bot[0] ), lef[2],far( bot[0] ) );
		//on the west side it goes round the sluice room, which is always in the same place
		c = new int[]{ ri( MID-10, SLUICE_Y-5 ), ri( SLUICE_Y+SLUICE_H+4, MID+10 ) };
		pts( P, lef[2],c[1], lef[1],c[1], lef[1],c[0], lef[0],c[0] );
		for (int i = 0; i < P.size(); i++){
			int[] p = P.get( i ), q = P.get( (i+1) % P.size() );
			int x = p[0], y = p[1];
			while (x != q[0] || y != q[1]){
				ring.add( new int[]{x, y} );
				x += Integer.signum( q[0] - x );
				y += Integer.signum( q[1] - y );
			}
		}
		for (int[] p : ring){
			wide( p[0], p[1] );
			RAIL[p[1]][p[0]] = true;
		}

		//three wide ways to the shaft, one of them with rails
		List<int[]> dirs = shuf( new ArrayList<>( Arrays.asList( new int[]{0,-1}, new int[]{0,1}, new int[]{-1,0}, new int[]{1,0} ) ) );
		for (int k = 0; k < 3; k++){
			int dx = dirs.get( k )[0], dy = dirs.get( k )[1];
			int x = MID + dx*8 + (dy != 0 ? ri( -2, 2 ) : 0);
			int y = MID + dy*6 + (dx != 0 ? ri( -1, 1 ) : 0);
			ArrayList<int[]> s = new ArrayList<>();
			while (inb( x, y ) && !RAIL[y][x]){
				s.add( new int[]{x, y} );
				x += dx;
				y += dy;
			}
			for (int[] p : s){
				wide( p[0], p[1] );
				if (k == 0) RAIL[p[1]][p[0]] = true;
			}
			spokes.add( s );
		}

		//uneven walls: a few wider places where carts used to wait, and here and there a cell more
		for (int k = 0; k < 4; k++){
			int[] p = ring.get( (int) Math.floor( r() * ring.size() ) );
			int a = p[0], b = p[1];
			for (int j = -3; j <= 3; j++) for (int i = -3; i <= 3; i++){
				if (hyp( i, j ) < 2.3 + hash( a+i, b+j, seed+3 )*.9 && inb( a+i, b+j ) && K[b+j][a+i] == ROCK) K[b+j][a+i] = GAL;
			}
		}
		ArrayList<int[]> more = new ArrayList<>();
		for (int y = 3; y < N-3; y++) for (int x = 3; x < N-3; x++){
			if (K[y][x] != ROCK) continue;
			int n = 0;
			for (int[] d : N4) if (K[y+d[1]][x+d[0]] != ROCK) n++;
			if (n > 0 && hash( x>>1, y>>1, seed+4 ) < .34 && hash( x, y, seed+6 ) < .85) more.add( new int[]{x, y} );
		}
		for (int[] p : more) K[p[1]][p[0]] = GAL;

		//3. rooms
		double A0 = r()*Math.PI*2 - Math.PI;
		Room blocked = spur( "blocked" );
		if (blocked == null) return false;
		Room sluice = add( "sluice", SLUICE_W, SLUICE_H, FLAG, true, Double.NaN, false );
		Room st = add( "start", 7, 7, CAVE, false, A0, true );
		Room dn = add( "down", 7, 7, CAVE, false, A0 + Math.PI, true );
		Room lf = add( "lift", 10, 9, CAVE, false, A0 + Math.PI*(r() < .5 ? .6 : -.6), true );
		if (sluice == null || st == null || dn == null || lf == null) return false;
		Room sw = add( "switch", 6, 6, WOOD, true, Double.NaN, false ); //early: it needs the rails right before its door
		if (sw == null) return false;
		//early, too: not everywhere two mouths can lie opposite each other, or one to the south
		if (add( "oil", 9, 7, WOOD, false, Double.NaN, false ) == null || add( "eye", 7, 7, CAVE, true, Double.NaN, false ) == null) return false;
		add( "dig", 11, 9, CAVE, false, Double.NaN, false );
		add( "dig", 10, 8, CAVE, false, Double.NaN, false );
		add( "rest", 8, 6, WOOD, false, Double.NaN, false );
		add( "store", 8, 6, WOOD, false, Double.NaN, false );
		add( "rest", 7, 6, WOOD, false, Double.NaN, false );
		add( "dig", 8, 7, CAVE, false, Double.NaN, false );
		add( "store", 7, 6, WOOD, false, Double.NaN, false );
		for (String t : new String[]{ "dig", "rest", "store" }) if (byTag( t ) == null) return false;

		if (!sewer( sluice )) return false;

		start = ladderFoot( st );
		if (start < 0) return false;
		down = dn.cy*N + dn.cx;
		if (K[dn.cy][dn.cx] != CAVE) return false;
		if (Math.max( Math.abs( start%N - down%N ), Math.abs( start/N - down/N ) ) < VillageLevel.WAYS_APART) return false;
		if (reach( null ) != total()) return false;

		if (!layCart( sw )) return false;

		//4. cracked supports: at the mouths of rooms, and at most one across a wide way without rails. Even with all of them
		// broken, every place can be reached
		int all = total();
		boolean[][] blk = new boolean[N][N];
		ArrayList<int[]> wideWay = new ArrayList<>( spokes.get( 1 ) );
		wideWay.addAll( spokes.get( 2 ) );
		for (int[] p : shuf( wideWay )){
			int x = p[0], y = p[1];
			boolean v = !open( x-2, y ) && !open( x+2, y ) && open( x-1, y ) && open( x+1, y ) && open( x-1, y-1 ) && open( x+1, y+1 );
			boolean h = !open( x, y-2 ) && !open( x, y+2 ) && open( x, y-1 ) && open( x, y+1 ) && open( x-1, y-1 ) && open( x+1, y+1 );
			if (v != h && support( x, y, v, true, blk, all )) break;
		}
		for (int[] p : shuf( new ArrayList<>( tunnels ) )){
			int x = p[0], y = p[1];
			boolean v = !open( x-1, y ) && !open( x+1, y ) && open( x, y-1 ) && open( x, y+1 );
			boolean h = !open( x, y-1 ) && !open( x, y+1 ) && open( x-1, y ) && open( x+1, y );
			if (v != h) support( x, y, v, false, blk, all );
		}
		if (weak.size() < MINWEAK) return false;

		return furnish( blocked, holeX, holeY );
	}

	private Room byTag( String tag ){
		for (Room o : rooms) if (o.tag.equals( tag )) return o;
		return null;
	}

	private boolean fits( int x, int y, int w, int h ){
		if (x < 1 || y < 1 || x+w > N-1 || y+h > N-1) return false;
		for (int j = y-2; j < y+h+2; j++) for (int i = x-2; i < x+w+2; i++){
			if (on( i, j ) && (K[j][i] != ROCK || R[j][i] >= 0)) return false;
		}
		return true;
	}

	private static double dAng( double a, double b ){
		double d = Math.abs( a - b ) % (2*Math.PI);
		return d > Math.PI ? 2*Math.PI - d : d;
	}

	//a wide gallery from the ring to the edge of the map
	private Room spur( String tag ){
		for (int[] d : shuf( new ArrayList<>( Arrays.asList( N4 ) ) )){
			int dx = d[0], dy = d[1];
			for (int[] p : shuf( new ArrayList<>( ring ) )){
				int x = p[0] + dx*2, y = p[1] + dy*2;
				boolean ok = true;
				ArrayList<int[]> c = new ArrayList<>();
				while (inb( x, y )){
					for (int t = -2; t <= 2 && ok; t++){
						int a = x + (dy != 0 ? t : 0), b = y + (dx != 0 ? t : 0);
						if (!inb( a, b )) ok = Math.abs( t ) == 2;
						else ok = (K[b][a] == ROCK || c.isEmpty()) && R[b][a] < 0;
					}
					if (!ok) break;
					c.add( new int[]{x, y} );
					x += dx;
					y += dy;
				}
				if (!ok || c.size() < 5 || c.size() > 14) continue;
				for (int[] q : c) wide( q[0], q[1] );
				int[] e = c.get( c.size()-1 );
				Room o = new Room();
				o.tag = tag;
				o.cx = e[0];
				o.cy = e[1];
				o.dx = dx;
				o.dy = dy;
				o.cells = c;
				rooms.add( o );
				return o;
			}
		}
		return null;
	}

	//places in a room's wall from which the gallery lies straight ahead, 2 to 6 cells away: x, y, dx, dy, steps
	private ArrayList<int[]> mouths( int x, int y, int w, int h, int kind, boolean rails ){
		ArrayList<int[]> L = new ArrayList<>();
		int e = kind == CAVE ? 2 : 1;
		for (int i = x+e; i < x+w-e; i++){
			mouth( L, i, y, 0, -1, rails );
			mouth( L, i, y+h-1, 0, 1, rails );
		}
		for (int j = y+e; j < y+h-e; j++){
			mouth( L, x, j, -1, 0, rails );
			mouth( L, x+w-1, j, 1, 0, rails );
		}
		return L;
	}

	private void mouth( ArrayList<int[]> L, int a, int b, int dx, int dy, boolean rails ){
		for (int k = 1; k <= 6; k++){
			int X = a + dx*k, Y = b + dy*k;
			if (!inb( X, Y ) || R[Y][X] >= 0) return;
			if (K[Y][X] == GAL || K[Y][X] == CAVE){
				if (k > 1 && (!rails || ringAhead( X, Y, dx, dy ) >= 0)) L.add( new int[]{a, b, dx, dy, k} );
				return;
			}
			if (K[Y][X] != ROCK) return;
		}
	}

	//the ring cell met going straight on from here, within a few cells, or -1
	private int ringAhead( int x, int y, int dx, int dy ){
		for (int k = 0; k < 5; k++, x += dx, y += dy){
			if (!inb( x, y ) || K[y][x] != GAL) return -1;
			if (RAIL[y][x]) return ringAt( x, y );
		}
		return -1;
	}

	private int ringAt( int x, int y ){
		for (int i = 0; i < ring.size(); i++) if (ring.get( i )[0] == x && ring.get( i )[1] == y) return i;
		return -1;
	}

	private void join( Room o, int[] m ){
		for (int k = 1; k < m[4]; k++){
			int X = m[0] + m[2]*k, Y = m[1] + m[3]*k;
			K[Y][X] = o.kind == CAVE ? CAVE : GAL;
			//both mouths of the oil store have to stay open: no cracked support there
			if (!o.tag.equals( "oil" )) tunnels.add( new int[]{X, Y} );
		}
		if (o.tag.equals( "eye" )){
			K[m[1]][m[0]] = DOOR;
		} else if (o.kind == CAVE){
			int a = m[0], b = m[1];
			for (int t = 0; t < 5 && on( a, b ) && K[b][a] == ROCK; t++){
				K[b][a] = CAVE;
				a -= m[2];
				b -= m[3];
			}
		} else {
			K[m[1]][m[0]] = o.lock ? LOCK : o.tag.equals( "oil" ) ? WOOD : DOOR; //the oil store's doors are long gone
		}
		o.doors.add( m );
	}

	private Room add( String tag, int w, int h, int kind, boolean one, double near, boolean outer ){
		boolean edge = tag.equals( "sluice" ), rails = tag.equals( "switch" ), oily = tag.equals( "oil" ), eyes = tag.equals( "eye" );
		for (int t = 0; t < 6000; t++){
			if (oily && t > 0){ //lying or standing
				int s = w;
				w = h;
				h = s;
			}
			int cut = edge || rails || oily || eyes ? 0 : t > 4800 ? 2 : t > 2600 ? 1 : 0;
			int ww = Math.max( Math.min( w, 6 ), w-cut ), hh = Math.max( Math.min( h, one || w < 9 ? 5 : 6 ), h-cut );
			int x = edge ? SLUICE_X : ri( 2, N-ww-2 ), y = edge ? SLUICE_Y : ri( 2, N-hh-2 );
			if (!fits( x, y, ww, hh )){
				if (edge) return null;
				continue;
			}
			int cx = x + (ww>>1), cy = y + (hh>>1);
			if (!Double.isNaN( near ) && dAng( Math.atan2( cy-MID, cx-MID ), near ) > (t < 3000 ? .55 : 1.2)) continue;
			if (outer && hyp( cx-MID, cy-MID ) < 17 && t < 3000) continue;
			List<int[]> ms = shuf( mouths( x, y, ww, hh, kind, rails ) );
			//nothing can look out of a wall that is seen from behind, so the eyes' room is entered from there
			if (eyes) ms.removeIf( m -> m[3] != 1 );
			//its door always looks east, away from the sewer
			if (edge) ms.removeIf( m -> m[2] != 1 );
			if (ms.isEmpty()) continue;
			int[] m1 = ms.get( 0 ), m2 = null;
			if (!one){
				for (int[] a : ms){
					//a monster is to be led through the oil store: in on one side, out on another
					for (int[] b : ms) if (oily ? through( a, b, t ) : Math.abs( a[0]-b[0] ) + Math.abs( a[1]-b[1] ) >= 4){
						m2 = b;
						break;
					}
					if (m2 != null){
						m1 = a;
						break;
					}
				}
				if (m2 == null) continue;
			}
			Room o = new Room();
			o.tag = tag;
			o.x = x;
			o.y = y;
			o.w = ww;
			o.h = hh;
			o.cx = cx;
			o.cy = cy;
			o.kind = kind;
			o.lock = edge || rails;
			int id = rooms.size();
			rooms.add( o );
			for (int j = y; j < y+hh; j++) for (int i = x; i < x+ww; i++){
				R[j][i] = id;
				boolean e = i == x || j == y || i == x+ww-1 || j == y+hh-1;
				if (eyes){
					if (!e) K[j][i] = CAVE;
				} else if (kind == CAVE){
					double d = hyp( (i-cx+(ww%2 != 0 ? 0 : .5))/(ww/2.-.6), (j-cy+(hh%2 != 0 ? 0 : .5))/(hh/2.-.6) );
					if (!e && d < .93 + .34*(hash( i>>1, j>>1, seed )-.4) + .12*(hash( i, j, seed+1 )-.5)) K[j][i] = CAVE;
				} else if (!e) K[j][i] = kind;
				else ST[j][i] = kind == WOOD ? L_WOOD : L_STONE;
			}
			if (K[cy][cx] == ROCK) K[cy][cx] = kind;
			join( o, m1 );
			if (m2 != null) join( o, m2 );
			return o;
		}
		return null;
	}

	private static boolean through( int[] a, int[] b, int t ){
		int apart = Math.abs( a[0]-b[0] ) + Math.abs( a[1]-b[1] );
		if (a[2] == -b[2] && a[3] == -b[3]) return true;
		return t > 2500 && a[2] != b[2] && a[3] != b[3] && apart >= 6;
	}


	private boolean layCart( Room sw ){
		int[] m = sw.doors.get( 0 );
		//from inside the room (2 cells behind the door) out to the ring
		ArrayList<int[]> branch = new ArrayList<>();
		int j = -1;
		for (int k = -2; k < 12; k++){
			int x = m[0] + m[2]*k, y = m[1] + m[3]*k;
			if (!open( x, y )) return false;
			if (RAIL[y][x]){
				j = ringAt( x, y );
				break;
			}
			branch.add( new int[]{x, y} );
		}
		if (j < 0) return false;

		ArrayList<int[]> ways = new ArrayList<>();
		for (int d = 20; d <= 36; d++){
			ways.add( new int[]{1, d} );
			ways.add( new int[]{-1, d} );
		}
		int n = ring.size();
		for (int[] way : shuf( ways )){
			int at = Math.floorMod( j + way[0]*way[1], n );
			int[] c = ring.get( at ), a = ring.get( Math.floorMod( at-1, n ) ), b = ring.get( (at+1) % n );
			int dx = Integer.signum( b[0]-a[0] ), dy = Integer.signum( b[1]-a[1] );
			if (dx != 0 && dy != 0) continue; //in a bend
			for (int s : r() < .5 ? new int[]{1, -1} : new int[]{-1, 1}){
				int lx = c[0] + dy*s, ly = c[1] + dx*s, ox = c[0] - dy*s, oy = c[1] - dx*s;
				//the lever stands by the wall, the other side of the gallery stays free
				if (kind( lx, ly ) != GAL || RAIL[ly][lx] || open( lx+dy*s, ly+dx*s ) || kind( ox, oy ) != GAL || RAIL[oy][ox]) continue;
				solid[ly][lx] = solid[c[1]][c[0]] = true;
				if (reach( null ) != total()){
					solid[ly][lx] = solid[c[1]][c[0]] = false;
					continue;
				}

				ArrayList<int[]> path = new ArrayList<>();
				for (int i = way[1]; i >= 0; i--) path.add( ring.get( Math.floorMod( j + way[0]*i, n ) ) );
				for (int i = branch.size()-1; i >= 0; i--) path.add( branch.get( i ) );
				cartPath = new int[path.size()];
				for (int i = 0; i < cartPath.length; i++) cartPath[i] = path.get( i )[1]*N + path.get( i )[0];
				cartDoor = cartPath.length - 3;
				lever = ly*N + lx;
				//the rails lead up to the door, not into the room
				for (int i = 3; i < branch.size(); i++) RAIL[branch.get( i )[1]][branch.get( i )[0]] = true;
				//the cart lies here in the end: nothing else is put where it would shut the way in
				int end = cartPath[cartPath.length-1];
				solid[end/N][end%N] = true;
				return reach( null ) == total();
			}
		}
		return false;
	}

	private boolean onCartPath( int x, int y ){
		for (int c : cartPath) if (c == y*N + x) return true;
		return false;
	}

	private boolean support( int x, int y, boolean v, boolean wide, boolean[][] blk, int all ){
		if (weak.size() >= MAXWEAK) return false;
		for (int[] w : weak) if (hyp( w[0]-x, w[1]-y ) < 7) return false;
		ArrayList<int[]> cs = new ArrayList<>();
		for (int t = wide ? -1 : 0; t <= (wide ? 1 : 0); t++) cs.add( v ? new int[]{x+t, y} : new int[]{x, y+t} );
		for (int[] c : cs){
			if (solid[c[1]][c[0]] || onCartPath( c[0], c[1] )) return false;
			for (int[] d : N8){
				int k = kind( c[0]+d[0], c[1]+d[1] );
				if (k == DOOR || k == LOCK || k == SHAFT) return false;
			}
		}
		int blocked = 0;
		for (int[] c : cs) blk[c[1]][c[0]] = true;
		for (boolean[] row : blk) for (boolean b : row) if (b) blocked++;
		if (reach( blk ) == all - blocked){
			weak.add( new int[]{x, y, v ? 1 : 0, wide ? 1 : 0} );
			return true;
		}
		for (int[] c : cs) blk[c[1]][c[0]] = false;
		return false;
	}

	//--- what stands where

	final boolean[][] used = new boolean[N][N];
	int reached;

	boolean free( int x, int y ){
		return walk( x, y ) && !PUD[y][x] && K[y][x] != DOOR && K[y][x] != LOCK && !used[y][x];
	}

	void light( double x, double y, double reach, int colour ){
		lights.add( new int[]{ (int) Math.round( x*10 ), (int) Math.round( y*10 ), (int) Math.round( reach*10 ), colour } );
	}

	//draws a thing with its lower edge on the cell's, in the middle of it
	void draw( Thing t, int x, int y, int dy, boolean hides ){
		things.add( new int[]{ t.ordinal(), x*16 + Math.round( (16-t.w)/2f ), (y+1)*16 - t.h + dy, (y+1)*16 + dy, hides ? y*16 : -1 } );
		info[y][x] = t.ordinal();
	}

	//a ladder against the wall behind this cell, and boards on the cell: that is where one climbs
	void ladder( int x, int y ){
		things.add( new int[]{ Thing.STEP.ordinal(), x*16, y*16+4, y*16, -1 } );
		draw( Thing.LADDER, x, y, -7, false );
	}

	//a cell of the room right below its back wall, as near its middle as can be; better where the wall runs straight
	int ladderFoot( Room o ){
		for (int strict = 1; strict >= 0; strict--) for (int dx : new int[]{ 0, -1, 1, -2, 2 }){
			int x = o.cx+dx, y = o.cy;
			while (y > o.cy-5 && open( x, y-1 )) y--;
			if (K[y][x] != CAVE || !walk( x, y ) || !walk( x, y+1 ) || open( x, y-1 ) || open( x, y-2 )) continue;
			if (strict == 1 && (open( x-1, y-1 ) || open( x+1, y-1 ) || !open( x-1, y ) || !open( x+1, y ))) continue;
			return y*N + x;
		}
		return -1;
	}

	//blocks these cells, unless the hero could then no longer reach everything else
	boolean block( int... cells ){
		for (int c : cells) if (solid[c/N][c%N]) return false;
		for (int c : cells) solid[c/N][c%N] = true;
		int now = reach( null );
		if (now == reached - cells.length && chestsInReach()){
			reached = now;
			return true;
		}
		for (int c : cells) solid[c/N][c%N] = false;
		return false;
	}

	//can the hero still stand beside every chest?
	private boolean chestsInReach(){
		for (int[] c : chests){
			boolean ok = false;
			for (int[] d : N4) ok |= walk( c[0] % N + d[0], c[0] / N + d[1] );
			if (!ok) return false;
		}
		return true;
	}

	boolean at( Thing t, int x, int y ){
		if (t.blocks && !block( y*N + x )) return false;
		used[y][x] = true;
		draw( t, x, y, 0, t.blocks );
		return true;
	}

	//nobody walks over a chest, so it counts as blocked while the rest is placed
	boolean chest( int x, int y, LootChest.Kind kind ){
		if (!free( x, y ) || !block( y*N + x )) return false;
		used[y][x] = true;
		chests.add( new int[]{ y*N + x, kind.ordinal() } );
		return true;
	}

	private ArrayList<int[]> cells( Room o ){
		ArrayList<int[]> a = new ArrayList<>();
		for (int y = o.y; y < o.y+o.h; y++) for (int x = o.x; x < o.x+o.w; x++) if (free( x, y )) a.add( new int[]{x, y} );
		return a;
	}

	private boolean doorNear( int x, int y ){
		for (int[] d : N4){
			int k = kind( x+d[0], y+d[1] );
			if (k == DOOR || k == LOCK) return true;
		}
		return false;
	}

	int wallish( int x, int y ){
		int n = 0;
		for (int[] d : N4) if (!open( x+d[0], y+d[1] )) n++;
		return n;
	}

	//free cells along the walls of a room
	private List<int[]> edges( Room o ){
		ArrayList<int[]> c = cells( o );
		c.removeIf( p -> doorNear( p[0], p[1] ) || wallish( p[0], p[1] ) == 0 );
		return shuf( c );
	}

	private void scatter( Room o, int n, Thing... ts ){
		int k = 0;
		for (int[] p : edges( o )){
			if (k >= n) break;
			if (at( ts[k % ts.length], p[0], p[1] )) k++;
		}
	}

	private boolean chestIn( Room o, LootChest.Kind kind ){
		for (int[] c : edges( o )) if (chest( c[0], c[1], kind )) return true;
		for (int[] c : shuf( cells( o ) )) if (chest( c[0], c[1], kind )) return true;
		return false;
	}

	void wallLamp( int x, int y ){
		things.add( new int[]{ Thing.WALL_LAMP.ordinal(), x*16+4, (y-1)*16+2, y*16+1, -1 } );
		info[y-1][x] = Thing.WALL_LAMP.ordinal();
		light( x+.5, y+.2, 6.5, 0 );
	}

	private boolean furnish( Room blocked, int holeX, int holeY ){
		Room st = byTag( "start" ), dn = byTag( "down" ), lf = byTag( "lift" ), sl = byTag( "sluice" );
		reached = reach( null );

		puddles( blocked, st );

		//the ways in and out of rooms stay free
		for (int[] w : weak){
			for (int t = -w[3]; t <= w[3]; t++){
				int x = w[0] + (w[2] == 1 ? t : 0), y = w[1] + (w[2] == 1 ? 0 : t);
				used[y][x] = true;
				info[y][x] = Thing.SUPPORT.ordinal();
			}
		}
		for (Room o : rooms) for (int[] d : o.doors){
			int px = d[3] != 0 ? 1 : 0, py = d[2] != 0 ? 1 : 0;
			for (int k = -2; k <= 6; k++){
				int a = d[0] + d[2]*k, b = d[1] + d[3]*k;
				if (!on( a, b )) break;
				used[b][a] = true;
				if (k > 0 && R[b][a] < 0 && open( a+px, b+py ) && open( a-px, b-py )) break;
			}
		}
		for (int c : cartPath) used[c/N][c%N] = true;
		used[lever/N][lever%N] = true;
		int sx = start % N, sy = start / N;
		used[sy][sx] = used[sy+1][sx] = true;
		light( lever%N + .5, lever/N + .5, 6, 0 );

		//start: a ladder up to the village
		ladder( sx, sy );
		light( sx+.5, sy+1, 6, 0 );
		scatter( st, 2, Thing.CRATE, Thing.LAMP );

		//the way on to floor 3
		if (!walk( down%N, down/N )) return false;
		things.add( new int[]{ Thing.STAIRS.ordinal(), dn.cx*16-7, dn.cy*16-6, 0, -1 } );
		for (int i = -1; i <= 1; i++) used[dn.cy][dn.cx+i] = true;
		info[dn.cy][dn.cx] = Thing.STAIRS.ordinal();
		light( dn.cx+.5, dn.cy-1.5, 5, 0 );
		scatter( dn, 2, Thing.CRYSTAL_S, Thing.RUBBLE );

		//the ore lift
		ArrayList<Integer> foot = new ArrayList<>();
		for (int j = -1; j <= 0; j++) for (int i = -1; i <= 1; i++){
			if (walk( lf.cx+i, lf.cy+j )) foot.add( (lf.cy+j)*N + lf.cx+i );
		}
		int[] f = new int[foot.size()];
		for (int i = 0; i < f.length; i++) f[i] = foot.get( i );
		if (f.length < 5 || !block( f ) || !walk( lf.cx, lf.cy+1 )) return false;
		for (int c : f) info[c/N][c%N] = Thing.LIFT.ordinal();
		for (int i = -2; i <= 2; i++) for (int j = -3; j <= 1; j++) if (on( lf.cx+i, lf.cy+j )) used[lf.cy+j][lf.cx+i] = true;
		things.add( new int[]{ Thing.LIFT.ordinal(), lf.cx*16-20, (lf.cy+1)*16-58, (lf.cy+1)*16+4, (lf.cy-1)*16 } );
		scatter( lf, 1, Thing.WINCH );
		light( lf.cx-1, lf.cy+1, 6.5, 0 );
		light( lf.cx+2.5, lf.cy+1, 6.5, 0 );
		scatter( lf, 4, Thing.ORE, Thing.CART_EMPTY, Thing.RUBBLE, Thing.LAMP );

		//the sluice room
		if (sl != null){
			for (int i = -1; i <= 1; i++) if (K[sl.y][sl.cx+i] == ROCK){
				wallLamp( sl.cx+i, sl.y+1 );
				break;
			}
			light( sl.cx, sl.cy, 6, 0 );
			for (int[] p : new int[][]{ {sl.x+1, sl.y+1}, {sl.x+sl.w-2, sl.y+sl.h-2} }){
				chest( p[0], p[1], LootChest.Kind.SLUICE );
			}
			if (free( sl.x+sl.w-2, sl.y+1 )) at( Thing.CRYSTAL_S, sl.x+sl.w-2, sl.y+1 );
			if (free( sl.x+1, sl.y+sl.h-2 )) at( Thing.CRYSTAL, sl.x+1, sl.y+sl.h-2 );
		}

		//under the village's broken floor: the nearest ordinary room
		if (holeX >= 0){
			Room best = null;
			for (Room o : rooms){
				if (!o.tag.equals( "dig" ) && !o.tag.equals( "rest" ) && !o.tag.equals( "store" )) continue;
				if (best == null || hyp( o.cx-holeX, o.cy-holeY ) < hyp( best.cx-holeX, best.cy-holeY )) best = o;
			}
			int d = Integer.MAX_VALUE;
			for (int[] p : cells( best )){
				int q = Math.abs( p[0]-best.cx ) + Math.abs( p[1]-best.cy );
				if (q < d && !doorNear( p[0], p[1] )){
					d = q;
					landing = p[1]*N + p[0];
				}
			}
			if (landing >= 0){
				at( Thing.PLANKS, landing%N, landing/N );
				light( landing%N + .5, landing/N + .5, 4.5, 1 );
			}
		}

		for (Room o : rooms) if (!furnish( o )) return false;
		ArrayList<Integer> calm = new ArrayList<>();
		for (Room o : rooms) if (Arrays.asList( "lift", "oil", "eye", "switch" ).contains( o.tag )) calm.addAll( Arrays.asList( o.x, o.y, o.w, o.h ) );
		quiet = array( calm );

		//the way to other maps is buried
		ArrayList<int[]> tail = new ArrayList<>();
		for (int t = 0; t < 4; t++) for (int k = -1; k <= 1; k++){
			int i = blocked.cells.size()-1-t;
			if (i < 0) continue;
			int x = blocked.cells.get( i )[0] + (blocked.dy != 0 ? k : 0), y = blocked.cells.get( i )[1] + (blocked.dx != 0 ? k : 0);
			if (!free( x, y ) || (t == 3 && hash( x, y, 60 ) >= .5)) continue;
			used[y][x] = true;
			if (t < 3){
				solid[y][x] = true;
				draw( hash( x, y, 61 ) < .6 ? Thing.RUBBLE : Thing.ORE, x, y, 0, true );
				info[y][x] = Thing.BURIED.ordinal();
			} else {
				tail.add( new int[]{ x, y } );
			}
		}
		reached = reach( null );
		if (reached != total()) return false;
		for (int[] p : tail) if (block( p[1]*N + p[0] )) draw( Thing.RUBBLE, p[0], p[1], 0, true );

		lamps();

		//carts left on the rails, but none where the empty one runs
		ArrayList<int[]> got = new ArrayList<>();
		for (int[] p : shuf( new ArrayList<>( ring ) )){
			int x = p[0], y = p[1];
			if (got.size() >= 3) break;
			if (K[y][x] != GAL || !RAIL[y][x-1] || !RAIL[y][x+1] || RAIL[y-1][x] || RAIL[y+1][x] || !free( x, y )) continue;
			if (hyp( x - cartPath[0]%N, y - cartPath[0]/N ) < 13 || near( x, y, got, 13 ) || !block( y*N + x )) continue;
			got.add( p );
			used[y][x] = true;
			draw( got.size() % 2 == 0 ? Thing.CART : Thing.CART_EMPTY, x, y, -2, true );
		}
		//odds and ends along the walls
		Thing[] odds = { Thing.RUBBLE, Thing.ORE, Thing.CRATE, Thing.CART_TIPPED, Thing.STONE,
				Thing.BARREL, Thing.PICK, Thing.STONE, Thing.SACKS, Thing.RUBBLE };
		int n = 0;
		for (int[] p : shuf( roadside( true ) )){
			if (n >= 26) break;
			if (free( p[0], p[1] ) && !used[p[1]][p[0]-1] && !used[p[1]][p[0]+1]) at( odds[n % odds.length], p[0], p[1] );
			n++;
		}

		if (!safeToBreak()) return false;
		supports( blocked );

		//the level knows where the cart is: both ends of its run are free for now
		int end = cartPath[cartPath.length-1];
		solid[end/N][end%N] = solid[cartPath[0]/N][cartPath[0]%N] = false;
		for (int[] c : chests) solid[c[0]/N][c[0]%N] = false;
		info[lever/N][lever%N] = Thing.LEVER.ordinal();
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (K[y][x] == SHAFT) info[y][x] = Thing.SHAFT.ordinal();
		return true;
	}

	//nobody gets over the railing, but there is a way through where it is broken
	private void fence(){
		for (int dy = -4; dy <= 4; dy++) for (int dx = -5; dx <= 5; dx++){
			int x = MID+dx, y = MID+dy;
			if (K[y][x] == SHAFT || hyp( dx/4.95, dy/3.61 ) >= 1.05) continue;
			K[y][x] = CAVE;
			boolean way = gap % 2 == 0 ? dy == 0 && dx*(1-gap) > 0 : dx == 0 && dy*(2-gap) > 0;
			solid[y][x] = !way;
			info[y][x] = (way ? Thing.GAP : Thing.FENCE).ordinal();
		}
	}

	//where the hero stands who is about to fall
	public int brink(){
		return gap < 0 ? -1 : (MID + (gap % 2 == 0 ? 0 : 3*(2-gap)))*N + MID + (gap % 2 == 0 ? 5*(1-gap) : 0);
	}

	//--- the room at the bottom of the shaft (levels.ShaftBottomLevel): all there was of floor 3 until it got its caves (VeinLayout)

	public static MineLayout bottom( int seed ){
		MineLayout L = new MineLayout();
		L.bottom = true;
		L.seed = seed;
		L.state = seed*7919 + 13;
		for (int[] a : L.R) Arrays.fill( a, -1 );
		for (int[] a : L.info) Arrays.fill( a, -1 );
		L.cartPath = new int[]{};
		L.dig();
		return L;
	}

	private void dig(){
		for (int y = MID-8; y <= MID+8; y++) for (int x = MID-10; x <= MID+10; x++){
			double a = Math.atan2( y-MID, x-MID ), w = 1 + .09*Math.sin( a*3 + seed ) + .06*Math.sin( a*5 + seed*2. );
			if (hyp( (x-MID)/7.6, (y-MID)/5.6 ) < w) K[y][x] = CAVE;
			if (hyp( (x-MID)/2.7, (y-MID)/1.7 ) < 1) PUD[y][x] = true;
		}
		//where the rest of the floor will begin
		int side = r() < .5 ? -1 : 1;
		int edge = 5;
		for (int i = edge; i < 14; i++) for (int j = -2; j <= 2; j++) if (open( MID+side*i, MID+j )) edge = i+1; //no way round it
		//its door, barred from inside. One cell may lie between it and the room
		for (int i = edge-1; i > 0 && K[MID][MID+side*i] == ROCK; i--) K[MID][MID+side*i] = CAVE;
		down = MID*N + MID+side*edge;
		K[MID][MID+side*edge] = LOCK;
		for (int i = edge+1; i < edge+5; i++) for (int j = -1; j <= 1; j++) K[MID+j][MID+side*i] = TUN;
		//the ladder hangs on the back wall
		int lx = MID - side*3, ly = MID;
		while (open( lx, ly-1 )) ly--;
		start = ly*N + lx;
		landing = (MID+2)*N + MID;
		used[MID+2][MID] = used[MID+3][MID] = used[ly][lx] = used[ly+1][lx] = true;
		reached = reach( null );
		ladder( lx, ly );
		light( lx+.5, ly+1, 4, 0 );
		light( MID+side*(edge+1)+.5, MID+.5, 4, 0 );
		for (int i = edge+3; i < edge+5; i++) for (int j = -1; j <= 1; j++){
			int x = MID+side*i, y = MID+j;
			solid[y][x] = used[y][x] = true;
			draw( hash( x, y, 61 ) < .6 ? Thing.RUBBLE : Thing.ORE, x, y, 0, true );
			info[y][x] = Thing.BURIED.ordinal();
		}
		reached = reach( null );
		//the cart that broke the railing, and what it carried
		int cx = r() < .5 ? MID+3 : MID-2;
		at( Thing.CART_WRECK, cx, MID+3 );
		chest( cx-1, MID+4, LootChest.Kind.CARGO );
		//what fell down over the years, and what grows here
		ArrayList<int[]> wall = new ArrayList<>(), mid = new ArrayList<>();
		for (int y = MID-8; y <= MID+8; y++) for (int x = MID-8; x <= MID+8; x++){
			if (!free( x, y ) || Math.abs( x-MID ) > 7 || (Math.abs( y-MID ) < 2 && (x-MID)*side > 4)) continue;
			(wallish( x, y ) > 0 ? wall : mid).add( new int[]{x, y} );
		}
		Thing[] fell = { Thing.PLANKS, Thing.RUBBLE, Thing.PLANKS, Thing.STONE },
				grown = { Thing.CRYSTAL, Thing.CRYSTAL, Thing.ORE, Thing.CRYSTAL_S, Thing.CRYSTAL, Thing.RUBBLE, Thing.CRYSTAL_S };
		place( mid, fell, false );
		place( wall, grown, true );
		for (int[] c : chests) solid[c[0]/N][c[0]%N] = false;
		light( MID+.5, MID+.5, 8, 1 );
	}

	private void place( ArrayList<int[]> where, Thing[] what, boolean shines ){
		int n = 0;
		for (int[] p : shuf( where )){
			if (n == what.length) return;
			if (!free( p[0], p[1] ) || used[p[1]][p[0]-1] || used[p[1]][p[0]+1] || used[p[1]-1][p[0]] || used[p[1]+1][p[0]]) continue;
			if (!at( what[n], p[0], p[1] )) continue;
			if (shines && what[n] == Thing.CRYSTAL) light( p[0]+.5, p[1]+.5, 4, 1 );
			n++;
		}
	}

	private boolean furnish( Room o ){
		switch (o.tag){
			case "dig":
				chestIn( o, LootChest.Kind.MINER );
				scatter( o, 7, Thing.ORE, Thing.PICK, Thing.LAMP, Thing.RUBBLE, Thing.ORE, Thing.CRYSTAL_S, Thing.STONE );
				light( o.cx, o.cy, 6, 0 );
				break;
			case "rest":
				bed( Thing.BED_GREEN, o.x+1, o.y+1 );
				bed( Thing.BED_RED, o.x+3, o.y+1 );
				if (free( o.x+o.w-2, o.y+1 )) at( Thing.STOVE, o.x+o.w-2, o.y+1 );
				light( o.x+o.w-1.5, o.y+1.6, 7, 0 );
				light( o.cx, o.cy, 6, 0 );
				chestIn( o, LootChest.Kind.PIT_BOX );
				ArrayList<int[]> c = cells( o );
				c.removeIf( p -> doorNear( p[0], p[1] ) || p[1] <= o.y+2 );
				if (!c.isEmpty()) at( Thing.TABLE, c.get( c.size()/2 )[0], c.get( c.size()/2 )[1] );
				scatter( o, 1, Thing.FIREWOOD );
				break;
			case "store":
				chestIn( o, LootChest.Kind.PIT_CRATE );
				scatter( o, 6, Thing.CRATE, Thing.SACKS, Thing.ORE, Thing.BARREL, Thing.CRATE, Thing.SACKS );
				light( o.cx, o.cy, 6, 0 );
				break;
			case "oil":
				return oilStore( o );
			case "switch":
				if (!chestIn( o, LootChest.Kind.PIT_HIDDEN )) return false;
				scatter( o, 1, Thing.CRATE );
				light( o.cx, o.cy, 5, 0 );
				break;
			case "eye":
				crystal = o.cy*N + o.cx;
				used[o.cy][o.cx] = true;
				PUD[o.cy][o.cx] = false;
				for (int[] d : new int[][]{ {-3, 0}, {0, -3}, {3, 0} }){
					if (K[o.cy + d[1]][o.cx + d[0]] != ROCK) return false;
					info[o.cy + d[1]][o.cx + d[0]] = Thing.EYE.ordinal();
				}
				int grown = 0;
				for (int[] p : shuf( new ArrayList<>( Arrays.asList( new int[][]{ {-2, -2}, {2, -2}, {-2, 2}, {2, 2} } ) ) )){
					int x = o.cx + p[0], y = o.cy + p[1];
					if (grown < 2 && free( x, y ) && at( grown == 0 ? Thing.CRYSTAL_S : Thing.STONE, x, y )) grown++;
				}
				light( o.cx+.5, o.cy, 6, 1 );
				light( o.cx+.5, o.cy-1.8, 5, 1 );
				break;
		}
		return true;
	}


	private boolean oilStore( Room o ){
		int[] a = o.doors.get( 0 ), b = o.doors.get( 1 );
		int from = a[1]*N + a[0], to = b[1]*N + b[0];
		ArrayList<Integer> way = path( o, from, to );
		if (way == null) return false;

		//the chest stands by a wall, away from the oil
		for (int[] p : edges( o )){
			int c = p[1]*N + p[0];
			ArrayList<Integer> wood = new ArrayList<>();
			boolean ok = true;
			for (int[] d : N8){
				int x = p[0]+d[0], y = p[1]+d[1];
				if (!inside( o, x, y )) continue;
				if (way.contains( y*N + x )) ok = false;
				wood.add( y*N + x );
			}
			if (!ok || way.contains( c )) continue;

			ArrayList<Integer> wet = new ArrayList<>( way );
			if (!lead( o, wood, wet, c )) continue;
			wet.add( 0, (a[1]+a[3])*N + a[0]+a[2] );
			wet.add( (b[1]+b[3])*N + b[0]+b[2] );

			ArrayList<Integer> cans = new ArrayList<>(), shut = new ArrayList<>( wood );
			shut.add( c );
			if (!whole( o, shut )) continue;
			ArrayList<int[]> spots = new ArrayList<>();
			for (int y = o.y+1; y < o.y+o.h-1; y++) for (int x = o.x+1; x < o.x+o.w-1; x++) spots.add( new int[]{x, y} );
			for (int[] s : shuf( spots )){
				int q = s[1]*N + s[0];
				if (cans.size() == 2 || shut.contains( q ) || wet.contains( q ) || !beside( q, wet )) continue;
				if (cans.size() == 1 && hyp( cans.get( 0 ) % N - s[0], cans.get( 0 ) / N - s[1] ) < 3) continue;
				shut.add( q );
				if (whole( o, shut )) cans.add( q );
				else shut.remove( shut.size()-1 );
			}
			if (cans.size() < 2) continue;
			pools( o, wet, cans, shut );

			int[] lamps = new int[6];
			for (int i = 0; i < 2; i++){
				int[] m = i == 0 ? a : b;
				int x = m[0]+m[2], y = m[1]+m[3], wall = -1;
				for (int[] d : m[2] != 0 ? new int[][]{ {0, -1} } : new int[][]{ {-1, 0}, {1, 0} }){
					if (wall == -1 && kind( x+d[0], y+d[1] ) == ROCK) wall = (y+d[1])*N + x+d[0];
				}
				if (wall == -1 || !walk( x+m[2], y+m[3] )) return false;
				lamps[i*3] = wall;
				lamps[i*3+1] = y*N + x;
				lamps[i*3+2] = (y+m[3])*N + x+m[2];
				used[y][x] = used[y+m[3]][x+m[2]] = true;
				light( x+.5, y+.2, 4, 0 );
			}
			if (!chest( p[0], p[1], LootChest.Kind.PIT_HIDDEN )) continue;
			lanterns = lamps;
			wet.addAll( cans );
			oil = array( wet );
			piles = array( wood );
			drums = array( cans );
			for (int[] s : new int[][]{ oil, piles }) for (int q : s) used[q/N][q%N] = true;
			for (int q : oil) PUD[q/N][q%N] = false;
			//an empty barrel or crate in a corner
			for (int[] s : edges( o )){
				int q = s[1]*N + s[0];
				shut.add( q );
				if (whole( o, shut ) && at( r() < .5 ? Thing.CRATE : Thing.BARREL, s[0], s[1] )) break;
				shut.remove( shut.size()-1 );
			}
			light( o.x + o.w*.3, o.y + o.h*.45, 6, 0 );
			light( o.x + o.w*.7, o.y + o.h*.45, 6, 0 );
			return true;
		}
		return false;
	}

	private static int[] array( List<Integer> a ){
		int[] r = new int[a.size()];
		for (int i = 0; i < r.length; i++) r[i] = a.get( i );
		return r;
	}

	private boolean inside( Room o, int x, int y ){
		return x > o.x && y > o.y && x < o.x+o.w-1 && y < o.y+o.h-1;
	}

	private static boolean beside( int c, List<Integer> of ){
		for (int[] d : N4) if (of.contains( c + d[0] + d[1]*N )) return true;
		return false;
	}

	//a winding way through a room from door to door, with both. It keeps off the walls where it can
	private ArrayList<Integer> path( Room o, int from, int to ){
		double[][] cost = new double[o.h][o.w], far = new double[o.h][o.w];
		int[][] back = new int[o.h][o.w];
		for (int y = 0; y < o.h; y++) for (int x = 0; x < o.w; x++){
			boolean edge = x == 1 || y == 1 || x == o.w-2 || y == o.h-2;
			cost[y][x] = 1 + r()*2.6 + (edge ? 1 : 0);
			far[y][x] = 1e9;
		}
		ArrayList<Integer> q = new ArrayList<>();
		q.add( from );
		far[from/N - o.y][from%N - o.x] = 0;
		back[from/N - o.y][from%N - o.x] = -1;
		while (!q.isEmpty()){
			int c = q.remove( 0 );
			for (int[] d : N4){
				int x = c % N + d[0], y = c / N + d[1], n = y*N + x;
				if (n != to && !inside( o, x, y )) continue;
				double f = far[c/N - o.y][c%N - o.x] + cost[y - o.y][x - o.x];
				if (f >= far[y - o.y][x - o.x]) continue;
				far[y - o.y][x - o.x] = f;
				back[y - o.y][x - o.x] = c;
				q.add( n );
			}
		}
		if (far[to/N - o.y][to%N - o.x] == 1e9) return null;
		ArrayList<Integer> p = new ArrayList<>();
		for (int c = to; c != -1; c = back[c/N - o.y][c%N - o.x]) p.add( 0, c );
		return p;
	}

	//it has gathered round the drums it leaks from, and here and there beside its way
	private void pools( Room o, ArrayList<Integer> wet, ArrayList<Integer> cans, ArrayList<Integer> shut ){
		for (int n = 3 + (int) (r()*3); n > 0; n--){
			int best = -1;
			double most = 0;
			for (int y = o.y+1; y < o.y+o.h-1; y++) for (int x = o.x+1; x < o.x+o.w-1; x++){
				int c = y*N + x;
				if (wet.contains( c ) || shut.contains( c ) || !beside( c, wet )) continue;
				//round pools rather than arms
				double w = r()*3;
				for (int[] d : N8){
					int b = (y+d[1])*N + x+d[0];
					if (cans.contains( b )) w += 2;
					if (wet.contains( b )) w += .6;
				}
				if (w > most){
					most = w;
					best = c;
				}
			}
			if (best != -1) wet.add( best );
		}
	}

	//oil runs up to the wood as well
	private boolean lead( Room o, ArrayList<Integer> wood, ArrayList<Integer> wet, int chest ){
		ArrayList<Integer> q = new ArrayList<>( wood ), back = new ArrayList<>();
		for (int i = 0; i < q.size(); i++) back.add( -1 );
		for (int i = 0; i < q.size(); i++) for (int[] d : N4){
			int x = q.get( i ) % N + d[0], y = q.get( i ) / N + d[1], c = y*N + x;
			if (wet.contains( c )){
				for (int j = i; back.get( j ) != -1; j = back.get( j )) wet.add( q.get( j ) );
				return true;
			}
			if (!inside( o, x, y ) || c == chest || q.contains( c )) continue;
			q.add( c );
			back.add( i );
		}
		return false;
	}

	//does what is left of a room's floor hang together, without these cells?
	private boolean whole( Room o, List<Integer> shut ){
		ArrayList<Integer> q = new ArrayList<>();
		int all = 0;
		for (int y = o.y+1; y < o.y+o.h-1; y++) for (int x = o.x+1; x < o.x+o.w-1; x++){
			int c = y*N + x;
			if (shut.contains( c )) continue;
			all++;
			if (q.isEmpty()) q.add( c );
		}
		for (int i = 0; i < q.size(); i++) for (int[] d : N4){
			int x = q.get( i ) % N + d[0], y = q.get( i ) / N + d[1], c = y*N + x;
			if (inside( o, x, y ) && !shut.contains( c ) && !q.contains( c )) q.add( c );
		}
		return q.size() == all;
	}

	private void bed( Thing t, int x, int y ){
		if (!free( x, y ) || !free( x, y+1 ) || !block( y*N + x, (y+1)*N + x )) return;
		used[y][x] = used[y+1][x] = true;
		draw( t, x, y+1, 0, false );
		info[y][x] = t.ordinal();
	}

	//free cells by the walls of the gallery, and of the cave round the shaft
	private ArrayList<int[]> roadside( boolean cave ){
		ArrayList<int[]> c = new ArrayList<>();
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if ((K[y][x] == GAL || (cave && K[y][x] == CAVE && R[y][x] < 0)) && !RAIL[y][x]
					&& wallish( x, y ) > 0 && free( x, y ) && !doorNear( x, y )) c.add( new int[]{x, y} );
		}
		return c;
	}

	//muddy water standing in the gallery and the caves
	private void puddles( Room blocked, Room st ){
		boolean[][] no = new boolean[N][N];
		for (int[] p : blocked.cells){
			for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++) if (on( p[0]+i, p[1]+j )) no[p[1]+j][p[0]+i] = true;
		}
		for (int j = -2; j <= 0; j++) for (int i = -1; i <= 1; i++) no[st.cy+j][st.cx+i] = true;
		no[down/N][down%N] = no[lever/N][lever%N] = true;
		for (int y = MID-4; y < MID+6; y++) for (int x = MID-6; x < MID+8; x++) if (hyp( (x-MID)/6.2, (y-MID)/4.9 ) < 1) no[y][x] = true;
		ArrayList<double[]> c = new ArrayList<>();
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			if (!inb( x, y ) || (K[y][x] != GAL && K[y][x] != CAVE)) no[y][x] = true;
			for (int[] d : N8){
				int k = kind( x+d[0], y+d[1] );
				if (k == SHAFT || k == DOOR || k == LOCK || k == WATER) no[y][x] = true;
			}
			if (!no[y][x]) c.add( new double[]{ hash( x, y, 101 ), x, y } );
		}
		c.sort( (a, b) -> Double.compare( a[0], b[0] ) );
		ArrayList<int[]> got = new ArrayList<>();
		for (double[] h : c){
			int x = (int) h[1], y = (int) h[2];
			if (got.size() >= 20) break;
			if (near( x, y, got, 7.5 )) continue;
			got.add( new int[]{x, y} );
			int size = 3 + (int) Math.floor( hash( x, y, 102 )*8 );
			ArrayList<int[]> q = new ArrayList<>();
			q.add( new int[]{x, y} );
			PUD[y][x] = true;
			for (int t = 0; q.size() < size && t < 60; t++){
				int[] p = q.get( (int) Math.floor( hash( t, x*61+y, 103 )*q.size() ) ), d = N4[(int) Math.floor( hash( t, x*61+y, 104 )*4 )];
				int X = p[0]+d[0], Y = p[1]+d[1];
				if (inb( X, Y ) && !no[Y][X] && !PUD[Y][X]){
					PUD[Y][X] = true;
					q.add( new int[]{X, Y} );
				}
			}
		}
	}

	//lamps on the walls at uneven distances, and lamp posts where none of them reach
	private void lamps(){
		ArrayList<int[]> had = new ArrayList<>(), c = new ArrayList<>();
		for (int y = 1; y < N; y++) for (int x = 1; x < N-1; x++){
			if ((K[y][x] == GAL || (K[y][x] == CAVE && R[y][x] < 0)) && !open( x, y-1 ) && ST[y-1][x] == 0
					&& !open( x-1, y-1 ) && !open( x+1, y-1 ) && !lantern( (y-1)*N + x )) c.add( new int[]{x, y} );
		}
		for (int[] p : shuf( c )){
			if (near( p[0], p[1], had, 6 )) continue;
			had.add( p );
			wallLamp( p[0], p[1] );
		}
		for (int[] p : shuf( roadside( false ) )){
			if (near( p[0], p[1], had, 5.5 ) || lit( p[0], p[1], 5 ) || !at( Thing.LAMP, p[0], p[1] )) continue;
			had.add( p );
			light( p[0]+.5, p[1], 6.5, 0 );
		}
	}

	//so near a lantern of the oil store that another lamp would be taken for it
	private boolean lantern( int wall ){
		for (int i = 0; i < lanterns.length; i += 3) if (hyp( lanterns[i] % N - wall % N, lanterns[i] / N - wall / N ) < 4) return true;
		return false;
	}

	static boolean near( int x, int y, ArrayList<int[]> a, double d ){
		for (int[] p : a) if (hyp( p[0]-x, p[1]-y ) < d) return true;
		return false;
	}

	private boolean lit( double x, double y, double d ){
		for (int[] l : lights) if (hyp( l[0]/10.-x, l[1]/10.-y ) < d) return true;
		return false;
	}

	//can everything else still be reached with all the cracked supports broken?
	private boolean safeToBreak(){
		boolean[][] blk = new boolean[N][N];
		int n = 0;
		for (int[] w : weak) for (int t = -w[3]; t <= w[3]; t++){
			int x = w[0] + (w[2] == 1 ? t : 0), y = w[1] + (w[2] == 1 ? 0 : t);
			if (walk( x, y ) && !blk[y][x]) n++;
			blk[y][x] = true;
		}
		return reach( blk ) == total() - n;
	}

	private void supports( Room blocked ){
		ArrayList<int[]> posts = new ArrayList<>( weak ), ways = new ArrayList<>( ring );
		posts.add( new int[]{ lever%N, lever/N } );
		for (ArrayList<int[]> s : spokes) ways.addAll( s );
		ways.addAll( blocked.cells );
		for (int[] p : ways){
			int x = p[0], y = p[1];
			if (near( x, y, posts, 4.6 )) continue;
			boolean v = !open( x-2, y ) && !open( x+2, y ) && open( x-1, y ) && open( x+1, y ) && open( x, y-1 ) && open( x, y+1 ) && !open( x-2, y-1 ) && !open( x+2, y-1 );
			boolean h = !open( x, y-2 ) && !open( x, y+2 ) && open( x, y-1 ) && open( x, y+1 ) && !open( x-1, y-2 ) && !open( x+1, y-2 );
			if (v == h || lit( x+.5, y, 1.6 )) continue;
			posts.add( p );
			beams.add( v ? new int[]{1, x-1, x+1, y, 0} : new int[]{0, y-1, y+1, x, 0} );
		}
		for (int[] w : weak) beams.add( w[2] == 1 ? new int[]{1, w[0]-w[3], w[0]+w[3], w[1], 1} : new int[]{0, w[1]-w[3], w[1]+w[3], w[0], 1} );
	}

	//the cells under a beam
	public static int[] under( int[] beam ){
		int[] c = new int[beam[2] - beam[1] + 1];
		for (int i = 0; i < c.length; i++) c[i] = beam[0] == 1 ? beam[3]*N + beam[1]+i : (beam[1]+i)*N + beam[3];
		return c;
	}

	//--- saving: everything needed to draw the floor again

	static int[] flat( ArrayList<int[]> a, int n ){
		int[] f = new int[a.size()*n];
		for (int i = 0; i < f.length; i++) f[i] = a.get( i/n )[i%n];
		return f;
	}

	static ArrayList<int[]> rows( int[] f, int n ){
		ArrayList<int[]> a = new ArrayList<>();
		for (int i = 0; i + n <= f.length; i += n) a.add( Arrays.copyOfRange( f, i, i+n ) );
		return a;
	}

	public void store( Bundle b ){
		int[] cells = new int[N*N], infos = new int[N*N];
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			cells[y*N + x] = K[y][x] | ST[y][x] << 4 | (R[y][x] >= 0 ? 1 : 0) << 6 | (RAIL[y][x] ? 1 : 0) << 7
					| (PUD[y][x] ? 1 : 0) << 8 | (solid[y][x] ? 1 : 0) << 9;
			infos[y*N + x] = info[y][x];
		}
		b.put( "mine_cells", cells );
		b.put( "mine_info", infos );
		b.put( "mine_things", flat( things, 5 ) );
		b.put( "mine_lights", flat( lights, 4 ) );
		b.put( "mine_beams", flat( beams, 5 ) );
		b.put( "mine_drain", drain );
		b.put( "mine_cart_path", cartPath );
		b.put( "mine_oil", oil );
		b.put( "mine_quiet", quiet );
		b.put( "mine_piles", piles );
		b.put( "mine_drums", drums );
		b.put( "mine_lanterns", lanterns );
		b.put( "mine_crystal", crystal );
		b.put( "mine_gap", gap );
		b.put( "mine_bottom", bottom );
		b.put( "mine_places", new int[]{ cartDoor, lever, start, down, landing, seed } );
	}

	public static MineLayout restore( Bundle b ){
		return restore( b, new MineLayout() );
	}

	static <T extends MineLayout> T restore( Bundle b, T L ){
		int[] cells = b.getIntArray( "mine_cells" ), infos = b.getIntArray( "mine_info" );
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			int v = cells[y*N + x];
			L.K[y][x] = v & 15;
			L.ST[y][x] = v >> 4 & 3;
			L.R[y][x] = (v >> 6 & 1) - 1;
			L.RAIL[y][x] = (v >> 7 & 1) == 1;
			L.PUD[y][x] = (v >> 8 & 1) == 1;
			L.solid[y][x] = (v >> 9 & 1) == 1;
			L.info[y][x] = infos[y*N + x];
		}
		L.things = rows( b.getIntArray( "mine_things" ), 5 );
		L.lights = rows( b.getIntArray( "mine_lights" ), 4 );
		L.beams = rows( b.getIntArray( "mine_beams" ), 5 );
		L.drain = b.getIntArray( "mine_drain" );
		//older mines have nothing to do in these two rooms
		if (b.contains( "mine_oil" )){
			L.oil = b.getIntArray( "mine_oil" );
			L.quiet = b.getIntArray( "mine_quiet" );
			L.piles = b.getIntArray( "mine_piles" );
			L.drums = b.getIntArray( "mine_drums" );
			L.lanterns = b.getIntArray( "mine_lanterns" );
			L.crystal = b.getInt( "mine_crystal" );
		}
		if (b.contains( "mine_gap" )) L.gap = b.getInt( "mine_gap" );
		L.bottom = b.getBoolean( "mine_bottom" );
		L.cartPath = b.getIntArray( "mine_cart_path" );
		int[] p = b.getIntArray( "mine_places" );
		L.cartDoor = p[0];
		L.lever = p[1];
		L.start = p[2];
		L.down = p[3];
		L.landing = p[4];
		L.seed = p[5];
		return L;
	}
}
