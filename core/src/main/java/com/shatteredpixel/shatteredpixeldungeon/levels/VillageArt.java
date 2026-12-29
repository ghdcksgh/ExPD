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
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonWallsTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;

//Extract Pixel Dungeon: the art of raid floor 1, the old village (made in art/village, village_art.js and export.html).
// - tiles_village.png: the village's own tile sheet, laid out like SPD's so the usual tile picking works.
//   Its walls are the hedges between the houses; tiles 248 and 249 are the shadow deep inside them.
// - village_house.png: the same layout with plaster-and-timber house walls, windows and doors. The level
//   draws every house cell from this sheet instead (Level.tileVisual, HouseTiles).
// - village_deco.png: lamps, barrels, beds, trees and the rest, drawn over the floor (Decor).
// - roofs are painted here for each house at its size, and fade when the hero is inside (Roof).
public class VillageArt {

	public static final String TILES = "environment/tiles_village.png";
	public static final String WATER = "environment/water_village.png";
	public static final String SHORE = "environment/custom_tiles/village_shore.png";
	public static final String HOUSE = "environment/custom_tiles/village_house.png";
	public static final String DECO  = "environment/custom_tiles/village_deco.png";

	public static final int SHADOW_SOLID = 248, SHADOW_DITHER = 249;
	//short grass left where tall grass was trampled (two looks)
	public static final int SHORT_GRASS = 250, SHORT_GRASS_ALT = 251;

	private static final int SIZE = 16;

	//--- decorations: where each one is on village_deco.png, whether it is in the way, whether it hides what is behind
	public static class Deco {
		public final String id;
		public final int x, y, w, h;
		public final boolean blocks, blocksSight;
		Deco( String id, int x, int y, int w, int h, boolean blocks, boolean blocksSight ){
			this.id = id; this.x = x; this.y = y; this.w = w; this.h = h;
			this.blocks = blocks; this.blocksSight = blocksSight;
		}
	}

	public static final Deco[] DECOS = {
			new Deco( "tree",      0,   0, 32, 32, true,  true  ),
			new Deco( "well",      32,  0, 32, 32, true,  false ),
			new Deco( "stall",     64,  0, 32, 32, true,  false ),
			new Deco( "lamp",      96,  0, 16, 32, true,  false ),
			new Deco( "lamp_off",  112, 0, 16, 32, true,  false ),
			new Deco( "bed_red",   128, 0, 16, 32, true,  false ),
			new Deco( "bed_blue",  144, 0, 16, 32, true,  false ),
			new Deco( "bed_green", 160, 0, 16, 32, true,  false ),
			new Deco( "cart",      176, 0, 32, 16, true,  false ),
			new Deco( "barrel",    208, 0, 16, 16, true,  false ),
			new Deco( "crate",     224, 0, 16, 16, true,  false ),
			new Deco( "bush",      240, 0, 16, 16, true,  false ),
			new Deco( "flowers",   0,   32, 16, 16, false, false ),
			new Deco( "tallgrass", 16,  32, 16, 16, false, false ),
			new Deco( "fence",     32,  32, 16, 16, true,  false ),
			new Deco( "sign",      48,  32, 16, 16, true,  false ),
			new Deco( "bench",     64,  32, 16, 16, true,  false ),
			new Deco( "cupboard",  80,  32, 16, 16, true,  false ),
			new Deco( "table",     96,  32, 16, 16, true,  false ),
			new Deco( "stove",     112, 32, 16, 16, true,  false ),
			new Deco( "jars",      128, 32, 16, 16, true,  false ),
			new Deco( "sacks",     144, 32, 16, 16, true,  false ),
			new Deco( "workbench", 160, 32, 16, 16, true,  false ),
			new Deco( "firewood",  176, 32, 16, 16, true,  false ),
			new Deco( "skep",      192, 32, 16, 16, true,  false ),
			new Deco( "altar",     208, 32, 16, 16, true,  false ),
			new Deco( "rubble",    224, 32, 16, 16, true,  false ),
			new Deco( "tomb",      240, 32, 14, 15, true,  false ),
			new Deco( "grave",     0,   48, 14, 15, true,  false ),
			new Deco( "bones",     14,  48, 14, 11, false, false ),
			new Deco( "odd_clock",  32,  48, 16, 32, true,  false ),
			new Deco( "odd_tea",    48,  48, 16, 16, true,  false ),
			new Deco( "odd_vase",   64,  48, 16, 16, true,  false ),
	};

	public static int decoIndex( String id ){
		for (int i = 0; i < DECOS.length; i++) if (DECOS[i].id.equals( id )) return i;
		throw new IllegalArgumentException( "no village decoration " + id );
	}

	//decorations are anchored at the bottom middle of their footprint. The part over the footprint is drawn
	// with the floor (under characters); anything taller is drawn with the wall tops, over characters standing
	// behind it, like SPD's raised walls. decos: {deco index, x, y, footprint w, footprint h} per decoration.
	public static void addLower( Group g, int[] decos ){
		//flat things first (flowers, grass, bones), then the rest from the top of the map down
		for (int pass = 0; pass < 2; pass++){
			for (int[] o : sorted( decos )){
				Deco d = DECOS[o[0]];
				if ((pass == 0) == d.blocks) continue;
				int bottom = (o[2] + o[4]) * SIZE;
				int top = Math.max( 0, d.h - o[4]*SIZE );
				Image img = new Image( DECO, d.x, d.y + top, d.w, d.h - top );
				img.x = o[1]*SIZE + ((o[3]*SIZE - d.w) >> 1);
				img.y = bottom - (d.h - top);
				g.add( img );
			}
		}
	}

