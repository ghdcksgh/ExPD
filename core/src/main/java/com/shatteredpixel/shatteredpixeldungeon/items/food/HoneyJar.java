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
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class HoneyJar extends PreservedFood {

	{
		image = ItemSpriteSheet.HONEY_JAR;
		energy = 50;
		servings = fullServings();
	}

	@Override
	public int fullServings() { return 3; }

	@Override
	public ItemGrade grade() { return ItemGrade.JANHEUN; }

	//a little regeneration with every serving: 1 HP a turn
	@Override
	protected void satisfy( Hero hero ) {
		super.satisfy( hero );
		Buff.affect( hero, Healing.class ).setHeal( HEAL, 0, 1 );
	}

	private static final int HEAL = 5;
}
