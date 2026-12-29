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

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.Arrays;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.*;

public class MineArt {

	public static final String THINGS = "environment/mine_things.png";
	//what only stands on floor 3 (art/vein/export.html)
	public static final String VEIN_THINGS = "environment/vein_things.png";
	public static final int SHEET = 256;

	static final int PX = N*16;

	//everything on the sheet, and the things that only have a name
	public enum Thing {
		LIFT       ( 0,   0,   56, 62, true ),
		LADDER     ( 60,  216, 14, 24, false ),
		BED_GREEN  ( 76,  0,   16, 32, true ),
		BED_RED    ( 93,  0,   16, 32, true ),
		LAMP       ( 110, 0,   14, 26, true ),
		STAIRS     ( 125, 0,   30, 26, true ),
		CART_END   ( 156, 0,   16, 19, true ),
		CART       ( 173, 0,   20, 18, true ),
		CART_EMPTY ( 194, 0,   20, 18, true ),
		PICK       ( 215, 0,   16, 18, true ),
		WINCH      ( 232, 0,   18, 18, true ),
		BARREL     ( 0,   63,  16, 16, true ),
		CART_TIPPED( 0,   216, 27, 25, true ),
		CRATE      ( 38,  63,  16, 16, true ),
		CRYSTAL    ( 55,  63,  16, 16, true ),
		CRYSTAL_S  ( 72,  63,  16, 16, true ),
		EYE        ( 89,  63,  16, 16, false ),
		FIREWOOD   ( 106, 63,  16, 16, true ),
		LEVER      ( 96,  216, 18, 18, true ), //waiting, pulled
		OIL        ( 140, 63,  16, 16, true ),
		ORE        ( 157, 63,  16, 16, true ),
		SACKS      ( 174, 63,  16, 16, true ),
		STOVE      ( 191, 63,  16, 16, true ),
		TABLE      ( 208, 63,  16, 16, true ),
		PLANKS     ( 105, 80,  16, 15, false ),
		DOOR_BROKEN( 122, 80,  16, 14, false ),
		RUBBLE     ( 156, 80,  16, 14, true ),
		STONE      ( 215, 80,  16, 14, true ),
		WALL_LAMP  ( 232, 80,  9,  12, false ),
		//these have no picture of their own
		SUPPORT, SHAFT, BURIED,
		//mines are saved with these by number: new ones go to the end
		LIFT_CAGE  ( 0,   96,  32, 20, true ),
		FALLEN_A   ( 33,  96,  18, 25, true ),
		FALLEN_B   ( 52,  96,  18, 25, true ),
		FALLEN_C   ( 71,  96,  18, 25, true ),
		STRIKE     ( 90,  96,  16, 16, false ),
		PILE_A     ( 0,   193, 18, 20, true ),
		PILE_B     ( 19,  193, 18, 20, true ),
		PILE_C     ( 38,  193, 18, 20, true ),
		DRUM       ( 57,  193, 16, 20, true ),
		LANTERN    ( 74,  193, 14, 14, false ),
		HOOK       ( 89,  193, 14, 12, false ),
		//four or three pictures beside each other, a pixel apart: see MineEyes
		HEART      ( 128, 128, 30, 38, true ),
		LENS       ( 128, 167, 18, 18, false ),
		LENS_SIDE  ( 136, 187, 16, 20, false ),
		SHARD      ( 104, 193, 8,  8,  false ),
		LENS_SIDE_E( 136, 208, 16, 20, false ),
		CART_WRECK ( 28,  216, 27, 25, true ),
		FENCE, GAP,
		STEP       ( 78,  216, 16, 12, false ), //the boards at the foot of a ladder: where one climbs
		ROD_H      ( 96,  236, 10, 3,  false ), //the iron rod from the lever to the rails
		ROD_V      ( 108, 236, 3,  10, false ),
		//floor 3, from a sheet of its own
		CORE_CRYSTAL( 0,  0,   96, 92, true,  true ),
		PLUG       ( 97,  0,   40, 44, true,  true ), //shuts the villagers' old way out
		LODE_A     ( 138, 0,   22, 20, false, true ),
		LODE_B     ( 161, 0,   22, 20, false, true ),
		BUD_A      ( 184, 0,   16, 16, true,  true ),
		BUD_B      ( 201, 0,   16, 16, true,  true ),
		TENT       ( 97,  45,  46, 40, true,  true );

		public final int sx, sy, w, h;
		public final boolean blocks, vein;

		Thing(){ this( -1, -1, 16, 16, true ); }
		Thing( int sx, int sy, int w, int h, boolean blocks ){ this( sx, sy, w, h, blocks, false ); }
		Thing( int sx, int sy, int w, int h, boolean blocks, boolean vein ){
			this.vein = vein;
			this.sx = sx;
			this.sy = sy;
			this.w = w;
			this.h = h;
			this.blocks = blocks;
		}

		public Image image(){
			return new Image( vein ? VEIN_THINGS : THINGS, sx, sy, w, h );
		}

		//the n-th of several
		public Image image( int n ){
			return new Image( THINGS, sx + n*(w+1), sy, w, h );
		}
	}

	//a door's picture seen from the front {x, y} for closed, locked, open; and from the side for closed, locked
	public static final int[][] DOOR_PIT    = { {225, 63}, {240, 63}, {0, 80},  {173, 80}, {180, 80} };
	public static final int[][] DOOR_RAIL   = { {15, 80},  {30, 80},  {45, 80}, {187, 80}, {194, 80} };
	public static final int[][] DOOR_SLUICE = { {60, 80},  {75, 80},  {90, 80}, {201, 80}, {208, 80} };

	//--- the two pictures, kept while the same floor is shown

	private static Pixmap lowerPm, upperPm;
	//every cracked beam by itself, since it can break
	private static final ArrayList<Pixmap> crackedPm = new ArrayList<>();
	private static Painter shown;
	private static long shownLevel = Long.MIN_VALUE;

	private static void prepare( MineLayout L ){
		long id = Dungeon.seedCurDepth() * 31 + L.seed;
		if (shown != null && id == shownLevel && TextureCache.contains( lowerPm ) && TextureCache.contains( upperPm )) return;
		if (lowerPm != null) TextureCache.remove( lowerPm );
		if (upperPm != null) TextureCache.remove( upperPm );
		if (shown == null || id != shownLevel){
			int[] s = pixels( THINGS );
			shown = L instanceof VeinLayout ? new VeinArt( (VeinLayout) L, s, pixels( VEIN_THINGS ) ) : new Painter( L, s );
			shown.paint();
			shownLevel = id;
		}
		for (Pixmap p : crackedPm) TextureCache.remove( p );
		crackedPm.clear();
		lowerPm = pixmap( shown.lower );
		upperPm = pixmap( shown.upper );
		for (int[] b : L.beams){
			if (b[4] != 1) continue;
			int[] f = frame( b );
			Pixmap pm = new Pixmap( f[2], f[3], Pixmap.Format.RGBA8888 );
			pm.setBlending( Pixmap.Blending.None );
			for (int j = 0; j < f[3]; j++) for (int i = 0; i < f[2]; i++){
				int x = f[0]+i, y = f[1]+j, c = x < 0 || y < 0 || x >= PX || y >= PX ? 0 : shown.cracked[y*PX + x];
				if (c >>> 24 != 0) pm.drawPixel( i, j, c << 8 | c >>> 24 );
			}
			crackedPm.add( pm );
		}
		//both must be in the cache, or the next call would think one of them gone
		TextureCache.get( lowerPm );
		TextureCache.get( upperPm );
	}

