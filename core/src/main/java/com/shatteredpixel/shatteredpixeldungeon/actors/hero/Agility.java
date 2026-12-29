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
package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.HashSet;

public class Agility {

	private static final int ROLL = 5, CLIMB = 2;

	private static float points = 0;
	private static int raid = 0;
	//(each wall counts once in a raid)
	private static final HashSet<Integer> climbed = new HashSet<>();
	private static int grown = -1;

	public static void reset(){
		points = 0;
		raid = 0;
		climbed.clear();
		grown = -1;
	}

	public static int level(){ return Strength.level( points ); }

	public static void rolled( Hero hero ){ if (Load.on() && hero.visibleEnemies() > 0) raid += ROLL; }

	public static void climbed( int over ){ if (Load.on() && climbed.add( over )) raid += CLIMB; }

	//as with strength: all of it if he got out, half if he fell
	public static void raidOver( boolean out ){
		int was = level();
		float got = Math.min( Strength.RAID_MOST, raid );
		points += out ? got : got / 2;
		raid = 0;
		climbed.clear();
		if (level() > was && grown == -1) grown = was;
	}

	//(for the checks)
	public static void set( int level ){ points = Strength.pointsFor( level ); }

	//does this gun come to his hands without a turn
	public static boolean atOnce( TestGun gun ){
		return level() == Strength.MOST && gun.family() == TestGun.Family.PISTOL && Dungeon.hero != null && Dungeon.hero.belongings.gunSlot( gun ) == Belongings.HOLSTER;
	}

	public static String news(){
		int was = grown;
		grown = -1;
		return was == -1 || was >= level() ? null : Messages.get( Agility.class, "grew", was, level() );
	}

	private static final String POINTS = "agility", RAID = "agility_raid";

	public static void store( Bundle bundle ){
		bundle.put( POINTS, points );
		bundle.put( RAID, raid );
	}

	public static void restore( Bundle bundle ){
		reset();
		if (!bundle.contains( POINTS )) return;
		points = bundle.getFloat( POINTS );
		raid = bundle.getInt( RAID );
	}
}
