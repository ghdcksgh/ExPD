package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762x51M993 extends Ammo762x51 {

	{
		image = ItemSpriteSheet.ROUNDS+12;
	}

	@Override public int roubles()       { return 2800; }
	@Override public float penetration() { return 65; }
	@Override public float armorDamage() { return 0.85f; }
	@Override public int damage()        { return 14; }
	@Override public float recoil()      { return 1.06f; }
	@Override public float circle()      { return 0.9f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[4]; }

	@Override public char tip()           { return 'R'; }
}