	private static int[] pixels( String sheet ){
		Pixmap pm = TextureCache.get( sheet ).bitmap;
		int[] s = new int[SHEET*pm.getHeight()];
		for (int i = 0; i < s.length; i++){
			int c = pm.getPixel( i % SHEET, i / SHEET );
			s[i] = c >>> 8 | c << 24;
		}
		return s;
	}

	private static Pixmap pixmap( int[] argb ){
		Pixmap pm = new Pixmap( PX, PX, Pixmap.Format.RGBA8888 );
		pm.setBlending( Pixmap.Blending.None );
		for (int i = 0; i < argb.length; i++) if (argb[i] >>> 24 != 0) pm.drawPixel( i % PX, i / PX, argb[i] << 8 | argb[i] >>> 24 );
		return pm;
	}

	public static Image ground( MineLayout L ){
		prepare( L );
		return new Image( TextureCache.get( lowerPm ) );
	}

	public static Image over( MineLayout L ){
		prepare( L );
		return new Image( TextureCache.get( upperPm ) );
	}

	//where a beam is drawn: x, y, width, height
	private static int[] frame( int[] beam ){
		int long_ = (beam[2] - beam[1] + 1)*16;
		return beam[0] == 1 ? new int[]{ beam[1]*16 - 6, beam[3]*16 - 16, long_ + 12, 34 }
				: new int[]{ beam[3]*16 + 1, beam[1]*16 - 15, 16, long_ + 18 };
	}

	//the n-th cracked beam, where it belongs
	public static Image cracked( MineLayout L, int n ){
		prepare( L );
		Image i = new Image( TextureCache.get( crackedPm.get( n ) ) );
		for (int[] b : L.beams) if (b[4] == 1 && n-- == 0){
			i.x = frame( b )[0];
			i.y = frame( b )[1];
		}
		return i;
	}

	//what one cell looks like, for the info window
	public static Image cell( MineLayout L, int cell ){
		Image i = ground( L );
		i.frame( cell % N * 16, cell / N * 16, 16, 16 );
		return i;
	}

	//how bright it is at this pixel: for what MineLevel draws itself
	public static float brightness( MineLayout L, float x, float y ){
		prepare( L );
		return (float) shown.bright( x, y );
	}

	//--- painting. Numbers and colours are those of the mock

	static final int OUT = 0xFF1C1A22;

	static int rgb( int c ){ return 0xFF000000 | c; }
	static int a( int rgb, double alpha ){ return (int) Math.round( alpha*255 ) << 24 | rgb; }

	public static class Painter {

		public final int[] lower = new int[PX*PX], cracked = new int[PX*PX];
		public int[] upper = new int[PX*PX];
		private final MineLayout L;
		final int[] sheet;
		final int[][] depth = new int[N][N];
		final double[][] lum = new double[N][N], cool = new double[N][N];

		public Painter( MineLayout L, int[] sheet ){
			this.L = L;
			this.sheet = sheet;
		}

		public void paint(){
			depths();
			floor();
			water();
			if (!L.bottom) shaft();
			walls();
			rails();
			sewerWall();
			things();
			beams( false );
			int[] all = upper;
			upper = cracked;
			beams( true );
			upper = all;
			sewerRibs();
			rims();
			deep();
			light();
			glow();
			daylight();
		}

		//--- colours

		void put( int x, int y, int c ){
			if (x >= 0 && y >= 0 && x < PX && y < PX) lower[y*PX + x] = 0xFF000000 | c;
		}

		void dark( int x, int y, double f ){
			if (x < 0 || y < 0 || x >= PX || y >= PX) return;
			int c = lower[y*PX + x];
			lower[y*PX + x] = 0xFF000000 | (int) ((c >> 16 & 255)*f) << 16 | (int) ((c >> 8 & 255)*f) << 8 | (int) ((c & 255)*f);
		}

		private static int over( int top, int under ){
			int ta = top >>> 24, ua = under >>> 24;
			if (ta == 255 || ua == 0) return top;
			if (ta == 0) return under;
			double A = ta/255., B = ua/255.*(1-A), all = A+B;
			int r = (int) Math.round( ((top >> 16 & 255)*A + (under >> 16 & 255)*B) / all );
			int g = (int) Math.round( ((top >> 8 & 255)*A + (under >> 8 & 255)*B) / all );
			int b = (int) Math.round( ((top & 255)*A + (under & 255)*B) / all );
			return (int) Math.round( all*255 ) << 24 | r << 16 | g << 8 | b;
		}

		private void fill( int[] to, int x, int y, int w, int h, int c ){
			for (int j = Math.max( 0, y ); j < Math.min( PX, y+h ); j++) for (int i = Math.max( 0, x ); i < Math.min( PX, x+w ); i++){
				to[j*PX + i] = over( c, to[j*PX + i] );
			}
		}

		void fill( int x, int y, int w, int h, int c ){ fill( lower, x, y, w, h, c ); }
		private void up( int x, int y, int w, int h, int c ){ fill( upper, x, y, w, h, c ); }

		//part of a thing: above the given pixel row it hides who stands behind it. What is drawn in front of such a
		// part goes over it, too
		private void thing( int x, int y, int w, int h, int c, int hides ){
			for (int j = y; j < y+h; j++) for (int i = x; i < x+w; i++){
				if (i < 0 || j < 0 || i >= PX || j >= PX) continue;
				int p = j*PX + i;
				lower[p] = over( c, lower[p] );
				if (j < hides || upper[p] != 0) upper[p] = over( c, upper[p] );
			}
		}

		//a colour laid thinly over the ground
		private void tint( int x, int y, int c, double al ){
			if (x >= 0 && y >= 0 && x < PX && y < PX) lower[y*PX + x] = over( a( c, al ), lower[y*PX + x] );
		}

		private static int mix( int ground, int water, double mul, double a ){
			int c = 0xFF;
			for (int s = 16; s >= 0; s -= 8){
				int v = (int) Math.round( (ground >> s & 255)*mul*a + (water >> s & 255)*(1-a) );
				c = c << 8 | Math.max( 0, Math.min( 255, v ) );
			}
			return c;
		}

		static double sm( int x, int y, double c, int s ){
			double gx = x/c, gy = y/c;
			int x0 = (int) Math.floor( gx ), y0 = (int) Math.floor( gy );
			double fx = gx-x0, fy = gy-y0, u = fx*fx*(3-2*fx), v = fy*fy*(3-2*fy);
			double a = hash( x0, y0, s ), b = hash( x0+1, y0, s ), d = hash( x0, y0+1, s ), e = hash( x0+1, y0+1, s );
			double p = a + (b-a)*u, q = d + (e-d)*u;
			return p + (q-p)*v;
		}

		//uneven lumps of rock: which one, how far from its edge, where in it
		double lump, edge, inX, inY;

		void chunk( int x, int y, int cw, int ch, int s ){
			int gx = Math.floorDiv( x, cw ), gy = Math.floorDiv( y, ch );
			double a = 1e9, b = 1e9;
			for (int j = -1; j <= 1; j++) for (int i = -1; i <= 1; i++){
				int X = gx+i, Y = gy+j;
				double dx = (x - (X + .2 + hash( X, Y, s )*.6)*cw)/cw, dy = (y - (Y + .2 + hash( X, Y, s+1 )*.6)*ch)/ch, d = hyp( dx, dy );
				if (d < a){
					b = a;
					a = d;
					lump = hash( X, Y, s+2 );
					inX = dx;
					inY = dy;
				} else if (d < b) b = d;
			}
			edge = b-a;
		}

