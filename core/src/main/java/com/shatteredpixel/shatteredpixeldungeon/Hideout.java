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

import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.food.CityFood;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo545;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo545Ap;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9Ap;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine;
import com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import static com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial.Kind.*;

public class Hideout {

	//in the order of HideoutData: its first level, and the highest there is something to do with now
	public enum Facility {
		MAP( 1, 2 ), STORE( 1, 3 ), REST( 1, 3 ), KITCHEN( 1, 3 ), GEN( 0, 3 ), WASH( 0, 3 ), CLINIC( 0, 3 ), BENCH( 0, 3 ), RANGE( 0, 2 ), PRESS( 0, 2 ), RADIO( 0, 2 ), LAB( 0, 3 ), DOOR( 0, 1 );

		public final int first, most;

		Facility( int first, int most ){
			this.first = first;
			this.most = most;
		}

		public String key(){ return name().toLowerCase( Locale.ENGLISH ); }
		public String title(){ return Messages.get( Hideout.class, key() ); }
	}

	private static final Facility MAP = Facility.MAP, STORE = Facility.STORE, REST = Facility.REST, KITCHEN = Facility.KITCHEN, GEN = Facility.GEN, WASH = Facility.WASH, CLINIC = Facility.CLINIC,
			BENCH = Facility.BENCH, RANGE = Facility.RANGE, PRESS = Facility.PRESS, RADIO = Facility.RADIO, LAB = Facility.LAB, DOOR = Facility.DOOR;

	//--- what a level takes: what must be there first, and the materials

	public static class Plan {
		public final LinkedHashMap<Facility, Integer> first = new LinkedHashMap<>();
		public final LinkedHashMap<Object, Integer> cost = new LinkedHashMap<>();

		//facilities with their level, then things with their number
		private Plan( Object... all ){
			for (int i = 0; i < all.length; i += 2){
				if (all[i] instanceof Facility) first.put( (Facility) all[i], (Integer) all[i + 1] );
				else cost.put( all[i], (Integer) all[i + 1] );
			}
		}
	}

	private static final Plan[][] PLANS = new Plan[Facility.values().length][4];
	private static void plan( Facility f, int level, Object... all ){ PLANS[f.ordinal()][level] = new Plan( all ); }

	private static final LinkedHashMap<String, String> AFTER = new LinkedHashMap<>();
	private static void after( String quest, Object... all ){
		for (int i = 0; i < all.length; i += 2) AFTER.put( ((Facility) all[i]).name() + all[i + 1], quest );
	}
	static {
		after( "M1", BENCH, 1, WASH, 1 );
		after( "M2", GEN, 1 );
		after( "M3", CLINIC, 1 );
		after( "M4", REST, 2 );
		after( "M5", GEN, 2, CLINIC, 2 );
		after( "M6", MAP, 2 );
		after( "M7", PRESS, 1 );
		after( "M9", BENCH, 3 );
		after( "M11", REST, 3 );
		after( "M13", CLINIC, 3 );
		after( "M15", GEN, 3 );
		after( "A1", LAB, 1 );
		after( "A2", LAB, 2 );
		after( "A4", LAB, 3 );
		after( "B1", KITCHEN, 2 );
		after( "B2", WASH, 2 );
		after( "B3", KITCHEN, 3 );
		after( "B4", WASH, 3 );
		after( "C1", BENCH, 2 );
		after( "C2", RANGE, 1 );
		after( "C3", RANGE, 2 );
		after( "D1", STORE, 2 );
		after( "D3", STORE, 3 );
		after( "E1", RADIO, 1 );
		after( "E2", RADIO, 2 );
		after( "E3", PRESS, 2 );
	}

	//null: nothing is asked for it
	public static String questFor( Facility f, int level ){ return AFTER.get( f.name() + level ); }
	public static boolean allowed( Facility f, int level ){
		String q = questFor( f, level );
		return q == null || Quests.done( q );
	}

	public static String allows( String quest ){
		StringBuilder s = new StringBuilder();
		for (Facility f : Facility.values()) for (int l = 1; l <= f.most; l++) if (quest.equals( questFor( f, l ) )) s.append( s.length() == 0 ? "" : ", " ).append( f.title() ).append( ' ' ).append( l );
		return s.toString();
	}

