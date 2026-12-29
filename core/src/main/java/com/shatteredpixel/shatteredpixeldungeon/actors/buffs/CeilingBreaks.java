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
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineFalls;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineLevel;
import com.watabou.utils.Bundle;

//Extract Pixel Dungeon: on the hero for the one turn between a mine's support breaking and the ceiling coming down
// (levels.MineFalls). After the hero's move it comes down if someone is under it. If not, it waits for the monsters' move:
// it falls on the first one that steps there, or just before the hero's next move.
public class CeilingBreaks extends FlavourBuff {

	{
		actPriority = BLOB_PRIO;
	}

	public int support = -1;
	//the overseer that did it, or 0
	public int overseer = 0;
	private boolean waiting = false;

	public boolean waits(){
		return waiting;
	}

	@Override
	public boolean act() {
		MineFalls falls = Dungeon.level instanceof MineLevel ? ((MineLevel) Dungeon.level).falls() : null;
		if (falls != null && !waiting && overseer == 0 && !falls.someoneUnder( support )){
			waiting = true;
			spend( 0.99f );
			return true;
		}
		detach();
		if (falls != null) falls.comeDown( support, overseer );
		return true;
	}

	private static final String SUPPORT = "support", OVERSEER = "overseer", WAITING = "waiting";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SUPPORT, support );
		bundle.put( OVERSEER, overseer );
		bundle.put( WAITING, waiting );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		support = bundle.getInt( SUPPORT );
		overseer = bundle.getInt( OVERSEER );
		waiting = bundle.getBoolean( WAITING );
	}
}
