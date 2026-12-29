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

import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.*;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CoffeePot;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.FalconStatue;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.FilmCamera;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.FountainPen;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.FramedPainting;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.GoldNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.GoldRing;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.PearlNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.Perfume;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.Wristwatch;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import com.shatteredpixel.shatteredpixeldungeon.items.food.CityFood;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine;

import java.util.ArrayList;
import java.util.EnumMap;

public class CityLoot {

	//what a table has besides the goods themselves (CityMaterial.Kind, CityFood.Kind, CityMedicine.Kind)
	private enum Sort { DEAR, MONEY, AMMO, GUNS, NADES }

	//"medicine" in a table: which, by where it is
	private enum Medicine {
		CABINET( 45, 19, 9, 8, 5, 3, 11 ), HOSPITAL( 45, 17, 8, 9, 5, 4, 12 ), PHARMACY( 41, 26, 16, 9, 1, 1, 6 ), PRIZE( 0, 0, 0, 0, 25, 20, 55 );

		private final float[] w;

		//bandage, aspirin, tramadol, M.O.S.S., surgery kit, FOAM-4, a syringe
		Medicine( float... w ){
			this.w = w;
		}

		Item roll(){
			switch (Random.chances( w )){
				case 0: return new CityMedicine( CityMedicine.Kind.BANDAGE );
				case 1: return new CityMedicine( CityMedicine.Kind.ASPIRIN );
				case 2: return new CityMedicine( CityMedicine.Kind.TRAMADOL );
				case 3: return new CityMedicine( CityMedicine.Kind.MOSS );
				case 4: return new SurgeryKit();
				case 5: return new CityMedicine( CityMedicine.Kind.FOAM );
				//(in a pharmacy four of its six are VITA-30)
				default: return new CityMedicine( this == PHARMACY && Random.Int( 6 ) < 4 ? CityMedicine.Kind.VITA : (CityMedicine.Kind) pick( this == PHARMACY ? BEST : SYRINGES ) );
			}
		}
	}

	private static final Object[] BEST = of( CityMedicine.Kind.MED_M, 14, CityMedicine.Kind.RUSH, 14, CityMedicine.Kind.JOLT, 13, CityMedicine.Kind.DEW, 11, CityMedicine.Kind.HALO, 8, CityMedicine.Kind.RESET, 5, CityMedicine.Kind.ATLAS, 9 );
	private static final Object[] SYRINGES = of( CityMedicine.Kind.VITA, 26, CityMedicine.Kind.MED_M, 14, CityMedicine.Kind.RUSH, 14, CityMedicine.Kind.JOLT, 13, CityMedicine.Kind.DEW, 11, CityMedicine.Kind.HALO, 8, CityMedicine.Kind.RESET, 5, CityMedicine.Kind.ATLAS, 9 );

	private enum Key {
		CLOTHES( CityKey.Kind.SUITE, 26, CityKey.Kind.VILLA, 24, CityKey.Kind.STUDY, 24, CityKey.Kind.CLUB, 20, CityKey.Kind.POLICE, 4, CityKey.Kind.BANK, 2 ),
		PAPERS( CityKey.Kind.PHARMACY, 24, CityKey.Kind.POLICE, 24, CityKey.Kind.SUITE, 18, CityKey.Kind.CLUB, 14, CityKey.Kind.BANK, 10, CityKey.Kind.SERVER_ROOM, 10 ),
		WARD( CityKey.Kind.PHARMACY, 100 ),
		PORT_PERSON( CityKey.Kind.DEPOT_VAULT, 45, CityKey.Kind.SMUGGLERS, 45, CityKey.Kind.HARBOUR_CHIEF, 10 ),
		PORT_PAPERS( CityKey.Kind.TANK_CONTROL, 42, CityKey.Kind.HARBOUR_CHIEF, 42, CityKey.Kind.DEPOT_VAULT, 16 ),
		CUSTOMS( CityKey.Kind.SEIZED, 40, CityKey.Kind.CUSTOMS_CONTROL, 35, CityKey.Kind.ARMOURY, 25 ),
		PERSON( CityKey.Kind.CLUB, 20, CityKey.Kind.VILLA, 17, CityKey.Kind.STUDY, 17, CityKey.Kind.SUITE, 17, CityKey.Kind.POLICE, 11, CityKey.Kind.PHARMACY, 10, CityKey.Kind.BANK, 4, CityKey.Kind.SERVER_ROOM, 4 );

		private final Object[] all;

		Key( Object... all ){
			this.all = all;
		}

		Item roll(){
			Key k = !port() ? this : guardedNow ? CUSTOMS : this == PAPERS ? PORT_PAPERS : PORT_PERSON;
			return new CityKey( (CityKey.Kind) pick( k.all ) );
		}
	}

	private static final float KEYS = 0.32f, KEYS_LATER = 0.85f;

	private static float keys(){
		return Statistics.nextMapOpen ? KEYS_LATER : KEYS;
	}

	private enum Cards {
		ANYWHERE( CityFind.Kind.LUMEN_L10, 55, CityFind.Kind.SCARLET_K560, 38, CityFind.Kind.NOVA_N70, 5.5f, CityFind.Kind.STRATO_X80, 1.5f ),
		SERVERS( CityFind.Kind.LUMEN_L10, 38, CityFind.Kind.SCARLET_K560, 42, CityFind.Kind.NOVA_N70, 15, CityFind.Kind.STRATO_X80, 5 ); //behind the server room's door

		private final Object[] all;

		Cards( Object... all ){
			this.all = all;
		}

		Item roll(){
			return new CityFind( (CityFind.Kind) pick( all ) );
		}
	}

	private enum Papers {
		HERE( CityFind.Kind.PAPERS_3, 100 );

		private final Object[] all;

		Papers( Object... all ){
			this.all = all;
		}

		Item roll(){
			return new CityFind( (CityFind.Kind) pick( all ) );
		}
	}

	private static final float SPECIAL = 45, SERVER_CARD = 60;

	public static ArrayList<Item> behind( CityKey.Kind room ){
		ArrayList<Item> all = new ArrayList<>();
		if (special( room ) != null && Random.Float( 100 ) < SPECIAL) all.add( new CityFind( special( room ) ) );
		if (room.compareTo( CityKey.Kind.DEPOT_VAULT ) >= 0){
			behindInPort( room, all );
			return all;
		}
		if (Random.Float( 100 ) < (room == CityKey.Kind.POLICE ? 50 : room == CityKey.Kind.BANK ? 20 : room == CityKey.Kind.VILLA ? 12 : 0)){
			//(only the police's gun cases are big enough for a vest)
			Item i;
			do i = Armour.LOCKED.roll(); while (room != CityKey.Kind.POLICE && i instanceof Vest);
			all.add( i );
		}
		//(the hospital's: a machine of its laboratory)
		if (room == CityKey.Kind.PHARMACY && Random.Int( 100 ) < 25) all.add( new CityMaterial( Random.Int( 2 ) == 0 ? CityMaterial.Kind.CENTRIFUGE : CityMaterial.Kind.PCR_MACHINE ) );
		if (room == CityKey.Kind.SERVER_ROOM && Random.Float( 100 ) < SERVER_CARD) all.add( Cards.SERVERS.roll() );
		return all;
	}

	private static void behindInPort( CityKey.Kind room, ArrayList<Item> all ){
		switch (room){
			case DEPOT_VAULT:
				if (Random.Int( 100 ) < 40) all.add( new CityMaterial( Random.Int( 2 ) == 0 ? CityMaterial.Kind.CENTRIFUGE : CityMaterial.Kind.PCR_MACHINE ) );
				break;
			case SEIZED:
				if (Random.Int( 100 ) < 20) all.add( new CityMaterial( CityMaterial.Kind.INHIBITOR ) );
				break;
			case CUSTOMS_CONTROL:
				if (Random.Int( 100 ) < 3) all.add( new CityFind( CityFind.Kind.MONOLITH_Z1 ) );
				if (Random.Int( 100 ) < 10) all.add( new CityFind( CityFind.Kind.PAPERS_3 ) );
				break;
			case ARMOURY:
				if (Random.Int( 100 ) < 60) all.add( issue() );
				if (Random.Int( 100 ) < 50){
					Item i;
					do i = Armour.LOCKED.roll(); while (!(i instanceof Plate));
					all.add( i );
				}
				//(the only sure place for them on this map)
				Item hard = (Item) Reflection.newInstance( (Class<?>) pick( of( Ammo9Ap.class, 26, Ammo545Ap.class, 30, Ammo556Ap.class, 18, Ammo762Ap.class, 16, Ammo762x54Ps.class, 10 ) ) );
				all.add( hard.quantity( Random.IntRange( 10, 24 ) ) );
				break;
			default:
				break;
		}
	}

	//a rifle of the army's with parts on it, out of its rack
	private static Item issue(){
		MagGun gun = (MagGun) Reflection.newInstance( (Class<?>) pick( of( Ak74m.class, 34, M4a1.class, 26, Akm.class, 18, Saiga12.class, 8, M1a.class, 7, M700.class, 5, Sr25.class, 4, Svds.class, 4, Sv98.class, 3 ) ) );
		dressed( gun, 45, true, 30 );
		if (gun instanceof InnerGun) ((InnerGun) gun).with( 0 );
		else {
			Magazine mag = (Magazine) Reflection.newInstance( gun.magazine() );
			mag.with( 0 );
			mag.identify();
			gun.loadedWith( mag );
		}
		return gun.identify();
	}

	private static boolean port(){ return com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel.port(); }

	public static CityFind.Kind special( CityKey.Kind room ){
		switch (room){
			case DEPOT_VAULT:     return CityFind.Kind.STRATO_X80;
			case SEIZED:          return CityFind.Kind.GOLD_COINS;
			case CUSTOMS_CONTROL: return CityFind.Kind.CIPHER_DEVICE;
			case TANK_CONTROL:    return CityFind.Kind.CONTROLLER;
			case ARMOURY:         return null;
			case SMUGGLERS:       return CityFind.Kind.ANTIQUE_VASE;
			case HARBOUR_CHIEF:   return CityFind.Kind.SEXTANT;
			case BANK:        return CityFind.Kind.GOLD_COINS;
			case CLUB:        return CityFind.Kind.SECRET_LEDGER;
			case VILLA:       return CityFind.Kind.DIAMOND_BRACELET;
			case POLICE:      return CityFind.Kind.SEIZED_DIAMOND;
			case SERVER_ROOM: return CityFind.Kind.LAPTOP;
			case STUDY:       return CityFind.Kind.POCKET_WATCH;
			case PHARMACY:    return CityFind.Kind.DEFIBRILLATOR;
			default:          return CityFind.Kind.CIGARS;
		}
	}