	static {
		plan( MAP, 2, GEN, 1, BOARD, 2, NAIL_BOX, 1, LIGHT_BULB, 1, BATTERIES, 2, CIRCUIT_BOARD, 1 );
		plan( STORE, 2, BOARD, 3, NAIL_BOX, 2, SCRAP_METAL, 2 );
		plan( STORE, 3, BENCH, 2, STEEL_PLATE, 1, SCRAP_METAL, 5, BOLTS, 3 );
		plan( REST, 2, WASH, 1, BOARD, 3, NAIL_BOX, 1, CLEAN_CLOTH, 4 );
		plan( REST, 3, GEN, 2, BENCH, 2, BOARD, 4, SCRAP_METAL, 4, BOLTS, 2, CLEAN_CLOTH, 6 );
		plan( KITCHEN, 2, BENCH, 1, BOARD, 2, WATER_PIPE, 2, RUBBER_HOSE, 1, TILES, 1 );
		plan( KITCHEN, 3, GEN, 2, STORE, 2, SCRAP_METAL, 4, WATER_FILTER, 1, MOTOR, 1, WIRE, 2, WATER_PIPE, 1 );
		plan( WASH, 1, BOARD, 2, NAIL_BOX, 1 );
		plan( WASH, 2, KITCHEN, 2, TILES, 3, WATER_PIPE, 2, RUBBER_HOSE, 1 );
		plan( WASH, 3, KITCHEN, 3, GLASS_BOTTLE, 3, TILES, 2, RUBBER_HOSE, 1, WIRE, 1, TAPE, 1 );
		plan( CLINIC, 1, WASH, 1, BOARD, 2, NAIL_BOX, 1, CLEAN_CLOTH, 2 );
		plan( CLINIC, 2, GEN, 1, WASH, 2, SCRAP_METAL, 3, BOLTS, 1, CLEAN_CLOTH, 4, LIGHT_BULB, 1 );
		plan( CLINIC, 3, GEN, 2, WASH, 3, SCRAP_METAL, 4, GLASS_BOTTLE, 4, CIRCUIT_BOARD, 2, WIRE, 1, WATER_FILTER, 1 );
		plan( GEN, 1, SCRAP_METAL, 2, WIRE, 2, RUBBER_HOSE, 1, TAPE, 1, DIESEL_CAN, 1 );
		plan( GEN, 2, BENCH, 1, MOTOR, 1, CAR_BATTERY, 1, BOLTS, 2, WIRE, 2, TAPE, 1 );
		plan( GEN, 3, BENCH, 2, MOTOR, 1, STEEL_PLATE, 1, WIRE, 4, CIRCUIT_BOARD, 2, FLUORESCENT_TUBE, 2, AETHER_CRYSTAL, 1 );
		plan( BENCH, 1, BOARD, 2, NAIL_BOX, 1, SCRAP_METAL, 2, TOOL_SET, 1 );
		plan( BENCH, 2, GEN, 1, SCRAP_METAL, 4, BOLTS, 3, MOTOR, 1, WIRE, 1 );
		plan( BENCH, 3, GEN, 2, STORE, 2, RANGE, 1, STEEL_PLATE, 1, SCRAP_METAL, 3, BOLTS, 4, MOTOR, 1, TOOL_SET, 1 );
		plan( RANGE, 1, DOOR, 1, GEN, 1, BOARD, 2, NAIL_BOX, 1, LIGHT_BULB, 2, WIRE, 1 );
		plan( RANGE, 2, GEN, 2, BENCH, 2, STEEL_PLATE, 1, SCRAP_METAL, 3, BOLTS, 1, LIGHT_BULB, 3 );
		plan( PRESS, 1, DOOR, 1, GEN, 2, BENCH, 2, MOTOR, 1, RUBBER_ROLLER, 1, BOLTS, 2, BLACK_INK, 2 );
		plan( RADIO, 1, GEN, 1, BENCH, 1, CIRCUIT_BOARD, 1, WIRE, 2, BATTERIES, 2, BOARD, 1 );
		plan( PRESS, 2, GEN, 2, BENCH, 2, STEEL_PLATE, 2, BEARINGS, 2, RUBBER_ROLLER, 1, BLACK_INK, 2 );
		plan( RADIO, 2, GEN, 2, BENCH, 2, com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind.SHIP_RADIO, 1, CIRCUIT_BOARD, 2, WIRE, 3, BATTERIES, 2 );
		plan( LAB, 1, GEN, 1, BENCH, 1, BOARD, 3, NAIL_BOX, 1, GLASS_BOTTLE, 3, LIGHT_BULB, 1 );
		plan( LAB, 2, GEN, 2, CLINIC, 2, LAB_SCALES, 1, REAGENT, 3, SCRAP_METAL, 3, GLASS_BOTTLE, 2, CIRCUIT_BOARD, 1 );
		plan( LAB, 3, GEN, 3, CLINIC, 3, CENTRIFUGE, 1, PCR_MACHINE, 1, MICROSCOPE, 1, GAUGE, 1, AETHER_CRYSTAL, 1, STEEL_PLATE, 1, REAGENT, 2 );
		//(the way in to the paper store: levered open with a bar made at the bench)
		plan( DOOR, 1, BENCH, 1, SCRAP_METAL, 3 );
	}

