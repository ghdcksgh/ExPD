package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545T extends Ammo545 {

	{
		image = ItemSpriteSheet.ROUNDS+4;
	}

	@Override public int roubles()       { return 150; }
	@Override public float penetration() { return 20; }
	@Override public float armorDamage() { return 0.36f; }
	@Override public int damage()        { return 11; }
	@Override public float recoil()      { return 1f; }
	@Override public float circle()      { return 0.9f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'T'; }
	@Override public boolean traced()     { return true; }
}
