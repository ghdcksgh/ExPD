package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo9Gt extends Ammo9 {

	{
		image = ItemSpriteSheet.ROUNDS+1;
	}

	@Override public int roubles()       { return 90; }
	@Override public float penetration() { return 14; }
	@Override public float armorDamage() { return 0.33f; }
	@Override public int damage()        { return 8; }
	@Override public float recoil()      { return 0.94f; }
	@Override public float circle()      { return 0.9f; }
	@Override public float bleeds()      { return 0.3f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[0]; }

	@Override public char tip()           { return 'T'; }
	@Override public boolean traced()     { return true; }
}
