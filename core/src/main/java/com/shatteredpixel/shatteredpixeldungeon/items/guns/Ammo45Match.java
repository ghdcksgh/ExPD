package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo45Match extends Ammo45 {

	{
		image = ItemSpriteSheet.ROUNDS+3;
	}

	@Override public int roubles()       { return 200; }
	@Override public float penetration() { return 19; }
	@Override public float armorDamage() { return 0.37f; }
	@Override public int damage()        { return 10; }
	@Override public float recoil()      { return 1f; }
	@Override public float circle()      { return 0.8f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'W'; }
}