	//what the next level of it takes; null: it is as high as it goes
	public static Plan next( Facility f ){
		int l = level( f ) + 1;
		return l > f.most ? null : PLANS[f.ordinal()][l];
	}

	//what can be built once this one is a level higher and was short of just that
	public static ArrayList<String> opens( Facility f, int level ){
		ArrayList<String> all = new ArrayList<>();
		for (Facility o : Facility.values()) for (int l = 1; l <= o.most; l++){
			Plan p = PLANS[o.ordinal()][l];
			if (p != null && p.first.containsKey( f ) && p.first.get( f ) == level) all.add( o == DOOR ? o.title() : o.title() + " " + l );
		}
		return all;
	}

	//--- what is made there

	public enum Recipe {
		HOT_NOODLES( KITCHEN, 1, false, 0, null, CityFood.Kind.NOODLES, 1, BOTTLED_WATER, 1 ),
		HOT_TUNA(    KITCHEN, 1, false, 0, null, CityFood.Kind.CANNED_TUNA, 1 ),
		FRIED_HAM(   KITCHEN, 1, false, 0, null, CityFood.Kind.CANNED_HAM, 1 ),
		TUNA_LUNCH(  KITCHEN, 2, false, 1, () -> of( new CityFood( CityFood.Kind.LUNCH_BOX ), new CityFood( CityFood.Kind.LUNCH_BOX ) ), RICE, 1, CityFood.Kind.CANNED_TUNA, 1, BOTTLED_WATER, 1 ),
		HAM_LUNCH(   KITCHEN, 2, false, 1, () -> of( new CityFood( CityFood.Kind.LUNCH_BOX ), new CityFood( CityFood.Kind.LUNCH_BOX ), new CityFood( CityFood.Kind.LUNCH_BOX ) ), RICE, 1, CityFood.Kind.CANNED_HAM, 1, BOTTLED_WATER, 1 ),
		HEARTY(      KITCHEN, 3, true,  0, null, RICE, 1, CityFood.Kind.CANNED_HAM, 1, BOTTLED_WATER, 1 ),
		WATER(       KITCHEN, 3, true,  1, () -> of( new CityMaterial( BOTTLED_WATER ), new CityMaterial( BOTTLED_WATER ) ) ),

		CLOTH(       WASH, 1, false, 0, () -> of( new CityMaterial( CLEAN_CLOTH ), new CityMaterial( CLEAN_CLOTH ) ), OLD_CLOTHES, 1 ),
		SOAPS(       WASH, 2, false, 1, () -> of( new CityMaterial( SOAP ), new CityMaterial( SOAP ) ), COOKING_OIL, 1, DETERGENT, 1 ),
		CLEANSER(    WASH, 3, false, 1, () -> of( new CityMaterial( ANTISEPTIC ), new CityMaterial( ANTISEPTIC ) ), CityMaterial.Kind.ALCOHOL, 1, BOTTLED_WATER, 1, GLASS_BOTTLE, 2 ),

		BANDAGE(     CLINIC, 1, false, 0, () -> of( new CityMedicine( CityMedicine.Kind.BANDAGE ) ), CLEAN_CLOTH, 2 ),
		MOSS(        CLINIC, 2, false, 1, () -> of( new CityMedicine( CityMedicine.Kind.MOSS ) ), SOAP, 1, CityMaterial.Kind.ALCOHOL, 1 ),
		TRAMADOL(    CLINIC, 2, false, 1, () -> of( new CityMedicine( CityMedicine.Kind.TRAMADOL ) ), CityMaterial.Kind.ALCOHOL, 2, GLASS_BOTTLE, 1 ),
		SURGERY(     CLINIC, 3, true,  2, () -> of( new SurgeryKit() ), ANTISEPTIC, 1, CLEAN_CLOTH, 2, SCRAP_METAL, 1 ),

