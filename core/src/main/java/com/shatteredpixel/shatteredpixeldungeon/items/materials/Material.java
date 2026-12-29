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
package com.shatteredpixel.shatteredpixeldungeon.items.materials;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;

public abstract class Material extends Item {

	{
		stackable = false;
	}

	@Override
	public ItemGrade grade() {
		return ItemGrade.JANHAE;
	}

	//multi-cell materials use their inventory picture from materials_inventory.png
	@Override
	public Image gridIcon() {
		return gridPicture( this );
	}

	//for anything whose picture is in that sheet; null for 1x1 things, whose own sprite will do.
	// The raid maps' materials and food have a sheet of their own: they fill the inside of their cells (18, 39 or 60 px), 1x1 ones too
	public static Image gridPicture( Item item ){
		if (item.image >= ItemSpriteSheet.BOARD){
			//(medicine: from the 50th on; what is found to sell, and keys: from the 75th)
			int i = item.image >= ItemSpriteSheet.LATE ? item.image - ItemSpriteSheet.LATE + 125 : item.image >= ItemSpriteSheet.CITY_FINDS ? item.image - ItemSpriteSheet.CITY_FINDS + 75 : item.image >= ItemSpriteSheet.MEDS ? item.image - ItemSpriteSheet.MEDS + 50 : item.image - ItemSpriteSheet.BOARD;
			return new Image( Assets.Sprites.GOODS_INV, i % 25 * 40, i / 25 * 61, item.gridW() * 21 - 3, item.gridH() * 21 - 3 );
		}
		if (item.gridW() * item.gridH() == 1) return null;
		int[] at = ItemSpriteSheet.gridPicture( item.image );
		return new Image( Assets.Sprites.MATERIALS_INV, at[0] * 32, at[1] * 32, item.gridW() * 16, item.gridH() * 16 );
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
