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

public class VeinLayout extends MineLayout {

	//what a room is: areas.get( area[y][x] ).tag
	public static final String HOLLOW = "hollow", START = "start", DIG = "dig", DEN = "den", CAMP = "camp",
			FIELD = "field", WELL = "well", CART = "cart";

	public static class Area {
		public final String tag;
		public final int cx, cy;
		//the mouth of a room outside the ring: the cell inside it, which way the ring lies, steps to it
		public int mx, my, dx, dy, steps;

		Area( String tag, int cx, int cy ){
			this.tag = tag;
			this.cx = cx;
			this.cy = cy;
		}
		boolean leaf(){ return tag.equals( FIELD ) || tag.equals( WELL ) || tag.equals( CART ); }
	}

	public ArrayList<Area> areas = new ArrayList<>();
	//which of them a cell belongs to, or -1
	public int[][] area = new int[N][N];

	//things that will change during play, so VeinLevel draws them and they are not in the picture. Same numbers as in things
	public ArrayList<int[]> loose = new ArrayList<>();
	//the old way out: its lowest two cells, right of each other, are old and old+1; it runs up from there. Shut for now
	public int old = -1;
	//cells in front of a thick vein, which is in the wall above
	public int[] lodes = {};

	private static final int OLD_LONG = 4;

	public static VeinLayout make( int seed ){
		for (;; seed++){
			VeinLayout L = new VeinLayout();
			if (L.generate( seed )) return L;
		}
	}

	private boolean generate( int seed ){
		this.seed = seed;
		state = seed*7919 + 29;
		bottom = true;
		cartPath = new int[]{};
		for (int[] a : R) Arrays.fill( a, -1 );
		for (int[] a : info) Arrays.fill( a, -1 );
		for (int[] a : area) Arrays.fill( a, -1 );
		return caves() && furnish();
	}

	private boolean edge( int x, int y ){
		return x > 4 && y > 5 && x < N-5 && y < N-5;
	}

	//--- the caves

	//an uneven hollow. only: just where there is rock
	private void blob( double cx, double cy, double rx, double ry, int kind, int id, boolean only ){
		double p1 = r()*6.28, p2 = r()*6.28, p3 = r()*6.28;
		for (int y = (int) Math.floor( cy - ry*1.5 ); y <= cy + ry*1.5; y++) for (int x = (int) Math.floor( cx - rx*1.5 ); x <= cx + rx*1.5; x++){
			if (!edge( x, y ) || (only && K[y][x] != ROCK)) continue;
			double a = Math.atan2( y-cy, x-cx ), w = 1 + .15*Math.sin( a*2+p1 ) + .11*Math.sin( a*3+p2 ) + .07*Math.sin( a*5+p3 );
			if (hyp( (x-cx)/rx, (y-cy)/ry ) >= w) continue;
			K[y][x] = kind;
			area[y][x] = id;
		}
	}

	//a winding way
	private void way( double ax, double ay, double bx, double by, double wide ){
		double L = hyp( bx-ax, by-ay ), nx = -(by-ay)/L, ny = (bx-ax)/L;
		int n = (int) Math.ceil( L*2 );
		double amp = (r()-.5)*Math.min( 5, L*.34 ), ph = r()*6.28;
		for (int i = 0; i <= n; i++){
			double t = i/(double) n, o = Math.sin( t*Math.PI )*amp + Math.sin( t*9+ph )*.5*Math.sin( t*Math.PI );
			double x = ax + (bx-ax)*t + nx*o, y = ay + (by-ay)*t + ny*o, w = wide + .45*Math.sin( t*7+ph );
			for (int j = -3; j <= 3; j++) for (int q = -3; q <= 3; q++){
				int X = (int) Math.round( x )+q, Y = (int) Math.round( y )+j;
				if (hyp( X-x, Y-y ) < w && edge( X, Y ) && K[Y][X] == ROCK) K[Y][X] = CAVE;
			}
		}
	}

	private int openBeside( int x, int y ){
		int n = 0;
		for (int[] d : N4) if (open( x+d[0], y+d[1] )) n++;
		return n;
	}

	private boolean doorBeside( int x, int y ){
		for (int[] d : N8) if (kind( x+d[0], y+d[1] ) == LOCK) return true;
		return false;
	}

	private boolean leafAt( int x, int y ){
		return on( x, y ) && area[y][x] >= 0 && areas.get( area[y][x] ).leaf();
	}

