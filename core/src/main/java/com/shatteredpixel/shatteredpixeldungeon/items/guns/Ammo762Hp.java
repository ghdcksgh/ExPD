package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762Hp extends Ammo762 {

	{
		image = ItemSpriteSheet.NEW_GUNS+44;
	}

	@Override public int roubles()       { return 170; }
	@Override public float penetration() { return 15; }
	@Override public float armorDamage() { return 0.35f; }
	@Override public int damage()        { return 16; }
	@Override public float recoil()      { return 1.05f; }
	@Override public float circle()      { return 1.05f; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'H'; }
}
