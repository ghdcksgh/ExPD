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

public class Assets {

	public static class Effects {
		public static final String EFFECTS      = "effects/effects.png";
		public static final String KNOCK_LIGHT  = "sprites/knock_light.png"; //Extract Pixel Dungeon
		public static final String FIREBALL     = "effects/fireball.png";
		public static final String SPECKS       = "effects/specks.png";
		public static final String SPELL_ICONS  = "effects/spell_icons.png";
		public static final String TEXT_ICONS   = "effects/text_icons.png";
	}

	public static class Environment {
		public static final String TERRAIN_FEATURES = "environment/terrain_features.png";
		public static final String RAISED_TERRAIN = "environment/raised_terrain.png";

		public static final String VISUAL_GRID          = "environment/visual_grid.png";
		public static final String WALL_BLOCKING        = "environment/wall_blocking.png";
		public static final String OCCLUSION_SHADOWS    = "environment/occlusion_shadows.png";

		public static final String TILES_SEWERS = "environment/tiles_sewers.png";
		public static final String TILES_PRISON = "environment/tiles_prison.png";
		public static final String TILES_CAVES  = "environment/tiles_caves.png";
		public static final String TILES_CITY   = "environment/tiles_city.png";
		public static final String TILES_HALLS  = "environment/tiles_halls.png";

		public static final String TILES_CAVES_CRYSTAL  = "environment/tiles_caves_crystal.png";
		public static final String TILES_CAVES_GNOLL    = "environment/tiles_caves_gnoll.png";

		public static final String WATER_SEWERS = "environment/water0.png";
		public static final String WATER_PRISON = "environment/water1.png";
		public static final String WATER_CAVES  = "environment/water2.png";
		public static final String WATER_CITY   = "environment/water3.png";
		public static final String WATER_HALLS  = "environment/water4.png";

		public static final String CARPET           = "environment/custom_tiles/carpet.png";
		public static final String RAT_KING_ROOM    = "environment/custom_tiles/rat_king_room.png";
		public static final String WEAK_FLOOR       = "environment/custom_tiles/weak_floor.png";
		public static final String SEWER_BOSS       = "environment/custom_tiles/sewer_boss.png";
		public static final String PRISON_QUEST     = "environment/custom_tiles/prison_quest.png";
		public static final String PRISON_EXIT      = "environment/custom_tiles/prison_exit.png";
		public static final String CAVES_QUEST      = "environment/custom_tiles/caves_quest.png";
		public static final String CAVES_BOSS       = "environment/custom_tiles/caves_boss.png";
		public static final String CITY_QUEST       = "environment/custom_tiles/city_quest.png";
		public static final String KEY_ROOM_FURNITURE = "environment/custom_tiles/key_room_furniture.png"; //Extract Pixel Dungeon
		public static final String CITY_BOSS        = "environment/custom_tiles/city_boss.png";
		public static final String HALLS_SP         = "environment/custom_tiles/halls_special.png";
	}
	
	//TODO include other font assets here? Some are platform specific though...
	public static class Fonts {
		public static final String PIXELFONT= "fonts/pixel_font.png";
	}

	public static class Interfaces {
		public static final String ARCS_BG  = "interfaces/arcs1.png";
		public static final String ARCS_FG  = "interfaces/arcs2.png";

		public static final String BANNERS  = "interfaces/banners.png";
		public static final String BADGES   = "interfaces/badges.png";
		public static final String LOCKED   = "interfaces/locked_badge.png";

		public static final String CHROME   = "interfaces/chrome.png";
		public static final String ICONS    = "interfaces/icons.png";
		public static final String STATUS   = "interfaces/status_pane.png";
		public static final String MENU     = "interfaces/menu_pane.png";
		public static final String MENU_BTN = "interfaces/menu_button.png";
		public static final String TOOLBAR  = "interfaces/toolbar.png";
		public static final String SHADOW   = "interfaces/shadow.png";

		public static final String SURFACE  = "interfaces/surface.png";

		public static final String BUFFS_SMALL      = "interfaces/buffs.png";
		public static final String BUFFS_LARGE      = "interfaces/large_buffs.png";

		public static final String TALENT_ICONS     = "interfaces/talent_icons.png";
		public static final String TALENT_BUTTON    = "interfaces/talent_button.png";

		public static final String HERO_ICONS       = "interfaces/hero_icons.png";

		public static final String RADIAL_MENU      = "interfaces/radial_menu.png";

		public static final String CHANGE_ICONS    = "interfaces/change_icons.png";
	}

	//these points to resource bundles, not raw asset files
	public static class Messages {
		public static final String ACTORS   = "messages/actors/actors";
		public static final String ITEMS    = "messages/items/items";
		public static final String JOURNAL  = "messages/journal/journal";
		public static final String LEVELS   = "messages/levels/levels";
		public static final String MISC     = "messages/misc/misc";
		public static final String PLANTS   = "messages/plants/plants";
		public static final String SCENES   = "messages/scenes/scenes";
		public static final String UI       = "messages/ui/ui";
		public static final String WINDOWS  = "messages/windows/windows";
	}

	public static class Music {
		public static final String THEME_1              = "music/theme_1.ogg";
		public static final String THEME_2              = "music/theme_2.ogg";
		public static final String THEME_FINALE         = "music/theme_finale.ogg";

		public static final String SEWERS_1             = "music/sewers_1.ogg";
		public static final String SEWERS_2             = "music/sewers_2.ogg";
		public static final String SEWERS_3             = "music/sewers_3.ogg";
		public static final String SEWERS_TENSE         = "music/sewers_tense.ogg";
		public static final String SEWERS_BOSS          = "music/sewers_boss.ogg";

		public static final String PRISON_1             = "music/prison_1.ogg";
		public static final String PRISON_2             = "music/prison_2.ogg";
		public static final String PRISON_3             = "music/prison_3.ogg";
		public static final String PRISON_TENSE         = "music/prison_tense.ogg";
		public static final String PRISON_BOSS          = "music/prison_boss.ogg";

