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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CrystalLizardSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class CrystalLizard extends Mob {

	private static final float BLEED_CHANCE = 0.25f, BLEED_SHARE = 0.5f;
	private static final int BACK_OFF = 2;

	private int backOff = 0;

	{
		spriteClass = CrystalLizardSprite.class;

		HP = HT = 10;
		defenseSkill = 12;
		baseSpeed = 1.5f;

		EXP = 2;
		maxLvl = 10;

		HUNTING = new Hunting(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (backOff > 0 && enemyInFOV){
					backOff--;
					enemySeen = true;
					target = enemy.pos;
					int oldPos = pos;
					if (getFurther( enemy.pos )){
						spend( 1 / speed() );
						return moveSprite( oldPos, pos );
					}
				}
				backOff = 0; //nowhere to go: it fights on
				return super.act( enemyInFOV, justAlerted );
			}
		};
		state = SLEEPING;
	}

	@Override
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {
		backOff = BACK_OFF;
		return super.attack( enemy, dmgMulti, dmgBonus, accMulti );
	}

	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (damage > 0 && Random.Float() < BLEED_CHANCE) Buff.affect( enemy, Bleeding.class ).set( damage * BLEED_SHARE );
		return damage;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	private static final String BACK = "back_off";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( BACK, backOff );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		backOff = bundle.getInt( BACK );
	}
}