		//0 the sluice room's water, 1 puddles
		int texel( int pool, int x, int y ){
			return sheet[(128 + (y & 63))*SHEET + pool*64 + (x & 63)];
		}

		private static final int[] DIRT = { 0x9A8268, 0x86705A, 0x75614F, 0x625143 }, CAVEF = { 0x938578, 0x7F7268, 0x6E635B, 0x5B514C },
				TUNF = { 0x857360, 0x726252, 0x625448, 0x51453D };

		private int ground( int k, int x, int y ){
			int[] P = k == TUN ? TUNF : k == CAVE ? CAVEF : DIRT;
			double n = sm( x, y, 17, 1 )*.62 + sm( x, y, 6, 2 )*.38, h = hash( x, y, 3 );
			if (k == CAVE){
				//bare rock: slabs with cracks between them
				chunk( x + (int) (sm( x, y, 6, 15 )*5), y, 19, 14, 16 );
				if (edge < .035 && sm( x, y, 9, 17 ) > .42) return P[3];
				n = n*.7 + lump*.3 + (edge < .08 && inY < 0 ? .12 : 0);
			}
			return h < .022 ? P[3] : h > .985 ? P[0] : n > .64 ? P[0] : n > .38 ? P[1] : P[2];
		}

		private static final int[] BOARD = { 0x8A6D4D, 0x7F6347, 0x937552, 0x745A41 };

		//a floor of boards of uneven colour, nailed down at their ends
		static int boards( int x, int y ){
			int b = y >> 2, r = y & 3, s = x >> 5, j = (int) Math.floor( hash( b, s, 4 )*28 ) + s*32;
			if (r == 3 || x == j) return 0x46352B;
			int c = BOARD[(int) (hash( b, x < j ? s*2 : s*2+1, 5 )*4)];
			if (r == 1 && (x == j-2 || x == j+2)) return 0x3C3034;
			double worn = sm( x, y, 21, 18 );
			double m = (r == 0 ? 1.13 : r == 2 ? .94 : 1) * (worn > .66 ? 1.07 : worn < .3 ? .88 : 1);
			//grain
			if (r == 1 && hash( x >> 2, b, 19 ) < .16) m *= .86;
			return times( c, m );
		}

		static int times( int c, double m ){
			return clamp( (c >> 16 & 255)*m ) << 16 | clamp( (c >> 8 & 255)*m ) << 8 | clamp( (c & 255)*m );
		}

		//gravel the rails lie in: 1 in the middle of it, less toward its ragged edge
		private double bed( int x, int y ){
			double X = x/16. - .5, Y = y/16. - .5;
			int a = (int) Math.floor( X ), b = (int) Math.floor( Y );
			double fx = X-a, fy = Y-b;
			double v = ((rail( a, b ) ? 1-fx : 0) + (rail( a+1, b ) ? fx : 0))*(1-fy) + ((rail( a, b+1 ) ? 1-fx : 0) + (rail( a+1, b+1 ) ? fx : 0))*fy;
			return v == 0 ? 0 : v + (sm( x, y, 5, 21 )-.5)*.3 + (hash( x, y, 22 )-.5)*.12;
		}

		private int gravel( int x, int y ){
			chunk( x, y, 4, 3, 23 );
			return edge < .13 ? 0x4A423F : inY < -.2 && lump > .35 ? 0x938A80 : lump < .4 ? 0x655C56 : 0x786E66;
		}

		private static int flag( int x, int y ){
			int ry = y >> 3, ox = (ry & 1)*6, rx = (x+ox)/12, a = (x+ox) % 12, b = y & 7;
			double t = hash( rx, ry, 6 );
			return a == 0 || b == 0 ? 0x4B5551 : a == 1 || b == 1 ? 0x9DABA2 : t < .33 ? 0x7F8D86 : t < .66 ? 0x87948A : 0x76847F;
		}

		//--- the ground

		//how far each cell lies in the rock
		private void depths(){
			int[] q = new int[N*N];
			int n = 0;
			for (int[] r : depth) Arrays.fill( r, 99 );
			for (int y = 0; y < N; y++) for (int x = 0; x < N; x++) if (L.open( x, y )){
				depth[y][x] = 0;
				q[n++] = y*N + x;
			}
			for (int k = 0; k < n; k++) for (int[] d : N8){
				int x = q[k] % N, y = q[k] / N, X = x+d[0], Y = y+d[1];
				if (X < 0 || Y < 0 || X >= N || Y >= N || depth[Y][X] != 99) continue;
				depth[Y][X] = depth[y][x] + 1;
				q[n++] = Y*N + X;
			}
		}

		static boolean soil( int k ){
			return k == GAL || k == TUN || k == CAVE || k == CORE || k == SPRING || k == SHARDS;
		}

		void floor(){
			for (int y = 0; y < PX; y++) for (int x = 0; x < PX; x++){
				int cx = x >> 4, cy = y >> 4, k = L.K[cy][cx], c;
				if (k == ROCK) continue;
				boolean door = k == DOOR || k == LOCK;
				if (k == WOOD || (door && L.ST[cy][cx] != L_STONE)){
					c = boards( x, y );
				} else if (k == FLAG || door){
					c = hash( x, y, 7 ) < .05 ? 0x6A7873 : flag( x, y );
				} else if (k == WATER){
					boolean up = L.kind( cx, (y-2) >> 4 ) == FLAG, up2 = L.kind( cx, (y-5) >> 4 ) == FLAG, dn = L.kind( cx, (y+3) >> 4 ) == FLAG;
					c = mix( flag( x, y ), texel( 0, x, y ), up ? .42 : up2 ? .55 : .72, up || dn ? .62 : .42 );
				} else if (k == SHAFT) c = 0x0A0910;
				else {
					//different grounds run into each other
					int k2 = L.kind( (x + (int) Math.floor( (sm( x, y, 4, 11 )-.5)*9 )) >> 4, (y + (int) Math.floor( (sm( x, y, 4, 12 )-.5)*9 )) >> 4 );
					c = ground( soil( k2 ) ? k2 : k, x, y );
					if (bed( x, y ) > .46) c = gravel( x, y );
				}
				put( x, y, c );
			}
			for (int y = 1; y < PX-1; y++) for (int x = 1; x < PX-1; x++){
				if (L.K[y >> 4][x >> 4] != WATER) continue;
				int u = L.kind( x >> 4, (y-3) >> 4 );
				if (u != ROCK && u != WATER && u != LOCK) dark( x, y, .72 );
			}
			//stones, more of them along the walls and the rails
			for (int k = 0; k < 2600; k++){
				int x = (int) Math.floor( hash( k, 1, 13 )*PX ), y = (int) Math.floor( hash( k, 2, 13 )*PX ), cx = x >> 4, cy = y >> 4;
				if (!soil( L.K[cy][cx] ) || (x & 15) > 12 || (y & 15) > 13 || L.RAIL[cy][cx]) continue;
				boolean side = rail( cx-1, cy ) || rail( cx+1, cy ) || rail( cx, cy-1 ) || rail( cx, cy+1 );
				for (int[] d : N4) if (!L.open( cx+d[0], cy+d[1] )) side = true;
				double h = hash( k, 3, 13 );
				if (h > (side ? .55 : .14)) continue;
				stone( x, y, hash( k, 4, 13 ) < .3 ? 3 : hash( k, 4, 13 ) < .7 ? 2 : 1, hash( k, 5, 13 ) < .12 );
			}
		}

