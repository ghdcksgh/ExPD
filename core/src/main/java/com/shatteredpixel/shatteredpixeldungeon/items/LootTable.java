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

import com.shatteredpixel.shatteredpixeldungeon.items.armor.raid.RaidArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.DriedMushroom;
import com.shatteredpixel.shatteredpixeldungeon.items.food.HoneyJar;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MinerLunchbox;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SaltedFish;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.AreaKey;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Bone;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Cloth;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.EmptyVial;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Fang;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Feather;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.HerbBundle;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.IronIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.IronOre;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Leather;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.ManaStone;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Nail;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Plank;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.RopeCoil;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.SteelIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.StoneBrick;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.Timber;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.BrassCup;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.FoxFur;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.GoldCandelabra;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.GoldCoin;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.JewelNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.PorcelainVase;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.RawCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverKettle;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverSpoon;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.SilverWeight;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid.RaidWeapon;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.EnumMap;

public class LootTable {

	//chests are filled to 30-60% of their cells
	public static final float MIN_FILL = 0.3f;
	public static final float MAX_FILL = 0.6f;

	//gear, one line each in the tables: one of our weapons that this chest has room for, and one of our armours. Both roll
	// their own grade (RaidWeapon.random, RaidArmor.found)
	private enum Gear { WEAPON, ARMOR }
	private static final Gear WEAPON = Gear.WEAPON, ARMOR = Gear.ARMOR;

	private static final float STEEL = 4.5f;

	private static class Table {
		final Object[] what; //a class or a Gear
		final float[] weight;
		final float keyChance; //chance that one key is in the chest too
		final boolean steel;

		Table( float keyChance, boolean steel, Object... pairs ){
			this.keyChance = keyChance;
			this.steel = steel;
			what = new Object[pairs.length/2];
			weight = new float[what.length];
			for (int i = 0; i < what.length; i++){
				what[i] = pairs[i*2];
				weight[i] = ((Number) pairs[i*2+1]).floatValue();
			}
		}

		Item roll( LootChest.Kind chest, boolean veins ){
			if (steel && veins && Random.Float( 100 + STEEL ) < STEEL) return new SteelIngot();
			Object w = what[Random.chances( weight )];
			if (w == WEAPON) return RaidWeapon.random( chest.cols, chest.rows, (int) Math.floor( chest.cols*chest.rows * MAX_FILL ) );
			if (w == ARMOR)  return RaidArmor.found();
			return (Item) Reflection.newInstance( (Class<?>) w );
		}
	}

