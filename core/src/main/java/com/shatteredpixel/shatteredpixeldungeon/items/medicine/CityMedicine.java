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

package com.shatteredpixel.shatteredpixeldungeon.items.medicine;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Braced;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dulled;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mending;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.NarrowSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Numb;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Rush;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Steady;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Material;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Locale;

public class CityMedicine extends Item {

	public static final String AC_USE = "USE";

	//in the order of the pictures (ItemSpriteSheet.MEDS on), the surgery kit's left out
	public enum Kind {
		//cells high, turns it takes, uses, grade
		BANDAGE( 1, 2, 1, ItemGrade.JANHAE, 2 ),
		MOSS( 1, 2, 3, ItemGrade.JANHEUN, 12 ),
		FOAM( 2, 1, 4, ItemGrade.JANYEONG, 30 ),
		ASPIRIN( 1, 1, 2, ItemGrade.JANHAE, 9 ),
		TRAMADOL( 1, 1, 2, ItemGrade.JANHEUN, 25 ),
		VITA( 1, 1, 1, ItemGrade.JANHEUN, 42 ),
		JOLT( 1, 1, 1, ItemGrade.JANYEONG, 40 ),
		DEW( 1, 1, 1, ItemGrade.JANYEONG, 25 ),
		HALO( 1, 1, 1, ItemGrade.JANYEONG, 25 ),
		RESET( 1, 1, 1, ItemGrade.JANYEONG, 30 ),
		ATLAS( 1, 1, 1, ItemGrade.JANYEONG, 50 ),
		MED_M( 1, 1, 1, ItemGrade.JANYEONG, 50 ),
		RUSH( 1, 1, 1, ItemGrade.JANYEONG, 30 );

		private final int h, turns, uses;
		private final ItemGrade grade;
		private final int worth;

		Kind( int h, int turns, int uses, ItemGrade grade, int worth ){
			this.worth = worth;
			this.h = h;
			this.turns = turns;
			this.uses = uses;
			this.grade = grade;
		}
	}

	//RESET-8: how much of the body's most it gives back. MED-M: how long. RUSH-15: what it heals at once
	public static final int RESTORED = 8, LONG = 500, AT_ONCE = 6;

	public static final int BANDAGES = 3;

	private Kind kind;
	private int left;

	{
		bones = false;
	}

	public CityMedicine() {
		this( Kind.BANDAGE );
	}

	public CityMedicine( Kind kind ) {
		set( kind );
		left = kind.uses;
	}

	private void set( Kind kind ){
		this.kind = kind;
		stackable = kind == Kind.BANDAGE;
		//(the surgery kit's picture is the fourth)
		image = ItemSpriteSheet.MEDS + kind.ordinal() + (kind.ordinal() > Kind.FOAM.ordinal() ? 1 : 0);
		defaultAction = AC_USE;
	}

	public Kind kind() {
		return kind;
	}

