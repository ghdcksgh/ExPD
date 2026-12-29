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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Material;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public abstract class PreservedFood extends Food {

	protected int servings = 1;

	{
		stackable = false;
		bones = false;
	}

	//how many it has when whole
	public int fullServings(){
		return 1;
	}

	public int servings(){
		return servings;
	}

	@Override
	protected void takeBite( Hero hero ) {
		if (servings > 1){
			servings--;
			updateQuickslot();
		} else {
			super.takeBite( hero );
		}
	}

	@Override
	public ItemGrade grade() {
		return ItemGrade.JANHAE;
	}

	@Override
	public Image gridIcon() {
		return Material.gridPicture( this );
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (fullServings() > 1) desc += "\n\n" + Messages.get( PreservedFood.class, "servings", servings );
		return desc;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();
		if (item != null) ((PreservedFood) item).servings = servings;
		return item;
	}

	private static final String SERVINGS = "servings";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( SERVINGS, servings );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		servings = bundle.getInt( SERVINGS );
	}
}
