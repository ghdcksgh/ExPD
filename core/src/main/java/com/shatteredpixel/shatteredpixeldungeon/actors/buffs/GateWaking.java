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
import com.shatteredpixel.shatteredpixeldungeon.levels.VillageLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

//Extract Pixel Dungeon: on the hero while the toll gate wakes. Shows how many turns are left to hold out, and
// gives the gate its turns (VillageLevel.gateTurn). The gate's progress itself is kept by the level.
public class GateWaking extends Buff {

	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	private VillageLevel level(){
		return Dungeon.level instanceof VillageLevel ? (VillageLevel) Dungeon.level : null;
	}

	@Override
	public boolean act() {
		VillageLevel l = level();
		if (l != null){
			if (l.gatePaid() && !l.gateOpen()) l.gateTurn();
			if (!l.gatePaid() || l.gateOpen()){
				detach();
				return true;
			}
		}
		spend( TICK );
		return true;
	}

	private int left(){
		VillageLevel l = level();
		return l == null ? 0 : VillageLevel.GATE_TURNS - l.gateCharge();
	}

	@Override
	public int icon() {
		return BuffIndicator.TIME;
	}

	@Override
	public float iconFadePercent() {
		return 1f - left() / (float) VillageLevel.GATE_TURNS;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left() );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", left(), VillageLevel.GATE_RANGE );
	}
}
