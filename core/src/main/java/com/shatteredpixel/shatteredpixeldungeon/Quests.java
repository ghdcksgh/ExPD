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
package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.items.Banknotes;
import com.shatteredpixel.shatteredpixeldungeon.items.Counter;
import com.shatteredpixel.shatteredpixeldungeon.items.HandOver;
import com.shatteredpixel.shatteredpixeldungeon.items.Trade;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.food.CityFood;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.*;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.*;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind;
import com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.PortLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrintlaneLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.QuestTalk;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndFound;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGuide;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuests;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import static com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial.Kind.*;

public class Quests {

	public static final String MAN = HideoutLevel.MAN, WOMAN = HideoutLevel.WOMAN, SCI = PrintlaneLevel.MAN, OWNER = HideoutLevel.OWNER, SMUGGLER = "smuggler", WOUNDED = "wounded", STRANGER = "stranger";

	private static final boolean BAY = false, PORT = true;

	public enum Do { BRING, USE, ROOMS, LEAVE, SEE, EAT, SELL, ARMOUR, SEAL, RAIDS }

	//--- one stage of one

	public static class Step {
		public final Do what;
		public final boolean port;
		public final int n; //turns, or how many
		public final int[] at; //x, y, x, y ..
		public final LinkedHashMap<Object, Integer> takes = new LinkedHashMap<>();
		public String view = null; //what he sees from there (WndFound)
		int noise = 0;
		Object needs = null; //to have on him; used up if it is a bandage or the like
		boolean spends = false;
		Runnable then = null;
		//what has to be in one of these boxes: x, y, w, h, or behind this lock
		final ArrayList<Object[]> hides = new ArrayList<>();

		private Step( Do what, boolean port, int n, int... at ){
			this.what = what;
			this.port = port;
			this.n = n;
			this.at = at;
		}

		Step loud( int cells ){ noise = cells; return this; }
		Step shows( String view ){ this.view = view; return this; }
		Step with( Object kind, boolean spends ){ needs = kind; this.spends = spends; return this; }
		Step then( Runnable r ){ then = r; return this; }
		Step hide( Object kind, int n, int x, int y, int w, int h ){ hides.add( new Object[]{ kind, n, new int[]{ x, y, w, h } } ); return this; }
		Step hide( Object kind, int n, CityKey.Kind lock ){ hides.add( new Object[]{ kind, n, lock } ); return this; }

		public int width(){ return port ? com.shatteredpixel.shatteredpixeldungeon.levels.PortData.W : com.shatteredpixel.shatteredpixeldungeon.levels.BayData.W; }
		public int cell( int i ){ return at[i * 2] + at[i * 2 + 1] * width(); }
		public int cells(){ return at.length / 2; }
	}

	private static Step bring( boolean port, Object... all ){
		Step s = new Step( Do.BRING, port, 0 );
		for (int i = 0; i < all.length; i += 2) s.takes.put( all[i], (Integer) all[i + 1] );
		return s;
	}
	private static Step use( boolean port, int turns, int... at ){ return new Step( Do.USE, port, turns, at ); }

	//tuna or ham: either does
	public static final Object CANS = "cans";

	//--- one of them

	public static class Quest {
		public final String id, who;
		public final String[] after;
		public final Step[] steps;
		public final ArrayList<String> guides = new ArrayList<>();
		private Supplier<List<Item>> given = ArrayList::new, gain = ArrayList::new;
		//may his things be brought in any order
		boolean any = false;
		//what is handed over in the middle, after this stage
		private int mid = -1;
		private Supplier<List<Item>> midGives = null;
		Runnable then = null;

		private Quest( String id, String who, String after, Step... steps ){
			this.id = id;
			this.who = who;
			this.after = after.isEmpty() ? new String[0] : after.split( " " );
			this.steps = steps;
		}

		Quest given( Supplier<List<Item>> s ){ given = s; return this; }
		Quest gain( Supplier<List<Item>> s ){ gain = s; return this; }
		Quest any(){ any = true; return this; }
		Quest mid( int after, Supplier<List<Item>> gives ){ mid = after; midGives = gives; return this; }
		Quest then( Runnable r ){ then = r; return this; }
		Quest guide( String... g ){ guides.addAll( Arrays.asList( g ) ); return this; }

		public boolean anyOrder(){ return any; }
		public boolean main(){ return id.charAt( 0 ) == 'M'; }
		public String text( String key ){ return Messages.get( Quests.class, id.toLowerCase( Locale.ENGLISH ) + "_" + key ); }
		public String title(){ return text( "title" ); }
		//(for taking it on; once)
		public List<Item> given(){ return given.get(); }
		public List<Item> gain(){ return gain.get(); }
	}

	private static List<Item> of( Item... all ){ return new ArrayList<>( Arrays.asList( all ) ); }
	private static Item one( Object kind ){ return Hideout.one( kind ); }
	private static Item money( int n ){ return new Banknotes( n ); }
	private static Item med( CityMedicine.Kind k, int n ){ return new CityMedicine( k ).quantity( n ); }
	private static Item food( CityFood.Kind k ){ return new CityFood( k ); }
	private static Item nade( TestGrenade.Kind k ){ return new TestGrenade( k ); }
	private static Item key( CityKey.Kind k ){ return new CityKey( k ); }
	private static Item find( CityFind.Kind k ){ return new CityFind( k ); }
	private static Item part( GunPart.Kind k ){ return new GunPart( k ); }
	private static Item gun( MagGun g, Magazine m ){ return g.loadedWith( m.with( m.capacity() ) ); }
	private static Item full( Magazine m ){ return m.with( m.capacity() ); }
	private static List<Item> kit( List<Item> to, Object... kinds ){
		for (int i = 0; i < kinds.length; i += 2) for (int n = 0; n < (Integer) kinds[i + 1]; n++) to.add( one( kinds[i] ) );
		return to;
	}

	public static final ArrayList<Quest> ALL = new ArrayList<>();
	private static Quest q( String id, String who, String after, Step... steps ){
		Quest q = new Quest( id, who, after, steps );
		ALL.add( q );
		return q;
	}

	private static final int[] PEOPLE_AT = { 262, 231, 264, 231, 262, 232, 263, 232, 266, 232, 264, 233, 266, 233 };
	private static final String[] PEOPLE = { "mother", "grandpa", "boy", "worker", "auntie", "student", "granny" };
	private static final int GYM_DOOR_X = 268, GYM_DOOR_Y = 231, GYM_TURNS = 10;