		//one that fell from a cart is rusty with ore
		private void stone( int x, int y, int w, boolean ore ){
			int h = w == 3 ? 2 : 1;
			for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) put( x+i, y+j, j == 0 && i < w-1 ? (ore ? 0xC08A5E : 0xA99B8D) : ore ? 0x8A5A42 : 0x81746A );
			for (int i = 0; i < w; i++) dark( x+i, y+h, .58 );
			dark( x+w, y+h-1, .7 );
		}

		//--- muddy water in hollows

		private double wet( int x, int y ){
			if (x < 0 || y < 0 || x >= N || y >= N) return 0;
			if (L.PUD[y][x]) return 1;
			if (L.open( x, y )) return 0;
			for (int[] d : N4){
				int X = x+d[0], Y = y+d[1];
				if (X >= 0 && Y >= 0 && X < N && Y < N && L.PUD[Y][X]) return .9;
			}
			return 0;
		}

		double wetAt( int x, int y ){
			double X = x/16. - .5, Y = y/16. - .5;
			int a = (int) Math.floor( X ), b = (int) Math.floor( Y );
			double fx = X-a, fy = Y-b;
			double v = (wet( a, b )*(1-fx) + wet( a+1, b )*fx)*(1-fy) + (wet( a, b+1 )*(1-fx) + wet( a+1, b+1 )*fx)*fy;
			return v == 0 ? 0 : v + (sm( x, y, 9, 105 )-.5)*.34 + (sm( x, y, 4, 106 )-.5)*.12;
		}

		private void water(){
			for (int y = 0; y < PX; y++) for (int x = 0; x < PX; x++){
				if (!soil( L.K[y >> 4][x >> 4] )) continue;
				double f = wetAt( x, y );
				if (f < .28) continue;
				if (f < .42){
					dark( x, y, f < .35 ? .85 : .70 );
					continue;
				}
				boolean far = wetAt( x, y-2 ) < .42;
				put( x, y, mix( lower[y*PX + x], texel( L.K[y >> 4][x >> 4] == SPRING ? 2 : 1, x, y ), far ? .40 : .66, f < .5 ? .66 : f < .6 ? .48 : f < .75 ? .34 : .24 ) );
				//the near shore shines, and so do a few ripples
				if (!far && wetAt( x, y+1 ) < .42 && sm( x, y, 7, 107 ) > .42) tint( x, y, 0xB9D3CC, .55 );
				else if (f > .62 && hash( x + (y & 7)*3 >> 3, y, 108 ) < .05 && (x + (y & 7)*3 & 7) < 5) tint( x, y, 0xA9CFCB, (x + (y & 7)*3 & 7) % 4 == 0 ? .18 : .38 );
			}
		}

		//--- the ventilation shaft: its far wall can be seen, darker the deeper

		private static boolean hole( int x, int y, double r ){
			double X = (x/16. - MID - .5)/(4.45+r), Y = (y/16. - MID - .5)/(3.05+r), a = Math.atan2( Y, X );
			return hyp( X, Y ) < 1 + .05*Math.sin( a*5+1 ) + .04*Math.sin( a*9 );
		}

		private static final int[] PIT = { 0x6D6059, 0x4C423F, 0x37303A, 0x221E28, 0x14111A };

		private void shaft(){
			for (int y = (MID-4)*16; y < (MID+5)*16; y++) for (int x = (MID-6)*16; x < (MID+7)*16; x++){
				if (!hole( x, y, 0 )){
					if (L.K[y >> 4][x >> 4] == SHAFT) put( x, y, ground( CAVE, x, y ) );
					if (hole( x, y, .13 ) && hash( x, y, 14 ) < .8) dark( x, y, .8 );
					continue;
				}
				int u = 0, s = 0;
				while (u < 40 && hole( x, y-u, 0 )) u++;
				while (s < 14 && hole( x-s, y, 0 ) && hole( x+s, y, 0 )) s++;
				double f = Math.min( u/34., (s+3)/8. );
				if (f >= 1){
					put( x, y, 0x0A0910 );
					continue;
				}
				chunk( x, y, 9, 7, 20 );
				put( x, y, PIT[u <= 2 ? 0 : Math.min( 4, (int) Math.floor( f*4.2 + (edge < .08 ? 1 : 0) + (lump < .4 ? .5 : 0) ) )] );
			}
		}

		//--- walls

		private static final int[] ROCKT = { 0x57494A, 0x4A3E41, 0x3F3539, 0x332B31 }, ROCKF = { 0xA08E80, 0x857469, 0x6C5E57, 0x54494A, 0x3A3137 };
		private static final int[][] RIM = { {0xA08E80, 0x7B6B62}, {0xA07A4C, 0x6A4C30}, {0x93A298, 0x5E6B65} };

		int faceRock( int x, int y, int fy ){
			chunk( x, y, 8, 6, 30 );
			double l = -inX*.7 - inY*1.1 + (lump-.5)*.9;
			int i = edge < .07 ? 4 : l > .42 ? 0 : l > .05 ? 1 : l > -.4 ? 2 : 3;
			if (fy > 12) i = Math.min( 4, i+1 );
			if (fy < 2) i = Math.max( 0, i-1 );
			int c = ROCKF[i], cx = x >> 4, cy = y >> 4;
			//a vein of ore in some of them
			if (hash( cx >> 1, cy, 34 ) < .10){
				double v = Math.abs( fy - 7 - Math.sin( x*.21 + cx*2 )*3 - (sm( x, y, 4, 35 )-.5)*4 );
				if (v < 1.5 && edge > .07 && hash( x, y, 36 ) < .8) return v < .7 ? (hash( x, y, 37 ) < .25 ? 0xE0B483 : 0xB07A54) : 0x7F5745;
			}
			//marks of a pick
			if (hash( cx, cy, 38 ) < .3 && edge > .09){
				int px = x & 15, d = px + fy, n = (int) (hash( cx, cy, 39 )*6);
				if ((d == 12+n || d == 15+n) && fy > 4 && fy < 9) return d == 12+n ? ROCKF[0] : ROCKF[3];
			}
			//wet and green over a puddle
			double wet = wetAt( x, (cy+1)*16 + 7 );
			if (wet > .3){
				int moss = (int) (sm( x, cy*16, 3, 44 )*8*Math.min( 1, wet )) + 1;
				if (15-fy < moss) return hash( x, y, 45 ) < .35 ? 0x6E7F52 : i > 2 ? 0x3F4A38 : 0x566844;
				c = times( c, .86 );
			}
			return c;
		}

		private static int faceWood( int x, int y, int fy ){
			if (fy < 3) return fy == 0 ? 0xB8956A : fy == 1 ? 0x95744E : 0x46352B;
			//a post every so often, boards between them, a sill at the foot
			int p = Math.floorMod( x, 40 );
			if (p < 5) return p == 0 || p == 4 ? 0x33272A : p == 1 ? 0xB8956A : p == 2 ? 0x8F6F4B : 0x6C5139;
			if (fy > 13) return fy == 14 ? 0x7A5F44 : 0x3C2E28;
			int j = x & 7, n = x >> 3;
			if (j == 0) return 0x46352B;
			double m = .86 + hash( n, y >> 4, 31 )*.22;
			if (fy == 3 || fy == 4) m *= .8;
			if (j == 1) m *= 1.16;
			if ((fy == 6 || fy == 12) && j == 4) return 0x33272A;
			if (hash( x, y >> 2, 32 ) < .14) m *= .86;
			return times( 0x7D6146, m );
		}

