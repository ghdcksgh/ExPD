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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;

import java.util.HashMap;

public class Trial {

	public static final int SLICE = 0, MOVE_ON = 1, SIDEWAYS = 2, COVER = 3, AIM = 4, GRENADE = 5, ROOMS = 6;

	//is this room's rule the one being tried now, the new way
	private static boolean on( int room ){
		return Dungeon.level instanceof TrialLevel && ((TrialLevel) Dungeon.level).trying( room, true );
	}

	private static boolean game(){
		return Dungeon.level instanceof BayLevel;
	}

	//the muzzle rule is in the game already: here it can be taken out, to feel what it was before
	public static boolean oldMuzzle(){
		return Dungeon.level instanceof TrialLevel && (((TrialLevel) Dungeon.level).trying( SLICE, false ) || ((TrialLevel) Dungeon.level).trying( MOVE_ON, false ));
	}

	public static final float SWING = 25f;

	public static boolean swings(){ return game() || on( SLICE ) || on( MOVE_ON ); }

	public static final int BARE = 6, WITH_HEADSET = 8, HEAVIER = 2;

	public static final float MINDS_FOR = 4, CLOSE = 0.5f;

	public static float minds( GunnerDummy.Skill skill ){
		return !game() && !on( MOVE_ON ) ? 1f : GunnerDummy.Skill.between( skill.v, 0.35f, 0.65f, 1f );
	}

	//turns until one that takes him to be by another opening now turns its gun there
	public static float lookOver( GunnerDummy.Skill skill ){
		return GunnerDummy.Skill.between( skill.v, 3f, 2f, 0.5f );
	}

	//the cell someone at `at`, out of its sight, would come into its sight in first; -1: not tried here, in sight already, or none near
	private static final int NEAR = 12;

	public static int opening( GunnerDummy g, int at ){
		if (!game() && !on( MOVE_ON )) return -1;
		com.shatteredpixel.shatteredpixeldungeon.levels.Level l = Dungeon.level;
		if (at < 0 || com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( g.pos, at )) return -1;
		HashMap<Integer, Integer> far = new HashMap<>();
		java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
		far.put( at, 0 );
		next.add( at );
		while (!next.isEmpty()){
			int c = next.poll(), d = far.get( c );
			if (d >= NEAR) break;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int to = c + n;
				if (far.containsKey( to ) || !l.passable[to]) continue;
				if (com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( g.pos, to )) return to;
				far.put( to, d + 1 );
				next.add( to );
			}
		}
		return -1;
	}

	public static boolean close( int at, Char listener ){
		int kind = com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.STEP;
		return com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.steps( at, listener.pos, Math.round( CLOSE * hears( kind, listener ) ) ) >= 0;
	}

	public static int hears( int kind, Char listener ){
		//(in the game he hears theirs just as far)
		if (!(listener instanceof GunnerDummy ? game() || on( MOVE_ON ) : game() && listener == Dungeon.hero) || kind != com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.STEP && kind != com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.HEAVY) return 0;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind on = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.of( listener );
		return (on == null ? BARE : game() ? Math.round( BARE * on.reach ) : WITH_HEADSET)
				+ (kind == com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.HEAVY ? HEAVIER : 0)
				- (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.on( listener ) ? com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.HEAR_LOSS : 0);
	}

	public static boolean corners(){ return game() || on( SLICE ) || on( MOVE_ON ); }

	public static boolean shields(){ return on( COVER ); }

	public static boolean grenades(){ return on( GRENADE ); }

	public static boolean oldGrenades(){ return Dungeon.level instanceof TrialLevel && !on( GRENADE ); }

	//how far off him an enemy may aim (cells)
	public static float aimError( GunnerDummy.Skill skill ){
		if (!on( AIM )) return skill.aimError;
		return GunnerDummy.Skill.between( skill.v, 0.9f, 0.5f, 0.15f );
	}

	//---- moving sideways

	public static final float WALKED = 0.6f, ROLLED = 0.8f;
	//(sine of the angle between his step and the line of fire: a slanting step, 45 degrees, counts)
	private static final double ACROSS = 0.7;

	private static class Step { int from = -1, at = -1; float when = -999f; }
	private static final HashMap<Integer, Step> steps = new HashMap<>();

	public static void clear(){
		steps.clear();
	}

	//Tactics.moved
	public static void moved( Char ch ){
		if (!on( SIDEWAYS )) return;
		Step s = steps.get( ch.id() );
		if (s == null) steps.put( ch.id(), s = new Step() );
		s.from = s.at;
		s.at = ch.pos;
		s.when = Actor.now();
	}

	//how much wider the circle is of whoever shoots from `from` at him
	public static float sideways( int from, Char at ){
		if (at == null || !on( SIDEWAYS )) return 0;
		Step s = steps.get( at.id() );
		if (s == null || s.from < 0 || s.at != at.pos) return 0;
		//(his step is the turn before theirs; theirs may be a whole turn before his)
		if (Actor.now() - s.when > (at == Dungeon.hero ? 0.99f : 1.01f)) return 0;
		int w = Dungeon.level.width(), far = Dungeon.level.distance( s.from, s.at );
		if (far == 0 || far > 2) return 0;
		double mx = s.at % w - s.from % w, my = s.at / w - s.from / w, fx = at.pos % w - from % w, fy = at.pos / w - from / w;
		double len = Math.hypot( mx, my ) * Math.hypot( fx, fy );
		if (len == 0 || Math.abs( mx * fy - my * fx ) / len < ACROSS) return 0;
		return far == 2 ? ROLLED : WALKED;
	}
}