	private enum Armour {
		ANYWHERE( 0.45f, Plate.Kind.REPLICA, 16, Plate.Kind.HAND_CUT, 13, Plate.Kind.LUMIS_A2, 14, Plate.Kind.WHISPER_P3, 8, Plate.Kind.ORCA_T3, 8, Plate.Kind.OLDFORGE_S3, 10,
				Vest.Kind.HARBORLINE_N2, 6, Vest.Kind.OLDGUARD_T2, 8, Vest.Kind.CITYSHIELD_N3, 2, Vest.Kind.IRONBACK_S3, 4, Vest.Kind.COASTGUARD, 6, Vest.Kind.PATROL, 4, Vest.Kind.SLIT, 1,
				com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.OLDTANKER_L1, 10, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.CITYGUARD_P2, 7, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.IRONPOT_S3, 3, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.DUNE_N3, 1,
				com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.BEACON, 5, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.LITTLEBIRD, 3, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.HARBORTON, 3, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.SONAR, 0.7f ),
		GUARDED( 0.65f, Plate.Kind.WHISPER_P3, 17, Plate.Kind.ORCA_T3, 18, Plate.Kind.OLDFORGE_S3, 21, Plate.Kind.NORDIC_P4, .55f, Plate.Kind.HELIX_T4, .45f, Plate.Kind.BRONCO_S4, .75f,
				Vest.Kind.CITYSHIELD_N3, 10, Vest.Kind.IRONBACK_S3, 11, Vest.Kind.CORAL_C4, .3f, Vest.Kind.PATROL, 9, Vest.Kind.COASTGUARD, 6, Vest.Kind.RANGER, 4, Vest.Kind.SLIT, 2,
				com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.CITYGUARD_P2, 6, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.IRONPOT_S3, 8, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.DUNE_N3, 6, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.SCOUT_H4, .2f, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.SENTINEL_N4, .2f,
				com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.HARBORTON, 4, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.SONAR, 3, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.OWL, 1.5f ),
		LOCKED( 0.85f, Plate.Kind.WHISPER_P3, 18, Plate.Kind.ORCA_T3, 22, Plate.Kind.OLDFORGE_S3, 18, Plate.Kind.NORDIC_P4, 2, Plate.Kind.HELIX_T4, 2, Plate.Kind.BRONCO_S4, 2, Plate.Kind.WHITECAP_C5, .3f, Plate.Kind.LATTICE_H5, .3f, Plate.Kind.KABAL_S5, .3f, Vest.Kind.RANGER, 14, Vest.Kind.BREACHER, 12, Vest.Kind.BASTION, 10,
				com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.IRONPOT_S3, 8, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.DUNE_N3, 7, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.GARGOYLE_H5, .3f, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.ANVIL_T5, .2f, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.OWL, 6, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.ECHOLINE, 6 ),
		SCRAP( 0.7f, Plate.Kind.HAND_CUT, 100 );

		private final float least; //how much is left of it at the least
		private final Object[] all;

		Armour( float least, Object... all ){
			this.least = least;
			this.all = all;
		}

		private static final float LATER = 1.7f, PORT = 1.55f;

		private Object draw(){
			float more = port() ? PORT : Statistics.nextMapOpen ? LATER : 1;
			if (more == 1) return pick( all );
			Object[] now = all.clone();
			for (int i = 0; i < now.length; i += 2){
				int level = now[i] instanceof Plate.Kind ? ((Plate.Kind) now[i]).level : now[i] instanceof Vest.Kind ? ((Vest.Kind) now[i]).level
						: now[i] instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind ? ((com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind) now[i]).level : 0;
				if (level == 4) now[i + 1] = ((Number) now[i + 1]).floatValue() * more;
			}
			return pick( now );
		}

		private Plate plate( Plate.Kind kind ){
			return new Plate( kind ).left( Math.round( kind.most * Random.Float( least, 1f ) ) );
		}

		Item roll(){
			Object o = draw();
			if (o instanceof Plate.Kind) return plate( (Plate.Kind) o );
			if (o instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind) return new com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset( (com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind) o );
			if (o instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind) return new com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet( (com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind) o ).left( Math.round( ((com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind) o).most * Random.Float( least, 1f ) ) );
			Vest vest = new Vest( (Vest.Kind) o );
			if (!vest.kind().carrier()){
				for (boolean behind : new boolean[]{ false, true }) vest.left( Math.round( vest.most( behind ) * Random.Float( least, 1f ) ), behind );
				return vest;
			}
			//one in two still has a plate in front, and half of those one behind
			for (boolean behind : new boolean[]{ false, true }){
				if (Random.Int( 2 ) == 0) break;
				Object p;
				do p = draw(); while (!(p instanceof Plate.Kind) || ((Plate.Kind) p).level > vest.kind().takes);
				vest.with( plate( (Plate.Kind) p ), behind );
			}
			return vest;
		}
	}

	//--- what enemies wear (Raider.dress), of just this class; and how worn it is
	private static final float WORN_LEAST = 0.35f;

	private static float leftOf( int most ){ return Math.max( 1, Math.round( most * Random.Float( WORN_LEAST, 0.95f ) ) ); }

	private static Plate.Kind plateOf( int level ){
		ArrayList<Plate.Kind> all = new ArrayList<>();
		for (Plate.Kind k : Plate.Kind.values()) if (k.level == level && k != Plate.Kind.REPLICA) all.add( k );
		//(now and then someone was taken in by the toy)
		return level == 1 && Random.Int( 4 ) == 0 ? Plate.Kind.REPLICA : Random.element( all );
	}

	public static final int[] PLATES_RAIDER = { 20, 38, 7, 35 }, PLATES_SOLDIER = { 5, 24, 3, 68 };

	public static Vest wornVest( int level, int[] plates ){
		ArrayList<Vest.Kind> all = new ArrayList<>();
		for (Vest.Kind k : Vest.Kind.values()) if (k.level == level) all.add( k );
		if (!all.isEmpty() && Random.Int( 2 ) == 0){
			Vest v = new Vest( Random.element( all ) );
			for (boolean behind : new boolean[]{ false, true }) v.left( leftOf( v.most( behind ) ), behind );
			return v;
		}
		Vest v = new Vest( (Vest.Kind) pick( of( Vest.Kind.COASTGUARD, 45, Vest.Kind.PATROL, 45, Vest.Kind.SLIT, 10 ) ) );
		Plate.Kind k = plateOf( level );
		int has = Random.chances( new float[]{ plates[0], plates[1], plates[2], plates[3] } );
		if (has == 1 || has == 3) v.with( new Plate( k ).left( leftOf( k.most ) ), false );
		if (has >= 2) v.with( new Plate( k ).left( leftOf( k.most ) ), true );
		return v;
	}

	public static com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet wornHelmet( int level ){
		ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind> all = new ArrayList<>();
		for (com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind k : com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind.values()) if (k.level == level) all.add( k );
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.Kind k = Random.element( all );
		return new com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet( k ).left( leftOf( k.most ) );
	}

	//the police's and the government's boxes (BayData's names)
	private static boolean guarded( String place ){
		return "POLICE".equals( place ) || "POST".equals( place ) || "CUSTOMS".equals( place ) || "CUSTOMS_CELLAR".equals( place );
	}

	//what a raider has on him besides his gun; mostly nothing
	public static Item carried(){
		if (Random.Float( 100 ) < 7 * keys()) return Key.PERSON.roll();
		if (Random.Int( 100 ) < 11) return new CityFind( (CityFind.Kind) pick( of( CityFind.Kind.LIGHTER, 45, CityFind.Kind.TOURIST_MAP, 25, CityFind.Kind.USB_STICK, 15, CityFind.Kind.RADIO, 15 ) ) );
		return null;
	}

	//what a raider leaves for others: what is needed to build with, and what is worth next to nothing (else the hideout's first facilities might have nothing to be made of)
	public static boolean leftBehind( Item i ){
		return i instanceof CityMaterial && ((CityMaterial) i).kind() != CityMaterial.Kind.AETHER_CRYSTAL && ((CityMaterial) i).kind() != CityMaterial.Kind.INHIBITOR || i instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack || i.value() < 4;
	}

	public static ArrayList<Item> issued( CityKey.Kind door ){
		ArrayList<Item> all = new ArrayList<>();
		if (door != null && Random.Float( 100 ) < 15 * keys()) all.add( new CityKey( door ) );
		if (Random.Int( 100 ) < 32) all.add( ammo() );
		if (Random.Int( 100 ) < 10) all.add( Medicine.CABINET.roll() );
		if (Random.Int( 100 ) < 8) all.add( new CityFood( CityFood.Kind.COMBAT_RATION ) );
		if (Random.Int( 100 ) < 5) all.add( new CityFind( CityFind.Kind.PATROL_TABLE ) );
		if (Random.Int( 100 ) < 2) all.add( new CityMaterial( CityMaterial.Kind.INHIBITOR ) );
		return all;
	}

	private static class Table {
		private Object[] rare = {};

		//rolled before all the rest: what, and its chance in percent
		Table rare( Object... pairs ){
			rare = pairs;
			return this;
		}

		final float[] count; //the chance of 0, 1, 2, 3 things
		final Object[] all; //what and its weight, in turns; 100 in all
		final Object[] dear;
		int least = 2, most = 3;

		Table money( int least, int most ){
			this.least = least;
			this.most = most;
			return this;
		}

		Table( float[] count, Object[] all, Object... dear ){
			this.count = count;
			this.all = all;
			this.dear = dear;
		}

		Item roll(){
			Object o = null;
			float r = Random.Float( 100 );
			for (int i = 0; i < rare.length && o == null; i += 2) if ((r -= ((Number) rare[i + 1]).floatValue() * (rare[i] instanceof Key ? keys() : 1)) < 0) o = rare[i];
			if (o instanceof CityMaterial.Kind) return new CityMaterial( (CityMaterial.Kind) o );
			if (o instanceof CityFind.Kind) return new CityFind( (CityFind.Kind) o );
			if (o instanceof Key) return ((Key) o).roll();
			if (o instanceof Cards) return ((Cards) o).roll();
			if (o instanceof Papers) return ((Papers) o).roll();
			if (o instanceof Armour) return ((Armour) o).roll();
			if (o instanceof Packs) return ((Packs) o).roll();
			o = pick( all );
			if (o == Sort.DEAR) return (Item) Reflection.newInstance( (Class<?>) pick( dear ) );
			if (o == Sort.MONEY) return new Banknotes( Random.IntRange( least, most ) );
			if (o == Sort.AMMO) return ammo();
			if (o == Sort.GUNS) return guns();
			//(one that stands where nobody guards it was mostly emptied of them)
			if (o == Sort.NADES) return guardedNow || Random.Int( 5 ) < 2 ? grenade() : roll();
			if (o instanceof Medicine) return ((Medicine) o).roll();
			if (o instanceof CityFood.Kind) return new CityFood( (CityFood.Kind) o );
			if (o instanceof CityMedicine.Kind) return new CityMedicine( (CityMedicine.Kind) o );
			if (o instanceof CityFind.Kind) return new CityFind( (CityFind.Kind) o );
			if (o instanceof Cards) return ((Cards) o).roll();
			if (o instanceof Armour) return ((Armour) o).roll();
			return new CityMaterial( (CityMaterial.Kind) o );
		}
	}

