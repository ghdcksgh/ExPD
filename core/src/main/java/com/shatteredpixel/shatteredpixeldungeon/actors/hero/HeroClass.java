/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */


package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.raid.RaidArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid.RaidBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid.RaidWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public enum HeroClass {

	SILVER,
	RAVEN,
	GOLD,
	ONYX;

	public void initHero( Hero hero ) {

		hero.heroClass = this;
		Talent.initClassTalents(hero);

		Dungeon.LimitedDrops.VELVET_POUCH.drop();

		new ScrollOfIdentify().identify();


	}

	public String number() {
		return Integer.toString( ordinal() + 1 );
	}

	public String title() {
		return Messages.get(HeroClass.class, name());
	}

	public String desc(){
		return Messages.get(HeroClass.class, name()+"_desc");
	}

	public String shortDesc(){
		return Messages.get(HeroClass.class, name()+"_desc_short");
	}

	//Extract Pixel Dungeon: none until the skills are designed
	public HeroSubClass[] subClasses() {
		return new HeroSubClass[0];
	}

	public ArmorAbility[] armorAbilities(){
		return new ArmorAbility[0];
	}

	public String spritesheet() {
		switch (this) {
			case SILVER: default:
				return Assets.Sprites.HERO_SILVER;
			case RAVEN:
				return Assets.Sprites.HERO_RAVEN;
			case GOLD:
				return Assets.Sprites.HERO_GOLD;
			case ONYX:
				return Assets.Sprites.HERO_ONYX;
		}
	}

	public String splashArt(){
		switch (this) {
			case SILVER: default:
				return Assets.Splashes.HERO_SILVER;
			case RAVEN:
				return Assets.Splashes.HERO_RAVEN;
			case GOLD:
				return Assets.Splashes.HERO_GOLD;
			case ONYX:
				return Assets.Splashes.HERO_ONYX;
		}
	}

	//Extract Pixel Dungeon: the doctor first, the others when he has come to the hideout (Hideout.arrive)
	public boolean isUnlocked(){
		return this == SILVER || SPDSettings.heroesOpen();
	}

	public String unlockMsg() {
		return shortDesc() + "\n\n" + Messages.get( HeroClass.class, "locked" );
	}

}
