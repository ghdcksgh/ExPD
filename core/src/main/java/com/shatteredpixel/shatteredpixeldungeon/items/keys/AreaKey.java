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

package com.shatteredpixel.shatteredpixeldungeon.items.keys;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

//Extract Pixel Dungeon: a key named after a village area. It opens the locked door of the matching key room
// (Level.keyForDoor). Unlike SPD's keys it is a normal 1x1 inventory item that can be carried out of
// the raid and used again on later maps, but it wears out: each door opened uses up one use, and the
// key breaks when none are left. The uses left are shown at the top-right of its slot.
public abstract class AreaKey extends Item {

	{
		stackable = false;
		unique = true;
	}

	public int uses = maxUses();

	public abstract int maxUses();

	@Override
	public String status() {
		return Integer.toString(uses);
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + Messages.get(AreaKey.class, "uses", uses, maxUses());
	}

	//called after the hero opened a door with this key
	public void useOnce( Hero hero ) {
		uses--;
		if (uses <= 0) {
			detachAll( hero.belongings.backpack );
			GLog.w( Messages.get(AreaKey.class, "broke", name()) );
		} else {
			GLog.i( Messages.get(AreaKey.class, "used", name(), uses) );
		}
		updateQuickslot();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String USES = "uses";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES, uses );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		uses = bundle.getInt( USES );
	}

	public static class VillageHall extends AreaKey {
		{ image = ItemSpriteSheet.VILLAGE_HALL_KEY; }
		@Override public int maxUses() { return 5; }
		@Override public ItemGrade grade() { return ItemGrade.JANHAE; }
	}

	public static class Smithy extends AreaKey {
		{ image = ItemSpriteSheet.SMITHY_KEY; }
		@Override public int maxUses() { return 4; }
		@Override public ItemGrade grade() { return ItemGrade.JANHEUN; }
	}

	public static class HerbStore extends AreaKey {
		{ image = ItemSpriteSheet.HERB_STORE_KEY; }
		@Override public int maxUses() { return 4; }
		@Override public ItemGrade grade() { return ItemGrade.JANHAE; }
	}

	public static class GuildOffice extends AreaKey {
		{ image = ItemSpriteSheet.GUILD_OFFICE_KEY; }
		@Override public int maxUses() { return 3; }
		@Override public ItemGrade grade() { return ItemGrade.JANYEONG; }
	}

	public static class Sluice extends AreaKey {
		{ image = ItemSpriteSheet.SLUICE_KEY; }
		@Override public int maxUses() { return 3; }
		@Override public ItemGrade grade() { return ItemGrade.JANYEONG; }
	}
}