	//these are found a few together, each in its own cells; everything else one by one
	private static int more( Item i ){
		if (!(i instanceof CityMaterial)) return 0;
		CityMaterial.Kind k = ((CityMaterial) i).kind();
		return k == CityMaterial.Kind.BOLTS || k == CityMaterial.Kind.SCRAP_METAL || k == CityMaterial.Kind.BOARD ? Random.IntRange( 0, 2 ) : 0;
	}

	private static Object[] of( Object... pairs ){
		return pairs;
	}

	private static Object pick( Object[] pairs ){
		float[] w = new float[pairs.length / 2];
		for (int i = 0; i < w.length; i++) w[i] = ((Number) pairs[i * 2 + 1]).floatValue();
		return pairs[Random.chances( w ) * 2];
	}

	//a handful of loose rounds
	private static final int AMMO_MIN = 4, AMMO_MAX = 10;

	private static final Object[] ROUNDS = of( Ammo9.class, 42, Ammo45.class, 10, Ammo12.class, 21, Ammo762.class, 13, Ammo545.class, 7, Ammo556.class, 3, Ammo762x54.class, 2, Ammo9Hp.class, 2,
			Ammo9Gt.class, 2, Ammo45Match.class, .8f, Ammo545T.class, .8f, Ammo12Dual.class, 1, Ammo12Piranha.class, .6f, Ammo45Hp.class, .5f, Ammo12Magnum.class, .8f );
	private static final Object[] ROUNDS_GUARDED = of( Ammo9.class, 25, Ammo45.class, 5, Ammo12.class, 14, Ammo762.class, 14, Ammo545.class, 17, Ammo556.class, 9, Ammo762x51.class, 3, Ammo762x54.class, 2,
			Ammo9Ap.class, 5, Ammo45Hp.class, 2, Ammo12Slug.class, 2, Ammo545Ap.class, 1.2f, Ammo9Hp.class, .8f,
			Ammo9Gt.class, 1.5f, Ammo9Rip.class, .5f, Ammo45Match.class, 1, Ammo545T.class, 1.5f, Ammo545Us.class, .8f, Ammo545Hp.class, .6f, Ammo556T.class, 1.2f, Ammo556Sost.class, .5f, Ammo556Hp.class, .5f,
			Ammo762Hp.class, .6f, Ammo762Us.class, .6f, Ammo762x51Tcw.class, .6f, Ammo762x54Ps.class, .3f, Ammo12Piranha.class, .8f, Ammo12Dual.class, .8f, Ammo12Flechette.class, .4f, Ammo12Rip.class, .2f, Ammo762x51Hp.class, .4f, Ammo762x54Hp.class, .4f );
	//(once the port is open more of what goes through plates lies in the guarded places: of a hundred handfuls so many)
	private static final int HARD_LATER = 7;
	private static final Object[] ROUNDS_HARD = of( Ammo9Ap.class, 30, Ammo545Ap.class, 34, Ammo556Ap.class, 14, Ammo762Ap.class, 14, Ammo762x54Ps.class, 8 );
	public static Item ammo(){
		boolean hard = guardedNow && Statistics.nextMapOpen && !port() && Random.Int( 100 ) < HARD_LATER;
		Item i = (Item) Reflection.newInstance( (Class<?>) pick( hard ? ROUNDS_HARD : guardedNow ? ROUNDS_GUARDED : ROUNDS ) );
		boolean few = i instanceof Ammo12 || i instanceof Ammo762x54 || i instanceof Ammo762x51 || i instanceof Ammo9Ap || i instanceof Ammo545Ap || ((Ammo) i).roubles() >= 400;
		return i.quantity( few ? Random.IntRange( 2, 6 ) : Random.IntRange( AMMO_MIN, AMMO_MAX ) );
	}

	//while a box in a guarded place is being filled (fill)
	private static boolean guardedNow = false;

	private static final Object[] PARTS = of( GunPart.Kind.HIDER9, 9, GunPart.Kind.COMP9, 8, GunPart.Kind.REM_CHOKE, 4, GunPart.Kind.DTK1, 3, GunPart.Kind.SF3P, 3, GunPart.Kind.RMR, 8, GunPart.Kind.PK06, 8, GunPart.Kind.ROMEO5, 7,
			GunPart.Kind.MONSTRUM2, 3, GunPart.Kind.RK1, 7, GunPart.Kind.GOLIAF, 5, GunPart.Kind.BGV, 7, GunPart.Kind.AFG, 5, GunPart.Kind.SE5, 4, GunPart.Kind.SUPERCELL, 5, GunPart.Kind.UAS, 3, GunPart.Kind.CTR, 2,
			GunPart.Kind.TBL, 8, GunPart.Kind.XC1, 10, GunPart.Kind.M600, 6,
			GunPart.Kind.VORTEX, 3, GunPart.Kind.HIDER12, 5, GunPart.Kind.OKP7, 5, GunPart.Kind.KAC, 5, GunPart.Kind.PT1, 1.5f, GunPart.Kind.MOE, 3, GunPart.Kind.SOPMOD, 1, GunPart.Kind.LIMBSAVER, 4, GunPart.Kind.KLESCH2U, 6, GunPart.Kind.RK3, 4,
			GunPart.Kind.AGR47, 4, GunPart.Kind.MOEGRIP, 3, GunPart.Kind.HOGUE, 3, GunPart.Kind.STARK, 1, GunPart.Kind.HANDALL, 5, GunPart.Kind.GLR17, .5f, GunPart.Kind.B10, 1.5f, GunPart.Kind.B30, .3f, GunPart.Kind.MOEAK, 1.5f,
			GunPart.Kind.B11, .3f, GunPart.Kind.RIS, .2f, GunPart.Kind.MOESL, .2f, GunPart.Kind.TL99, .4f, GunPart.Kind.PMOE, .5f, GunPart.Kind.PR870, .4f, GunPart.Kind.SAIGAR, .2f, GunPart.Kind.CH_SKS, .3f, GunPart.Kind.CH_MOSIN, .05f );
	private static final Object[] PARTS_GUARDED = of( GunPart.Kind.NOVESKE, 5, GunPart.Kind.DTK1, 7, GunPart.Kind.SF3P, 6, GunPart.Kind.BRAKE51, 2, GunPart.Kind.OSPREY9, 4, GunPart.Kind.PBS4, 1, GunPart.Kind.COMPM4, 7, GunPart.Kind.EOTECH, 8,
			GunPart.Kind.MONSTRUM2, 8, GunPart.Kind.PRISM3, 6, GunPart.Kind.ACOG4, 3, GunPart.Kind.PSO1, 2, GunPart.Kind.NSPU, 1, GunPart.Kind.SHIFT, 7, GunPart.Kind.SE5, 6, GunPart.Kind.CTR, 6, GunPart.Kind.UAS, 4,
			GunPart.Kind.M600, 8, GunPart.Kind.XC1, 3, GunPart.Kind.TBL, 3, GunPart.Kind.PEQ15, 5, GunPart.Kind.MK7, 1.5f,
			GunPart.Kind.HYBRID46, 1, GunPart.Kind.VORTEX, 6, GunPart.Kind.HIDER12, 3, GunPart.Kind.OKP7, 6, GunPart.Kind.KAC, 6, GunPart.Kind.PT1, 3, GunPart.Kind.MOE, 5, GunPart.Kind.SOPMOD, 3, GunPart.Kind.LIMBSAVER, 3, GunPart.Kind.KLESCH2U, 6,
			GunPart.Kind.RK3, 5, GunPart.Kind.AGR47, 4, GunPart.Kind.MOEGRIP, 4, GunPart.Kind.HOGUE, 3, GunPart.Kind.STARK, 2, GunPart.Kind.HANDALL, 2, GunPart.Kind.GLR17, 1, GunPart.Kind.B10, 3, GunPart.Kind.B30, 1.5f, GunPart.Kind.MOEAK, 2,
			GunPart.Kind.B11, .6f, GunPart.Kind.RIS, .6f, GunPart.Kind.RIS2, .1f, GunPart.Kind.MOESL, .6f, GunPart.Kind.TL99, .6f, GunPart.Kind.PMOE, .5f, GunPart.Kind.PR870, .6f, GunPart.Kind.SAG, .1f, GunPart.Kind.SAIGAR, .5f,
			GunPart.Kind.CH_SKS, .3f, GunPart.Kind.CH_M1A, .1f, GunPart.Kind.CH_MOSIN, .1f, GunPart.Kind.CH_M700, .1f );

	//(at the port one in ten is of these: the rifles' suppressors, the long scopes)
	private static final Object[] PARTS_BEST = of( GunPart.Kind.OMEGA45, 18, GunPart.Kind.PBS1, 18, GunPart.Kind.AKSFOLD, 16, GunPart.Kind.RC2, 12, GunPart.Kind.SALVO12, 11, GunPart.Kind.SDN6, 9, GunPart.Kind.RAZOR6, 9, GunPart.Kind.MARK4, 7 );
	private static GunPart part( boolean guarded ){ return new GunPart( (GunPart.Kind) pick( guarded && port() && Random.Int( 10 ) == 0 ? PARTS_BEST : guarded ? PARTS_GUARDED : PARTS ) ); }

	//a handguard or a chassis made for this gun: those that cost most on half as many
	private static void fitOwn( TestGun gun, int chance, boolean opens ){
		if (Random.Int( 100 ) >= chance) return;
		ArrayList<GunPart.Kind> own = new ArrayList<>();
		for (GunPart.Kind k : GunPart.Kind.values()) if ((k.place == GunPart.HANDGUARD || k.chassis()) && (!opens || k.opens().contains( "D" ) && k.worth <= 30) && new GunPart( k ).fits( gun )) own.add( k );
		if (own.isEmpty()) return;
		GunPart.Kind k = Random.element( own );
		if (!opens && k.worth > 30 && Random.Int( 2 ) == 0) return;
		gun.fitted( k );
	}

	//a rail for a light, if it has none
	public static void railed( TestGun gun ){ if (!gun.hasPlace( GunPart.DEVICE )) fitOwn( gun, 100, true ); }

	//with something on this share of its places
	public static TestGun dressed( TestGun gun, int share, boolean soldier ){ return dressed( gun, share, soldier, soldier ? 20 : 8 ); }