		public static final String CAVES_1              = "music/caves_1.ogg";
		public static final String CAVES_2              = "music/caves_2.ogg";
		public static final String CAVES_3              = "music/caves_3.ogg";
		public static final String CAVES_TENSE          = "music/caves_tense.ogg";
		public static final String CAVES_BOSS           = "music/caves_boss.ogg";
		public static final String CAVES_BOSS_FINALE    = "music/caves_boss_finale.ogg";

		public static final String CITY_1               = "music/city_1.ogg";
		public static final String CITY_2               = "music/city_2.ogg";
		public static final String CITY_3               = "music/city_3.ogg";
		public static final String CITY_TENSE           = "music/city_tense.ogg";
		public static final String CITY_BOSS            = "music/city_boss.ogg";
		public static final String CITY_BOSS_FINALE     = "music/city_boss_finale.ogg";

		public static final String HALLS_1              = "music/halls_1.ogg";
		public static final String HALLS_2              = "music/halls_2.ogg";
		public static final String HALLS_3              = "music/halls_3.ogg";
		public static final String HALLS_TENSE          = "music/halls_tense.ogg";
		public static final String HALLS_BOSS           = "music/halls_boss.ogg";
		public static final String HALLS_BOSS_FINALE    = "music/halls_boss_finale.ogg";
	}

	public static class Sounds {
		public static final String CLICK    = "sounds/click.mp3";
		public static final String BADGE    = "sounds/badge.mp3";
		public static final String GOLD     = "sounds/gold.mp3";

		public static final String OPEN     = "sounds/door_open.mp3";
		public static final String UNLOCK   = "sounds/unlock.mp3";
		public static final String ITEM     = "sounds/item.mp3";
		public static final String DEWDROP  = "sounds/dewdrop.mp3";
		public static final String STEP     = "sounds/step.mp3";
		public static final String WATER    = "sounds/water.mp3";
		public static final String GRASS    = "sounds/grass.mp3";
		public static final String TRAMPLE  = "sounds/trample.mp3";
		public static final String STURDY   = "sounds/sturdy.mp3";

		public static final String HIT              = "sounds/hit.mp3";
		public static final String MISS             = "sounds/miss.mp3";
		public static final String HIT_SLASH        = "sounds/hit_slash.mp3";
		public static final String HIT_STAB         = "sounds/hit_stab.mp3";
		public static final String HIT_CRUSH        = "sounds/hit_crush.mp3";
		public static final String HIT_MAGIC        = "sounds/hit_magic.mp3";
		public static final String HIT_STRONG       = "sounds/hit_strong.mp3";
		public static final String HIT_PARRY        = "sounds/hit_parry.mp3";
		public static final String HIT_ARROW        = "sounds/hit_arrow.mp3";
		public static final String ATK_SPIRITBOW    = "sounds/atk_spiritbow.mp3";
		public static final String ATK_CROSSBOW     = "sounds/atk_crossbow.mp3";
		public static final String HEALTH_WARN      = "sounds/health_warn.mp3";
		public static final String HEALTH_CRITICAL  = "sounds/health_critical.mp3";

		public static final String DESCEND  = "sounds/descend.mp3";
		public static final String EAT      = "sounds/eat.mp3";
		public static final String READ     = "sounds/read.mp3";
		public static final String LULLABY  = "sounds/lullaby.mp3";
		public static final String DRINK    = "sounds/drink.mp3";
		public static final String SHATTER  = "sounds/shatter.mp3";
		public static final String ZAP      = "sounds/zap.mp3";
		public static final String LIGHTNING= "sounds/lightning.mp3";
		public static final String LEVELUP  = "sounds/levelup.mp3";
		public static final String DEATH    = "sounds/death.mp3";
		public static final String CHALLENGE= "sounds/challenge.mp3";
		public static final String CURSED   = "sounds/cursed.mp3";
		public static final String TRAP     = "sounds/trap.mp3";
		public static final String EVOKE    = "sounds/evoke.mp3";
		public static final String TOMB     = "sounds/tomb.mp3";
		public static final String ALERT    = "sounds/alert.wav";
		public static final String NOTICE   = "sounds/notice.wav";
		public static final String MELD     = "sounds/meld.mp3";
		public static final String BOSS     = "sounds/boss.mp3";
		public static final String BLAST    = "sounds/blast.mp3";
		public static final String PLANT    = "sounds/plant.mp3";
		public static final String RAY      = "sounds/ray.mp3";
		public static final String BEACON   = "sounds/beacon.mp3";
		public static final String TELEPORT = "sounds/teleport.mp3";
		public static final String CHARMS   = "sounds/charms.mp3";
		public static final String MASTERY  = "sounds/mastery.mp3";
		public static final String PUFF     = "sounds/puff.mp3";
		public static final String ROCKS    = "sounds/rocks.mp3";
		public static final String BURNING  = "sounds/burning.mp3";
		public static final String FALLING  = "sounds/falling.mp3";
		public static final String GHOST    = "sounds/ghost.mp3";
		public static final String SECRET   = "sounds/secret.mp3";
		public static final String BONES    = "sounds/bones.mp3";
		public static final String BEE      = "sounds/bee.mp3";
		public static final String DEGRADE  = "sounds/degrade.mp3";
		public static final String MIMIC    = "sounds/mimic.mp3";
		public static final String DEBUFF   = "sounds/debuff.mp3";
		public static final String CHARGEUP = "sounds/chargeup.mp3";
		public static final String GAS      = "sounds/gas.mp3";
		public static final String CHAINS   = "sounds/chains.mp3";
		public static final String SCAN     = "sounds/scan.mp3";
		public static final String SHEEP    = "sounds/sheep.mp3";
		public static final String MINE    = "sounds/mine.mp3";

		//Extract Pixel Dungeon: the ore lift (art/tools/LiftSounds.java)
		public static final String LIFT_BELL  = "sounds/lift_bell.wav";
		public static final String LIFT_WINCH = "sounds/lift_winch.wav";
		public static final String GENERATOR = "sounds/generator.wav", SHUTTER = "sounds/shutter.wav";
		public static final String LIFT_HERE  = "sounds/lift_here.wav";

