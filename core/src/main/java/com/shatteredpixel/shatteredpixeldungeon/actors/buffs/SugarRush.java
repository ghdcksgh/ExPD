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
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//Extract Pixel Dungeon: an energy drink: he moves FASTER times as fast for a while (Char.speed), and is hungrier once it wears off, by COSTS turns for each can
public class SugarRush extends FlavourBuff {

	public static final float DURATION = 10f, FASTER = 2f;
	public static final int COSTS = 50;

	private int cans = 0;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	public static void drink( Hero hero ){
		SugarRush r = Buff.prolong( hero, SugarRush.class, DURATION );
		r.cans++;
	}

	@Override
	public boolean act() {
		Hunger hunger = target.buff( Hunger.class );
		if (hunger != null) hunger.affectHunger( -COSTS * cans / Hunger.SLOWER );
		return super.act();
	}

	@Override
	public int icon() {
		return BuffIndicator.HASTE;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.7f, 0.9f, 0.3f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (DURATION - visualcooldown()) / DURATION );
	}

	private static final String CANS = "cans";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CANS, cans );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		cans = bundle.getInt( CANS );
	}
}
