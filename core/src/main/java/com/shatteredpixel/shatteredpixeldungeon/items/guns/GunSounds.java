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
package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

public class GunSounds {

	private static final String[] GUNS = { "p365", "glock17", "mp5", "mp133", "sks",
			// the sixteen new ones, and what comes through a suppressor of each calibre
			"m9a3", "m1911", "glock18", "ak74m", "aks74u", "akm", "m4a1", "m870", "mp153", "saiga12", "m1a", "sr25", "svds", "m700", "mosin", "sv98",
			"sup_9", "sup_45", "sup_545", "sup_556", "sup_762", "sup_12" };
	public static final int ROOM = 0, HALL = 1, ALLEY = 2, OPEN = 3;
	private static final String[] PLACE = { "room", "hall", "alley", "open" };
	private static final String[] HANDS = { "glock17_mag_out", "glock17_mag_in", "glock17_slide", "mp5_bolt_back", "mp5_mag_out", "mp5_mag_in", "mp5_slap",
			"mp133_shell_1", "mp133_shell_2", "mp133_shell_3", "mp133_pump", "sks_bolt_back", "sks_clip_in", "sks_rounds_down", "sks_clip_out", "sks_bolt",
			"hull_out", "hull_1", "hull_2", "hull_3",
			"m9a3_mag_out", "m9a3_mag_in", "m9a3_slide", "m1911_mag_out", "m1911_mag_in", "m1911_slide", "ak_mag_out", "ak_mag_in", "ak_bolt", "m4_mag_out", "m4_mag_in", "m4_bolt", "m4_catch",
			"saiga_mag_out", "saiga_mag_in", "m1a_mag_out", "m1a_mag_in", "m1a_bolt", "svd_mag_out", "svd_mag_in", "svd_bolt", "sniper_mag_out", "sniper_mag_in", "m700_bolt", "sv98_bolt", "mosin_bolt", "mosin_clip_in",
			"mp153_bolt", "m870_pump", "m870_shell_1", "m870_shell_2", "m870_shell_3", "part_on", "part_off", "light_click", "thunder_1", "thunder_2" };
	//sounds of the world that have a dull twin
	private static final String[] WALLED = { "rifle_shot_1", "rifle_shot_2", "rifle_shot_3", "rifle_shot_4", "rifle_mid_1", "rifle_mid_2", "rifle_mid_3", "rifle_mid_4",
			"rifle_far_1", "rifle_far_2", "unlock", "grenade_pin", "blast", "hit_parry", "notice", "door_glass", "door_glass_shut", "pistol_mag_in", "glock17_mag_in", "mp5_mag_in", "mp133_shell_1", "mp133_pump", "sks_rounds_down", "door_open", "door_steel", "door_steel_shut", "door_wood", "door_wood_shut",
			"ak_bolt", "ak_mag_in", "m1911_mag_in", "m1a_bolt", "m1a_mag_in", "m4_bolt", "m4_catch", "m4_mag_in", "m700_bolt", "m870_pump", "m870_shell_1", "m9a3_mag_in", "mosin_bolt", "mosin_clip_in", "mp153_bolt", "saiga_mag_in",
			"sniper_mag_in", "sv98_bolt", "svd_bolt", "svd_mag_in",
			"step_concrete_1", "step_concrete_2", "step_concrete_3", "step_concrete_4", "step_concrete_5", "step_concrete_6" };

	private static String file( String name ){
		return "sounds/" + name + ".wav";
	}

	private static final HashSet<String> dull = new HashSet<>();
	public static final String[] ALL;
	static {
		ArrayList<String> all = new ArrayList<>();
		for (String g : GUNS){
			all.add( file( g + "_shot" ) );
			dull.add( g + "_shot" );
		}
		for (String h : HANDS) all.add( file( h ) );
		dull.addAll( Arrays.asList( WALLED ) );
		dull.addAll( Voices.NAMES );
		for (String d : dull) all.add( file( d + "_wall" ) );
		ALL = all.toArray( new String[0] );
	}

	//---- what stands round a cell

	private static final int RAYS = 24, FAR = 24;
	private static int cell = -1, turn = -1;
	private static Level where = null;
	private static final float[] mix = new float[4];
	//how large the room is: 1 middling, less for a small one
	private static float size = 1f;