		//Extract Pixel Dungeon: real recordings of guns, cut by art/tools/SndCut.java. Which number of art/sounds/cuts.txt each one is:
		// P5, R1, R2, R4, C1, D1, D3, G1, L1 to L3, W3 to W5. Where they come from, and whose names must be shown: art/sounds
		public static final String P365_SHOT      = "sounds/p365_shot.wav";
		public static final String PISTOL_MAG_OUT = "sounds/pistol_mag_out.wav";
		public static final String PISTOL_MAG_IN  = "sounds/pistol_mag_in.wav";
		public static final String PISTOL_SLIDE   = "sounds/pistol_slide.wav";
		public static final String PISTOL_CLICK   = "sounds/pistol_click.wav";
		public static final String PISTOL_DRAW    = "sounds/pistol_draw.wav";
		public static final String PISTOL_HOLSTER = "sounds/pistol_holster.wav";
		public static final String PISTOL_RAISE   = "sounds/pistol_raise.wav";
		//one 9mm round pushed into a magazine
		public static final String ROUND_IN_1     = "sounds/round_in_1.wav";
		public static final String ROUND_IN_2     = "sounds/round_in_2.wav";
		public static final String ROUND_IN_3     = "sounds/round_in_3.wav";
		//an enemy's rifle, in sight and out of it
		public static final String RIFLE_SHOT_1   = "sounds/rifle_shot_1.wav";
		public static final String RIFLE_SHOT_2   = "sounds/rifle_shot_2.wav";
		public static final String RIFLE_SHOT_3   = "sounds/rifle_shot_3.wav";
		public static final String RIFLE_SHOT_4   = "sounds/rifle_shot_4.wav";
		//(some way off: art/tools/SndFar.java, as all _mid and _far below)
		public static final String RIFLE_MID_1    = "sounds/rifle_mid_1.wav";
		public static final String RIFLE_MID_2    = "sounds/rifle_mid_2.wav";
		public static final String RIFLE_MID_3    = "sounds/rifle_mid_3.wav";
		public static final String RIFLE_MID_4    = "sounds/rifle_mid_4.wav";
		//in the hero's own hands: every round of a burst but the last, and the last, with the tail
		public static final String RIFLE_BURST_1  = "sounds/rifle_burst_1.wav";
		public static final String RIFLE_BURST_2  = "sounds/rifle_burst_2.wav";
		public static final String RIFLE_BURST_3  = "sounds/rifle_burst_3.wav";
		public static final String RIFLE_BURST_4  = "sounds/rifle_burst_4.wav";
		public static final String RIFLE_END_1    = "sounds/rifle_end_1.wav";
		public static final String RIFLE_END_2    = "sounds/rifle_end_2.wav";
		public static final String RIFLE_END_3    = "sounds/rifle_end_3.wav";
		public static final String RIFLE_END_4    = "sounds/rifle_end_4.wav";
		//empty cases: falling, and leaving the gun (art/tools/CaseSnd.java)
		public static final String CASE_STEEL_1   = "sounds/case_steel_1.wav";
		public static final String CASE_STEEL_2   = "sounds/case_steel_2.wav";
		public static final String CASE_STEEL_3   = "sounds/case_steel_3.wav";
		public static final String CASE_STEEL_4   = "sounds/case_steel_4.wav";
		public static final String CASE_STEEL_OUT_1 = "sounds/case_steel_out_1.wav";
		public static final String CASE_STEEL_OUT_2 = "sounds/case_steel_out_2.wav";
		public static final String CASE_STEEL_OUT_3 = "sounds/case_steel_out_3.wav";
		public static final String CASE_BRASS_1   = "sounds/case_brass_1.wav";
		public static final String CASE_BRASS_2   = "sounds/case_brass_2.wav";
		public static final String CASE_BRASS_3   = "sounds/case_brass_3.wav";
		public static final String CASE_BRASS_OUT_1 = "sounds/case_brass_out_1.wav";
		//the hand tightening on the gun, one more round to go
		public static final String GUN_GRIP       = "sounds/gun_grip.wav";
		public static final String RIFLE_FAR_1    = "sounds/rifle_far_1.wav";
		public static final String RIFLE_FAR_2    = "sounds/rifle_far_2.wav";
		//a round going past close by
		// (in stereo, as heard with a hand's breadth between it and the head: by an ear, or across before the face)
		public static final String BULLET_BY_RIGHT_1 = "sounds/bullet_by_right_1.wav";
		public static final String BULLET_BY_RIGHT_2 = "sounds/bullet_by_right_2.wav";
		public static final String BULLET_BY_RIGHT_3 = "sounds/bullet_by_right_3.wav";
		public static final String BULLET_BY_LEFT_1 = "sounds/bullet_by_left_1.wav";
		public static final String BULLET_BY_LEFT_2 = "sounds/bullet_by_left_2.wav";
		public static final String BULLET_BY_LEFT_3 = "sounds/bullet_by_left_3.wav";
		public static final String BULLET_ACROSS_RIGHT_1 = "sounds/bullet_across_right_1.wav";
		public static final String BULLET_ACROSS_RIGHT_2 = "sounds/bullet_across_right_2.wav";
		public static final String BULLET_ACROSS_RIGHT_3 = "sounds/bullet_across_right_3.wav";
		public static final String BULLET_ACROSS_LEFT_1 = "sounds/bullet_across_left_1.wav";
		public static final String BULLET_ACROSS_LEFT_2 = "sounds/bullet_across_left_2.wav";
		public static final String BULLET_ACROSS_LEFT_3 = "sounds/bullet_across_left_3.wav";
		//a round into someone: into flesh, into the head, stopped by a vest, stopped by a helmet
		public static final String HIT_BODY_1 = "sounds/hit_body_1.wav";
		public static final String HIT_BODY_2 = "sounds/hit_body_2.wav";
		public static final String HIT_BODY_3 = "sounds/hit_body_3.wav";
		public static final String HIT_HEAD_1 = "sounds/hit_head_1.wav";
		public static final String HIT_HEAD_2 = "sounds/hit_head_2.wav";
		public static final String HIT_BODY_MID_1 = "sounds/hit_body_mid_1.wav";
		public static final String HIT_BODY_MID_2 = "sounds/hit_body_mid_2.wav";
		public static final String HIT_BODY_MID_3 = "sounds/hit_body_mid_3.wav";
		public static final String HIT_BODY_FAR_1 = "sounds/hit_body_far_1.wav";
		public static final String HIT_BODY_FAR_2 = "sounds/hit_body_far_2.wav";
		public static final String HIT_BODY_FAR_3 = "sounds/hit_body_far_3.wav";
		public static final String HIT_HEAD_MID_1 = "sounds/hit_head_mid_1.wav";
		public static final String HIT_HEAD_MID_2 = "sounds/hit_head_mid_2.wav";
		public static final String HIT_HEAD_FAR_1 = "sounds/hit_head_far_1.wav";
		public static final String HIT_HEAD_FAR_2 = "sounds/hit_head_far_2.wav";
		public static final String BULLET_STOP_FAR_1 = "sounds/bullet_stop_far_1.wav";
		public static final String BULLET_STOP_FAR_2 = "sounds/bullet_stop_far_2.wav";
		public static final String BULLET_STOP_FAR_3 = "sounds/bullet_stop_far_3.wav";
		public static final String HIT_VEST_1 = "sounds/hit_vest_1.wav";
		public static final String HIT_VEST_2 = "sounds/hit_vest_2.wav";
		public static final String HIT_VEST_3 = "sounds/hit_vest_3.wav";
		public static final String HIT_HELMET_1 = "sounds/hit_helmet_1.wav";
		public static final String HIT_HELMET_2 = "sounds/hit_helmet_2.wav";
		public static final String HIT_HELMET_3 = "sounds/hit_helmet_3.wav";
		//a round stopped by cover or a wall
		public static final String BULLET_STOP_1  = "sounds/bullet_stop_1.wav";
		public static final String BULLET_STOP_2  = "sounds/bullet_stop_2.wav";
		public static final String BULLET_STOP_3  = "sounds/bullet_stop_3.wav";
		public static final String[] BULLET_TILE     = numbered( "bullet_tile", 3 );
		public static final String[] BULLET_TILE_FAR = numbered( "bullet_tile_far", 3 );
		public static final String BULLET_STEEL_1 = "sounds/bullet_steel_1.wav";
		public static final String BULLET_STEEL_2 = "sounds/bullet_steel_2.wav";
		public static final String BULLET_STEEL_3 = "sounds/bullet_steel_3.wav";
		public static final String BULLET_STEEL_FAR_1 = "sounds/bullet_steel_far_1.wav";
		public static final String BULLET_STEEL_FAR_2 = "sounds/bullet_steel_far_2.wav";
		public static final String BULLET_STEEL_FAR_3 = "sounds/bullet_steel_far_3.wav";
		public static final String STONE_LAND = "sounds/stone_land.wav";
		public static final String STONE_BOUNCE = "sounds/stone_bounce.wav";
		public static final String BULLET_WOOD_1 = "sounds/bullet_wood_1.wav";
		public static final String BULLET_WOOD_2 = "sounds/bullet_wood_2.wav";
		public static final String BULLET_WOOD_3 = "sounds/bullet_wood_3.wav";
		public static final String BULLET_WOOD_FAR_1 = "sounds/bullet_wood_far_1.wav";
		public static final String BULLET_WOOD_FAR_2 = "sounds/bullet_wood_far_2.wav";
		public static final String BULLET_WOOD_FAR_3 = "sounds/bullet_wood_far_3.wav";
		public static final String BULLET_GLASS_1 = "sounds/bullet_glass_1.wav";
		public static final String BULLET_GLASS_2 = "sounds/bullet_glass_2.wav";
		public static final String BULLET_GLASS_3 = "sounds/bullet_glass_3.wav";
		public static final String BULLET_GLASS_FAR_1 = "sounds/bullet_glass_far_1.wav";
		public static final String BULLET_GLASS_FAR_2 = "sounds/bullet_glass_far_2.wav";
		public static final String BULLET_GLASS_FAR_3 = "sounds/bullet_glass_far_3.wav";
		public static final String BULLET_ARMOR_GLASS_1 = "sounds/bullet_armor_glass_1.wav";
		public static final String BULLET_ARMOR_GLASS_2 = "sounds/bullet_armor_glass_2.wav";
		public static final String BULLET_ARMOR_GLASS_3 = "sounds/bullet_armor_glass_3.wav";
		public static final String BULLET_ARMOR_GLASS_FAR_1 = "sounds/bullet_armor_glass_far_1.wav";
		public static final String BULLET_ARMOR_GLASS_FAR_2 = "sounds/bullet_armor_glass_far_2.wav";
		public static final String BULLET_ARMOR_GLASS_FAR_3 = "sounds/bullet_armor_glass_far_3.wav";
		public static final String BULLET_EARTH_1 = "sounds/bullet_earth_1.wav";
		public static final String BULLET_EARTH_2 = "sounds/bullet_earth_2.wav";
		public static final String BULLET_EARTH_3 = "sounds/bullet_earth_3.wav";
		public static final String BULLET_EARTH_FAR_1 = "sounds/bullet_earth_far_1.wav";
		public static final String BULLET_EARTH_FAR_2 = "sounds/bullet_earth_far_2.wav";
		public static final String BULLET_EARTH_FAR_3 = "sounds/bullet_earth_far_3.wav";

