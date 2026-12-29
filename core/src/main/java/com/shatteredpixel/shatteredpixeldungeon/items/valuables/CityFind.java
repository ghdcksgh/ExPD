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

public class CityFind extends Valuable {

	private static final ItemGrade COMMON = ItemGrade.JANHAE, USUAL = ItemGrade.JANHEUN, RARE = ItemGrade.JANYEONG, RAREST = ItemGrade.JANGWANG;

	public enum Kind {
		PAPERS_1( 2, 1, RAREST, 900 ),
		RESEARCH_NOTES( 1, 1, RAREST, 125 ),
		PATROL_TABLE( 1, 1, USUAL, 20 ),
		VODKA( 1, 2, USUAL, 38 ),
		LUMEN_L10( 2, 1, USUAL, 25 ),
		SCARLET_K560( 2, 1, USUAL, 45 ),
		NOVA_N70( 2, 1, RARE, 95 ),
		STRATO_X80( 2, 1, RAREST, 190 ),
		MONOLITH_Z1( 2, 1, RAREST, 290 ),
		USB_STICK( 1, 1, USUAL, 26 ),
		SSD( 1, 1, RARE, 70 ),
		RADIO( 1, 2, RARE, 35 ),
		WHISKY( 1, 2, RARE, 75 ),
		COPY_PAPER( 2, 1, COMMON, 1 ),
		CALCULATOR( 1, 1, COMMON, 4 ),
		COOLING_FAN( 1, 1, COMMON, 5 ),
		TOURIST_MAP( 1, 1, COMMON, 2 ),
		LIGHTER( 1, 1, COMMON, 1 ),
		GOLD_COINS( 2, 1, RAREST, 260 ),
		SECRET_LEDGER( 1, 1, RARE, 70 ),
		DIAMOND_BRACELET( 2, 1, RARE, 140 ),
		SEIZED_DIAMOND( 1, 1, RAREST, 120 ),
		LAPTOP( 2, 1, RAREST, 230 ),
		POCKET_WATCH( 1, 1, RARE, 85 ),
		DEFIBRILLATOR( 2, 2, RAREST, 350 ),
		CIGARS( 2, 1, RARE, 95 ),
		WINE( 1, 2, RARE, 80 ),
		PAPERS_2( 2, 1, RAREST, 400 ),
		PAPERS_3( 2, 1, RAREST, 150 ),
		CIPHER_DEVICE( 2, 2, RAREST, 320 ),
		CONTROLLER( 2, 1, RARE, 110 ),
		ANTIQUE_VASE( 2, 2, RAREST, 200 ),
		SEXTANT( 2, 2, RAREST, 240 ),
		SHIP_RADIO( 1, 2, RARE, 55 ),
		COMPASS( 1, 1, RARE, 45 ),
		COFFEE_BEANS( 1, 2, USUAL, 26 ),
		SAFFRON( 1, 1, RARE, 70 ),
		SILVER_COIN( 1, 1, USUAL, 30 ),
		//(shown at the gate of the customs house, and kept there: PortLevel.pass)
		FORGED_PASS( 1, 1, RARE, 40 ),
		//(opens what has a seal on it: LootChest.openedBy)
		BOLT_CUTTER( 2, 1, USUAL, 24 );

		private final int w, h, worth;
		private final ItemGrade grade;

		Kind( int w, int h, ItemGrade grade, int worth ){
			this.w = w;
			this.h = h;
			this.grade = grade;
			this.worth = worth;
		}
	}

	private Kind kind;

	public CityFind() {
		this( Kind.LIGHTER );
	}

	public CityFind( Kind kind ) {
		set( kind );
	}

	private void set( Kind kind ){
		this.kind = kind;
		image = kind.compareTo( Kind.CIPHER_DEVICE ) >= 0 ? ItemSpriteSheet.PORT_THINGS + 9 + kind.ordinal() - Kind.CIPHER_DEVICE.ordinal() : ItemSpriteSheet.CITY_FINDS + (kind.compareTo( Kind.WINE ) >= 0 ? 34 + kind.ordinal() - Kind.WINE.ordinal() : kind.ordinal());
	}

	public Kind kind() {
		return kind;
	}

	@Override
	public int gridW() { return kind.w; }

	@Override
	public int gridH() { return kind.h; }

	@Override
	public ItemGrade grade() { return kind.grade; }

	@Override
	public int value() { return kind.worth; }

	private boolean card() { return kind.compareTo( Kind.LUMEN_L10 ) >= 0 && kind.compareTo( Kind.MONOLITH_Z1 ) <= 0; }

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( CityFind.class, key() ); }

	@Override
	public String desc() { return card() ? "" : Messages.get( CityFind.class, key() + "_desc" ); }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((CityFind) item).kind == kind;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();
		if (item != null) ((CityFind) item).set( kind );
		return item;
	}

	private static final String KIND = "kind";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set( named( bundle.getString( KIND ) ) );
	}

	private static Kind named( String name ){
		for (Kind k : Kind.values()) if (k.name().equals( name )) return k;
		switch (name){
			case "SECRET_PAPERS":   return Kind.PAPERS_3;
			case "PASSPORT":        return Kind.VODKA;
			case "STAMP_ALBUM":     return Kind.VODKA;
			case "GRAPHICS_CARD":
			case "HX_300":          return Kind.SCARLET_K560;
			case "HX_100":          return Kind.LUMEN_L10;
			case "HX_500":          return Kind.NOVA_N70;
			case "HX_700":          return Kind.STRATO_X80;
			case "HX_900":          return Kind.MONOLITH_Z1;
			case "BONDS":           return Kind.GOLD_COINS;
			case "PROTOTYPE_CHIP":  return Kind.LAPTOP;
			case "HANDBAG":         return Kind.CIGARS;
			case "STORAGE_DRIVE":   return Kind.SSD;
			case "SATELLITE_PHONE": return Kind.RADIO;
			default:                return Kind.LIGHTER;
		}
	}
}