	//how much of each ring is heard, fired from that cell (their squares add up to one)
	public static synchronized float[] around( int from ){
		Level l = Dungeon.level;
		int now = (int) (com.watabou.noosa.Game.timeTotal * 2);
		if (l == where && from == cell && now == turn) return mix;
		where = l;
		cell = from;
		turn = now;
		int w = l.width();
		float sum = 0;
		int near = 0;
		for (int r = 0; r < RAYS; r++){
			double a = Math.PI * 2 * r / RAYS;
			float d = FAR;
			for (float s = 0.5f; s < FAR; s += 0.5f){
				int x = Math.round( from % w + (float) Math.cos( a ) * s ), y = Math.round( from / w + (float) Math.sin( a ) * s );
				if (x < 0 || y < 0 || x >= w || y >= l.height()) break;
				int c = x + y * w;
				if (c != from && (l.losBlocking[c] || l.glassShut( c ))){
					d = s;
					break;
				}
			}
			sum += d;
			if (d <= 7) near++;
		}
		float mean = sum / RAYS, shut = near / (float) RAYS;
		Arrays.fill( mix, 0 );
		if (l.roofed( from )){
			//from a room into a hall as it widens
			float hall = step( mean, 4.5f, 10f );
			mix[ROOM] = 1f - hall;
			mix[HALL] = hall;
			size = 0.85f + 0.04f * Math.min( mean, 4.5f );
		} else {
			float alley = step( shut, 0.45f, 0.85f );
			mix[ALLEY] = alley;
			mix[OPEN] = 1f - alley;
			size = 1f;
		}
		for (int i = 0; i < 4; i++) mix[i] = (float) Math.sqrt( mix[i] );
		return mix;
	}

	private static float step( float v, float from, float to ){
		float k = Math.max( 0, Math.min( 1, (v - from) / (to - from) ) );
		return k * k * (3 - 2 * k);
	}

	//---- shots


	private static String[] rings( String gun ){
		String[] all = new String[PLACE.length];
		for (int k = 0; k < all.length; k++) all[k] = file( gun + "_" + PLACE[k] );
		return all;
	}

	//someone has it now
	public static void need( TestGun gun ){
		if (gun != null && gun.art() != null) Sample.INSTANCE.load( rings( gun.voice( gun.art() ) ) );
	}

