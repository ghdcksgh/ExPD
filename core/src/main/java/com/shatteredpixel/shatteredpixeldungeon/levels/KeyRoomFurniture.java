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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

//Extract Pixel Dungeon: furniture of the key rooms, drawn over the floor from key_room_furniture.png
// (drawn in art/furniture, sprites.js; one 16x16 tile per piece, in the Piece order below).
// One tilemap covers the whole level; cells without furniture hold -1.
// The level keeps furniture cells impassable itself (see StartLevel.buildFlagMaps).
public class KeyRoomFurniture extends CustomTilemap {

	public enum Piece {
		BOOKSHELF   ( true ),
		FILE_CABINET( true ),
		TABLE_LEFT  ( false ),
		TABLE_MID   ( false ),
		TABLE_RIGHT ( false ),
		DESK        ( false ),
		FORGE       ( false ),
		ANVIL       ( false ),
		WEAPON_RACK ( false ),
		HERB_SHELF  ( true ),
		HERB_PILE   ( true ),
		FORGE_COLD  ( false ),
		QUENCH_TUB  ( false ),
		INGOT_PILE  ( false ),
		ANVIL_COLD  ( false ); //the next place in the sheet is the stairs up (SmithyCellarLevel.Stairs)

		//tall pieces hide what is behind them
		public final boolean blocksSight;

		Piece( boolean blocksSight ){
			this.blocksSight = blocksSight;
		}

		//the three table tiles share one name and description
		private String textKey(){
			switch (this){
				case TABLE_LEFT: case TABLE_MID: case TABLE_RIGHT: return "table";
				default: return name().toLowerCase();
			}
		}
	}

	{
		texture = Assets.Environment.KEY_ROOM_FURNITURE;
	}

	private int[] data;

	public KeyRoomFurniture(){
	}

	//data: one entry per level cell, a Piece ordinal or -1
	public KeyRoomFurniture( int width, int height, int[] data ){
		setRect( 0, 0, width, height );
		this.data = data;
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		v.map( data, tileW );
		return v;
	}

	private Piece piece( int tileX, int tileY ){
		int i = data[tileX + tileW * tileY];
		return i < 0 ? null : Piece.values()[i];
	}

	@Override
	public String name( int tileX, int tileY ) {
		Piece p = piece( tileX, tileY );
		return p == null ? null : Messages.get( this, p.textKey() + "_name" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		Piece p = piece( tileX, tileY );
		return p == null ? null : Messages.get( this, p.textKey() + "_desc" );
	}

	private static final String DATA = "data";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DATA, data );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		data = bundle.getIntArray( DATA );
	}
}