		public static final String[] SEARCH_CLOSET   = numbered( "search_closet", 4 );
		public static final String[] SEARCH_DRAWER   = numbered( "search_drawer", 4 );
		public static final String[] SEARCH_CUPBOARD = numbered( "search_cupboard", 4 );
		public static final String[] SEARCH_SINK     = numbered( "search_sink", 4 );
		public static final String[] SEARCH_TOOLS    = numbered( "search_tools", 4 );   //loose iron tools
		public static final String[] SEARCH_WRENCH   = numbered( "search_wrench", 3 );  //wrenches in a steel drawer
		public static final String[] SEARCH_TOOLBOX  = numbered( "search_toolbox", 3 ); //a plastic toolbox
		public static final String[] SEARCH_PARTS    = numbered( "search_parts", 4 );
		public static final String[] SEARCH_CRATE    = numbered( "search_crate", 4 );
		public static final String[] SEARCH_REGISTER = numbered( "search_register", 4 ); //the note clips of a till (the coins: safes)
		public static final String[] SEARCH_COPIER   = numbered( "search_copier", 3 );
		public static final String[] SEARCH_FILES    = numbered( "search_files", 4 );
		public static final String[] SEARCH_TRUNK    = numbered( "search_trunk", 4 );
		public static final String OPEN_WRENCH   = "sounds/open_wrench.wav";
		public static final String OPEN_REGISTER = "sounds/open_register.wav";
		public static final String OPEN_COPIER   = "sounds/open_copier.wav";
		public static final String OPEN_SERVER   = "sounds/open_server.wav";
		public static final String[] SEARCH_SERVER = numbered( "search_server", 3 );
		public static final String PICK_UP       = "sounds/pick_up.wav";
		public static final String OPEN_TRUNK    = "sounds/open_trunk.wav";
		public static final String EAT_CHOCOLATE = "sounds/eat_chocolate.wav";
		public static final String EAT_JERKY     = "sounds/eat_jerky.wav";
		public static final String EAT_CAN       = "sounds/eat_can.wav";
		public static final String EAT_NOODLES   = "sounds/eat_noodles.wav";
		public static final String EAT_RATION    = "sounds/eat_ration.wav";
		public static final String DRINK_CAN     = "sounds/drink_can.wav";

