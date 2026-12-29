package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Ap20 extends Ammo12 {

	{
		image = ItemSpriteSheet.ROUNDS+17;
	}

	@Override public int roubles()       { return 1240; }
	@Override public float penetration() { return 37; }
	@Override public float armorDamage() { return 0.65f; }
	@Override public int damage()        { return 20; }
	@Override public float recoil()      { return 1.5f; }
	@Override public float circle()      { return 0.35f; }
	@Override public float bleeds()      { return 0.35f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[3]; }

	@Override public char tip()           { return 'A'; }
	@Override public int pellets()        { return 1; }
}
