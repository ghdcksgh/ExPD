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

//Extract Pixel Dungeon: on the hero while the mine's empty cart runs. It holds everyone's turn until the cart has crashed: the cart
// runs all the way at once (MineLevel.rollCart). Saved with the hero, so a game closed meanwhile goes on from there.
public class CartRunning extends Buff {

	{
		actPriority = VFX_PRIO;
	}

	@Override
	public boolean act() {
		MineLevel l = Dungeon.level instanceof MineLevel ? (MineLevel) Dungeon.level : null;
		if (l == null || !l.cartRuns()){
			detach();
			return true;
		}
		l.runCart( this );
		return false;
	}

	//the cart has crashed: the others may go on
	public void done(){
		detach();
		next();
	}
}
