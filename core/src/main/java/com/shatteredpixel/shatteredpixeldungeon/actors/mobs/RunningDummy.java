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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.watabou.utils.Bundle;

//Extract Pixel Dungeon: TEMPORARY a training dummy that runs, for trying the watch (Tactics) in the shooting range.
// It runs back and forth along one straight lane, two cells for each of the hero's turns, and never
// fights; it can die (HT 40). A cell taken by someone else makes it wait.
public class RunningDummy extends TrainingDummy {

	{
		properties.remove( Property.IMMOVABLE );
		baseSpeed = 2f;
		HP = HT = 20;
	}

	//the two ends of its lane, and the one it runs to
	public int endA, endB, goal;

	@Override
	protected boolean act() {
		state = PASSIVE;
		alerted = false;
		if (pos == goal) goal = goal == endA ? endB : endA;

		int w = Dungeon.level.width();
		int step = pos + Integer.signum( goal % w - pos % w ) + w * Integer.signum( goal / w - pos / w );
		if (step != pos && Dungeon.level.passable[step] && Actor.findChar( step ) == null){
			int from = pos;
			move( step );
			moveSprite( from, pos );
		}
		spend( 1f / speed() );
		return true;
	}

	private static final String END_A = "end_a", END_B = "end_b", GOAL = "goal";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( END_A, endA );
		bundle.put( END_B, endB );
		bundle.put( GOAL, goal );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		endA = bundle.getInt( END_A );
		endB = bundle.getInt( END_B );
		goal = bundle.getInt( GOAL );
	}
}