		ROUNDS_9(    BENCH, 1, false, 1, () -> of( new Ammo9().quantity( 60 ) ), GUNPOWDER, 2, SCRAP_METAL, 2 ),
		ROUNDS_545(  BENCH, 2, true,  1, () -> of( new Ammo545().quantity( 40 ) ), GUNPOWDER, 2, SCRAP_METAL, 2 ),
		ROUNDS_9AP(  BENCH, 3, true,  2, () -> of( new Ammo9Ap().quantity( 25 ) ), GUNPOWDER, 2, SCRAP_METAL, 3 ),
		ROUNDS_545AP( BENCH, 3, true, 2, () -> of( new Ammo545Ap().quantity( 20 ) ), GUNPOWDER, 2, SCRAP_METAL, 3 ),
		SILENCER(    BENCH, 3, true,  2, () -> of( new GunPart( GunPart.Kind.OSPREY9 ) ), WATER_PIPE, 1, STEEL_PLATE, 1, SCRAP_METAL, 2, CLEAN_CLOTH, 1 ),
		NIGHT_SCOPE( BENCH, 3, true,  2, () -> of( new GunPart( GunPart.Kind.NSPU ) ), BLACK_GLASS, 1, BOLTS, 1 ),

		//his map of the bay with the ways out on it, for the next raid
		BAY_MAP(     PRESS, 1, true,  0, null, BLACK_INK, 1 ),
		PORT_MAP(    PRESS, 2, true,  0, null, BLACK_INK, 1 ),
		//(for the gate of the customs house: PortLevel.pass)
		PASS(        PRESS, 2, true,  2, () -> of( new com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind( com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind.FORGED_PASS ) ),
				COLOUR_INK, 2, LEAD_TYPE, 1, com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind.COPY_PAPER, 1 );

		public boolean map(){ return this == BAY_MAP || this == PORT_MAP; }

		public final Facility at;
		public final int level, raids;
		public final boolean power;
		private final Supplier<List<Item>> gives;
		public final LinkedHashMap<Object, Integer> takes = new LinkedHashMap<>();

		Recipe( Facility at, int level, boolean power, int raids, Supplier<List<Item>> gives, Object... takes ){
			this.at = at;
			this.level = level;
			this.power = power;
			this.raids = raids;
			this.gives = gives;
			for (int i = 0; i < takes.length; i += 2) this.takes.put( takes[i], (Integer) takes[i + 1] );
		}

		private static List<Item> of( Item... all ){ return Arrays.asList( all ); }

		//null: eaten or used at once
		public List<Item> gives(){ return gives == null ? null : gives.get(); }

		//what stands for it in the window
		public Item sample(){
			switch (this){
				case HOT_NOODLES:          return new CityFood( CityFood.Kind.NOODLES );
				case HOT_TUNA:             return new CityFood( CityFood.Kind.CANNED_TUNA );
				case FRIED_HAM:            return new CityFood( CityFood.Kind.CANNED_HAM );
				case HEARTY:               return new CityFood( CityFood.Kind.LUNCH_BOX );
				case BAY_MAP: case PORT_MAP: return new CityMaterial( CityMaterial.Kind.BLACK_INK );
				default:                   return gives().get( 0 );
			}
		}

		public String key(){ return name().toLowerCase( Locale.ENGLISH ); }

		public String title(){
			if (gives == null) return Messages.get( Hideout.class, key() );
			StringBuilder s = new StringBuilder();
			LinkedHashMap<String, Integer> all = new LinkedHashMap<>();
			for (Item i : gives()) all.merge( i.name(), i.quantity(), Integer::sum );
			for (Map.Entry<String, Integer> e : all.entrySet()) s.append( s.length() == 0 ? "" : ", " ).append( e.getKey() ).append( e.getValue() > 1 ? " ×" + e.getValue() : "" );
			return s.toString();
		}
	}

	//how much what is cooked and eaten at once fills (turns of hunger, as CityFood counts them) and heals
	private static final int[][] MEALS = { { 350, 5 }, { 400, 5 }, { 450, 8 }, { 450, 10 } };
	//how much more he can take until he is home again, after a hearty one
	public static final int HEARTY_HP = 5;

	public static String meal( Recipe r ){
		int i = r == Recipe.HOT_NOODLES ? 0 : r == Recipe.HOT_TUNA ? 1 : r == Recipe.FRIED_HAM ? 2 : 3;
		return Messages.get( Hideout.class, r == Recipe.HEARTY ? "meal_hearty" : "meal", Math.round( MEALS[i][0] * Hunger.SLOWER ), MEALS[i][1], HEARTY_HP );
	}


	public enum Study {
		LONGER( 1, 1, BLACK_GLASS, 2, CityMaterial.Kind.ALCOHOL, 1 ),
		SOONER( 2, 1, BLACK_GLASS, 2, AETHER_METER, 1 ),
		WIDER(  3, 2, AETHER_CRYSTAL, 1, INHIBITOR, 1 );

		public final int level, raids;
		public final LinkedHashMap<Object, Integer> takes = new LinkedHashMap<>();

