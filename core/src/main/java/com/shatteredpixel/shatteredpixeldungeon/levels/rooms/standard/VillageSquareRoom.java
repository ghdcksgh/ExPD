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
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;

//Extract Pixel Dungeon: the village square at the centre of raid floor 1 (the sunken village).
// A paved square with an empty well in the middle. The builder puts it where the two loops of
// the map meet, so it sits near the middle of the map and can serve as the point that
// direction notes are measured from.
public class VillageSquareRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		//always large: 10 to 14 tiles a side
		return new float[]{0, 1, 0};
	}

	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		for (Door door : connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		int cx = (left + right) / 2;
		int cy = (top + bottom) / 2;

		//a worn ring of paving around the well
		Painter.fill( level, cx - 1, cy - 1, 3, 3, Terrain.EMPTY_DECO );
		Painter.set( level, cx, cy, Terrain.EMPTY_WELL );

		//statues at the four corners of the square, clear of the walls
		int inset = 2;
		Painter.set( level, left + inset,  top + inset,    Terrain.STATUE );
		Painter.set( level, right - inset, top + inset,    Terrain.STATUE );
		Painter.set( level, left + inset,  bottom - inset, Terrain.STATUE );
		Painter.set( level, right - inset, bottom - inset, Terrain.STATUE );
	}
}