	public static void addUpper( Group g, int[] decos ){
		for (int[] o : sorted( decos )){
			Deco d = DECOS[o[0]];
			int top = d.h - o[4]*SIZE;
			if (top <= 0) continue;
			Image img = new Image( DECO, d.x, d.y, d.w, top );
			img.x = o[1]*SIZE + ((o[3]*SIZE - d.w) >> 1);
			img.y = o[2]*SIZE - top;
			g.add( img );
		}
		//lit lamps: two soft rings of light around the lantern
		int lamp = decoIndex( "lamp" );
		for (int[] o : sorted( decos )){
			if (o[0] != lamp) continue;
			Image glow = new Image( TextureCache.get( glow() ) );
			glow.x = o[1]*SIZE + 8 - 12;
			glow.y = (o[2]-1)*SIZE + 8 - 12;
			g.add( glow );
		}
	}

	private static ArrayList<int[]> sorted( int[] decos ){
		ArrayList<int[]> list = new ArrayList<>();
		for (int i = 0; i + 4 < decos.length; i += 5){
			list.add( new int[]{decos[i], decos[i+1], decos[i+2], decos[i+3], decos[i+4]} );
		}
		list.sort( (a, b) -> (a[2]+a[4]) - (b[2]+b[4]) );
		return list;
	}

	private static Pixmap glow;
	private static Pixmap glow(){
		//TextureCache.clear() disposes the pixmaps it holds: paint again when it is no longer there
		if (glow == null || !TextureCache.contains( glow )){
			glow = new Pixmap( 25, 25, Pixmap.Format.RGBA8888 );
			glow.setBlending( Pixmap.Blending.None );
			for (int j = -12; j <= 12; j++) for (int i = -12; i <= 12; i++){
				double d = Math.hypot( i, j );
				if (d > 12 || d < 4) continue;
				glow.drawPixel( i+12, j+12, d < 7 ? rgba( 0xFFE296, 0.16f ) : rgba( 0xFFD678, 0.08f ) );
			}
		}
		return glow;
	}

	private static final float DARKNESS = 0.35f;
	private static final int   DARK_COLOR = 0x0A0B1E;
	private static final int   LIGHT_STEPS = 10;

	private enum Light {
		LAMP  ( 4,  58, 1.15f, 0.13f, 0xFFCE78 ),
		STOVE ( 13, 36, 0.85f, 0.17f, 0xFF9646 ),
		FORGE ( 12, 42, 0.90f, 0.19f, 0xFF8A3C ),
		ALTAR ( 3,  26, 0.65f, 0.10f, 0xFFDE9A ),
		GATE1 ( 8,  30, 0.50f, 0.12f, 0x6ED6D6 ),
		GATE2 ( 6,  44, 0.65f, 0.15f, 0x6ED6D6 ),
		GATE3 ( 4,  58, 0.75f, 0.17f, 0x6ED6D6 ),
		GATE4 ( 2,  74, 0.85f, 0.19f, 0x6ED6D6 );

		final int dy, radius, color; //dy: the middle of the light, pixels down from the top of its cell
		final float clear, tint;     //how much dark it clears, how strongly it colours
		Light( int dy, int radius, float clear, float tint, int color ){
			this.dy = dy; this.radius = radius; this.clear = clear; this.tint = tint; this.color = color;
		}
		static final Light[] GATE = {GATE1, GATE2, GATE3, GATE4};
	}

	//what one light does: how lit each pixel of a square around it is, 0 to 1
	private static class Spot {
		final int x0, y0, size;
		final float[] lit;

		Spot( Level level, boolean[] blocking, int cellX, int cellY, Light l ){
			int w = level.width(), h = level.height();
			int cx = cellX*SIZE + 8, cy = cellY*SIZE + l.dy;
			x0 = cx - l.radius; y0 = cy - l.radius; size = l.radius*2;
			lit = new float[size*size];
			boolean[] seen = new boolean[w*h];
			ShadowCaster.castShadow( cellX, cellY, w, seen, blocking, l.radius/SIZE + 2 );
			for (int j = 0; j < size; j++) for (int i = 0; i < size; i++){
				float x = x0 + i + .5f, y = y0 + j + .5f;
				float d = (float)Math.hypot( x - cx, (y - cy) * 1.12f ) / l.radius;
				if (d >= 1 || x < 0 || y < 0 || x >= w*SIZE || y >= h*SIZE) continue;
				//cells the light reaches, smoothed between cell middles so shadows have no hard steps
				float fx = x/SIZE - .5f, fy = y/SIZE - .5f;
				int X = (int)Math.floor( fx ), Y = (int)Math.floor( fy );
				float a = fx - X, b = fy - Y;
				float s = (at( seen, w, h, X, Y )*(1-a) + at( seen, w, h, X+1, Y )*a) * (1-b)
						+ (at( seen, w, h, X, Y+1 )*(1-a) + at( seen, w, h, X+1, Y+1 )*a) * b;
				s *= (1-d)*(1-d)*(1 + 2*d) * l.clear;
				lit[j*size + i] = Math.round( Math.min( 1f, s ) * LIGHT_STEPS ) / (float)LIGHT_STEPS;
			}
		}

		float at( int x, int y ){
			x -= x0; y -= y0;
			return x < 0 || y < 0 || x >= size || y >= size ? 0 : lit[y*size + x];
		}

