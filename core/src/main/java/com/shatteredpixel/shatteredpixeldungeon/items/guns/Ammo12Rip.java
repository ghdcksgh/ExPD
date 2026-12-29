package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Rip extends Ammo12 {

	{
		image = ItemSpriteSheet.ROUNDS+16;
	}

	@Override public int roubles()       { return 700; }
	@Override public float penetration() { return 2; }
	@Override public float armorDamage() { return 0.11f; }
	@Override public int damage()        { return 33; }
	@Override public float recoil()      { return 1.35f; }
	@Override public float circle()      { return 0.45f; }
	@Override public float bleeds()      { return 0.9f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'R'; }
	@Override public int pellets()        { return 1; }
}