		public static final String[] SEARCH_PILLS     = numbered( "search_pills", 4 );
		public static final String[] SEARCH_COUNTER   = numbered( "search_counter", 4 );
		public static final String[] SEARCH_KITCHEN   = numbered( "search_kitchen", 4 );
		public static final String[] SEARCH_SNACKS    = numbered( "search_snacks", 3 );
		public static final String[] SEARCH_BOTTLES   = numbered( "search_bottles", 4 );
		public static final String[] SEARCH_SAFE      = numbered( "search_safe", 4 );
		public static final String[] SEARCH_AMMO      = numbered( "search_ammo", 4 );
		public static final String[] SEARCH_GUN_CASE  = numbered( "search_gun_case", 4 );
		public static final String[] SEARCH_HANGERS   = numbered( "search_hangers", 2 );
		public static final String[] SEARCH_ELECTRONICS = numbered( "search_electronics", 4 );
		public static final String OPEN_MEDICINE = "sounds/open_medicine.wav";
		public static final String OPEN_CUPBOARD = "sounds/open_cupboard.wav";
		public static final String OPEN_COUNTER  = "sounds/open_counter.wav";
		public static final String OPEN_SINK     = "sounds/open_sink.wav"; //under the kitchen sink
		public static final String OPEN_VANITY   = "sounds/open_vanity.wav"; //under the washbasin
		public static final String OPEN_FRIDGE   = "sounds/open_fridge.wav";
		public static final String OPEN_SAFE     = "sounds/open_safe.wav";
		public static final String OPEN_AMMO     = "sounds/open_ammo.wav";
		public static final String OPEN_GUN_CASE = "sounds/open_gun_case.wav";
		public static final String OPEN_CLOSET   = "sounds/open_closet.wav";
		public static final String OPEN_BAG      = "sounds/open_bag.wav";
		public static final String OPEN_DRAWER   = "sounds/open_drawer.wav";
		public static final String OPEN_FILES    = "sounds/open_files.wav";
		public static final String OPEN_CARTON   = "sounds/open_carton.wav";
		public static final String OPEN_CRATE    = "sounds/open_crate.wav";
		public static final String OPEN_TOOLBOX  = "sounds/open_toolbox.wav";
		public static final String OPEN_TOOLBOX_PLASTIC = "sounds/open_toolbox_plastic.wav";
		public static final String DOOR_WOOD       = "sounds/door_wood.wav";
		public static final String DOOR_WOOD_SHUT  = "sounds/door_wood_shut.wav";
		public static final String DOOR_GLASS      = "sounds/door_glass.wav";
		public static final String DOOR_GLASS_SHUT = "sounds/door_glass_shut.wav";
		public static final String DOOR_STEEL      = "sounds/door_steel.wav";
		public static final String DOOR_STEEL_SHUT = "sounds/door_steel_shut.wav";
		//a locked room: the handle rattled, its key turned, its card read
		public static final String DOOR_LOCKED  = "sounds/door_locked.wav";
		public static final String GRENADE_PIN  = "sounds/grenade_pin.wav";
		public static final String DOOR_UNLOCK  = "sounds/door_unlock.wav";
		public static final String DOOR_CARD    = "sounds/door_card.wav";
		public static final String CLIMB        = "sounds/climb.wav";
		public static final String USE_BANDAGE  = "sounds/use_bandage.wav";
		public static final String USE_FOAM     = "sounds/use_foam.wav";
		public static final String USE_MOSS     = "sounds/use_moss.wav"; //gel out of its tube, spread
		public static final String USE_ASPIRIN  = "sounds/use_aspirin.wav";
		public static final String USE_TRAMADOL = "sounds/use_tramadol.wav";
		public static final String USE_INJECTOR = "sounds/use_injector.wav";
		public static final String[] SURGERY       = numbered( "surgery", 4 ); //one for each of its turns
		public static final String[] STEP_CONCRETE = numbered( "step_concrete", 6 );
		public static final String[] STEP_TILE     = numbered( "step_tile", 6 );
		public static final String[] STEP_WOOD     = numbered( "step_wood", 5 );
		public static final String[] STEP_GRASS    = numbered( "step_grass", 5 );
		public static final String[] STEP_SAND     = numbered( "step_sand", 6 );
		public static final String[] STEP_DOCK     = numbered( "step_dock", 6 );