	public int left() {
		return left;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_USE );
		return actions;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		if (!action.equals( AC_USE )) return super.actionName( action, hero );
		switch (kind){
			case BANDAGE:                 return Messages.get( CityMedicine.class, "ac_wrap" );
			case MOSS:                    return Messages.get( CityMedicine.class, "ac_apply" );
			case FOAM:                    return Messages.get( CityMedicine.class, "ac_spray" );
			case ASPIRIN: case TRAMADOL:  return Messages.get( CityMedicine.class, "ac_take" );
			default:                      return Messages.get( CityMedicine.class, "ac_inject" );
		}
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (!action.equals( AC_USE )){
			super.execute( hero, action );
			return;
		}
		String no = useless( hero );
		if (no != null){
			GLog.i( Messages.get( CityMedicine.class, no ) );
			return;
		}
		work( hero );
		sound();
		if (--left <= 0){
			//the next one of the pile is a whole one
			if (quantity > 1) left = kind.uses;
			detach( hero.belongings.backpack );
		}
		updateQuickslot();
		hero.sprite.operate( hero.pos );
		hero.busy();
		BuffIndicator.refreshHero();
		hero.spend( kind.turns );
	}

	private String useless( Hero hero ){
		switch (kind){
			case RESET:
				return hero.HT < Mending.WHOLE ? null : "not_reduced";
			default:
				return null;
		}
	}

	private void sound(){
		String s;
		switch (kind){
			case BANDAGE:            s = Assets.Sounds.USE_BANDAGE; break;
			case MOSS:               s = Assets.Sounds.USE_MOSS; break;
			case FOAM:               s = Assets.Sounds.USE_FOAM; break;
			case ASPIRIN:            s = Assets.Sounds.USE_ASPIRIN; break;
			case TRAMADOL:           s = Assets.Sounds.USE_TRAMADOL; break;
			default:                 s = Assets.Sounds.USE_INJECTOR; break;
		}
		Sample.INSTANCE.play( s, 0.6f ); //his own
	}

	private void work( Hero hero ){
		switch (kind){
			case BANDAGE: dress( hero, Mending.Kind.BANDAGE ); break;
			case MOSS:    dress( hero, Mending.Kind.MOSS ); break;
			case FOAM:    dress( hero, Mending.Kind.FOAM ); break;
			case ASPIRIN:  Buff.prolong( hero, Dulled.class, Dulled.DURATION ); break;
			case TRAMADOL: Buff.prolong( hero, Numb.class, Numb.DURATION ); break;
			case VITA: Mending.start( hero, Mending.Kind.VITA ); break;
			case JOLT: Mending.start( hero, Mending.Kind.JOLT ); break;
			case DEW:  Mending.start( hero, Mending.Kind.DEW ); break;
			case HALO:
				Mending.start( hero, Mending.Kind.HALO );
				Buff.prolong( hero, NarrowSight.class, NarrowSight.DURATION );
				break;
			case RESET:
				hero.HT = Math.min( Mending.WHOLE, hero.HT + RESTORED );
				Pain.hit( hero );
				break;
			case MED_M:
				Buff.prolong( hero, Numb.class, LONG );
				Buff.prolong( hero, Steady.class, Steady.DURATION );
				break;
			case ATLAS:
				if (hero.buff( Braced.class ) != null) hero.buff( Braced.class ).detach();
				Buff.affect( hero, Braced.class, Braced.LONG + Braced.TIRED );
				break;
			case RUSH:
				Mending.heal( hero, AT_ONCE );
				Rush.inject( hero );
				break;
		}
	}

	private static void dress( Hero hero, Mending.Kind with ){
		if (Bleed.stop( hero )) GLog.p( Messages.get( Bleed.class, "stopped" ) );
		Mending.start( hero, with );
	}

	@Override
	public String status() {
		return kind.uses > 1 ? left + "/" + kind.uses : super.status();
	}

	@Override
	public int gridH() { return kind.h; }

	@Override
	public ItemGrade grade() { return kind.grade; }

	//(partly used up: worth less)
	@Override
	public int value() { return quantity * Math.max( 1, Math.round( kind.worth * left / (float) kind.uses ) ); }

	@Override
	public Image gridIcon() { return Material.gridPicture( this ); }

	private static String key( Kind kind ) { return kind.name().toLowerCase( Locale.ENGLISH ); }

	public static String nameOf( Kind kind ) { return Messages.get( CityMedicine.class, key( kind ) ); }

	@Override
	public String name() { return nameOf( kind ); }

	@Override
	public String desc() {
		String desc = Messages.get( CityMedicine.class, key( kind ) + "_desc" );
		desc += "\n\n" + Messages.get( CityMedicine.class, "turns", kind.turns );
		return kind.uses > 1 ? desc + " " + Messages.get( CityMedicine.class, "left", left ) : desc;
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((CityMedicine) item).kind == kind && (!stackable || quantity + item.quantity() <= BANDAGES);
	}

	@Override
	public boolean pilesWith( Item item ) {
		return stackable && item instanceof CityMedicine && ((CityMedicine) item).kind == kind;
	}

	@Override
	public int pileMax() { return BANDAGES; }

	//picked up: fills the piles he has first, then takes a cell of its own. With no room for all of it, the rest stays where it was (false)
	@Override
	public boolean collect( com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag container ) {
		if (stackable && !container.items.contains( this )){
			for (Item i : container){
				if (i == this || !pilesWith( i )) continue;
				int move = Math.min( quantity, BANDAGES - i.quantity() );
				if (move <= 0) continue;
				i.quantity( i.quantity() + move );
				quantity -= move;
				if (quantity == 0) break;
			}
		}
		return quantity == 0 || super.collect( container );
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();
		if (item != null){
			((CityMedicine) item).set( kind );
			((CityMedicine) item).left = left;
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
		left = bundle.getInt( LEFT );
	}
}