	private boolean caves(){
		//1. the great hollow
		areas.add( new Area( HOLLOW, MID, MID ) );
		blob( MID, MID, 9.6, 7.6, CORE, 0, false );

		//2. eleven places round it. No two of the rooms outside beside each other, nor two of a kind; the camp is not the
		// hero's neighbour
		List<String> order = null;
		for (int t = 0; t < 500; t++){
			order = shuf( new ArrayList<>( Arrays.asList( START, DIG, DIG, DIG, DEN, DEN, DEN, CAMP, FIELD, WELL, CART ) ) );
			boolean ok = true;
			for (int i = 0; i < order.size() && ok; i++){
				String a = order.get( i ), b = order.get( (i+1) % order.size() );
				boolean la = new Area( a, 0, 0 ).leaf(), lb = new Area( b, 0, 0 ).leaf();
				ok = !(la && lb) && !a.equals( b ) && !(a+b).equals( START+CAMP ) && !(a+b).equals( CAMP+START );
			}
			if (ok) break;
		}
		int n = order.size();
		double A0 = r()*6.28;
		double[][] on = new double[n][];
		for (int i = 0; i < n; i++){
			String tag = order.get( i );
			double a = A0 + (i + (r()-.5)*.25)/n*Math.PI*2, c = Math.cos( a ), s = Math.sin( a )*.97;
			if (new Area( tag, 0, 0 ).leaf()){
				double d = 15.2 + r(), e = 23.4;
				on[i] = new double[]{ MID + c*d, MID + s*d };
				areas.add( new Area( tag, (int) Math.round( MID + c*e ), (int) Math.round( MID + s*e ) ) );
			} else {
				double d = 18.2 + r()*3, big = tag.equals( DIG ) ? 4.1 : tag.equals( CAMP ) ? 4.4 : tag.equals( DEN ) ? 3 : 3.2;
				on[i] = new double[]{ MID + c*d, MID + s*d };
				areas.add( new Area( tag, (int) Math.round( on[i][0] ), (int) Math.round( on[i][1] ) ) );
				blob( on[i][0], on[i][1], big + r()*.6, big*.86 + r()*.5, CAVE, areas.size()-1, false );
			}
		}

		//3. the ring, and three ways from it into the hollow
		for (int i = 0; i < n; i++) way( on[i][0], on[i][1], on[(i+1) % n][0], on[(i+1) % n][1], 1.7 );
		int k0 = ri( 0, n-1 );
		for (int d : new int[]{ 0, 4, 7 }){
			double[] w = on[(k0+d) % n];
			double a = Math.atan2( w[1]-MID, w[0]-MID );
			way( MID + Math.cos( a )*7, MID + Math.sin( a )*5.5, w[0], w[1], 1.75 );
		}

		//4. the rooms outside the ring: only where rock is left, with one short mouth
		for (int id = 0; id < areas.size(); id++) if (areas.get( id ).leaf() && !leaf( areas.get( id ), id )) return false;

		roughen();
		if (!nooks()) return false;

		//5. the floors
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
			if (area[y][x] < 0 || K[y][x] != CAVE) continue;
			Area o = areas.get( area[y][x] );
			if (o.tag.equals( FIELD )) K[y][x] = SHARDS;
			if (o.tag.equals( WELL ) && hyp( (x-o.cx)/2.3, (y-o.cy)/1.5 ) < 1) K[y][x] = SPRING;
			if (o.tag.equals( CAMP ) && Math.abs( x-o.cx ) <= 2 && Math.abs( y-o.cy ) <= 1) K[y][x] = WOOD;
		}

