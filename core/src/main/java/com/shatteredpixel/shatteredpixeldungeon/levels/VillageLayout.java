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

import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class VillageLayout {

	public static final int N = 60;

	//terrain codes used only while laying out (turned into game terrain at the end)
	private static final int HOLE = 106, WEAK = 107, CRACKED = 103, PLAZA = 101, DIRT = 102, HIDDEN = 104, CELLAR = 108;

	//ground looks (tile numbers of the village sheets) over plain floor
	public static final int G_PLAZA = 5, G_DIRT = 13, G_CRACKED = 15, G_HATCH = 17, G_CELLAR = 18;

	//key-room furniture, in KeyRoomFurniture.Piece order
	private static final int BOOK = 0, CAB = 1, TL = 2, TM = 3, TR = 4, DESK = 5, FORGE = 6, ANVIL = 7, RACK = 8, SHELF = 9, PILE = 10;
	private static final int FREE = -2, OBJ = -1;

	public static class Room {
		public int x, y, w, h, cx, cy, d = -1;
		public String name, tag, theme;
		public boolean sq, lm, roofed;
		int[] door;
		ArrayList<int[]> spur;
		//locked doors inside the room (the guild office's vault, the smithy's cellar), opened by the room's key
		final ArrayList<int[]> innerDoors = new ArrayList<>();
		//a fixed plan (rows of characters, walls included), turned to face its door
		String[] plan;
		int[] chestAt;
	}

	private static final String[] GUILD = {
			"#########",
			"#K..Y..K#",
			"#......C#",
			"#.#####.#",
			"#.#V.V#.#",
			"#.##L##.#",
			"#.......#",
			"####D####" };
	private static final String[] SMITHY = {
			"#########",
			"#RF.R#S.#",
			"#....#..#",
			"D..N.#L##",
			"#.......#",
			"#C......#",
			"#########" };

	//a building with a fixed place
	private static class Fixed {
		final String name, theme;
		final String[] plan;
		final int x, y, w, h;
		Fixed( String name, String theme, String[] plan, int x, int y ){
			this.name = name; this.theme = theme; this.plan = plan;
			this.x = x; this.y = y; w = plan[0].length(); h = plan.length;
		}
	}
	private static final Fixed[] FIXED = {
			new Fixed( "조합 사무소", "guild_office", GUILD, 26, 13 ),
			new Fixed( "대장간", "smithy", SMITHY, 46, 27 ) };

	//their cells are kept free with this until every street is made; then the buildings are put there
	private static final int KEPT = 13;

	public static class Obj {
		public final String id;
		public final int x, y, fw, fh;
		Obj( String id, int x, int y, int fw, int fh ){
			this.id = id; this.x = x; this.y = y; this.fw = fw; this.fh = fh;
		}
	}

	//--- results
	public final int[] map = new int[N*N];
	public final boolean[] house = new boolean[N*N];
	public final int[] ground = new int[N*N];
	public final int[] furniture = new int[N*N];
	public final boolean[] cracked = new boolean[N*N];
	public final ArrayList<Obj> objs = new ArrayList<>();
	public final ArrayList<Room> rooms = new ArrayList<>();
	public final ArrayList<int[]> chests = new ArrayList<>(); //{cell, 1 if a crate}
	public final ArrayList<int[]> keyDoors = new ArrayList<>(); //{cell}, theme in keyThemes; those that open without a key, too
	public final ArrayList<String> keyThemes = new ArrayList<>();
	public final ArrayList<int[]> spawns = new ArrayList<>();
	public int[] shadow;

	//--- working state
	private final int[][] g = new int[N][N];
	private final int[][] rid = new int[N][N];
	private final int[][] rmask = new int[N][N];
	private final ArrayList<int[]> path = new ArrayList<>();
	private final ArrayList<int[]> clear = new ArrayList<>();
	private int[] bp;
	private float rot;
	private int hseed;

	private final int[] t = new int[N*N]; //terrain while laying out
	private final int[] furn = new int[N*N];
	private final boolean[] occ = new boolean[N*N];
	private final HashMap<Integer, String> heaps = new HashMap<>();
	private final HashMap<Integer, Room> chestRoom = new HashMap<>();
	private final boolean[] pathSet = new boolean[N*N];
	private final boolean[] spawnCell = new boolean[N*N];
	private final HashSet<Integer> windows = new HashSet<>();
	private final ArrayList<Integer> goals = new ArrayList<>();

	private static final int[][] N4 = {{1,0},{-1,0},{0,1},{0,-1}};

	//--- random helpers (the level's seeded generator)
	private static float r(){ return Random.Float(); }
	private static int ri( int a, int b ){ return Random.IntRange( a, b ); }
	private static <T> List<T> shuf( List<T> a ){
		for (int i = a.size()-1; i > 0; i--){ int j = Random.Int( i+1 ); Collections.swap( a, i, j ); }
		return a;
	}
	private static <T> T pick( List<T> a ){ return a.get( Random.Int( a.size() ) ); }
	private static float hyp( float a, float b ){ return (float)Math.hypot( a, b ); }

	//a fixed hash per cell (worn stones, lamps left dark, windows): the same cell always gets the same answer
	private float h2( int x, int y, int s ){
		int h = x*374761393 + y*668265263 + (s + hseed)*1442695041;
		h = (h ^ (h >>> 13)) * 1274126177;
		return ((h ^ (h >>> 16)) & 0xffffffffL) / 4294967296f;
	}
	private float vnoise( int x, int y, int s ){
		float gx = x/4f, gy = y/4f;
		int x0 = (int)Math.floor(gx), y0 = (int)Math.floor(gy);
		float fx = gx - x0, fy = gy - y0;
		float a = h2(x0,y0,s) + (h2(x0+1,y0,s) - h2(x0,y0,s))*fx;
		float b = h2(x0,y0+1,s) + (h2(x0+1,y0+1,s) - h2(x0,y0+1,s))*fx;
		return a + (b - a)*fy;
	}

	//false if this try did not work out; the level then tries again
	public boolean generate(){
		hseed = Random.Int( 1 << 30 );
		for (int[] row : rid) java.util.Arrays.fill( row, -1 );
		java.util.Arrays.fill( furn, FREE );
		java.util.Arrays.fill( furniture, -1 );

		if (!makeLayout()) return false;
		terrain();
		placeAll();
		//now and then (3 in 1000 villages) a building with a fixed place cuts a street in two, or a room is left without a door
		if (!globalOK() || !allRoomsOpen()) return false;
		finish();
		return true;
	}

	//==================================================================== 1. layout
	// g: 0 rock, 1 street, 2 room floor, 3 room wall, 4 door, 5 locked door, 6 plaza, 7 grass, 8 dirt,
	//    10 hidden door, 11 cracked planks, 12 a hole in the floor

	private int distOf( int cx, int cy ){
		double a = Math.atan2( cy-30, cx-30 ) + rot;
		a = ((a % (2*Math.PI)) + 2*Math.PI) % (2*Math.PI);
		return (int)Math.floor( a / (Math.PI/2) ) % 4;
	}

	private float dd( int a, int b ){
		return hyp( rooms.get(a).cx - rooms.get(b).cx, rooms.get(a).cy - rooms.get(b).cy );
	}

	private boolean isCorner( int x, int y ){
		Room o = rooms.get( rid[y][x] );
		return (x == o.x || x == o.x+o.w-1) && (y == o.y || y == o.y+o.h-1);
	}

	private void on( int x, int y ){
		if (g[y][x] == 0) g[y][x] = 1;
		else if (g[y][x] == 3 && !isCorner( x, y )) g[y][x] = 4;
	}

	private void carvePut( int x, int y, int w, boolean rec ){
		int o = (w-1)/2;
		if (rec) path.add( new int[]{x, y} );
		for (int dx = 0; dx < w; dx++) for (int dy = 0; dy < w; dy++){
			int X = x+dx-o, Y = y+dy-o;
			if (X > 0 && Y > 0 && X < N-1 && Y < N-1){
				on( X, Y );
				if (rec) rmask[Y][X] = 1;
			}
		}
	}

	private void carve( int ax, int ay, int bx, int by, int w, boolean rec ){
		int x = ax, y = ay;
		boolean hf = r() < .5f;
		List<int[]> way = new ArrayList<>();
		way.add( new int[]{x, y} );
		for (int pass = 0; pass < 2; pass++){
			if ((pass == 0) == hf){
				while (x != bx){ x += Integer.signum( bx-x ); way.add( new int[]{x, y} ); }
			} else {
				while (y != by){ y += Integer.signum( by-y ); way.add( new int[]{x, y} ); }
			}
		}
		for (Fixed f : FIXED) way = round( way, f, w );
		for (int[] p : way) carvePut( p[0], p[1], w, rec );
	}

	//leads a street that would run through a building with a fixed place round it, the shorter way, along its walls
	private static List<int[]> round( List<int[]> way, Fixed f, int w ){
		int o = (w-1)/2, x0 = f.x-1-(w-1-o), y0 = f.y-1-(w-1-o), x1 = f.x+f.w+o, y1 = f.y+f.h+o;
		List<int[]> ring = null, out = new ArrayList<>();
		for (int i = 0; i < way.size(); i++){
			int[] p = way.get( i );
			if (p[0] <= x0 || p[0] >= x1 || p[1] <= y0 || p[1] >= y1){ out.add( p ); continue; }
			int j = i;
			while (j < way.size() && way.get(j)[0] > x0 && way.get(j)[0] < x1 && way.get(j)[1] > y0 && way.get(j)[1] < y1) j++;
			if (i > 0 && j < way.size()){
				if (ring == null){
					ring = new ArrayList<>();
					for (int x = x0; x < x1; x++) ring.add( new int[]{x, y0} );
					for (int y = y0; y < y1; y++) ring.add( new int[]{x1, y} );
					for (int x = x1; x > x0; x--) ring.add( new int[]{x, y1} );
					for (int y = y1; y > y0; y--) ring.add( new int[]{x0, y} );
				}
				int n = ring.size(), a = 0, b = 0;
				for (int k = 0; k < n; k++){
					if (java.util.Arrays.equals( ring.get(k), way.get(i-1) )) a = k;
					if (java.util.Arrays.equals( ring.get(k), way.get(j) )) b = k;
				}
				int step = (b-a+n) % n <= n/2 ? 1 : n-1;
				for (int k = (a+step) % n; k != b; k = (k+step) % n) out.add( ring.get(k) );
			}
			i = j-1;
		}
		return out;
	}

	//puts the buildings with a fixed place where their cells were kept, with open ground before their doors
	private void putFixed(){
		for (Fixed f : FIXED){
			Room a = new Room();
			a.x = f.x; a.y = f.y; a.w = f.w; a.h = f.h; a.cx = f.x + (f.w>>1); a.cy = f.y + (f.h>>1);
			a.d = distOf( a.cx, a.cy ); a.name = f.name; a.theme = f.theme; a.tag = "fixed"; a.plan = f.plan;
			a.spur = new ArrayList<>();
			int idx = rooms.size();
			rooms.add( a );
			for (int j = 0; j < f.h; j++) for (int i = 0; i < f.w; i++){
				int x = f.x+i, y = f.y+j;
				char ch = f.plan[j].charAt( i );
				g[y][x] = ch == '#' ? 3 : ch == 'D' ? 4 : ch == 'L' ? 5 : 2;
				rid[y][x] = idx;
				if (ch == 'D') a.door = new int[]{x, y};
				if (ch == 'L') a.innerDoors.add( new int[]{x, y} );
			}
		}
		Fixed guild = FIXED[0];
		for (int y = guild.y+guild.h; y < rooms.get(0).y; y++) for (int x = 29; x <= 31; x++) if (g[y][x] == 0) g[y][x] = 1;
	}

	//the cells just outside the square, going round it (each one next to the one before)
	private ArrayList<int[]> squareRing( Room sq ){
		ArrayList<int[]> r = new ArrayList<>();
		int x0 = sq.x-1, y0 = sq.y-1, x1 = sq.x+sq.w, y1 = sq.y+sq.h;
		for (int x = x0; x < x1; x++) r.add( new int[]{x, y0} );
		for (int y = y0; y < y1; y++) r.add( new int[]{x1, y} );
		for (int x = x1; x > x0; x--) r.add( new int[]{x, y1} );
		for (int y = y1; y > y0; y--) r.add( new int[]{x0, y} );
		return r;
	}
	private boolean streetCell( int x, int y ){
		return x >= 0 && y >= 0 && x < N && y < N && (g[y][x] == 1 || g[y][x] == 7 || g[y][x] == 8);
	}

	//how many separate streets leave the square
	public int squareExits( Room sq ){
		ArrayList<int[]> r = squareRing( sq );
		int n = r.size(), runs = 0;
		boolean[] open = new boolean[n];
		int x0 = sq.x-1, y0 = sq.y-1, x1 = sq.x+sq.w, y1 = sq.y+sq.h;
		for (int k = 0; k < n; k++){
			int x = r.get(k)[0], y = r.get(k)[1];
			//a corner cell touches the square only diagonally: no way in
			boolean corner = (x == x0 || x == x1) && (y == y0 || y == y1);
			open[k] = !corner && streetCell( x, y );
		}
		for (int k = 0; k < n; k++) if (open[k] && !open[(k+n-1)%n]) runs++;
		if (runs == 0 && n > 0 && open[0]) runs = n; //streets all the way round
		return runs;
	}

	//new streets out of the square until 3 separate streets meet it. Each leaves the square at a place with no
	// street within 2 cells along its edge (so it does not merge with one), runs straight out for a few steps,
	// then on to the nearest house that way
	private void squareRoads( Room sq ){
		int x0 = sq.x-1, y0 = sq.y-1, x1 = sq.x+sq.w, y1 = sq.y+sq.h;
		for (int t = 0; t < 12 && squareExits( sq ) < 3; t++){
			ArrayList<int[]> ring = squareRing( sq );
			int n = ring.size();
			ArrayList<Integer> cand = new ArrayList<>();
			for (int i = 0; i < n; i++){
				int[] a = ring.get(i), b = ring.get((i+1)%n);
				boolean corner = (a[0] == x0 || a[0] == x1) && (a[1] == y0 || a[1] == y1) || (b[0] == x0 || b[0] == x1) && (b[1] == y0 || b[1] == y1);
				if (corner) continue;
				boolean clear = true;
				for (int d = -2; d <= 3 && clear; d++){ int[] p = ring.get( ((i+d)%n+n)%n ); if (streetCell( p[0], p[1] )) clear = false; }
				if (clear) cand.add( i );
			}
			if (cand.isEmpty()) return;
			int i = cand.get( Random.Int( cand.size() ) );
			int[] a = ring.get(i), b = ring.get((i+1)%n);
			int dx = a[1] == y0 ? 0 : a[1] == y1 ? 0 : a[0] == x1 ? 1 : -1;
			int dy = a[1] == y0 ? -1 : a[1] == y1 ? 1 : 0;
			int sx = Math.min( a[0], b[0] ) - dx, sy = Math.min( a[1], b[1] ) - dy;
			int ex = sx + dx*5, ey = sy + dy*5;
			Room best = null; float bd = 1e9f;
			for (Room o : rooms){
				if (o.sq) continue;
				if ((o.cx - sq.cx)*dx + (o.cy - sq.cy)*dy < 8) continue;
				float d = hyp( o.cx-ex, o.cy-ey );
				if (d < bd){ bd = d; best = o; }
			}
			if (best == null || bd > 30) continue;
			carve( sx, sy, ex, ey, 2, true );
			carve( ex, ey, best.cx, best.cy, 2, true );
		}
	}

	private boolean wide( int X, int Y ){
		return X >= 0 && Y >= 0 && X < N && Y < N && (g[Y][X] == 1 || g[Y][X] == 6);
	}

	private interface Road { boolean at( int x, int y ); }
	private interface Accept { boolean ok( int cx, int cy, int t ); }

	private Room attach( int w, int h, Road isRoad, Accept accept, int tries, int ms ){
		for (int t = 0; t < tries; t++){
			int x = ri( 2, N-w-3 ), y = ri( 2, N-h-3 );
			boolean ok = true;
			for (int j = y-1; j <= y+h && ok; j++) for (int i = x-1; i <= x+w && ok; i++) if (g[j][i] != 0) ok = false;
			if (!ok) continue;
			int cx = x + (w>>1), cy = y + (h>>1);
			if (accept != null && !accept.ok( cx, cy, t )) continue;
			List<int[]> opts = new ArrayList<>();
			opts.add( new int[]{cx, y, 0, -1} );
			opts.add( new int[]{cx, y+h-1, 0, 1} );
			opts.add( new int[]{x, cy, -1, 0} );
			opts.add( new int[]{x+w-1, cy, 1, 0} );
			shuf( opts );

			for (int[] op : opts){
				int a = op[0], b = op[1], sx = op[2], sy = op[3];
				for (int k = 1; k <= ms; k++){
					int X = a+sx*k, Y = b+sy*k;
					if (X < 1 || Y < 1 || X > N-2 || Y > N-2) break;
					if (isRoad.at( X, Y )){
						Room o = new Room();
						o.x = x; o.y = y; o.w = w; o.h = h; o.cx = cx; o.cy = cy;
						o.door = new int[]{a, b};
						o.spur = new ArrayList<>();
						for (int s = 0; s < k-1; s++) o.spur.add( new int[]{a+sx*(s+1), b+sy*(s+1)} );
						return o;
					}
					if (g[Y][X] != 0) break;
				}
			}
		}
		return null;
	}

	private boolean makeLayout(){
		rot = r() * (float)Math.PI * 2;

		Room sq = new Room();
		sq.x = 24; sq.y = 24; sq.w = 13; sq.h = 13; sq.name = "마을 광장"; sq.sq = true;
		rooms.add( sq );
		for (Fixed f : FIXED) for (int y = f.y; y < f.y+f.h; y++) for (int x = f.x; x < f.x+f.w; x++) g[y][x] = KEPT;
		for (int t = 0; t < 1200 && rooms.size() < 18; t++){
			int w = ri(5,8), h = ri(5,7), x = ri(2, N-w-3), y = ri(2, N-h-3);
			boolean hit = false;
			for (Room o : rooms) if (x < o.x+o.w+4 && x+w+4 > o.x && y < o.y+o.h+4 && y+h+4 > o.y){ hit = true; break; }
			for (Fixed f : FIXED) if (x < f.x+f.w+4 && x+w+4 > f.x && y < f.y+f.h+4 && y+h+4 > f.y){ hit = true; break; }
			if (hit) continue;
			Room o = new Room(); o.x = x; o.y = y; o.w = w; o.h = h;
			rooms.add( o );
		}
		for (int i = 0; i < rooms.size(); i++){
			Room o = rooms.get(i);
			o.cx = o.x + (o.w>>1); o.cy = o.y + (o.h>>1);
			if (!o.sq) o.d = distOf( o.cx, o.cy );
			for (int y = o.y; y < o.y+o.h; y++) for (int x = o.x; x < o.x+o.w; x++){
				boolean e = x == o.x || y == o.y || x == o.x+o.w-1 || y == o.y+o.h-1;
				g[y][x] = o.sq ? 6 : (e ? 3 : 2);
				rid[y][x] = i;
			}
		}
		int n = rooms.size();

		//one loop through all rooms: nearest neighbour, then untangled (2-opt)
		ArrayList<Integer> tour = new ArrayList<>();
		tour.add( 0 );
		HashSet<Integer> left = new HashSet<>();
		for (int i = 1; i < n; i++) left.add( i );
		while (!left.isEmpty()){
			int l = tour.get( tour.size()-1 ), best = -1; float bd = 1e9f;
			for (int i = 1; i < n; i++) if (left.contains(i)){ float d = dd(l,i); if (d < bd){ bd = d; best = i; } }
			tour.add( best ); left.remove( best );
		}
		boolean imp = true; int guard = 0;
		while (imp && guard++ < 300){
			imp = false;
			for (int i = 0; i < n-1; i++) for (int k = i+2; k < n; k++){
				int a = tour.get(i), b = tour.get(i+1), c = tour.get(k), d = tour.get((k+1)%n);
				if (a == d) continue;
				if (dd(a,c) + dd(b,d) + 1e-6f < dd(a,b) + dd(c,d)){
					Collections.reverse( tour.subList( i+1, k+1 ) );
					imp = true;
				}
			}
		}
		for (int i = 0; i < n; i++){
			Room a = rooms.get( tour.get(i) ), b = rooms.get( tour.get((i+1)%n) );
			carve( a.cx, a.cy, b.cx, b.cy, (a.sq || b.sq) ? 3 : 2, true );
		}
		HashSet<String> tAdj = new HashSet<>();
		for (int i = 0; i < n; i++){
			int a = tour.get(i), b = tour.get((i+1)%n);
			tAdj.add( Math.min(a,b) + "," + Math.max(a,b) );
		}

		//up to 3 shortcuts between near rooms that are not next to each other on the loop
		ArrayList<float[]> E = new ArrayList<>();
		for (int i = 0; i < n; i++) for (int j = i+1; j < n; j++) E.add( new float[]{dd(i,j), i, j} );
		Collections.sort( E, (p, q) -> Float.compare( p[0], q[0] ) );
		int sc = 0;
		for (float[] e : E){
			if (sc >= 3) break;
			int i = (int)e[1], j = (int)e[2];
			if (tAdj.contains( i + "," + j ) || e[0] > 17 || r() > .3f) continue;
			carve( rooms.get(i).cx, rooms.get(i).cy, rooms.get(j).cx, rooms.get(j).cy, 2, false );
			sc++;
		}

		{
			int[] p = { FIXED[1].x-2, FIXED[1].y+3 };
			Room o = nearRoom( p );
			carve( p[0], p[1], o.cx, o.cy, 2, false );
		}

		//ways in from 3 map edges, and the blocked old road from the fourth
		List<Integer> sides = shuf( new ArrayList<>( java.util.Arrays.asList( 0, 1, 2, 3 ) ) );
		for (int k = 0; k < 3; k++){
			int[] p = edgePt( sides.get(k) );
			Room o = nearRoom( p );
			carve( p[0], p[1], o.cx, o.cy, 2, false );
			spawns.add( p );
		}
		bp = edgePt( sides.get(3) );
		Room bo = nearRoom( bp );
		carve( bp[0], bp[1], bo.cx, bo.cy, 3, false );

		//streets running side by side become one wide street
		for (int pass = 0; pass < 2; pass++) for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (g[y][x] != 0) continue;
			boolean hz = (wide(x-1,y) || wide(x-2,y)) && (wide(x+1,y) || wide(x+2,y));
			boolean vt = (wide(x,y-1) || wide(x,y-2)) && (wide(x,y+1) || wide(x,y+2));
			if (hz || vt) g[y][x] = 1;
		}

		//clearings
		ArrayList<int[]> streets = new ArrayList<>();
		for (int y = 3; y < N-3; y++) for (int x = 3; x < N-3; x++) if (g[y][x] == 1) streets.add( new int[]{x, y} );
		if (streets.isEmpty()) return false;
		for (int k = 0; k < 30 && clear.size() < 7; k++){
			int[] p = streets.get( ri( 0, streets.size()-1 ) );
			boolean near = false;
			for (int[] c : clear) if (hyp( c[0]-p[0], c[1]-p[1] ) < 9){ near = true; break; }
			if (near) continue;
			int R = ri(2,4), made = 0;
			for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
				int X = p[0]+i, Y = p[1]+j;
				if (X < 2 || Y < 2 || X > N-3 || Y > N-3) continue;
				if (hyp(i,j) <= R+.3f && g[Y][X] == 0){ g[Y][X] = r() < .8f ? 7 : 8; made++; }
			}
			if (made > 6) clear.add( new int[]{p[0], p[1], R} );
		}
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (g[y][x] != 1) continue;
			boolean rock = false;
			for (int[] d : N4) if (g[y+d[1]][x+d[0]] == 0){ rock = true; break; }
			if (rock && r() < .28f) g[y][x] = 7;
		}

		squareRoads( sq );
		putFixed();

		ArrayList<Object[]> extra = new ArrayList<>();
		extra.add( new Object[]{"내려앉은 마루", -1, null, "collapse"} );
		extra.add( new Object[]{"마을회관", 0, "village_hall", "open"} );
		extra.add( new Object[]{"약재고", 2, "herb_store", "open"} );
		extra.add( new Object[]{"막힌 골방", -1, null, "hidden"} );
		Road onRoute = (x, y) -> rmask[y][x] == 1 && (g[y][x] == 1 || g[y][x] == 6 || g[y][x] == 7 || g[y][x] == 8);
		for (Object[] e : extra){
			String nm = (String)e[0], theme = (String)e[2], kind = (String)e[3];
			final int dist = (Integer)e[1];
			boolean big = kind.equals("collapse");
			int w = big ? 7 : ri(6,8);
			int h = big ? 6 : ri(5,7);
			Accept acc = (cx, cy, t) -> t > 2500 || dist < 0 || distOf(cx, cy) == dist;
			Room a = attach( w, h, onRoute, acc, 4000, 4 );
			if (a == null && big) a = attach( 6, 7, onRoute, acc, 3000, 4 );
			if (a == null && big) a = attach( 6, 6, onRoute, acc, 4000, 4 );
			//another that does not fit tries once more at the smallest size
			if (a == null && !big && (w > 5 || h > 5)) a = attach( 5, 5, onRoute, acc, 2000, 4 );
			if (a == null) continue;
			int idx = rooms.size();
			a.d = distOf( a.cx, a.cy ); a.name = nm; a.theme = theme; a.tag = kind;
			rooms.add( a );
			for (int j = a.y; j < a.y+a.h; j++) for (int i = a.x; i < a.x+a.w; i++){
				boolean ed = i == a.x || j == a.y || i == a.x+a.w-1 || j == a.y+a.h-1;
				g[j][i] = ed ? 3 : 2;
				rid[j][i] = idx;
			}
			g[a.door[1]][a.door[0]] = kind.equals("hidden") ? 10 : 4;
			for (int[] s : a.spur) g[s[1]][s[0]] = 1;

			if (big){
				collapsed( a );
			}
		}

		//landmarks, then everything else named by its district
		List<String> lmNames = shuf( new ArrayList<>( java.util.Arrays.asList( "무너진 종탑", "빨래터", "마을 묘지", "작은 사당", "광석 하역장", "버섯 움막" ) ) );
		int lmCount = ri(3,4);
		ArrayList<Room> mids = new ArrayList<>();
		for (Room o : rooms) if (!o.sq && o.name == null && o.w >= 6 && o.h >= 6) mids.add( o );
		shuf( mids );
		for (int i = 0; i < lmCount && i < mids.size(); i++){ mids.get(i).name = lmNames.get(i); mids.get(i).lm = true; }
		String[][] TYPES = {
				{"서기실", "창고", "회의실"},
				{"작업장", "목공소", "짐 창고"},
				{"민가", "부엌", "민가", "뒷마당"},
				{"가게", "노점 터", "짐 창고"} };
		for (Room o : rooms){
			if (o.name == null) o.name = r() < .15f ? "무너진 집" : TYPES[o.d][Random.Int( TYPES[o.d].length )];
		}

		alleys();
		nooks();
		return true;
	}

	private final boolean[][] alley = new boolean[N][N];
	//how many were made (for checking layouts outside the game)
	public int alleysMade, nooksMade, mainAlleys;
	public boolean isAlley( int cell ){ return alley[cell / N][cell % N]; }

	private boolean streetG( int x, int y ){
		if (x < 0 || y < 0 || x >= N || y >= N) return false;
		int v = g[y][x];
		return v == 1 || v == 6 || v == 7 || v == 8;
	}
	private boolean doorG( int x, int y ){
		if (x < 0 || y < 0 || x >= N || y >= N) return false;
		int v = g[y][x];
		return v == 4 || v == 5 || v == 10;
	}
	private boolean rockG( int x, int y ){
		return x >= 2 && y >= 2 && x <= N-3 && y <= N-3 && g[y][x] == 0;
	}

	//street cells that touch the hedge: where an alley or a corner can start
	private ArrayList<int[]> hedgeEdges(){
		ArrayList<int[]> ends = new ArrayList<>();
		for (int y = 2; y < N-2; y++) for (int x = 2; x < N-2; x++){
			//not on an alley or a corner itself: they start from real streets
			if (!streetG( x, y ) || g[y][x] == 6 || alley[y][x]) continue;
			for (int[] d : N4) if (rockG( x+d[0], y+d[1] )){ ends.add( new int[]{x, y} ); break; }
		}
		return ends;
	}

	//steps along the streets alone (not through rooms) from one street cell to every other; -1 if not reachable
	private int[] streetSteps( int sx, int sy ){
		int[] dist = new int[N*N];
		java.util.Arrays.fill( dist, -1 );
		ArrayList<Integer> q = new ArrayList<>();
		dist[sy*N+sx] = 0; q.add( sy*N+sx );
		for (int k = 0; k < q.size(); k++){
			int c = q.get(k), x = c % N, y = c / N;
			for (int[] d : N4){
				int X = x+d[0], Y = y+d[1];
				if (!streetG( X, Y ) || dist[Y*N+X] >= 0) continue;
				dist[Y*N+X] = dist[c]+1; q.add( Y*N+X );
			}
		}
		return dist;
	}

	//up to 5 narrow alleys with one or two bends through the hedges, between street cells that are far
	// apart (or not joined at all) along the streets but close through the hedge
	//a wide street: the street loop, or a two-wide road (shortcuts, ways in); not a one-wide spur, nor an alley
	private boolean bigStreet( int x, int y ){
		if (!streetG( x, y ) || alley[y][x]) return false;
		if (rmask[y][x] == 1) return true;
		boolean h = streetG( x-1, y ) || streetG( x+1, y ), v = streetG( x, y-1 ) || streetG( x, y+1 );
		return h && v;
	}

	private void alleys(){
		int made = 0;
		for (int t = 0; t < 700 && made < 5; t++){
			boolean main = mainAlleys < 3 && t < 500;
			ArrayList<int[]> ends = new ArrayList<>();
			for (int[] e : hedgeEdges()) if (!main || bigStreet( e[0], e[1] )) ends.add( e );
			if (ends.size() < 2) continue;
			int[] a = pick( ends );
			int[] dist = streetSteps( a[0], a[1] );
			ArrayList<int[]> cands = new ArrayList<>();
			for (int[] b : ends){
				int dx = Math.abs( b[0]-a[0] ), dy = Math.abs( b[1]-a[1] ), m = dx+dy;
				if (dx == 0 || dy == 0 || m < 6 || m > (main ? 22 : 16)) continue;
				int sd = dist[b[1]*N+b[0]];
				if (sd >= 0 && sd < m*2.5f) continue;
				cands.add( b );
			}
			if (cands.isEmpty()) continue;
			int[] b = pick( cands );
			ArrayList<int[]> path = alleyPath( a, b );
			if (path == null) continue;
			for (int[] p : path){ g[p[1]][p[0]] = 1; alley[p[1]][p[0]] = true; }
			made++;
			alleysMade++;
			if (main) mainAlleys++;
		}
	}

	//the cells between a and b (both street) along one of: across then down, down then across,
	// or a Z with the middle leg at a random place. null if no shape runs only through hedge.
	private ArrayList<int[]> alleyPath( int[] a, int[] b ){
		List<Integer> shapes = shuf( new ArrayList<>( java.util.Arrays.asList( 0, 1, 2, 3 ) ) );
		for (int shape : shapes){
			ArrayList<int[]> cells = new ArrayList<>();
			int x = a[0], y = a[1];
			int[][] legs;
			if (shape == 0)      legs = new int[][]{{b[0], a[1]}, {b[0], b[1]}};
			else if (shape == 1) legs = new int[][]{{a[0], b[1]}, {b[0], b[1]}};
			else if (shape == 2){
				int lo = Math.min( a[0], b[0] ) + 1, hi = Math.max( a[0], b[0] ) - 1;
				if (lo > hi) continue;
				int m = ri( lo, hi );
				legs = new int[][]{{m, a[1]}, {m, b[1]}, {b[0], b[1]}};
			} else {
				int lo = Math.min( a[1], b[1] ) + 1, hi = Math.max( a[1], b[1] ) - 1;
				if (lo > hi) continue;
				int m = ri( lo, hi );
				legs = new int[][]{{a[0], m}, {b[0], m}, {b[0], b[1]}};
			}
			for (int[] leg : legs){
				while (x != leg[0]){ x += Integer.signum( leg[0]-x ); cells.add( new int[]{x, y} ); }
				while (y != leg[1]){ y += Integer.signum( leg[1]-y ); cells.add( new int[]{x, y} ); }
			}
			//the last cell is b itself
			if (cells.isEmpty()) continue;
			cells.remove( cells.size()-1 );
			if (cells.size() < 4) continue;
			if (alleyOK( cells, a, b )) return cells;
		}
		return null;
	}

	//every cell is hedge, and the alley touches no other street, room door or alley on the way:
	// it stays a narrow lane with hedge on both sides
	private boolean alleyOK( ArrayList<int[]> cells, int[] a, int[] b ){
		HashSet<Integer> own = new HashSet<>();
		for (int[] p : cells) own.add( p[1]*N+p[0] );
		own.add( a[1]*N+a[0] ); own.add( b[1]*N+b[0] );
		for (int[] p : cells){
			if (!rockG( p[0], p[1] )) return false;
			for (int[] d : N4){
				int X = p[0]+d[0], Y = p[1]+d[1];
				if (own.contains( Y*N+X )) continue;
				if (streetG( X, Y ) || doorG( X, Y )) return false;
			}
		}
		return true;
	}

	//up to 4 blind corners: a short L-shaped dead end off a street, out of sight from the street
	private void nooks(){
		int made = 0;
		for (int t = 0; t < 300 && made < 4; t++){
			ArrayList<int[]> ends = hedgeEdges();
			if (ends.isEmpty()) return;
			int[] a = pick( ends );
			int[] d = N4[Random.Int( 4 )];
			int[] p = N4[Random.Int( 4 )];
			if (p[0]*d[0] + p[1]*d[1] != 0) continue; //the second leg turns sideways
			int[] c1 = {a[0]+d[0], a[1]+d[1]};
			int[] c2 = {c1[0]+d[0], c1[1]+d[1]};
			int[] c3 = {c2[0]+p[0], c2[1]+p[1]};
			ArrayList<int[]> cells = new ArrayList<>( java.util.Arrays.asList( c1, c2, c3 ) );
			HashSet<Integer> own = new HashSet<>();
			for (int[] c : cells) own.add( c[1]*N+c[0] );
			own.add( a[1]*N+a[0] );
			boolean ok = true;
			for (int[] c : cells){
				if (!rockG( c[0], c[1] )){ ok = false; break; }
				//hedge all round (2 deep), so the corner is a real dead end hidden from other streets
				for (int j = -1; j <= 1 && ok; j++) for (int i = -1; i <= 1 && ok; i++){
					int X = c[0]+i, Y = c[1]+j;
					if (own.contains( Y*N+X ) || (Math.abs(X-a[0]) + Math.abs(Y-a[1]) <= 1)) continue;
					if (X < 1 || Y < 1 || X > N-2 || Y > N-2 || g[Y][X] != 0) ok = false;
				}
			}
			if (!ok) continue;
			for (int[] c : cells){ g[c[1]][c[0]] = 1; alley[c[1]][c[0]] = true; }
			made++;
			nooksMade++;
		}
	}

	private int[] edgePt( int s ){
		int k = ri( 8, N-9 );
		return s == 0 ? new int[]{k, 1} : s == 1 ? new int[]{N-2, k} : s == 2 ? new int[]{k, N-2} : new int[]{1, k};
	}

	private Room nearRoom( int[] p ){
		Room best = null; float bd = 1e9f;
		for (Room o : rooms){
			if (o.sq) continue;
			float d = hyp( o.cx-p[0], o.cy-p[1] );
			if (d < bd){ bd = d; best = o; }
		}
		return best;
	}

	//==================================================================== 2. terrain

	private int at( int x, int y ){ return (x < 0 || y < 0 || x >= N || y >= N) ? -1 : t[y*N+x]; }
	private void set( int x, int y, int v ){ t[y*N+x] = v; }
	private static boolean ws( int v ){ return v == Terrain.WALL || v == HIDDEN || v == -1; }
	private static boolean isDoor( int v ){ return v == Terrain.DOOR || v == Terrain.LOCKED_DOOR || v == Terrain.OPEN_DOOR; }
	private static boolean isDoorish( int v ){ return isDoor( v ) || v == HIDDEN; }
	private static boolean pass( int v ){
		switch (v){
			case CRACKED: case PLAZA: case DIRT: case WEAK: case CELLAR:
			case Terrain.EMPTY: case Terrain.EMPTY_SP: case Terrain.EMPTY_DECO: case Terrain.GRASS: case Terrain.HIGH_GRASS:
			case Terrain.WATER: case Terrain.EXIT: case Terrain.EMBERS: case Terrain.DOOR: case Terrain.LOCKED_DOOR:
				return true;
			default: return false;
		}
	}
	private static boolean openTile( int v ){
		switch (v){
			case CRACKED: case PLAZA: case DIRT:
			case Terrain.EMPTY: case Terrain.EMPTY_SP: case Terrain.EMPTY_DECO: case Terrain.GRASS: case Terrain.HIGH_GRASS:
				return true;
			default: return false;
		}
	}
	private void collapsed( Room a ){
		int x0 = a.x+1, y0 = a.y+1, x1 = a.x+a.w-2, y1 = a.y+a.h-2;
		int ex = Math.max( x0, Math.min( x1, a.door[0] ) ), ey = Math.max( y0, Math.min( y1, a.door[1] ) );

		//the chest: in the corner farthest from the door
		int[] best = null; int bd = -1;
		for (int[] c : shuf( list( new int[]{x0,y0}, new int[]{x1,y0}, new int[]{x0,y1}, new int[]{x1,y1} ) )){
			int q = Math.abs(c[0]-ex) + Math.abs(c[1]-ey);
			if (q > bd){ bd = q; best = c; }
		}
		a.chestAt = best;
		int[] stand = {best[0] == x0 ? x0+1 : x1-1, best[1] == y0 ? y0+1 : y1-1};

		for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++){
			boolean ex0 = x == x0 || x == x1, ey0 = y == y0 || y == y1;
			if ((Math.abs(x-a.door[0]) <= 1 && Math.abs(y-a.door[1]) <= 1) || (x == best[0] && y == best[1]) || (x == stand[0] && y == stand[1])) g[y][x] = 2;
			else if (!ex0 && !ey0) g[y][x] = 12;
			//corners can be cut, so they mostly hold; a run along a wall mostly does not
			else g[y][x] = r() < (ex0 && ey0 ? .2f : .72f) ? 11 : 2;
		}
		//each way must have a cracked plank that cannot be walked round
		ArrayList<int[]> ring = new ArrayList<>();
		for (int x = x0; x < x1; x++) ring.add( new int[]{x, y0} );
		for (int y = y0; y < y1; y++) ring.add( new int[]{x1, y} );
		for (int x = x1; x > x0; x--) ring.add( new int[]{x, y1} );
		for (int y = y1; y > y0; y--) ring.add( new int[]{x0, y} );
		int n = ring.size(), from = 0;
		for (int i = 0; i < n; i++) if (ring.get(i)[0] == ex && ring.get(i)[1] == ey) from = i;
		for (int dir = -1; dir <= 1; dir += 2){
			ArrayList<int[]> sides = new ArrayList<>();
			boolean cracked = false;
			for (int k = 1; k < n; k++){
				int[] c = ring.get( ((from + dir*k) % n + n) % n );
				if (c[0] == best[0] && c[1] == best[1]) break;
				if ((c[0] == x0 || c[0] == x1) && (c[1] == y0 || c[1] == y1)) continue;
				//nor does one right beside the chest count: the firm cell is also reached past it
				if (Math.abs(c[0]-best[0]) + Math.abs(c[1]-best[1]) == 1) continue;
				if (Math.abs(c[0]-a.door[0]) <= 1 && Math.abs(c[1]-a.door[1]) <= 1) continue;
				sides.add( c );
				if (g[c[1]][c[0]] == 11) cracked = true;
			}
			if (!cracked && !sides.isEmpty()){ int[] c = pick( sides ); g[c[1]][c[0]] = 11; }
		}
	}

	private boolean nearDoor( int x, int y, int d ){
		for (int j = -d; j <= d; j++) for (int i = -d; i <= d; i++) if (isDoorish( at(x+i, y+j) )) return true;
		return false;
	}
	private boolean inClearing( int x, int y ){
		for (int[] c : clear) if (hyp( c[0]-x, c[1]-y ) <= c[2]+.5f) return true;
		return false;
	}

	private void terrain(){
		//wide street openings into rooms become one door; the rest of the run turns back into wall
		boolean[][] seen = new boolean[N][N];
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			if (g[y][x] != 4 || seen[y][x]) continue;
			ArrayList<int[]> comp = new ArrayList<>();
			comp.add( new int[]{x, y} ); seen[y][x] = true;
			for (int k = 0; k < comp.size(); k++){
				int a = comp.get(k)[0], b = comp.get(k)[1];
				for (int[] d : N4){
					int X = a+d[0], Y = b+d[1];
					if (X >= 0 && Y >= 0 && X < N && Y < N && g[Y][X] == 4 && !seen[Y][X]){ seen[Y][X] = true; comp.add( new int[]{X, Y} ); }
				}
			}
			if (comp.size() > 1){
				Collections.sort( comp, (p, q) -> (p[0]+p[1]) - (q[0]+q[1]) );
				int[] keep = comp.get( comp.size() >> 1 );
				for (int[] c : comp) if (c != keep) g[c[1]][c[0]] = 3;
			}
		}
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			int v = g[y][x];
			set( x, y, v == 1 ? (r() < .14f ? Terrain.EMPTY_DECO : Terrain.EMPTY)
					: v == 2 ? Terrain.EMPTY_SP : v == 4 ? Terrain.DOOR : v == 5 ? Terrain.LOCKED_DOOR
					: v == 6 ? PLAZA : v == 7 ? Terrain.GRASS : v == 8 ? DIRT : v == 10 ? HIDDEN
					: v == 11 ? WEAK : v == 12 ? HOLE : Terrain.WALL );
		}
		//a doorway must open onto walkable ground on both sides, or it is just wall
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (at(x,y) != Terrain.DOOR) continue;
			if (!((walk(at(x-1,y)) && walk(at(x+1,y))) || (walk(at(x,y-1)) && walk(at(x,y+1))))) set( x, y, Terrain.WALL );
		}

		for (int[] p : path) pathSet[p[1]*N+p[0]] = true;
		for (int[] p : spawns) spawnCell[p[1]*N+p[0]] = true;

		//rooms with a roof; yards, the square and the hidden room are open to the sky
		HashSet<String> openAir = new HashSet<>( java.util.Arrays.asList( "뒷마당", "노점 터", "빨래터", "마을 묘지", "광석 하역장" ) );
		for (Room o : rooms) o.roofed = !o.sq && !"hidden".equals( o.tag ) && !openAir.contains( o.name );

		//street edges: grass grows in patches where the street meets the hedges, not as single specks
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (g[y][x] == 7 && !inClearing( x, y )) set( x, y, Terrain.EMPTY );
		}
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (at(x,y) != Terrain.EMPTY && at(x,y) != Terrain.EMPTY_DECO) continue;
			if (g[y][x] != 1 && g[y][x] != 7) continue;
			boolean byHedge = false;
			for (int[] d : N4) if (g[y+d[1]][x+d[0]] == 0){ byHedge = true; break; }
			if (byHedge && vnoise( x, y, 3 ) > .58f && !pathSet[y*N+x]) set( x, y, Terrain.GRASS );
		}
		//an old village: worn street stones, missing cobbles with weeds
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (at(x,y) != Terrain.EMPTY) continue;
			float h = h2( x, y, 91 );
			if (h < .11f) set( x, y, CRACKED ); else if (h < .24f) set( x, y, Terrain.EMPTY_DECO );
		}
		//a few puddles on the street loop, away from doors
		for (int k = 0, c = 0; k < 40 && c < 4; k++){
			int[] p = pick( path ); int x = p[0], y = p[1];
			if (at(x,y) != Terrain.EMPTY || nearDoor( x, y, 2 ) || spawnCell[y*N+x]) continue;
			set( x, y, Terrain.WATER );
			int[] q = r() < .5f ? new int[]{x+1, y} : new int[]{x, y+1};
			if (at(q[0],q[1]) == Terrain.EMPTY && !spawnCell[q[1]*N+q[0]]) set( q[0], q[1], Terrain.WATER );
			c++;
		}
	}

	private static boolean walk( int v ){
		return v != Terrain.WALL && v != HIDDEN && v != -1 && v != Terrain.DOOR;
	}

	//==================================================================== 3. placing things

	private boolean freeCell( int x, int y ){
		if (x < 0 || y < 0 || x >= N || y >= N) return false;
		int c = y*N+x;
		if (!openTile( at(x,y) ) || furn[c] != FREE || occ[c] || heaps.containsKey( c ) || spawnCell[c] || alley[y][x]) return false;
		for (int[] d : N4) if (isDoorish( at(x+d[0], y+d[1]) )) return false;
		//the ring of street just outside the square stays clear, so every street still meets the square
		Room sq = rooms.get( 0 );
		if (x >= sq.x-1 && x <= sq.x+sq.w && y >= sq.y-1 && y <= sq.y+sq.h
				&& (x == sq.x-1 || x == sq.x+sq.w || y == sq.y-1 || y == sq.y+sq.h)) return false;
		return true;
	}

	//every door, every way in and the street by the hidden door can still be reached from the first way in
	private boolean globalOK(){
		int s = spawns.get(0)[1]*N + spawns.get(0)[0];
		boolean[] seen = new boolean[N*N];
		ArrayList<Integer> q = new ArrayList<>();
		q.add( s ); seen[s] = true;
		while (!q.isEmpty()){
			int c = q.remove( q.size()-1 ), x = c % N, y = c / N;
			for (int[] d : N4){
				int X = x+d[0], Y = y+d[1];
				if (X < 0 || Y < 0 || X >= N || Y >= N) continue;
				int k = Y*N+X;
				if (seen[k] || !pass( at(X,Y) ) || furn[k] != FREE) continue;
				seen[k] = true; q.add( k );
			}
		}
		for (int gl : goals) if (!seen[gl]) return false;
		return true;
	}

	//every room but the one behind a hidden door can be walked into
	private boolean allRoomsOpen(){
		boolean[] seen = reach();
		for (Room o : rooms){
			boolean in = "hidden".equals( o.tag );
			for (int y = o.y+1; y < o.y+o.h-1 && !in; y++) for (int x = o.x+1; x < o.x+o.w-1; x++) in |= seen[y*N+x];
			if (!in) return false;
		}
		return true;
	}

	//every cell that can be walked to from the first way in (through locked doors, around anything that blocks)
	private boolean[] reach(){
		int s = spawns.get(0)[1]*N + spawns.get(0)[0];
		boolean[] seen = new boolean[N*N];
		int[] q = new int[N*N];
		int head = 0, tail = 0;
		q[tail++] = s; seen[s] = true;
		while (head < tail){
			int c = q[head++], x = c % N, y = c / N;
			for (int[] d : N4){
				int X = x+d[0], Y = y+d[1];
				if (X < 0 || Y < 0 || X >= N || Y >= N) continue;
				int k = Y*N+X;
				if (seen[k] || !pass( at(X,Y) ) || furn[k] != FREE) continue;
				seen[k] = true; q[tail++] = k;
			}
		}
		return seen;
	}

	private boolean keepsReach( boolean[] before ){
		boolean[] now = reach();
		for (int k = 0; k < N*N; k++) if (before[k] && !now[k] && furn[k] == FREE) return false;
		return true;
	}

	private static final int ROUND = 3;
	//the blocking things placed outside rooms
	private final ArrayList<Obj> streetObjs = new ArrayList<>();

	//the new thing can be stepped round, and so can everything near it that was placed before
	private boolean roundOK( Obj o ){
		if (!localOK( o.x, o.y, o.fw, o.fh )) return false;
		for (Obj p : streetObjs){
			if (p.x > o.x+o.fw+ROUND || p.x+p.fw < o.x-ROUND || p.y > o.y+o.fh+ROUND || p.y+p.fh < o.y-ROUND) continue;
			if (!localOK( p.x, p.y, p.fw, p.fh )) return false;
		}
		return true;
	}
	private boolean localOK( int x, int y, int fw, int fh ){
		ArrayList<Integer> side = new ArrayList<>();
		for (int i = x; i < x+fw; i++){ side.add( (y-1)*N + i ); side.add( (y+fh)*N + i ); }
		for (int j = y; j < y+fh; j++){ side.add( j*N + x-1 ); side.add( j*N + x+fw ); }
		ArrayList<Integer> open = new ArrayList<>();
		for (int c : side) if (c >= 0 && c < N*N && openCell( c )) open.add( c );
		if (open.size() < 2) return true;
		int x0 = Math.max( 0, x-ROUND ), y0 = Math.max( 0, y-ROUND );
		int x1 = Math.min( N-1, x+fw-1+ROUND ), y1 = Math.min( N-1, y+fh-1+ROUND );
		HashSet<Integer> seen = new HashSet<>();
		ArrayList<Integer> q = new ArrayList<>();
		q.add( open.get(0) ); seen.add( open.get(0) );
		while (!q.isEmpty()){
			int c = q.remove( q.size()-1 ), cx = c % N, cy = c / N;
			for (int[] d : N4){
				int X = cx+d[0], Y = cy+d[1];
				if (X < x0 || Y < y0 || X > x1 || Y > y1) continue;
				int k = Y*N+X;
				if (!seen.contains( k ) && openCell( k )){ seen.add( k ); q.add( k ); }
			}
		}
		for (int c : open) if (!seen.contains( c )) return false;
		return true;
	}
	private boolean openCell( int c ){
		return pass( t[c] ) && furn[c] == FREE;
	}

	private int[] interior( Room o ){
		//x0, y0, x1, y1, W, H
		int x0 = o.x+1, y0 = o.y+1, x1 = o.x+o.w-2, y1 = o.y+o.h-2;
		return new int[]{x0, y0, x1, y1, x1-x0+1, y1-y0+1};
	}
	private ArrayList<int[]> roomCells( Room o ){
		int[] I = interior( o );
		ArrayList<int[]> c = new ArrayList<>();
		for (int y = I[1]; y <= I[3]; y++) for (int x = I[0]; x <= I[2]; x++) c.add( new int[]{x, y} );
		return c;
	}
	private ArrayList<int[]> wallRing( Room o ){
		int[] I = interior( o );
		ArrayList<int[]> c = new ArrayList<>();
		for (int[] p : roomCells( o )) if (p[0] == I[0] || p[0] == I[2] || p[1] == I[1] || p[1] == I[3]) c.add( p );
		return c;
	}

	//every open cell of the room can still reach every other
	private boolean connected( Room o ){
		HashSet<Integer> want = new HashSet<>();
		for (int[] p : roomCells( o )){
			int k = p[1]*N+p[0];
			if (pass( at(p[0],p[1]) ) && furn[k] == FREE) want.add( k );
		}
		if (want.isEmpty()) return true;
		int start = want.iterator().next();
		HashSet<Integer> seen = new HashSet<>();
		seen.add( start );
		ArrayList<Integer> q = new ArrayList<>();
		q.add( start );
		while (!q.isEmpty()){
			int c = q.remove( q.size()-1 ), x = c % N, y = c / N;
			for (int[] d : N4){
				int k = (y+d[1])*N + x+d[0];
				if (want.contains( k ) && seen.add( k )) q.add( k );
			}
		}
		return seen.size() == want.size();
	}

	private static boolean nonBlocking( String id ){
		return id.equals( "flowers" ) || id.equals( "tallgrass" ) || id.equals( "bones" );
	}

	//a decoration with a footprint of fw x fh cells; undone if it would cut off a room or the street network
	private boolean place( String id, int x, int y, int fw, int fh, Room room, boolean check ){
		for (int j = 0; j < fh; j++) for (int i = 0; i < fw; i++) if (!freeCell( x+i, y+j )) return false;
		boolean block = !nonBlocking( id );
		boolean[] before = block && check ? reach() : null;
		Obj o = new Obj( id, x, y, fw, fh );
		objs.add( o );
		for (int j = 0; j < fh; j++) for (int i = 0; i < fw; i++){
			int c = (y+j)*N + x+i;
			occ[c] = true;
			if (block) furn[c] = OBJ;
		}
		if (block && check && (!(room != null ? connected( room ) : globalOK()) || !keepsReach( before )
				|| room == null && !roundOK( o ))){
			objs.remove( objs.size()-1 );
			for (int j = 0; j < fh; j++) for (int i = 0; i < fw; i++){
				int c = (y+j)*N + x+i;
				occ[c] = false; furn[c] = FREE;
			}
			return false;
		}
		if (block && room == null) streetObjs.add( o );
		return true;
	}
	private boolean place( String id, int x, int y ){ return place( id, x, y, 1, 1, null, true ); }

	private boolean put( Room o, int x, int y, Object kind ){
		if (kind instanceof Integer){
			if (!freeCell( x, y )) return false;
			int c = y*N+x;
			boolean[] before = reach();
			furn[c] = (Integer)kind;
			if (!connected( o ) || !keepsReach( before )){ furn[c] = FREE; return false; }
			return true;
		}
		String k = (String)kind;
		if (k.equals( "chest" )){
			if (!freeCell( x, y )) return false;
			heaps.put( y*N+x, k );
			chestRoom.put( y*N+x, o );
			return true;
		}
		return place( k, x, y, 1, 1, o, true );
	}

	private interface Kind { Object get(); }

	private int placeN( Room o, List<int[]> cells, int n, Object kind ){
		int c = 0;
		for (int[] p : shuf( new ArrayList<>( cells ) )){
			if (c >= n) break;
			Object k = kind instanceof Kind ? ((Kind)kind).get() : kind;
			if (put( o, p[0], p[1], k )) c++;
		}
		return c;
	}

	private static String bed(){
		return "bed_" + new String[]{"red", "blue", "green"}[Random.Int(3)];
	}

	//interior recipes. The key rooms keep their own furniture set; every other room uses the village set.
	private static final HashMap<String, Object[][]> RECIPE = new HashMap<>();
	static {
		RECIPE.put( "서기실",      new Object[][]{{"top",1,2,"cupboard"},{"center","table"},{"corner","jars"},{"corner","sacks"}} );
		RECIPE.put( "창고",        new Object[][]{{"wall",2,3,"crate"},{"wall",1,2,"barrel"},{"wall",1,1,"sacks"},{"chest",1,2}} );
		RECIPE.put( "짐 창고",     new Object[][]{{"wall",2,3,"crate"},{"wall",1,2,"sacks"},{"corner","barrel"},{"chest",1,2}} );
		RECIPE.put( "회의실",      new Object[][]{{"center","table"},{"wall",2,2,"bench"},{"corner","cupboard"}} );
		RECIPE.put( "작업장",      new Object[][]{{"top",1,2,"workbench"},{"wall",1,2,"firewood"},{"corner","barrel"}} );
		RECIPE.put( "목공소",      new Object[][]{{"top",1,2,"workbench"},{"wall",2,3,"firewood"},{"corner","crate"}} );
		RECIPE.put( "민가",        new Object[][]{{"bed"},{"center","table"},{"corner","cupboard"},{"corner","jars"}} );
		RECIPE.put( "부엌",        new Object[][]{{"top",1,1,"stove"},{"top",1,1,"cupboard"},{"corner","jars"},{"corner","sacks"},{"center","table"}} );
		RECIPE.put( "가게",        new Object[][]{{"stall"},{"wall",1,2,"crate"},{"corner","jars"}} );
		RECIPE.put( "노점 터",     new Object[][]{{"floor",DIRT},{"stall"},{"wall",1,2,"barrel"},{"any",1,1,"crate"}} );
		RECIPE.put( "뒷마당",      new Object[][]{{"floor",Terrain.GRASS},{"any",1,2,"bush"},{"flowers",3,5},{"corner","firewood"}} );
		RECIPE.put( "무너진 집",   new Object[][]{{"floor",DIRT},{"wall",1,2,"rubble"},{"wall",1,1,"crate"}} );
		RECIPE.put( "무너진 종탑", new Object[][]{{"floor",DIRT},{"center","rubble"},{"wall",2,3,"rubble"},{"wall",1,1,"crate"}} );
		RECIPE.put( "빨래터",      new Object[][]{{"water"},{"wall",1,2,"barrel"},{"flowers",1,2}} );
		RECIPE.put( "마을 묘지",   new Object[][]{{"floor",Terrain.GRASS},{"graves"},{"any",1,1,"bush"},{"flowers",2,3}} );
		RECIPE.put( "작은 사당",   new Object[][]{{"center","altar"},{"corner","jars"},{"corner","bench"}} );
		RECIPE.put( "광석 하역장", new Object[][]{{"floor",DIRT},{"wall",3,4,"crate"},{"cart"},{"chest",1,1}} );
		RECIPE.put( "버섯 움막",   new Object[][]{{"floor",DIRT},{"any",2,3,"sacks"},{"corner","jars"},{"corner","bench"}} );
		RECIPE.put( "마을회관",    new Object[][]{{"top",3,4,BOOK},{"twotables"},{"chest",1,1}} );
		RECIPE.put( "대장간",      new Object[][]{{"stamp"}} );
		RECIPE.put( "약재고",      new Object[][]{{"top",3,4,SHELF},{"chest",1,1},{"wall",2,3,PILE}} );
		RECIPE.put( "조합 사무소", new Object[][]{{"stamp"}} );
		RECIPE.put( "막힌 골방",   new Object[][]{{"floor",DIRT},{"center","chest"},{"any",1,1,"bones"}} );
		RECIPE.put( "내려앉은 마루", new Object[][]{{"far","chest"}} );
	}

	private boolean table( Room o, int y, int x0, int x1 ){
		int len = x1-x0+1;
		if (len < 2) return false;
		for (int x = x0; x <= x1; x++) if (!freeCell( x, y )) return false;
		for (int x = x0; x <= x1; x++) furn[y*N+x] = x == x0 ? TL : x == x1 ? TR : TM;
		if (!connected( o )){
			for (int x = x0; x <= x1; x++) furn[y*N+x] = FREE;
			return false;
		}
		return true;
	}

	private int[] doorOf( Room o ){
		for (int y = o.y; y < o.y+o.h; y++) for (int x = o.x; x < o.x+o.w; x++){
			boolean e = x == o.x || y == o.y || x == o.x+o.w-1 || y == o.y+o.h-1;
			if (e && isDoorish( at(x,y) )) return new int[]{x, y};
		}
		return null;
	}

	private static ArrayList<int[]> list( int[]... cells ){
		return new ArrayList<>( java.util.Arrays.asList( cells ) );
	}

	private void furnish( Room o ){
		int[] I = interior( o );
		int x0 = I[0], y0 = I[1], x1 = I[2], y1 = I[3], W = I[4], H = I[5];
		Object[][] steps = RECIPE.get( o.name );
		if (steps == null) return;
		for (Object[] s : steps){
			String k = (String)s[0];
			switch (k){
				case "top": {
					ArrayList<int[]> c = new ArrayList<>();
					for (int x = x0; x <= x1; x++) c.add( new int[]{x, y0} );
					placeN( o, c, ri( (Integer)s[1], (Integer)s[2] ), s[3] );
					break;
				}
				case "wall": placeN( o, wallRing( o ), ri( (Integer)s[1], (Integer)s[2] ), s[3] ); break;
				case "any":  placeN( o, roomCells( o ), ri( (Integer)s[1], (Integer)s[2] ), s[3] ); break;
				case "chest": placeN( o, wallRing( o ), ri( (Integer)s[1], (Integer)s[2] ), "chest" ); break;
				case "corner": placeN( o, list( new int[]{x0,y0}, new int[]{x1,y0}, new int[]{x0,y1}, new int[]{x1,y1} ), 1, s[1] ); break;

				case "center": {
					int cx = x0 + (W>>1), cy = y0 + (H>>1);
					placeN( o, list( new int[]{cx,cy}, new int[]{cx-1,cy}, new int[]{cx,cy+1}, new int[]{cx+1,cy}, new int[]{cx,cy-1} ), 1, s[1] );
					break;
				}
				case "far": {
					if (o.chestAt != null){ put( o, o.chestAt[0], o.chestAt[1], s[1] ); break; }
					int[] d = doorOf( o );
					if (d == null) break;
					int[] best = null; int bd = -1;
					for (int[] p : roomCells( o )){
						if (!freeCell( p[0], p[1] )) continue;
						int q = Math.abs(p[0]-d[0]) + Math.abs(p[1]-d[1]);
						if (q > bd){ bd = q; best = p; }
					}
					if (best != null) put( o, best[0], best[1], s[1] );
					break;
				}
				case "bed": {
					ArrayList<Integer> xs = new ArrayList<>();
					for (int x = x0; x <= x1; x++) xs.add( x );
					for (int x : shuf( xs )) if (place( bed(), x, y0, 1, 2, o, true )) break;
					break;
				}
				case "stall": {
					int cx = x0 + (W>>1) - 1;
					for (int x : new int[]{cx, cx-1, cx+1}) if (x >= x0 && x+1 <= x1 && place( "stall", x, y0 + (H > 2 ? 1 : 0), 2, 1, o, true )) break;
					break;
				}
				case "cart": {
					for (int[] p : shuf( wallRing( o ) )) if (p[0]+1 <= x1 && place( "cart", p[0], p[1], 2, 1, o, true )) break;
					break;
				}
				case "flowers": {
					ArrayList<int[]> c = new ArrayList<>();
					for (int[] p : roomCells( o )) if (at(p[0],p[1]) == Terrain.GRASS) c.add( p );
					placeN( o, c, ri( (Integer)s[1], (Integer)s[2] ), "flowers" );
					break;
				}
				case "twotables": {
					int y = y0 + (H>>1);
					if (W >= 7){ table( o, y, x0+1, x0+2 ); table( o, y, x1-2, x1-1 ); }
					else if (W >= 4) table( o, y, x0+1, x0+2 );
					break;
				}
				case "floor":
					for (int[] p : roomCells( o )) if (at(p[0],p[1]) == Terrain.EMPTY_SP) set( p[0], p[1], (Integer)s[1] );
					break;
				case "water": {
					int y = y0 + (H>>1) - 1;
					for (int[] p : roomCells( o )){
						if (p[1] == y || p[1] == y+1) set( p[0], p[1], Terrain.WATER );
						else if (at(p[0],p[1]) == Terrain.EMPTY_SP) set( p[0], p[1], Terrain.GRASS );
					}
					break;
				}
				case "stamp": //the room's fixed plan
					if (o.plan == null) break;
					for (int j = 1; j < o.plan.length-1; j++) for (int i = 1; i < o.plan[j].length()-1; i++){
						char ch = o.plan[j].charAt( i );
						int x = o.x+i, y = o.y+j;
						if (ch == 'K') put( o, x, y, CAB );
						else if (ch == 'Y') put( o, x, y, DESK );
						else if (ch == 'F') put( o, x, y, FORGE );
						else if (ch == 'N') put( o, x, y, ANVIL );
						else if (ch == 'R') put( o, x, y, RACK );
						else if (ch == 'S') set( x, y, CELLAR );
						else if (ch == 'C' || ch == 'V') put( o, x, y, "chest" );
					}
					break;
				case "graves":
					for (int y = y0+1; y < y1; y += 2) for (int x = x0+1; x < x1; x += 2){
						if (freeCell( x, y )) place( r() < .5f ? "tomb" : "grave", x, y, 1, 1, o, true );
					}
					break;
			}
		}
	}

	private boolean byWall( int x, int y ){
		for (int[] d : N4) if (ws( at(x+d[0], y+d[1]) )) return true;
		return false;
	}
	private boolean street( int x, int y ){
		return x >= 0 && y >= 0 && x < N && y < N && (g[y][x] == 1 || g[y][x] == 7);
	}
	private static boolean inRect( Room o, int x, int y ){
		return x >= o.x && x < o.x+o.w && y >= o.y && y < o.y+o.h;
	}

	private void tallGrass(){
		Room sq = rooms.get( 0 );
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			int c = y*N+x;
			if (at(x,y) != Terrain.GRASS) continue;
			int v = g[y][x];
			if (v != 1 && v != 7 && v != 8) continue;
			if (x >= sq.x-2 && x <= sq.x+sq.w+1 && y >= sq.y-2 && y <= sq.y+sq.h+1) continue;
			if (occ[c] || furn[c] != FREE || heaps.containsKey( c ) || spawnCell[c] || nearDoor( x, y, 1 )) continue;
			boolean clearing = v == 7 || v == 8;
			if (vnoise( x, y, 61 ) > (clearing ? .42f : .55f)) set( x, y, Terrain.HIGH_GRASS );
		}
	}

	private static final float KEEP_DECOS = .8f;
	private static final List<String> COMMON = java.util.Arrays.asList( "flowers", "bush", "crate", "barrel", "sacks",
			"jars", "firewood", "cupboard", "bench", "rubble", "lamp", "lamp_off" );
	private int roadCrates;

	private void thinOut(){
		Room sq = rooms.get( 0 );
		HashMap<String, ArrayList<Obj>> common = new HashMap<>();
		int n = 0;
		for (int i = roadCrates; i < objs.size(); i++){
			Obj o = objs.get( i );
			if (!COMMON.contains( o.id ) || inRect( sq, o.x, o.y )) continue;
			if (!common.containsKey( o.id )) common.put( o.id, new ArrayList<>() );
			common.get( o.id ).add( o );
			n++;
		}
		if (n == 0) return;
		float drop = Math.min( .5f, objs.size() * (1 - KEEP_DECOS) / n );
		for (ArrayList<Obj> kind : common.values()){
			float want = kind.size() * drop;
			int go = (int)want + (r() < want - (int)want ? 1 : 0);
			for (Obj o : shuf( kind )){
				if (go <= 0) break;
				if (lastInRoom( o )) continue;
				objs.remove( o );
				streetObjs.remove( o );
				for (int j = 0; j < o.fh; j++) for (int i = 0; i < o.fw; i++){
					int c = (o.y+j)*N + o.x+i;
					occ[c] = false; furn[c] = FREE;
				}
				go--;
			}
		}
	}

	private boolean lastInRoom( Obj o ){
		for (Room q : rooms){
			if (!inRect( q, o.x, o.y )) continue;
			for (Obj p : objs) if (p != o && inRect( q, p.x, p.y )) return false;
			return true;
		}
		return false;
	}

	private static final float[] ODD_COUNT = {45, 40, 15}; //chance of none, one, two in a village
	//{decoration, where in the room, the rooms it suits}
	private static final String[][] ODD = {
			{"odd_clock",  "top",  "민가", "서기실", "회의실", "가게"},
			{"odd_tea",    "any",  "민가", "부엌", "회의실"},
			{"odd_vase",   "wall", "민가", "가게", "부엌", "회의실"},
	};

	private void oddThings(){
		int want = Random.chances( ODD_COUNT );
		for (String[] odd : shuf( new ArrayList<>( java.util.Arrays.asList( ODD ) ) )){
			if (want <= 0) return;
			List<String> names = java.util.Arrays.asList( odd ).subList( 2, odd.length );
			ArrayList<Room> fit = new ArrayList<>();
			for (Room o : rooms) if (!o.sq && names.contains( o.name )) fit.add( o );
			for (Room o : shuf( fit )){
				ArrayList<int[]> cells = new ArrayList<>();
				for (int[] p : odd[1].equals( "any" ) ? roomCells( o ) : wallRing( o )){
					//a tall thing stands against the back wall, never under a door
					if (odd[1].equals( "top" ) && (p[1] != o.y+1 || at( p[0], p[1]-1 ) != Terrain.WALL)) continue;
					cells.add( p );
				}
				if (placeN( o, cells, 1, odd[0] ) == 1){ want--; break; }
			}
		}
	}

	private void placeAll(){
		//the street network must stay whole: every door, every way in, and the street by the hidden door
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			int v = at(x,y);
			if (isDoor( v )) goals.add( y*N+x );
			if (v == HIDDEN) for (int[] d : N4){
				int X = x+d[0], Y = y+d[1];
				if (pass( at(X,Y) ) && g[Y][X] != 2) goals.add( Y*N+X );
			}
		}
		for (int[] p : spawns) goals.add( p[1]*N+p[0] );

		//the blocked old road: crates piled across it at the map edge. Placed before anything else, so nothing placed later can shut
		// a pocket between itself and these crates
		for (int d = -1; d <= 1; d++){
			boolean horiz = bp[1] == 1 || bp[1] == N-2;
			int x = horiz ? bp[0]+d : bp[0], y = horiz ? bp[1] : bp[1]+d;
			if (openTile( at(x,y) )) place( "crate", x, y, 1, 1, null, false );
		}
		roadCrates = objs.size();
		//any bit of the old road left behind the crates grows over with hedge, so no walled-off pocket is left
		{
			boolean[] seen = reach();
			ArrayList<Integer> q = new ArrayList<>();
			for (Obj o : objs) for (int[] d : N4){
				int X = o.x+d[0], Y = o.y+d[1];
				if (X < 1 || Y < 1 || X > N-2 || Y > N-2) continue;
				if (!seen[Y*N+X] && pass( at(X,Y) ) && !isDoorish( at(X,Y) ) && furn[Y*N+X] == FREE) q.add( Y*N+X );
			}
			while (!q.isEmpty()){
				int c = q.remove( q.size()-1 ), x = c % N, y = c / N;
				if (seen[c] || !pass( at(x,y) ) || isDoorish( at(x,y) )) continue;
				seen[c] = true;
				set( x, y, Terrain.WALL ); g[y][x] = 0;
				for (int[] d : N4){
					int X = x+d[0], Y = y+d[1];
					if (X >= 1 && Y >= 1 && X <= N-2 && Y <= N-2 && !seen[Y*N+X]) q.add( Y*N+X );
				}
			}
		}

		//the hatch down to floor 2, in the ordinary room farthest from the ways in (closed for now)
		float avx = 0, avy = 0;
		for (int[] p : spawns){ avx += p[0]/3f; avy += p[1]/3f; }
		ArrayList<Room> plain = new ArrayList<>();
		for (Room o : rooms) if (!o.sq && o.tag == null && !o.lm) plain.add( o );
		Room stairs = null; float far = -1;
		for (Room o : plain){
			float d = hyp( o.cx-avx, o.cy-avy );
			if (d > far){ far = d; stairs = o; }
		}
		if (stairs != null){
			int[] I = interior( stairs );
			set( I[0] + (I[4]>>1), I[1] + (I[5]>>1), Terrain.EXIT );
		}

		//the village square: a well in the middle, a lamp at each corner, flower beds, benches facing the well
		int c = 30;
		place( "well", c-1, c-1, 2, 2, null, false );
		for (int[] q : new int[][]{{24,24,1,1},{36,24,-1,1},{24,36,1,-1},{36,36,-1,-1}}){
			int x = q[0], y = q[1], i = q[2], j = q[3];
			for (int[] ab : new int[][]{{0,0},{i,0},{0,j}}){
				set( x+ab[0], y+ab[1], Terrain.GRASS );
				place( "flowers", x+ab[0], y+ab[1] );
			}
			place( "lamp", x+i, y+j, 1, 1, null, false );
		}
		place( "bench", c-1, c+2, 1, 1, null, false ); place( "bench", c, c+2, 1, 1, null, false );
		place( "bench", c-1, c-3, 1, 1, null, false ); place( "bench", c, c-3, 1, 1, null, false );

		for (Room o : rooms) if (!o.sq) furnish( o );
		ArrayList<Room> more = new ArrayList<>();
		for (Room o : plain) if (o != stairs && !o.name.equals( "창고" ) && !o.name.equals( "짐 창고" )) more.add( o );
		shuf( more );
		for (int i = 0; i < 8 && i < more.size(); i++) placeN( more.get(i), wallRing( more.get(i) ), 1, "chest" );

		//clearings: a tree in the bigger ones, bushes against the hedge, flowers and a tuft of tall grass
		for (int[] cl : clear){
			int cx = cl[0], cy = cl[1], R = cl[2];
			ArrayList<int[]> cells = new ArrayList<>();
			for (int j = -R; j <= R; j++) for (int i = -R; i <= R; i++){
				int x = cx+i, y = cy+j;
				if (x > 1 && y > 1 && x < N-2 && y < N-2 && hyp(i,j) <= R+.3f && (at(x,y) == Terrain.GRASS || at(x,y) == DIRT)) cells.add( new int[]{x, y} );
			}
			if (R >= 3){
				ArrayList<int[]> inner = new ArrayList<>();
				for (int[] p : cells) if (!pathSet[p[1]*N+p[0]] && !byWall( p[0], p[1] )) inner.add( p );
				Collections.sort( inner, (a, b) -> Float.compare( hyp(a[0]-cx, a[1]-cy), hyp(b[0]-cx, b[1]-cy) ) );
				for (int[] p : inner) if (place( "tree", p[0], p[1] )) break;
			}
			ArrayList<int[]> edge = new ArrayList<>();
			for (int[] p : cells){
				if (pathSet[p[1]*N+p[0]]) continue;
				for (int[] d : N4) if (g[p[1]+d[1]][p[0]+d[0]] == 0){ edge.add( p ); break; }
			}
			int b = 0;
			for (int[] p : shuf( new ArrayList<>( edge ) )){
				if (b >= ri(1,2)) break;
				if (place( "bush", p[0], p[1] )) b++;
			}
			for (int[] p : cells) if (at(p[0],p[1]) == Terrain.GRASS && r() < .3f) place( "flowers", p[0], p[1] );
		}

		//street lamps: about every 8 steps along the street loop, on the street edge against a wall, never by a door
		ArrayList<int[]> lamps = new ArrayList<>();
		int step = 0;
		for (int[] pp : path){
			if (++step < 8) continue;
			ArrayList<int[]> cand = new ArrayList<>();
			for (int j = -2; j <= 2; j++) for (int i = -2; i <= 2; i++){
				int x = pp[0]+i, y = pp[1]+j;
				if (!street( x, y ) || pathSet[y*N+x] || !byWall( x, y ) || nearDoor( x, y, 1 )) continue;
				boolean close = false;
				for (int[] l : lamps) if (hyp( l[0]-x, l[1]-y ) < 6){ close = true; break; }
				if (close || (x >= 23 && x <= 37 && y >= 23 && y <= 37)) continue;
				cand.add( new int[]{x, y} );
			}
			Collections.sort( cand, (a, b) -> Float.compare( hyp(a[0]-pp[0], a[1]-pp[1]), hyp(b[0]-pp[0], b[1]-pp[1]) ) );
			for (int[] p : cand) if (place( h2( p[0], p[1], 93 ) < .4f ? "lamp_off" : "lamp", p[0], p[1] )){
				lamps.add( p ); step = 0; break;
			}
		}

		//things people leave outside their houses, against the house wall
		String[][] CLUTTER = {{"barrel","crate"},{"crate","firewood","barrel"},{"firewood","barrel"},{"crate","barrel","sacks"}};
		for (Room o : rooms){
			if (!o.roofed) continue;
			int want = ri(0,2);
			if (want == 0) continue;
			ArrayList<int[]> cand = new ArrayList<>();
			for (int y = o.y-1; y <= o.y+o.h; y++) for (int x = o.x-1; x <= o.x+o.w; x++){
				if (inRect( o, x, y ) || !street( x, y ) || pathSet[y*N+x] || nearDoor( x, y, 1 )) continue;
				boolean touch = false;
				for (int[] d : N4) if (inRect( o, x+d[0], y+d[1] )){ touch = true; break; }
				if (touch) cand.add( new int[]{x, y} );
			}
			int n = 0; int[] last = null;
			for (int[] p : shuf( cand )){
				if (n >= want) break;
				if (last != null && Math.abs(last[0]-p[0]) + Math.abs(last[1]-p[1]) > 1) continue;
				String[] cl = CLUTTER[Math.max( 0, o.d )];
				if (place( cl[Random.Int( cl.length )], p[0], p[1] )){ n++; last = p; }
			}
		}

		//fallen stones from old walls lying at the street edge
		{
			int n = 0;
			for (int[] p : shuf( new ArrayList<>( path ) )){
				if (n >= 5) break;
				for (int[] d : N4){
					int X = p[0]+d[0], Y = p[1]+d[1];
					if (X < 0 || Y < 0 || X >= N || Y >= N || g[Y][X] != 1 || pathSet[Y*N+X]) continue;
					if (!byWall( X, Y ) || nearDoor( X, Y, 1 )) continue;
					if (place( "rubble", X, Y )){ n++; break; }
				}
			}
		}

		//one hay cart parked in the market quarter
		{
			ArrayList<int[]> cand = new ArrayList<>(), market = new ArrayList<>();
			for (int y = 2; y < N-2; y++) for (int x = 2; x < N-3; x++){
				if (g[y][x] != 1 || g[y][x+1] != 1 || pathSet[y*N+x] || pathSet[y*N+x+1]) continue;
				if (!ws( at(x,y-1) ) || !ws( at(x+1,y-1) ) || nearDoor( x, y, 1 ) || nearDoor( x+1, y, 1 )) continue;
				cand.add( new int[]{x, y} );
				for (Room o : rooms) if (!o.sq && o.d == 3 && hyp( o.cx-x, o.cy-y ) < 9){ market.add( new int[]{x, y} ); break; }
			}
			for (int[] p : shuf( market.isEmpty() ? cand : market )) if (place( "cart", p[0], p[1], 2, 1, null, true )) break;
		}

		//a signpost by each way in
		for (int[] sp : spawns){
			ArrayList<int[]> cand = new ArrayList<>();
			for (int j = -3; j <= 3; j++) for (int i = -3; i <= 3; i++){
				int x = sp[0]+i, y = sp[1]+j;
				if (x < 1 || y < 1 || x > N-2 || y > N-2 || g[y][x] != 1 || !byWall( x, y )) continue;
				cand.add( new int[]{x, y} );
			}
			Collections.sort( cand, (a, b) -> Float.compare( Math.abs( hyp(a[0]-sp[0], a[1]-sp[1]) - 2.5f ), Math.abs( hyp(b[0]-sp[0], b[1]-sp[1]) - 2.5f ) ) );
			for (int[] p : cand) if (place( "sign", p[0], p[1] )) break;
		}


		thinOut();
		oddThings();
		tallGrass();

		//windows: on the front wall of each roofed house, not next to the door
		for (Room o : rooms){
			if (!o.roofed) continue;
			int y = o.y+o.h-1;
			for (int x = o.x+1; x < o.x+o.w-1; x++){
				if (at(x,y) != Terrain.WALL || ws( at(x,y+1) ) || nearDoor( x, y, 1 )) continue;
				if (h2( x, y, 77 ) < .45f) windows.add( y*N+x );
			}
		}
	}

	//==================================================================== 4. game terrain and the rest

	private void finish(){
		for (int i = 0; i < N*N; i++){
			int v = t[i];
			switch (v){
				case CRACKED:  map[i] = Terrain.EMPTY;    ground[i] = G_CRACKED; break;
				case PLAZA:    map[i] = Terrain.EMPTY;    ground[i] = G_PLAZA;   break;
				case DIRT:     map[i] = Terrain.EMPTY;    ground[i] = G_DIRT;    break;
				case HIDDEN:   map[i] = Terrain.SECRET_DOOR; break;
				case WEAK:     map[i] = Terrain.EMPTY_SP; cracked[i] = true; break;
				case HOLE:     map[i] = Terrain.CHASM; break;
				case Terrain.EXIT: map[i] = Terrain.EMPTY_SP; ground[i] = G_HATCH; break;
				case CELLAR:   map[i] = Terrain.EMPTY_SP; ground[i] = G_CELLAR; break;
				case Terrain.WALL: map[i] = windows.contains( i ) ? Terrain.WALL_DECO : Terrain.WALL; break;
				default: map[i] = v;
			}
			if (furn[i] >= 0) furniture[i] = furn[i];
		}

		//the map edge is always wall
		for (int i = 0; i < N; i++){
			map[i] = map[(N-1)*N + i] = map[i*N] = map[i*N + N-1] = Terrain.WALL;
		}

		for (Room o : rooms){
			if (o.roofed) for (int y = o.y; y < o.y+o.h; y++) for (int x = o.x; x < o.x+o.w; x++) house[y*N+x] = true;
			//every door with a look of its own, locked or not (VillageDoors)
			if (o.theme != null){
				keyDoors.add( new int[]{o.door[1]*N + o.door[0]} );
				keyThemes.add( o.theme );
				for (int[] d : o.innerDoors){
					keyDoors.add( new int[]{d[1]*N + d[0]} );
					keyThemes.add( o.theme );
				}
			}
		}
		//the wall above a house's back door is drawn with the house, so the door's top matches
		for (int y = 0; y < N-1; y++) for (int x = 0; x < N; x++){
			int b = (y+1)*N+x;
			if (!house[y*N+x] && house[b] && (map[b] == Terrain.DOOR || map[b] == Terrain.LOCKED_DOOR)) house[y*N+x] = true;
		}

		for (int cell : heaps.keySet()){
			Room o = chestRoom.get( cell );
			String n = o == null ? "" : o.name;
			int kind;
			switch (n){
				case "창고": case "짐 창고": case "광석 하역장": case "대장간": kind = 1; break;
				case "막힌 골방": case "내려앉은 마루": kind = 2; break;
				case "마을회관":    kind = 3; break;
				case "약재고":      kind = 5; break;
				case "조합 사무소": kind = o.plan[cell/N - o.y].charAt( cell%N - o.x ) == 'V' ? 6 : 0; break;
				default:            kind = 0;
			}
			chests.add( new int[]{cell, kind} );
		}

		//how far each wall cell is from open ground: the deep inside of the hedges is left in shadow
		int[] depth = new int[N*N];
		java.util.Arrays.fill( depth, 99 );
		ArrayList<Integer> q = new ArrayList<>();
		for (int i = 0; i < N*N; i++) if (!DungeonTileSheet.wallStitcheable( map[i] )){ depth[i] = 0; q.add( i ); }
		for (int k = 0; k < q.size(); k++){
			int c = q.get(k), x = c % N, y = c / N;
			for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++){
				int X = x+i, Y = y+j;
				if (X < 0 || Y < 0 || X >= N || Y >= N) continue;
				int n = Y*N+X;
				if (depth[n] > depth[c]+1){ depth[n] = depth[c]+1; q.add( n ); }
			}
		}
		shadow = new int[N*N];
		for (int i = 0; i < N*N; i++){
			shadow[i] = house[i] || depth[i] < 2 ? -1 : depth[i] >= 3 ? VillageArt.SHADOW_SOLID : VillageArt.SHADOW_DITHER;
		}
	}
}