		//what is heard all the time (scenes.Ambience): long, so they are streamed, not loaded with the others
		public static final String AMB_STREET  = "sounds/amb_street.wav";
		public static final String AMB_INDOORS = "sounds/amb_indoors.wav";
		public static final String AMB_SEA     = "sounds/amb_sea.wav";

		private static String[] numbered( String name, int n ){
			String[] s = new String[n];
			for (int i = 0; i < n; i++) s[i] = "sounds/" + name + "_" + (i+1) + ".wav";
			return s;
		}

		public static String[] with( String[] all, String[]... more ){
			java.util.ArrayList<String> l = new java.util.ArrayList<>( java.util.Arrays.asList( all ) );
			for (String[] m : more) l.addAll( java.util.Arrays.asList( m ) );
			return l.toArray( new String[0] );
		}

		public static final String[] all = with( new String[]{
				CLICK, BADGE, GOLD,

				P365_SHOT, PISTOL_MAG_OUT, PISTOL_MAG_IN, PISTOL_SLIDE, PISTOL_CLICK,
				PISTOL_DRAW, PISTOL_HOLSTER, PISTOL_RAISE, ROUND_IN_1, ROUND_IN_2, ROUND_IN_3,
				RIFLE_SHOT_1, RIFLE_SHOT_2, RIFLE_SHOT_3, RIFLE_SHOT_4, RIFLE_FAR_1, RIFLE_FAR_2,
				RIFLE_MID_1, RIFLE_MID_2, RIFLE_MID_3, RIFLE_MID_4,
				RIFLE_BURST_1, RIFLE_BURST_2, RIFLE_BURST_3, RIFLE_BURST_4, RIFLE_END_1, RIFLE_END_2, RIFLE_END_3, RIFLE_END_4,
				CASE_STEEL_1, CASE_STEEL_2, CASE_STEEL_3, CASE_STEEL_4, CASE_STEEL_OUT_1, CASE_STEEL_OUT_2, CASE_STEEL_OUT_3,
				CASE_BRASS_1, CASE_BRASS_2, CASE_BRASS_3, CASE_BRASS_OUT_1, GUN_GRIP,
				HIT_BODY_MID_1, HIT_BODY_MID_2, HIT_BODY_MID_3, HIT_BODY_FAR_1, HIT_BODY_FAR_2, HIT_BODY_FAR_3,
				HIT_HEAD_MID_1, HIT_HEAD_MID_2, HIT_HEAD_FAR_1, HIT_HEAD_FAR_2, BULLET_STOP_FAR_1, BULLET_STOP_FAR_2, BULLET_STOP_FAR_3,
				BULLET_BY_RIGHT_1, BULLET_BY_RIGHT_2, BULLET_BY_RIGHT_3, BULLET_BY_LEFT_1, BULLET_BY_LEFT_2, BULLET_BY_LEFT_3,
				BULLET_ACROSS_RIGHT_1, BULLET_ACROSS_RIGHT_2, BULLET_ACROSS_RIGHT_3, BULLET_ACROSS_LEFT_1, BULLET_ACROSS_LEFT_2, BULLET_ACROSS_LEFT_3,
				BULLET_STOP_1, BULLET_STOP_2, BULLET_STOP_3,
				BULLET_STEEL_1, BULLET_STEEL_2, BULLET_STEEL_3, BULLET_STEEL_FAR_1, BULLET_STEEL_FAR_2, BULLET_STEEL_FAR_3,
				STONE_LAND, STONE_BOUNCE,
				BULLET_WOOD_1, BULLET_WOOD_2, BULLET_WOOD_3, BULLET_WOOD_FAR_1, BULLET_WOOD_FAR_2, BULLET_WOOD_FAR_3,
				BULLET_GLASS_1, BULLET_GLASS_2, BULLET_GLASS_3,
				BULLET_GLASS_FAR_1, BULLET_GLASS_FAR_2, BULLET_GLASS_FAR_3,
				BULLET_ARMOR_GLASS_1, BULLET_ARMOR_GLASS_2, BULLET_ARMOR_GLASS_3,
				BULLET_ARMOR_GLASS_FAR_1, BULLET_ARMOR_GLASS_FAR_2, BULLET_ARMOR_GLASS_FAR_3,
				BULLET_EARTH_1, BULLET_EARTH_2, BULLET_EARTH_3, BULLET_EARTH_FAR_1, BULLET_EARTH_FAR_2, BULLET_EARTH_FAR_3,
				HIT_BODY_1, HIT_BODY_2, HIT_BODY_3, HIT_HEAD_1, HIT_HEAD_2,
				HIT_VEST_1, HIT_VEST_2, HIT_VEST_3, HIT_HELMET_1, HIT_HELMET_2, HIT_HELMET_3,

				LIFT_BELL, LIFT_WINCH, LIFT_HERE, GENERATOR, SHUTTER,

				OPEN, UNLOCK, ITEM, DEWDROP, STEP, WATER, GRASS, TRAMPLE, STURDY,

				HIT, MISS, HIT_SLASH, HIT_STAB, HIT_CRUSH, HIT_MAGIC, HIT_STRONG, HIT_PARRY,
				HIT_ARROW, ATK_SPIRITBOW, ATK_CROSSBOW, HEALTH_WARN, HEALTH_CRITICAL,

				DESCEND, EAT, READ, LULLABY, DRINK, SHATTER, ZAP, LIGHTNING, LEVELUP, DEATH,
				CHALLENGE, CURSED, TRAP, EVOKE, TOMB, ALERT, MELD, BOSS, BLAST, PLANT, RAY, BEACON,
				TELEPORT, CHARMS, MASTERY, PUFF, ROCKS, BURNING, FALLING, GHOST, SECRET, BONES,
				BEE, DEGRADE, MIMIC, DEBUFF, CHARGEUP, GAS, CHAINS, SCAN, SHEEP, MINE,

				OPEN_WRENCH, OPEN_REGISTER, OPEN_COPIER, OPEN_SERVER, PICK_UP, OPEN_TRUNK, EAT_CHOCOLATE, EAT_JERKY, EAT_CAN, EAT_NOODLES, EAT_RATION, DRINK_CAN,
				OPEN_MEDICINE, OPEN_CUPBOARD, OPEN_COUNTER, OPEN_SINK, OPEN_VANITY, OPEN_FRIDGE, OPEN_SAFE, OPEN_AMMO, OPEN_GUN_CASE, OPEN_CLOSET, OPEN_BAG,
				OPEN_DRAWER, OPEN_FILES, OPEN_CARTON, OPEN_CRATE, OPEN_TOOLBOX, OPEN_TOOLBOX_PLASTIC,
				DOOR_WOOD, DOOR_WOOD_SHUT, DOOR_GLASS, DOOR_GLASS_SHUT, DOOR_STEEL, DOOR_STEEL_SHUT, DOOR_LOCKED, DOOR_UNLOCK, DOOR_CARD, GRENADE_PIN, CLIMB,
				USE_BANDAGE, USE_FOAM, USE_MOSS, USE_ASPIRIN, USE_TRAMADOL, USE_INJECTOR
		}, SEARCH_CLOSET, SEARCH_DRAWER, SEARCH_CUPBOARD, SEARCH_SINK, SEARCH_TOOLS, SEARCH_WRENCH, SEARCH_TOOLBOX, SEARCH_PARTS,
				SEARCH_CRATE, SEARCH_REGISTER, SEARCH_COPIER, SEARCH_SERVER, SEARCH_FILES, SEARCH_TRUNK,
				SEARCH_PILLS, SEARCH_COUNTER, SEARCH_KITCHEN, SEARCH_SNACKS, SEARCH_BOTTLES, SEARCH_SAFE, SEARCH_AMMO, SEARCH_GUN_CASE, SEARCH_HANGERS, SEARCH_ELECTRONICS,
				SURGERY, com.shatteredpixel.shatteredpixeldungeon.items.guns.GunSounds.ALL, com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.ALL, STEP_CONCRETE, STEP_TILE, STEP_WOOD, STEP_GRASS, STEP_SAND, STEP_DOCK );
	}

