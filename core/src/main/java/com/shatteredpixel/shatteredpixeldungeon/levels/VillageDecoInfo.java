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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public class VillageDecoInfo extends CustomTilemap {

	//per level cell: an index into VillageArt.DECOS, or -1
	private int[] data;

	public VillageDecoInfo(){
	}

	public VillageDecoInfo( int w, int h, int[] data ){
		texture = VillageArt.DECO;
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

	private VillageArt.Deco deco( int tileX, int tileY ){
		if (data == null) return null;
		int i = tileX + tileW * tileY;
		if (i < 0 || i >= data.length || data[i] < 0) return null;
		return VillageArt.DECOS[data[i]];
	}

	//the three bed colours share one text
	private static String key( VillageArt.Deco d ){
		return d.id.startsWith( "bed_" ) ? "bed" : d.id;
	}

	@Override
	public Image image( int tileX, int tileY ) {
		VillageArt.Deco d = deco( tileX, tileY );
		return d == null ? null : new Image( VillageArt.DECO, d.x, d.y, d.w, d.h );
	}

	@Override
	public String name( int tileX, int tileY ) {
		VillageArt.Deco d = deco( tileX, tileY );
		return d == null ? null : Messages.get( this, key( d ) + "_name" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		VillageArt.Deco d = deco( tileX, tileY );
		return d == null ? null : Messages.get( this, key( d ) + "_desc" );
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
		texture = VillageArt.DECO;
	}
}
