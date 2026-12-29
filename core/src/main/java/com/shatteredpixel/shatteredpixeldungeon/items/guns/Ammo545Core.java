package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545Core extends Ammo545 {

	{
		image = ItemSpriteSheet.ROUNDS+5;
	}

	@Override public int roubles()       { return 1050; }
	@Override public float penetration() { return 42; }
	@Override public float armorDamage() { return 0.45f; }
	@Override public int damage()        { return 10; }
	@Override public float recoil()      { return 0.9f; }
	@Override public float circle()      { return 0.65f; }
	@Override public float bleeds()      { return 0.35f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[3]; }

	@Override public char tip()           { return 'W'; }
}
