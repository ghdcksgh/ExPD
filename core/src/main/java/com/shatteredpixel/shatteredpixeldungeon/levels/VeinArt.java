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
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.Thing;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.*;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineArt.PX;

class VeinArt extends MineArt.Painter {

	private final VeinLayout V;
	private final int[] veinSheet;

	VeinArt( VeinLayout L, int[] sheet, int[] veinSheet ){
		super( L, sheet );
		V = L;
		this.veinSheet = veinSheet;
	}

	@Override
	int[] sheetOf( Thing t ) {
		return t.vein ? veinSheet : sheet;
	}

	//2: the aether spring's water
	@Override
	int texel( int pool, int x, int y ) {
		return pool == 2 ? veinSheet[(64 + (y & 63))*MineArt.SHEET + 192 + (x & 63)] : super.texel( pool, x, y );
	}

	private static int blend( int a, int b, double t ){
		int c = 0;
		for (int s = 16; s >= 0; s -= 8) c |= (int) Math.round( (a >> s & 255) + ((b >> s & 255) - (a >> s & 255))*t ) << s;
		return c;
	}

	//--- crystal: teal most of the time, now and then blue or violet, the same all along one vein

	private static final int[][] TONES = { {0xE9FBF6, 0xA6E3DC, 0x62B5BC, 0x38788A, 0x25505F}, {0xE9FBF6, 0xA6E3DC, 0x62B5BC, 0x38788A, 0x25505F},
			{0xEAF6FB, 0xABD3E6, 0x6C9FC6, 0x436A96, 0x2C4366}, {0xF0EAF8, 0xC3B1E0, 0x9079BE, 0x5F4E8C, 0x3C3360} };

	private static int[] tone( double t ){
		return TONES[(int) ((t - Math.floor( t ))*4) % 4];
	}

	private static double hue( int x, int y ){
		return sm( x, y, 60, 74 )*1.3;
	}

	//how far from the middle of a vein in the ground
	private static double vein( int x, int y ){
		if (sm( x, y, 38, 73 ) < .5 || sm( x, y, 11, 76 ) < .4) return 1;
		return Math.abs( sm( x, y, 74, 70 ) + (sm( x, y, 9, 71 )-.5)*.035 + (sm( x, y, 4, 72 )-.5)*.014 - .5 );
	}

	//--- the ground

	private static final int[] FLOOR = { 0x8F8277, 0x857970, 0x7B6F67, 0x736861, 0x6A605A, 0x574E4B };

	private int rock( int x, int y ){
		double n = sm( x, y, 13, 1 )*.6 + sm( x, y, 5, 2 )*.4, h = hash( x, y, 3 );
		int i = n > .62 ? 0 : n > .36 ? 2 : 4;
		//broad slabs in the great hollow and here and there
		if (sm( x, y, 46, 6 ) + (V.K[y >> 4][x >> 4] == CORE ? .30 : 0) > .62){
			chunk( x, y, 30, 19, 3 );
			i = Math.max( 0, Math.min( 4, (n > .6 ? 1 : n > .38 ? 2 : 3) + (lump < .28 ? -1 : lump > .74 ? 1 : 0) ) );
			if (edge < .022 && sm( x, y, 9, 8 ) > .34) return blend( FLOOR[i], FLOOR[5], .62 );
		}
		return h < .016 ? FLOOR[5] : h > .985 ? FLOOR[0] : FLOOR[i];
	}


	//the villagers' old way: worn steps
	private static int steps( int x, int y ){
		int s = y & 7;
		return s == 0 ? 0xA89A8C : s < 5 ? (hash( x >> 2, y >> 3, 6 ) < .4 ? 0x82756B : 0x897B70) : s == 7 ? 0x3F373A : 0x685C56;
	}

	@Override
	void floor() {
		for (int y = 0; y < PX; y++) for (int x = 0; x < PX; x++){
			int k = V.K[y >> 4][x >> 4], c;
			if (k == ROCK) continue;
			if (k == WOOD || k == LOCK) c = boards( x, y );
			else if (k == OLD) c = steps( x, y );
			else {
				c = rock( x, y );
				double v = k == SPRING ? 1 : vein( x, y );
				if (v < .0042) c = blend( c, tone( hue( x, y ) )[2], .62 );
				else if (v < .0085) c = blend( c, 0x2F2A30, .3 );
			}
			put( x, y, c );
		}
		for (int k = 0; k < 420; k++){
			int x = (int) (hash( k, 1, 13 )*PX), y = (int) (hash( k, 2, 13 )*PX), t = V.K[y >> 4][x >> 4];
			if ((t != CAVE && t != CORE) || (x & 15) > 13 || (y & 15) > 13) continue;
			put( x, y, 0xB5A698 );
			put( x+1, y, 0x8F8177 );
			put( x, y+1, 0x5B504A );
			put( x+1, y+1, 0x4C423F );
		}
		shards();
	}

	//--- broken crystals, big and small, all over the floor of their room

	private static final String[][] SHARD = { {"1..", "112", ".23"}, {".1.", "112", "123", ".3."}, {"11..", ".123", "..33"}, {"..11", ".122", "133."},
			{".1..", "112.", "1223", ".333"}, {"1", "2"}, {"12", "33"}, {".11", "123"} };

	private boolean onField( int x, int y ){
		return V.kind( x >> 4, y >> 4 ) == SHARDS;
	}