		private static int faceStone( int x, int y, int fy ){
			if (fy < 3) return fy == 0 ? 0xB9C6BC : fy == 1 ? 0x93A298 : 0x4B5551;
			int r = fy >> 2, a = (x + (r & 1)*5) % 10;
			return (fy & 3) == 3 || a == 0 ? 0x46504C : (fy & 3) == 0 ? 0x8C9A91 : hash( x, y, 33 ) < .1 ? 0x626F69 : 0x73817A;
		}

		int topRock( int x, int y ){
			chunk( x, y, 11, 9, 40 );
			double l = -inX*.6 - inY*.8 + (lump-.5)*.6;
			return edge < .06 ? ROCKT[3] : l > .3 ? ROCKT[0] : l > -.15 ? ROCKT[1] : ROCKT[2];
		}

		void walls(){
			for (int y = 0; y < PX; y++) for (int x = 0; x < PX; x++){
				int cx = x >> 4, cy = y >> 4, fx = x & 15, fy = y & 15, c;
				if (depth[cy][cx] == 0 || depth[cy][cx] >= 3) continue;
				int look = L.ST[cy][cx];
				boolean west = L.open( cx-1, cy ), east = L.open( cx+1, cy );
				if (L.open( cx, cy+1 )){
					c = (west && fx < 1) || (east && fx > 14) ? 0x332B31
							: look == L_WOOD ? faceWood( x, y, fy ) : look == L_STONE ? faceStone( x, y, fy ) : faceRock( x, y, fy );
				} else {
					int dw = west ? fx : 99, de = east ? 15-fx : 99, m = Math.min( dw, de );
					if (m < (look != 0 ? 3 : 2 + (int) Math.floor( hash( x >> 2, y >> 1, 43 )*3 ))) c = RIM[look][m == 0 && de == 0 ? 1 : 0];
					else c = look == L_WOOD ? ((x & 15) == 0 ? 0x2E2425 : (y & 3) == 3 ? 0x352A28 : hash( x >> 2, y, 41 ) < .12 ? 0x4B3A30 : (y >> 2 & 1) == 0 ? 0x43342D : 0x3F312B)
							: look == L_STONE ? (hash( x >> 2, y >> 2, 42 ) < .3 ? 0x4E5854 : 0x434C49) : topRock( x, y );
				}
				put( x, y, c );
			}
			//shade at the foot of walls, deeper in corners
			for (int y = 16; y < PX; y++) for (int x = 16; x < PX-16; x++){
				int cx = x >> 4, cy = y >> 4, fx = x & 15, fy = y & 15;
				if (!L.open( cx, cy ) || L.K[cy][cx] == SHAFT) continue;
				double s = 0, e = L.ST[cy][cx] == 0 ? (sm( x, y, 4, 47 )-.5)*3 : 0;
				if (!L.open( cx, cy-1 )) s += .62*Math.max( 0, 1 - (fy+e)/9 );
				else if (!L.open( cx-1, cy-1 )) s += .30*Math.max( 0, 1 - hyp( fx, fy )/9 );
				if (!L.open( cx-1, cy )) s += .42*Math.max( 0, 1 - (fx+e)/6 );
				if (!L.open( cx+1, cy )) s += .26*Math.max( 0, 1 - (15-fx+e)/5 );
				if (s > .05) dark( x, y, 1 - Math.round( Math.min( .68, s )*7 )/7. );
			}
		}

		//--- rails

		private boolean rail( int x, int y ){
			return x >= 0 && y >= 0 && x < N && y < N && L.RAIL[y][x];
		}

		private void tie( int x, int y, int w, int h ){
			fill( x, y, w, h, rgb( 0x4E3A2A ) );
			fill( x, y, w == 3 ? 1 : w, w == 3 ? h : 1, rgb( 0x7A5F44 ) );
		}

