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

import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.Stuff;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

public class Materials {

	private static final HashMap<String, Stuff> OF = new HashMap<>();

	//the map's edge out in the open and the view from a window: nothing there to hit, the round flies on out of the map. No sound
	private static final HashSet<String> OPEN = new HashSet<>( Arrays.asList(
			"lane", "view", "balcony", "sea", "road", "street", "away", "alley", "sidewalk", "promenade", "yard", "forecourt", "floor",
			"beyond", "below", "lamp_room", "grass", "jetty", "bridge", "doorway", "beach", "terrace", "parking", "breakwater", "pool", "rocks",
			"track", "dock_floor", "dock_steps" ) );

	private static void put( Stuff stuff, String... keys ){
		for (String key : keys){
			if (OF.put( key, stuff ) != null) throw new IllegalStateException( "named twice: " + key );
		}
	}

	static {
		//brick, concrete, stone, plaster
		put( Stuff.BRICK, "building", "apartment", "apt_wall", "villa", "gym", "school", "school_link", "guard_booth", "planter", "fountain",
				"barricade", "nameplate", "emblem", "bollard",
				"shop_back", "end_wall", "brick_wall", "pole", "jars", "print_shop", "warehouse", "house", "shops",
				"highway", "laundry", "hardware", "diner", "garage", "gas_station", "store", "barrier", "rubble",
				"clothes_shop", "market", "pharmacy", "health_post", "electronics", "tackle_store", "it_tower", "ward_office", "hospital", "office", "bank", "club",
				"clinic", "arcade", "police", "yacht_shop", "hotel", "blast_wall", "ramp", "ramp_wall", "monument", "subway", "planter_box",
				"beach_shower", "sea_wall", "bricks", "culvert", "pillar", "grand_hotel", "annex", "coast_post", "unfinished_tower", "yacht_club", "lighthouse",
				"bund", "cellar", "customs", "ferry_terminal", "freight_house", "harbour_office", "ironworks", "logistics", "plate_shop", "tank_control", "tyre_shop", "silo", "dock_wall" );
		put( Stuff.TILE, "sink", "bathtub", "toilet_bowl" );
		//sheet metal, bars, machines.
		put( Stuff.STEEL, "lamp", "signal", "bus_sign", "shelter_sign", "hoarding", "fence", "school_gate", "gate_shut", "washer",
				"wash_tank", "site_office", "pit_rail", "pump_truck", "rebar", "shelter_door", "flagpole", "excavator", "pipes", "beams", "goal",
				"dumpster", "lot_barrier", "lot_booth", "car", "abandoned_car", "crashed_car", "trash_bin", "floodlight", "generator",
				"fridge", "tv", "extinguisher", "button", "lift", "lift_other", "stairs", "neighbour", "mailbox", "lockers", "gap", "tap", "cellar_door",
				"burnt_car", "bus", "truck", "vending", "pump", "canopy_post", "drum", "crowd_fence", "stove", "cook_line", "forklift", "car_lift",
				"tool_chest", "drink_fridge", "cabinet", "shelf", "tool_shelf", "parts_box", "ladder", "cloth_rack", "tyre_rack", "snack_shelf", "workbench",
				"motorbike", "gate_arm", "patrol_car", "ambulance", "barbed_wire", "tram", "med_cart", "buffer_stop", "sunk_boat", "burnt_boat",
				"army_truck", "traps", "watchtower", "atm", "cooler", "copier", "dj_booth", "escalator", "evidence", "gun_locker", "hospital_bed", "jail_bars",
				"mailboxes", "mirror", "operating_table", "safe_boxes", "scanner", "server_rack", "tv_shelf", "vault_door", "buoy_rack", "med_cabinet",
				"luggage_cart", "scaffold", "wheelbarrow", "coach", "container", "container_truck", "crane", "tram_stop", "slide", "swing", "beacon", "safe", "telescope",
				"mixer", "hoop", "dead_lamp", "stairs_down", "light_stairs",
				"battery_rack", "boiler", "control_desk", "crane_scrap", "cut_table", "gas_bottles", "gas_tank", "hull", "hull_block", "loco", "oil_tank", "open_container", "plate_rack", "press", "pump_set",
				"reach_stacker", "scale", "sort_belt", "stage", "steel_plates", "tall_rack", "tank_truck", "valve", "wagon", "wire_fence", "fallen_fence", "xray", "sewer_mouth" );
		put( Stuff.GLASS, "glass", "autodoor", "window", "bus_stop", "shop_window", "side_window", "glass_door" );
		//trees, boards, furniture
		put( Stuff.WOOD, "door", "street_tree", "tree", "pine", "bench", "form_panels", "pit_wall", "crates", "checkpoint", "toilet",
				"wardrobe", "desk", "kitchen", "table", "nightstand", "chair", "shoes", "coffee_table", "papers",
				"pallet", "bookcase", "drawers", "counter", "fallen_palm", "burnt_tree",
				"gear_crate", "patio_table", "stall", "mooring_post", "upturned_boat", "skiff", "bank_counter", "bar_counter", "blackboard", "fold_table", "globe",
				"meeting_table", "notice", "pill_shelf", "reception", "rod_rack", "school_desk", "chairs", "bunk", "fish_stand", "clothesline",
				"lounger", "lifeguard_tower", "surf_rack", "kiosk", "beached_boat", "cable_spool", "site_toilet", "planks", "picnic_table", "island", "buffet", "piano",
				"bleachers" );
		//soil, sacks, leaves, cloth: a dull thud
		put( Stuff.EARTH, "hedge", "lawn", "sand", "cement", "boxes", "pit", "field", "bed", "sofa", "armchair", "plant", "pots",
				"flower_bed", "tyres", "cartons", "spill",
				"sandbags", "bush", "fish_boxes", "produce", "nets", "drying_nets", "wire_barrier", "med_tent", "suitcase", "rope", "booth_seat",
				"boxed_goods", "fitting_room", "grain", "mannequin", "plastic_crates", "rice_sacks",
				"earth_wall", "parasol", "fallen_parasol", "volley_net", "cot",
				"cold_box", "grain_spill", "luggage", "paper_rolls" );
	}

	public static boolean open( String key ){
		return key != null && OPEN.contains( key );
	}

	//null: not in the table, or open
	public static Stuff of( String key ){
		return OF.get( key );
	}
}
