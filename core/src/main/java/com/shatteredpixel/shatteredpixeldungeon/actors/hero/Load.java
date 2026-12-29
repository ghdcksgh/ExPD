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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Braced;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Weight;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack;

public class Load {

	public enum Step { LIGHT, NORMAL, HEAVY, OVER }

	//the most of each step, in kg, with strength 0
	public static final float[] KG = { 10, 20, 30 };
	public static final float WORN = .5f, PER_LEVEL = .03f, HEAVY_STEP = 1.5f, OVER_STEP = 2f, SLOWEST = 2f;
	private static final float WORST = 1.5f, WORST_KG = 70;
	//cells walked before a free one
	public static final int RUN = 3;

	public static boolean on(){
		return Dungeon.level != null && Dungeon.level.weighs();
	}

	//all he has on him
	public static float kg( Hero hero ){
		Belongings b = hero.belongings;
		float kg = 0;
		for (Item i : b.backpack.items) kg += Weight.of( i );
		kg += Weight.of( b.pack );
		for (Item g : b.guns) kg += Weight.of( g );
		kg += Weight.of( b.headset ) + Weight.of( b.pouch ) + Weight.of( b.helmet ) * WORN;
		if (b.vest != null){
			//(what is in its pockets is no armour)
			float pockets = 0;
			for (Item i : b.vest.items) if (!(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate)) pockets += Weight.of( i );
			kg += (Weight.of( b.vest ) - pockets) * WORN + pockets;
		}
		return kg;
	}

	//the most he may carry and still be in this step
	public static float most( Hero hero, Step step ){
		return step == Step.OVER ? Float.MAX_VALUE : KG[step.ordinal()] * (1 + PER_LEVEL * Strength.level()) * Braced.factor( hero );
	}

	private static Step step( Hero hero, float kg ){
		for (Step s : Step.values()) if (kg <= most( hero, s ) + .001f) return s;
		return Step.OVER;
	}

	public static Step step( Hero hero ){
		return step( hero, kg( hero ) );
	}

	//---- walking

	private static int run = 0;
	private static float walkedTill = -1;

	//cells walked one after another, 0 to RUN: at RUN the next one is free
	public static int run( Hero hero ){
		return hero.cooldown() > 0 || Math.abs( Actor.now() - walkedTill ) < .01f ? run : 0;
	}

	//how long this step takes that would take `time` without any weight
	public static float walk( Hero hero, float time ){
		if (!on() || time <= 0) return time;
		Step s = step( hero );
		if (s != Step.LIGHT){
			run = 0;
			if (s == Step.OVER) return Math.max( time, Math.min( SLOWEST, time * OVER_STEP ) ) + WORST * Math.min( 1, (kg( hero ) - most( hero, Step.HEAVY )) / WORST_KG );
			return s == Step.NORMAL ? time : Math.max( time, Math.min( SLOWEST, time * HEAVY_STEP ) );
		}
		if (Math.abs( Actor.now() - walkedTill ) > .01f) run = 0;
		if (run >= RUN){
			run = 0;
			walkedTill = Actor.now();
			return 0;
		}
		run++;
		walkedTill = Actor.now() + time;
		return time;
	}

	//cells his steps are heard farther
	public static int louder( Hero hero ){
		if (!on() || hero == null) return 0;
		Step s = step( hero );
		return s == Step.HEAVY ? 1 : s != Step.OVER ? 0 : kg( hero ) > 2 * most( hero, Step.HEAVY ) ? 3 : 2;
	}

	public static void reset(){
		run = 0;
		walkedTill = -1;
	}


	//the cell where the one he put down lies; -1: none
	public static int left(){
		if (Dungeon.level != null) for (Heap h : Dungeon.level.heaps.valueList()) if (h.chestKind == null) for (Item i : h.items) if (i instanceof Rucksack && ((Rucksack) i).left) return h.pos;
		return -1;
	}
}
