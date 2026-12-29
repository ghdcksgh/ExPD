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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

import java.util.Arrays;

//Extract Pixel Dungeon: lets the player look at what stands in the hero's home (HomeLevel): its name and description. Draws
// nothing itself; the picture in the info window is the cell's piece of the home's painted picture.
public class HomeInfo extends CustomTilemap {

	//message keys, in index order
	private static final String[] KEYS = { "bed", "wardrobe", "desk", "kitchen", "fridge", "table", "tv", "sofa",
			"toilet", "sink", "bathtub", "shoes", "extinguisher", "window", "button", "lift", "stairs", "neighbour",
			"nightstand", "plant", "chair", "rug", "balcony", "view" };

	public static int index( String key ){
		return Arrays.asList( KEYS ).indexOf( key );
	}

	//per level cell: an index into KEYS, or -1
	protected int[] data;

	public HomeInfo(){
		texture = Assets.Environment.TILES_CITY;
	}

	public HomeInfo( int w, int h, int[] data ){
		texture = Assets.Environment.TILES_CITY;
		setRect( 0, 0, w, h );
		this.data = data;
	}

	@Override
	public Tilemap create() {
		Tilemap v = super.create();
		int[] none = new int[tileW * tileH];
		Arrays.fill( none, -1 );
		v.map( none, tileW );
		return v;
	}

	//the keys and the picture of this map (the lobby's LobbyInfo has its own)
	protected String[] keys(){
		return KEYS;
	}

	protected String ground(){
		return HomeLevel.GROUND;
	}

	//the thing in a level's cell (Level.thingAt), or null
	public static String at( Level level, int cell ){
		for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap t : level.customTiles){
			if (t instanceof HomeInfo) return ((HomeInfo) t).key( cell % level.width(), cell / level.width() );
		}
		return null;
	}

	private String key( int tileX, int tileY ){
		if (data == null) return null;
		int i = tileX + tileW * tileY;
		if (i < 0 || i >= data.length || data[i] < 0) return null;
		return keys()[data[i]];
	}

	@Override
	public Image image( int tileX, int tileY ) {
		if (broken( tileX, tileY )){
			Image p = Dungeon.level.brokenPicture( tileX + tileW * tileY );
			if (p != null) return p;
		}
		return piece( tileX, tileY );
	}

	protected Image piece( int tileX, int tileY ){
		return new Image( ground(), tileX * 16, tileY * 16, 16, 16 );
	}

	@Override
	public String name( int tileX, int tileY ) {
		String k = key( tileX, tileY );
		return k == null ? null : Messages.get( this, k + (broken( tileX, tileY ) ? "_broken_name" : "_name") );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		String k = key( tileX, tileY );
		return k == null ? null : Messages.get( this, k + (broken( tileX, tileY ) ? "_broken_desc" : "_desc") );
	}

	//a pane of glass that has been shot out (Level.glass)
	private boolean broken( int tileX, int tileY ){
		return Dungeon.level != null && Dungeon.level.glassBroken( tileX + tileW * tileY );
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
		texture = Assets.Environment.TILES_CITY;
	}
}
