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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

public class VillageFloor extends CustomTilemap {

	private static final String FLOOR = "environment/custom_tiles/village_floor.png";
	private static final int COLS = 16, LOOKS = 4;

	public VillageFloor(){
	}

	public VillageFloor( int w, int h ){
		texture = FLOOR;
		setRect( 0, 0, w, h );
	}

	//puts it on the village, unless it has it (villages saved before it existed do not)
	static void addTo( Level level ){
		for (CustomTilemap t : level.customTiles) if (t instanceof VillageFloor) return;
		level.customTiles.add( new VillageFloor( level.width(), level.height() ) );
	}

	private static Image tile( int visual ){
		return new Image( FLOOR, (visual % COLS)*SIZE, (visual / COLS)*SIZE, SIZE, SIZE );
	}

	public static Image holeIcon(){
		return tile( COLS + 1 + 2 + 4 + 8 );
	}

	@Override
	public Tilemap create() {
		if (vis != null && vis.alive) vis.killAndErase();
		vis = new Floor();
		return vis;
	}

	private static boolean hole( int cell ){
		return cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.map[cell] == Terrain.CHASM;
	}

	private static boolean cracked( int cell ){
		return Dungeon.level instanceof VillageLevel && ((VillageLevel) Dungeon.level).cracked( cell );
	}

	private static boolean hatch( int cell ){
		return Dungeon.level instanceof VillageLevel && ((VillageLevel) Dungeon.level).isHatch( cell );
	}

	private static boolean cellar( int cell ){
		return Dungeon.level instanceof VillageLevel && ((VillageLevel) Dungeon.level).isCellarStairs( cell );
	}

	private static int hash( int a, int b ){
		int h = a*374761393 + b*668265263;
		h = (h ^ (h >>> 13)) * 1274126177;
		return (h ^ (h >>> 16)) >>> 1;
	}

	private static int visual( int cell ){
		int w = Dungeon.level.width(), x = cell % w, y = cell / w;
		if (cracked( cell )) return hash( x, y ) % COLS;
		if (!hole( cell )) return -1;
		int sides = (hole( cell - w ) ? 0 : 1) + (hole( cell + 1 ) ? 0 : 2) + (hole( cell + w ) ? 0 : 4) + (hole( cell - 1 ) ? 0 : 8);
		//the beams run up and down under the whole room
		boolean beam = hash( x, -1 ) % 4 != 0;
		return (1 + (beam ? 0 : LOOKS) + hash( x, y ) % LOOKS)*COLS + sides;
	}

	private static class Floor extends DungeonTilemap {

		Floor(){
			super( FLOOR );
			map( Dungeon.level.map, Dungeon.level.width() );
		}

		@Override
		protected int getTileVisual( int pos, int tile, boolean flat ) {
			return flat ? -1 : visual( pos );
		}
	}

	private int cell( int tileX, int tileY ){
		return tileX + tileW*tileY;
	}

	@Override
	public Image image( int tileX, int tileY ) {
		int g = hatch( cell( tileX, tileY ) ) ? VillageLayout.G_HATCH : cellar( cell( tileX, tileY ) ) ? VillageLayout.G_CELLAR : -1;
		if (g != -1) return new Image( VillageArt.HOUSE, g % 16 * SIZE, g / 16 * SIZE, SIZE, SIZE );
		int v = visual( cell( tileX, tileY ) );
		return v == -1 ? null : tile( v );
	}

	@Override
	public String name( int tileX, int tileY ) {
		int c = cell( tileX, tileY );
		return cracked( c ) ? Messages.get( this, "cracked_name" ) : hole( c ) ? Messages.get( this, "hole_name" )
				: hatch( c ) ? Messages.get( this, "hatch_name" ) : cellar( c ) ? Messages.get( this, "cellar_name" ) : null;
	}

	@Override
	public String desc( int tileX, int tileY ) {
		int c = cell( tileX, tileY );
		return cracked( c ) ? Messages.get( this, "cracked_desc" ) : hole( c ) ? Messages.get( this, "hole_desc" )
				: hatch( c ) ? Messages.get( this, "hatch_desc" ) : cellar( c ) ? Messages.get( this, "cellar_desc" ) : null;
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		texture = FLOOR;
	}
}
