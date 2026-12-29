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

//Extract Pixel Dungeon: what can be looked at in the shelter (ShelterLevel): names and descriptions (levels.shelterinfo.*), the
// picture of each cell cut from the shelter's painted picture. The keys come from the export (ShelterData.KEYS)
public class ShelterInfo extends HomeInfo {

	public ShelterInfo(){
		super();
	}

	public ShelterInfo( int w, int h, int[] data ){
		super( w, h, data );
	}

	@Override
	protected String[] keys() {
		return KEYS;
	}

	//the drawing's, and what the gate is on the doctor's last night
	public static final String GATE_OPEN = "vehicle_gate_open";
	private static final String[] KEYS = Arrays.copyOf( ShelterData.KEYS, ShelterData.KEYS.length + 1 );
	static {
		KEYS[KEYS.length - 1] = GATE_OPEN;
	}

	public static int index( String key ){
		return Arrays.asList( KEYS ).indexOf( key );
	}

	@Override
	protected String ground() {
		return ShelterLevel.GROUND;
	}
}