		private static float at( boolean[] seen, int w, int h, int x, int y ){
			return x >= 0 && y >= 0 && x < w && y < h && seen[y*w + x] ? 1 : 0;
		}
	}

	//a light that comes and goes. The dark over its square is cut out of the big dark layer and painted here once
	// per state (state 0: no light), and one state fades into the next.
	private abstract static class Glow extends Group {

		private final Image[] dark, tint;
		private final float[] shown;
		private final float breath;

		Glow( int x, int y, Pixmap[] darks, Pixmap[] tints, float breath ){
			this.breath = breath;
			dark = new Image[darks.length];
			tint = new Image[darks.length];
			shown = new float[darks.length];
			for (int i = 0; i < darks.length; i++){
				dark[i] = new Image( TextureCache.get( darks[i] ) );
				dark[i].x = x; dark[i].y = y;
				add( dark[i] );
			}
			for (int i = 1; i < tints.length; i++){
				tint[i] = new Image( TextureCache.get( tints[i] ) );
				tint[i].x = x; tint[i].y = y;
				add( tint[i] );
			}
			shown[state()] = 1;
			show();
		}

		abstract int state();

		private void show(){
			for (int i = 0; i < shown.length; i++){
				dark[i].visible = shown[i] > 0;
				dark[i].alpha( shown[i] );
				if (tint[i] == null) continue;
				tint[i].visible = shown[i] > 0;
				tint[i].alpha( shown[i] * (0.88f + 0.12f * (float)Math.sin( Game.timeTotal * breath + dark[i].x )) );
			}
		}

		@Override
		public void update() {
			super.update();
			int now = state();
			for (int i = 0; i < shown.length; i++){
				shown[i] = i == now ? Math.min( 1, shown[i] + Game.elapsed*4f ) : Math.max( 0, shown[i] - Game.elapsed*4f );
			}
			show();
		}
	}

	//painted once and kept while the same level is shown, like the roofs
	private static Pixmap darkness, warmth;
	private static final ArrayList<Pixmap[]> glowDark = new ArrayList<>(), glowTint = new ArrayList<>();
	private static final ArrayList<Pixmap> lightMaps = new ArrayList<>();
	private static long lightLevel = Long.MIN_VALUE;

	private static Pixmap lightMap( int w, int h ){
		Pixmap pm = new Pixmap( w, h, Pixmap.Format.RGBA8888 );
		lightMaps.add( pm );
		return pm;
	}

	//call last: it lies over everything else in the village, under the fog. furniture: KeyRoomFurniture per cell,
	// gate: the toll gate's middle cell or -1
	public static void addLight( Group g, Level level, int[] decos, int[] furniture, int[] roofs, int gate ){
		int w = level.width(), W = w*SIZE, H = level.height()*SIZE;

		//{cell, Light ordinal}; the gate comes last with its four sizes
		ArrayList<int[]> fires = new ArrayList<>();
		int stove = decoIndex( "stove" ), altar = decoIndex( "altar" ), lamp = decoIndex( "lamp" );
		for (int i = 0; i + 4 < decos.length; i += 5){
			if (decos[i] == stove) fires.add( new int[]{decos[i+2]*w + decos[i+1], Light.STOVE.ordinal()} );
			if (decos[i] == altar) fires.add( new int[]{decos[i+2]*w + decos[i+1], Light.ALTAR.ordinal()} );
		}
		if (furniture != null) for (int c = 0; c < furniture.length; c++){
			if (furniture[c] == KeyRoomFurniture.Piece.FORGE.ordinal()) fires.add( new int[]{c, Light.FORGE.ordinal()} );
		}
		if (gate > 0) fires.add( new int[]{gate, -1} );

		long id = Dungeon.seedCurDepth();
		boolean keep = id == lightLevel && !lightMaps.isEmpty() && glowDark.size() == fires.size();
		for (Pixmap pm : lightMaps) if (!TextureCache.contains( pm )) keep = false; //gone with TextureCache.clear()
		if (!keep){
			for (Pixmap pm : lightMaps) TextureCache.remove( pm );
			lightMaps.clear(); glowDark.clear(); glowTint.clear();

			boolean[] blocking = new boolean[level.length()];
			for (int c = 0; c < blocking.length; c++){
				blocking[c] = level.map[c] != Terrain.HIGH_GRASS && (Terrain.flags[level.map[c]] & Terrain.LOS_BLOCKING) != 0;
			}

			//the lamps
			float[] lit = new float[W*H];
			for (int i = 0; i + 4 < decos.length; i += 5){
				if (decos[i] != lamp) continue;
				Spot s = new Spot( level, blocking, decos[i+1], decos[i+2], Light.LAMP );
				for (int y = Math.max( 0, s.y0 ); y < Math.min( H, s.y0 + s.size ); y++){
					for (int x = Math.max( 0, s.x0 ); x < Math.min( W, s.x0 + s.size ); x++){
						lit[y*W + x] = 1 - (1 - lit[y*W + x]) * (1 - s.at( x, y ));
					}
				}
			}
			darkness = lightMap( W, H );
			warmth = lightMap( W, H );
			for (int i = 0; i < lit.length; i++){
				putPixel( darkness, i, DARK_COLOR, DARKNESS * (1 - lit[i]) );
				putPixel( warmth, i, Light.LAMP.color, Light.LAMP.tint * lit[i] );
			}

			//the others: each takes the dark over the pixels it can light out of the big layer, first come first served
			boolean[] taken = new boolean[W*H];
			for (int[] f : fires){
				Light[] kinds = f[1] < 0 ? Light.GATE : new Light[]{Light.values()[f[1]]};
				Spot[] spots = new Spot[kinds.length];
				for (int k = 0; k < kinds.length; k++) spots[k] = new Spot( level, blocking, f[0] % w, f[0] / w, kinds[k] );
				int size = maxRadius( kinds )*2, x0 = left( f[0], w, kinds ), y0 = top( f[0], w, kinds );
				Pixmap[] dark = new Pixmap[kinds.length + 1], tint = new Pixmap[kinds.length + 1];
				for (int k = 0; k < dark.length; k++){
					dark[k] = lightMap( size, size );
					if (k > 0) tint[k] = lightMap( size, size );
				}
				for (int j = 0; j < size; j++) for (int i = 0; i < size; i++){
					int x = x0 + i, y = y0 + j, at = j*size + i;
					boolean mine = false;
					for (Spot s : spots) if (s.at( x, y ) > 0) mine = true;
					if (mine && taken[y*W + x]) mine = false;
					for (int k = 0; k < dark.length; k++){
						float s = mine && k > 0 ? spots[k-1].at( x, y ) : 0;
						putPixel( dark[k], at, DARK_COLOR, mine ? DARKNESS * (1 - lit[y*W + x]) * (1 - s) : 0 );
						if (k > 0) putPixel( tint[k], at, kinds[k-1].color, kinds[k-1].tint * s );
					}
					if (mine){
						taken[y*W + x] = true;
						putPixel( darkness, y*W + x, DARK_COLOR, 0 );
					}
				}
				glowDark.add( dark );
				glowTint.add( tint );
			}
			lightLevel = id;
		}

		g.add( new Image( TextureCache.get( darkness ) ) );
		//the flames breathe, slowly and only a little
		g.add( new Image( TextureCache.get( warmth ) ){
			@Override
			public void update() {
				super.update();
				alpha( 0.88f + 0.12f * (float)Math.sin( Game.timeTotal * 1.7f ) );
			}
		} );
		for (int n = 0; n < fires.size(); n++){
			int cell = fires.get( n )[0], kind = fires.get( n )[1];
			Light[] kinds = kind < 0 ? Light.GATE : new Light[]{Light.values()[kind]};
			int x = left( cell, w, kinds ), y = top( cell, w, kinds );
			if (kind < 0){
				g.add( new Glow( x, y, glowDark.get( n ), glowTint.get( n ), 1.2f ){
					@Override
					int state() { return TollGate.stage(); }
				} );
			} else {
				final int[] roof = roofOver( roofs, cell % w, cell / w );
				g.add( new Glow( x, y, glowDark.get( n ), glowTint.get( n ), 2.6f ){
					@Override
					int state() { return roof == null || heroUnder( roof[0], roof[1], roof[2], roof[3] ) ? 1 : 0; }
				} );
			}
		}
	}

