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
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;

import java.util.ArrayList;

//Extract Pixel Dungeon: TEMPORARY a thrown test grenade lying where it stopped, its fuse burning. It goes off
// when what was left of its fuse runs out, a turn for each second left (GrenadeAim: the fuse is real seconds
// until it lands), before the hero's turn at that moment: time for both sides to get clear or rush in. While it burns, the cells it will blow up stay lit on the floor (TacticsOverlay)
// and enemies step out of them (GunnerDummy).
public class GrenadeFuse extends Actor {

	//the grenades burning now
	public static final ArrayList<GrenadeFuse> lit = new ArrayList<>();

	public final int cell;
	public final TestGrenade grenade;

	{
		//before the hero, when it is his turn at the same moment
		actPriority = HERO_PRIO + 1;
	}

	private GrenadeFuse( int cell, TestGrenade grenade ){
		this.cell = cell;
		this.grenade = grenade;
	}

	public static void light( int cell, TestGrenade grenade, float turns ){
		GrenadeFuse fuse = new GrenadeFuse( cell, grenade );
		lit.add( fuse );
		Actor.addDelayed( fuse, turns );
		Tactics.changed();
	}

	//whole turns left, counting the one going on
	public int turnsLeft(){
		return Math.max( 1, (int)Math.ceil( cooldown() ) );
	}

	//how hard the burning grenades will hit this cell: 2 hard, 1 a little, 0 not at all
	public static int danger( int cell ){
		int worst = 0;
		for (GrenadeFuse fuse : lit) if (fuse.grenade.kind() != TestGrenade.Kind.M18) worst = Math.max( worst, GrenadeAim.blast( fuse.grenade.kind(), fuse.cell, cell ) );
		return worst;
	}

	//how far `cell` is from the burning grenades, all added up (to step away from them)
	public static int farness( int cell ){
		int sum = 0;
		for (GrenadeFuse fuse : lit) sum += Dungeon.level.distance( fuse.cell, cell );
		return sum;
	}

	//a new level (or a new game): nothing burns
	public static void clearAll(){
		lit.clear();
		Smoke.clearAll();
	}

	@Override
	protected boolean act() {
		lit.remove( this );
		Actor.remove( this );
		Tactics.changed();
		GrenadeAim.explode( cell, grenade );
		return true;
	}
}
