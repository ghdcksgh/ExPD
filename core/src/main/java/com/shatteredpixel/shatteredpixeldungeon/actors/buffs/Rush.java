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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Rush extends Buff {

	public static final int TURNS = 60, AFTER = 15;
	public static final float UP = 0.8f, DOWN = 1.3f;

	private int left = TURNS + AFTER;

	{
		type = buffType.NEUTRAL;
		announced = false;
	}

	public static void inject( Char ch ){
		Buff.affect( ch, Rush.class ).left = TURNS + AFTER;
		BuffIndicator.refreshHero();
	}

	private boolean up(){
		return left > AFTER;
	}

	public static float spread( Char ch ){
		Rush r = ch == null ? null : ch.buff( Rush.class );
		return r == null ? 1f : r.up() ? UP : DOWN;
	}

	@Override
	public boolean act() {
		//(the turn it is given in is not counted)
		left--;
		if (left == AFTER) BuffIndicator.refreshHero();
		if (left <= 0) detach();
		else spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.TARGETED;
	}

	@Override
	public void tintIcon( Image icon ) {
		if (up()) icon.hardlight( 0.5f, 1f, 0.5f );
		else icon.hardlight( 1f, 0.45f, 0.35f );
	}

	@Override
	public float iconFadePercent() {
		return 1f - (up() ? (left - AFTER) / (float) TURNS : left / (float) AFTER);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( up() ? left - AFTER : left );
	}

	@Override
	public String desc() {
		return Messages.get( this, up() ? "up" : "down", up() ? left - AFTER : left );
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
	}
}
