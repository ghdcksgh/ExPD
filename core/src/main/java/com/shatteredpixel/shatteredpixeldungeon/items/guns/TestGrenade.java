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

package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Material;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RangeLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.TrialLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeAim;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.Locale;

public class TestGrenade extends Item {

	//(what the old rule of the trial hall did: 25 beside it, 8 one cell farther)
	public static final int BLAST_NEAR = 25, BLAST_FAR = 8;

	public enum Kind {
		M67( 6, 12, 2, 0.4f, 12, ItemGrade.JANYEONG ),
		V40( 7, 15, 2, 0.14f, 10, ItemGrade.JANYEONG ),
		M7290( 6, 12, 1, 0.42f, 9, ItemGrade.JANHEUN ),
		M18( 6, 12, 1, 0.54f, 7, ItemGrade.JANHEUN );

		public final int near, far, turns, worth;
		public final float kilos;
		private final ItemGrade grade;

		Kind( int near, int far, int turns, float kilos, int worth, ItemGrade grade ){
			this.near = near;
			this.far = far;
			this.turns = turns;
			this.kilos = kilos;
			this.worth = worth;
			this.grade = grade;
		}

		//does it kill
		public boolean kills(){ return this == M67 || this == V40; }

		//how far one with this much strength throws it (whole cells)
		public int reach( int strength ){ return near + (far - near) * strength / Strength.MOST; }

		//its picture as it lies on the floor, and as it flies
		public int image(){ return ItemSpriteSheet.LATE + ordinal(); }
	}

	private Kind kind;

	{
		defaultAction = AC_THROW;
		//(each takes a cell of its own)
		stackable = false;
		set( Kind.M67 );
	}

	public TestGrenade(){}

	public TestGrenade( Kind kind ){ set( kind ); }

	private void set( Kind kind ){
		this.kind = kind;
		image = kind.image();
	}

	public Kind kind(){ return kind; }

	//how far he throws it now
	public float reach(){ return kind.reach( Strength.level() ); }

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_THROW ) && Dungeon.level instanceof HideoutLevel){
			GLog.w( Messages.get( HideoutLevel.class, "not_here" ) );
		} else if (action.equals( AC_THROW )){
			curUser = hero;
			curItem = this;
			GameScene.selectCell( new GrenadeAim( this ) );
		} else {
			super.execute( hero, action );
		}
	}

	//it has left his hand
	public void gone( Hero hero ){
		if (Dungeon.level instanceof RangeLevel || Dungeon.level instanceof TrialLevel) return;
		detachAll( hero.belongings.backpack );
		updateQuickslot();
	}

	@Override
	public Image gridIcon() { return Material.gridPicture( this ); }

	@Override
	public ItemGrade grade() { return kind.grade; }

	@Override
	public int value() { return kind.worth; }

	private String key() { return kind.name().toLowerCase( Locale.ENGLISH ); }

	@Override
	public String name() { return Messages.get( TestGrenade.class, key() ); }

	@Override
	public String desc() { return Messages.get( TestGrenade.class, key() + "_desc" ); }

	@Override
	public String[][] stats() {
		String[][] all = new String[kind.kills() ? 5 : 4][];
		all[0] = new String[]{ Messages.get( TestGrenade.class, "stat_reach" ), Messages.get( TestGrenade.class, "cells", (int) reach() ) };
		all[1] = new String[]{ Messages.get( TestGrenade.class, "stat_turns" ), Messages.get( TestGrenade.class, "turns", kind.turns ) };
		String[] what = kind.kills() ? new String[]{ "dead", "pieces", "deaf" } : kind == Kind.M7290 ? new String[]{ "blind", "deaf_near" } : new String[]{ "smoke", "lasts" };
		for (int i = 0; i < what.length; i++) all[2 + i] = new String[]{ Messages.get( TestGrenade.class, "stat_" + what[i] ), Messages.get( TestGrenade.class, key() + "_" + what[i] ) };
		return all;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((TestGrenade) item).kind == kind;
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
		set( bundle.contains( KIND ) ? bundle.getEnum( KIND, Kind.class ) : Kind.M67 );
		//(those of saves from before lay five in one cell)
		quantity = 1;
	}
}
