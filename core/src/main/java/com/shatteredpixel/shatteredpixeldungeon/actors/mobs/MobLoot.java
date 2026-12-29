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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

class MobLoot {

	static float chance( ItemGrade grade ){
		switch (grade){
			case JANHAE:    return 0.40f;
			case JANHEUN:   return 0.20f;
			case JANYEONG:  return 0.05f;
			default:        return 0;
		}
	}

	static void drop( Mob mob, Class<? extends Item> what ){
		drop( mob, what, -1 );
	}

	//a chance below 0: by grade
	static void drop( Mob mob, Class<? extends Item> what, float chance ){
		Item item = Reflection.newInstance( what );
		if (item == null || Random.Float() >= (chance < 0 ? chance( item.rarity() ) : chance)) return;
		Dungeon.level.drop( item, mob.pos ).sprite.drop();
	}
}
