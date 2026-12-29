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
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

//Extract Pixel Dungeon: the walls and doors of one key room in that room's own look.
// The room's texture (key_room_walls_<theme>.png, made in art/walls) is the city tile sheet with the
// walls recoloured to the room's material and the doors redrawn, so the same tile numbers are used:
// these tilemaps work out each tile exactly like the normal terrain and wall tilemaps do, but only
// draw the cells inside the room's rectangle, on top of the normal tiles.
// Two are needed per room: one in the terrain layer (wall fronts and doors, CustomTiles) and one in
// the wall-top layer drawn above characters (CustomWalls).
public class KeyRoomWalls extends CustomTilemap {

	private String theme;
	private boolean tops;

	public KeyRoomWalls(){
	}

	//tops: false for the terrain layer (add to Level.customTiles), true for the wall tops (Level.customWalls)
	public KeyRoomWalls( String theme, boolean tops, int x, int y, int w, int h ){
		this.theme = theme;
		this.tops = tops;
		texture = textureOf( theme );
		setRect( x, y, w, h );
	}

	private static String textureOf( String theme ){
		return "environment/custom_tiles/key_room_walls_" + theme + ".png";
	}

	@Override
	public Tilemap create() {
		if (vis != null && vis.alive) vis.killAndErase();
		vis = tops ? new Tops( (String)texture, this ) : new Fronts( (String)texture, this );
		return vis;
	}

	//tapping a wall or door describes the terrain as usual
	@Override
	public Image image( int tileX, int tileY ) {
		return null;
	}

	private boolean contains( int pos, int width ){
		int x = pos % width, y = pos / width;
		return x >= tileX && y >= tileY && x < tileX + tileW && y < tileY + tileH;
	}

	//wall fronts and doors, as DungeonTerrainTilemap draws them
	private static class Fronts extends DungeonTilemap {

		private final KeyRoomWalls room;

		Fronts( String tex, KeyRoomWalls room ){
			super( tex );
			this.room = room;
			map( Dungeon.level.map, Dungeon.level.width() );
		}

		@Override
		protected int getTileVisual( int pos, int tile, boolean flat ) {
			if (flat || room == null || !room.contains( pos, mapWidth )) return -1;

			if (DungeonTileSheet.doorTile( tile )) {
				return DungeonTileSheet.getRaisedDoorTile( tile, map[pos - mapWidth] );
			} else if (DungeonTileSheet.wallStitcheable( tile )) {
				return DungeonTileSheet.getRaisedWallTile(
						tile,
						pos,
						(pos+1) % mapWidth != 0 ?   map[pos + 1] : -1,
						pos + mapWidth < size ?     map[pos + mapWidth] : -1,
						pos % mapWidth != 0 ?       map[pos - 1] : -1
				);
			}
			return -1;
		}
	}

	//wall tops, the wall overhang over the floor and the top of each door, as DungeonWallsTilemap draws them
	private static class Tops extends DungeonTilemap {

		private final KeyRoomWalls room;

		Tops( String tex, KeyRoomWalls room ){
			super( tex );
			this.room = room;
			map( Dungeon.level.map, Dungeon.level.width() );
		}

		@Override
		protected int getTileVisual( int pos, int tile, boolean flat ) {
			if (flat || room == null || !room.contains( pos, mapWidth )) return -1;

			boolean hasBelow = pos + mapWidth < size;
			int below = hasBelow ? map[pos + mapWidth] : -1;

			if (DungeonTileSheet.wallStitcheable( tile )) {
				if (hasBelow && !DungeonTileSheet.wallStitcheable( below )){
					if (below == Terrain.DOOR)                  return DungeonTileSheet.DOOR_SIDEWAYS;
					else if (below == Terrain.LOCKED_DOOR)      return DungeonTileSheet.DOOR_SIDEWAYS_LOCKED;
					else if (below == Terrain.HERO_LKD_DR)      return DungeonTileSheet.DOOR_SIDEWAYS_LOCKED;
					else if (below == Terrain.CRYSTAL_DOOR)     return DungeonTileSheet.DOOR_SIDEWAYS_CRYSTAL;
					return -1;
				} else {
					return DungeonTileSheet.stitchInternalWallTile(
							tile,
							(pos+1) % mapWidth != 0 ?               map[pos + 1] : -1,
							(pos+1) % mapWidth != 0 && hasBelow ?   map[pos + 1 + mapWidth] : -1,
							below,
							pos % mapWidth != 0 && hasBelow ?       map[pos - 1 + mapWidth] : -1,
							pos % mapWidth != 0 ?                   map[pos - 1] : -1
					);
				}
			}

			if (!hasBelow) return -1;

			if (DungeonTileSheet.wallStitcheable( below )) {
				return DungeonTileSheet.stitchWallOverhangTile(
						tile,
						(pos+1) % mapWidth != 0 ?   map[pos + 1 + mapWidth] : -1,
						below,
						pos % mapWidth != 0 ?       map[pos - 1 + mapWidth] : -1
				);
			} else if (below == Terrain.DOOR || below == Terrain.LOCKED_DOOR || below == Terrain.HERO_LKD_DR) {
				return DungeonTileSheet.DOOR_OVERHANG;
			} else if (below == Terrain.OPEN_DOOR) {
				return DungeonTileSheet.DOOR_OVERHANG_OPEN;
			}
			return -1;
		}
	}

	private static final String THEME = "theme";
	private static final String TOPS = "tops";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( THEME, theme );
		bundle.put( TOPS, tops );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		theme = bundle.getString( THEME );
		tops = bundle.getBoolean( TOPS );
		texture = textureOf( theme );
	}
}
