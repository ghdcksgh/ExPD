package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Dual extends Ammo12 {

	{
		image = ItemSpriteSheet.ROUNDS+15;
	}

	@Override public int roubles()       { return 230; }
	@Override public float penetration() { return 17; }
	@Override public float armorDamage() { return 0.65f; }
	@Override public int damage()        { return 11; }
	@Override public float recoil()      { return 1.15f; }
	@Override public float circle()      { return 0.45f; }
	@Override public float bleeds()      { return 0.4f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'D'; }
	@Override public int pellets()        { return 2; }
}
