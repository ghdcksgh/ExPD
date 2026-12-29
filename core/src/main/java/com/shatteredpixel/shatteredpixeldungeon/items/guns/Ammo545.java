package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545 extends Ammo {

	{
		image = ItemSpriteSheet.NEW_GUNS+32;
	}

	@Override public int roubles()       { return 180; }
	@Override public float penetration() { return 28; }
	@Override public float armorDamage() { return 0.4f; }
	@Override public int damage()        { return 10; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }
}