		private void rails(){
			for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
				if (!rail( x, y ) || L.K[y][x] == SHAFT) continue;
				boolean e = rail( x+1, y ), w = rail( x-1, y ), s = rail( x, y+1 ), n = rail( x, y-1 ), hh = e || w, vv = s || n;
				int X = x*16, Y = y*16;
				//here and there a piece is gone, but not where the empty cart runs
				if (hash( x, y, 50 ) < .05 && !onPath( y*N + x )){
					torn( X, Y, e, w, s, n, x, y );
					continue;
				}
				if (hh && vv && !(e && w) && !(s && n)){
					bend( X, Y, e, s, true );
					continue;
				}
				if (hh){
					for (int i = 1; i < 16; i += 5) if (hash( x*3+i, y, 51 ) > .1) tie( X+i, Y+2, 3, 13 );
					if (!vv || (e && w)) for (int[] l : LINES) fill( X, Y+l[0], 16, 1, rgb( l[1] ) );
				}
				if (vv && (!hh || (s && n))){
					for (int i = 1; i < 16; i += 5) if (hash( x, y*3+i, 52 ) > .1) tie( X+2, Y+i, 13, 3 );
					for (int[] l : LINES) fill( X+l[0], Y, 1, 16, rgb( l[1] ) );
				}
			}
			//the switch: where the cart leaves the ring
			for (int i = 1; i < L.cartDoor; i++){
				int c = L.cartPath[i], a = L.cartPath[i-1] - c, b = L.cartPath[i+1] - c, x = c % N, y = c / N, n = 0;
				for (int[] d : N4) if (rail( x+d[0], y+d[1] )) n++;
				if (a != -b && n > 2) bend( x*16, y*16, a == 1 || b == 1, a == N || b == N, false );
			}
		}

		//a torn up piece: some ties are left, and the bent ends of the rails
		private void torn( int X, int Y, boolean e, boolean w, boolean s, boolean n, int x, int y ){
			boolean across = e || w;
			for (int i = 1; i < 16; i += 5){
				double h = hash( x*3+i, y*5, 53 );
				int o = (int) (hash( x, y*3+i, 54 )*5) - 2;
				if (h < .35) continue;
				if (across) tie( X+i, Y+2+Math.max( 0, o ), 3, h < .6 ? 7 : 13-Math.abs( o ) );
				else        tie( X+2+Math.max( 0, o ), Y+i, h < .6 ? 7 : 13-Math.abs( o ), 3 );
			}
			for (int[] l : LINES) for (int i = 0; i < 5; i++){
				int b = i > 2 ? 1 : 0;
				if (across && w) fill( X+i, Y+l[0]-b, 1, 1, rgb( l[1] ) );
				if (across && e) fill( X+15-i, Y+l[0]+b, 1, 1, rgb( l[1] ) );
				if (!across && n) fill( X+l[0]+b, Y+i, 1, 1, rgb( l[1] ) );
				if (!across && s) fill( X+l[0]-b, Y+15-i, 1, 1, rgb( l[1] ) );
			}
		}

		private static final int[][] LINES = { {4, 0xA7AFBC}, {5, 0x3C414C}, {11, 0x868E9C}, {12, 0x3C414C} };
		private static final double[][] ARCS = { {4.5, 0x868E9C}, {5.5, 0x3C414C}, {11.5, 0xA7AFBC}, {12.5, 0x3C414C} };

		private void bend( int X, int Y, boolean e, boolean s, boolean ties ){
			int cx = e ? 16 : 0, cy = s ? 16 : 0, ux = e ? -1 : 1, uy = s ? -1 : 1;
			if (ties) for (double a = .18; a < 1.5; a += .42) for (double q = 2; q < 15; q += .5){
				int px = (int) Math.round( cx + ux*q*Math.cos( a ) ), py = (int) Math.round( cy + uy*q*Math.sin( a ) );
				if (px >= 0 && py >= 0 && px < 16 && py < 16) fill( X+px, Y+py, 2, 1, rgb( 0x5E4834 ) );
			}
			for (double[] r : ARCS) for (double a = 0; a <= 1.58; a += .03){
				int px = (int) Math.round( cx + ux*r[0]*Math.cos( a ) - (e ? 1 : 0) ), py = (int) Math.round( cy + uy*r[0]*Math.sin( a ) - (s ? 1 : 0) );
				if (px >= 0 && py >= 0 && px < 16 && py < 16) fill( X+px, Y+py, 1, 1, rgb( (int) r[1] ) );
			}
		}

		private boolean onPath( int cell ){
			for (int c : L.cartPath) if (c == cell) return true;
			return false;
		}

		//--- things, from back to front

		private void things(){
			ArrayList<int[]> all = new ArrayList<>( L.things );
			//the railing round the shaft: {-1, x, y, depth, x2, y2} a rail, {-2, ...} a post
			int n = L.bottom ? 0 : 26;
			//posts and rails that are gone: one post in the east and west, one rail in the south and north
			boolean[] noPost = new boolean[26], noRail = new boolean[26];
			if (L.gap % 2 == 0){
				noPost[L.gap == 0 ? 0 : 13] = noRail[L.gap == 0 ? 0 : 13] = noRail[L.gap == 0 ? 25 : 12] = true;
			} else if (L.gap > 0) noRail[L.gap == 1 ? 6 : 19] = true;
			int[][] P = new int[n][];
			for (int i = 0; i < n; i++){
				double a = i*2*Math.PI/n;
				P[i] = new int[]{ (int) Math.round( MID*16+8 + (4.45*16+8)*Math.cos( a ) ), (int) Math.round( MID*16+8 + (3.05*16+9)*Math.sin( a ) ) };
			}
			for (int i = 0; i < n; i++){
				int[] p = P[i], q = P[(i+1) % n];
				if (!noRail[i]) all.add( new int[]{ -1, p[0], p[1], Math.min( p[1], q[1] ), q[0], q[1] } );
				//broken ends
				else for (int e = 0; e < 2; e++){
					if (noPost[e == 0 ? i : (i+1) % n]) continue;
					int[] a = e == 0 ? p : q, b = e == 0 ? q : p;
					all.add( new int[]{ -3, a[0], a[1], a[1], b[0], b[1] } );
				}
			}
			for (int i = 0; i < n; i++) if (!noPost[i]) all.add( new int[]{ -2, P[i][0], P[i][1], P[i][1]+1 } );
			all.sort( (a, b) -> a[3] - b[3] );

			for (int[] t : all){
				if (t[0] >= 0){
					sprite( Thing.values()[t[0]], t[1], t[2], t[4] );
				} else if (t[0] == -1 || t[0] == -3){
					int len = Math.max( Math.abs( t[4]-t[1] ), Math.abs( t[5]-t[2] ) ), end = t[0] == -3 ? 5 : len;
					for (int[] r : new int[][]{ {-9, 0xA07A4C}, {-8, 0x553C26}, {-5, 0x7A5936}, {-4, 0x38271A} }) for (int i = 0; i <= end - (end < len && r[0] < -6 ? 2 : 0); i++){
						//the broken ones hang down
						int y = Math.round( t[2] + (t[5]-t[2])*i/(float) len ) + (end < len ? i/2 : 0);
						thing( Math.round( t[1] + (t[4]-t[1])*i/(float) len ), y + r[0], 1, 1, rgb( r[1] ), y >> 4 << 4 );
					}
				} else {
					int hides = t[2] >> 4 << 4;
					thing( t[1]-2, t[2]-12, 4, 13, OUT, hides );
					thing( t[1]-1, t[2]-11, 2, 11, rgb( 0x7A5936 ), hides );
					thing( t[1]-1, t[2]-11, 1, 11, rgb( 0xC49A66 ), hides );
				}
			}
			if (L.gap >= 0) broken( P );
			//thresholds of doors seen from the front
			for (int y = 1; y < N; y++) for (int x = 0; x < N; x++){
				if ((L.K[y][x] != DOOR && L.K[y][x] != LOCK) || !L.open( x, y-1 )) continue;
				fill( x*16, y*16+11, 16, 2, rgb( L.ST[y][x] == L_STONE ? 0x5E6B65 : 0x5E4834 ) );
				fill( x*16, y*16+13, 16, 1, a( 0x140E14, .35 ) );
			}
		}

		//what is left of the railing where it is broken: a plank on the ground, splinters, the ground worn away
		private void broken( int[][] P ){
			int dx = L.gap % 2 == 0 ? 1-L.gap : 0, dy = L.gap % 2 == 0 ? 0 : 2-L.gap;
			int bx = MID*16+8 + dx*94, by = MID*16+8 + dy*74;
			for (int i = -7; i <= 7; i++){
				int x = bx + (dx != 0 ? i/3 : i), y = by + (dx != 0 ? i : i/3 );
				fill( x, y, 2, 2, rgb( 0x553C26 ) );
				fill( x, y, 1, 1, rgb( i % 4 == 0 ? 0xC49A66 : 0xA07A4C ) );
				dark( x+2, y+2, .7 );
			}
			for (int i = 0; i < 9; i++){
				int x = bx - dx*8 + (int) (hash( i, 1, 72 )*18) - 9, y = by - dy*6 + (int) (hash( i, 2, 72 )*14) - 7;
				fill( x, y, 2, 1, rgb( 0xA07A4C ) );
				dark( x, y+1, .6 );
			}
		}

		int[] sheetOf( Thing t ){
			return sheet;
		}

		private void sprite( Thing t, int x, int y, int hides ){
			//what stands on the ground throws a shadow, a little to the right
			if (t.blocks && t.w <= 27) for (int j = -3; j < 5; j++) for (int i = -1; i < t.w+5; i++){
				int X = x+i, Y = y+t.h-2+j;
				double dx = (i - t.w/2. - 1)/(t.w/2. + 2), dy = j/4.5;
				if (dx*dx + dy*dy < 1 && X >= 0 && Y >= 0 && X < PX && Y < PX && L.open( X >> 4, Y >> 4 )) dark( X, Y, dx*dx + dy*dy < .6 ? .6 : .8 );
			}
			int[] from = sheetOf( t );
			for (int j = 0; j < t.h; j++) for (int i = 0; i < t.w; i++){
				int c = from[(t.sy+j)*SHEET + t.sx+i];
				if (c >>> 24 != 0) thing( x+i, y+j, 1, 1, c, hides );
			}
		}

		//--- where the sluice room's water leaves: an open rusty grating against the far wall, moss, and brick ribs over it

		private void sewerWall(){
			if (!L.hasSluice()) return;
			int d = L.drain[0], x0 = L.drain[1], y = L.drain[2], len = L.drain[3], yt = (y-1)*16;
			for (int k = 0; k < len; k++) for (int i = 0; i < 16; i++){
				int x = (x0 + d*k)*16 + i, h = (int) Math.floor( sm( x, y, 5, 122 )*6 ) - 1;
				for (int j = 0; j < h; j++) fill( x, yt-1-j, 1, 1, rgb( hash( x, j, 123 ) < .4 ? 0x6E8A4E : 0x4E6A3C ) );
			}
			int gx = x0*16 + d*16 + (d < 0 ? -2 : 2);
			fill( gx-1, yt-15, 16, 18, OUT );
			for (int i = 0; i < 14; i++) for (int j = 0; j < 16; j++){
				boolean bar = (i & 3) < 2, hinge = j == 2 || j == 3 || j == 12 || j == 13;
				fill( gx+i, yt-14+j, 1, 1, rgb( hinge ? (j % 10 == 2 ? 0xA07C62 : 0x6B4C3C) : !bar ? 0x333C3A : (i & 3) == 0 ? 0xA07C62 : 0x6B4C3C ) );
			}
		}

		private void sewerRibs(){
			if (!L.hasSluice()) return;
			int x = L.drain[1]*16, d = L.drain[0];
			rib( x + (d < 0 ? 7 : 1), L.drain[2] );
			if (L.drain[3] > 3) rib( x + (d < 0 ? -33 : 41), L.drain[2] );
		}

		private void rib( int X, int cy ){
			int yt = (cy-1)*16, yb = (cy+2)*16, w = 8;
			up( X-2, yt, w+6, yb-yt, a( 0x0C141A, .35 ) );
			for (int j = yt-16; j < yb+2; j++) for (int i = 0; i < w; i++){
				int r = j-yt+16;
				up( X+i, j, 1, 1, rgb( (r + (i > 3 ? 5 : 0)) % 11 == 10 || (i == 3 && Math.floorMod( j, 11 ) > 1) ? 0x56625D
						: i == 0 ? 0x93A298 : i == w-1 ? 0x3A4341 : hash( X+i, j, 121 ) < .12 ? 0x5E6B65 : 0x6C7A73 ) );
			}
			up( X-1, yt-16, 1, yb-yt+18, OUT );
			up( X+w, yt-16, 1, yb-yt+18, OUT );
		}

		//--- supports. Up-down ways: a post at each side and a beam across. Others: a post at the back wall, the beam over the way

		private static final int[][] CRACK_V = { {0,-8}, {0,-7}, {1,-6}, {0,-5}, {-1,-4}, {0,-3}, {1,-3}, {0,-2}, {-1,-6}, {2,-5} },
				BITS_V = { {-5,3}, {2,6}, {5,1}, {-1,10} },
				CRACK_H = { {1,-2}, {2,-1}, {4,0}, {3,1}, {5,1}, {4,2}, {6,3} }, BITS_H = { {-4,3}, {8,5}, {-5,8}, {9,-1} };

		private void beams( boolean weak ){
			for (int[] b : L.beams){
				if ((b[4] == 1) != weak) continue;
				if (b[0] == 1) beamV( b[1], b[2], b[3], weak );
				else           beamH( b[3], b[1], b[2], weak );
			}
		}

		private void beamV( int x0, int x1, int y, boolean weak ){
			int a = x0*16-3, b = (x1+1)*16+3, yy = y*16, n = b-a;
			if (!weak) for (int i = x0*16; i < (x1+1)*16; i++) for (int j = 0; j < 8; j++) if (L.open( i >> 4, yy+j >> 4 )) dark( i, yy+j, j < 2 || j > 5 ? .86 : .72 );
			for (int x : new int[]{ a, b-6 }){
				up( x, yy-7, 6, 22, OUT );
				up( x+1, yy-6, 4, 20, rgb( 0x7A5936 ) );
				up( x+1, yy-6, 1, 20, rgb( 0xC49A66 ) );
				up( x+4, yy-6, 1, 20, rgb( 0x553C26 ) );
			}
			for (int i = -1; i < n+1; i++) up( a+i, yy-13 + sag( i, n, weak ), 1, 8, OUT );
			for (int i = 0; i < n; i++){
				int s = sag( i, n, weak );
				up( a+i, yy-12+s, 1, 1, rgb( 0xD8B27C ) );
				up( a+i, yy-11+s, 1, 3, rgb( 0xA07A4C ) );
				up( a+i, yy-8+s, 1, 2, rgb( 0x6A4C30 ) );
				if (hash( a+i >> 2, y, 55 ) < .22) up( a+i, yy-10+s, 1, 1, rgb( 0x7F5D39 ) );
				//iron bands over the posts
				int o = Math.min( i, n-1-i );
				if (o == 6 || o == 7){
					up( a+i, yy-12+s, 1, 6, rgb( o == 6 ? 0x868E9C : 0x3C414C ) );
					up( a+i, yy-10+s, 1, 1, rgb( 0x2A2D36 ) );
				}
			}
			if (!weak) return;
			int m = a + (n >> 1);
			for (int[] p : CRACK_V) up( m+p[0], yy+p[1], 1, 1, OUT );
			up( m+3, yy-8, 2, 1, rgb( 0xF0D6A4 ) );
			up( m-4, yy-6, 2, 1, rgb( 0xF0D6A4 ) );
			for (int[] p : BITS_V) bit( m+p[0], yy+p[1] );
		}

		private static int sag( int i, int n, boolean weak ){
			return weak ? (int) Math.round( 5*(1 - Math.abs( i/(double) n - .5 )*2) ) : 0;
		}

		//a splinter fallen on the ground
		private void bit( int x, int y ){
			fill( x, y, 2, 1, rgb( 0xB5A698 ) );
			fill( x, y+1, 2, 1, rgb( 0x5B504A ) );
		}

		private void beamH( int x, int y0, int y1, boolean weak ){
			int X = x*16+5, a = y0*16-13, b = (y1+1)*16+1;
			if (!weak) for (int j = y0*16; j < (y1+1)*16; j++) for (int i = 7; i < 14; i++) dark( X+i, j, i > 11 ? .86 : .72 );
			up( X-2, a, 10, 15, OUT );
			up( X-1, a+1, 8, 14, rgb( 0x7A5936 ) );
			up( X-1, a+1, 1, 14, rgb( 0xC49A66 ) );
			up( X+6, a+1, 1, 14, rgb( 0x553C26 ) );
			for (int y = a; y < b; y++){
				int s = weak ? (int) Math.round( 2*Math.sin( (y-a)/(double) (b-a)*Math.PI ) ) : 0;
				up( X+s, y, 6, 1, OUT );
				up( X+1+s, y, 1, 1, rgb( 0xD8B27C ) );
				up( X+2+s, y, 2, 1, rgb( 0xA07A4C ) );
				up( X+4+s, y, 1, 1, rgb( 0x6A4C30 ) );
				if (hash( x, y >> 2, 56 ) < .22) up( X+3+s, y, 1, 1, rgb( 0x7F5D39 ) );
				if (y == a+13 || y == a+14 || y == b-9 || y == b-8) up( X+1+s, y, 4, 1, rgb( y == a+13 || y == b-9 ? 0x868E9C : 0x3C414C ) );
			}
			if (!weak) return;
			int m = (a+b) >> 1;
			for (int[] p : CRACK_H) up( X+p[0], m+p[1], 1, 1, OUT );
			up( X+7, m-2, 1, 2, rgb( 0xF0D6A4 ) );
			up( X, m+2, 1, 2, rgb( 0xF0D6A4 ) );
			for (int[] p : BITS_H) bit( X+p[0], m+p[1] );
		}

		//the top of a wall in front hides the feet of who stands right behind it
		private void rims(){
			for (int y = 0; y < N-1; y++) for (int x = 0; x < N; x++){
				if (!L.open( x, y ) || L.open( x, y+1 ) || L.K[y][x] == SHAFT) continue;
				int look = L.ST[y+1][x];
				for (int X = x*16; X < x*16+16; X++){
					int h = look != 0 ? 5 : 3 + (int) Math.floor( sm( X, y, 4, 80 )*4 );
					for (int j = 1; j <= h; j++) up( X, (y+1)*16-j, 1, 1, j == h ? OUT : rgb( RIM[look][j == h-1 ? 0 : 1] ) );
				}
			}
		}

		private void deep(){
			for (int p = 0; p < PX*PX; p++){
				int d = depth[p / PX >> 4][p % PX >> 4];
				if (d >= 3){
					lower[p] = 0xFF131017;
					upper[p] = cracked[p] = 0;
				} else if (d == 2) shade( p, 0x131017, .62 );
			}
		}

		void shade( int p, int c, double a ){
			lower[p] = over( a( c, a ), lower[p] );
			shadeUp( upper, p, c, a );
			shadeUp( cracked, p, c, a );
		}

		private static void shadeUp( int[] of, int p, int c, double a ){
			int al = of[p] >>> 24;
			if (al != 0) of[p] = over( a( c, a ), of[p] | 0xFF000000 ) & 0xFFFFFF | al << 24;
		}

		//--- light: spreads from lamps along open cells

		private void light(){
			for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
				if (L.K[y][x] != ROCK) lum[y][x] = L.K[y][x] == WATER && L.R[y][x] < 0 ? .2 : .60;
			}
			double[] dist = new double[N*N];
			int[] q = new int[N*N*8];
			for (int[] l : L.lights){
				double r = l[2]/10.;
				int sx = Math.min( N-1, l[0]/10 ), sy = Math.max( 0, Math.min( N-1, l[1]/10 ) ), n = 1;
				Arrays.fill( dist, 1e9 );
				dist[sy*N + sx] = 0;
				q[0] = sy*N + sx;
				for (int i = 0; i < n; i++){
					int x = q[i] % N, y = q[i] / N;
					double d0 = dist[q[i]];
					if (d0 > r) continue;
					for (int[] d : N8){
						int X = x+d[0], Y = y+d[1];
						if (!L.open( X, Y ) || (d[0] != 0 && d[1] != 0 && !L.open( X, y ) && !L.open( x, Y ))) continue;
						double nd = d0 + (d[0] != 0 && d[1] != 0 ? 1.41 : 1);
						if (dist[Y*N + X] <= nd || n >= q.length) continue;
						dist[Y*N + X] = nd;
						q[n++] = Y*N + X;
					}
				}
				for (int c = 0; c < N*N; c++){
					if (dist[c] > 1e8) continue;
					int x = c % N, y = c / N;
					double e = Math.max( 0, 1 - dist[c]/r ) * 1.05;
					if (e > lum[y][x]) lum[y][x] = Math.min( 1, e );
					if (l[3] != 0) cool[y][x] = Math.max( cool[y][x], e );
				}
			}
			//walls take the light of what lies beside them
			double[][] open = new double[N][];
			for (int y = 0; y < N; y++) open[y] = lum[y].clone();
			for (int y = 0; y < N; y++) for (int x = 0; x < N; x++){
				if (!L.open( x, y )) for (int[] d : N8) if (L.open( x+d[0], y+d[1] )) lum[y][x] = Math.max( lum[y][x], open[y+d[1]][x+d[0]]*.95 );
			}
			for (int y = 0; y < PX; y++) for (int x = 0; x < PX; x++){
				if (depth[y >> 4][x >> 4] >= 3) continue;
				double l = Math.round( at( lum, x, y )*24 )/24., c = at( cool, x, y );
				double k = .40 + .74*Math.min( 1, l*1.06 ), w = Math.max( 0, l-.58 )*.62;
				double s = coolness( c ), n = 1-s;
				double r = k*.96 - s*.13*c + n*w*.55, g = k*.95 + w*(s*.35 + n*.25), b = k + s*(.10*c + w*.3) - n*w*.12;
				int p = y*PX + x;
				lower[p] = lit( lower[p], r, g, b, 1-k );
				if (upper[p] != 0) upper[p] = lit( upper[p], r, g, b, 1-k );
				if (cracked[p] != 0) cracked[p] = lit( cracked[p], r, g, b, 1-k );
			}
		}

		//how far crystal light colours the ground that gets this much of it: 0 to 1
		double coolness( double c ){
			return c > .3 ? 1 : 0;
		}

		//the air round a lamp
		private void glow(){
			for (int[] l : L.lights){
				double lx = l[0]*1.6, ly = l[1]*1.6, far = 26;
				//some lights only make a room brighter: there is nothing to see of them
				boolean burns = false;
				for (int[] t : L.things){
					Thing what = Thing.values()[t[0]];
					if (what != Thing.WALL_LAMP && what != Thing.LAMP && what != Thing.STOVE && what != Thing.CRYSTAL) continue;
					if (hyp( t[1] + what.w/2. - lx, t[2] + what.h/2. - ly ) < 20) burns = true;
				}
				if (!burns) continue;
				for (int y = (int) Math.max( 0, ly-far ); y < Math.min( PX, ly+far ); y++) for (int x = (int) Math.max( 0, lx-far ); x < Math.min( PX, lx+far ); x++){
					if (depth[y >> 4][x >> 4] > 1) continue;
					double e = 1 - hyp( x-lx, y-ly )/far;
					if (e > 0) shade( y*PX + x, l[3] != 0 ? 0xA6E3DC : 0xFFC878, Math.round( e*e*6 )/6.*.26 );
				}
			}
		}

		private static double at( double[][] A, double x, double y ){
			double X = x/16 - .5, Y = y/16 - .5;
			int x0 = (int) Math.floor( X ), y0 = (int) Math.floor( Y );
			double fx = X-x0, fy = Y-y0;
			int a = Math.max( 0, Math.min( N-1, x0 ) ), b = Math.max( 0, Math.min( N-1, x0+1 ) ), c = Math.max( 0, Math.min( N-1, y0 ) ), d = Math.max( 0, Math.min( N-1, y0+1 ) );
			return (A[c][a]*(1-fx) + A[c][b]*fx)*(1-fy) + (A[d][a]*(1-fx) + A[d][b]*fx)*fy;
		}

		private static int lit( int c, double r, double g, double b, double q ){
			return c & 0xFF000000 | clamp( (c >> 16 & 255)*r + 6*q ) << 16 | clamp( (c >> 8 & 255)*g + 5*q ) << 8 | clamp( (c & 255)*b + 20*q );
		}

		private static int clamp( double v ){
			return Math.max( 0, Math.min( 255, (int) Math.round( v ) ) );
		}

		double bright( double x, double y ){
			return .40 + .74*Math.min( 1, at( lum, x, y )*1.06 );
		}

		//the sewer runs off into the dark; a little light comes down the shaft
		void daylight(){
			if (L.hasSluice()){
				int d = L.drain[0], len = L.drain[3]*16;
				for (int j = (L.drain[2]-3)*16; j < (L.drain[2]+3)*16; j++) for (int i = 8; i < len; i++){
					int x = d < 0 ? L.drain[1]*16 + 15 - i : L.drain[1]*16 + i;
					double t = Math.floor( Math.min( 1, Math.max( 0, (i-14)/(len-26.) ) )*10 + (hash( x, j, 124 )-.5)*.5 )/10;
					if (t > 0 && j >= 0 && j < PX) shade( j*PX + x, 0x0A0A0F, t*.93 );
				}
			}
			for (int y = (MID-5)*16; y < (MID+6)*16; y++) for (int x = (MID-5)*16; x < (MID+6)*16; x++){
				double e = hyp( (x - MID*16 - 8)/74., (y - MID*16 + 6)/54. );
				if (e < 1) shade( y*PX + x, 0xBEDEE2, (L.bottom ? .34 : .17)*(1-e)*(1 - e*.3) );
			}
		}
	}
}
