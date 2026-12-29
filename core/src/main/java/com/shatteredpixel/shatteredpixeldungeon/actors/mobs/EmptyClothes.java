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
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Cloth;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.GlowingThread;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.MinerTag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EmptyClothesSprite;
import com.watabou.utils.Random;

public class EmptyClothes extends Mob {

	private static final float DEFENSE = 0.10f;

	{
		spriteClass = EmptyClothesSprite.class;

		HP = HT = 20;
		defenseSkill = 1;
		baseSpeed = 0.5f;

		EXP = 3;
		maxLvl = 8;

		//there is no body inside to bleed or to poison
		properties.add( Property.INORGANIC );
	}

	@Override
	public void rollToDropLoot() {
		MobLoot.drop( this, Cloth.class );
		MobLoot.drop( this, MinerTag.class );
		MobLoot.drop( this, GlowingThread.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 3, 8 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 8;
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		return lowered( super.defenseProc( enemy, damage ), DEFENSE );
	}

	public static int lowered( int damage, float defense ){
		//the fraction is rolled, so that small hits are lowered by the right amount on average
		float left = damage * (1f - defense);
		int whole = (int)left;
		return whole + (Random.Float() < left - whole ? 1 : 0);
	}
}
