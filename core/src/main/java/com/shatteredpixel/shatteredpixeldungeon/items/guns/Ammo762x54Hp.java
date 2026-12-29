package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class Ammo762x54Hp extends Ammo762x54 {

	{
		image = ItemSpriteSheet.NEW_GUNS+49;
	}

	@Override public int roubles()       { return 600; }
	@Override public float penetration() { return 23; }
	@Override public float armorDamage() { return 0.45f; }
	@Override public int damage()        { return 20; }
	@Override public float recoil()      { return 0.95f; }
	@Override public float circle()      { return 0.85f; }
	@Override public float bleeds()      { return 0.5f; }
	@Override public ItemGrade rarity()  { return ItemGrade.values()[2]; }

	@Override public char tip()           { return 'H'; }
}
