package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo545Hp extends Ammo545 {

	{
		image = ItemSpriteSheet.NEW_GUNS+39;
	}

	@Override public int roubles()       { return 150; }
	@Override public float penetration() { return 9; }
	@Override public float armorDamage() { return 0.35f; }
	@Override public int damage()        { return 14; }
	@Override public float recoil()      { return 0.97f; }
	@Override public float circle()      { return 0.97f; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'H'; }
}