		Study( int level, int raids, Object... takes ){
			this.level = level;
			this.raids = raids;
			for (int i = 0; i < takes.length; i += 2) this.takes.put( takes[i], (Integer) takes[i + 1] );
		}

		public String key(){ return "study_" + name().toLowerCase( Locale.ENGLISH ); }
		public String title(){ return Messages.get( Hideout.class, key() ); }
	}

	public static boolean known( Study s ){ return known[s.ordinal()]; }

	//--- how it stands

	private static final int N = Facility.values().length;
	private static final int[] levels = new int[N];
	private static final Recipe[] making = new Recipe[N];
	private static final int[] madeIn = new int[N];
	private static final boolean[] known = new boolean[Study.values().length];
	private static Study studied;
	private static int studiedIn, fuel;
	private static boolean on, hearty, printed, printedPort;
	//he was given a pistol since he last came home (give): not again until the next raid, or he would sell it and load the game for another
	private static boolean armed;
	//what is to be told as he comes home
	private static final ArrayList<String> news = new ArrayList<>();

	static { reset(); }

	public static void reset(){
		for (Facility f : Facility.values()) levels[f.ordinal()] = f.first;
		Arrays.fill( making, null );
		Arrays.fill( madeIn, 0 );
		Arrays.fill( known, false );
		studied = null;
		studiedIn = fuel = 0;
		on = true;
		hearty = printed = printedPort = armed = false;
		news.clear();
	}

	public static int level( Facility f ){ return levels[f.ordinal()]; }
	//(only for the checks)
	public static void level( Facility f, int level ){ levels[f.ordinal()] = level; }

	public static Recipe making( Facility f ){ return making[f.ordinal()]; }
	public static int madeIn( Facility f ){ return madeIn[f.ordinal()]; }
	public static Study studying(){ return studied; }
	public static int studiedIn(){ return studiedIn; }

	//--- fuel, counted in raids

	private static final int[] A_CAN = { 0, 2, 3, 5 };
	public static int aCan(){ return A_CAN[level( GEN )]; }
	public static int fuel(){ return fuel; }
	public static int tank(){ return A_CAN[level( GEN )] * level( GEN ); }
	public static boolean switchedOn(){ return on; }
	public static boolean power(){ return level( GEN ) > 0 && on && fuel > 0; }
	//which of the four lights it is drawn in
	public static int light(){ return power() ? level( GEN ) : 0; }

	public static void turn( boolean on ){
		Hideout.on = on;
		changed();
	}

	public static boolean canFill(){ return level( GEN ) > 0 && fuel + aCan() <= tank() && has( DIESEL_CAN ) > 0; }

	public static void fill(){
		if (!canFill()) return;
		take( DIESEL_CAN, 1 );
		fuel += aCan();
		changed();
	}

	//--- his things: the store's first, then what he carries

	private static Heap store(){
		return Dungeon.level instanceof HideoutLevel ? ((HideoutLevel) Dungeon.level).store() : null;
	}

	//(what was begun does not count, but a bandage is one of a pile)
	static boolean is( Item i, Object kind ){
		if (kind instanceof CityMaterial.Kind) return i instanceof CityMaterial && ((CityMaterial) i).kind() == kind;
		if (kind instanceof com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind) return i instanceof com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind && ((com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind) i).kind() == kind;
		return i instanceof CityFood && ((CityFood) i).kind() == kind && ((CityFood) i).whole();
	}

	public static Item one( Object kind ){
		return kind instanceof CityMaterial.Kind ? new CityMaterial( (CityMaterial.Kind) kind ) : kind instanceof com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind ? new com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind( (com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind) kind ) : new CityFood( (CityFood.Kind) kind );
	}

	public static int has( Object kind ){
		int n = 0;
		Heap store = store();
		if (store != null) for (Item i : store.items) if (is( i, kind )) n++;
		for (Item i : Dungeon.hero.belongings) if (is( i, kind )) n++;
		return n;
	}

	public static boolean has( Map<Object, Integer> all ){
		for (Map.Entry<Object, Integer> e : all.entrySet()) if (has( e.getKey() ) < e.getValue()) return false;
		return true;
	}

	private static void take( Object kind, int n ){
		Heap store = store();
		if (store != null) for (Item i : store.items.toArray( new Item[0] )) if (n > 0 && is( i, kind )){
			store.items.remove( i );
			n--;
		}
		ArrayList<Item> his = new ArrayList<>();
		for (Item i : Dungeon.hero.belongings) if (is( i, kind )) his.add( i );
		for (Item i : his) if (n > 0){
			i.detachAll( Dungeon.hero.belongings.backpack );
			n--;
		}
	}

