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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Extract Pixel Dungeon: the M7290 went off before his eyes (GrenadeAim.explode). The hero sees SIGHT cells round (Level.updateFieldOfView, Tactics.sightOf); an enemy neither sees nor shoots, and stands where it is (GunnerDummy.act)
public class Dazzled extends FlavourBuff {

	public static final int SIGHT = 2;
	private float most = 3;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public static boolean on( Char ch ){
		return ch != null && ch.buff( Dazzled.class ) != null;
	}

	public static void hit( Char ch, float turns ){
		Dazzled d = Buff.affect( ch, Dazzled.class );
		d.most = Math.max( turns, d.cooldown() );
		d.spend( Math.max( 0, turns - d.cooldown() ) );
		if (ch == Dungeon.hero) Dungeon.observe();
	}

	@Override
	public void detach() {
		super.detach();
		if (target == Dungeon.hero) Dungeon.observe();
	}

	@Override
	public int icon() {
		return BuffIndicator.BLINDNESS;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 1f, 1f, 0.8f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (most - visualcooldown()) / most );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", SIGHT, dispTurns() );
	}
}
