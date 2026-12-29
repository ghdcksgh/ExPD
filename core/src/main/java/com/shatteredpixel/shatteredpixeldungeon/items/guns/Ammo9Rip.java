package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo9Rip extends Ammo9 {

	{
		image = ItemSpriteSheet.ROUNDS+0;
	}

	@Override public int roubles()       { return 420; }
	@Override public float penetration() { return 2; }
	@Override public float armorDamage() { return 0.11f; }
	@Override public int damage()        { return 13; }
	@Override public float recoil()      { return 1.05f; }
	@Override public float circle()      { return 1f; }
	@Override public float bleeds()      { return 0.85f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'H'; }
}
