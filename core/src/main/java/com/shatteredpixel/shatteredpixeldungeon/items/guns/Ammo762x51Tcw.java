package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762x51Tcw extends Ammo762x51 {

	{
		image = ItemSpriteSheet.ROUNDS+11;
	}

	@Override public int roubles()       { return 330; }
	@Override public float penetration() { return 30; }
	@Override public float armorDamage() { return 0.4f; }
	@Override public int damage()        { return 17; }
	@Override public float recoil()      { return 0.97f; }
	@Override public float circle()      { return 0.95f; }
	@Override public float bleeds()      { return 0.42f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[1]; }

	@Override public char tip()           { return 'W'; }
}
