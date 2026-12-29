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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Hideout;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;

public class RangeTarget extends TrainingDummy {

	{
		spriteClass = Unseen.class;
	}

	//0 paper, 1 steel, 2 a vest
	public int made = 0;

	public RangeTarget of( int row, int pos ){
		made = Hideout.level( Hideout.Facility.RANGE ) > 1 ? row : 0;
		this.pos = pos;
		return this;
	}

	@Override
	public String name() {
		return Messages.get( this, "name_" + made );
	}

	@Override
	public String description() {
		return Messages.get( this, "desc_" + made );
	}

	private Vest wears(){
		return made == 0 ? null : new Vest( made == 1 ? Vest.Kind.OLDGUARD_T2 : Vest.Kind.IRONBACK_S3 );
	}

	//(TestGun.hitBody, hitHead)
	public void shot( int dmg, Object src, Ammo round, boolean head ){
		Protection.fate = Protection.Fate.BARE;
		Vest vest = wears();
		if (vest != null && !(head && made == 2)) dmg = Protection.strike( vest, 0, dmg, round );
		boolean stopped = Protection.fate == Protection.Fate.STOPPED;
		if (vest != null) TestGun.playHitAt( pos, false, made == 1 || stopped, src instanceof TestGun );
		if (sprite == null) return;
		String s = Integer.toString( dmg );
		if (head) s = Messages.get( this, "head", s );
		if (Protection.fate != Protection.Fate.BARE) s = Messages.get( this, stopped ? "stopped" : "through", s );
		sprite.showStatus( stopped ? CharSprite.NEUTRAL : CharSprite.WARNING, s );
	}

	//nothing of its own to see
	public static class Unseen extends StatueSprite {
		@Override
		public void draw() {
		}
	}
}
