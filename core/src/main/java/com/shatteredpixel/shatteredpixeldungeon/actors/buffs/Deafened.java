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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Extract Pixel Dungeon: his ears ring from a grenade that went off near (GrenadeAim.explode). Steps, magazines and pins are not heard at all, gunshots only half as far (SoundCloud.reach); all the hero hears is dull (TestGun.playFrom)
public class Deafened extends FlavourBuff {

	public static final float DULL = 0.25f;
	private float most = 3;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public static boolean on( Char ch ){
		return ch != null && ch.buff( Deafened.class ) != null;
	}

	public static void hit( Char ch, float turns ){
		Deafened d = Buff.affect( ch, Deafened.class );
		d.most = Math.max( turns, d.cooldown() );
		d.spend( Math.max( 0, turns - d.cooldown() ) );
	}

	@Override
	public int icon() {
		return BuffIndicator.VERTIGO;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 0.6f, 0.8f, 1f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (most - visualcooldown()) / most );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", dispTurns() );
	}
}
