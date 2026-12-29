package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762Mai extends Ammo762 {

	{
		image = ItemSpriteSheet.ROUNDS+10;
	}

	@Override public int roubles()       { return 2100; }
	@Override public float penetration() { return 58; }
	@Override public float armorDamage() { return 0.76f; }
	@Override public int damage()        { return 10; }
	@Override public float recoil()      { return 1.1f; }
	@Override public float circle()      { return 1.05f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[4]; }

	@Override public char tip()           { return 'R'; }
}
