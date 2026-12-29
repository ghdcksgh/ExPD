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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.Bundle;

public class Roll extends Buff {

	public static final int REST = 15;

	private int left = REST;

	public static int rest(){
		return Dungeon.hero == null ? 0 : rest( Dungeon.hero );
	}

	//(enemies roll too, with the same rest: GunnerDummy.rollStep)
	public static int rest( com.shatteredpixel.shatteredpixeldungeon.actors.Char who ){
		Roll r = who.buff( Roll.class );
		return r == null ? 0 : r.left;
	}

	//may he roll at all on this map, and now?
	public static boolean allowed( Hero hero ){
		return Dungeon.level != null && Dungeon.level.rolling() && hero.isAlive() && AtWindow.of( hero ) == null;
	}

	//where someone rolling from `from` comes to rest; step: one of the eight ways, as a difference of cells. -1: he cannot
	public static int end( int from, int step ){
		if (step == 0) return -1;
		int first = from + step;
		if (!free( from, first )) return -1;
		return free( first, first + step ) ? first + step : first;
	}

	private static boolean free( int from, int to ){
		Level l = Dungeon.level;
		if (to < 0 || to >= l.length() || !l.insideMap( to ) || !l.adjacent( from, to )) return false;
		if (!l.passable[to] || l.solid[to] || l.avoid[to] || l.pit[to] || l.map[to] == Terrain.DOOR || l.map[to] == Terrain.OPEN_DOOR) return false;
		if (Actor.findChar( to ) != null || l.looksDownOn( from, to ) || l.looksDownOn( to, from )) return false;
		//aslant: not between two corners that touch
		int w = l.width(), a = from % w + to / w * w, b = to % w + from / w * w;
		return a == to || b == to || l.passable[a] || l.passable[b];
	}

	@Override
	public boolean act() {
		if (--left <= 0) detach();
		else spend( TICK );
		return true;
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
	}
}
