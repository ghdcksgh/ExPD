package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762x51Ap extends Ammo762x51 {

	{
		image = ItemSpriteSheet.NEW_GUNS+48;
	}

	@Override public int roubles()       { return 2300; }
	@Override public float penetration() { return 60; }
	@Override public float armorDamage() { return 0.75f; }
	@Override public int damage()        { return 15; }
	@Override public float recoil()      { return 1.03f; }
	@Override public float circle()      { return 0.95f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[3]; }

	@Override public char tip()           { return 'A'; }
}
