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

//Extract Pixel Dungeon: what one raid map is drawn of: the data its pictures were exported with (BayData, PortData; art/tools/PutBay.java), under the same names for either.
// BayLevel works on the one that is played (BayLevel.use)
public class CityMap {

	public final String pictures; //the beginning of its pictures' names
	public final int W, H, SHEET, PARTS;
	public final int CITY; //the rows of the ground; the floors above and below are under them
	public final String CODES;
	public final String[] GROUNDS, LAYOUT, KEYS, INFO, SOUNDS, OVER, DOORS, GLASS, GLASS_GONE, BOXES, PRIZES, SPOTS, FLOORS, LINKS, LOCKS;

	CityMap( String name, int w, int h, int city, int sheet, int parts, String codes, String[]... all ){
		pictures = "environment/" + name + "_";
		W = w;
		H = h;
		CITY = city;
		SHEET = sheet;
		PARTS = parts;
		CODES = codes;
		int i = 0;
		GROUNDS = all[i++];
		LAYOUT = all[i++];
		KEYS = all[i++];
		INFO = all[i++];
		SOUNDS = all[i++];
		OVER = all[i++];
		DOORS = all[i++];
		GLASS = all[i++];
		GLASS_GONE = all[i++];
		BOXES = all[i++];
		PRIZES = all[i++];
		SPOTS = all[i++];
		FLOORS = all[i++];
		LINKS = all[i++];
		LOCKS = all[i];
	}

	public static final CityMap BAY = new CityMap( "bay", BayData.W, BayData.H, 176, BayData.SHEET, BayData.PARTS, BayData.CODES,
			BayData.GROUNDS, BayData.LAYOUT, BayData.KEYS, BayData.INFO, BayData.SOUNDS, BayData.OVER, BayData.DOORS, BayData.GLASS, BayData.GLASS_GONE,
			BayData.BOXES, BayData.PRIZES, BayData.SPOTS, BayData.FLOORS, BayData.LINKS, BayData.LOCKS );

	public static final CityMap PORT = new CityMap( "port", PortData.W, PortData.H, 140, PortData.SHEET, PortData.PARTS, PortData.CODES,
			PortData.GROUNDS, PortData.LAYOUT, PortData.KEYS, PortData.INFO, PortData.SOUNDS, PortData.OVER, PortData.DOORS, PortData.GLASS, PortData.GLASS_GONE,
			PortData.BOXES, PortData.PRIZES, PortData.SPOTS, PortData.FLOORS, PortData.LINKS, PortData.LOCKS );
}