	private static void take( Map<Object, Integer> all ){
		for (Map.Entry<Object, Integer> e : all.entrySet()) take( e.getKey(), e.getValue() );
		Item.updateQuickslot();
	}

	//into the store; false: no room for all of it, and nothing was put there
	static boolean put( List<Item> all ){
		Heap store = store();
		if (store == null) return false;
		LootChest box = new LootChest( store );
		ArrayList<Item> in = new ArrayList<>();
		for (Item i : all){
			//(onto a pile of the same)
			if (i.stackable){
				Item same = null;
				for (Item o : store.items) if (o.isSimilar( i ) && o.quantity() + i.quantity() <= o.pileMax()) same = o;
				if (same != null){
					same.quantity( same.quantity() + i.quantity() );
					continue;
				}
			}
			if (!box.findSpotInside( i, true )){
				store.items.removeAll( in );
				return false;
			}
			store.items.add( i );
			in.add( i );
		}
		return true;
	}

	//rows of the store, six cells wide: 60, 120, 204 cells
	private static final int[] ROWS = { 10, 10, 20, 34 };
	public static int storeRows(){ return ROWS[level( STORE )]; }

	//--- building

	public static boolean ready( Facility f ){
		Plan p = next( f );
		if (p == null || !allowed( f, level( f ) + 1 )) return false;
		for (Map.Entry<Facility, Integer> e : p.first.entrySet()) if (level( e.getKey() ) < e.getValue()) return false;
		return has( p.cost );
	}

	public static void build( Facility f ){
		if (!ready( f )) return;
		take( next( f ).cost );
		done( f );
	}

	private static void done( Facility f ){
		levels[f.ordinal()]++;
		//(the can it was built with is in it)
		if (f == GEN && level( f ) == 1) fuel = aCan();
		changed();
	}

	private static void changed(){
		if (Dungeon.level instanceof HideoutLevel) ((HideoutLevel) Dungeon.level).changed();
	}

	//--- making

	public static boolean ready( Recipe r ){
		return level( r.at ) >= r.level && making( r.at ) == null && (!r.power || power()) && has( r.takes ) && !printed( r );
	}

	//what became of it, to be told; null: it was begun
	public static String make( Recipe r ){
		if (!ready( r )) return null;
		if (r.gives == null){
			take( r.takes );
			return use( r );
		}
		if (r.raids == 0){
			take( r.takes );
			List<Item> all = r.gives();
			if (!put( all )) for (Item i : all) if (!i.collect()) Dungeon.level.drop( i, Dungeon.hero.pos ).sprite.drop();
			return Messages.get( Hideout.class, "made", r.title() );
		}
		take( r.takes );
		making[r.at.ordinal()] = r;
		madeIn[r.at.ordinal()] = r.raids;
		return null;
	}

	private static String use( Recipe r ){
		Hero hero = Dungeon.hero;
		if (r.map()){
			if (r == Recipe.BAY_MAP) printed = true;
			else printedPort = true;
			return Messages.get( Hideout.class, "printed" );
		}
		int[] m = MEALS[r == Recipe.HOT_NOODLES ? 0 : r == Recipe.HOT_TUNA ? 1 : r == Recipe.FRIED_HAM ? 2 : 3];
		if (r == Recipe.HEARTY && !hearty){
			hearty = true;
			hero.HTBoost += HEARTY_HP;
			hero.HT += HEARTY_HP;
		}
		Buff.affect( hero, Hunger.class ).satisfy( m[0] );
		hero.HP = Math.min( hero.HT, hero.HP + m[1] );
		com.watabou.noosa.audio.Sample.INSTANCE.play( r == Recipe.HOT_NOODLES ? Assets.Sounds.EAT_NOODLES : Assets.Sounds.EAT_CAN, 0.6f ); //his own
		return Messages.get( Hideout.class, "eaten", r.title() );
	}

	//--- the lab's

	public static boolean ready( Study s ){
		return level( LAB ) >= s.level && studied == null && !known( s ) && power() && has( s.takes );
	}

	public static void study( Study s ){
		if (!ready( s )) return;
		take( s.takes );
		studied = s;
		studiedIn = s.raids;
	}

	//--- from raid to raid

