package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo556T extends Ammo556 {

	{
		image = ItemSpriteSheet.ROUNDS+7;
	}

	@Override public int roubles()       { return 170; }
	@Override public float penetration() { return 18; }
	@Override public float armorDamage() { return 0.26f; }
	@Override public int damage()        { return 11; }
	@Override public float recoil()      { return 0.98f; }
	@Override public float circle()      { return 0.9f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'T'; }
	@Override public boolean traced()     { return true; }
}