		return oldWay();
	}

	private boolean leaf( Area o, int id ){
		boolean cart = o.tag.equals( CART );
		int[][] before = new int[N][];
		for (int y = 0; y < N; y++) before[y] = K[y].clone();
		blob( o.cx, o.cy, cart ? 4 : 4.2, cart ? 3.3 : 3.4, CAVE, id, true );
		//what touches a cave that was there before is rock again
		int size = 0;
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (area[y][x] != id) continue;
			boolean touches = false;
			for (int[] d : N8) touches |= before[y+d[1]][x+d[0]] != ROCK;
			if (touches){
				K[y][x] = ROCK;
				area[y][x] = -1;
			} else size++;
		}
		if (size < (cart ? 28 : 24) || area[o.cy][o.cx] != id) return false;

		//the shortest straight way to the ring
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			if (area[y][x] != id) continue;
			for (int[] d : N4) for (int k = 1; k < 7; k++){
				//a door needs wall on both sides
				if (cart && k == 1 && (open( x + d[0] + d[1], y + d[1] + d[0] ) || open( x + d[0] - d[1], y + d[1] - d[0] ))) break;
				int X = x + d[0]*k, Y = y + d[1]*k;
				if (!edge( X, Y ) || area[Y][X] == id) break;
				if (before[Y][X] == ROCK) continue;
				if (before[Y][X] == CAVE && k > 1 && (o.steps == 0 || k < o.steps || (k == o.steps && r() < .3))){
					o.mx = x;
					o.my = y;
					o.dx = d[0];
					o.dy = d[1];
					o.steps = k;
				}
				break;
			}
		}
		if (o.steps == 0) return false;
		for (int k = 1; k < o.steps; k++) K[o.my + o.dy*k][o.mx + o.dx*k] = CAVE;
		if (cart){
			down = (o.my+o.dy)*N + o.mx+o.dx;
			K[down/N][down%N] = LOCK;
		} else {
			//two cells wide
			int s = r() < .5 ? 1 : -1;
			for (int k = 0; k <= o.steps; k++){
				int X = o.mx + o.dx*k + (o.dy != 0 ? s : 0), Y = o.my + o.dy*k + (o.dx != 0 ? s : 0);
				if (edge( X, Y ) && K[Y][X] == ROCK) K[Y][X] = CAVE;
			}
		}
		return true;
	}

	private void roughen(){
		ArrayList<int[]> more = new ArrayList<>();
		for (int y = 6; y < N-6; y++) for (int x = 6; x < N-6; x++){
			if (K[y][x] != ROCK || openBeside( x, y ) == 0 || doorBeside( x, y )) continue;
			boolean leaf = false;
			for (int j = -2; j <= 2; j++) for (int i = -2; i <= 2; i++) leaf |= Math.abs( i ) + Math.abs( j ) < 4 && leafAt( x+i, y+j );
			if (!leaf && hash( x>>1, y>>1, seed+4 ) < .30 && hash( x, y, seed+6 ) < .85) more.add( new int[]{x, y} );
		}
		for (int[] p : more) K[p[1]][p[0]] = CAVE;
		for (int y = 6; y < N-6; y++) for (int x = 6; x < N-6; x++){
			if (!leafAt( x, y )) continue;
			Area o = areas.get( area[y][x] );
			if (hyp( x-o.cx, y-o.cy ) <= 3 || Math.abs( x-o.mx ) + Math.abs( y-o.my ) <= 2 || openBeside( x, y ) == 4) continue;
			if (hash( x>>1, y>>1, seed+8 ) < .28){
				K[y][x] = ROCK;
				area[y][x] = -1;
			}
		}
		//no lone rocks, no dents one cell wide
		for (int t = 0; t < 3; t++) for (int y = 5; y < N-5; y++) for (int x = 5; x < N-5; x++){
			if (doorBeside( x, y ) || K[y][x] == LOCK) continue;
			int o = openBeside( x, y );
			boolean leaf = false;
			for (int[] d : N4) leaf |= leafAt( x+d[0], y+d[1] );
			if (K[y][x] == ROCK && o >= 3 && !leaf) K[y][x] = CAVE;
			else if (K[y][x] == CAVE && o <= 1){
				K[y][x] = ROCK;
				area[y][x] = -1;
			}
		}
	}

	//caves that can only be reached through the hollow belong to it
	private boolean nooks(){
		Area st = byTag( START );
		if (K[st.cy][st.cx] != CAVE) return false;
		boolean[][] seen = new boolean[N][N];
		int[] q = new int[N*N];
		int n = 1;
		q[0] = st.cy*N + st.cx;
		seen[st.cy][st.cx] = true;
		for (int i = 0; i < n; i++) for (int[] d : N4){
			int x = q[i] % N + d[0], y = q[i] / N + d[1];
			if (kind( x, y ) == ROCK || K[y][x] == CORE || seen[y][x]) continue;
			seen[y][x] = true;
			q[n++] = y*N + x;
		}
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (K[y][x] == CAVE && !seen[y][x]){
			if (area[y][x] >= 0) return false;
			K[y][x] = CORE;
		}
		return true;
	}

	//the villagers' old way out: up from the hollow's back wall. A mass of crystal stands in it
	private boolean oldWay(){
		for (int dx : shuf( new ArrayList<>( Arrays.asList( -6, -5, -4, -3, -2, 1, 2, 3, 4, 5 ) ) )){
			int x = MID+dx, y = MID;
			while (K[y][x] != ROCK) y--;
			boolean ok = y >= MID-12 && y - OLD_LONG > 2;
			//rock on all sides, and the hollow's floor in front
			for (int j = 0; j <= OLD_LONG; j++) for (int i = -1; i <= 2; i++) ok &= !open( x+i, y-j );
			ok &= K[y+1][x] == CORE && K[y+1][x+1] == CORE && K[y+2][x] == CORE && K[y+2][x+1] == CORE;
			if (!ok) continue;
			for (int j = 0; j < OLD_LONG; j++) for (int i = 0; i <= 1; i++){
				K[y-j][x+i] = OLD;
				solid[y-j][x+i] = true;
				if (j == 0) info[y][x+i] = Thing.PLUG.ordinal();
			}
			old = y*N + x;
			return true;
		}
		return false;
	}

	//--- what stands where

	public Area byTag( String tag ){
		for (Area o : areas) if (o.tag.equals( tag )) return o;
		return null;
	}

	private ArrayList<Area> all( String tag ){
		ArrayList<Area> a = new ArrayList<>();
		for (Area o : areas) if (o.tag.equals( tag )) a.add( o );
		return a;
	}

	//a place where anything put down would be in the way
	private boolean narrow( int x, int y ){
		if ((!open( x-1, y ) && !open( x+1, y )) || (!open( x, y-1 ) && !open( x, y+1 ))) return true;
		if (wallish( x, y ) == 0) return false;
		for (int[] d : N8) if (d[0] != 0 && d[1] != 0 && !open( x+d[0], y+d[1] ) && open( x+d[0], y ) && open( x, y+d[1] )) return true;
		return false;
	}

	private ArrayList<int[]> cells( Area o ){
		int id = areas.indexOf( o );
		ArrayList<int[]> a = new ArrayList<>();
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (area[y][x] == id && free( x, y )) a.add( new int[]{x, y} );
		return a;
	}

	private List<int[]> edges( Area o ){
		ArrayList<int[]> c = cells( o );
		c.removeIf( p -> wallish( p[0], p[1] ) == 0 || narrow( p[0], p[1] ) );
		return shuf( c );
	}

	private void scatter( Area o, Thing... ts ){
		List<int[]> c = edges( o );
		for (Thing t : ts) for (int[] p : c){
			if (free( p[0], p[1] ) && at( t, p[0], p[1] )) break;
		}
	}

	private static int away( int[] p, Area o ){
		return Math.max( Math.abs( p[0]-o.mx ), Math.abs( p[1]-o.my ) );
	}

	private boolean chestIn( Area o, LootChest.Kind kind ){
		for (int[] p : edges( o )) if (chest( p[0], p[1], kind )) return true;
		return false;
	}

	//free cells below a straight wall at least two thick
	private ArrayList<int[]> wallFeet( Area o ){
		ArrayList<int[]> c = cells( o );
		c.removeIf( p -> open( p[0], p[1]-1 ) || open( p[0]-1, p[1]-1 ) || open( p[0]+1, p[1]-1 ) || open( p[0], p[1]-2 ) );
		return c;
	}

	private void lamps( Area o, int n ){
		ArrayList<int[]> got = new ArrayList<>();
		for (int[] p : shuf( wallFeet( o ) )){
			if (got.size() == n) return;
			if (info[p[1]-1][p[0]] != -1 || near( p[0], p[1], got, 4 )) continue;
			got.add( p );
			wallLamp( p[0], p[1] );
		}
	}

	private void loose( Thing t, int x, int y, int hides ){
		loose.add( new int[]{ t.ordinal(), x, y, y + t.h, hides } );
	}

	//can everything but the hollow be walked to without entering it?
	private boolean ringWhole(){
		boolean[][] no = new boolean[N][N];
		int n = 0;
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (K[y][x] == CORE){
			no[y][x] = true;
			if (walk( x, y )) n++;
		}
		return reach( no ) == total() - n;
	}

	private boolean furnish(){
		Area st = byTag( START ), cp = byTag( CAMP ), fd = byTag( FIELD ), wl = byTag( WELL ), ct = byTag( CART );

		//the ladder up to the mine
		Room s = new Room();
		s.cx = st.cx;
		s.cy = st.cy;
		if (K[s.cy][s.cx] != CAVE) return false;
		start = ladderFoot( s );
		if (start < 0) return false;
		if (old >= 0 && Math.max( Math.abs( start%N - old%N ), Math.abs( start/N - old/N ) ) < 20) return false;
		if (reach( null ) != total() || !ringWhole()) return false;

		//the great crystal, in the middle of the hollow
		ArrayList<Integer> c = new ArrayList<>();
		for (int y = MID-1; y <= MID+1; y++) for (int x = MID-2; x <= MID+2; x++){
			if (K[y][x] != CORE) return false;
			c.add( y*N + x );
		}
		for (int q : c){
			solid[q/N][q%N] = true;
			info[q/N][q%N] = Thing.CORE_CRYSTAL.ordinal();
		}
		loose( Thing.CORE_CRYSTAL, MID*16+8-48, (MID+2)*16-88, (MID+1)*16 );
		light( MID+.5, MID+2.5, 8, 1 );
		//and the one that shuts the old way
		int ox = old % N, oy = old / N;
		loose( Thing.PLUG, ox*16-4, (oy+1)*16-37, -1 );
		light( ox+1, oy+1, 3.5, 1 );
		light( ox+1, oy-2.5, 3, 2 );

		reached = reach( null );
		if (reached != total()) return false;

		//mouths stay free, and so does the way to the ladder
		for (Area o : areas) if (o.leaf()) for (int k = -1; k <= o.steps+1; k++) for (int t = -1; t <= 1; t++){
			int x = o.mx + o.dx*k + (o.dy != 0 ? t : 0), y = o.my + o.dy*k + (o.dx != 0 ? t : 0);
			if (on( x, y ) && (k > 0 || t == 0)) used[y][x] = true;
		}
		int sx = start % N, sy = start / N;
		used[sy][sx] = used[sy+1][sx] = true;

		//the room of the fallen cart: whoever falls lands in the shallow water in its middle
		for (int i = -1; i <= 1; i++) if (area[ct.cy][ct.cx+i] != areas.indexOf( ct )) return false;
		for (int i = -1; i <= 1; i++) PUD[ct.cy][ct.cx+i] = true;
		landing = ct.cy*N + ct.cx;
		used[ct.cy+1][ct.cx] = true;

		puddles( wl );

		ladder( sx, sy );
		light( sx+.5, sy+.6, 6, 0 );
		lamps( st, 2 );
		scatter( st, Thing.LAMP, Thing.RUBBLE, Thing.CRATE );

		//where they dug: thick veins in the back wall
		ArrayList<Integer> veins = new ArrayList<>();
		int i = 0;
		for (Area o : all( DIG )){
			ArrayList<int[]> got = new ArrayList<>();
			for (int[] p : shuf( wallFeet( o ) )){
				if (got.size() == 2) break;
				if (near( p[0], p[1], got, 3 )) continue;
				got.add( p );
				Thing t = got.size() == 1 ? Thing.LODE_A : Thing.LODE_B;
				loose( t, p[0]*16-3, p[1]*16-18, -1 );
				info[p[1]-1][p[0]] = t.ordinal();
				used[p[1]][p[0]] = true; //where one stands to dig
				veins.add( p[1]*N + p[0] );
				light( p[0]+.5, p[1]+.2, 4, 1 );
			}
			lamps( o, 1 );
			if (i < 2 && !chestIn( o, LootChest.Kind.MINER )) return false;
			scatter( o, Thing.BUD_A, Thing.RUBBLE, i == 0 ? Thing.PICK : Thing.ORE, Thing.STONE, Thing.BUD_B );
			i++;
		}
		if (veins.size() < 4) return false;
		lodes = new int[veins.size()];
		for (int k = 0; k < lodes.length; k++) lodes[k] = veins.get( k );

		if (!camp( cp )) return false;

		i = 0;
		for (Area o : all( DEN )){
			if (i < 2 && !chestIn( o, LootChest.Kind.PIT_BOX )) return false;
			scatter( o, i % 2 == 0 ? Thing.BUD_B : Thing.BUD_A, Thing.STONE, i == 2 ? Thing.RUBBLE : Thing.ORE );
			light( o.cx+.5, o.cy, 4, 1 );
			i++;
		}

		//broken crystals all over its floor (VeinArt)
		light( fd.cx+.5, fd.cy+.5, 5, 1 );
		//the good chest, as far in as it can be: every step to it can be heard
		List<int[]> far = edges( fd );
		far.sort( (a, b) -> away( b, fd ) - away( a, fd ) );
		boolean hidden = false;
		for (int[] p : far) if (chest( p[0], p[1], LootChest.Kind.PIT_HIDDEN )){ hidden = true; break; }
		if (!hidden) return false;
		scatter( fd, Thing.BUD_A, Thing.BUD_B );
		light( wl.cx+.5, wl.cy+.5, 6, 1 );
		scatter( wl, Thing.BUD_A, Thing.BUD_B, Thing.BUD_A, Thing.STONE );

		if (!cartRoom( ct )) return false;

		//small crystals and stones along the walls
		ArrayList<int[]> e = new ArrayList<>(), got = new ArrayList<>();
		for (int y = 2; y < N-2; y++) for (int x = 2; x < N-2; x++){
			if ((K[y][x] == CAVE || K[y][x] == CORE) && !leafAt( x, y ) && free( x, y ) && wallish( x, y ) > 0 && !narrow( x, y )) e.add( new int[]{x, y} );
		}
		Thing[] odds = { Thing.BUD_A, Thing.STONE, Thing.BUD_B, Thing.RUBBLE, Thing.BUD_A, Thing.ORE, Thing.BUD_B, Thing.STONE };
		for (int[] p : shuf( e )){
			if (got.size() > 30) break;
			if (near( p[0], p[1], got, 4 )) continue;
			Thing t = odds[got.size() % odds.length];
			if (!at( t, p[0], p[1] )) continue;
			got.add( p );
			if (t == Thing.BUD_A || t == Thing.BUD_B) light( p[0]+.5, p[1]+.5, 3.2, 1 );
		}

		if (!ringWhole()) return false;
		for (int[] q : chests) solid[q[0]/N][q[0]%N] = false;
		return true;
	}

	//where the miners rested: a floor of boards, a tent, what they left behind
	private boolean camp( Area o ){
		//the tent stands behind the boards, or on them where there is no room
		boolean stands = false;
		for (int y = o.cy-2; y <= o.cy && !stands; y++) for (int dx : new int[]{ 0, -1, 1 }){
			int x = o.cx+dx;
			boolean ok = open( x, y-1 );
			for (int i = -1; i <= 1; i++) ok &= free( x+i, y ) && open( x+i, y+1 );
			if (!ok || !block( y*N + x-1, y*N + x, y*N + x+1 )) continue;
			things.add( new int[]{ Thing.TENT.ordinal(), x*16-15, (y+1)*16-38, (y+1)*16, y*16 } );
			for (int i = -1; i <= 1; i++){
				used[y][x+i] = true;
				info[y][x+i] = Thing.TENT.ordinal();
			}
			if (on( x, y+1 )) used[y+1][x] = true;
			stands = true;
			break;
		}
		if (!stands) return false;
		for (int[] p : new int[][]{ {-2, -1}, {2, -1}, {-2, 1}, {2, 1} }){
			int x = o.cx+p[0], y = o.cy+p[1];
			if (!free( x, y ) || narrow( x, y )) continue;
			Thing t = p[1] < 0 ? (p[0] < 0 ? Thing.CRATE : Thing.SACKS) : p[0] < 0 ? Thing.LAMP : Thing.TABLE;
			if (at( t, x, y ) && t == Thing.LAMP) light( x+.5, y, 7, 0 );
		}
		light( o.cx+.5, o.cy+1, 6, 0 );
		lamps( o, 2 );
		if (!chestIn( o, LootChest.Kind.PIT_CRATE )) return false;
		scatter( o, Thing.FIREWOOD, Thing.BARREL, Thing.PICK, Thing.CART_TIPPED );
		return true;
	}

	private boolean cartRoom( Area o ){
		List<int[]> c = shuf( cells( o ) );
		//the cart and what it carried beside it
		boolean done = false;
		for (int[] p : c){
			if (done) break;
			if (hyp( p[0]-o.cx, p[1]-o.cy ) > 2.6 || narrow( p[0], p[1] )) continue;
			for (int d : new int[]{ -1, 1 }){
				int x = p[0]+d, y = p[1];
				if (done || !free( x, y ) || narrow( x, y )) continue;
				if (!chest( x, y, LootChest.Kind.CARGO )) continue;
				if (!at( Thing.CART_WRECK, p[0], p[1] )){
					chests.remove( chests.size()-1 );
					solid[y][x] = used[y][x] = false;
					reached++;
					continue;
				}
				done = true;
			}
		}
		if (!done) return false;
		int n = 0;
		for (int[] p : c) if (n < 2 && free( p[0], p[1] ) && wallish( p[0], p[1] ) == 0 && at( Thing.PLANKS, p[0], p[1] )) n++;
		scatter( o, Thing.CRYSTAL, Thing.RUBBLE, Thing.BUD_B );
		light( o.cx+.5, o.cy+.5, 6, 2 );
		return true;
	}

	private void puddles( Area well ){
		boolean[][] no = new boolean[N][N];
		ArrayList<double[]> c = new ArrayList<>();
		for (int y = 1; y < N-1; y++) for (int x = 1; x < N-1; x++){
			no[y][x] = K[y][x] != CAVE || used[y][x] || leafAt( x, y ) || hyp( x-well.cx, y-well.cy ) <= 7 || hyp( x - start%N, y - start/N ) < 3;
			for (int[] d : N8){
				int k = kind( x+d[0], y+d[1] );
				no[y][x] |= k != ROCK && k != CAVE;
			}
			if (!no[y][x] && wallish( x, y ) > 0) c.add( new double[]{ hash( x, y, seed+101 ), x, y } );
		}
		c.sort( (a, b) -> Double.compare( a[0], b[0] ) );
		ArrayList<int[]> got = new ArrayList<>();
		for (double[] h : c){
			int x = (int) h[1], y = (int) h[2];
			if (got.size() == 9) break;
			if (near( x, y, got, 9 )) continue;
			got.add( new int[]{x, y} );
			int size = 3 + (int) (hash( x, y, 102 )*6);
			ArrayList<int[]> q = new ArrayList<>();
			q.add( new int[]{x, y} );
			PUD[y][x] = true;
			for (int t = 0; q.size() < size && t < 60; t++){
				int[] p = q.get( (int) (hash( t, x*61+y, 103 )*q.size()) ), d = N4[(int) (hash( t, x*61+y, 104 )*4)];
				int X = p[0]+d[0], Y = p[1]+d[1];
				if (!inb( X, Y ) || no[Y][X] || PUD[Y][X]) continue;
				PUD[Y][X] = true;
				q.add( new int[]{X, Y} );
			}
		}
		for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (K[y][x] == SPRING) PUD[y][x] = true;
	}

	//on the side of the barred door where the fallen cart lies
	public boolean inCartRoom( int cell ){
		int a = area[cell / N][cell % N];
		return a >= 0 && areas.get( a ).tag.equals( CART );
	}

	//--- saving

	@Override
	public void store( Bundle b ){
		super.store( b );
		int[] a = new int[N*N], m = new int[areas.size()*7];
		String[] tags = new String[areas.size()];
		for (int c = 0; c < a.length; c++) a[c] = area[c/N][c%N];
		for (int i = 0; i < tags.length; i++){
			Area o = areas.get( i );
			tags[i] = o.tag;
			System.arraycopy( new int[]{ o.cx, o.cy, o.mx, o.my, o.dx, o.dy, o.steps }, 0, m, i*7, 7 );
		}
		b.put( "vein_area", a );
		b.put( "vein_tags", tags );
		b.put( "vein_places", m );
		b.put( "vein_loose", flat( loose, 5 ) );
		b.put( "vein_old", old );
		b.put( "vein_lodes", lodes );
	}

	public static VeinLayout restore( Bundle b ){
		VeinLayout L = MineLayout.restore( b, new VeinLayout() );
		int[] a = b.getIntArray( "vein_area" ), m = b.getIntArray( "vein_places" );
		String[] tags = b.getStringArray( "vein_tags" );
		for (int c = 0; c < a.length; c++) L.area[c/N][c%N] = a[c];
		for (int i = 0; i < tags.length; i++){
			Area o = new Area( tags[i], m[i*7], m[i*7+1] );
			o.mx = m[i*7+2];
			o.my = m[i*7+3];
			o.dx = m[i*7+4];
			o.dy = m[i*7+5];
			o.steps = m[i*7+6];
			L.areas.add( o );
		}
		L.loose = rows( b.getIntArray( "vein_loose" ), 5 );
		L.old = b.getInt( "vein_old" );
		L.lodes = b.getIntArray( "vein_lodes" );
		return L;
	}
}