	private static TestGun dressed( TestGun gun, int share, boolean soldier, int own ){
		fitOwn( gun, own, false );
		for (int place = 0; place < GunPart.PLACES; place++){
			//(a second device now and then, and never the like of the first)
			if (place == GunPart.STOCK || place == GunPart.HANDGUARD || !gun.hasPlace( place ) || Random.Int( 100 ) >= (place == GunPart.DEVICE2 ? share / 2 : share)) continue;
			if (place == GunPart.DEVICE2 && gun.part( GunPart.DEVICE ) == null) continue;
			for (int tries = 0; tries < 60; tries++){
				GunPart p = part( soldier || Random.Int( 5 ) == 0 );
				if (p.kind().place != GunPart.sort( place ) || !p.fits( gun ) || place == GunPart.DEVICE2 && gun.placeFor( p ) != place) continue;
				gun.fitted( p.kind() );
				break;
			}
		}
		return gun;
	}

	//what there is for guns in the game so far: mostly a magazine, now and then a gun, none of them full. The heavier the gun the rarer;
	// the long ones only where four cells in a row are free (fill)
	private static final Object[] MAGS = of( Mag365.class, 25, MagGlock.class, 22, MagM9a3.class, 11, MagM1911.class, 8, MagMp5.class, 13, ClipSks.class, 10, MagAk74.class, 3, MagAkm.class, 2, ClipMosin.class, 2, MagGlock33.class, 3, MagMp5Drum.class, 1,
			Mag365Long.class, 7, MagM9a3Long.class, 3, MagM1911Long.class, 2, MagAk45.class, .5f, MagAkm40.class, .3f );
	private static final Object[] MAGS_GUARDED = of( MagMp5.class, 20, MagAk74.class, 22, MagAkm.class, 14, MagStanag.class, 13, MagGlock.class, 9, MagGlock33.class, 6, MagMp5Drum.class, 3, ClipSks.class, 7, MagSaiga.class, 3, MagM1a.class, 2, MagM700.class, 1,
			MagM9a3Long.class, 1.5f, MagAk45.class, 5, MagAkm40.class, 3, MagAkmDrum.class, .4f, MagStanag20.class, 4, MagStanagDrum.class, .3f, MagSaiga10.class, .9f, MagSaigaDrum.class, .3f, MagM1a10.class, 1, MagM70010.class, .4f, ClipMosin.class, 1, MagSr2510.class, .15f, MagSvds.class, .15f, MagSv98.class, .15f );
	private static final Object[] MAGS_PORT = of( MagMp5.class, 14, MagAk74.class, 22, MagAkm.class, 16, MagStanag.class, 14, MagGlock.class, 5, MagGlock33.class, 6, MagMp5Drum.class, 3, ClipSks.class, 4, MagSaiga.class, 4, MagM1a.class, 2.5f, MagM700.class, 1.2f, MagM9a3Long.class, 1.5f, MagAk45.class, 5, MagAkm40.class, 3,
			MagAkmDrum.class, .6f, MagStanag20.class, 4, MagStanagDrum.class, .5f, MagSaiga10.class, 1.5f, MagSaigaDrum.class, .5f, MagM1a10.class, 1.2f, MagM70010.class, .7f, ClipMosin.class, .8f, MagSr25.class, .5f, MagSr2510.class, 1, MagSvds.class, 1, MagSvds20.class, .4f, MagSv98.class, 1 );
	private static final Object[] ARMS = of( P365.class, 26, Glock17.class, 20, M9a3.class, 13, M1911.class, 11, Mp133.class, 13, Sks.class, 8, Mp5.class, 4, M870.class, 2.5f, Mosin.class, 1.5f, Aks74u.class, 1 );
	private static final Object[] ARMS_GUARDED = of( Mp5.class, 20, Aks74u.class, 17, Ak74m.class, 13, Akm.class, 9, M870.class, 13, Mp153.class, 9, Sks.class, 6, Glock18.class, .5f, Saiga12.class, 3, M4a1.class, 4, M1a.class, 1.5f, M700.class, .5f, Mosin.class, 1, Sr25.class, .15f, Svds.class, .15f, Sv98.class, .15f );
	private static final Object[] ARMS_PORT = of( Mp5.class, 15, Aks74u.class, 15, Ak74m.class, 15, Akm.class, 11, M870.class, 9, Mp153.class, 9, Sks.class, 4, Glock18.class, 1, Saiga12.class, 5, M4a1.class, 7, M1a.class, 3, M700.class, 1.5f, Mosin.class, 1, Sr25.class, .8f, Svds.class, .9f, Sv98.class, .8f );

	private static final float NADES = 1.5f, NADES_GUARDED = 16;
	private static final Object[] NADES_HOME = of( TestGrenade.Kind.M67, 30, TestGrenade.Kind.V40, 35, TestGrenade.Kind.M7290, 10, TestGrenade.Kind.M18, 25 );
	private static final Object[] NADES_POST = of( TestGrenade.Kind.M67, 35, TestGrenade.Kind.V40, 15, TestGrenade.Kind.M7290, 27, TestGrenade.Kind.M18, 23 );

	private static final java.util.List<Object> BEST_ARMS = java.util.Arrays.asList( Sr25.class, Svds.class, Sv98.class, MagSr2510.class, MagSvds.class, MagSv98.class );
	private static Class<?> guarded( Object[] here, Object[] atPort ){
		if (port()) return (Class<?>) pick( atPort );
		Object o;
		do o = pick( here ); while (!Statistics.nextMapOpen && BEST_ARMS.contains( o ));
		return (Class<?>) o;
	}

	private static Item grenade(){ return new TestGrenade( (TestGrenade.Kind) pick( guardedNow ? NADES_POST : NADES_HOME ) ); }

	private static Item guns(){
		if (Random.Float( 100 ) < (guardedNow ? NADES_GUARDED : NADES)) return grenade();
		//(one in four is a part for one)
		if (Random.Int( 4 ) == 0) return part( guardedNow );
		if (Random.Int( 5 ) > 0){
			Magazine mag = (Magazine) Reflection.newInstance( (Class<?>) (guardedNow ? guarded( MAGS_GUARDED, MAGS_PORT ) : pick( MAGS )) );
			mag.with( Random.IntRange( 0, mag.capacity() * 6 / 10 ) );
			return mag.identify();
		}
		MagGun gun = (MagGun) Reflection.newInstance( (Class<?>) (guardedNow ? guarded( ARMS_GUARDED, ARMS_PORT ) : pick( ARMS )) );
		dressed( gun, guardedNow ? 14 : 6, guardedNow, 10 );
		if (gun instanceof InnerGun) ((InnerGun) gun).with( Random.IntRange( 0, 4 ) );
		else {
			Magazine mag = (Magazine) Reflection.newInstance( gun.magazine() );
			mag.with( Random.IntRange( 0, mag.capacity() * 6 / 10 ) );
			mag.identify();
			gun.loadedWith( mag );
		}
		return gun.identify();
	}

