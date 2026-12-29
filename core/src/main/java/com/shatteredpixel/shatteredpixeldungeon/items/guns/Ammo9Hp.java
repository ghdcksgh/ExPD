package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo9Hp extends Ammo9 {

	{
		image = ItemSpriteSheet.NEW_GUNS+36;
	}

	@Override public int roubles()       { return 120; }
	@Override public float penetration() { return 8; }
	@Override public float armorDamage() { return 0.1f; }
	@Override public int damage()        { return 11; }
	@Override public float recoil()      { return 1.1f; }
	@Override public float circle()      { return 0.9f; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[0]; }

	@Override public char tip()           { return 'H'; }
}
