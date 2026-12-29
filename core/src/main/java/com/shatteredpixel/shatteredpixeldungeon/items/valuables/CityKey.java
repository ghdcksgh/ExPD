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
package com.shatteredpixel.shatteredpixeldungeon.items.valuables;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.Locale;

public class CityKey extends Valuable {

	private static final ItemGrade RARE = ItemGrade.JANYEONG, RAREST = ItemGrade.JANGWANG;

	//in the order of the pictures (after CityFind's): the door in the map's data (BayData.LOCKS), how rare, worth in bundles of banknotes, how often it opens it: the better the room, the fewer times
	public enum Kind {
		BANK( "bank", RAREST, 60, 3 ),
		CLUB( "club", RARE, 20, 10 ),
		VILLA( "villa3", RARE, 25, 8 ),
		POLICE( "police", RARE, 40, 5 ),
		SERVER_ROOM( "it", RAREST, 60, 3 ),
		STUDY( "apt1", RARE, 25, 8 ),
		PHARMACY( "hospital", RARE, 40, 5 ),
		SUITE( "hotel", RARE, 30, 8 ),
		DEPOT_VAULT( "depot_vault", RARE, 45, 5 ),
		SEIZED( "seized", RAREST, 70, 3 ),
		CUSTOMS_CONTROL( "customs_control", RAREST, 70, 3 ),
		TANK_CONTROL( "tank_control", RARE, 25, 8 ),
		ARMOURY( "armoury", RAREST, 80, 3 ),
		SMUGGLERS( "smugglers", RARE, 45, 5 ),
		HARBOUR_CHIEF( "harbour_chief", RARE, 30, 8 );

		private final int worth;
		public final int uses;
		private final String door;
		private final ItemGrade grade;

		Kind( String door, ItemGrade grade, int worth, int uses ){
			this.uses = uses;
			this.door = door;
			this.grade = grade;
			this.worth = worth;
		}

		public static Kind of( String door ){
			for (Kind k : values()) if (k.door.equals( door )) return k;
			return null;
		}

		//a card held to a reader, no key
		public boolean card(){
			return this == SERVER_ROOM || this == CUSTOMS_CONTROL;
		}
	}

	private Kind kind;
	private int left;

	public CityKey() {
		this( Kind.CLUB );
	}

	public CityKey( Kind kind ) {
		set( kind );
		left = kind.uses;
	}

	public int left(){ return left; }

	public CityKey left( int left ){
		this.left = left;
		return this;
	}

	@Override
	public String status() { return left + "/" + kind.uses; }

	@Override
	public String[][] stats() { return new String[][]{ { Messages.get( CityKey.class, "stat_uses" ), Messages.get( CityKey.class, "value_uses", left, kind.uses ) } }; }

	private void set( Kind kind ){
		this.kind = kind;
		image = kind.compareTo( Kind.DEPOT_VAULT ) >= 0 ? ItemSpriteSheet.PORT_THINGS + 20 + kind.ordinal() - Kind.DEPOT_VAULT.ordinal() : ItemSpriteSheet.CITY_KEYS + kind.ordinal();
	}

	public Kind kind() {
		return kind;
	}

	@Override
	public ItemGrade grade() { return kind.grade; }

	@Override
	public int value() { return Math.max( 1, Math.round( kind.worth * (0.3f + 0.7f * left / kind.uses) ) ); }

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( CityKey.class, key() ); }

	@Override
	public String desc() { return Messages.get( CityKey.class, key() + "_desc" ); }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((CityKey) item).kind == kind;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();
		if (item != null){
			((CityKey) item).set( kind );
			((CityKey) item).left = left;
		}
		return item;
	}

	private static final String KIND = "kind", LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set( bundle.getEnum( KIND, Kind.class ) );
		left = bundle.contains( LEFT ) ? bundle.getInt( LEFT ) : kind.uses;
	}
}