	private static final EnumMap<LootChest.Kind, Table> TABLES = new EnumMap<>( LootChest.Kind.class );
	static {
		TABLES.put( LootChest.Kind.CLOSET, new Table( new float[]{ 25, 45, 30, 0 }, of( CityMaterial.Kind.OLD_CLOTHES, 62, CityMaterial.Kind.CLEAN_CLOTH, 8, Sort.DEAR, 10, Sort.AMMO, 14, Sort.GUNS, 6 ),
				Perfume.class, 36, GoldNecklace.class, 22, PearlNecklace.class, 14, FilmCamera.class, 12, GoldRing.class, 10, Wristwatch.class, 6 ) );
		TABLES.put( LootChest.Kind.DRAWERS, new Table( new float[]{ 30, 45, 25, 0 }, of( CityMaterial.Kind.BATTERIES, 25, CityMaterial.Kind.LIGHT_BULB, 23, CityMaterial.Kind.WIRE, 14, CityMaterial.Kind.TAPE, 10, Sort.DEAR, 8, Sort.AMMO, 14, Sort.MONEY, 6 ),
				Perfume.class, 36, FountainPen.class, 28, GoldNecklace.class, 14, PearlNecklace.class, 10, GoldRing.class, 8, Wristwatch.class, 4 ) );
		TABLES.put( LootChest.Kind.CUPBOARD, new Table( new float[]{ 20, 45, 35, 0 }, of( CityMaterial.Kind.BOTTLED_WATER, 24, CityMaterial.Kind.GLASS_BOTTLE, 18, CityFood.Kind.CANNED_TUNA, 14, CityFood.Kind.NOODLES, 12, CityFood.Kind.CANNED_HAM, 10, CityMaterial.Kind.RICE, 8, CityMaterial.Kind.DETERGENT, 8, CityMaterial.Kind.COOKING_OIL, 8, CityMaterial.Kind.WATER_FILTER, 3, CityFood.Kind.CHOCOLATE_BAR, 3 ) ) );
		for (LootChest.Kind k : new LootChest.Kind[]{ LootChest.Kind.COUNTER, LootChest.Kind.SINK }) TABLES.put( k, TABLES.get( LootChest.Kind.CUPBOARD ) );
		//(drinks in the fridges, things to eat on the way on the shelves)
		TABLES.put( LootChest.Kind.DRINK_FRIDGE, new Table( new float[]{ 20, 45, 35, 0 }, of( CityMaterial.Kind.BOTTLED_WATER, 36, CityFood.Kind.CANNED_COFFEE, 28, CityFood.Kind.ENERGY_DRINK, 24, CityMaterial.Kind.GLASS_BOTTLE, 12 ) ).rare( CityFind.Kind.WINE, 2, CityFind.Kind.VODKA, 2 ) );
		TABLES.put( LootChest.Kind.SNACK_SHELF, new Table( new float[]{ 20, 45, 35, 0 }, of( CityFood.Kind.CHOCOLATE_BAR, 32, CityFood.Kind.JERKY, 26, CityFood.Kind.NOODLES, 24, CityFood.Kind.CANNED_TUNA, 10, CityMaterial.Kind.BATTERIES, 8 ) ).rare( CityFind.Kind.LIGHTER, 5 ) );
		TABLES.put( LootChest.Kind.UNDER_SINK, new Table( new float[]{ 30, 50, 20, 0 }, of( CityMaterial.Kind.DETERGENT, 20, CityMaterial.Kind.SOAP, 8, CityMaterial.Kind.WATER_PIPE, 26, CityMaterial.Kind.RUBBER_HOSE, 19, CityMedicine.Kind.BANDAGE, 12, CityMaterial.Kind.GLASS_BOTTLE, 11, CityMedicine.Kind.ASPIRIN, 4 ) ) );
		TABLES.put( LootChest.Kind.TOOLBOX, new Table( new float[]{ 15, 40, 30, 15 }, of( CityMaterial.Kind.NAIL_BOX, 20, CityMaterial.Kind.BOLTS, 20, CityMaterial.Kind.TAPE, 18, CityMaterial.Kind.WIRE, 14, CityMaterial.Kind.TOOL_SET, 12, CityMaterial.Kind.LIGHT_BULB, 8, CityMaterial.Kind.RUBBER_HOSE, 8 ) ) );
		TABLES.put( LootChest.Kind.PARTS_BOX, new Table( new float[]{ 20, 35, 30, 15 }, of( CityMaterial.Kind.SCRAP_METAL, 22, CityMaterial.Kind.BOLTS, 18, CityMaterial.Kind.STEEL_PLATE, 14, CityMaterial.Kind.MOTOR, 14, CityMaterial.Kind.WATER_PIPE, 10, CityMaterial.Kind.CAR_BATTERY, 8, CityMaterial.Kind.WIRE, 8, CityMaterial.Kind.RUBBER_ROLLER, 6 ) ) );
		TABLES.put( LootChest.Kind.GOODS, new Table( new float[]{ 20, 35, 30, 15 }, of( CityMaterial.Kind.BOARD, 20, CityFood.Kind.CANNED_TUNA, 6, CityFood.Kind.CANNED_HAM, 5, CityMaterial.Kind.RICE, 5, CityMaterial.Kind.TILES, 14, CityMaterial.Kind.BOTTLED_WATER, 12, CityMaterial.Kind.OLD_CLOTHES, 12, CityMaterial.Kind.SCRAP_METAL, 10, CityMaterial.Kind.WATER_FILTER, 8, CityMaterial.Kind.DETERGENT, 8 ) ) );
		TABLES.put( LootChest.Kind.REGISTER, new Table( new float[]{ 40, 60, 0, 0 }, of( Sort.MONEY, 100 ) ).money( 2, 4 ) );
		TABLES.put( LootChest.Kind.FILES, new Table( new float[]{ 35, 45, 20, 0 }, of( Sort.DEAR, 8, CityMaterial.Kind.BLACK_INK, 23, CityMaterial.Kind.BATTERIES, 25, CityMaterial.Kind.COLOUR_INK, 16, Sort.MONEY, 14, CityMaterial.Kind.CIRCUIT_BOARD, 8, CityMaterial.Kind.LIGHT_BULB, 6 ),
				FountainPen.class, 80, GoldRing.class, 13, Wristwatch.class, 7 ) );
		TABLES.put( LootChest.Kind.TRUNK, new Table( new float[]{ 30, 45, 25, 0 }, of( CityMaterial.Kind.DIESEL_CAN, 20, CityMaterial.Kind.SCRAP_METAL, 19, CityMaterial.Kind.CAR_BATTERY, 14, CityMaterial.Kind.OLD_CLOTHES, 12, CityMaterial.Kind.BOTTLED_WATER, 10, Sort.AMMO, 10, Sort.DEAR, 5, CityMaterial.Kind.TOOL_SET, 6, Sort.MONEY, 4 ),
				FilmCamera.class, 57, Perfume.class, 39, FalconStatue.class, 4 ) );
		TABLES.put( LootChest.Kind.MEDICINE, medicine( Medicine.CABINET ) );
		TABLES.put( LootChest.Kind.ELECTRONICS, new Table( new float[]{ 25, 50, 25, 0 }, of( CityMaterial.Kind.CIRCUIT_BOARD, 34, CityMaterial.Kind.WIRE, 28, CityMaterial.Kind.BATTERIES, 14, CityMaterial.Kind.MOTOR, 12, Sort.DEAR, 12 ),
				FilmCamera.class, 100 ).rare( CityFind.Kind.COOLING_FAN, 14, CityFind.Kind.USB_STICK, 5, CityFind.Kind.SSD, 4, Cards.ANYWHERE, 4 ) );
		TABLES.put( LootChest.Kind.AMMO_BOX, new Table( new float[]{ 15, 45, 40, 0 }, of( Sort.AMMO, 62, CityMaterial.Kind.GUNPOWDER, 30, Sort.NADES, 8 ) ) );
		TABLES.put( LootChest.Kind.GUN_CASE, new Table( new float[]{ 30, 50, 20, 0 }, of( Sort.GUNS, 60, Sort.AMMO, 40 ) ) );
		TABLES.put( LootChest.Kind.SAFE, new Table( new float[]{ 20, 50, 30, 0 }, of( Sort.DEAR, 60, Sort.MONEY, 40 ),
				GoldNecklace.class, 37, Wristwatch.class, 37, PearlNecklace.class, 26 ).money( 4, 8 ) );
	}

	//what someone will want one day, what is only sold (CityFind), and the keys, by where such things are kept
	static {
		TABLES.get( LootChest.Kind.CLOSET ).rare( Armour.ANYWHERE, 3.4f, Packs.CLOSET, 1.2f, Key.CLOTHES, 5, CityFind.Kind.LIGHTER, 3, CityFind.Kind.VODKA, 1, CityFind.Kind.RADIO, 0.5f );
		TABLES.get( LootChest.Kind.DRAWERS ).rare( Key.CLOTHES, 3, CityFind.Kind.LIGHTER, 5, CityFind.Kind.TOURIST_MAP, 5, CityFind.Kind.CALCULATOR, 4, CityFind.Kind.VODKA, 1, CityFind.Kind.USB_STICK, 2.5f );
		TABLES.get( LootChest.Kind.FILES ).rare( Key.PAPERS, 3, CityFind.Kind.COPY_PAPER, 8, CityFind.Kind.CALCULATOR, 6, CityFind.Kind.USB_STICK, 5, CityFind.Kind.SSD, 2.5f, CityFind.Kind.RESEARCH_NOTES, 0.6f, Papers.HERE, 0.17f );
		TABLES.get( LootChest.Kind.SAFE ).rare( Key.PAPERS, 6, Papers.HERE, 2.2f, CityFind.Kind.SSD, 8, CityFind.Kind.RESEARCH_NOTES, 5, CityFind.Kind.WINE, 2, CityFind.Kind.RADIO, 3 );
		TABLES.get( LootChest.Kind.TRUNK ).rare( Armour.ANYWHERE, 4, Packs.TRAVEL, 2.5f, Key.CLOTHES, 2, CityFind.Kind.TOURIST_MAP, 6, CityFind.Kind.LIGHTER, 4, CityFind.Kind.WHISKY, 1.5f, CityFind.Kind.RADIO, 2 );
		TABLES.get( LootChest.Kind.PARTS_BOX ).rare( Armour.SCRAP, 3 );
		TABLES.get( LootChest.Kind.TOOLBOX ).rare( Key.PERSON, 1.5f, CityFind.Kind.LIGHTER, 3 );
		TABLES.get( LootChest.Kind.CUPBOARD ).rare( CityFind.Kind.VODKA, 1.5f, CityFind.Kind.WHISKY, 1, CityFind.Kind.WINE, 1 );
		TABLES.get( LootChest.Kind.MEDICINE ).rare( Key.WARD, 1.5f, CityFind.Kind.RESEARCH_NOTES, 0.4f );
		//(what the government left)
		TABLES.get( LootChest.Kind.AMMO_BOX ).rare( Armour.GUARDED, 11, CityFind.Kind.PATROL_TABLE, 4 );
		TABLES.get( LootChest.Kind.GUN_CASE ).rare( Armour.GUARDED, 28, CityFind.Kind.PATROL_TABLE, 6 );
	}

	private enum Zone {
		LANE( 28, -60 ), SHORE( 28, 0 ), RAILS( 28, 40 ), TANKS( 25, 20 ), STORES( 22, 90 ), DOCKS( 22, -10 ), CONTAINERS( 22, 30 ), COLD( 20, 0 ), PIPES( 20, -30 ), SMUGGLERS( 20, 0 ), CUSTOMS( 15, 240 ), CELLAR( 15, 330 );

		private final int empty, better;

		Zone( int empty, int better ){
			this.empty = empty;
			this.better = better;
		}

		static Zone of( String place ){
			switch (place){
				case "FREIGHT": case "TRACKS": return RAILS;
				case "GAS_STATION": case "GARAGE": case "IRONWORKS": return LANE;
				case "DINER": case "PRINTERS": case "TERMINAL": return SHORE;
				case "TANKS": return TANKS;
				case "LOGISTICS": case "OFFICE": return STORES;
				case "SHIPYARD": return DOCKS;
				case "YARD": case "HARBOUR": return CONTAINERS;
				case "COLD": return COLD;
				case "PUMPS": return PIPES;
				case "SMUGGLERS": return SMUGGLERS;
				case "CUSTOMS": return CUSTOMS;
				case "CUSTOMS_CELLAR": return CELLAR;
				default: return LANE;
			}
		}

		//how many things: as in that kind of box, but for the empty ones
		int many( float[] count ){
			if (Random.Int( 100 ) < empty) return 0;
			return 1 + Random.chances( new float[]{ count[1], count[2], count[3] } );
		}
	}

	//in these the crates, bags and shelves hold what belongs there (Place), not what they would hold anywhere
	private static Table own( LootChest.Kind kind, String place ){
		//(the hospital's crates: what its laboratory used)
		if (kind == LootChest.Kind.GOODS && place.equals( "HOSPITAL" )) return LAB_CRATE;
		if (!port()) return null;
		if (kind == LootChest.Kind.SAFE) return PORT_SAFE;
		if (kind == LootChest.Kind.TOOLBOX) return PORT_TOOLS;
		if (kind == LootChest.Kind.ELECTRONICS) return PORT_DEVICES;
		if (kind == LootChest.Kind.LUGGAGE) return PLACES.get( Place.TERMINAL );
		if (kind != LootChest.Kind.GOODS && kind != LootChest.Kind.PARTS_BOX) return null;
		switch (place){
			case "COLD":      return PLACES.get( Place.COLD );
			case "YARD":      return PLACES.get( Place.YARD );
			case "SHIPYARD":  return PLACES.get( Place.SHIPYARD );
			case "TANKS":     return PLACES.get( Place.TANKS );
			case "PUMPS":     return PLACES.get( Place.PUMPS );
			case "SMUGGLERS": return PLACES.get( Place.SMUGGLERS );
			case "LOGISTICS": return PLACES.get( Place.LOGISTICS );
			case "FREIGHT":   return PLACES.get( Place.FREIGHT );
			case "PRINTERS":  return PLACES.get( Place.PRINTERS );
			case "IRONWORKS": return PLACES.get( Place.IRONWORKS );
			default:          return null;
		}
	}

