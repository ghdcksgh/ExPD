package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo45Ap extends Ammo45 {

	{
		image = ItemSpriteSheet.NEW_GUNS+38;
	}

	@Override public int roubles()       { return 740; }
	@Override public float penetration() { return 38; }
	@Override public float armorDamage() { return 0.48f; }
	@Override public int damage()        { return 8; }
	@Override public float recoil()      { return 1.07f; }
	@Override public float circle()      { return 1.05f; }
	@Override public float bleeds()      { return 0.25f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'A'; }
}
