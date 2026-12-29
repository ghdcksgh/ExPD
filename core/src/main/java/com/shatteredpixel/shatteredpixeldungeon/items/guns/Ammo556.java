package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo556 extends Ammo {

	{
		image = ItemSpriteSheet.NEW_GUNS+33;
	}

	@Override public int roubles()       { return 240; }
	@Override public float penetration() { return 31; }
	@Override public float armorDamage() { return 0.37f; }
	@Override public int damage()        { return 10; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }
}
