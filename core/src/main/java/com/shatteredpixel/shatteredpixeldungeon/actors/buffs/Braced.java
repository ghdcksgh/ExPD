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
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Extract Pixel Dungeon: ATLAS-50: for LONG turns he can carry half as much again, then for TIRED turns less than before (actors.hero.Load)
public class Braced extends FlavourBuff {

	public static final float LONG = 400f, TIRED = 100f;
	private static final float MORE = 1.5f, LESS = .8f;

	{
		type = buffType.POSITIVE;
		announced = false;
	}

	private boolean tired(){ return cooldown() <= TIRED; }

	public static float factor( Hero hero ){
		Braced b = hero.buff( Braced.class );
		return b == null ? 1f : b.tired() ? LESS : MORE;
	}

	@Override
	public int icon() { return BuffIndicator.UPGRADE; }

	@Override
	public void tintIcon( Image icon ) {
		if (tired()) icon.hardlight( .9f, .45f, .35f );
		else         icon.hardlight( 1f, .8f, .4f );
	}

	@Override
	public float iconFadePercent() {
		return tired() ? Math.max( 0, 1 - visualcooldown() / TIRED ) : Math.max( 0, 1 - (visualcooldown() - TIRED) / LONG );
	}

	@Override
	public String desc() {
		return tired() ? Messages.get( this, "tired", dispTurns( visualcooldown() ) ) : Messages.get( this, "desc", dispTurns( visualcooldown() - TIRED ) );
	}
}
