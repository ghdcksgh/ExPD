package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo9Pbp extends Ammo9 {

	{
		image = ItemSpriteSheet.ROUNDS+2;
	}

	@Override public int roubles()       { return 900; }
	@Override public float penetration() { return 39; }
	@Override public float armorDamage() { return 0.55f; }
	@Override public int damage()        { return 6; }
	@Override public float recoil()      { return 1.05f; }
	@Override public float circle()      { return 0.95f; }
	@Override public float bleeds()      { return 0.25f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[3]; }

	@Override public char tip()           { return 'R'; }
}