	static {
		q( "M1", MAN, "", bring( BAY, BOARD, 2 ).hide( BOARD, 2, 13, 14, 2, 1 ) )
				.given( () -> of( gun( new Mp5(), new MagMp5() ), full( new MagMp5() ), new Ammo9().quantity( 60 ) ) )
				.gain( () -> of( new Vest( Vest.Kind.PATROL ).with( new Plate( Plate.Kind.LUMIS_A2 ), false ), new Ammo9().quantity( 60 ), med( CityMedicine.Kind.BANDAGE, 2 ) ) )
				.guide( "search", "exit" );
		q( "M2", WOMAN, "M1", new Step( Do.ROOMS, BAY, 3, 13, 15, 47, 15, 23, 48 ), use( BAY, 1, 26, 50, 27, 50, 28, 50 ) )
				.gain( () -> of( new SchoolBag(), new Helmet( Helmet.Kind.CITYGUARD_P2 ), new Ammo9().quantity( 60 ) ) )
				.guide( "listen" );
		q( "M3", SCI, "M2", use( BAY, 2, 43, 135 ).with( CityMedicine.Kind.BANDAGE, true ), use( BAY, 4, 43, 135 ).with( SurgeryKit.class, true ) )
				.given( () -> of( med( CityMedicine.Kind.BANDAGE, 1 ), new SurgeryKit() ) )
				.gain( () -> kit( of( new SurgeryKit(), med( CityMedicine.Kind.ASPIRIN, 1 ), med( CityMedicine.Kind.FOAM, 1 ), money( 30 ) ), BOARD, 2, NAIL_BOX, 1, CLEAN_CLOTH, 2 ) )
				.guide( "wound" );
		q( "M4", SCI, "M3", use( BAY, 2, 81, 92 ).then( () -> send( false, 2, 25, 14, 26 ) ) )
				.gain( () -> of( new HikingPack(), nade( TestGrenade.Kind.M67 ), money( 40 ) ) )
				.then( Quests::morePouch )
				.guide( "cover" );
		q( "M5", SCI, "M4", use( BAY, 2, 270, 181, 272, 181 ), new Step( Do.LEAVE, BAY, 0, 171, 201 ) )
				.given( () -> of( new TestHeadset( TestHeadset.Kind.LITTLEBIRD ) ) )
				.gain( () -> of( med( CityMedicine.Kind.TRAMADOL, 1 ), med( CityMedicine.Kind.MOSS, 1 ), new Ammo9().quantity( 60 ), money( 60 ) ) )
				.guide( "headset", "shutter" );
		q( "M6", SMUGGLER, "M5", use( BAY, 3, 150, 52, 151, 52, 150, 53, 151, 53, 150, 54, 151, 54, 150, 55, 151, 55, 150, 56, 151, 56 ) )
				.given( () -> of( part( GunPart.Kind.KLESCH2U ) ) )
				.gain( () -> of( new Vest( Vest.Kind.IRONBACK_S3 ), nade( TestGrenade.Kind.M67 ), money( 70 ) ) )
				.guide( "night", "plates" );
		q( "M7", MAN, "M6", use( BAY, 2, 7, 231 ).shows( "gate" ) )
				.given( () -> of( ((MagGun) gun( new Ak74m(), new MagAk74() )).fitted( GunPart.Kind.PRISM3 ), full( new MagAk74() ), new Ammo545().quantity( 60 ) ) )
				.gain( () -> of( new Ammo545().quantity( 60 ), money( 80 ) ) )
				.then( () -> { morePouch(); openPort(); } )
				.guide( "scope", "window" );
		q( "M8", MAN, "M7", new Step( Do.SEE, PORT, 2 ), new Step( Do.LEAVE, PORT, 0 ) )
				.gain( () -> of( new Ammo545().quantity( 60 ), med( CityMedicine.Kind.BANDAGE, 3 ), money( 80 ) ) );
		q( "M9", SCI, "M8", use( PORT, 2, 8, 51, 9, 51, 8, 52, 9, 52, 8, 53, 9, 53, 8, 54, 9, 54 ) )
				.gain( () -> kit( of( money( 110 ) ), TOOL_SET, 1, SCRAP_METAL, 3 ) );
		q( "M10", SCI, "M9", use( PORT, 2, 23, 108, 24, 108, 25, 108, 26, 108 ), use( PORT, 1, 161, 99, 162, 99, 163, 99, 164, 99, 165, 99, 166, 99, 167, 99, 168, 99, 169, 99 ) )
				.gain( () -> of( new TestHeadset( TestHeadset.Kind.SONAR ), money( 150 ) ) );
		q( "M11", SCI, "M10", use( PORT, 3, 67, 151, 68, 151, 62, 149 ) )
				.gain( () -> of( new TacticalPack(), money( 160 ) ) );
		//----- both
		q( "M12", MAN, "M11", use( BAY, 2, 229, 193, 230, 193, 231, 193, 232, 193, 233, 193, 234, 193 ).shows( "road" ), use( BAY, 2, 297, 153 ).shows( "gym" ) )
				.gain( () -> kit( of( part( GunPart.Kind.NSPU ), money( 160 ) ), INHIBITOR, 1 ) );
		q( "M13", SCI, "M12", use( BAY, 3, 247, 222, 248, 222, 249, 222, 250, 222 ).then( () -> hand( key( CityKey.Kind.SERVER_ROOM ) ) ),
				use( BAY, 4, 33, 181, 34, 181, 35, 181, 37, 181, 38, 181, 39, 181 ).loud( 12 ).then( () -> send( true, 1, 55, 6, 30 ) ) )
				.given( () -> of( key( CityKey.Kind.PHARMACY ) ) )
				.gain( () -> of( gun( new M4a1(), new MagStanag() ), full( new MagStanag() ), new Ammo556().quantity( 60 ), new SurgeryKit(), med( CityMedicine.Kind.VITA, 1 ), money( 150 ) ) )
				.guide( "key" );
		q( "M14", SCI, "M13", use( PORT, 2, box( 101, 97, 7, 3 ) ).with( CityFind.Kind.BOLT_CUTTER, false ).loud( 8 ) )
				.given( () -> of( find( CityFind.Kind.BOLT_CUTTER ) ) )
				.gain( () -> of( new Plate( Plate.Kind.NORDIC_P4 ), new Plate( Plate.Kind.NORDIC_P4 ), med( CityMedicine.Kind.RESET, 1 ), money( 200 ) ) );
		q( "M15", MAN, "M14", use( PORT, 4, 153, 54, 154, 54, 155, 54, 156, 54 ).loud( 20 ).then( () -> send( true, 2, 60, 12, 30 ) ) )
				.given( () -> of( key( CityKey.Kind.TANK_CONTROL ) ) )
				.gain( () -> kit( of( nade( TestGrenade.Kind.M67 ), nade( TestGrenade.Kind.M67 ), new Ammo556().quantity( 60 ), money( 200 ) ), DIESEL_CAN, 1 ) );
		q( "M16", MAN, "M15", use( BAY, 2, 279, 222, 280, 222 ).loud( 30 ).then( Quests::gymOpens ), use( BAY, 1, PEOPLE_AT ).then( Quests::gymEmpties ) )
				.gain( () -> of( gun( new Sr25(), new MagSr25() ), new Ammo762x51().quantity( 40 ), money( 400 ) ) )
				.then( Quests::morePouch );

		q( "A1", SCI, "M4", bring( BAY, LAB_SCALES, 1, REAGENT, 3 ).hide( LAB_SCALES, 1, 76, 77, 6, 6 ).hide( REAGENT, 3, 76, 77, 6, 6 ) )
				.gain( () -> kit( of( money( 110 ) ), BOARD, 3, NAIL_BOX, 1, GLASS_BOTTLE, 3, LIGHT_BULB, 1 ) );
		q( "A2", SCI, "A1", bring( BAY, MICROSCOPE, 1 ).hide( MICROSCOPE, 1, 284, 181, 18, 11 ) )
				.gain( () -> of( med( CityMedicine.Kind.FOAM, 1 ), money( 110 ) ) );
		q( "A3", SCI, "A2 M8", bring( PORT, CENTRIFUGE, 1 ).hide( CENTRIFUGE, 1, CityKey.Kind.DEPOT_VAULT ) )
				.given( () -> of( key( CityKey.Kind.DEPOT_VAULT ) ) ).gain( () -> of( money( 240 ) ) );
		q( "A4", SCI, "A3 M11", bring( PORT, PCR_MACHINE, 1 ).hide( PCR_MACHINE, 1, CityKey.Kind.SEIZED ).hide( CityKey.Kind.SEIZED, 1, 26, 108, 1, 1 ) )
				.gain( () -> of( med( CityMedicine.Kind.RESET, 1 ), money( 280 ) ) );
		q( "A5", SCI, "A4 M13", use( BAY, 3, 5, 181, 6, 181, 11, 181, 12, 181, 5, 183, 6, 183, 11, 183, 12, 183 ), bring( BAY, INHIBITOR, 1 ) ).any()
				.gain( () -> of( med( CityMedicine.Kind.ATLAS, 1 ), med( CityMedicine.Kind.JOLT, 1 ), money( 300 ) ) );

		q( "B1", WOMAN, "M1", new Step( Do.EAT, BAY, 1 ), bring( BAY, CANS, 3 ).hide( CityFood.Kind.CANNED_TUNA, 3, 50, 78, 12, 9 ) ).any()
				.gain( () -> of( new SlingBag(), food( CityFood.Kind.NOODLES ), food( CityFood.Kind.NOODLES ), food( CityFood.Kind.NOODLES ), food( CityFood.Kind.NOODLES ), money( 20 ) ) )
				.guide( "hunger" );
		q( "B2", WOMAN, "B1 M4", use( BAY, 1, 222, 204 ), bring( BAY, CityFind.Kind.WINE, 1 ).hide( CityFind.Kind.WINE, 1, 219, 203, 20, 10 ) ).any()
				.gain( () -> of( new SportsBag(), food( CityFood.Kind.CANNED_HAM ), food( CityFood.Kind.CANNED_HAM ), money( 100 ) ) );
		q( "B3", WOMAN, "B2 M9", use( PORT, 2, 20, 112 ) )
				.gain( () -> of( food( CityFood.Kind.LUNCH_BOX ), food( CityFood.Kind.LUNCH_BOX ), money( 150 ) ) );
		q( "B4", WOMAN, "B3 M12", use( BAY, 1, 87, 227, 88, 227 ), new Step( Do.RAIDS, BAY, 1 ) )
				.gain( () -> of( gun( new Mp153() ), new Ammo12().quantity( 24 ), money( 160 ) ) );

		q( "C1", MAN, "M2", new Step( Do.ARMOUR, BAY, 0 ) ).gain( () -> of( new Helmet( Helmet.Kind.IRONPOT_S3 ), money( 50 ) ) ).guide( "plates" );
		q( "C2", MAN, "C1 M5", use( BAY, 2, 232, 212, 233, 212, 234, 212, 235, 212 ).shows( "police" ) )
				.given( () -> of( part( GunPart.Kind.MONSTRUM2 ) ) ).gain( () -> of( part( GunPart.Kind.AFG ), money( 70 ) ) );
		q( "C3", MAN, "C2 M11", use( PORT, 3, 171, 158, 172, 158 ).hide( CityKey.Kind.ARMOURY, 1, 51, 145, 1, 5 ) )
				.gain( () -> of( new Plate( Plate.Kind.NORDIC_P4 ), money( 220 ) ) );
		q( "C4", MAN, "C3 M12", use( BAY, 3, 95, 204, 96, 204, 97, 204 ) )
				.given( () -> of( key( CityKey.Kind.POLICE ) ) ).gain( () -> of( new Vest( Vest.Kind.CORAL_C4 ), money( 300 ) ) );

		q( "D1", SMUGGLER, "M1", new Step( Do.SELL, BAY, 30 ) ).gain( () -> of( full( new MagMp5() ), money( 20 ) ) );
		q( "D2", SMUGGLER, "D1 M5", bring( BAY, CityFind.Kind.SECRET_LEDGER, 1 ).hide( CityFind.Kind.SECRET_LEDGER, 1, CityKey.Kind.CLUB ) )
				.given( () -> of( key( CityKey.Kind.CLUB ) ) ).gain( () -> of( money( 150 ) ) ).guide( "key" );
		q( "D3", SMUGGLER, "D2 M8", new Step( Do.SEAL, PORT, 1 ) ).given( () -> of( find( CityFind.Kind.BOLT_CUTTER ) ) ).gain( () -> of( money( 90 ) ) );
		q( "D4", SMUGGLER, "D3", bring( PORT, CityFind.Kind.SILVER_COIN, 2 ).hide( CityFind.Kind.SILVER_COIN, 2, CityKey.Kind.HARBOUR_CHIEF ) )
				.given( () -> of( key( CityKey.Kind.HARBOUR_CHIEF ) ) ).gain( () -> of( money( 200 ) ) );
		q( "D5", SMUGGLER, "D4 M12", bring( BAY, CityFind.Kind.CIGARS, 1 ).hide( CityFind.Kind.CIGARS, 1, CityKey.Kind.SUITE ), use( PORT, 2, 130, 142 ) )
				.given( () -> of( key( CityKey.Kind.SUITE ) ) ).mid( 0, () -> of( key( CityKey.Kind.SMUGGLERS ) ) ).gain( () -> of( money( 350 ) ) );

		q( "E1", OWNER, "M3", use( BAY, 3, 286, 212, 287, 212, 288, 212, 289, 212 ) )
				.gain( () -> kit( of( food( CityFood.Kind.ENERGY_DRINK ), food( CityFood.Kind.ENERGY_DRINK ), food( CityFood.Kind.ENERGY_DRINK ), money( 40 ) ), CIRCUIT_BOARD, 1, WIRE, 2, BATTERIES, 2, BOARD, 1 ) );
		q( "E2", OWNER, "E1 M8", bring( PORT, CityFind.Kind.SHIP_RADIO, 1 ).hide( CityFind.Kind.SHIP_RADIO, 1, 74, 140, 23, 17 ) )
				.gain( () -> kit( of( money( 160 ) ), CityFind.Kind.SHIP_RADIO, 1, CIRCUIT_BOARD, 2, WIRE, 3, BATTERIES, 2 ) );
		q( "E3", OWNER, "E2", bring( PORT, LEAD_TYPE, 1, COLOUR_INK, 2, CityFind.Kind.COPY_PAPER, 1 ).hide( LEAD_TYPE, 1, 24, 83, 17, 7 ).hide( COLOUR_INK, 2, 24, 83, 17, 7 ).hide( CityFind.Kind.COPY_PAPER, 1, 24, 83, 17, 7 ) )
				.gain( () -> of( find( CityFind.Kind.FORGED_PASS ), find( CityFind.Kind.FORGED_PASS ), money( 70 ) ) );
		q( "E4", OWNER, "E3 M12", use( BAY, 3, 296, 152 ), use( PORT, 1, 11, 158 ) )
				.gain( () -> of( new TestHeadset( TestHeadset.Kind.ECHOLINE ), money( 320 ) ) );
	}

