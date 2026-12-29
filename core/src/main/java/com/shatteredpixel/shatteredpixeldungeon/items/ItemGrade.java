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
package com.shatteredpixel.shatteredpixeldungeon.items;

public enum ItemGrade {

	JANHAE      (0xCFCBC3, 0x8F8A80),
	JANHEUN     (0xADBAA8, 0x62775F),
	JANYEONG    (0xB3C2E3, 0x4A68A8),
	JANGWANG    (0xCFB8E3, 0x7D4FB0),
	JANNYEOM    (0xEDBBA4, 0xC0573A),
	WONHYANG    (0xEAF0F6, 0x5CC3D0);

	private static final int ASH = 0x8C8780;
	private static final int SHADE = 0x1C1A22;
	public static final int BG_ALPHA    = 0x99000000;
	private static final float BORDER_MUTE = 0.2f;

	public int ashTone(){ return mix( bg, ASH, 0.12f ); }
	public int borderDark( float time ){ return mix( border( time ), SHADE, 0.25f ); }
	public int borderLight( float time ){ return mix( border( time ), 0xFFFFFF, 0.4f ); }

	private static int mix( int a, int b, float t ){
		int r = Math.round(((a >> 16) & 0xFF) * (1-t) + ((b >> 16) & 0xFF) * t);
		int g = Math.round(((a >> 8) & 0xFF) * (1-t) + ((b >> 8) & 0xFF) * t);
		int bl = Math.round((a & 0xFF) * (1-t) + (b & 0xFF) * t);
		return (r << 16) | (g << 8) | bl;
	}

	public boolean above( ItemGrade other ){
		return ordinal() > other.ordinal();
	}

	public static ItemGrade provisional( Item item ){
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.food.Food) return JANHAE;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone
				|| item instanceof com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed) return JANHEUN;
		int tier = -1;
		if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon)
			tier = ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon) item).tier;
		else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon)
			tier = ((com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon) item).tier;
		else if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor)
			tier = ((com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor) item).tier;
		if (tier >= 0) return tier <= 1 ? JANHEUN : tier == 2 ? JANYEONG : JANGWANG;
		return null;
	}

	public final int bg;
	public final int border;

	ItemGrade(int bg, int border){
		this.bg = bg;
		this.border = border;
	}

	public static final int[] OPAL = {0x5CC3D0, 0x74AEE6, 0xA894E2, 0xE29AC4};
	public static final float OPAL_CYCLE = 4f; //seconds for one full loop

	public int border(float time){
		return mix( rawBorder( time ), ASH, BORDER_MUTE );
	}

	private int rawBorder(float time){
		if (this != WONHYANG) return border;
		float pos = (time % OPAL_CYCLE) / OPAL_CYCLE * OPAL.length;
		int i = (int)pos;
		float t = pos - i;
		int a = OPAL[i % OPAL.length];
		int b = OPAL[(i + 1) % OPAL.length];
		int r = Math.round(((a >> 16) & 0xFF) * (1-t) + ((b >> 16) & 0xFF) * t);
		int g = Math.round(((a >> 8) & 0xFF) * (1-t) + ((b >> 8) & 0xFF) * t);
		int bl = Math.round((a & 0xFF) * (1-t) + (b & 0xFF) * t);
		return (r << 16) | (g << 8) | bl;
	}
}
