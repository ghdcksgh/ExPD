package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo556Ap extends Ammo556 {

	{
		image = ItemSpriteSheet.NEW_GUNS+43;
	}

	@Override public int roubles()       { return 980; }
	@Override public float penetration() { return 44; }
	@Override public float armorDamage() { return 0.52f; }
	@Override public int damage()        { return 9; }
	@Override public float recoil()      { return 1.05f; }
	@Override public float circle()      { return 1.05f; }
	@Override public float bleeds()      { return 0.25f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[3]; }

	@Override public char tip()           { return 'A'; }
}