	private static Item gun( MagGun inner ){ return inner; }

	private static int[] box( int x, int y, int w, int h ){
		int[] all = new int[w * h * 2];
		int n = 0;
		for (int cy = y; cy < y + h; cy++) for (int cx = x; cx < x + w; cx++){
			all[n++] = cx;
			all[n++] = cy;
		}
		return all;
	}

	public static Quest get( String id ){
		for (Quest q : ALL) if (q.id.equals( id )) return q;
		return null;
	}

	//--- how it stands

	public static class State {
		public final Quest quest;
		public final boolean[] done;
		public final int[] count;

		State( Quest q ){
			quest = q;
			done = new boolean[q.steps.length];
			count = new int[q.steps.length];
		}

		//can he do that stage now
		public boolean open( int i ){
			if (done[i]) return false;
			if (!quest.any) for (int k = 0; k < i; k++) if (!done[k]) return false;
			return true;
		}

		public boolean all(){
			for (boolean d : done) if (!d) return false;
			return true;
		}
	}

	private static final ArrayList<String> done = new ArrayList<>();
	private static final ArrayList<State> active = new ArrayList<>();
	private static final ArrayList<Item> owed = new ArrayList<>(), shop = new ArrayList<>();
	private static int gymAt = -1; //the turn the generator in the gym's cellar was started

