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

import com.shatteredpixel.shatteredpixeldungeon.items.food.CityFood;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey;
import com.watabou.utils.Reflection;

import java.util.HashMap;

public class Weight {

	//by the name of its kind, or of its class
	private static final HashMap<String, Float> KG = new HashMap<>();

	private static void put( Object... all ){
		for (int i = 0; i < all.length; i += 2) KG.put( (String) all[i], ((Number) all[i + 1]).floatValue() );
	}

	static {
		//materials
		put( "BOARD", 1.5, "NAIL_BOX", .6, "BOLTS", .4, "SCRAP_METAL", .8, "STEEL_PLATE", 4, "WATER_PIPE", 1.5, "RUBBER_HOSE", .6, "TILES", 2, "TOOL_SET", 1.8, "WIRE", .3, "TAPE", .1,
				"LIGHT_BULB", .1, "FLUORESCENT_TUBE", .3, "BATTERIES", .1, "MOTOR", 1.4, "CAR_BATTERY", 8, "CIRCUIT_BOARD", .2, "DIESEL_CAN", 8, "RUBBER_ROLLER", 1.5, "BLACK_INK", .5,
				"COLOUR_INK", .5, "WATER_FILTER", .4, "GLASS_BOTTLE", .3, "OLD_CLOTHES", .4, "BOTTLED_WATER", 1.5, "DETERGENT", 1, "ALCOHOL", .5, "GUNPOWDER", .6, "AETHER_CRYSTAL", .3,
				"BLACK_GLASS", .3, "INHIBITOR", .1, "AETHER_METER", .6, "HAZMAT_CLOTH", .8, "LEAD_TYPE", 1.5, "RICE", 2, "CLEAN_CLOTH", .1, "COOKING_OIL", .9, "SOAP", .1, "ANTISEPTIC", .3,
				"BEARINGS", .4, "GAUGE", .4, "REAGENT", .1, "LAB_SCALES", 1.6, "MICROSCOPE", 2.8, "CENTRIFUGE", 6, "PCR_MACHINE", 7 );
		//food
		put( "CHOCOLATE_BAR", .1, "JERKY", .1, "CANNED_TUNA", .2, "CANNED_HAM", .3, "NOODLES", .1, "COMBAT_RATION", 1.2, "CANNED_COFFEE", .3, "ENERGY_DRINK", .4, "LUNCH_BOX", .5 );
		//medicine (what is not here: a syringe, .1)
		put( "FOAM", .4, "SurgeryKit", .5 );
		//things worth something
		put( "PAPERS_1", .3, "PAPERS_2", .3, "PAPERS_3", .3, "RESEARCH_NOTES", .2, "PATROL_TABLE", .1, "VODKA", 1.1, "LUMEN_L10", .6, "SCARLET_K560", .6, "NOVA_N70", .6, "STRATO_X80", .6,
				"MONOLITH_Z1", .6, "USB_STICK", .1, "SSD", .1, "RADIO", .4, "WHISKY", 1.2, "COPY_PAPER", 2.5, "CALCULATOR", .1, "COOLING_FAN", .1, "TOURIST_MAP", .1, "LIGHTER", .1,
				"GOLD_COINS", .8, "SECRET_LEDGER", .4, "DIAMOND_BRACELET", .1, "SEIZED_DIAMOND", .1, "LAPTOP", 2.4, "POCKET_WATCH", .1, "DEFIBRILLATOR", 3.1, "CIGARS", .5, "WINE", 1.2,
				"CIPHER_DEVICE", 4.2, "CONTROLLER", 1.4, "ANTIQUE_VASE", 2.2, "SEXTANT", 1.1, "SHIP_RADIO", .9, "COMPASS", .5, "COFFEE_BEANS", 1, "SAFFRON", .1,
				"SILVER_COIN", .1, "FORGED_PASS", .1, "BOLT_CUTTER", 1.9 );
		put( "GoldRing", .1, "FountainPen", .1, "GoldNecklace", .1, "PearlNecklace", .1, "JewelNecklace", .1, "Perfume", .2, "Wristwatch", .2, "FilmCamera", .6, "CoffeePot", 1.1,
				"FramedPainting", 2.5, "FalconStatue", 3, "Pebble", .1, "Banknotes", 0 );
		//armour
		put( "REPLICA", 1.1, "HAND_CUT", 2.4, "LUMIS_A2", 1.2, "WHISPER_P3", .4, "ORCA_T3", 2.4, "OLDFORGE_S3", 3.9, "NORDIC_P4", 1.4, "HELIX_T4", 2.3, "BRONCO_S4", 3.4, "WHITECAP_C5", 1.8,
				"LATTICE_H5", 3.5, "KABAL_S5", 3.4, "OBELISK_C6", 3.2, "BULWARK_S6", 5.1, "SCARAB_H6", 3.6, "LIGHTPAD_N1", .3 );
		put( "HARBORLINE_N2", 3.5, "OLDGUARD_T2", 5.4, "CITYSHIELD_N3", 4, "IRONBACK_S3", 11.1, "CORAL_C4", 12.2, "SLIT", .5, "PATROL", 1.3, "COASTGUARD", 1, "RANGER", 2.4, "BREACHER", 2.9, "BASTION", 6.9 );
		put( "OLDTANKER_L1", .9, "CITYGUARD_P2", 1.3, "IRONPOT_S3", 1.5, "DUNE_N3", 1.2, "SCOUT_H4", .9, "SENTINEL_N4", 1.9, "GARGOYLE_H5", 2.5, "ANVIL_T5", 4.5, "TestHeadset", .5 );
		//packs
		put( "SlingBag", .4, "SchoolBag", .7, "SportsBag", 1, "HikingPack", 1.4, "TacticalPack", 2.2, "ArmyPack", 3.5, "Pouch", .2 );
		//guns, empty, as they come
		put( "P365", .5, "Glock17", .9, "M9a3", .9, "M1911", 1.2, "Glock18", .8, "Mp5", 2.7, "Mp133", 3.5, "M870", 3.3, "Mp153", 3.6, "Saiga12", 3.6, "Sks", 3.8, "Ak74m", 3.6, "Aks74u", 2.7,
				"Akm", 3.5, "M4a1", 2.9, "M1a", 3.9, "Sr25", 3.9, "M700", 4.2, "Svds", 4.4, "Mosin", 4, "Sv98", 5.8 );
		//magazines, empty
		put( "Mag365", .1, "Mag365Long", .1, "MagGlock", .1, "MagGlock33", .2, "MagM9a3", .1, "MagM9a3Long", .1, "MagM1911", .1, "MagM1911Long", .1, "MagMp5", .2, "MagMp5Drum", .9,
				"MagAk74", .2, "MagAk45", .3, "MagAkm", .3, "MagAkm40", .4, "MagAkmDrum", .9, "MagStanag", .1, "MagStanag20", .1, "MagStanagDrum", .7, "MagSaiga", .2, "MagSaiga10", .3,
				"MagSaigaDrum", .9, "MagM1a", .2, "MagM1a10", .2, "MagSr25", .2, "MagSr2510", .1, "MagSvds", .2, "MagSvds20", .3, "MagM700", .1, "MagM70010", .2, "MagSv98", .2, "ClipSks", 0, "ClipMosin", 0 );
		//rounds: ONE of each calibre
		put( "Ammo9", .012, "Ammo45", .021, "Ammo545", .011, "Ammo556", .012, "Ammo762", .016, "Ammo762x51", .024, "Ammo762x54", .022, "Ammo12", .045 );
	}