	private static final Table LAB_CRATE = new Table( new float[]{ 15, 40, 45, 0 }, of( CityMaterial.Kind.REAGENT, 22, CityMaterial.Kind.ALCOHOL, 22, CityMaterial.Kind.GLASS_BOTTLE, 20, CityMaterial.Kind.DETERGENT, 10, CityMaterial.Kind.HAZMAT_CLOTH, 10,
			CityMaterial.Kind.LAB_SCALES, 6, CityMaterial.Kind.MICROSCOPE, 5, CityMaterial.Kind.CENTRIFUGE, 2.5f, CityMaterial.Kind.PCR_MACHINE, 2.5f ) );
	private static final Table PORT_SAFE = new Table( new float[]{ 20, 50, 30, 0 }, of( Sort.DEAR, 58, Sort.MONEY, 42 ), Wristwatch.class, 40, GoldNecklace.class, 30, GoldRing.class, 18, PearlNecklace.class, 12 ).money( 4, 8 )
			.rare( Key.PAPERS, 6, CityFind.Kind.SILVER_COIN, 14, Papers.HERE, 2.2f, CityFind.Kind.SSD, 7, CityFind.Kind.COMPASS, 5, CityFind.Kind.RESEARCH_NOTES, 3, CityFind.Kind.WINE, 2 );
	private static final Table PORT_TOOLS = new Table( new float[]{ 15, 40, 30, 15 }, of( CityMaterial.Kind.BOLTS, 22, CityMaterial.Kind.NAIL_BOX, 14, CityMaterial.Kind.TAPE, 14, CityMaterial.Kind.WIRE, 12, CityMaterial.Kind.TOOL_SET, 13, CityMaterial.Kind.BEARINGS, 4, CityFind.Kind.BOLT_CUTTER, 5, CityMaterial.Kind.GAUGE, 4, CityMaterial.Kind.RUBBER_HOSE, 7 ) )
			.rare( Key.PERSON, 1.5f, CityFind.Kind.LIGHTER, 3 );
	private static final Table PORT_DEVICES = new Table( new float[]{ 25, 50, 25, 0 }, of( CityMaterial.Kind.CIRCUIT_BOARD, 34, CityMaterial.Kind.WIRE, 24, CityMaterial.Kind.MOTOR, 14, CityMaterial.Kind.BATTERIES, 12, CityMaterial.Kind.GAUGE, 8, CityFind.Kind.RADIO, 8 ) )
			.rare( CityFind.Kind.SHIP_RADIO, 9, CityFind.Kind.COOLING_FAN, 10, CityFind.Kind.USB_STICK, 5, CityFind.Kind.SSD, 4, Cards.ANYWHERE, 4 );

	//what a container with its seal unbroken was loaded with: machine parts, electronics, medicine, luxuries, the army's things
	private static final float[] LOADS = { 32, 24, 18, 16, 10 };
	private static final Table[] LOADED = {
			new Table( null, of( CityMaterial.Kind.MOTOR, 30, CityMaterial.Kind.CIRCUIT_BOARD, 14, CityMaterial.Kind.STEEL_PLATE, 14, CityMaterial.Kind.TOOL_SET, 22, CityMaterial.Kind.BEARINGS, 10, CityFind.Kind.SHIP_RADIO, 8 ) ),
			new Table( null, of( Cards.SERVERS, 34, CityFind.Kind.SSD, 24, CityFind.Kind.COOLING_FAN, 16, CityMaterial.Kind.CIRCUIT_BOARD, 14, CityFind.Kind.RADIO, 12 ) ),
			new Table( null, of( Medicine.PRIZE, 44, CityMaterial.Kind.REAGENT, 34, CityMaterial.Kind.LAB_SCALES, 8, CityMaterial.Kind.MICROSCOPE, 10, CityMaterial.Kind.CENTRIFUGE, 7, CityMaterial.Kind.PCR_MACHINE, 7 ) ),
			new Table( null, of( CityFind.Kind.WHISKY, 20, CityFind.Kind.WINE, 24, CityFind.Kind.SAFFRON, 16, CityFind.Kind.COFFEE_BEANS, 14, Sort.DEAR, 20 ), Wristwatch.class, 45, GoldNecklace.class, 30, PearlNecklace.class, 25 ),
			new Table( null, of( Sort.AMMO, 40, Sort.GUNS, 34, Armour.GUARDED, 26 ) ) };

	private static Item[] sealed( LootChest chest, Heap in ){
		ArrayList<Item> all = new ArrayList<>();
		int load = Random.chances( LOADS );
		guardedNow = load == 4;
		for (int n = Random.IntRange( 2, 3 ); n > 0; n--) for (int tries = 0; tries < 20; tries++){
			Item i = LOADED[load].roll();
			if (!chest.findSpotInside( i, true )) continue;
			put( i, in, all );
			break;
		}
		guardedNow = false;
		return all.toArray( new Item[0] );
	}

	private static final float[] STREET = { 45, 40, 15, 0 };

	private enum Packs {
		CLOSET( com.shatteredpixel.shatteredpixeldungeon.items.gear.SlingBag.class, 48, com.shatteredpixel.shatteredpixeldungeon.items.gear.SchoolBag.class, 42, com.shatteredpixel.shatteredpixeldungeon.items.gear.SportsBag.class, 10 ),
		TRAVEL( com.shatteredpixel.shatteredpixeldungeon.items.gear.SlingBag.class, 25, com.shatteredpixel.shatteredpixeldungeon.items.gear.SchoolBag.class, 25, com.shatteredpixel.shatteredpixeldungeon.items.gear.SportsBag.class, 42, com.shatteredpixel.shatteredpixeldungeon.items.gear.HikingPack.class, 8 );

		private final Object[] all;

		Packs( Object... all ){
			this.all = all;
		}

		Item roll(){ return (Item) Reflection.newInstance( (Class<?>) pick( all ) ); }
	}

	private static Table medicine( Medicine which ){
		return new Table( new float[]{ 20, 45, 35, 0 }, of( which, 42, CityMaterial.Kind.GLASS_BOTTLE, 26, CityMaterial.Kind.ALCOHOL, 26, CityMaterial.Kind.DETERGENT, 6 ) );
	}
	private static final Table IN_PHARMACY = medicine( Medicine.PHARMACY );

	//what is in one of these, each thing to be found by searching. place: where it stands (Place's names, CAR or STREET)
	private static final float[] BAG = { 28, 42, 30, 0 };

	public static Item[] fill( LootChest.Kind kind, String place ){
		ArrayList<Item> all = new ArrayList<>();
		Table t = kind == LootChest.Kind.MEDICINE && "PHARMACY".equals( place ) ? IN_PHARMACY : TABLES.get( kind );
		Heap in = new Heap();
		in.chestKind = kind;
		LootChest chest = new LootChest( in );
		if (kind == LootChest.Kind.SEALED) return sealed( chest, in );
		Table own = own( kind, place );
		float[] count = t == null ? BAG : t.count;
		if (own != null) t = own;
		boolean street = "STREET".equals( place );
		Zone zone = !port() || street ? null : Zone.of( place );
		//(in a guarded place its armour is better)
		boolean guarded = guardedNow = guarded( place ) || kind == LootChest.Kind.GUN_CASE;
		//a vest takes most of a closet or a trunk, so it is laid in first or it would hardly ever find room
		float vest = kind == LootChest.Kind.CLOSET ? 1.1f : kind == LootChest.Kind.TRUNK ? 1.6f : kind == LootChest.Kind.GUN_CASE ? 8 : 0;
		if (vest > 0 && Random.Float( 100 ) < (guarded ? 25 : vest)){
			Item i;
			do i = (guarded ? Armour.GUARDED : Armour.ANYWHERE).roll(); while (!(i instanceof Vest));
			if (chest.findSpotInside( i, true )) put( i, in, all );
		}
		for (int n = zone != null ? zone.many( count ) : Random.chances( street ? STREET : count ); n > 0; n--){
			//(one there is no room left for is rolled again)
			for (int tries = 0; tries < 20; tries++){
				Item i = t.roll();
				if (zone != null) for (int more = Math.abs( zone.better ); more > 0; more -= 100) if (Random.Int( 100 ) < more){
					Item j = t.roll();
					i = zone.better > 0 == j.value() > i.value() ? j : i;
				}
				if (guarded && (i instanceof Plate || i instanceof Vest || i instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet || i instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset)) i = Armour.GUARDED.roll();
				if (!chest.findSpotInside( i, true )) continue;
				put( i, in, all );
				for (int m = more( i ); m > 0; m--){
					Item same = new CityMaterial( ((CityMaterial) i).kind() );
					if (chest.findSpotInside( same, true )) put( same, in, all );
				}
				break;
			}
		}
		guardedNow = false;
		return all.toArray( new Item[0] );
	}

	private static void put( Item i, Heap in, ArrayList<Item> all ){
		in.items.add( i );
		LootChest.hide( i );
		all.add( i );
	}

	//one of these is sure to be in one of the containers (the first raid is never without a set of tools and a can of diesel: the hideout's first
	// facilities need them). There is only that one raid so far: later ones must not call this
	public static void ensure( ArrayList<Heap> heaps, CityMaterial.Kind kind ){
		for (Heap h : heaps) for (Item i : h.items) if (i instanceof CityMaterial && ((CityMaterial) i).kind() == kind) return;
		ArrayList<Heap> any = new ArrayList<>( heaps );
		Random.shuffle( any );
		Item one = new CityMaterial( kind );
		for (Heap h : any){
			if (!new LootChest( h ).findSpotInside( one, true )) continue;
			LootChest.hide( one );
			h.items.add( one );
			return;
		}
	}

	//--- the floors where something dear may lie

	public enum Spot { HOUSE, SHOP, WORKS, OFFICE, MEDICAL, POLICE }

	private static final EnumMap<Spot, Table> PRIZES = new EnumMap<>( Spot.class );
	static {
		PRIZES.put( Spot.HOUSE, new Table( null, of( Sort.DEAR, 43, CityMaterial.Kind.BATTERIES, 22, Sort.AMMO, 20, Sort.GUNS, 15 ),
				GoldNecklace.class, 28, PearlNecklace.class, 25, CoffeePot.class, 23, Wristwatch.class, 12, FalconStatue.class, 6, FramedPainting.class, 6 ) );
		PRIZES.put( Spot.SHOP, new Table( null, of( Sort.DEAR, 32, CityMaterial.Kind.BATTERIES, 16, Sort.MONEY, 32, Sort.AMMO, 20 ),
				GoldNecklace.class, 40, CoffeePot.class, 34, Wristwatch.class, 20, FalconStatue.class, 6 ) );
		PRIZES.put( Spot.WORKS, new Table( null, of( Sort.DEAR, 30, CityMaterial.Kind.WIRE, 15, CityMaterial.Kind.TOOL_SET, 30, Sort.GUNS, 25 ),
				FilmCamera.class, 60, Wristwatch.class, 26, FalconStatue.class, 8, FramedPainting.class, 6 ) );
		PRIZES.put( Spot.OFFICE, new Table( null, of( Sort.DEAR, 30, CityMaterial.Kind.BATTERIES, 26, Sort.AMMO, 22, Sort.MONEY, 22 ),
				FountainPen.class, 50, FilmCamera.class, 24, Wristwatch.class, 14, FalconStatue.class, 6, FramedPainting.class, 6 ) );
		PRIZES.put( Spot.MEDICAL, new Table( null, of( Medicine.PRIZE, 40, Sort.DEAR, 25, CityMaterial.Kind.ALCOHOL, 20, CityMaterial.Kind.BATTERIES, 10, CityMaterial.Kind.INHIBITOR, 5 ),
				FountainPen.class, 50, FilmCamera.class, 24, Wristwatch.class, 14, FalconStatue.class, 6, FramedPainting.class, 6 ) );
		PRIZES.put( Spot.POLICE, new Table( null, of( Sort.AMMO, 35, Sort.GUNS, 35, Sort.DEAR, 30 ),
				Wristwatch.class, 40, GoldNecklace.class, 40, FalconStatue.class, 20 ) );
	}

