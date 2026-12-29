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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;

//Extract Pixel Dungeon: TEMPORARY target for the shooting range (RangeLevel). It never moves and never acts;
// it can die (the range brings new ones). The base of the range's other dummies. Placeholder look: the statue.
public class TrainingDummy extends Mob {

	{
		spriteClass = StatueSprite.class;

		HP = HT = 999;
		defenseSkill = 0;
		EXP = 0;
		maxLvl = -2;

		properties.add( Property.IMMOVABLE );
		properties.add( Property.INORGANIC );

		state = PASSIVE;
	}

	@Override
	protected boolean act() {
		state = PASSIVE;
		alerted = false;
		spend( TICK );
		return true;
	}

	@Override
	public int drRoll() {
		return 0;
	}
}