	public static final int SUBS = 3;

	public static void reset(){
		done.clear();
		active.clear();
		owed.clear();
		shop.clear();
		gymAt = -1;
	}

	public static boolean done( String id ){ return done.contains( id ); }
	public static List<String> finished(){ return done; }
	public static List<State> active(){ return active; }
	public static State state( String id ){
		for (State s : active) if (s.quest.id.equals( id )) return s;
		return null;
	}

	//may it be asked of him
	public static boolean offered( Quest q ){
		if (done( q.id ) || state( q.id ) != null) return false;
		for (String a : q.after) if (!done( a )) return false;
		if (q.main()) return true;
		int subs = 0;
		for (State s : active) if (!s.quest.main()) subs++;
		return subs < SUBS;
	}

	//it is by night out there while this is to be done
	private static boolean stands( String id, int step ){
		State s = state( id );
		return s != null && !s.done[step];
	}
	public static boolean night(){ return stands( "M6", 0 ) || stands( "M12", 1 ); }
	//he has not yet come back once: those out there are worse armed and nobody lies in wait
	public static boolean gentle(){ return !done( "M1" ); }

	//--- what he has

	public static ArrayList<Item> his(){
		ArrayList<Item> all = new ArrayList<>();
		if (Dungeon.level instanceof HideoutLevel){
			Heap h = ((HideoutLevel) Dungeon.level).store();
			if (h != null) for (Item i : h.items){
				all.add( i );
				if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) for (Item in : (com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) i) if (in != i) all.add( in );
			}
		}
		for (Item i : Dungeon.hero.belongings) if (!all.contains( i )) all.add( i );
		return all;
	}

	public static boolean is( Item i, Object kind ){
		if (kind == CANS) return i instanceof CityFood && ((CityFood) i).whole() && (((CityFood) i).kind() == CityFood.Kind.CANNED_TUNA || ((CityFood) i).kind() == CityFood.Kind.CANNED_HAM);
		if (kind instanceof CityMedicine.Kind) return i instanceof CityMedicine && ((CityMedicine) i).kind() == kind;
		if (kind instanceof CityKey.Kind) return i instanceof CityKey && ((CityKey) i).kind() == kind;
		if (kind instanceof Class) return ((Class<?>) kind).isInstance( i );
		return Hideout.is( i, kind );
	}

	public static int has( Object kind ){
		int n = 0;
		for (Item i : his()) if (is( i, kind )) n += i.quantity();
		return n;
	}

	private static void take( Object kind, int n ){
		for (Item i : his()) if (n > 0 && is( i, kind )){
			int from = Math.min( n, i.quantity() );
			n -= from;
			less( i, from );
		}
		Item.updateQuickslot();
	}

	//so many of a pile are gone, wherever it is
	public static void less( Item i, int by ){
		if (by < i.quantity()){
			i.quantity( i.quantity() - by );
			return;
		}
		Heap h = Dungeon.level instanceof HideoutLevel ? ((HideoutLevel) Dungeon.level).store() : null;
		if (h != null){
			if (h.items.remove( i )) return;
			for (Item o : h.items) if (o instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag && ((com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) o).items.remove( i )) return;
		}
		i.detachAll( Dungeon.hero.belongings.backpack );
	}

	//to him: into his pack; in the hideout the store first; there is no room: kept until there is, or before his feet
	public static void hand( Item i ){
		if (Dungeon.level instanceof HideoutLevel){
			if (!Hideout.put( of( i ) ) && !i.collect( Dungeon.hero.belongings.backpack )) owed.add( i );
		} else {
			String name = i.name();
			if (!i.collect( Dungeon.hero.belongings.backpack )) Dungeon.level.drop( i, Dungeon.hero.pos ).sprite.drop();
			GLog.p( Messages.get( Quests.class, "got", name ) );
		}
	}

	public static List<Item> owed(){ return owed; }
	public static void deliver(){
		ArrayList<Item> all = new ArrayList<>( owed );
		owed.clear();
		for (Item i : all) hand( i );
	}

	//--- in the hideout

	private static final int SMUGGLER_AT = HideoutLevel.cellOf( 9, 22 );

	//those who are there now
	public static void people( HideoutLevel level ){
		if (!done( "M1" ) || person( level, SMUGGLER ) != null) return;
		ShelterPerson p = ShelterPerson.of( SMUGGLER, level.freeBy( SMUGGLER_AT ), false );
		GameScene.add( p );
		if (shop.isEmpty()) stock();
	}

	private static ShelterPerson person( Level level, String who ){
		for (Mob m : level.mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).who().equals( who )) return (ShelterPerson) m;
		return null;
	}

	public static final int NOTHING = 0, NEW = 1, READY = 2;
	//what one of them has for him
	public static int has( String who ){
		if (ready( who ) != null) return READY;
		return offer( who ) != null ? NEW : NOTHING;
	}

	private static Quest offer( String who ){
		for (Quest q : ALL) if (q.who.equals( who ) && offered( q )) return q;
		return null;
	}

	//one of which everything is done, or something can be handed over
	private static State ready( String who ){
		for (State s : active) if (s.quest.who.equals( who )){
			check( s );
			if (s.all()) return s;
			boolean could = false, all = true;
			for (int i = 0; i < s.done.length; i++) if (!s.done[i]){
				if (s.quest.steps[i].what == Do.BRING && brought( s.quest.steps[i] ) && s.open( i )) could = true;
				else all = false;
			}
			//(only when that ends it, or goes on with it)
			if (could && (all || s.quest.mid >= 0 && !s.done[s.quest.mid])) return s;
		}
		return null;
	}

	public static boolean brought( Step s ){
		for (Object k : s.takes.keySet()) if (has( k ) < s.takes.get( k )) return false;
		return true;
	}

	//stages that are so by themselves
	private static void check( State s ){
		for (int i = 0; i < s.done.length; i++) if (s.quest.steps[i].what == Do.ARMOUR && !s.done[i]){
			Vest v = Dungeon.hero.belongings.vest;
			if (v != null && v.level( false ) > 0 && v.level( true ) > 0) s.done[i] = true;
		}
	}

	private static Quest lastOffer = null;

	//he speaks to one of them (ShelterPerson.interact)
	public static void talk( HideoutLevel level, String who ){
		Game.runOnRenderThread( () -> {
			if (com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold.on() || GameScene.showingWindow()) return;
			State r = ready( who );
			if (r != null){
				finish( level, r );
				return;
			}
			Quest o = offer( who );
			//(one of the smuggler's he has not taken on just now does not keep him from trading)
			boolean told = o != null && who.equals( SMUGGLER ) && o == lastOffer;
			lastOffer = told ? null : o;
			if (o != null && !told){
				Game.scene().add( new QuestTalk( level, o.text( "ask" ), () -> GameScene.show( new WndQuests( o, true ) ) ) );
				return;
			}
			if (who.equals( SMUGGLER )){
				new Trade( level ).open();
				return;
			}
			State mine = null;
			for (State s : active) if (mine == null && s.quest.who.equals( who )) mine = s;
			if (mine != null){
				GameScene.show( new WndQuests( mine.quest, false ) );
				return;
			}
			Game.scene().add( new QuestTalk( level, name( who ) + ": " + Messages.get( Quests.class, "small_" + name( who ) + Random.Int( 3 ) ), null ) );
		} );
	}

	//who they are in quests.mjs
	private static String name( String who ){ return who.equals( MAN ) ? "man" : who.equals( WOMAN ) ? "woman" : who.equals( SCI ) ? "sci" : who.equals( OWNER ) ? "owner" : "smug"; }
	public static String who( String name ){
		switch (name){
			case "man": return MAN;
			case "woman": return WOMAN;
			case "sci": return SCI;
			case "owner": return OWNER;
			case "smug": return SMUGGLER;
			default: return null;
		}
	}
	public static String nameOf( String who ){ return Messages.get( ShelterPerson.class, "hideout_" + who + "_name" ); }

	public static void accept( Quest q ){
		if (!offered( q )) return;
		State s = new State( q );
		active.add( s );
		for (Item i : q.given()) hand( i );
		Sample.INSTANCE.play( Assets.Sounds.CLICK );
		for (String g : q.guides) WndGuide.shown( g );
	}

	private static boolean there( Item like ){ return there( his(), like ); }
	private static boolean there( List<Item> all, Item like ){
		for (Item i : all) if (i.getClass() == like.getClass() && i.name().equals( like.name() )) return true;
		return false;
	}

	//what he cannot go on without in what he has taken on: the keys and the tools
	private static ArrayList<Item> needed(){
		ArrayList<Item> all = new ArrayList<>();
		for (State s : active){
			boolean over = s.quest.mid >= 0 && s.done[s.quest.mid];
			for (Item i : over ? s.quest.midGives.get() : s.quest.given()) if (i instanceof CityKey || i instanceof CityFind) all.add( i );
			if (s.quest.id.equals( "M13" ) && s.done[0]) all.add( key( CityKey.Kind.SERVER_ROOM ) );
			for (int i = 0; i < s.done.length; i++) if (!s.done[i] && s.quest.steps[i].needs != null) all.add( s.quest.steps[i].needs == SurgeryKit.class ? new SurgeryKit() : s.quest.steps[i].needs instanceof CityMedicine.Kind
					? med( (CityMedicine.Kind) s.quest.steps[i].needs, 1 ) : find( (CityFind.Kind) s.quest.steps[i].needs ) );
		}
		return all;
	}

	//(so that he does not sell them by mistake)
	public static boolean neededNow( Item item ){ return (item instanceof CityKey || item instanceof CityFind) && there( needed(), item ); }

	private static void finish( HideoutLevel level, State s ){
		LinkedHashMap<Object, Integer> asked = new LinkedHashMap<>();
		boolean half = s.quest.mid >= 0 && !s.done[s.quest.mid];
		for (int i = 0; i < s.done.length; i++) if (!s.done[i] && (!half || i == s.quest.mid)) for (Object k : s.quest.steps[i].takes.keySet()) asked.merge( k, s.quest.steps[i].takes.get( k ), Integer::sum );
		if (asked.isEmpty()){
			finish( level, s, null );
			return;
		}
		HandOver[] h = new HandOver[1];
		h[0] = new HandOver( level, asked, () -> finish( level, s, h[0] ) );
		h[0].open();
	}

	private static void finish( HideoutLevel level, State s, HandOver given ){
		Quest q = s.quest;
		int mid = q.mid;
		if (mid >= 0 && !s.done[mid]){
			Game.scene().add( new QuestTalk( level, q.text( "mid" + mid ), () -> {
				if (given != null) given.taken();
				s.done[mid] = true;
				for (Item i : q.midGives.get()) hand( i );
				GameScene.show( new WndQuests( q, false ) );
			} ) );
			return;
		}
		Game.scene().add( new QuestTalk( level, q.text( "done" ), () -> {
			if (!active.contains( s )) return;
			if (given != null) given.taken();
			active.remove( s );
			done.add( q.id );
			List<Item> gain = q.gain();
			for (Item i : gain) hand( i );
			if (q.then != null) q.then.run();
			if (q.id.charAt( 0 ) == 'D') stock();
			people( level );
			Sample.INSTANCE.play( Assets.Sounds.ITEM, 0.7f ); //his own
			GameScene.show( WndQuests.reward( q, q.gain() ) );
		} ) );
	}

	private static void morePouch(){
		Pouch p = Dungeon.hero.belongings.pouch;
		if (p != null) p.grow();
	}

	private static void openPort(){
		Statistics.nextMapOpen = true;
	}

	//--- the smuggler's

	public static int trust(){
		int n = 0;
		for (String d : done) if (d.charAt( 0 ) == 'D') n++;
		return n;
	}

	//(what he needs and has not got comes first)
	public static List<Item> shop(){
		ArrayList<Item> all = new ArrayList<>();
		for (Item i : needed()) if (!there( i ) && !there( shop, i ) && !there( all, i )) all.add( i );
		all.addAll( shop );
		return all;
	}
	public static final float PAYS = .6f, ASKS = 1.25f;
	public static int pays( Item i ){ return i instanceof Banknotes ? 0 : (int) Math.floor( Math.max( 0, i.value() ) * PAYS ); }
	public static int asks( Item i ){ return Math.max( 1, (int) Math.ceil( i.value() * ASKS ) ); }

	private static int worth( List<Item> all ){
		int n = 0;
		for (Item i : all) n += pays( i );
		return n;
	}

	public static void sell( List<Item> all ){
		for (Item i : all) less( i, i.quantity() );
		Item.updateQuickslot();
		deal( all, new ArrayList<>() );
	}

	//what he gives and what he gets, both ways at once: only the difference is paid
	public static void deal( List<Item> sold, List<Item> bought ){
		int sum = worth( sold ), pay = -sum;
		for (Item i : bought) pay += asks( i );
		if (pay > 0) take( Banknotes.class, pay );
		else if (pay < 0) hand( new Banknotes( -pay ) );
		for (Item i : bought){
			shop.remove( i );
			i.gridX = -1;
			i.gridRotated = false;
			hand( i );
		}
		for (State s : active) for (int i = 0; i < s.done.length; i++) if (s.quest.steps[i].what == Do.SELL && !s.done[i] && (s.count[i] += sum) >= s.quest.steps[i].n) s.done[i] = true;
	}

	public static int notes(){ return has( Banknotes.class ); }

	public static boolean buy( Item i ){
		if (!shop.contains( i ) && (there( i ) || !there( needed(), i )) || notes() < asks( i )) return false;
		deal( new ArrayList<>(), of( i ) );
		return true;
	}

	//what he has this time; more kinds the better they know each other
	private static void stock(){
		shop.clear();
		int t = trust();
		for (int i = 0; i < 2; i++) shop.add( new Ammo9().quantity( 60 ) );
		shop.add( gun( new Mp5(), new MagMp5() ) );
		shop.add( new MagMp5() );
		shop.add( new Mag365() );
		shop.add( med( CityMedicine.Kind.BANDAGE, 3 ) );
		shop.add( med( CityMedicine.Kind.MOSS, 1 ) );
		shop.add( med( CityMedicine.Kind.ASPIRIN, 1 ) );
		shop.add( food( CityFood.Kind.CANNED_TUNA ) );
		shop.add( food( CityFood.Kind.CHOCOLATE_BAR ) );
		shop.add( new SlingBag() );
		shop.add( one( DIESEL_CAN ) );
		if (t >= 1){
			shop.add( new SurgeryKit() );
			shop.add( med( CityMedicine.Kind.TRAMADOL, 1 ) );
			shop.add( new Mp153() );
			shop.add( new Ammo12().quantity( 20 ) );
			shop.add( new Plate( Plate.Kind.LUMIS_A2 ) );
			shop.add( new Helmet( Helmet.Kind.CITYGUARD_P2 ) );
			kit( shop, WIRE, 2, BATTERIES, 2, NAIL_BOX, 1, BOLTS, 1 );
		}
		if (t >= 2){
			shop.add( gun( new Ak74m(), new MagAk74() ) );
			shop.add( new MagAk74() );
			for (int i = 0; i < 2; i++) shop.add( new Ammo545().quantity( 60 ) );
			shop.add( nade( TestGrenade.Kind.M67 ) );
			shop.add( med( CityMedicine.Kind.FOAM, 1 ) );
			shop.add( new SportsBag() );
			kit( shop, TOOL_SET, 1, SCRAP_METAL, 2, RUBBER_HOSE, 1 );
		}
		if (t >= 3){
			for (int i = 0; i < 2; i++) shop.add( new Ammo556().quantity( 60 ) );
			shop.add( new MagStanag() );
			shop.add( new Plate( Plate.Kind.ORCA_T3 ) );
			shop.add( new Plate( Plate.Kind.WHISPER_P3 ) );
			shop.add( new Helmet( Helmet.Kind.IRONPOT_S3 ) );
			shop.add( new TestHeadset( TestHeadset.Kind.HARBORTON ) );
			shop.add( find( CityFind.Kind.BOLT_CUTTER ) );
			kit( shop, CIRCUIT_BOARD, 1, MOTOR, 1 );
		}
		if (t >= 4){
			GunPart.Kind[] all = { GunPart.Kind.MONSTRUM2, GunPart.Kind.PRISM3, GunPart.Kind.ACOG4, GunPart.Kind.RMR, GunPart.Kind.EOTECH, GunPart.Kind.AFG, GunPart.Kind.RK1, GunPart.Kind.HIDER9, GunPart.Kind.SF3P,
					GunPart.Kind.KLESCH2U, GunPart.Kind.M600, GunPart.Kind.OSPREY9 };
			Random.shuffle( all );
			for (int i = 0; i < 6; i++) shop.add( part( all[i] ) );
		}
		if (t >= 5){
			CityKey.Kind[] all = CityKey.Kind.values().clone();
			Random.shuffle( all );
			for (int i = 0; i < 4; i++) shop.add( key( all[i] ) );
		}
	}

	//--- in a raid

	private static boolean here( BayLevel level, Step s ){ return level instanceof PortLevel == s.port; }

	//the cell he goes up to for what a tap there is on; -1: nothing to be done there now
	public static int spotAt( BayLevel level, int cell ){
		if (active.isEmpty() || !level.visited[cell] || level.apart( cell )) return -1;
		for (State s : active) for (int i = 0; i < s.done.length; i++){
			Step p = s.quest.steps[i];
			if (p.what != Do.USE || !here( level, p ) || !s.open( i )) continue;
			for (int k = 0; k < p.cells(); k++) if (p.cell( k ) == cell) return nearest( level, p );
		}
		return -1;
	}

	//of a wide thing the cell nearest to him that can be stood beside
	private static int nearest( BayLevel level, Step p ){
		int from = Dungeon.hero.pos, best = -1;
		for (int k = 0; k < p.cells(); k++){
			int c = p.cell( k );
			boolean beside = false;
			for (int n : PathFinder.NEIGHBOURS8) if (level.passable[c + n] || c + n == from) beside = true;
			if (beside && (best == -1 || level.trueDistance( c, from ) < level.trueDistance( best, from ))) best = c;
		}
		return best;
	}

	//one place for each thing that can be done there now and he has seen (QuestMark)
	public static List<Integer> spots( BayLevel level ){
		ArrayList<Integer> all = new ArrayList<>();
		for (State s : active) for (int i = 0; i < s.done.length; i++){
			Step p = s.quest.steps[i];
			if (p.what != Do.USE || !here( level, p ) || !s.open( i )) continue;
			int c = p.cell( p.cells() / 2 );
			for (int k = 0; k < p.cells(); k++) if (level.visited[p.cell( k )] && !level.apart( p.cell( k ) )){
				all.add( level.visited[c] ? c : p.cell( k ) );
				break;
			}
		}
		return all;
	}

	private static State at = null;
	private static int step = -1;
	private static boolean pointed( BayLevel level, int cell ){
		for (State s : active) for (int i = 0; i < s.done.length; i++){
			Step p = s.quest.steps[i];
			if (p.what != Do.USE || !here( level, p ) || !s.open( i )) continue;
			for (int k = 0; k < p.cells(); k++) if (p.cell( k ) == cell){
				at = s;
				step = i;
				return true;
			}
		}
		return false;
	}

	//he stands beside it and is at it, a turn at a time, till it is done or something stops him (Hero.actUseLift); false: there is nothing of ours there
	public static boolean working( Hero hero, int cell ){
		if (!(Dungeon.level instanceof BayLevel) || !pointed( (BayLevel) Dungeon.level, cell )) return false;
		final State s = at;
		final int i = step;
		final Step p = s.quest.steps[i];
		if (p.needs != null && mine( p.needs ) == null){
			hero.curAction = null;
			GLog.w( Messages.get( Quests.class, "needs", needed( p.needs ) ) );
			hero.next();
			return true;
		}
		hero.busy();
		hero.spend( Actor.TICK );
		if (p.noise > 0) Tactics.heard( cell, p.noise );
		hero.sprite.turnTo( hero.pos, cell );
		hero.sprite.operate( cell, () -> {
			hero.sprite.idle();
			if (s.count[i] < p.n) s.count[i]++;
			if (s.count[i] >= p.n){
				hero.curAction = null;
				complete( s, i );
			}
			hero.next();
		} );
		return true;
	}

	private static Item mine( Object kind ){
		for (Item i : Dungeon.hero.belongings) if (is( i, kind )) return i;
		return null;
	}

	public static String needed( Object kind ){ return kind == CANS ? Messages.get( Quests.class, "cans" ) : kind == SurgeryKit.class ? new SurgeryKit().name() : sample( kind ).name(); }

	public static Item sample( Object kind ){
		return kind == CANS ? new CityFood( CityFood.Kind.CANNED_TUNA ) : kind instanceof CityMedicine.Kind ? new CityMedicine( (CityMedicine.Kind) kind ) : kind instanceof CityKey.Kind ? new CityKey( (CityKey.Kind) kind ) : one( kind );
	}

	private static void complete( State s, int i ){
		if (s.done[i]) return;
		Step p = s.quest.steps[i];
		if (p.spends){
			Item one = mine( p.needs );
			if (one instanceof SurgeryKit) ((SurgeryKit) one).usedOnce( Dungeon.hero );
			else if (one != null) one.detach( Dungeon.hero.belongings.backpack );
		}
		s.done[i] = true;
		String found = s.quest.text( "found" + i );
		Runnable after = p.then;
		Game.runOnRenderThread( () -> {
			if (after != null) after.run();
			GameScene.show( new WndFound( s.quest.title(), found, p.view, () -> goOn( s ) ) );
		} );
	}

	//what is next, in the log
	private static void goOn( State s ){
		for (int i = 0; i < s.done.length; i++) if (s.open( i )){
			GLog.p( Messages.get( Quests.class, "next", s.quest.text( "step" + i ) ) );
			return;
		}
		GLog.p( Messages.get( Quests.class, "back", nameOf( s.quest.who ) ) );
	}

	private static void stage( State s, int i ){
		if (s.done[i]) return;
		s.done[i] = true;
		Sample.INSTANCE.play( Assets.Sounds.ITEM, 0.5f ); //his own
		GLog.p( Messages.get( Quests.class, "did", s.quest.text( "step" + i ) ) );
		goOn( s );
	}

	//looked at while he is free to act (BayRaid)
	private static int lastAt = -1;
	public static void tick( BayLevel level ){
		Hero hero = Dungeon.hero;
		gym( level );
		if (hero.pos == lastAt) return;
		lastAt = hero.pos;
		for (State s : new ArrayList<>( active )) for (int i = 0; i < s.done.length; i++){
			Step p = s.quest.steps[i];
			if (!here( level, p ) || !s.open( i )) continue;
			if (p.what == Do.ROOMS){
				int in = level.house( hero.pos );
				for (int k = 0; k < p.cells(); k++) if (in > 0 && (s.count[i] & 1 << k) == 0 && level.house( p.cell( k ) ) == in){
					s.count[i] |= 1 << k;
					if (Integer.bitCount( s.count[i] ) >= p.n) stage( s, i );
					else GLog.p( Messages.get( Quests.class, "room", Integer.bitCount( s.count[i] ), p.n ) );
				}
			} else if (p.what == Do.SEE){
				int[] outs = level.allWays();
				for (int k = 0; k < outs.length; k++) if ((s.count[i] & 1 << k) == 0 && (level.heroFOV[outs[k]] || level.distance( hero.pos, outs[k] ) <= 2)){
					s.count[i] |= 1 << k;
					if (Integer.bitCount( s.count[i] ) >= p.n) stage( s, i );
					else GLog.p( Messages.get( Quests.class, "way", Integer.bitCount( s.count[i] ), p.n ) );
				}
			}
		}
	}

	//he is out by that way
	public static void left( BayLevel level, int out ){
		for (State s : active) for (int i = 0; i < s.done.length; i++){
			Step p = s.quest.steps[i];
			if (p.what == Do.LEAVE && here( level, p ) && s.open( i ) && (p.cells() == 0 || p.cell( 0 ) == out)) s.done[i] = true;
		}
	}

	public static void ate(){
		if (!(Dungeon.level instanceof BayLevel)) return;
		each( Do.EAT );
	}

	public static void cutSeal(){ if (Dungeon.level instanceof PortLevel) each( Do.SEAL ); }

	private static void each( Do what ){
		for (State s : active) for (int i = 0; i < s.done.length; i++) if (s.quest.steps[i].what == what && s.open( i )) stage( s, i );
	}

	//home from a raid, on his feet or not
	public static void raidOver( boolean alive ){
		lastAt = -1;
		gymAt = -1;
		for (State s : active) for (int i = 0; i < s.done.length; i++) if (s.quest.steps[i].what == Do.RAIDS && s.open( i ) && ++s.count[i] > s.quest.steps[i].n) s.done[i] = true;
		if (done( "M1" )) stock();
	}

	//--- a raid map is made: what has to be there

	public static void hideIn( BayLevel level ){
		for (State s : active) for (int i = 0; i < s.done.length; i++){
			Step p = s.quest.steps[i];
			if (s.done[i] || !here( level, p )) continue;
			for (Object[] h : p.hides){
				ArrayList<Heap> in = new ArrayList<>();
				if (h[2] instanceof CityKey.Kind) in.addAll( level.boxesOf( (CityKey.Kind) h[2] ) );
				else {
					int[] r = (int[]) h[2];
					for (int k = 0; k < level.boxes(); k++){
						int c = level.boxCell( k ), x = c % level.width(), y = c / level.width();
						if (x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3] && level.heaps.get( c ) != null) in.add( level.heaps.get( c ) );
					}
				}
				for (int n = 0; n < (Integer) h[1]; n++) level.putIn( in, sample( h[0] ) );
			}
		}
	}

	public static void populate( BayLevel level ){
		if (level instanceof PortLevel){
			if (stands( "E4", 1 )) level.mobs.add( ShelterPerson.of( STRANGER, get( "E4" ).steps[1].cell( 0 ), false ) );
			return;
		}
		if (stands( "M2", 0 ) || stands( "M2", 1 )){
			lodger( level, 1, 50, 19, -1 );
			lodger( level, 2, 28, 48, BayLevel.cellOf( 25, 48 ) );
		}
		if (stands( "M3", 1 )) level.mobs.add( ShelterPerson.of( WOUNDED, get( "M3" ).steps[0].cell( 0 ), false ) );
		if (stands( "M6", 0 )) for (int[] at : new int[][]{ { 148, 53 }, { 153, 57 } }){
			int c = free( level, BayLevel.cellOf( at[0], at[1] ) );
			if (c == -1) continue;
			GovSoldier g = GovSoldier.create( 90 + at[0] % 7, 0, c, null, 0f );
			g.skill( GunnerDummy.Skill.of( 35 ) );
			level.mobs.add( g );
		}
		if (stands( "M16", 1 )){
			State s = state( "M16" );
			for (int i = 0; i < PEOPLE.length; i++) level.mobs.add( ShelterPerson.of( PEOPLE[i], s.quest.steps[1].cell( i ), false ) );
			if (!s.done[0]) Level.set( BayLevel.cellOf( GYM_DOOR_X, GYM_DOOR_Y ), Terrain.LOCKED_DOOR, level );
		}
	}

	//one who has made himself at home in one of the houses with a light on: a pistol and nothing else, slow to notice
	private static void lodger( BayLevel level, int no, int x, int y, int door ){
		int c = free( level, BayLevel.cellOf( x, y ) );
		if (c == -1 || (state( "M2" ).count[0] & 1 << no) != 0 && no == 1) return;
		for (Mob m : level.mobs.toArray( new Mob[0] )) if (m instanceof Raider && level.house( m.pos ) == level.house( c )) level.mobs.remove( m );
		Raider r = Raider.create( look( level ), 0f );
		r.settledIn( new P365(), 15 );
		r.pos = c;
		level.mobs.add( r );
		r.post( level, door == -1 ? c - level.width() : door, true, false );
	}

	//a face nobody else there has, if there is one left
	private static int look( BayLevel level ){
		ArrayList<Integer> all = new ArrayList<>();
		for (int i = 1; i <= Raider.LOOKS; i++) all.add( i );
		for (Mob m : level.mobs) if (m instanceof Raider) all.remove( (Integer) ((Raider) m).look );
		return all.isEmpty() ? Random.IntRange( 1, Raider.LOOKS ) : Random.element( all );
	}

	private static int free( BayLevel level, int c ){
		if (level.passable[c] && level.findMob( c ) == null) return c;
		for (int n : PathFinder.NEIGHBOURS8) if (level.passable[c + n] && level.findMob( c + n ) == null) return c + n;
		return -1;
	}

	//(first raid: they carry pistols and little else)
	//some come to see what is going on there: from out of his sight, so many steps away
	private static void send( boolean gov, int many, int skill, int least, int most ){
		BayLevel level = (BayLevel) Dungeon.level;
		int to = Dungeon.hero.pos;
		PathFinder.buildDistanceMap( to, level.passable, most );
		ArrayList<Integer> from = new ArrayList<>();
		for (int c = 0; c < level.length(); c++) if (PathFinder.distance[c] >= least && PathFinder.distance[c] <= most && !level.heroFOV[c] && level.findMob( c ) == null && !level.avoid[c]) from.add( c );
		Random.shuffle( from );
		for (int i = 0; i < many && !from.isEmpty(); i++){
			//(together, not from all sides)
			int c = from.get( 0 );
			for (int o : from) if (i > 0 && level.distance( o, sent ) < level.distance( c, sent ) && o != sent) c = o;
			from.remove( (Integer) c );
			sent = c;
			Raider r;
			if (gov) r = GovSoldier.create( 80 + i, 0, c, null, level instanceof PortLevel ? .7f : .4f, level instanceof PortLevel );
			else {
				r = Raider.create( look( level ), 0f );
				r.pos = c;
			}
			r.skill( GunnerDummy.Skill.of( skill ) );
			GameScene.add( r );
			r.hear( near( level, to ) );
		}
	}
	private static int sent = -1;

	private static int near( BayLevel level, int to ){
		for (int n : PathFinder.NEIGHBOURS8) if (level.passable[to + n]) return to + n;
		return to;
	}

	//--- the cellar of the gym

	private static void gymOpens(){
		gymAt = ((BayLevel) Dungeon.level).turn();
		send( true, 2, 60, 8, 40 );
	}

	private static void gym( BayLevel level ){
		if (level instanceof PortLevel || gymAt < 0 && !stands( "M16", 0 )) return;
		int door = BayLevel.cellOf( GYM_DOOR_X, GYM_DOOR_Y );
		//(a loaded map has all its doors as they were drawn)
		if ((gymAt < 0 || level.turn() - gymAt < GYM_TURNS) && level.map[door] != Terrain.LOCKED_DOOR){
			Level.set( door, Terrain.LOCKED_DOOR, level );
			GameScene.updateMap( door );
		}
		if (gymAt < 0) return;
		if (level.map[door] != Terrain.LOCKED_DOOR || level.turn() - gymAt < GYM_TURNS) return;
		Level.set( door, Terrain.DOOR, level );
		GameScene.updateMap( door );
		Dungeon.observe();
		Sample.INSTANCE.play( Assets.Sounds.DOOR_UNLOCK, 0.7f ); //his own
		GLog.p( Messages.get( Quests.class, "gym_open" ) );
	}

	private static void gymEmpties(){
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )) if (m instanceof ShelterPerson){
			com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s = m.sprite;
			m.destroy();
			if (s != null) s.killAndErase();
		}
		Dungeon.observe();
	}

	public static String hint( Step p ){
		if (!(Dungeon.level instanceof BayLevel) || p.cells() == 0 && p.hides.isEmpty()) return null;
		BayLevel level = (BayLevel) Dungeon.level;
		if (!here( level, p )) return null;
		int to;
		if (p.cells() > 0) to = p.cell( 0 );
		else if (p.hides.get( 0 )[2] instanceof CityKey.Kind){
			ArrayList<Heap> in = level.boxesOf( (CityKey.Kind) p.hides.get( 0 )[2] );
			if (in.isEmpty()) return null;
			to = in.get( 0 ).pos;
		} else {
			int[] r = (int[]) p.hides.get( 0 )[2];
			to = r[0] + r[2] / 2 + (r[1] + r[3] / 2) * p.width();
		}
		if (p.what == Do.ROOMS){
			State s = null;
			for (State a : active) for (Step o : a.quest.steps) if (o == p) s = a;
			for (int k = 0; k < p.cells(); k++) if (s != null && (s.count[0] & 1 << k) == 0){
				to = p.cell( k );
				break;
			}
		}
		int from = Dungeon.hero.pos;
		boolean same = BayLevel.floorAt( from ) == BayLevel.floorAt( to );
		if (!same){
			from = level.groundOf( from );
			to = level.groundOf( to );
		}
		int w = level.width(), dx = to % w - from % w, dy = to / w - from / w, far = Math.max( Math.abs( dx ), Math.abs( dy ) );
		if (far <= 3) return Messages.get( Quests.class, same ? "here" : "here_floor" );
		String dir = Math.abs( dy ) * 2 < Math.abs( dx ) ? dx > 0 ? "e" : "w" : Math.abs( dx ) * 2 < Math.abs( dy ) ? dy > 0 ? "s" : "n" : (dy > 0 ? "s" : "n") + (dx > 0 ? "e" : "w");
		return Messages.get( Quests.class, "hint", Messages.get( Quests.class, "dir_" + dir ), far );
	}

	//--- kept

	public static void storeInBundle( Bundle b ){
		b.put( "quests_done", done.toArray( new String[0] ) );
		String[] ids = new String[active.size()];
		for (int i = 0; i < ids.length; i++){
			State s = active.get( i );
			ids[i] = s.quest.id;
			b.put( "quest_done_" + s.quest.id, s.done );
			b.put( "quest_count_" + s.quest.id, s.count );
		}
		b.put( "quests", ids );
		//(and what lies before somebody just now)
		ArrayList<Item> all = new ArrayList<>( owed );
		if (Counter.now != null) all.addAll( Counter.now.mine() );
		b.put( "quests_owed", all );
		b.put( "quests_shop", shop );
		b.put( "quests_gym", gymAt );
	}

	public static void restoreFromBundle( Bundle b ){
		reset();
		if (!b.contains( "quests" )) return;
		done.addAll( Arrays.asList( b.getStringArray( "quests_done" ) ) );
		for (String id : b.getStringArray( "quests" )){
			Quest q = get( id );
			if (q == null) continue;
			State s = new State( q );
			boolean[] d = b.getBooleanArray( "quest_done_" + id );
			int[] c = b.getIntArray( "quest_count_" + id );
			System.arraycopy( d, 0, s.done, 0, Math.min( d.length, s.done.length ) );
			System.arraycopy( c, 0, s.count, 0, Math.min( c.length, s.count.length ) );
			active.add( s );
		}
		for (com.watabou.utils.Bundlable i : (Collection<com.watabou.utils.Bundlable>) b.getCollection( "quests_owed" )) owed.add( (Item) i );
		for (com.watabou.utils.Bundlable i : (Collection<com.watabou.utils.Bundlable>) b.getCollection( "quests_shop" )) shop.add( (Item) i );
		gymAt = b.getInt( "quests_gym" );
	}
}
