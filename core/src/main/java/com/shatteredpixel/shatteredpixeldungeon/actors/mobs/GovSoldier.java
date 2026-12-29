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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset;
import com.shatteredpixel.shatteredpixeldungeon.items.CityLoot;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.*;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class GovSoldier extends Raider {

	//how many there are to look like (sprites/raiders/gov1.png .., art/tools/GovSoldiers.java)
	public static final int LOOKS = 4;
	private static final int LEASH = 25;

	public enum Unit {
		QUARANTINE;

		public String title(){ return Messages.get( GovSoldier.class, "unit_" + name().toLowerCase( java.util.Locale.ENGLISH ) ); }
	}

	private Unit unit = Unit.QUARANTINE;
	public Unit unit(){ return unit; }

	@Override
	protected String kindOfMan(){ return unit.name(); }

	private int place = -1; //where he stands
	private int[] posts = {};
	private boolean saw = false; //the intruder, himself

	@SuppressWarnings("unchecked")
	private static final Class<? extends MagGun>[] GUNS = new Class[]{ Mp5.class, Sks.class, Mp133.class, Glock17.class, Ak74m.class, Aks74u.class, M870.class, Mp153.class, Akm.class, M4a1.class, M1a.class, M700.class };
	private static final float[] ARMED = { 40, 15, 10, 6, 7, 6, 9, 3, 2, 2, .7f, .5f };

	private static final float[] VESTED = { 0, 34, 60, 6 }, HELMED = { 0, 38, 56, 6 };
	private static final int HARD_ROUNDS = 40;
	private static final float[] PACKED = { 80, 14, 0, 5, 0, 1, 0 };

	@Override
	protected int[] inGun(){ return new int[]{ 30, 70 }; }
	@Override
	protected int[] loose(){ return new int[]{ 8, 18 }; }

	//(always better than the raiders about there, and none a beginner)
	private static final int ABOVE = 12, LEAST = 60, MOST = 70, EARLY_ABOVE = 12, EARLY_LEAST = 45, EARLY_MOST = 60;

	private static final float[] ARMED_LATER = { 30, 12, 7, 2, 15, 11, 10, 5, 4, 5, 1.5f, 1 }, VESTED_LATER = { 0, 14, 58, 28 }, HELMED_LATER = { 0, 18, 56, 26 };

	public static GovSoldier create( int no, int house, int at, CityKey.Kind door, float way ){ return create( no, house, at, door, way, false ); }

	public static GovSoldier create( int no, int house, int at, CityKey.Kind door, float way, boolean later ){
		GovSoldier s = new GovSoldier();
		s.look = Raider.LOOKS + 1 + (no - 1) % LOOKS;
		s.pos = s.place = at;
		boolean early = !com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen;
		s.skill( Skill.of( Math.max( early ? EARLY_LEAST : LEAST, Math.min( early ? EARLY_MOST : MOST, Skill.at( way ).number() + (early ? EARLY_ABOVE : ABOVE) ) ) ) );
		s.give( (MagGun) CityLoot.dressed( Reflection.newInstance( GUNS[Random.chances( later ? ARMED_LATER : ARMED )] ), 28, true ) );
		s.giveEars( Random.Int( 100 ) < 25 ? 2 : Random.Int( 100 ) < 80 ? 1 : 0 );
		s.dress( later ? VESTED_LATER : VESTED, later ? HELMED_LATER : HELMED, CityLoot.PLATES_SOLDIER );
		if (Random.Int( 100 ) < HARD_ROUNDS) s.hardRounds();
		//(the rounds he has are for his own gun)
		for (com.shatteredpixel.shatteredpixeldungeon.items.Item i : CityLoot.issued( door )){
			for (int k = 0; k < 200 && !s.suits( i ); k++) i = CityLoot.ammo();
			if (s.suits( i )) s.bag().add( i );
		}
		s.medicine( 60, 60 );
		//(they carry nothing about: mostly only what is in their pockets)
		s.carry( PACKED );
		return s;
	}

	//---- his places

	//cells of the house from which one of its ways in is seen from a few steps off: {where, the way in} by turns, one for every way in, as far as there are any
	public static int[] posts( BayLevel l, int house ){
		if (house <= 0) return new int[0];
		ArrayList<Integer> gates = new ArrayList<>(), all = new ArrayList<>(), found = new ArrayList<>();
		for (int c = 0; c < BayLevel.CITY * l.width(); c++){
			if (l.house( c ) != house) continue;
			all.add( c );
			boolean gate = false;
			for (int n : PathFinder.NEIGHBOURS4) gate |= l.passable[c + n] && l.house( c + n ) != house;
			//(a wide one is one way in)
			for (int g : gates) if (l.distance( g, c ) <= 3) gate = false;
			if (gate) gates.add( c );
		}
		for (int g : gates){
			int best = -1;
			float bestIs = 0;
			for (int c : all){
				float d = l.trueDistance( c, g );
				if (d < 3 || d > 9 || l.solid[c] || !Tactics.los( c, g )) continue;
				//five or six cells off, behind something if there is anything
				float is = 10 - Math.abs( d - 5.5f ) + (Tactics.behindCover( g, c ) ? 4 : 0) + Random.Float();
				for (int i = 0; i < found.size(); i += 2) if (l.distance( found.get( i ), c ) < 3) is -= 8;
				if (is > bestIs){
					bestIs = is;
					best = c;
				}
			}
			if (best != -1){
				found.add( best );
				found.add( g );
			}
		}
		int[] p = new int[found.size()];
		for (int i = 0; i < p.length; i++) p[i] = found.get( i );
		return p;
	}

	public static int[] posts( BayLevel l, BayLevel.Floor f ){
		ArrayList<Integer> found = new ArrayList<>();
		for (BayLevel.Way w : BayLevel.WAYS){
			if (BayLevel.floorAt( w.foot ) != f) continue;
			boolean near = false;
			for (int i = 1; i < found.size(); i += 2) near |= l.distance( found.get( i ), w.foot ) <= 3;
			if (near) continue;
			boolean[] reach = Raider.reach( l, w.foot );
			int best = -1;
			float bestIs = 0;
			for (int y = f.y; y < f.y + f.h; y++) for (int x = f.x; x < f.x + f.w; x++){
				int c = BayLevel.cellOf( x, y );
				float d = l.trueDistance( c, w.foot );
				if (d < 3 || d > 9 || !Raider.standable( l, reach, c ) || !Tactics.los( c, w.foot )) continue;
				float is = 10 - Math.abs( d - 5.5f ) + (Tactics.behindCover( w.foot, c ) ? 4 : 0) + Random.Float();
				for (int i = 0; i < found.size(); i += 2) if (l.distance( found.get( i ), c ) < 3) is -= 8;
				if (is > bestIs){
					bestIs = is;
					best = c;
				}
			}
			if (best != -1){
				found.add( best );
				found.add( w.foot );
			}
		}
		int[] p = new int[found.size()];
		for (int i = 0; i < p.length; i++) p[i] = found.get( i );
		return p;
	}

	//where the k-th of them stands at first; -1: no room
	public static int free( BayLevel l, int house, int[] posts, int k ){
		if (posts.length > 0){
			int c = posts[(k * 2) % posts.length];
			if (k * 2 < posts.length && Actor.findChar( c ) == null && l.findMob( c ) == null) return c;
		}
		for (int tries = 0; tries < 4000; tries++){
			int c = Random.Int( BayLevel.CITY * l.width() );
			if (l.house( c ) != house || l.solid[c] || !l.passable[c] || l.heaps.get( c ) != null || l.findMob( c ) != null) continue;
			return c;
		}
		return -1;
	}

	//the house it is in (its number is only good for as long as no lock is opened, so it is not kept)
	private int home(){
		return ((BayLevel) Dungeon.level).house( place );
	}

	//he holds the floor he was put on
	private boolean inside( BayLevel l, int cell ){
		BayLevel.Floor f = BayLevel.floorAt( place );
		return BayLevel.floorAt( cell ) == f && (f != null || l.house( cell ) == home());
	}

	private int[] ownPosts( BayLevel l ){
		BayLevel.Floor f = BayLevel.floorAt( place );
		return f == null ? posts( l, home() ) : posts( l, f );
	}

	@Override
	protected boolean holds( int cell ){
		return Dungeon.level instanceof BayLevel && inside( (BayLevel) Dungeon.level, cell );
	}

	private int stands = 0;
	private PathFinder.Path to = null;

	@Override
	protected float idleTurn() {
		if (!(Dungeon.level instanceof BayLevel)) return TICK;
		BayLevel l = (BayLevel) Dungeon.level;
		saw = false;
		if (pos != place){
			if (to == null || to.isEmpty() || !l.adjacent( pos, to.getFirst() )) to = PathFinder.find( pos, place, l.passable );
			int next = to == null || to.isEmpty() ? -1 : to.getFirst();
			if (next == -1 || Actor.findChar( next ) != null || !l.passable[next]){
				to = null;
				//somebody stands there: here will do
				if (inside( l, pos ) && Random.Int( 3 ) == 0) place = pos;
				return TICK;
			}
			to.removeFirst();
			int from = pos;
			turn( next );
			move( next );
			moveSprite( from, pos );
			stands = 0;
			return TICK / speed();
		}
		if (stands == 0){
			//(long at a door, not long in the middle of a room)
			boolean door = false;
			before();
			for (int i = 0; i < posts.length; i += 2) door |= posts[i] == pos;
			stands = BayLevel.floorAt( place ) != null ? Random.IntRange( 8, 25 ) : door ? Random.IntRange( 20, 45 ) : Random.IntRange( 5, 12 );
			turn( before() );
		} else if (--stands == 0){
			//on to another of the places nobody stands at, or he only looks round
			if (posts.length == 0) posts = ownPosts( l );
			int k = posts.length == 0 ? -1 : 2 * Random.Int( posts.length / 2 );
			boolean taken = k == -1;
			for (Mob m : l.mobs) if (k != -1 && m != this && m instanceof GovSoldier && ((GovSoldier) m).place == posts[k]) taken = true;
			//(on another floor he is in its rooms more than at its stairs)
			boolean up = BayLevel.floorAt( place ) != null, room = up && Random.Int( 4 ) != 0;
			if (!taken && Random.Int( up ? 4 : 2 ) == 0) place = posts[k];
			else {
				//or a walk through the rooms: some cell inside not far off, and from there back to a door
				boolean[] reach = Raider.reach( l, pos );
				for (int tries = 0; tries < (up ? 200 : 60); tries++){
					int c = pos + Random.IntRange( -12, 12 ) + l.width() * Random.IntRange( -12, 12 );
					if (c < 0 || c >= l.length() || !inside( l, c ) || !Raider.standable( l, reach, c ) || room && tries < 150 && !l.inRoom( c )) continue;
					place = c;
					break;
				}
			}
		} else if (stands % 9 == 0) turn( stands % 18 == 0 ? before() : pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )] );
		return TICK;
	}

	//the way in he has before him
	private int before(){
		if (posts.length == 0 && Dungeon.level instanceof BayLevel) posts = ownPosts( (BayLevel) Dungeon.level );
		for (int i = 0; i < posts.length; i += 2) if (posts[i] == pos) return posts[i + 1];
		return pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
	}

	private void turn( int cell ){
		if (cell == pos) return;
		faceToward( cell );
		if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.turnTo( pos, cell );
	}

	//---- an intruder

	@Override
	protected void caughtSight() {
		saw = true;
	}

	private static final com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind[] NADES = com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.values();

	@Override
	protected com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind nadeKind(){
		return NADES[com.watabou.utils.Random.chances( new float[]{ 40, 15, 25, 20 } )];
	}

	@Override
	protected boolean act() {
		//too far from what he is to hold: back
		if (!atEase() && Dungeon.level.trueDistance( pos, place ) > LEASH && Tactics.exposedTo( Dungeon.hero.pos, pos ) == 0) forget();
		return super.act();
	}

	//one who only heard something stays at his door
	@Override
	protected boolean hunts() {
		return saw && super.hunts();
	}

	//(up and down the stairs nobody goes after him: they hold the ground floor)
	@Override
	public boolean follows() {
		return false;
	}

	@Override
	protected boolean comesUp() {
		return false;
	}

	@Override
	public void forget() {
		super.forget();
		saw = false;
		to = null;
		stands = 0;
	}

	@Override
	public String name() {
		return Messages.get( GovSoldier.class, "name" );
	}

	@Override
	public String description() {
		return Messages.get( GovSoldier.class, "desc", unit.title(), gun().name() );
	}

	private static final int LOOKS_BEFORE = 20;
	private static final String PLACE = "place", SAW = "saw", LOOKED = "looked";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PLACE, place );
		bundle.put( "unit", unit );
		bundle.put( SAW, saw );
		bundle.put( LOOKED, true );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( "unit" )) unit = bundle.getEnum( "unit", Unit.class );
		place = bundle.getInt( PLACE );
		saw = bundle.getBoolean( SAW );
		//(saved when there were twenty looks of raiders before theirs)
		if (look <= LOOKS_BEFORE + LOOKS && !bundle.contains( LOOKED )) look += Raider.LOOKS - LOOKS_BEFORE;
	}
}