	//he is out of one (BayRaid): what needs the current goes on only as long as it is there
	public static void raidOver(){
		boolean power = power();
		if (power) fuel--;
		for (Facility f : Facility.values()){
			int i = f.ordinal();
			if (making[i] != null && madeIn[i] > 0 && (!making[i].power || power)) madeIn[i]--;
		}
		if (studied != null && power && --studiedIn == 0){
			known[studied.ordinal()] = true;
			news.add( Messages.get( Hideout.class, "learned", studied.title() ) );
			studied = null;
		}
		if (power && fuel == 0) news.add( Messages.get( Hideout.class, "no_fuel" ) );
		printed = printedPort = armed = false;
		if (hearty){
			hearty = false;
			Hero hero = Dungeon.hero;
			hero.HTBoost -= HEARTY_HP;
			hero.HT = Math.max( 1, hero.HT - HEARTY_HP );
			hero.HP = Math.min( hero.HP, hero.HT );
		}
	}

	//what is ready goes into the store as soon as there is room
	public static void deliver(){
		for (Facility f : Facility.values()){
			int i = f.ordinal();
			if (making[i] == null || madeIn[i] > 0) continue;
			String title = making[i].title();
			if (put( making[i].gives() )){
				making[i] = null;
				news.add( Messages.get( Hideout.class, "made", title ) );
			} else news.add( Messages.get( Hideout.class, "no_room", title ) );
		}
	}

	//the safe pouch is his from the first time he comes here
	public static boolean pouch( Hero hero ){
		if (hero.belongings.pouch != null) return false;
		hero.belongings.pouch = new com.shatteredpixel.shatteredpixeldungeon.items.gear.Pouch();
		hero.belongings.pouch.owner = hero;
		return true;
	}

	//with no gun left anywhere he is given one, once from raid to raid, or he could never go out again
	// (with the bare body of his pistol only: magazines and rounds for it)
	private static int lend( Hero hero ){
		Heap store = Dungeon.level instanceof HideoutLevel ? ((HideoutLevel) Dungeon.level).store() : null;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun side = hero.belongings.guns[com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.HOLSTER];
		if (store != null && holdsGun( store.items )) return 0;
		if (side instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun){
			com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun g = (com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun) side;
			if (g.loaded() > 0 || g.mag != null) return 0;
			for (Item i : hero.belongings) if (i != g && (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun || g.magazine().isInstance( i ))) return 0;
			if (store != null) for (Item i : store.items) if (g.magazine().isInstance( i )) return 0;
			com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine m = null;
			for (int n = 0; n < 2; n++){
				m = (com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine) com.watabou.utils.Reflection.newInstance( g.magazine() );
				m.with( Math.min( 10, m.capacity() ) );
				if (n == 0) g.loadedWith( m );
				else m.collect( hero.belongings.backpack );
			}
			((Item) com.watabou.utils.Reflection.newInstance( m.ammo() )).quantity( 20 ).collect( hero.belongings.backpack );
			new CityMedicine( CityMedicine.Kind.BANDAGE ).quantity( 2 ).collect( hero.belongings.backpack );
			return 2;
		}
		if (holdsGun( hero.belongings )) return 0;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.P365 gun = new com.shatteredpixel.shatteredpixeldungeon.items.guns.P365();
		gun.loadedWith( new com.shatteredpixel.shatteredpixeldungeon.items.guns.Mag365().with( 10 ) );
		hero.belongings.putGun( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.HOLSTER, gun );
		for (Item i : new Item[]{ new com.shatteredpixel.shatteredpixeldungeon.items.guns.Mag365().with( 10 ), new com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9().quantity( 20 ),
				new CityMedicine( CityMedicine.Kind.BANDAGE ).quantity( 2 ) }) i.collect( hero.belongings.backpack );
		return 1;
	}