	public static class Splashes {
		public static final String WARRIOR  = "splashes/warrior.jpg";
		public static final String MAGE     = "splashes/mage.jpg";
		public static final String ROGUE    = "splashes/rogue.jpg";
		public static final String HUNTRESS = "splashes/huntress.jpg";
		public static final String DUELIST  = "splashes/duelist.jpg";
		public static final String CLERIC   = "splashes/cleric.jpg";

		//Extract Pixel Dungeon: the four heroes (HeroClass). Stand-ins until the portraits are done (art/tools/HeroSheets.java)
		public static final String HERO_SILVER = "splashes/hero_silver.png";
		public static final String HERO_RAVEN  = "splashes/hero_raven.png";
		public static final String HERO_GOLD   = "splashes/hero_gold.png";
		public static final String HERO_ONYX   = "splashes/hero_onyx.png";

		public static final String SEWERS   = "splashes/sewers.jpg";
		public static final String PRISON   = "splashes/prison.jpg";
		public static final String CAVES    = "splashes/caves.jpg";
		public static final String CITY     = "splashes/city.jpg";
		public static final String HALLS    = "splashes/halls.jpg";

		public static class Title {
			public static final String ARCHS         = "splashes/title/archs.png";
			public static final String BACK_CLUSTERS = "splashes/title/back_clusters.png";
			public static final String MID_MIXED     = "splashes/title/mid_mixed.png";
			public static final String FRONT_SMALL   = "splashes/title/front_small.png";
		}
	}

	public static class Sprites {
		public static final String ITEMS        = "sprites/items.png";
		public static final String ITEM_ICONS   = "sprites/item_icons.png";
		//Extract Pixel Dungeon: inventory pictures of materials, one 32x32 cell each, same order as the materials row in items.png
		public static final String MATERIALS_INV = "sprites/materials_inventory.png";
		public static final String GOODS_INV = "sprites/goods_inventory.png";
		//Extract Pixel Dungeon: inventory pictures of the backpacks, one 64x48 cell each (art/items/packs.js)
		public static final String PACKS_INV = "sprites/packs_inventory.png";
		public static final String HEADGEAR_INV = "sprites/headgear_inventory.png"; //Extract Pixel Dungeon: helmets, headsets, the soft plate (art/tools/PutHelm.java)
		public static final String ARMOR_INV = "sprites/armor_inventory.png"; //Extract Pixel Dungeon: plates and vests
		public static final String PACKS_WORN = "sprites/packs_worn.png";
		public static final String VESTS_WORN = "sprites/vests_worn.png"; //art/tools/VestWorn.java
		//Extract Pixel Dungeon: inventory pictures of the weapons, 13 to a row, each in a place of 2x5 cells (art/items/weapons.txt)
		public static final String WEAPONS_INV = "sprites/weapons_inventory.png";
		//Extract Pixel Dungeon: inventory pictures of the armours, all in one row, 32x48 each (art/tools/Armors.java)
		public static final String ARMORS_INV  = "sprites/armors_inventory.png";
		//Extract Pixel Dungeon: bag pictures of guns as big as the cells they take, 16 pixels a cell (art/tools/Guns.java)
		public static final String GUNS_INV    = "sprites/guns_inventory.png";
		public static final String BOW_DRAW    = "sprites/bow_draw.png";
		//Extract Pixel Dungeon: guns in the hero's hands, 8x4 each, a row a gun (TestGun.heldRow); the muzzle flash at 8,0 (art/tools/HeldGun.java)
		public static final String GUNS_HELD   = "sprites/guns_held.png";