	private static final EnumMap<LootChest.Kind, Table> TABLES = new EnumMap<>( LootChest.Kind.class );
	static {
		TABLES.put( LootChest.Kind.WOODEN, new Table( 0.02f, false,
				Cloth.class, 13, HerbBundle.class, 10, Nail.class, 9, EmptyVial.class, 9, Feather.class, 7, Bone.class, 6,
				RopeCoil.class, 5, Plank.class, 5, Leather.class, 4, Timber.class, 3, Fang.class, 1, IronOre.class, 1,
				DriedMushroom.class, 5, SaltedFish.class, 4, MinerLunchbox.class, 2, HoneyJar.class, 2,
				BrassCup.class, 6, PorcelainVase.class, 4, SilverSpoon.class, 2.5f,
				WEAPON, 0.8f, ARMOR, 0.7f ) );
		TABLES.put( LootChest.Kind.CRATE, new Table( 0.03f, false,
				Plank.class, 17, RopeCoil.class, 12, StoneBrick.class, 11, Timber.class, 9, Cloth.class, 9, Nail.class, 9,
				IronOre.class, 8, Leather.class, 6, IronIngot.class, 2.5f,
				DriedMushroom.class, 3, SaltedFish.class, 2,
				FoxFur.class, 3,
				WEAPON, 5, ARMOR, 3.5f ) );
		TABLES.put( LootChest.Kind.HIDDEN, new Table( 0.12f, false,
				IronIngot.class, 18, Leather.class, 16, IronOre.class, 10, Fang.class, 8, ManaStone.class, 0.3f,
				HoneyJar.class, 8,
				GoldCoin.class, 17, JewelNecklace.class, 1.7f,
				WEAPON, 11, ARMOR, 10 ) );
		TABLES.put( LootChest.Kind.HALL_SAFE, new Table( 0.08f, false,
				Cloth.class, 16, Leather.class, 14, Feather.class, 12, IronIngot.class, 9, RopeCoil.class, 7, Nail.class, 6.8f,
				ManaStone.class, 0.2f,
				HoneyJar.class, 4,
				SilverSpoon.class, 16, BrassCup.class, 8, SilverKettle.class, 7 ) );
		TABLES.put( LootChest.Kind.HERB_CHEST, new Table( 0.08f, false,
				HerbBundle.class, 35, EmptyVial.class, 28, Fang.class, 8, Bone.class, 7, Feather.class, 5,
				HoneyJar.class, 10, DriedMushroom.class, 7 ) );
		TABLES.put( LootChest.Kind.GUILD_SAFE, new Table( 0.08f, false,
				IronIngot.class, 28, IronOre.class, 18, Leather.class, 9, ManaStone.class, 1,
				GoldCoin.class, 24, SilverWeight.class, 4,
				WEAPON, 8, ARMOR, 8 ) );
		TABLES.put( LootChest.Kind.ARMORY, new Table( 0.08f, false,
				IronIngot.class, 13, IronOre.class, 9, Leather.class, 9, Nail.class, 5, Timber.class, 4,
				WEAPON, 35, ARMOR, 25 ) );
		TABLES.put( LootChest.Kind.BOOKCASE, new Table( 0, false,
				Leather.class, 32, Cloth.class, 26, Feather.class, 26,
				BrassCup.class, 8, SilverSpoon.class, 4, GoldCoin.class, 4 ) );

		TABLES.put( LootChest.Kind.PIT_BOX, new Table( 0.02f, false,
				SaltedFish.class, 12, DriedMushroom.class, 12, MinerLunchbox.class, 10, HoneyJar.class, 6,
				IronOre.class, 8, Nail.class, 7, RopeCoil.class, 7, Cloth.class, 7, HerbBundle.class, 6, EmptyVial.class, 6,
				Leather.class, 5, IronIngot.class, 2,
				BrassCup.class, 6,
				WEAPON, 4, ARMOR, 2 ) );
		TABLES.put( LootChest.Kind.PIT_CRATE, new Table( 0.04f, true,
				IronOre.class, 15, Leather.class, 10, Plank.class, 9, Timber.class, 9, IronIngot.class, 8, RopeCoil.class, 7,
				StoneBrick.class, 6, Nail.class, 2,
				SaltedFish.class, 3,
				FoxFur.class, 4,
				WEAPON, 15, ARMOR, 12 ) );
		TABLES.put( LootChest.Kind.MINER, new Table( 0.04f, true,
				IronOre.class, 36, IronIngot.class, 12, StoneBrick.class, 9, Timber.class, 7, RopeCoil.class, 7, Nail.class, 4,
				Plank.class, 3, Bone.class, 3, Leather.class, 3, ManaStone.class, 0.3f,
				MinerLunchbox.class, 2, DriedMushroom.class, 0.7f,
				RawCrystal.class, 8,
				WEAPON, 5 ) );
		TABLES.put( LootChest.Kind.PIT_HIDDEN, new Table( 0.12f, false,
				IronIngot.class, 23, Leather.class, 17, IronOre.class, 7, Fang.class, 5, ManaStone.class, 0.5f,
				HoneyJar.class, 6,
				GoldCoin.class, 18, JewelNecklace.class, 2.5f,
				WEAPON, 12, ARMOR, 9 ) );
		TABLES.put( LootChest.Kind.CARGO, new Table( 0.08f, false,
				IronIngot.class, 24, Leather.class, 12, IronOre.class, 11, ManaStone.class, 1,
				HoneyJar.class, 4,
				SilverKettle.class, 15, GoldCandelabra.class, 3,
				WEAPON, 17, ARMOR, 13 ) );
		TABLES.put( LootChest.Kind.SLUICE, new Table( 0.10f, false,
				IronIngot.class, 20, Leather.class, 9, IronOre.class, 6, ManaStone.class, 2.5f,
				JewelNecklace.class, 7, GoldCandelabra.class, 5.5f,
				WEAPON, 27, ARMOR, 23 ) );
	}

	private static final Class<?>[] KEYS = { AreaKey.Smithy.class, AreaKey.GuildOffice.class };
	private static final float[] KEY_CHANCES = { 2, 1 };
	//they were 3 in 9 of the keys found; with the other two gone each of them stays as rare as it was
	private static final float KEY_SHARE = 1/3f;

	public static Item random( LootChest.Kind chest, boolean veins ){
		return TABLES.get( chest ).roll( chest, veins );
	}