	//(as a map is entered)
	public static void forMap(){
		HashSet<String> here = new HashSet<>();
		if (Dungeon.hero != null) for (com.shatteredpixel.shatteredpixeldungeon.items.Item i : Dungeon.hero.belongings) if (i instanceof TestGun && ((TestGun) i).art() != null) here.add( ((TestGun) i).voice( ((TestGun) i).art() ) );
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : Dungeon.level.mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy){
			TestGun g = ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) m).inHand();
			if (g != null && g.art() != null) here.add( g.voice( g.art() ) );
		}
		for (String g : GUNS){
			if (here.contains( g )) Sample.INSTANCE.load( rings( g ) );
			else for (String r : rings( g )) Sample.INSTANCE.unload( r );
		}
	}

	//one that was not looked for: read now
	private static String ready( String ring ){
		if (!Sample.INSTANCE.has( ring )) Sample.INSTANCE.load( ring );
		return ring;
	}

	private static float loud( TestGun gun ){ return Math.min( 1f, (float) Math.pow( gun.noise() / 13f, 0.37f ) ); }
	private static float fall( TestGun gun ){ return TestGun.SHOT_FALL * Math.max( 1f, 10f / gun.noise() ); }

	public static void fire( TestGun of, String own, int i, int n ){
		fire( of, own, i, n, 1f );
	}

	public static void fire( TestGun of, String own, int i, int n, float volume ){
		String gun = of.voice( own );
		volume *= loud( of );
		volume *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.loud( gun + "_shot" );
		float pitch = Random.Float( 0.975f, 1.025f );
		Sample.INSTANCE.play( file( gun + "_shot" ), volume, pitch ); //his own
		boolean last = i == n - 1;
		float[] m = around( Dungeon.hero.pos );
		int most = 0;
		for (int k = 1; k < 4; k++) if (m[k] > m[most]) most = k;
		float ring = last || n <= 3 ? volume : volume * 0.75f;
		for (int k = 0; k < 4; k++) if (last ? m[k] > 0.05f : k == most) Sample.INSTANCE.play( ready( file( gun + "_" + PLACE[k] ) ), ring * m[k], pitch / size ); //his own
	}

	//from someone else, `off` cells from the hero (near: at him). The ring carries farther than the shot itself
	public static void theirs( TestGun of, String own, boolean near, PointF off ){
		theirs( of, own, near ? 0.8f : 0.45f, off );
	}

	static void theirs( TestGun of, String own, float volume, PointF off ){
		String gun = of.voice( own );
		volume *= loud( of );
		float fall = fall( of ), pitch = Random.Float( 0.97f, 1.03f ), open = TestGun.playFrom( file( gun + "_shot" ), off, volume, fall, pitch );
		if (open < 0.05f) return;
		float[] m = around( TestGun.cellAt( off ) );
		for (int k = 0; k < 4; k++) if (m[k] > 0.05f) TestGun.playFrom( ready( file( gun + "_" + PLACE[k] ) ), off, volume * m[k] * open, fall * 0.6f, pitch / size );
	}

	//---- through walls

	public static String wall( String sound ){
		String name = sound.substring( sound.lastIndexOf( '/' ) + 1, sound.lastIndexOf( '.' ) );
		return dull.contains( name ) ? file( name + "_wall" ) : null;
	}

	//how freely a sound from that cell reaches him: 1 nothing between, 0 only through the walls; round a corner it is between them, less the longer the way round
	private static final int WAY = 45;
	public static float through( int from ){
		Level l = Dungeon.level;
		int to = Dungeon.hero.pos, w = l.width();
		if (from == to || from < 0 || from >= l.length()) return 1f;
		int dx = to % w - from % w, dy = to / w - from / w, n = Math.max( Math.abs( dx ), Math.abs( dy ) ), doors = 0;
		boolean wall = false;
		int last = from;
		for (int i = 1; i < n * 2; i++){
			int c = Math.round( from % w + dx * i / (n * 2f) ) + w * Math.round( from / w + dy * i / (n * 2f) );
			if (c == last || c == to || c == from) continue;
			last = c;
			if (l.muffles( c ) || l.glassShut( c )) wall = true;
			else if (l.map[c] == Terrain.DOOR) doors++;
		}
		float k = 1f;
		if (wall){
			int way = SoundCloud.steps( from, to, WAY );
			k = way < 0 ? 0f : Math.max( 0f, 0.7f - 0.07f * (way - n) );
		}
		return doors > 0 ? k * 0.5f : k;
	}

	//---- someone else's hands

	public static void at( String name, int cell, float volume ){
		TestGun.playAt( file( name ), cell, 0.8f * volume, TestGun.LOUD_FALL, Random.Float( 0.97f, 1.03f ) );
	}

	//---- his hands

	public static void hand( String name, float delay ){
		Sample.INSTANCE.playDelayed( file( name ), delay, 0.8f, Random.Float( 0.98f, 1.02f ) ); //his own
	}

	public static void raise(){
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_RAISE, 0.3f, Random.Float( 0.95f, 1.05f ) ); //his own
	}

	//a long gun off his shoulder or back onto it
	public static void sling( float pitch ){
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_DRAW, 0.8f, 0.82f * pitch ); //his own
	}

	public static void brass(){
		TestGun.dropCase( new String[]{ Assets.Sounds.CASE_BRASS_OUT_1 }, new String[]{ Assets.Sounds.CASE_BRASS_1, Assets.Sounds.CASE_BRASS_2, Assets.Sounds.CASE_BRASS_3 } );
	}

	public static final float PUMP_AT = 0.38f, BACK = 0.11f, FALL = 0.36f;
	private static int hulls = 0;
	//thrown out at once by a shotgun that loads itself
	public static void hullOut(){
		float v = 0.55f * Random.Float( 0.85f, 1.15f ), side = Random.Float( 0.2f, 0.45f );
		Sample.INSTANCE.playDelayed( file( "hull_out" ), 0.05f, 0.4f * 0.75f, 0.4f, Random.Float( 0.95f, 1.05f ) ); //his own
		Sample.INSTANCE.playDelayed( file( "hull_" + (1 + hulls++ % 3) ), 0.05f + FALL * Random.Float( 0.93f, 1.1f ), v * (1f - side), v, Random.Float( 0.95f, 1.05f ) ); //his own
	}

	//out as the bolt is drawn
	public static void brassLater( float delay ){
		float v = 0.5f * Random.Float( 0.8f, 1.2f ), side = Random.Float( 0.2f, 0.5f );
		Sample.INSTANCE.playDelayed( Assets.Sounds.CASE_BRASS_OUT_1, delay, 0.3f, 0.36f, Random.Float( 0.92f, 1.02f ) ); //his own
		Sample.INSTANCE.playDelayed( new String[]{ Assets.Sounds.CASE_BRASS_1, Assets.Sounds.CASE_BRASS_2, Assets.Sounds.CASE_BRASS_3 }[Random.Int( 3 )], delay + 0.3f, v * (1f - side), v, Random.Float( 0.88f, 0.98f ) ); //his own
	}
	public static void hull(){
		float out = PUMP_AT + BACK, v = 0.55f * Random.Float( 0.85f, 1.15f ), side = Random.Float( 0.2f, 0.45f );
		Sample.INSTANCE.playDelayed( file( "hull_out" ), out, 0.4f * 0.75f, 0.4f, Random.Float( 0.95f, 1.05f ) ); //his own
		Sample.INSTANCE.playDelayed( file( "hull_" + (1 + hulls++ % 3) ), out + FALL * Random.Float( 0.93f, 1.1f ), v * (1f - side), v, Random.Float( 0.95f, 1.05f ) ); //his own
	}
}
