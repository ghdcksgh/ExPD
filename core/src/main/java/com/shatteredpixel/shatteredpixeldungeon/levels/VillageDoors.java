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
import com.shatteredpixel.shatteredpixeldungeon.items.keys.AreaKey;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

public class VillageDoors extends CustomTilemap {

	private static final String DOORS = "environment/custom_tiles/village_doors.png";

	//columns of the sheet; the rows are the door's looks (row())
	private static final int COLS = 16;
	private static final int FRONT_LOW = 0, FRONT_TOP = 3; //+0 closed, +1 locked, +2 open
	private static final int SIDE_TOP = 6, SIDE_LOW = 8;   //+0 closed, +1 locked

	private boolean tops;

	public VillageDoors(){
	}

	public VillageDoors( boolean tops, int w, int h ){
		this.tops = tops;
		texture = DOORS;
		setRect( 0, 0, w, h );
	}

	//puts both on a level, unless it has them (levels saved before they existed do not)
	public static void addTo( Level level ){
		for (CustomTilemap t : level.customTiles) if (t instanceof VillageDoors) return;
		level.customTiles.add( new VillageDoors( false, level.width(), level.height() ) );
		level.customWalls.add( new VillageDoors( true, level.width(), level.height() ) );
	}

	@Override
	public Tilemap create() {
		if (vis != null && vis.alive) vis.killAndErase();
		vis = new Doors( tops );
		return vis;
	}

	//tapping a door describes the terrain as usual
	@Override
	public Image image( int tileX, int tileY ) {
		return null;
	}

	private static int row( int cell ){
		Class<? extends AreaKey> key = Dungeon.level.keyForDoor( cell );
		if (key == AreaKey.VillageHall.class) return 1;
		if (key == AreaKey.Smithy.class)      return 2;
		if (key == AreaKey.HerbStore.class)   return 3;
		if (key == AreaKey.GuildOffice.class) return 4;
		if (key == AreaKey.Sluice.class)      return 5;
		return 0;
	}

	private static class Doors extends DungeonTilemap {

		private final boolean tops;

		Doors( boolean tops ){
			super( DOORS );
			this.tops = tops;
			map( Dungeon.level.map, Dungeon.level.width() );
		}

		//0 closed, 1 locked, 2 open, -1 not one of these doors
		private int state( int cell ){
			if (cell >= size) return -1;
			switch (map[cell]){
				case Terrain.DOOR:          return 0;
				case Terrain.LOCKED_DOOR:
				case Terrain.HERO_LKD_DR:   return 1;
				case Terrain.OPEN_DOOR:     return 2;
				default:                    return -1;
			}
		}

		//is the door in a side wall (seen edge on)?
		private boolean side( int cell ){
			return cell >= mapWidth && DungeonTileSheet.wallStitcheable( map[cell - mapWidth] );
		}

		@Override
		protected int getTileVisual( int pos, int tile, boolean flat ) {
			if (flat) return -1;

			int here = state( pos );
			if (!tops) return here >= 0 && !side( pos ) ? row( pos )*COLS + FRONT_LOW + here : -1;

			if (here >= 0 && side( pos )) return here == 2 ? -1 : row( pos )*COLS + SIDE_LOW + here;

			int door = pos + mapWidth, below = state( door );
			if (below < 0) return -1;
			if (!side( door )) return row( door )*COLS + FRONT_TOP + below;
			return below == 2 ? -1 : row( door )*COLS + SIDE_TOP + below;
		}
	}

	private static final String TOPS = "tops";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TOPS, tops );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		tops = bundle.getBoolean( TOPS );
		texture = DOORS;
	}
}