	private void shards(){
		VeinLayout.Area o = V.byTag( VeinLayout.FIELD );
		java.util.ArrayList<int[]> got = new java.util.ArrayList<>();
		for (int t = 0; t < 2600; t++){
			int x = (int) ((o.cx - 8 + hash( t, 1, 80 )*17)*16), y = (int) ((o.cy - 7 + hash( t, 2, 80 )*15)*16);
			double big = hash( t, 3, 80 );
			String[] s = SHARD[big < .10 ? 4 : big < .24 ? 1 : big < .5 ? new int[]{0, 2, 3}[t % 3] : 5 + t % 3];
			int w = s[0].length(), h = s.length;
			if (!onField( x-1, y-1 ) || !onField( x+w, y+h+1 ) || !onField( x-1, y+h+1 ) || !onField( x+w, y-1 )) continue;
			double gap = w*.5 + 2 + sm( x, y, 22, 84 )*4.5;
			boolean ok = true;
			for (int[] g : got) if (Math.abs( g[0]-x ) < gap + g[2]*.5 && Math.abs( g[1]-y ) < gap + g[2]*.3) ok = false;
			if (!ok) continue;
			got.add( new int[]{x, y, w} );
			int[] P = tone( sm( x, y, 40, 82 )*1.6 + hash( t, 5, 82 )*.2 );
			for (int i = 0; i < w; i++) dark( x+i, y+h, .55 );
			for (int j = 0; j < h; j++) for (int i = 0; i < w; i++){
				char v = s[j].charAt( i );
				if (v != '.') put( x+i, y+j, P[v - '0' + (h < 3 ? 1 : 0)] );
			}
		}
	}

	//--- walls

	private static final int[] FACE = { 0x9C8C81, 0x82736A, 0x6A5D58, 0x52484A, 0x393138 }, TOP = { 0x544749, 0x473C40, 0x3D3438, 0x312A30 };

	@Override
	int faceRock( int x, int y, int fy ) {
		chunk( x, y, 8, 6, 30 );
		double l = -inX*.7 - inY*1.1 + (lump-.5)*.9;
		int i = edge < .07 ? 4 : l > .42 ? 0 : l > .05 ? 1 : l > -.4 ? 2 : 3;
		if (fy > 12) i = Math.min( 4, i+1 );
		if (fy < 2) i = Math.max( 0, i-1 );
		//flecks of crystal between the stones
		if (fy > 1 && lump > .45 && sm( x, y, 30, 31 ) > .63 && Math.abs( inX*.6 + inY ) < .17 + lump*.06 && Math.abs( inX ) < .42){
			return tone( hue( x, y ) )[inY < -.06 ? 1 : inX > .2 ? 3 : 2];
		}
		//wet and green over a puddle
		double wet = wetAt( x, ((y >> 4)+1)*16 + 7 );
		if (wet > .3 && V.kind( x >> 4, (y >> 4)+1 ) != SPRING){
			int moss = (int) (sm( x, y >> 4 << 4, 3, 44 )*8*Math.min( 1, wet )) + 1;
			if (15-fy < moss) return hash( x, y, 45 ) < .35 ? 0x6E7F52 : i > 2 ? 0x3F4A38 : 0x566844;
			return times( FACE[i], .86 );
		}
		return FACE[i];
	}

	@Override
	int topRock( int x, int y ) {
		chunk( x, y, 11, 9, 40 );
		double l = -inX*.6 - inY*.8 + (lump-.5)*.6;
		return edge < .06 ? TOP[3] : l > .3 ? TOP[0] : l > -.15 ? TOP[1] : TOP[2];
	}

	@Override
	void walls() {
		super.walls();
		//corners are not square: some rock has run down into them
		for (int cy = 1; cy < N-1; cy++) for (int cx = 1; cx < N-1; cx++){
			int k = V.K[cy][cx];
			if (k == ROCK || k == OLD || k == WOOD || k == LOCK) continue;
			for (int[] d : new int[][]{ {-1,-1}, {1,-1}, {-1,1}, {1,1} }){
				if (V.open( cx+d[0], cy ) || V.open( cx, cy+d[1] )) continue;
				int r = 5 + (int) (hash( cx, cy, 44 + d[0] + d[1]*3 )*4);
				for (int b = 0; b < r; b++) for (int a = 0; a < r; a++){
					double q = hyp( r-a, r-b ) - r + (sm( cx*16 + a*d[0] + 16, cy*16 + b*d[1] + 16, 3, 45 )-.5)*1.6;
					if (q < 0) continue;
					int X = cx*16 + (d[0] < 0 ? a : 15-a), Y = cy*16 + (d[1] < 0 ? b : 15-b);
					put( X, Y, d[1] < 0 ? (q < 1.2 ? FACE[4] : FACE[3]) : q < 1 ? FACE[1] : TOP[1] );
				}
			}
		}
	}

	//there are many crystals here: their light runs out softly
	@Override
	double coolness( double c ) {
		return Math.max( 0, Math.min( 1, (c-.18)/.5 ) );
	}

	//--- a little light comes down the shaft onto the fallen cart, and down the old way

	@Override
	void daylight() {
		VeinLayout.Area o = V.byTag( VeinLayout.CART );
		shine( o.cx*16 + 8, o.cy*16, 64, 48, .30 );
		shine( (V.old % N + 1)*16, (V.old / N - 2)*16, 26, 30, .30 );
	}

	private void shine( int cx, int cy, int rx, int ry, double most ){
		for (int y = Math.max( 0, cy-ry ); y < Math.min( PX, cy+ry ); y++) for (int x = Math.max( 0, cx-rx ); x < Math.min( PX, cx+rx ); x++){
			double e = hyp( (x-cx)/(double) rx, (y-cy)/(double) ry );
			if (e < 1) shade( y*PX + x, 0xBEDEE2, most*(1-e)*(1 - e*.3) );
		}
	}
}
