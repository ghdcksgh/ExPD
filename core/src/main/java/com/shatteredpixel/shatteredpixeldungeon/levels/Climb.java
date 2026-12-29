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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

public class Climb {

	private static final HashMap<String, Integer> TURNS = new HashMap<>();
	static {
		for (String key : new String[]{ "bench", "rebar", "pipes", "beams", "sand", "cement", "form_panels", "planter", "lot_barrier",
				"barrier", "crowd_fence", "flower_bed", "gate_arm", "sea_wall", "lounger", "bund", "sort_belt" }) TURNS.put( key, 1 );
		for (String key : new String[]{ "hedge", "barricade", "car", "abandoned_car", "crashed_car", "burnt_car", "brick_wall", "patrol_car", "sandbags", "bricks", "planks" }) TURNS.put( key, 2 );
	}

	//low, and not to be climbed: barbed wire, trees, a roof or a machine, a pile that gives way, the drop behind it
	private static final HashSet<String> NOT = new HashSet<>( Arrays.asList( "fence", "gate_shut", "street_tree", "tree", "pine", "bus_stop", "fountain",
			"generator", "wash_tank", "dumpster", "trash_bin", "boxes", "crates", "checkpoint", "pit_rail", "pole", "jars", "pots", "tap", "papers",
			"bus", "truck", "lamp", "drum", "tyres", "pallet", "rubble", "spill", "vending", "pump", "canopy_post", "fallen_palm", "burnt_tree",
			"bed", "wardrobe", "drawers", "kitchen", "table", "sofa", "bookcase", "toilet_bowl", "sink", "stairs", "fridge", "stove", "washer",
			"cloth_rack", "counter", "parts_box", "shelf", "workbench", "ladder", "tool_shelf", "cook_line", "forklift", "desk", "cabinet",
			"tyre_rack", "car_lift", "tool_chest", "snack_shelf", "drink_fridge", "cartons",
			//its sections 1 to 3
			"barbed_wire", "wire_barrier", "motorbike", "bush", "clothesline", "fish_boxes", "gear_crate", "guard_booth", "patio_table", "stall", "produce", "flagpole", "nets",
			"drying_nets", "ambulance", "blast_wall", "subway", "ramp", "ramp_wall", "floodlight", "tram", "med_tent", "suitcase", "med_cart", "bollard",
			"mooring_post", "buffer_stop", "sunk_boat", "burnt_boat", "upturned_boat", "rope", "monument", "army_truck", "traps", "watchtower", "skiff",
			"atm", "bank_counter", "bar_counter", "blackboard", "booth_seat", "boxed_goods", "bunk", "buoy_rack", "coffee_table", "cooler", "copier", "dj_booth", "escalator",
			"evidence", "fish_stand", "fitting_room", "fold_table", "planter_box", "globe", "grain", "gun_locker", "hospital_bed", "jail_bars", "lockers", "mailboxes",
			"mannequin", "med_cabinet", "meeting_table", "notice", "operating_table", "pill_shelf", "plant", "plastic_crates", "reception", "rice_sacks", "rod_rack",
			"safe_boxes", "scanner", "school_desk", "server_rack", "mirror", "tv_shelf", "vault_door", "chairs",
			//its sections 4 and 5
			"earth_wall", "parasol", "fallen_parasol", "lifeguard_tower", "volley_net", "surf_rack", "kiosk", "beach_shower", "beached_boat", "luggage_cart", "scaffold",
			"cable_spool", "site_toilet", "wheelbarrow", "coach", "cot", "container", "container_truck", "crane", "tram_stop", "slide", "swing", "picnic_table", "culvert",
			"beacon", "bathtub", "island", "buffet", "piano", "safe", "telescope", "mixer", "bleachers", "hoop", "pillar", "dead_lamp", "stairs_down", "light_stairs",
			"signal", "fallen_fence", "scale", "luggage", "tall_rack", "plate_rack", "control_desk", "valve", "cut_table", "gas_bottles", "xray", "steel_plates", "pump_set", "battery_rack", "paper_rolls", "press",
			"grain_spill", "stage", "crane_scrap", "cold_box", "boiler", "wagon", "loco", "tank_truck", "open_container", "reach_stacker", "hull", "hull_block" ) );

	public static boolean named( String key ){
		return TURNS.containsKey( key ) || NOT.contains( key );
	}

	//how many turns it takes to get over what is in this cell; 0: not to be climbed
	public static int turns( int cell ){
		Level l = Dungeon.level;
		if (l == null || !l.climbing() || cell < 0 || cell >= l.length() || !Tactics.lowCover( cell ) && !l.headWall( cell )) return 0;
		Integer t = TURNS.get( l.thingAt( cell ) );
		return t == null ? 0 : t;
	}

	//where he comes down who climbs from `from` over `over`; -1: no way
	public static int beyond( int from, int over ){
		Level l = Dungeon.level;
		int to = 2 * over - from, w = l.width();
		if (!l.insideMap( over ) || !l.insideMap( to ) || Math.abs( to % w - from % w ) + Math.abs( to / w - from / w ) != 2) return -1;
		if (l.looksDownOn( from, to ) || l.looksDownOn( to, from )) return -1;
		return free( to ) ? to : -1;
	}

	public static boolean free( int cell ){
		return Dungeon.level.passable[cell] && Actor.findChar( cell ) == null;
	}

	//what he would climb from where he stands (the button, and the arrow on the wall); -1: nothing. What he faces comes first
	public static int over( Hero hero ){
		Level l = Dungeon.level;
		if (l == null || !l.climbing() || l.solid[hero.pos] || hero.rooted) return -1;
		int w = l.width(), best = -1;
		for (int d : new int[]{ -w, 1, w, -1 }){
			int over = hero.pos + d;
			if (turns( over ) == 0 || beyond( hero.pos, over ) == -1) continue;
			if (Tactics.faces( hero.pos, over )) return over;
			if (best == -1) best = over;
		}
		return best;
	}

	//how high he stands who is up on it, in dots (HeroSprite)
	public static int height( int cell ){
		return turns( cell ) != 2 ? 0 : Dungeon.level.headWall( cell ) ? 14 : 9;
	}

	//a line about it for who looks at it closely (WndInfoCell); null: nothing to say
	public static String line( int cell ){
		int t = turns( cell );
		return t == 0 ? null : Messages.get( Climb.class, Dungeon.level.headWall( cell ) ? "head" : t == 1 ? "waist" : "chest" );
	}
}