	private static String calibre( Class<? extends Ammo> round ){
		String n = round.getSimpleName();
		for (String c : new String[]{ "Ammo762x51", "Ammo762x54", "Ammo762", "Ammo545", "Ammo556", "Ammo45", "Ammo12", "Ammo9" }) if (n.startsWith( c )) return c;
		return "Ammo9";
	}

	//its name in the table; null: it has none there
	private static String key( Item i ){
		String k = i instanceof CityMaterial ? ((CityMaterial) i).kind().name() : i instanceof CityFood ? ((CityFood) i).kind().name() : i instanceof CityMedicine ? ((CityMedicine) i).kind().name()
				: i instanceof CityFind ? ((CityFind) i).kind().name() : i instanceof Plate ? ((Plate) i).kind().name() : i instanceof Vest ? ((Vest) i).kind().name()
				: i instanceof Helmet ? ((Helmet) i).kind().name() : i instanceof Ammo ? calibre( ((Ammo) i).getClass() ) : i.getClass().getSimpleName();
		return KG.containsKey( k ) ? k : null;
	}

	//(for the checks)
	public static boolean known( Item i ){
		return i instanceof CityMedicine || i instanceof CityKey || i instanceof TestGrenade || i instanceof GunPart || key( i ) != null;
	}

	//one part: by its place and its size
	private static float part( GunPart.Kind k ){
		switch (k.place){
			case GunPart.MUZZLE:  return k.suppressor() ? .5f : .1f;
			case GunPart.SIGHT:   return k == GunPart.Kind.NSPU ? 2.1f : k == GunPart.Kind.MARK4 ? .7f : k.cells() > 1 ? .5f : .1f;
			case GunPart.STOCK:   return k.chassis() ? 1.5f : k.pad() ? .1f : .3f;
			case GunPart.DEVICE: case GunPart.DEVICE2: return k == GunPart.Kind.MK7 ? .4f : .1f;
			case GunPart.HANDGUARD: return .3f;
			default:              return .1f;
		}
	}

	//of the whole pile, with all that is in it
	public static float of( Item i ){
		if (i == null || i instanceof CityKey) return 0;
		if (i instanceof TestGrenade) return ((TestGrenade) i).kind().kilos * i.quantity();
		if (i instanceof GunPart) return part( ((GunPart) i).kind() );
		String k = key( i );
		float kg = k != null ? KG.get( k ) : i instanceof CityMedicine ? .1f : .2f * i.gridW() * i.gridH();
		kg *= i.quantity();
		if (i instanceof Magazine) kg += rounds( ((Magazine) i).kind(), ((Magazine) i).rounds );
		if (i instanceof TestGun){
			//(a stock, handguard or grip is there instead of the one it came with, and weighs the same)
			for (GunPart p : ((TestGun) i).parts) if (p != null && p.kind().place != GunPart.STOCK && p.kind().place != GunPart.HANDGUARD && p.kind().place != GunPart.PISTOL) kg += part( p.kind() );
			if (i instanceof MagGun){
				MagGun g = (MagGun) i;
				if (g.mag != null) kg += of( g.mag );
				if (g.chambered && g.round() != null) kg += rounds( g.round().getClass(), 1 );
			}
		}
		if (i instanceof GridContainer) for (Item in : ((GridContainer) i).contents()) kg += of( in );
		return kg;
	}

	private static float rounds( Class<? extends Ammo> kind, int n ){
		return n <= 0 || kind == null ? 0 : n * KG.get( calibre( kind ) );
	}
}
