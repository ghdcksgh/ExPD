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

import com.watabou.noosa.Image;

import java.util.Arrays;

public class BayInfo extends HomeInfo {

	public BayInfo(){
		super();
	}

	public BayInfo( int w, int h, int[] data ){
		super( w, h, data );
	}

	@Override
	protected String[] keys() {
		return BayLevel.D.KEYS;
	}

	//(a locked door says so, and which key it wants)
	@Override
	public String name( int tileX, int tileY ) {
		if (way( tileX, tileY ) != null) return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( BayInfo.class, way( tileX, tileY ) + "_name" );
		return locked( tileX, tileY ) == null ? super.name( tileX, tileY ) : com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( BayLevel.class, "locked" );
	}

	@Override
	public String desc( int tileX, int tileY ) {
		if (way( tileX, tileY ) != null) return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( BayInfo.class, way( tileX, tileY ) + "_desc" );
		com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind k = locked( tileX, tileY );
		return k == null ? super.desc( tileX, tileY ) : com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( BayLevel.class, "locked_desc", new com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey( k ).name() );
	}

	//one of the ways out that are drawn over the ground
	private static String way( int x, int y ){
		com.shatteredpixel.shatteredpixeldungeon.levels.Level l = com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
		return l instanceof BayLevel ? ((BayLevel) l).gimmickName( BayLevel.cellOf( x, y ) ) : null;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind locked( int x, int y ){
		com.shatteredpixel.shatteredpixeldungeon.levels.Level l = com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
		return l instanceof BayLevel ? ((BayLevel) l).lockAt( BayLevel.cellOf( x, y ) ) : null;
	}

	public static int index( String key ){
		return Arrays.asList( BayLevel.D.KEYS ).indexOf( key );
	}

	@Override
	protected Image piece( int tileX, int tileY ) {
		return BayLevel.groundAt( tileX, tileY );
	}
}