	private static int maxRadius( Light[] kinds ){
		int r = 0;
		for (Light l : kinds) r = Math.max( r, l.radius );
		return r + 8; //the gate's lights sit at slightly different heights
	}
	private static int left( int cell, int w, Light[] kinds ){
		return (cell % w)*SIZE + 8 - maxRadius( kinds );
	}
	private static int top( int cell, int w, Light[] kinds ){
		return (cell / w)*SIZE + 8 - maxRadius( kinds );
	}

	private static int[] roofOver( int[] roofs, int x, int y ){
		if (roofs != null) for (int i = 0; i + 6 < roofs.length; i += 7){
			if (x >= roofs[i] && x < roofs[i] + roofs[i+2] && y >= roofs[i+1] && y < roofs[i+1] + roofs[i+3]){
				return new int[]{roofs[i], roofs[i+1], roofs[i+2], roofs[i+3]};
			}
		}
		return null;
	}

	private static boolean heroUnder( int rx, int ry, int rw, int rh ){
		if (Dungeon.hero == null || Dungeon.level == null) return false;
		int w = Dungeon.level.width();
		int hx = Dungeon.hero.pos % w, hy = Dungeon.hero.pos / w;
		return hx >= rx && hx < rx+rw && hy >= ry && hy < ry+rh;
	}

	private static void putPixel( Pixmap pm, int i, int rgb, float alpha ){
		java.nio.ByteBuffer b = pm.getPixels();
		b.put( i*4,     (byte)(rgb >> 16) );
		b.put( i*4 + 1, (byte)(rgb >> 8) );
		b.put( i*4 + 2, (byte)rgb );
		b.put( i*4 + 3, (byte)Math.round( alpha * 255 ) );
	}

	//--- house walls and doors, from the house sheet. Only the cells the level gives to the house sheet are drawn.
	public static class HouseTiles extends CustomTilemap {

		private boolean tops;

		public HouseTiles(){
		}

		//tops: false for the terrain layer (Level.customTiles), true for the wall tops (Level.customWalls)
		public HouseTiles( boolean tops, int w, int h ){
			this.tops = tops;
			texture = HOUSE;
			setRect( 0, 0, w, h );
		}

		@Override
		public Tilemap create() {
			if (vis != null && vis.alive) vis.killAndErase();
			vis = tops ? new DungeonWallsTilemap( HOUSE ) : new DungeonTerrainTilemap( HOUSE );
			return vis;
		}

