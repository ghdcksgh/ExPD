package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545Ap extends Ammo545 {

	{
		image = ItemSpriteSheet.NEW_GUNS+40;
	}

	@Override public int roubles()       { return 900; }
	@Override public float penetration() { return 45; }
	@Override public float armorDamage() { return 0.46f; }
	@Override public int damage()        { return 9; }
	@Override public float recoil()      { return 1.07f; }
	@Override public float circle()      { return 1.03f; }
	@Override public float bleeds()      { return 0.25f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[3]; }

	@Override public char tip()           { return 'A'; }
}
