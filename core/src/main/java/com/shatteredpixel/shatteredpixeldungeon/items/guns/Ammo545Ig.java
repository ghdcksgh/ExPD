package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545Ig extends Ammo545 {

	{
		image = ItemSpriteSheet.ROUNDS+6;
	}

	@Override public int roubles()       { return 1900; }
	@Override public float penetration() { return 62; }
	@Override public float armorDamage() { return 0.59f; }
	@Override public int damage()        { return 7; }
	@Override public float recoil()      { return 1.15f; }
	@Override public float circle()      { return 1.05f; }
	@Override public float bleeds()      { return 0.2f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[4]; }

	@Override public char tip()           { return 'R'; }
}
