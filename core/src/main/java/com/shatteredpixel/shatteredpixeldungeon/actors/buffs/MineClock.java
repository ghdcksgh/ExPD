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
import com.shatteredpixel.shatteredpixeldungeon.levels.MineLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineLift;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

//Extract Pixel Dungeon: on the hero while they are in the mine: gives the ore lift and the shaking ceiling their turns
// (MineLevel.clockTurn), after the hero's own and before the monsters'. Only seen while the lift comes or stands.
public class MineClock extends Buff {

	{
		type = buffType.NEUTRAL;
		actPriority = BLOB_PRIO;
	}

	@Override
	public boolean act() {
		if (!(Dungeon.level instanceof MineLevel)){
			detach();
			return true;
		}
		((MineLevel) Dungeon.level).clockTurn();
		BuffIndicator.refreshHero();
		spend( TICK );
		return true;
	}

	//the lift, while there is something to tell about it
	private static MineLift lift(){
		if (!(Dungeon.level instanceof MineLevel)) return null;
		MineLift l = ((MineLevel) Dungeon.level).lift();
		return l.coming() || l.here() ? l : null;
	}

	@Override
	public int icon() {
		return lift() != null ? BuffIndicator.TIME : BuffIndicator.NONE;
	}

	@Override
	public float iconFadePercent() {
		MineLift l = lift();
		return l == null ? 0 : 1f - l.left() / (float) (l.here() ? MineLift.STAYS : MineLift.COMES);
	}

	@Override
	public String iconTextDisplay() {
		MineLift l = lift();
		return l == null ? "" : Integer.toString( l.left() );
	}

	@Override
	public String desc() {
		MineLift l = lift();
		return l == null ? "" : Messages.get( this, l.here() ? "desc_here" : "desc_coming", l.left() );
	}
}