		public static final String WARRIOR  = "sprites/warrior.png";
		public static final String MAGE     = "sprites/mage.png";
		public static final String ROGUE    = "sprites/rogue.png";
		public static final String HUNTRESS = "sprites/huntress.png";
		public static final String DUELIST  = "sprites/duelist.png";
		public static final String CLERIC   = "sprites/cleric.png";
		//Extract Pixel Dungeon: the four heroes, in the class sheets' layout (art/tools/HeroSheets.java)
		//(each also as hero_<x>_armed.png, without the hands hanging at his sides: they are on the gun, art/tools/HeldGun.java)
		public static final String HERO_SILVER = "sprites/hero_silver.png";
		public static final String HERO_ROLL	= "sprites/hero_roll.png"; //Extract Pixel Dungeon
		public static final String HERO_RAVEN  = "sprites/hero_raven.png";
		public static final String HERO_GOLD   = "sprites/hero_gold.png";
		public static final String HERO_ONYX   = "sprites/hero_onyx.png";
		public static final String AVATARS  = "sprites/avatars.png";
		public static final String AMULET   = "sprites/amulet.png";

		public static final String RAT      = "sprites/rat.png";
		//Extract Pixel Dungeon: monsters of the first raid map, floor 1 (art/monsters)
		public static final String BURROW_RAT    = "sprites/burrow_rat.png";
		public static final String WOLF          = "sprites/wolf.png";
		public static final String EMPTY_CLOTHES = "sprites/empty_clothes.png";
		//floor 2
		public static final String BLIND_MOLE     = "sprites/blind_mole.png";
		public static final String STONE_TOAD     = "sprites/stone_toad.png";
		public static final String CRYSTAL_LIZARD = "sprites/crystal_lizard.png";
		public static final String OVERSEER       = "sprites/overseer.png";
		//floor 3. The echo is painted by effects.EchoArt
		public static final String LIGHT_DROP     = "sprites/light_drop.png";
		public static final String KNOCKER        = "sprites/knocker.png";
		//the boss of floor 3, its feathers, and the small birds of light (art/monsters/canary_export.html, lightbird_anim.html)
		public static final String CANARY         = "sprites/canary.png";
		public static final String CANARY_FEATHER = "sprites/canary_feather.png";
		public static final String LIGHT_BIRD     = "sprites/light_bird.png";
		public static final String BRUTE    = "sprites/brute.png";
		public static final String SPINNER  = "sprites/spinner.png";
		public static final String DM300    = "sprites/dm300.png";
		public static final String WRAITH   = "sprites/wraith.png";
		public static final String UNDEAD   = "sprites/undead.png";
		public static final String KING     = "sprites/king.png";
		public static final String PIRANHA  = "sprites/piranha.png";
		public static final String EYE      = "sprites/eye.png";
		public static final String GNOLL    = "sprites/gnoll.png";
		public static final String CRAB     = "sprites/crab.png";
		public static final String GOO      = "sprites/goo.png";
		public static final String SWARM    = "sprites/swarm.png";
		public static final String SKELETON = "sprites/skeleton.png";
		public static final String SHAMAN   = "sprites/shaman.png";
		public static final String THIEF    = "sprites/thief.png";
		public static final String TENGU    = "sprites/tengu.png";
		public static final String SHEEP    = "sprites/sheep.png";
		public static final String KEEPER   = "sprites/shopkeeper.png";
		public static final String BAT      = "sprites/bat.png";
		public static final String ELEMENTAL= "sprites/elemental.png";
		public static final String MONK     = "sprites/monk.png";
		public static final String WARLOCK  = "sprites/warlock.png";
		public static final String GOLEM    = "sprites/golem.png";
		public static final String STATUE   = "sprites/statue.png";
		public static final String SUCCUBUS = "sprites/succubus.png";
		public static final String SCORPIO  = "sprites/scorpio.png";
		public static final String FISTS    = "sprites/yog_fists.png";
		public static final String YOG      = "sprites/yog.png";
		public static final String LARVA    = "sprites/larva.png";
		public static final String GHOST    = "sprites/ghost.png";
		public static final String MAKER    = "sprites/wandmaker.png";
		public static final String TROLL    = "sprites/blacksmith.png";
		public static final String IMP      = "sprites/imp.png";
		public static final String RATKING  = "sprites/ratking.png";
		public static final String BEE      = "sprites/bee.png";
		public static final String MIMIC    = "sprites/mimic.png";
		public static final String ROT_LASH = "sprites/rot_lasher.png";
		public static final String ROT_HEART= "sprites/rot_heart.png";
		public static final String GUARD    = "sprites/guard.png";
		public static final String WARDS    = "sprites/wards.png";
		public static final String GUARDIAN = "sprites/guardian.png";
		public static final String SLIME    = "sprites/slime.png";
		public static final String SNAKE    = "sprites/snake.png";
		public static final String NECRO    = "sprites/necromancer.png";
		public static final String GHOUL    = "sprites/ghoul.png";
		public static final String RIPPER   = "sprites/ripper.png";
		public static final String SPAWNER  = "sprites/spawner.png";
		public static final String DM100    = "sprites/dm100.png";
		public static final String PYLON    = "sprites/pylon.png";
		public static final String DM200    = "sprites/dm200.png";
		public static final String LOTUS    = "sprites/lotus.png";
		public static final String NINJA_LOG        = "sprites/ninja_log.png";
		public static final String SPIRIT_HAWK      = "sprites/spirit_hawk.png";
		public static final String SENTRY           = "sprites/sentry.png";
		public static final String CRYSTAL_WISP     = "sprites/crystal_wisp.png";
		public static final String CRYSTAL_GUARDIAN = "sprites/crystal_guardian.png";
		public static final String CRYSTAL_SPIRE    = "sprites/crystal_spire.png";
		public static final String GNOLL_GUARD      = "sprites/gnoll_guard.png";
		public static final String GNOLL_SAPPER     = "sprites/gnoll_sapper.png";
		public static final String GNOLL_GEOMANCER  = "sprites/gnoll_geomancer.png";
		public static final String FUNGAL_SPINNER   = "sprites/fungal_spinner.png";
		public static final String FUNGAL_SENTRY    = "sprites/fungal_sentry.png";
		public static final String FUNGAL_CORE      = "sprites/fungal_core.png";
		public static final String VAULT_TOKENS_DOOR= "sprites/vault_tokens_door.png";
		public static final String VAULT_MIRROR     = "sprites/vault_mirror.png";
		public static final String VAULT_BOSS_ELEMENTAL= "sprites/vault_boss_elemental.png";
	}
}