	static {
		PRIZES.get( Spot.HOUSE ).rare( CityFind.Kind.WHISKY, 5, CityFind.Kind.WINE, 4, CityFind.Kind.SSD, 4 );
		PRIZES.get( Spot.SHOP ).rare( CityFind.Kind.VODKA, 5, CityFind.Kind.WHISKY, 4, CityFind.Kind.RADIO, 3 );
		PRIZES.get( Spot.WORKS ).rare( Cards.ANYWHERE, 5, CityFind.Kind.RADIO, 5 );
		PRIZES.get( Spot.OFFICE ).rare( CityFind.Kind.SSD, 8, Cards.ANYWHERE, 7, Papers.HERE, 1.4f, CityFind.Kind.RADIO, 5, CityFind.Kind.RESEARCH_NOTES, 3 );
		PRIZES.get( Spot.MEDICAL ).rare( CityFind.Kind.RESEARCH_NOTES, 12, Papers.HERE, 1.1f );
		PRIZES.get( Spot.POLICE ).rare( Armour.GUARDED, 25, CityFind.Kind.PATROL_TABLE, 15, Papers.HERE, 2.2f, CityFind.Kind.RADIO, 5 );
	}

	public static Item prize( Spot spot ){
		return PRIZES.get( spot ).roll();
	}

	//--- what lies about in a place, seen at once

	//how often there is something on such a floor, in the first days
	public static final int LYING = 50;

	public enum Place { HOUSE, STORE, DINER, LAUNDRY, HARDWARE, GARAGE, GAS_STATION, WAREHOUSE, AETHER,
			CLOTHES, MARKET, PHARMACY, POST, SCHOOL, ELECTRONICS, OFFICE, HOSPITAL, BANK, CLUB, POLICE, YACHT, HOTEL, SITE,
			FREIGHT, IRONWORKS, LOGISTICS, CUSTOMS, CUSTOMS_CELLAR, TANKS, PUMPS, PRINTERS, TERMINAL, HARBOUR, SHIPYARD, YARD, COLD, SMUGGLERS }

	private static final EnumMap<Place, Table> PLACES = new EnumMap<>( Place.class );
	static {
		PLACES.put( Place.HOUSE, new Table( null, of( CityMaterial.Kind.BOARD, 25, CityMaterial.Kind.BOTTLED_WATER, 20, CityMaterial.Kind.OLD_CLOTHES, 20, CityMaterial.Kind.RUBBER_HOSE, 15, CityFood.Kind.CHOCOLATE_BAR, 8, CityMaterial.Kind.RICE, 8, CityFood.Kind.JERKY, 4 ) ) );
		PLACES.put( Place.STORE, new Table( null, of( CityFood.Kind.CHOCOLATE_BAR, 16, CityFood.Kind.CANNED_COFFEE, 14, CityFood.Kind.NOODLES, 12, CityMaterial.Kind.BOTTLED_WATER, 12, CityFood.Kind.JERKY, 10, CityFood.Kind.ENERGY_DRINK, 10, CityMaterial.Kind.BATTERIES, 10, CityMaterial.Kind.LIGHT_BULB, 6, CityMaterial.Kind.DETERGENT, 6, CityMaterial.Kind.WATER_FILTER, 4 ) ) );
		PLACES.put( Place.DINER, new Table( null, of( CityMaterial.Kind.GLASS_BOTTLE, 50, CityMaterial.Kind.WATER_FILTER, 20, CityMaterial.Kind.RICE, 18, CityMaterial.Kind.COOKING_OIL, 18, CityFood.Kind.CANNED_HAM, 12 ) ) );
		PLACES.put( Place.LAUNDRY, new Table( null, of( CityMaterial.Kind.DETERGENT, 40, CityMaterial.Kind.OLD_CLOTHES, 35, CityMaterial.Kind.MOTOR, 15, CityMaterial.Kind.RUBBER_HOSE, 10 ) ) );
		PLACES.put( Place.HARDWARE, new Table( null, of( CityMaterial.Kind.NAIL_BOX, 20, CityMaterial.Kind.BOLTS, 16, CityMaterial.Kind.FLUORESCENT_TUBE, 16, CityMaterial.Kind.TILES, 14, CityMaterial.Kind.RUBBER_HOSE, 12, CityMaterial.Kind.BOARD, 12, CityMaterial.Kind.TOOL_SET, 10 ) ) );
		PLACES.put( Place.GARAGE, new Table( null, of( CityMaterial.Kind.SCRAP_METAL, 26, CityMaterial.Kind.STEEL_PLATE, 18, CityMaterial.Kind.RUBBER_HOSE, 16, CityMaterial.Kind.CAR_BATTERY, 14, CityMaterial.Kind.DIESEL_CAN, 14, CityMaterial.Kind.TAPE, 12 ) ) );
		PLACES.put( Place.GAS_STATION, new Table( null, of( CityMaterial.Kind.DIESEL_CAN, 52, CityMaterial.Kind.RUBBER_HOSE, 18, CityMaterial.Kind.CAR_BATTERY, 18, CityFood.Kind.CANNED_COFFEE, 7, CityFood.Kind.ENERGY_DRINK, 5 ) ) );
		PLACES.put( Place.WAREHOUSE, new Table( null, of( CityMaterial.Kind.BOARD, 28, CityMaterial.Kind.TILES, 18, CityMaterial.Kind.BOTTLED_WATER, 14, CityFood.Kind.CANNED_TUNA, 7, CityFood.Kind.NOODLES, 7, CityMaterial.Kind.STEEL_PLATE, 10, CityMaterial.Kind.WATER_FILTER, 8, CityMaterial.Kind.LEAD_TYPE, 8 ) ) );
		PLACES.put( Place.CLOTHES, new Table( null, of( CityMaterial.Kind.OLD_CLOTHES, 80, Sort.DEAR, 20 ), Perfume.class, 60, Wristwatch.class, 15, PearlNecklace.class, 15, GoldNecklace.class, 10 ) );
		PLACES.put( Place.MARKET, new Table( null, of( CityMaterial.Kind.RICE, 22, CityMaterial.Kind.COOKING_OIL, 12, CityMaterial.Kind.BOTTLED_WATER, 18, CityFood.Kind.CANNED_TUNA, 14, CityMaterial.Kind.GLASS_BOTTLE, 14, CityFood.Kind.CANNED_HAM, 12, CityFood.Kind.NOODLES, 10, CityFood.Kind.JERKY, 10 ) ) );
		PLACES.put( Place.PHARMACY, new Table( null, of( CityMaterial.Kind.GLASS_BOTTLE, 30, CityMaterial.Kind.ALCOHOL, 25, Medicine.PHARMACY, 20, CityMaterial.Kind.BOTTLED_WATER, 15, CityMaterial.Kind.DETERGENT, 10 ) ) );
		//(the government's posts)
		PLACES.put( Place.POST, new Table( null, of( Sort.AMMO, 30, CityFood.Kind.COMBAT_RATION, 25, CityMaterial.Kind.INHIBITOR, 15, CityMaterial.Kind.AETHER_METER, 15, CityMaterial.Kind.HAZMAT_CLOTH, 15 ) ) );
		PLACES.put( Place.SCHOOL, new Table( null, of( CityMaterial.Kind.FLUORESCENT_TUBE, 26, CityMaterial.Kind.BATTERIES, 16, CityMaterial.Kind.LIGHT_BULB, 14, CityMaterial.Kind.BLACK_INK, 14, CityMaterial.Kind.BOTTLED_WATER, 12, CityFood.Kind.CHOCOLATE_BAR, 10, CityMaterial.Kind.OLD_CLOTHES, 8 ) ) );
		PLACES.put( Place.ELECTRONICS, new Table( null, of( CityMaterial.Kind.WIRE, 30, CityMaterial.Kind.LIGHT_BULB, 20, CityMaterial.Kind.TAPE, 18, CityMaterial.Kind.BATTERIES, 18, CityMaterial.Kind.CIRCUIT_BOARD, 14 ) ) );
		PLACES.put( Place.OFFICE, new Table( null, of( CityMaterial.Kind.FLUORESCENT_TUBE, 32, CityMaterial.Kind.BLACK_INK, 14, CityMaterial.Kind.COLOUR_INK, 13, CityMaterial.Kind.RUBBER_ROLLER, 12, CityMaterial.Kind.BOTTLED_WATER, 10, CityFood.Kind.CANNED_COFFEE, 8, CityMaterial.Kind.WATER_FILTER, 7, CityFood.Kind.CHOCOLATE_BAR, 4 ) ) );
		PLACES.put( Place.HOSPITAL, new Table( null, of( CityMaterial.Kind.ALCOHOL, 28, Medicine.HOSPITAL, 24, CityMaterial.Kind.GLASS_BOTTLE, 20, CityMaterial.Kind.BOTTLED_WATER, 16, CityMaterial.Kind.DETERGENT, 12 ) ) );
		PLACES.put( Place.BANK, new Table( null, of( Sort.MONEY, 40, CityMaterial.Kind.BLACK_INK, 20, CityMaterial.Kind.FLUORESCENT_TUBE, 20, CityMaterial.Kind.BATTERIES, 20 ) ) );
		PLACES.put( Place.CLUB, new Table( null, of( CityMaterial.Kind.GLASS_BOTTLE, 40, CityFood.Kind.ENERGY_DRINK, 20, CityFood.Kind.CANNED_COFFEE, 16, CityMaterial.Kind.ALCOHOL, 14, CityFood.Kind.CHOCOLATE_BAR, 10 ) ) );
		PLACES.put( Place.POLICE, new Table( null, of( Sort.AMMO, 50, CityMaterial.Kind.BATTERIES, 20, CityFood.Kind.ENERGY_DRINK, 20, CityFood.Kind.COMBAT_RATION, 10 ) ) );
		PLACES.put( Place.YACHT, new Table( null, of( CityMaterial.Kind.RUBBER_HOSE, 24, CityMaterial.Kind.OLD_CLOTHES, 20, CityMaterial.Kind.TAPE, 18, CityMaterial.Kind.BATTERIES, 16, CityMaterial.Kind.BOARD, 12, CityFood.Kind.CANNED_COFFEE, 10 ) ) );
		PLACES.put( Place.HOTEL, new Table( null, of( CityMaterial.Kind.OLD_CLOTHES, 26, CityMaterial.Kind.DETERGENT, 20, CityMaterial.Kind.BOTTLED_WATER, 18, CityFood.Kind.CANNED_COFFEE, 14, CityFood.Kind.CHOCOLATE_BAR, 12, CityMaterial.Kind.BATTERIES, 10 ) ) );
		PLACES.put( Place.SITE, new Table( null, of( CityMaterial.Kind.BOARD, 28, CityMaterial.Kind.NAIL_BOX, 16, CityMaterial.Kind.SCRAP_METAL, 14, CityMaterial.Kind.WATER_PIPE, 14, CityMaterial.Kind.TILES, 12, CityMaterial.Kind.STEEL_PLATE, 8, CityMaterial.Kind.DIESEL_CAN, 8 ) ) );
		PLACES.put( Place.AETHER, new Table( null, of( CityMaterial.Kind.AETHER_CRYSTAL, 60, CityMaterial.Kind.BLACK_GLASS, 40 ) ) );
	}