	private static boolean holdsGun( Iterable<Item> among ){
		for (Item i : among) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun || i instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag && holdsGun( ((com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) i).items )) return true;
		return false;
	}

	//as he comes in
	public static void arrive(){
		if (pouch( Dungeon.hero )) news.add( Messages.get( Hideout.class, "pouch" ) );
		int lent = armed ? 0 : lend( Dungeon.hero );
		armed |= lent > 0;
		if (lent > 0) news.add( Messages.get( Hideout.class, lent == 1 ? "lent" : "lent_rounds" ) );
		com.shatteredpixel.shatteredpixeldungeon.actors.Fell.showHome();
		deliver();
		String stronger = com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.news();
		if (stronger != null) news.add( stronger );
		stronger = com.shatteredpixel.shatteredpixeldungeon.actors.hero.Agility.news();
		if (stronger != null) news.add( stronger );
		for (String s : news) GLog.p( s );
		news.clear();
		if (!SPDSettings.heroesOpen()){
			SPDSettings.heroesOpen( true );
			com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndHeroesOpen() );
		}
	}

	//how much of him is whole again when he is home; one who had blacked out there only after an operation
	private static final float[] WHOLE = { .5f, .5f, .75f, 1f };
	private static final float OUT = .25f;

	public static float rest(){ return WHOLE[level( REST )]; }

	public static void rest( Hero hero, int before, boolean out ){
		float share = out && level( CLINIC ) == 0 ? OUT : rest();
		//(an operation out there had left him with less: that is over)
		hero.updateHT( false );
		hero.HP = Math.max( Math.min( out ? 0 : before, hero.HT ), Math.round( hero.HT * share ) );
	}

	//--- what it changes elsewhere

	//how long his head swims (Concussion)
	public static float dizzy( float turns ){ return level( REST ) >= 3 ? turns - 1 : turns; }

	//the weather is known, not only the time of day
	public static boolean forecast(){ return level( RADIO ) > 0 && power(); }
	public static String sky( Sky sky ){
		String s = Messages.get( HideoutLevel.class, sky == Sky.NIGHT ? "night" : sky == Sky.DAWN ? "dawn" : "day" );
		return !forecast() || sky == Sky.NIGHT || sky == Sky.DAWN ? s : s + " · " + Messages.get( HideoutLevel.class, sky == Sky.RAIN ? "rain" : sky == Sky.OVERCAST ? "overcast" : "clear" );
	}

	public static boolean printed( Recipe r ){ return r == Recipe.BAY_MAP && printed || r == Recipe.PORT_MAP && printedPort; }
	//he has the map of where he is
	public static boolean printed(){ return com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel.port() ? printedPort : printed; }
	//the ship's radio reaches the drivers: they come for less
	public static boolean callsTaxi(){ return level( RADIO ) > 1; }
	//to be told when he is home
	public static void tell( String s ){ news.add( s ); }

	//--- kept

	private static final String LEVELS = "hideout_levels", BUILDING = "hideout_building", MAKING = "hideout_making", MADE_IN = "hideout_made_in", KNOWN = "hideout_known", STUDIED = "hideout_studied",
			STUDIED_IN = "hideout_studied_in", FUEL = "hideout_fuel", ON = "hideout_on", HEARTY = "hideout_hearty", PRINTED = "hideout_printed", NEWS = "hideout_news", ARMED = "hideout_armed";

	public static void storeInBundle( Bundle bundle ){
		bundle.put( LEVELS, levels );
		String[] m = new String[N];
		for (int i = 0; i < N; i++) m[i] = making[i] == null ? "" : making[i].name();
		bundle.put( MAKING, m );
		bundle.put( MADE_IN, madeIn );
		bundle.put( KNOWN, known );
		bundle.put( STUDIED, studied == null ? "" : studied.name() );
		bundle.put( STUDIED_IN, studiedIn );
		bundle.put( FUEL, fuel );
		bundle.put( ON, on );
		bundle.put( HEARTY, hearty );
		bundle.put( ARMED, armed );
		bundle.put( PRINTED, printed );
		bundle.put( PRINTED + "_port", printedPort );
		bundle.put( NEWS, news.toArray( new String[0] ) );
	}

	public static void restoreFromBundle( Bundle bundle ){
		reset();
		if (!bundle.contains( LEVELS )) return;
		copy( bundle.getIntArray( LEVELS ), levels );
		//(kept while building still took a raid or two: it is done)
		if (bundle.contains( BUILDING )){
			int[] going = bundle.getIntArray( BUILDING );
			for (int i = 0; i < Math.min( N, going.length ); i++) if (going[i] > 0) levels[i]++;
		}
		copy( bundle.getIntArray( MADE_IN ), madeIn );
		String[] m = bundle.getStringArray( MAKING );
		for (int i = 0; i < Math.min( N, m.length ); i++) if (!m[i].isEmpty()) making[i] = Recipe.valueOf( m[i] );
		boolean[] k = bundle.getBooleanArray( KNOWN );
		System.arraycopy( k, 0, known, 0, Math.min( k.length, known.length ) );
		String s = bundle.getString( STUDIED );
		studied = s.isEmpty() ? null : Study.valueOf( s );
		studiedIn = bundle.getInt( STUDIED_IN );
		fuel = bundle.getInt( FUEL );
		on = bundle.getBoolean( ON );
		hearty = bundle.getBoolean( HEARTY );
		armed = bundle.getBoolean( ARMED );
		printed = bundle.getBoolean( PRINTED );
		printedPort = bundle.getBoolean( PRINTED + "_port" );
		news.addAll( Arrays.asList( bundle.getStringArray( NEWS ) ) );
	}

	private static void copy( int[] from, int[] to ){ System.arraycopy( from, 0, to, 0, Math.min( from.length, to.length ) ); }
}
