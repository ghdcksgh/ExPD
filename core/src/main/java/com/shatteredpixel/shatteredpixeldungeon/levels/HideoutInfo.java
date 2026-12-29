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

import java.util.Arrays;

//Extract Pixel Dungeon: what can be looked at in the hideout (HideoutLevel): names and descriptions (levels.hideoutinfo.*), the picture of each cell cut from its
// painted picture. The keys come from the export (HideoutData.KEYS)
public class HideoutInfo extends HomeInfo {

	public HideoutInfo(){
		super();
	}

	public HideoutInfo( int w, int h, int[] data ){
		super( w, h, data );
	}

	@Override
	protected String[] keys() {
		return HideoutData.KEYS;
	}

	public static int index( String key ){
		return Arrays.asList( HideoutData.KEYS ).indexOf( key );
	}

	@Override
	protected String ground() {
		return HideoutLevel.NOW;
	}

	//(something was built)
	void set( int[] data ){
		this.data = data;
	}
}