		//tapping a house describes the terrain as usual
		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "tops", tops );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			tops = bundle.getBoolean( "tops" );
			texture = HOUSE;
		}
	}

	public static final int SHORE_GRASS = 0, SHORE_DIRT = 1, SHORE_FLAGS = 2, SHORE_COBBLE = 3;
	private static final int BANK_SHAPES = 4;

	public static class Shore extends CustomTilemap {

		public Shore(){
		}

		public Shore( int w, int h ){
			texture = SHORE;
			setRect( 0, 0, w, h );
		}

		//puts it on the village, unless it has it (villages saved before it existed do not)
		static void addTo( Level level ){
			for (CustomTilemap t : level.customTiles) if (t instanceof Shore) return;
			level.customTiles.add( new Shore( level.width(), level.height() ) );
		}

		@Override
		public Tilemap create() {
			if (vis != null && vis.alive) vis.killAndErase();
			vis = new ShoreTiles();
			return vis;
		}

		//tapping water describes the terrain as usual
		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			texture = SHORE;
		}
	}

	private static class ShoreTiles extends DungeonTilemap {

		ShoreTiles(){
			super( SHORE );
			map( Dungeon.level.map, Dungeon.level.width() );
		}

		@Override
		protected int getTileVisual( int pos, int tile, boolean flat ) {
			if (flat || tile != Terrain.WATER || !(Dungeon.level instanceof VillageLevel)) return -1;
			int x = pos % mapWidth, y = pos / mapWidth;
			int bank = DungeonTileSheet.stitchWaterTile(
					y > 0 ?             map[pos - mapWidth] : -1,
					x < mapWidth-1 ?    map[pos + 1] : -1,
					y < mapHeight-1 ?   map[pos + mapWidth] : -1,
					x > 0 ?             map[pos - 1] : -1 ) - DungeonTileSheet.WATER;
			int shape = (x*7 + y*13 + (x*y) % 5) % BANK_SHAPES;
			return (((VillageLevel)Dungeon.level).shore( pos )*BANK_SHAPES + shape)*16 + bank;
		}
	}

	//--- the shadow deep inside the hedges between the houses
	public static class Shadow extends CustomTilemap {

		private int[] data;

		public Shadow(){
		}

		public Shadow( int w, int h, int[] data ){
			texture = TILES;
			setRect( 0, 0, w, h );
			this.data = data;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map( data, tileW );
			return v;
		}

		@Override
		public Image image( int tileX, int tileY ) {
			return null;
		}

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( "data", data );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			data = bundle.getIntArray( "data" );
			texture = TILES;
		}
	}

	//==================================================================== roofs

	public static final String[] STYLES = { "slate", "tile", "thatch", "shingle" };

	private static class Style {
		final int[] back, front, ridge; final int trim; final boolean barrel, thatch;
		Style( int[] back, int[] front, int[] ridge, int trim, boolean barrel, boolean thatch ){
			this.back = back; this.front = front; this.ridge = ridge; this.trim = trim; this.barrel = barrel; this.thatch = thatch;
		}
	}

	//by district: offices slate, craftsmen red tile, homes thatch, market wooden shingles
	private static final Style[] ROOF = {
			new Style( c(0x5E6A7E, 0x4A5468, 0x3A4254), c(0x9AA8BE, 0x7C8AA0, 0x66748A, 0x4A5468), c(0xB6C2D4, 0x7C8AA0, 0x3A4254), op(0x3F485A), false, false ),
			new Style( c(0xA9502F, 0x8A3F26, 0x6A2F1D), c(0xE08458, 0xC8643C, 0xA9502F, 0x7A3622), c(0xE8A07A, 0xA9502F, 0x5A281A), op(0x5A281A), true, false ),
			new Style( c(0xBF9844, 0xA07C33, 0x7A5D25), c(0xEBCB7A, 0xD9B460, 0xBF9844, 0x8E6E2C), c(0xF2DA95, 0xA07C33, 0x6A5020), op(0x6A5020), false, true ),
			new Style( c(0x84603F, 0x6C4D32, 0x523A26), c(0xB88E65, 0x9C7550, 0x84603F, 0x5C4230), c(0xC9A078, 0x6C4D32, 0x3E2C1E), op(0x3E2C1E), false, false ),
	};

	private static final int OUT = op( 0x1C1A22 );

	private static int op( int rgb ){ return (rgb << 8) | 0xFF; }
	private static int rgba( int rgb, float a ){ return (rgb << 8) | Math.round( a*255 ); }
	private static int[] c( int... rgb ){
		int[] o = new int[rgb.length];
		for (int i = 0; i < rgb.length; i++) o[i] = op( rgb[i] );
		return o;
	}

	private static float hash( int x, int y, int s ){
		int h = x*374761393 + y*668265263 + (s+1)*1442695041;
		h = (h ^ (h >>> 13)) * 1274126177;
		return ((h ^ (h >>> 16)) & 0xffffffffL) / 4294967296f;
	}

	//a roof over one house. roof: {x, y, w, h, style, chimney 0/1, hole 0/1} of the house's room (walls included)
	// style: bits 0-1 the material (STYLES), bit 2 the ridge direction (0 east-west, 1 north-south)
	public static class Roof extends Image {

		private final int rx, ry, rw, rh;

		Roof( Pixmap pm, int[] roof ){
			super( TextureCache.get( pm ) );
			rx = roof[0]; ry = roof[1]; rw = roof[2]; rh = roof[3];
			x = rx*SIZE;
			y = (ry-1)*SIZE + 8;
			if (heroInside()) alpha( SEE_THROUGH );
		}

		private static final float SEE_THROUGH = 0.22f;

		private boolean heroInside(){
			return heroUnder( rx, ry, rw, rh );
		}

		@Override
		public void update() {
			super.update();
			float target = heroInside() ? SEE_THROUGH : 1f;
			float a = alpha();
			if (a < target)      alpha( Math.min( target, a + Game.elapsed*4f ) );
			else if (a > target) alpha( Math.max( target, a - Game.elapsed*4f ) );
		}
	}

	//painted roofs are kept while the same level is shown, so the scene can be rebuilt without repainting
	private static final HashMap<String, Pixmap> roofCache = new HashMap<>();
	private static long roofCacheLevel = Long.MIN_VALUE;

	public static void addRoofs( Group g, Level level, int[] roofs ){
		long id = Dungeon.seedCurDepth();
		if (id != roofCacheLevel){
			for (Pixmap pm : roofCache.values()) TextureCache.remove( pm );
			roofCache.clear();
			roofCacheLevel = id;
		}
		for (int i = 0; i + 6 < roofs.length; i += 7){
			int[] r = {roofs[i], roofs[i+1], roofs[i+2], roofs[i+3], roofs[i+4], roofs[i+5], roofs[i+6]};
			String key = r[0] + "," + r[1];
			Pixmap pm = roofCache.get( key );
			if (pm == null || !TextureCache.contains( pm )){ //gone with TextureCache.clear()
				pm = paintRoof( level, r );
				roofCache.put( key, pm );
			}
			g.add( new Roof( pm, r ) );
		}
	}

	private static boolean wallAt( Level level, int x, int y ){
		if (x < 0 || y < 0 || x >= level.width() || y >= level.height()) return true;
		return DungeonTileSheet.wallStitcheable( level.map[y*level.width() + x] );
	}

	private static boolean doorAt( Level level, int x, int y ){
		int t = level.map[y*level.width() + x];
		return t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.HERO_LKD_DR;
	}

	//the roof covers the room from half a tile above its back wall down to its front wall. Where a street
	// shows the front wall, the roof stops 3px into it so the wall and its windows stay in view; door
	// notches are cut for doors in the side and back walls.
	private static Pixmap paintRoof( Level level, int[] room ){
		final int ox = room[0], oy = room[1], ow = room[2], oh = room[3];
		final int X0 = ox*SIZE, Y0 = (oy-1)*SIZE + 8, W = ow*SIZE, Y1 = (oy+oh)*SIZE - 1, H = Y1 - Y0 + 1;
		final int fy = (oy+oh-1)*SIZE + 3 - Y0;
		final boolean[] facade = new boolean[W];
		for (int x = 0; x < W; x++) facade[x] = !wallAt( level, ox + (x >> 4), oy+oh );
		final ArrayList<int[]> cuts = new ArrayList<>();
		for (int y = oy; y < oy+oh-1; y++) for (int x = ox; x < ox+ow; x++){
			if (!doorAt( level, x, y )) continue;
			//doors inside the house (the guild office's vault) stay under the roof
			if (y != oy && x != ox && x != ox+ow-1) continue;
			if (y == oy) cuts.add( new int[]{x*SIZE - X0, 0, SIZE, (y+1)*SIZE - Y0} );
			else cuts.add( new int[]{x*SIZE - X0 - (x == ox ? 2 : 0), y*SIZE - Y0 - 6, SIZE+2, SIZE+6} );
		}
		boolean[] mask = new boolean[W*H];
		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++){
			boolean in = !(y > fy && facade[x]);
			for (int[] c : cuts) if (x >= c[0] && x < c[0]+c[2] && y >= c[1] && y < c[1]+c[3]){ in = false; break; }
			mask[y*W + x] = in;
		}

		Canvas s = new Canvas( W, H+2, mask, W, H );
		Style R = ROOF[room[4] & 3];
		final boolean ns = (room[4] & 4) != 0;
		int ridge = Math.max( 6, Math.round( H*.36f ) );

		//north-south ridge: the gable faces the street. Its triangle of boards sits at the front, under the two verges
		final int mid = W/2;
		int[] bottom = new int[W];
		for (int x = 0; x < W; x++){ bottom[x] = -1; for (int y = H-1; y >= 0; y--) if (s.inM( x, y )){ bottom[x] = y; break; } }
		//one straight baseline for the gable, even where the front wall steps or a door is cut in
		int base = -1;
		for (int v : bottom) base = Math.max( base, v );
		for (int x = 0; x < W; x++) if (bottom[x] >= 0) bottom[x] = base;
		final int GH = Math.max( 6, Math.min( 14, W/5 ) );

		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++){
			if (!s.inM( x, y )) continue;
			if (!s.inM( x-1, y ) || !s.inM( x+1, y ) || !s.inM( x, y-1 ) || !s.inM( x, y+1 )){ s.px( x, y, OUT ); continue; }
			int c;
			if (ns){
				s.px( x, y, nsRoof( R, x, y, W, mid, bottom[x], GH ) );
				continue;
			}
			if (y < ridge-1){ //back slope: seen nearly flat, 3px courses
				int row = y/3, yy = y%3;
				c = yy == 2 ? R.back[2] : yy == 0 ? R.back[0] : R.back[1];
				if (!R.thatch && yy != 2 && (x + row*4) % 8 == 0) c = R.back[2];
				if (R.thatch && hash( x, row, 51 ) < .3f) c = R.back[yy == 0 ? 1 : 0];
			} else if (y <= ridge+1){
				c = R.ridge[y - ridge + 1];
				if (y == ridge && x % 6 == 0) c = R.ridge[2];
			} else { //front slope: 5px courses
				int yy0 = y - ridge - 2, row = yy0/5, yy = yy0%5;
				boolean low = y > H-12; //the two courses by the eave are a shade darker
				int[] f = R.front;
				if (R.thatch){
					c = yy == 0 ? f[0] : yy >= 4 ? f[3] : hash( x, row*7 + (yy>>1), 52 ) < .35f ? f[2] : f[1];
					if (yy < 4 && hash( x, row, 53 ) < .12f) c = f[0];
				} else if (R.barrel){ //tiles: channels running all the way down
					int k = x % 5;
					c = k == 0 ? f[0] : k == 4 ? f[3] : k == 3 ? f[2] : yy == 4 ? f[2] : f[1];
					if (yy == 0 && k > 0 && k < 4) c = f[0];
				} else {
					c = yy == 4 ? f[3] : yy == 3 ? f[2] : yy == 0 ? f[0] : f[1];
					if (yy < 4 && (x + row*3) % 7 == 0) c = f[3];
					else if (yy < 3 && (x + row*3) % 7 == 1) c = f[0];
				}
				if (low && c == f[1]) c = f[2];
				else if (low && c == f[0] && yy != 0) c = f[1];
			}
			if (!s.inM( x-2, y ) || !s.inM( x+2, y )) c = R.trim;   //gable ends
			if (!s.inM( x, y+2 ) && y > ridge) c = R.trim;            //eave
			s.px( x, y, c );
		}

		if (room[5] != 0){ //chimney
			int cx = ns ? mid+6 : W-16, cy = ns ? 2 : Math.max( 1, ridge-10 );
			s.rect( cx, cy, 7, 11, op(0x8E4A2E) );
			for (int j = cy; j < cy+11; j++) for (int i = cx; i < cx+7; i++){
				if ((j-cy) % 3 == 2 || (i + ((j-cy)/3)*3) % 4 == 0) s.px( i, j, op(0x6A341F) );
			}
			s.rect( cx-1, cy, 9, 2, op(0x4F4943) ); s.rect( cx, cy, 7, 1, op(0x756D63) ); s.rect( cx+2, cy, 3, 1, op(0x2A2622) );
			ArrayList<int[]> add = new ArrayList<>();
			for (int j = cy-1; j < cy+12; j++) for (int i = cx-2; i < cx+9; i++){
				if (s.get( i, j ) != 0) continue;
				for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
					int v = s.get( i+d[0], j+d[1] );
					if (v != 0 && v != OUT && i+d[0] >= cx-1 && i+d[0] < cx+8 && j+d[1] >= cy && j+d[1] < cy+11){ add.add( new int[]{i, j} ); break; }
				}
			}
			for (int[] p : add) s.px( p[0], p[1], OUT );
		}

		//an old roof: mossy patches, missing tiles or thatch, boards nailed over holes
		int sd = ox*7 + oy*13, area = W*H;
		int nm = Math.max( 2, Math.round( area/1800f ) );
		for (int k = 0; k < nm; k++){
			float cx = 6 + hash( k, 1, sd )*(W-12), cy = 4 + hash( k, 2, sd )*(H-8), rr = 3 + hash( k, 3, sd )*4;
			for (int y = (int)Math.floor( cy-rr ); y <= cy+rr; y++) for (int x = (int)Math.floor( cx-rr ); x <= cx+rr; x++){
				int v = s.get( x, y );
				if (v == 0 || v == OUT) continue;
				float d = (float)Math.hypot( x+.5f-cx, (y+.5f-cy)*1.4f );
				if (d < rr && hash( x, y, sd+5 ) < (d < rr*.6f ? .85f : .45f)) s.px( x, y, hash( x>>1, y, sd+6 ) < .5f ? op(0x6E8746) : op(0x56703A) );
			}
		}
		int nh = Math.max( 1, Math.round( area/2600f ) );
		for (int k = 0; k < nh; k++){
			int x = (int)Math.floor( 4 + hash( k, 7, sd )*(W-10) );
			int y = ns ? (int)Math.floor( 4 + hash( k, 8, sd )*Math.max( 1, H-GH-14 ) )
					: (int)Math.floor( ridge + 4 + hash( k, 8, sd )*Math.max( 1, H-ridge-12 ) );
			if (ns && x+7 >= mid-2 && x <= mid+2) x = x < mid ? mid-10 : mid+4; //not across the ridge
			if (hash( k, 9, sd ) < .6f){
				s.rect( x, y, 4, 3, op(0x21170F) ); s.rect( x, y+3, 4, 1, R.front[3] ); s.px( x+1, y+1, op(0x3D2A1B) );
			} else {
				s.rect( x, y, 7, 3, op(0x8A7258) ); s.rect( x, y, 7, 1, op(0xA88E70) ); s.rect( x, y+2, 7, 1, op(0x5C4A38) );
				s.px( x+1, y+1, op(0x3A3F4A) ); s.px( x+5, y+1, op(0x3A3F4A) );
			}
		}

		if (room[6] != 0){ //fallen in: a hole with broken rafters
			int ix0 = ox+1, iy0 = oy+1, IW = ow-2, IH = oh-2;
			float hx = (ix0 + IW*.55f - ox)*SIZE, hy = (iy0 + IH*.55f - oy + 1)*SIZE - 8;
			float hrx = Math.max( 12, IW*5 ), hry = Math.max( 9, IH*4 );
			for (int y = 0; y < H; y++) for (int x = 0; x < W; x++){
				float dx = (x+.5f-hx)/hrx, dy = (y+.5f-hy)/hry;
				float d = dx*dx + dy*dy + (hash( x>>1, y>>1, 61 ) - .5f)*.5f;
				int v = s.get( x, y );
				if (d < 1 && v != 0) s.px( x, y, 0 );
				else if (d < 1.45f && v != 0 && v != OUT) s.px( x, y, hash( x, y, 62 ) < .5f ? OUT : op(0x2A1E16) );
			}
			for (float t = -hrx; t <= hrx; t++){
				int x = Math.round( hx+t ), y1 = Math.round( hy - hry*.5f + t*.25f ), y2 = Math.round( hy + hry*.4f - t*.15f );
				s.px( x, y1, op(0x5C3A22) ); s.px( x, y1+1, op(0x3E2716) ); s.px( x, y2, op(0x5C3A22) );
			}
		}

		//the eave's shadow on the wall below
		int shade = rgba( 0x140E0A, 0.28f );
		for (int x = 1; x < W-1; x++){
			int y = facade[x] ? fy+1 : H;
			for (int k = 0; k < 2; k++) if (s.get( x, y+k ) == 0) s.px( x, y+k, shade );
		}

		Pixmap pm = new Pixmap( W, H+2, Pixmap.Format.RGBA8888 );
		pm.setBlending( Pixmap.Blending.None );
		for (int y = 0; y < H+2; y++) for (int x = 0; x < W; x++) pm.drawPixel( x, y, s.p[y*W + x] );
		return pm;
	}

	//one pixel of a north-south roof. The ridge runs down the middle; the west slope catches the light, the
	// east slope is a shade darker. Courses run parallel to the ridge, 5px each, darkening toward the eaves.
	// At the front the gable: a triangle of upright boards with a small vent, framed by the verge trim.
	private static int nsRoof( Style R, int x, int y, int W, int mid, int bottom, int GH ){
		int half = Math.max( 1, W/2 - 2 );
		int ax = Math.abs( x - mid );
		//gable: below the verge line, which falls from the ridge to the eaves
		if (bottom >= 0){
			int verge = bottom - GH + Math.round( ax * (float)GH / half );
			if (y > verge + 1 && ax < half){
				boolean east = x >= mid;
				int b = op( 0x9C7A55 ), bd = op( 0x7E5F40 ), bl = op( 0xB89468 );
				int c = (x % 4 == 0) ? bd : (x % 4 == 1 && !east) ? bl : b;
				if (east && c == b && x % 4 == 2) c = bd;
				if (y == verge + 2) c = op( 0x4A3A2C ); //shadow under the verge
				int vy = bottom - GH + 4;
				if (ax <= 1 && y >= vy && y < vy + 3) c = op( 0x2A1E16 ); //vent
				return c;
			}
			if (y >= verge - 1) return R.trim; //verge boards
		}
		int dx = x - mid;
		if (dx >= -1 && dx <= 1){
			int c = R.ridge[dx + 1];
			if (dx == 0 && y % 6 == 0) c = R.ridge[2];
			return c;
		}
		boolean west = dx < 0;
		int d = west ? -dx - 2 : dx - 2;          //0 by the ridge, larger toward the eave
		int row = d/5, yy = d%5;
		int[] f = R.front;
		int idx;
		if (R.thatch){
			idx = yy == 0 ? 0 : yy >= 4 ? 3 : hash( y, row*7 + (yy>>1), 52 ) < .35f ? 2 : 1;
			if (yy < 4 && hash( y, row, 53 ) < .12f) idx = 0;
		} else if (R.barrel){ //tile channels run down the slope, toward the eave
			int k = y % 5;
			idx = k == 0 ? 0 : k == 4 ? 3 : k == 3 ? 2 : yy == 4 ? 2 : 1;
			if (yy == 0 && k > 0 && k < 4) idx = 0;
		} else {
			idx = yy == 4 ? 3 : yy == 3 ? 2 : yy == 0 ? 0 : 1;
			if (yy < 4 && (y + row*3) % 7 == 0) idx = 3;
			else if (yy < 3 && (y + row*3) % 7 == 1) idx = 0;
		}
		if (d > half - 11 && idx < 3) idx++;      //the two courses by the eave
		if (!west && idx < 3 && yy != 0) idx++;    //the east slope, away from the light
		if (x < 2 || x > W-3) return R.trim;      //eaves
		return f[idx];
	}

	//a small pixel buffer: 0 is empty
	private static class Canvas {
		final int w, h, mw, mh; final int[] p; final boolean[] mask;
		Canvas( int w, int h, boolean[] mask, int mw, int mh ){
			this.w = w; this.h = h; this.p = new int[w*h]; this.mask = mask; this.mw = mw; this.mh = mh;
		}
		boolean inM( int x, int y ){ return x >= 0 && y >= 0 && x < mw && y < mh && mask[y*mw + x]; }
		int get( int x, int y ){ return x >= 0 && y >= 0 && x < w && y < h ? p[y*w + x] : 0; }
		void px( int x, int y, int c ){ if (x >= 0 && y >= 0 && x < w && y < h) p[y*w + x] = c; }
		void rect( int x, int y, int rw, int rh, int c ){
			for (int j = y; j < y+rh; j++) for (int i = x; i < x+rw; i++) px( i, j, c );
		}
	}
}
