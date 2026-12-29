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
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Fang;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.WolfEye;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.WolfMane;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WolfSprite;
import com.watabou.utils.Random;

public class Wolf extends Mob {

	{
		spriteClass = WolfSprite.class;

		HP = HT = 12;
		defenseSkill = 5;
		baseSpeed = 1.5f;

		EXP = 2;
		maxLvl = 8;

		SLEEPING = new Sleeping(){
			@Override
			protected float detectionChance( Char enemy ) {
				return 2f * super.detectionChance( enemy );
			}
		};
		WANDERING = new Wandering(){
			@Override
			protected float detectionChance( Char enemy ) {
				return 2f * super.detectionChance( enemy );
			}
		};
		state = SLEEPING;
	}

	@Override
	public void rollToDropLoot() {
		MobLoot.drop( this, Fang.class );
		MobLoot.drop( this, WolfMane.class );
		MobLoot.drop( this, WolfEye.class );
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 2, 5 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 11;
	}
}
