package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545Us extends Ammo545 {

	{
		image = ItemSpriteSheet.NEW_GUNS+41;
	}

	@Override public int roubles()       { return 260; }
	@Override public float penetration() { return 17; }
	@Override public float armorDamage() { return 0.34f; }
	@Override public int damage()        { return 12; }
	@Override public float recoil()      { return 0.85f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public boolean quiet()     { return true; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'U'; }
}
