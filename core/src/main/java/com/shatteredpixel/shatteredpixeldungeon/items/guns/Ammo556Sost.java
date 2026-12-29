package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo556Sost extends Ammo556 {

	{
		image = ItemSpriteSheet.ROUNDS+8;
	}

	@Override public int roubles()       { return 460; }
	@Override public float penetration() { return 33; }
	@Override public float armorDamage() { return 0.39f; }
	@Override public int damage()        { return 10; }
	@Override public float recoil()      { return 1.03f; }
	@Override public float circle()      { return 0.98f; }
	@Override public float bleeds()      { return 0.45f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'W'; }
}
