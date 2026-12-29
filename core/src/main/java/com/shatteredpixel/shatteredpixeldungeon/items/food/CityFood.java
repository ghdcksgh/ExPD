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
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Caffeine;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SugarRush;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Material;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.Locale;

public class CityFood extends Food {

	//in the order of the pictures (ItemSpriteSheet.CHOCOLATE_BAR on)
	public enum Kind {
		CHOCOLATE_BAR( 1, 2, 100, 1, ItemGrade.JANHAE, 4 ),
		JERKY( 1, 3, 100, 1, ItemGrade.JANHEUN, 8 ),
		CANNED_TUNA( 1, 2, 150, 2, ItemGrade.JANHAE, 7 ),
		CANNED_HAM( 1, 3, 150, 2, ItemGrade.JANHEUN, 10 ),
		NOODLES( 1, 2, 120, 2, ItemGrade.JANHAE, 6 ),
		COMBAT_RATION( 2, 4, 200, 3, ItemGrade.JANYEONG, 30 ),
		CANNED_COFFEE( 1, 1, 0, 1, ItemGrade.JANHEUN, 6 ),
		ENERGY_DRINK( 1, 1, 0, 1, ItemGrade.JANHEUN, 9 ),
		//made in the hideout's kitchen only (Hideout.Recipe); it heals a little too
		LUNCH_BOX( 1, 2, 200, 1, ItemGrade.JANHEUN, 11 );

		private final int w, uses, fills, turns;
		private final ItemGrade grade;
		private final int worth;

		Kind( int w, int uses, int fills, int turns, ItemGrade grade, int worth ){
			this.worth = worth;
			this.w = w;
			this.uses = uses;
			this.fills = fills;
			this.turns = turns;
			this.grade = grade;
		}
	}

	private Kind kind;
	private int left;

	{
		bones = false;
		stackable = false;
	}

	public CityFood() {
		this( Kind.CHOCOLATE_BAR );
	}

	public CityFood( Kind kind ) {
		set( kind );
		left = kind.uses;
	}

	private void set( Kind kind ){
		this.kind = kind;
		energy = kind.fills;
		image = kind == Kind.LUNCH_BOX ? ItemSpriteSheet.LUNCH_BOX : ItemSpriteSheet.CHOCOLATE_BAR + kind.ordinal();
	}

	public Kind kind() {
		return kind;
	}

	public int left() {
		return left;
	}

	public boolean whole() {
		return left == kind.uses;
	}

	//(a lunch box: body health each time)
	public static final int LUNCH_HEALS = 5;

	@Override
	protected void satisfy( Hero hero ) {
		super.satisfy( hero );
		if (kind == Kind.LUNCH_BOX) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mending.heal( hero, LUNCH_HEALS );
	}

	//(what is left of it stays where it lay)
	@Override
	protected void takeBite( Hero hero ) {
		com.shatteredpixel.shatteredpixeldungeon.Quests.ate();
		if (--left > 0) updateQuickslot();
		else super.takeBite( hero );
	}

	@Override
	public String status() {
		return kind.uses > 1 ? left + "/" + kind.uses : null;
	}

	private boolean drink(){
		return kind == Kind.CANNED_COFFEE || kind == Kind.ENERGY_DRINK;
	}

	@Override
	public String actionName( String action, Hero hero ) {
		return action.equals( AC_EAT ) && drink() ? Messages.get( this, "ac_drink" ) : super.actionName( action, hero );
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (!action.equals( AC_EAT ) || !drink()){
			super.execute( hero, action );
			return;
		}
		takeBite( hero );
		if (kind == Kind.CANNED_COFFEE) Buff.prolong( hero, Caffeine.class, Caffeine.DURATION );
		else SugarRush.drink( hero );
		GLog.i( Messages.get( this, key() + "_drunk" ) );
		Statistics.foodEaten++;
		hero.sprite.operate( hero.pos );
		hero.busy();
		eatSFX();
		hero.spend( eatingTime() );
	}

	@Override
	protected void eatSFX() {
		String s;
		switch (kind){
			case CHOCOLATE_BAR: default:         s = Assets.Sounds.EAT_CHOCOLATE; break;
			case JERKY:                          s = Assets.Sounds.EAT_JERKY; break;
			case CANNED_TUNA: case CANNED_HAM: case LUNCH_BOX: s = Assets.Sounds.EAT_CAN; break;
			case NOODLES:                        s = Assets.Sounds.EAT_NOODLES; break;
			case COMBAT_RATION:                  s = Assets.Sounds.EAT_RATION; break;
			case CANNED_COFFEE: case ENERGY_DRINK: s = Assets.Sounds.DRINK_CAN; break;
		}
		Sample.INSTANCE.play( s, 0.6f ); //his own
	}

	@Override
	protected float eatingTime() { return kind.turns; }

	@Override
	public int gridW() { return kind.w; }

	@Override
	public ItemGrade grade() { return kind.grade; }

	//(partly used up: worth less)
	@Override
	public int value() { return Math.max( 1, Math.round( kind.worth * left / (float) kind.uses ) ); }

	@Override
	public Image gridIcon() { return Material.gridPicture( this ); }

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( CityFood.class, key() ); }

	@Override
	public String desc() {
		String desc = Messages.get( CityFood.class, key() + "_desc" );
		return drink() ? desc : desc + "\n\n" + Messages.get( CityFood.class, "fills", Math.round( kind.fills * com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.SLOWER ), kind.turns ) + " " + Messages.get( CityFood.class, "left", left );
	}

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((CityFood) item).kind == kind;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();
		if (item != null) {
			((CityFood) item).set( kind );
			((CityFood) item).left = left;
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
