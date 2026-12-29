package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo556M995 extends Ammo556 {

	{
		image = ItemSpriteSheet.ROUNDS+9;
	}

	@Override public int roubles()       { return 2000; }
	@Override public float penetration() { return 53; }
	@Override public float armorDamage() { return 0.52f; }
	@Override public int damage()        { return 8; }
	@Override public float recoil()      { return 1.08f; }
	@Override public float circle()      { return 1.07f; }
	@Override public float bleeds()      { return 0.25f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[4]; }

	@Override public char tip()           { return 'R'; }
}
