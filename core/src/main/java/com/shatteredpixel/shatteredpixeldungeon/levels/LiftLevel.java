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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

//Extract Pixel Dungeon: a map of the apartment block with a lift and other things the hero walks up to and uses (the home on the
// 10th floor, the lobby on the 1st). Hero.handle asks it what a tapped cell is.
public interface LiftLevel {

	//the lift's button and doors, the stairs door and other such cells: tapping them walks the hero up to them
	boolean isSpecial( int cell );

	//where the hero walks to for that cell (next to the button for the lift)
	int foot( int cell );

	//the lift is here with its doors open: tapping it rides it
	boolean liftOpen();

	//the hero has walked up to it
	void use( Hero hero, int cell );

	//what the floor display above the lift shows (LiftDisplay): the floor the lift is on, and its arrow
	int liftFloor();

	int liftArrow();
}