	//the first thing found in this kind of chest is never worse than this: what a key opens must pay off, and so
	// must the fall down the shaft
	private static ItemGrade atLeast( LootChest.Kind chest ){
		switch (chest){
			case SLUICE: case CARGO: case GUILD_SAFE: return ItemGrade.JANYEONG;
			case ARMORY: return ItemGrade.JANHEUN;
			default: return null;
		}
	}

	private static boolean allowed( Item item, ItemGrade cap ){
		ItemGrade g = item.rarity();
		return g == null || !g.above( cap );
	}

	//fills an empty chest to 30-60% of its cells with things no better than cap. Items that do not fit are
	// left out; stackable items join a stack of the same item already in the chest. Sometimes a key too.
	public static void fill( LootChest chest, ItemGrade cap ){
		fill( chest, cap, false );
	}

	//veins: is it on floor 3, where steel turns up too?
	public static void fill( LootChest chest, ItemGrade cap, boolean veins ){
		int cells = chest.packCols() * chest.packRows();
		int most = (int)Math.floor( cells * MAX_FILL );
		int target = Math.min( most, Math.max( 1, Math.round( cells * Random.Float( MIN_FILL, MAX_FILL ) ) ) );
		int used = 0;
		ItemGrade least = atLeast( chest.kind() );
		//with a least grade, the good thing is rolled for first, and for longer
		for (int tries = 0; tries < (least != null ? 200 : 30) && used < target; tries++){
			Item item = random( chest.kind(), veins );
			if (item == null || !allowed( item, cap )) continue;
			if (least != null && (item.rarity() == null || least.above( item.rarity() ))) continue;

			Item same = null;
			if (item.stackable){
				for (Item i : chest.contents()){
					if (i.isSimilar( item )){ same = i; break; }
				}
			}
			if (same != null){
				same.quantity( same.quantity() + item.quantity() );
				continue;
			}

			int size = item.gridW() * item.gridH();
			if (used + size > most) continue;
			if (!chest.findSpotInside( item, true )) continue;
			LootChest.hide( item );
			chest.contents().add( item );
			used += size;
			if (least != null){
				least = null;
				tries = 0;
			}
		}

		float[] silver = silverOdds( chest.kind() );
		if (Random.Float() < silver[0]) addSilver( chest, Random.NormalIntRange( (int) silver[1], (int) silver[2] ) );

		Table t = TABLES.get( chest.kind() );
		if (Random.Float() < t.keyChance * KEY_SHARE){
			Item key = (Item) Reflection.newInstance( KEYS[Random.chances( KEY_CHANCES )] );
			if (key != null && allowed( key, cap ) && chest.findSpotInside( key, true )){
				LootChest.hide( key );
				chest.contents().add( key );
			}
		}
	}

	public static Item[] bones(){
		return new Item[]{ new Bone(), new Silver( Random.NormalIntRange( 5, 15 ) ) };
	}

	//puts one more thing into a chest, hidden like the rest. False if it has no room
	public static boolean addHidden( LootChest chest, Item item ){
		if (!chest.findSpotInside( item, true )) return false;
		LootChest.hide( item );
		chest.contents().add( item );
		return true;
	}

	private static float[] silverOdds( LootChest.Kind kind ){
		switch (kind){
			case WOODEN:     return new float[]{ 0.6f, 10, 30 };
			case CRATE:      return new float[]{ 0.6f, 15, 35 };
			case HIDDEN:     return new float[]{ 0.8f, 20, 40 };
			case GUILD_SAFE: return new float[]{ 0.9f, 40, 90 };
			case BOOKCASE:   return new float[]{ 0.2f, 10, 25 };
			case PIT_BOX:    return new float[]{ 0.6f, 15, 40 };
			case PIT_CRATE:  return new float[]{ 0.6f, 20, 45 };
			case MINER:      return new float[]{ 0.6f, 20, 45 };
			case PIT_HIDDEN: return new float[]{ 0.8f, 30, 60 };
			case CARGO:      return new float[]{ 0.9f, 40, 90 };
			case SLUICE:     return new float[]{ 0.9f, 50, 110 };
			default:         return new float[]{ 0.7f, 25, 60 }; //the other key rooms
		}
	}

	//puts this many coins into the chest, onto a pile already there if there is one. False if it has no room
	public static boolean addSilver( LootChest chest, int amount ){
		for (Item i : chest.contents()){
			if (i instanceof Silver && i.quantity() + amount <= Silver.MAX_STACK){
				i.quantity( i.quantity() + amount );
				return true;
			}
		}
		Silver coins = new Silver( amount );
		if (!chest.findSpotInside( coins, true )) return false;
		LootChest.hide( coins );
		chest.contents().add( coins );
		return true;
	}
}
