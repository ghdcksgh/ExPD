package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo12Magnum extends Ammo12 {

	{
		image = ItemSpriteSheet.NEW_GUNS+53;
	}

	@Override public int roubles()       { return 300; }
	@Override public float penetration() { return 2; }
	@Override public float armorDamage() { return 0.26f; }
	@Override public int damage()        { return 6; }
	@Override public int pellets()       { return 8; }
	@Override public float recoil()      { return 1.2f; }
	@Override public float circle()      { return 1.15f; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'M'; }
}
