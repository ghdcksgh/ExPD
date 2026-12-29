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
package com.shatteredpixel.shatteredpixeldungeon.items.materials;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.Locale;

public class CityMaterial extends Material {

	private static final ItemGrade COMMON = ItemGrade.JANHAE, USUAL = ItemGrade.JANHEUN, RARE = ItemGrade.JANYEONG, RAREST = ItemGrade.JANGWANG;

	//in the order of the pictures (ItemSpriteSheet.BOARD on): add only at the end, with room left there
	public enum Kind {
		BOARD( 1, 3, COMMON, 2 ),
		NAIL_BOX( 1, 1, COMMON, 3 ),
		BOLTS( 1, 1, COMMON, 7 ),
		SCRAP_METAL( 1, 1, COMMON, 3 ),
		STEEL_PLATE( 2, 2, USUAL, 14 ),
		WATER_PIPE( 1, 2, USUAL, 4 ),
		RUBBER_HOSE( 2, 1, USUAL, 8 ),
		TILES( 2, 1, USUAL, 2 ),
		TOOL_SET( 2, 1, RARE, 24 ),
		WIRE( 1, 1, COMMON, 5 ),
		TAPE( 1, 1, USUAL, 2 ),
		LIGHT_BULB( 1, 1, USUAL, 6 ),
		FLUORESCENT_TUBE( 1, 3, USUAL, 8 ),
		BATTERIES( 1, 1, USUAL, 2 ),
		MOTOR( 2, 1, RARE, 30 ),
		CAR_BATTERY( 2, 1, RARE, 31 ),
		CIRCUIT_BOARD( 1, 1, RARE, 12 ),
		DIESEL_CAN( 2, 2, USUAL, 38 ),
		RUBBER_ROLLER( 1, 3, RARE, 16 ),
		BLACK_INK( 1, 1, RARE, 6 ),
		COLOUR_INK( 1, 1, RARE, 8 ),
		WATER_FILTER( 1, 2, RARE, 12 ),
		GLASS_BOTTLE( 1, 1, COMMON, 1 ),
		OLD_CLOTHES( 2, 1, COMMON, 1 ),
		BOTTLED_WATER( 1, 2, COMMON, 5 ),
		DETERGENT( 1, 2, USUAL, 5 ),
		ALCOHOL( 1, 1, USUAL, 6 ),
		GUNPOWDER( 1, 1, USUAL, 9 ),
		AETHER_CRYSTAL( 1, 1, RAREST, 125 ),
		BLACK_GLASS( 1, 1, RARE, 40 ),
		INHIBITOR( 1, 1, RAREST, 80 ),
		AETHER_METER( 1, 2, RARE, 45 ),
		HAZMAT_CLOTH( 2, 1, RARE, 16 ),
		LEAD_TYPE( 1, 1, RARE, 11 ),
		RICE( 1, 2, USUAL, 6 ),

		CLEAN_CLOTH( 1, 1, COMMON, 1 ),
		COOKING_OIL( 1, 1, COMMON, 5 ),
		SOAP( 1, 1, COMMON, 5 ),
		ANTISEPTIC( 1, 1, USUAL, 9 ),

		BEARINGS( 1, 1, USUAL, 12 ),
		GAUGE( 1, 1, USUAL, 24 ),
		REAGENT( 1, 1, USUAL, 18 ),
		LAB_SCALES( 2, 1, RARE, 35 ),
		MICROSCOPE( 1, 2, RARE, 85 ),
		CENTRIFUGE( 2, 2, RAREST, 190 ),
		PCR_MACHINE( 2, 2, RAREST, 230 );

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

	public CityMaterial() {
		this( Kind.BOARD );
	}

	public CityMaterial( Kind kind ) {
		set( kind );
	}

	private void set( Kind kind ){
		this.kind = kind;
		image = kind == Kind.PCR_MACHINE ? ItemSpriteSheet.PORT_THINGS + 27 : kind.ordinal() <= Kind.RICE.ordinal() ? ItemSpriteSheet.BOARD + kind.ordinal() : kind.ordinal() >= Kind.BEARINGS.ordinal() ? ItemSpriteSheet.PORT_THINGS + 1 + kind.ordinal() - Kind.BEARINGS.ordinal() : ItemSpriteSheet.MADE + kind.ordinal() - Kind.CLEAN_CLOTH.ordinal();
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

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( CityMaterial.class, key() ); }

	@Override
	public String desc() { return Messages.get( CityMaterial.class, key() + "_desc" ); }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((CityMaterial) item).kind == kind;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();
		if (item != null) ((CityMaterial) item).set( kind );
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
		set( bundle.getEnum( KIND, Kind.class ) );
	}
}
