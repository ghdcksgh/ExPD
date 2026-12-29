package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762x54Ps extends Ammo762x54 {

	{
		image = ItemSpriteSheet.ROUNDS+13;
	}

	@Override public int roubles()       { return 920; }
	@Override public float penetration() { return 45; }
	@Override public float armorDamage() { return 0.84f; }
	@Override public int damage()        { return 17; }
	@Override public float recoil()      { return 1.04f; }
	@Override public float circle()      { return 0.75f; }
	@Override public float bleeds()      { return 0.35f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'W'; }
}
