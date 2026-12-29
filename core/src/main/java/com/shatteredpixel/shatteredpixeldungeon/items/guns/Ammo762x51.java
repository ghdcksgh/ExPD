package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762x51 extends Ammo {

	{
		image = ItemSpriteSheet.NEW_GUNS+34;
	}

	@Override public int roubles()       { return 520; }
	@Override public float penetration() { return 43; }
	@Override public float armorDamage() { return 0.64f; }
	@Override public int damage()        { return 16; }
	@Override public float bleeds()      { return 0.35f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }
}
