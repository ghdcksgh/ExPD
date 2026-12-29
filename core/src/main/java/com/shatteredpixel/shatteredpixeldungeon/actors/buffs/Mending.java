/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Mending extends Buff {

	public static final int HEAD_COST = 3;

	//the body's most, without any surgery behind it (Hero)
	public static final int WHOLE = 40;

	public enum Kind {
		//turns, the body's share, the head's
		BANDAGE( 6, 3, 0, CityMedicine.Kind.BANDAGE ),
		MOSS( 10, 7, 1, CityMedicine.Kind.MOSS ),
		FOAM( 5, 7, 1, CityMedicine.Kind.FOAM ),
		VITA( 40, 21, 3, CityMedicine.Kind.VITA ),
		JOLT( 10, 27, 3, CityMedicine.Kind.JOLT ),
		DEW( 150, 35, 5, CityMedicine.Kind.DEW ),
		HALO( 10, 0, 9, CityMedicine.Kind.HALO );

		public final int turns, body, head;
		public final CityMedicine.Kind of;

		Kind( int turns, int body, int head, CityMedicine.Kind of ){
			this.turns = turns;
			this.body = body;
			this.head = head;
			this.of = of;
		}
	}

	private Kind kind = Kind.VITA;
	private int done = 0;
	//what is meant for the head and does not make 1 of its health yet
	private int waiting = 0;

	{
		type = buffType.POSITIVE;
		announced = false;
	}

	//gives ch these shares, both in the body's measure, at once; returns what waits to go to the head
	private static int give( Char ch, int body, int head ){
		int needBody = Blackout.down( ch ) ? 0 : Math.max( 0, ch.HT - ch.HP ), needHead = HeadWound.MAX - HeadWound.left( ch );
		if (needHead == 0){
			body += head;
			head = 0;
		}
		int b = Math.min( body, needBody );
		if (needHead > 0) head += body - b;
		int h = Math.min( head / HEAD_COST, needHead );
		head -= h * HEAD_COST;
		if (h > 0) HeadWound.heal( ch, h );
		//the head just made whole: what is left goes to the body
		if (h == needHead){
			b += Math.min( head, needBody - b );
			head = 0;
		}
		ch.HP += b;
		return head;
	}

	//RUSH-15: at once
	public static void heal( Char ch, int body ){
		int hp = ch.HP;
		give( ch, body, 0 );
		if (ch.sprite != null && ch.HP > hp) ch.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( ch.HP - hp ), FloatingText.HEALING );
	}

	//is there anything on ch it could heal
	public static boolean hurt( Char ch ){
		return HeadWound.left( ch ) < HeadWound.MAX || (!Blackout.down( ch ) && ch.HP < ch.HT);
	}

	public static void start( Char ch, Kind kind ){
		Mending m;
		if (kind.ordinal() <= Kind.FOAM.ordinal()) m = Buff.append( ch, Dressing.class );
		else {
			Class<? extends Mending> c = kind == Kind.HALO ? HeadMending.class : Mending.class;
			Mending old = ch.buff( c );
			//(the one before it is over, with what it costs)
			if (old != null) old.over();
			m = Buff.append( ch, c );
		}
		m.kind = kind;
		m.spend( TICK );
		BuffIndicator.refreshHero();
	}

	public static boolean working( Char ch, Kind kind ){
		Class<? extends Mending> c = kind == Kind.HALO ? HeadMending.class : Mending.class;
		Mending m = ch.buff( c );
		return m != null && m.kind == kind;
	}

	//what it has given by that turn, all of it and the body's share: evenly spread, so that DEW gives 1 every third turn
	private int allBy( int turn ){ return (kind.body + kind.head * HEAD_COST) * turn / kind.turns; }
	private int bodyBy( int turn ){ return allBy( turn ) * kind.body / (kind.body + kind.head * HEAD_COST); }

	private void over(){
		detach();
		if (kind == Kind.JOLT) Pain.hit( target );
	}

	//everything medicine does or that it is for, gone (RangeLevel)
	public static void clear( Char ch ){
		for (Buff b : ch.buffs( Mending.class )) b.detach();
		for (Class<? extends Buff> c : new Class[]{ Dulled.class, Steady.class, NarrowSight.class, Rush.class, Bleed.class, Numb.class }) Buff.detach( ch, c );
	}

	@Override
	public boolean act() {
		done++;
		int b = bodyBy( done ) - bodyBy( done - 1 );
		waiting = give( target, b, waiting + allBy( done ) - allBy( done - 1 ) - b );
		if (done >= kind.turns) over();
		else spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.HEALING;
	}

	@Override
	public void tintIcon( Image icon ) {
		switch (kind){
			case BANDAGE: case MOSS: case FOAM: icon.hardlight( 0.95f, 0.95f, 0.9f ); break;
			case VITA:  icon.hardlight( 0.5f, 1f, 0.4f ); break;
			case JOLT: icon.hardlight( 1f, 0.9f, 0.3f ); break;
			case DEW:  icon.hardlight( 0.4f, 0.7f, 1f ); break;
			case HALO: icon.hardlight( 1f, 0.6f, 0.75f ); break;
		}
	}

	@Override
	public float iconFadePercent() {
		return done / (float) kind.turns;
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( kind.turns - done );
	}

	@Override
	public String name() {
		return CityMedicine.nameOf( kind.of );
	}

	@Override
	public String desc() {
		return Messages.get( Mending.class, kind.name().toLowerCase( java.util.Locale.ENGLISH ), kind.turns - done );
	}

	private static final String KIND = "kind", DONE = "done", WAITING = "waiting";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( DONE, done );
		bundle.put( WAITING, waiting );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		kind = bundle.getEnum( KIND, Kind.class );
		done = bundle.getInt( DONE );
		waiting = bundle.getInt( WAITING );
	}
}