	static {
		PLACES.get( Place.HOUSE ).rare( CityFind.Kind.LIGHTER, 4, CityFind.Kind.TOURIST_MAP, 3 );
		PLACES.get( Place.HOTEL ).rare( CityFind.Kind.TOURIST_MAP, 14, CityFind.Kind.LIGHTER, 4, CityFind.Kind.WINE, 3 );
		PLACES.get( Place.OFFICE ).rare( CityFind.Kind.COPY_PAPER, 10, CityFind.Kind.CALCULATOR, 6, CityFind.Kind.COOLING_FAN, 5, CityFind.Kind.USB_STICK, 2 );
		PLACES.get( Place.BANK ).rare( CityFind.Kind.CALCULATOR, 10, CityFind.Kind.COPY_PAPER, 8 );
		PLACES.get( Place.SCHOOL ).rare( CityFind.Kind.COPY_PAPER, 9, CityFind.Kind.CALCULATOR, 5, CityMaterial.Kind.LAB_SCALES, 1.5f, CityMaterial.Kind.MICROSCOPE, 1.5f );
		PLACES.get( Place.ELECTRONICS ).rare( CityFind.Kind.COOLING_FAN, 14, CityFind.Kind.USB_STICK, 5 );
		PLACES.get( Place.CLUB ).rare( CityFind.Kind.LIGHTER, 10, CityFind.Kind.VODKA, 4, CityFind.Kind.WHISKY, 2, CityFind.Kind.WINE, 2 );
		PLACES.get( Place.YACHT ).rare( CityFind.Kind.TOURIST_MAP, 6, CityFind.Kind.WHISKY, 3 );
		PLACES.get( Place.POST ).rare( CityFind.Kind.PATROL_TABLE, 12, Papers.HERE, 0.4f );
		PLACES.get( Place.POLICE ).rare( CityFind.Kind.PATROL_TABLE, 7 );
		//(the laboratory's things are about here too)
		PLACES.get( Place.HOSPITAL ).rare( CityMaterial.Kind.REAGENT, 8, CityMaterial.Kind.MICROSCOPE, 1.5f, CityMaterial.Kind.CENTRIFUGE, 0.8f, CityMaterial.Kind.PCR_MACHINE, 0.8f );
		PLACES.get( Place.PHARMACY ).rare( CityMaterial.Kind.REAGENT, 8, CityMaterial.Kind.LAB_SCALES, 2 );

		PLACES.put( Place.FREIGHT, new Table( null, of( CityMaterial.Kind.BOARD, 24, CityMaterial.Kind.SCRAP_METAL, 16, CityMaterial.Kind.BOLTS, 14, CityMaterial.Kind.BOTTLED_WATER, 12, CityMaterial.Kind.TILES, 10, CityFood.Kind.CANNED_TUNA, 8, CityFood.Kind.CANNED_HAM, 8, CityMaterial.Kind.RICE, 8 ) ).rare( CityMaterial.Kind.LAB_SCALES, 2 ) );
		PLACES.put( Place.IRONWORKS, new Table( null, of( CityMaterial.Kind.STEEL_PLATE, 24, CityMaterial.Kind.SCRAP_METAL, 22, CityMaterial.Kind.BOLTS, 18, CityMaterial.Kind.NAIL_BOX, 12, CityMaterial.Kind.WIRE, 10, CityMaterial.Kind.TOOL_SET, 8 ) ) );
		PLACES.put( Place.LOGISTICS, new Table( null, of( CityMaterial.Kind.BOARD, 22, CityMaterial.Kind.TILES, 14, CityMaterial.Kind.BOTTLED_WATER, 12, CityFind.Kind.COFFEE_BEANS, 4, CityFood.Kind.CANNED_TUNA, 8, CityFood.Kind.NOODLES, 8, CityMaterial.Kind.STEEL_PLATE, 10, CityMaterial.Kind.WATER_FILTER, 8, CityMaterial.Kind.BEARINGS, 3 ) ) );
		for (Place p : new Place[]{ Place.CUSTOMS, Place.CUSTOMS_CELLAR }) PLACES.put( p, new Table( null, of( Sort.AMMO, 34, CityFood.Kind.COMBAT_RATION, 24, CityMaterial.Kind.INHIBITOR, 12, CityMaterial.Kind.AETHER_METER, 15, CityMaterial.Kind.HAZMAT_CLOTH, 15 ) ).rare( CityFind.Kind.PATROL_TABLE, 10, CityMaterial.Kind.LAB_SCALES, 4, CityMaterial.Kind.MICROSCOPE, 3, CityMaterial.Kind.CENTRIFUGE, 1, CityMaterial.Kind.PCR_MACHINE, 1, Papers.HERE, 0.6f ) );
		for (Place p : new Place[]{ Place.TANKS, Place.PUMPS }) PLACES.put( p, new Table( null, of( CityMaterial.Kind.DIESEL_CAN, 24, CityMaterial.Kind.RUBBER_HOSE, 16, CityMaterial.Kind.WATER_PIPE, 14, CityMaterial.Kind.MOTOR, 12, CityMaterial.Kind.BOLTS, 12, CityMaterial.Kind.WATER_FILTER, 8, CityMaterial.Kind.GAUGE, 8, CityMaterial.Kind.CIRCUIT_BOARD, 6 ) ) );
		PLACES.put( Place.PRINTERS, new Table( null, of( CityMaterial.Kind.BLACK_INK, 24, CityMaterial.Kind.COLOUR_INK, 22, CityMaterial.Kind.LEAD_TYPE, 20, CityMaterial.Kind.RUBBER_ROLLER, 16, CityMaterial.Kind.DETERGENT, 10, CityFind.Kind.COPY_PAPER, 8 ) ) );
		PLACES.put( Place.TERMINAL, new Table( null, of( CityMaterial.Kind.OLD_CLOTHES, 25, Sort.DEAR, 16, CityMaterial.Kind.BATTERIES, 14, CityFind.Kind.COMPASS, 3, CityFood.Kind.CHOCOLATE_BAR, 12, CityMaterial.Kind.BOTTLED_WATER, 12, Medicine.CABINET, 10, Sort.MONEY, 8 ),
				Perfume.class, 34, GoldNecklace.class, 20, FilmCamera.class, 18, PearlNecklace.class, 12, Wristwatch.class, 10, GoldRing.class, 6 ) );
		PLACES.put( Place.HARBOUR, new Table( null, of( CityMaterial.Kind.FLUORESCENT_TUBE, 26, CityMaterial.Kind.BLACK_INK, 14, CityMaterial.Kind.BATTERIES, 16, CityMaterial.Kind.BOTTLED_WATER, 14, CityFood.Kind.CANNED_COFFEE, 14, CityMaterial.Kind.WIRE, 16 ) ).rare( CityFind.Kind.COMPASS, 6, CityFind.Kind.SHIP_RADIO, 8, CityFind.Kind.SILVER_COIN, 6 ) );
		PLACES.put( Place.SHIPYARD, new Table( null, of( CityMaterial.Kind.STEEL_PLATE, 20, CityMaterial.Kind.SCRAP_METAL, 16, CityMaterial.Kind.BOLTS, 12, CityMaterial.Kind.WIRE, 12, CityMaterial.Kind.TOOL_SET, 10, CityMaterial.Kind.MOTOR, 8, CityMaterial.Kind.BEARINGS, 3, CityMaterial.Kind.DIESEL_CAN, 6, CityFind.Kind.BOLT_CUTTER, 6, CityMaterial.Kind.TAPE, 4 ) ).rare( CityFind.Kind.SHIP_RADIO, 3 ) );
		PLACES.put( Place.YARD, new Table( null, of( CityMaterial.Kind.BOARD, 16, CityMaterial.Kind.SCRAP_METAL, 14, CityMaterial.Kind.OLD_CLOTHES, 10, CityMaterial.Kind.MOTOR, 10, CityMaterial.Kind.WIRE, 10, CityMaterial.Kind.TILES, 8, CityMaterial.Kind.CIRCUIT_BOARD, 8, CityMaterial.Kind.WATER_FILTER, 6, CityMaterial.Kind.TOOL_SET, 6, CityMaterial.Kind.BEARINGS, 3, CityFind.Kind.COFFEE_BEANS, 3 ) ) );
		PLACES.put( Place.COLD, new Table( null, of( CityFood.Kind.CANNED_HAM, 22, CityFood.Kind.CANNED_TUNA, 20, Medicine.HOSPITAL, 18, CityFood.Kind.COMBAT_RATION, 12, CityMaterial.Kind.BOTTLED_WATER, 12, CityMaterial.Kind.REAGENT, 10, CityMaterial.Kind.COOKING_OIL, 6 ) ) );
		PLACES.put( Place.SMUGGLERS, new Table( null, of( Sort.MONEY, 22, Sort.AMMO, 18, Sort.GUNS, 18, CityMaterial.Kind.GUNPOWDER, 12, CityFind.Kind.VODKA, 6, CityFind.Kind.WHISKY, 3, CityFind.Kind.WINE, 3, Sort.DEAR, 12, CityFind.Kind.FORGED_PASS, 5, CityFind.Kind.SAFFRON, 3 ),
				Wristwatch.class, 40, GoldNecklace.class, 25, PearlNecklace.class, 20, FilmCamera.class, 15 ).money( 3, 7 ) );
	}

	public static Item lying( Place place ){
		return PLACES.get( place ).roll();
	}
}
