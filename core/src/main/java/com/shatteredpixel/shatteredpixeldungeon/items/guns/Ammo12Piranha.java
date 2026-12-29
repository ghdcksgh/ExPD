package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Piranha extends Ammo12 {

	{
		image = ItemSpriteSheet.ROUNDS+14;
	}

	@Override public int roubles()       { return 320; }
	@Override public float penetration() { return 24; }
	@Override public float armorDamage() { return 0.22f; }
	@Override public int damage()        { return 3; }
	@Override public float recoil()      { return 1f; }
	@Override public float circle()      { return 1.05f; }
	@Override public float bleeds()      { return 0.4f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'V'; }
	@Override public int pellets()        { return 10; }
}
