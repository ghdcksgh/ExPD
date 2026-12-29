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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

//Extract Pixel Dungeon: those who were after the hero when he took the stairs come after him (BayLevel.climbTo): each as long after him as he has to walk to the stairs, and up or
// down them. They are heard on the steps when they come. On the hero; gone with the last of them
public class StairChase extends Buff {

	//who, when (Actor.now), where he steps off
	private final ArrayList<int[]> all = new ArrayList<>();

	//turns from now
	public void add( GunnerDummy who, int turns, int foot ){
		for (int[] a : all) if (a[0] == who.id()){
			a[1] = turns;
			a[2] = foot;
			return;
		}
		all.add( new int[]{ who.id(), turns, foot } );
	}

	public int size(){
		return all.size();
	}

	@Override
	public boolean act() {
		if (!(Dungeon.level instanceof BayLevel)){
			detach();
			return true;
		}
		BayLevel level = (BayLevel) Dungeon.level;
		for (int[] a : all.toArray( new int[0][] )){
			if (--a[1] > 0) continue;
			all.remove( a );
			Actor who = Actor.findById( a[0] );
			//(he has made up his mind: not finding the hero at the foot of the stairs, where he was last seen, does not stop him. If the hero is back on his floor there is nobody to go after;
			// if the hero has gone on elsewhere, they come to a floor he has left, and lose him)
			if (!(who instanceof GunnerDummy) || !((GunnerDummy) who).climbs() || BayLevel.floorAt( ((GunnerDummy) who).pos ) == BayLevel.floorAt( Dungeon.hero.pos )) continue;
			int to = level.free( a[2] );
			if (to == -1){
				a[1] = 1;
				all.add( a );
				continue;
			}
			((GunnerDummy) who).offTheStairs( to );
			for (int i = 0; i < 2; i++) TestGun.playAt( level.stepSound( to ), to, 0.8f, TestGun.SMALL_FALL, 0.95f + 0.05f * i );
		}
		if (all.isEmpty()) detach();
		else spend( TICK );
		return true;
	}

	private static final String ALL = "all";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		int[] flat = new int[all.size() * 3];
		for (int i = 0; i < flat.length; i++) flat[i] = all.get( i / 3 )[i % 3];
		bundle.put( ALL, flat );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		int[] flat = bundle.getIntArray( ALL );
		for (int i = 0; flat != null && i + 2 < flat.length; i += 3) all.add( new int[]{ flat[i], flat[i + 1], flat[i + 2] } );
	}
}
