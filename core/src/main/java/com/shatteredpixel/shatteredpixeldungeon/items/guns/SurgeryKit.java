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
package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Material;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class SurgeryKit extends Item {

	public static final String AC_OPERATE = "OPERATE";

	public static final int USES = 2;

	public int uses = USES;

	@Override
	public int value() { return Math.max( 1, Math.round( 40 * uses / (float) USES ) ); }

	{
		image = ItemSpriteSheet.SURGERY_KIT;
		defaultAction = AC_OPERATE;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_OPERATE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_OPERATE )){
			Blackout b = hero.buff( Blackout.class );
			if (b == null){
				GLog.i( Messages.get( this, "not_needed" ) );
				return;
			}
			if (hero.visibleEnemies() > 0){
				GLog.w( Messages.get( this, "enemy_near" ) );
				return;
			}
			if (b.done > 0) GLog.i( Messages.get( this, "resume", b.done, Blackout.SURGERY_TURNS ) );
			else GLog.i( Messages.get( this, "begin", Blackout.SURGERY_TURNS ) );
			hero.startSurgery( this );
		} else {
			super.execute( hero, action );
		}
	}

	@Override
	public int gridW() { return 2; }

	@Override
	public ItemGrade grade() { return ItemGrade.JANYEONG; }

	@Override
	public Image gridIcon() { return Material.gridPicture( this ); }

	//a surgery finished with it
	public void usedOnce( Hero hero ){
		uses--;
		if (uses <= 0){
			detach( hero.belongings.backpack );
			GLog.i( Messages.get( this, "used_up" ) );
		}
		updateQuickslot();
	}

	@Override
	public String status() {
		return uses + "/" + USES;
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", Blackout.SURGERY_TURNS, Blackout.AFTER_SURGERY, Blackout.STEP, Blackout.FLOOR, USES )
				+ "\n\n" + Messages.get( this, "left", uses, USES );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String USES_LEFT = "uses";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES_LEFT, uses );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		uses = bundle.getInt( USES_LEFT );
	}
}
