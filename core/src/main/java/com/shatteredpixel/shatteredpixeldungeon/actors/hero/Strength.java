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

import com.watabou.utils.Bundle;

public class Strength {

	public static final int MOST = 10;
	//points for the first level, and so many more for each after it: 750 in all
	private static final int FIRST = 30, MORE = 10;
	//getting out with the pack more than two thirds full; a turn in which he hit somebody; at the most in one raid
	public static final int FULL_PACK = 15, HIT = 1, RAID_MOST = 60;

	private static float points = 0;
	//this raid's, counted in only when it is over
	private static int raid = 0;
	private static float hitAt = -1;

	public static void reset(){
		points = 0;
		raid = 0;
		hitAt = -1;
	}

	public static int level(){ return level( points ); }

	static float pointsFor( int level ){
		float p = 0;
		for (int l = 0; l < level; l++) p += FIRST + MORE * l;
		return p;
	}

	static int level( float p ){
		int l = 0;
		while (l < MOST && p >= FIRST + MORE * l){
			p -= FIRST + MORE * l;
			l++;
		}
		return l;
	}

	//how far on the way to the next level, 0 to 1
	public static float part(){
		float p = points;
		for (int l = 0; l < level(); l++) p -= FIRST + MORE * l;
		return level() == MOST ? 1 : p / (FIRST + MORE * level());
	}

	//one of his rounds hit somebody (one point a turn)
	public static void hit(){
		if (!Load.on()) return;
		float now = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.now();
		if (now == hitAt) return;
		hitAt = now;
		raid += HIT;
	}

	//the raid is over: all of it if he got out, half if he fell. true: he is a level stronger
	public static boolean raidOver( boolean out, boolean fullPack ){
		int was = level();
		float got = Math.min( RAID_MOST, raid + (out && fullPack ? FULL_PACK : 0) );
		points += out ? got : got / 2;
		raid = 0;
		hitAt = -1;
		if (level() > was) grew( was );
		return level() > was;
	}

	//(for the checks)
	public static void set( int level ){
		points = 0;
		for (int l = 0; l < level; l++) points += FIRST + MORE * l;
	}

	//how far a gun climbs in his hands: 8% less with the highest level
	public static float climb(){ return 1f - .08f * level() / MOST; }

	//told when he is home
	private static int grown = -1;
	static void grew( int was ){ if (grown == -1) grown = was; }
	public static String news(){
		int was = grown;
		grown = -1;
		return was == -1 || was >= level() ? null : com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( Strength.class, "grew", was, level() );
	}

	private static final String POINTS = "strength", RAID = "strength_raid";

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
