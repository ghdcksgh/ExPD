package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo45 extends Ammo {

	{
		image = ItemSpriteSheet.NEW_GUNS+31;
	}

	@Override public int roubles()       { return 130; }
	@Override public float penetration() { return 25; }
	@Override public float armorDamage() { return 0.36f; }
	@Override public int damage()        { return 9; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[0]; }
}
