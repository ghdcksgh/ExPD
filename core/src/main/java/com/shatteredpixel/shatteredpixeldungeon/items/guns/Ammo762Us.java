package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762Us extends Ammo762 {

	{
		image = ItemSpriteSheet.NEW_GUNS+46;
	}

	@Override public int roubles()       { return 300; }
	@Override public float penetration() { return 29; }
	@Override public float armorDamage() { return 0.43f; }
	@Override public int damage()        { return 11; }
	@Override public float recoil()      { return 0.7f; }
	@Override public float circle()      { return 0.95f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public boolean quiet()     { return true; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'U'; }
}
