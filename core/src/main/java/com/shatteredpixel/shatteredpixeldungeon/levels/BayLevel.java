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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.CityLoot;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Arrays;

public class BayLevel extends Level {

	@Override
	public boolean shootsBack(){
		return true;
	}

	//the ground is in sheets, for a phone may take no picture wider than 2048; the rest is one picture for each part
	static CityMap D = CityMap.BAY;
	protected static String picture(){ return D.pictures; }
	public static boolean port(){ return D == CityMap.PORT; }
	private static String ground( String sheet ){ return picture() + "ground_" + sheet + ".png"; }
	private static String over( int part ){ return picture() + "over_" + part + ".png"; }
	private static String marks( int part ){ return picture() + "marks_" + part + ".png"; }
	private static String broken( int part ){ return picture() + "broken_" + part + ".png"; }

	private static String doors( int part ){ return picture() + "doors_" + part + ".png"; }

	//nothing but floors above or below in it: not fetched before he is on one
	private static boolean upstairs( String sheet ){
		return Integer.parseInt( sheet.split( "_" )[1] ) * D.SHEET >= CITY * 16;
	}

	//a cell's piece of the ground
	public static Image groundAt( int x, int y ){
		int s = D.SHEET / 16;
		String sheet = x / s + "_" + y / s;
		if (kindAt( cellOf( x, y ) ) != ' ' && Arrays.asList( D.GROUNDS ).contains( sheet )) return new Image( ground( sheet ), x % s * 16, y % s * 16, 16, 16 );
		//not drawn yet
		Image none = new Image( com.watabou.gltextures.TextureCache.createSolid( 0xFF17191D ) );
		none.scale.set( 16 );
		return none;
	}

	//where it is: Dungeon.newLevel (see ShelterLevel.DEPTH). Not a boss's or a shop's depth
	public static final int DEPTH = 13, BRANCH = 2;

	static int W = D.W, H = D.H;

	//(one of them is played at a time: everything kept for all of a map below is made anew when the other is begun or loaded)
	protected CityMap map(){ return CityMap.BAY; }

	private static synchronized void use( CityMap map ){
		if (D == map) return;
		D = map;
		W = D.W;
		H = D.H;
		CITY = D.CITY;
		sea = null;
		make();
	}

	//all that is worked out of the map's data once
	private static void make(){
		makeBlocks();
		makeFloors();
		makeWays();
		makeLocks();
		makeBoxes();
		makePanes();
	}

	private static final int ARRIVE = cellOf( 1, 39 );
	//(the plan of its five sections: he comes in at the west side only, the first time always by the upper alley)
	private static final int[] STARTS = { ARRIVE, cellOf( 1, 123 ), cellOf( 31, 159 ) };
	private static final int[] STARTS_LATER = { ARRIVE, cellOf( 1, 123 ), cellOf( 31, 159 ), cellOf( 60, 10 ), cellOf( 58, 108 ), cellOf( 121, 117 ), cellOf( 115, 59 ), cellOf( 147, 10 ), cellOf( 156, 167 ), cellOf( 199, 66 ),
			cellOf( 218, 140 ), cellOf( 261, 10 ), cellOf( 294, 74 ), cellOf( 346, 117 ), cellOf( 349, 10 ) };
	protected int[] starts(){ return com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen ? STARTS_LATER : STARTS; }
	protected int arrive = ARRIVE;

	{
		use( map() );
		color1 = 0x48763c;
		color2 = 0x59994a;
		viewDistance = 16;
	}

	@Override
	public String[] pictures() {
		ArrayList<String> all = new ArrayList<>();
		for (String s : D.GROUNDS) if (!upstairs( s )) all.add( ground( s ) );
		for (int i = 0; i < D.PARTS; i++) all.addAll( Arrays.asList( over( i ), marks( i ), broken( i ), doors( i ) ) );
		all.addAll( Arrays.asList( BayWater.pictures() ) );
		return all.toArray( new String[0] );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	public boolean rolling() {
		return true;
	}

	@Override
	public boolean weighs() {
		return true;
	}

	@Override
	public boolean ofTheCity() {
		return true;
	}

	@Override
	public String stepSound( int cell ) {
		char in = soundAt( cell );
		if (in != ' ') return stepOn( in == 'w' || in == 'D' ? Assets.Sounds.STEP_WOOD : in == 'c' || in == 'I' ? Assets.Sounds.STEP_CONCRETE : Assets.Sounds.STEP_TILE );
		switch (keyAt( cell )){
			case "grass": return stepOn( Assets.Sounds.STEP_GRASS );
			case "beach": return stepOn( Assets.Sounds.STEP_SAND );
			case "jetty": return stepOn( Assets.Sounds.STEP_DOCK );
			default:      return stepOn( Assets.Sounds.STEP_CONCRETE );
		}
	}

	//in a building: what its floor or door is of (D.SOUNDS); a space: outside
	private static char soundAt( int cell ){
		return D.SOUNDS[cell / W].charAt( cell % W );
	}

	@Override
	public String doorSound( int cell, boolean open ) {
		switch (soundAt( cell )){
			case 'I': return open ? Assets.Sounds.DOOR_STEEL : Assets.Sounds.DOOR_STEEL_SHUT;
			case 'G': return open ? Assets.Sounds.DOOR_GLASS : Assets.Sounds.DOOR_GLASS_SHUT;
			default:  return open ? Assets.Sounds.DOOR_WOOD : Assets.Sounds.DOOR_WOOD_SHUT;
		}
	}

	//how many cells off the sea is, up to SEA_HEARD (walls or not: it comes over the roofs)
	private static final int SEA_HEARD = 16;
	private static byte[] sea;
	private static int seaFrom( int cell ){
		if (sea == null){
			byte[] d = new byte[W * H];
			Arrays.fill( d, (byte) SEA_HEARD );
			int[] queue = new int[W * H];
			int n = 0;
			for (int i = 0; i < W * H; i++) if ("sea".equals( keyAt( i ) )){
				d[i] = 0;
				queue[n++] = i;
			}
			for (int k = 0; k < n; k++){
				int c = queue[k];
				if (d[c] + 1 >= SEA_HEARD) break;
				for (int y = -1; y < 2; y++) for (int x = -1; x < 2; x++){
					int a = c % W + x, b = c / W + y;
					if (a < 0 || b < 0 || a >= W || b >= H || d[a + b * W] < SEA_HEARD) continue;
					d[a + b * W] = (byte) (d[c] + 1);
					queue[n++] = a + b * W;
				}
			}
			sea = d;
		}
		return sea[cell];
	}

	@Override
	public float[] ambience( int cell ) {
		//(under the ground: nothing of the wind and the waves)
		Floor f = floorAt( cell );
		if (f != null && f.no < 0) return new float[]{ 0.03f, 1f, 0f };
		float shore = 1f - seaFrom( groundOf( cell ) ) / (float) SEA_HEARD;
		float in = indoors( cell );
		return new float[]{ blend( in, 0.12f * (1f - shore), 1f - 0.7f * shore ), blend( in, 1f, 0f ), blend( in, 0.2f * shore, shore ) };
	}

	private static float blend( float in, float inside, float outside ){
		return (float) Math.sqrt( in * inside * inside + (1f - in) * outside * outside );
	}

	@Override
	public boolean roofed( int cell ){
		return soundAt( cell ) != ' ';
	}

	private static final float[] INSIDE = { 0.35f, 0.6f, 0.78f, 0.9f, 0.97f }, BEFORE = { 0.15f, 0.05f };
	private float indoors( int cell ){
		boolean in = roofed( cell );
		float[] near = in ? INSIDE : BEFORE;
		int[] queue = new int[64], steps = new int[64];
		queue[0] = cell;
		for (int k = 0, n = 1; k < n; k++){
			if (steps[k] == near.length) break;
			for (int d : new int[]{ -1, 1, -W, W }){
				int c = queue[k] + d;
				if (c < 0 || c >= length() || !passable[c]) continue;
				if (roofed( c ) != in) return near[steps[k]];
				boolean been = false;
				for (int i = 0; i < n && !been; i++) been = queue[i] == c;
				if (been || n == queue.length) continue;
				queue[n] = c;
				steps[n++] = steps[k] + 1;
			}
		}
		return in ? 1f : 0f;
	}

	public static int cellOf( int x, int y ){
		return x + W * y;
	}

	private static char kindAt( int cell ){
		return D.LAYOUT[cell / W].charAt( cell % W );
	}

	@Override
	public String thingAt( int cell ){
		return keyAt( cell );
	}

	@Override
	protected boolean build() {
		setSize( W, H );
		lay();
		ArrayList<Integer> gone = new ArrayList<>();
		for (String s : D.GLASS_GONE) gone.add( paneAt( s ) );
		int[] cells = new int[gone.size()];
		for (int i = 0; i < cells.length; i++) cells[i] = gone.get( i );
		brokenGlass( cells );
		int[] starts = starts();
		arrive = firstTime() ? starts[0] : starts[com.watabou.utils.Random.Int( starts.length )];
		transitions.add( new LevelTransition( this, arrive, LevelTransition.Type.REGULAR_ENTRANCE, 1, 0, LevelTransition.Type.REGULAR_EXIT ) );
		return true;
	}

	//(the first raid always begins at the same place)
	protected boolean firstTime(){ return com.shatteredpixel.shatteredpixeldungeon.Raid.finished == 0; }

	private static int paneAt( String s ){
		String[] a = s.split( " " );
		return cellOf( Integer.parseInt( a[0] ), Integer.parseInt( a[1] ) );
	}

	//(again for every one loaded: one saved before the drawing changed then has the new one)
	private void lay(){
		int[] info = new int[W * H];
		for (int i = 0; i < W * H; i++){
			char c = kindAt( i );
			if (c == '+'){
				if (map[i] != Terrain.OPEN_DOOR) map[i] = Terrain.DOOR;
				for (int l : LOCKS) if (l == i && !opened.contains( i )) map[i] = Terrain.LOCKED_DOOR;
			} else if (i >= CITY * W && (c == ' ' || floorAt( i ) == null || floorAt( i ).rim( i % W, i / W ))) map[i] = Terrain.WALL;
			else map[i] = c == '#' || c == '=' ? Terrain.WALL : c == 'o' || c == 'g' ? Terrain.STATUE : Terrain.EMPTY;
			info[i] = BayInfo.index( thingAt( i ) );
		}
		customTiles.clear();
		customTiles.add( new BayInfo( W, H, info ) );
	}

	//nothing leads out of it yet
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		return false;
	}

	//the edge of what is drawn, what is not drawn yet, and the sea: seen past, not walked on
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		closeSea();
		seesOver = false;
	}

	private void closeSea(){
		for (int i = 0; i < W * H; i++) if (sea( i )) passable[i] = avoid[i] = false;
	}
	private static boolean sea( int cell ){ return kindAt( cell ) == '~' || kindAt( cell ) == ' '; }

	@Override
	public void updateCellFlags( int cell ){
		super.updateCellFlags( cell );
		if (sea( cell )) passable[cell] = avoid[cell] = false;
	}

	void ashore( Hero hero ){
		closeSea();
		if (hero == null || !insideMap( hero.pos ) || !sea( hero.pos )) return;
		int best = -1;
		for (int i = 0; i < W * H; i++) if (passable[i] && !solid[i] && !sea( i ) && Actor.findChar( i ) == null && (best == -1 || trueDistance( i, hero.pos ) < trueDistance( best, hero.pos ))) best = i;
		if (best == -1) return;
		hero.pos = best;
		if (hero.sprite != null) hero.sprite.place( best );
	}

	private static final char GLASS_DOOR = '%';

	@Override
	public boolean doorway( int cell ) {
		return super.doorway( cell ) || kindAt( cell ) == GLASS_DOOR;
	}

	@Override
	public boolean glassShut( int cell ) {
		return super.glassShut( cell ) && !(kindAt( cell ) == GLASS_DOOR && Actor.findChar( cell ) != null);
	}

	public boolean glassDoor( int cell ){
		return kindAt( cell ) == GLASS_DOOR;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch != Dungeon.hero && Dungeon.level == this && com.shatteredpixel.shatteredpixeldungeon.actors.Eyes.again( this )) GameScene.afterObserve();
		if (kindAt( ch.pos ) == GLASS_DOOR && heroFOV != null && heroFOV[ch.pos]) TestGun.playAt( Assets.Sounds.DOOR_GLASS, ch.pos, 0.8f, TestGun.STOP_FALL, 1f );
	}

	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}

	private static final java.util.HashSet<String> WHOLE = new java.util.HashSet<>( Arrays.asList( "container", "container_truck", "coach", "culvert", "tram", "bus", "truck",
			"army_truck", "med_tent", "kiosk", "lifeguard_tower", "watchtower", "subway", "monument", "guard_booth", "ambulance", "crane", "beached_boat", "sunk_boat",
			"burnt_boat", "upturned_boat",
			"oil_tank", "gas_tank", "silo", "wagon", "loco", "hull", "hull_block", "tank_truck", "reach_stacker" ) );
	//the taxi that waits at the kerb (addExits) is not in the drawing of the map: its two cells are told here, a car like the others
	private static final int TAXI = cellOf( 100, 134 );
	static {
		for (int c : new int[]{ TAXI, TAXI + 1 }){
			D.LAYOUT[c / W] = with( D.LAYOUT[c / W], c % W, 'o' );
			D.INFO[c / W] = with( D.INFO[c / W], c % W, D.CODES.charAt( BayInfo.index( "abandoned_car" ) ) );
		}
	}
	private static String with( String row, int at, char c ){ return row.substring( 0, at ) + c + row.substring( at + 1 ); }

	private static int[] BLOCK; //which of them a cell is of, or -1
	private static int blocks;
	private static void makeBlocks(){
		BLOCK = new int[W * H];
		blocks = W;
		Arrays.fill( BLOCK, -1 );
		for (int i = 0; i < W * H; i++){
			if (!whole( i ) || BLOCK[i] >= 0) continue;
			if (highway( i )) BLOCK[i] = i % W;
			else spread( i, blocks++ );
		}
		for (String s : D.OVER){
			int[] n = Piece.numbers( s );
			if (n[11] != 0 || n[7] == n[8] && n[9] == n[10]) continue;
			boolean one = true;
			for (int y = n[9]; y <= n[10]; y++) for (int x = n[7]; x <= n[8]; x++){
				char k = kindAt( cellOf( x, y ) );
				one &= (k == '=' || k == 'o') && BLOCK[cellOf( x, y )] < 0;
			}
			if (!one) continue;
			for (int y = n[9]; y <= n[10]; y++) for (int x = n[7]; x <= n[8]; x++) BLOCK[cellOf( x, y )] = blocks;
			blocks++;
		}
		makeCells();
	}
	//the cells of each, and the part of the map it takes up with a cell to spare (left, top, right, bottom)
	private static int[][] CELLS, ROUND;
	private static void makeCells(){
		CELLS = new int[blocks][];
		ROUND = new int[blocks][];
		int[] n = new int[blocks];
		for (int b : BLOCK) if (b >= 0) n[b]++;
		for (int b = 0; b < blocks; b++){
			CELLS[b] = new int[n[b]];
			ROUND[b] = new int[]{ W, H, 0, 0 };
		}
		for (int i = W * H - 1; i >= 0; i--){
			int b = BLOCK[i];
			if (b < 0) continue;
			CELLS[b][--n[b]] = i;
			int[] r = ROUND[b];
			r[0] = Math.min( r[0], Math.max( 0, i % W - 1 ) );
			r[1] = Math.min( r[1], Math.max( 0, i / W - 1 ) );
			r[2] = Math.max( r[2], Math.min( W, i % W + 2 ) );
			r[3] = Math.max( r[3], Math.min( H, i / W + 2 ) );
		}
	}

	private static String keyAt( int cell ){
		return D.KEYS[D.CODES.indexOf( D.INFO[cell / W].charAt( cell % W ) )];
	}

	private static boolean highway( int cell ){
		return keyAt( cell ).equals( "highway" );
	}

	private static boolean whole( int cell ){
		return kindAt( cell ) == '#' || kindAt( cell ) == '=' && WHOLE.contains( keyAt( cell ) );
	}

	private static void spread( int from, int block ){
		java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
		next.add( from );
		BLOCK[from] = block;
		while (!next.isEmpty()){
			int c = next.poll();
			for (int d : new int[]{ -W, W, c % W > 0 ? -1 : 0, c % W < W - 1 ? 1 : 0 }){
				int n = c + d;
				if (n < 0 || n >= W * H || BLOCK[n] >= 0 || !whole( n ) || !keyAt( n ).equals( keyAt( from ) )) continue;
				BLOCK[n] = block;
				next.add( n );
			}
		}
	}

	//---- the sky of this raid, and the street lamps
	private com.shatteredpixel.shatteredpixeldungeon.actors.Sky sky = com.shatteredpixel.shatteredpixeldungeon.actors.Sky.DAY;

	@Override
	public com.shatteredpixel.shatteredpixeldungeon.actors.Sky sky(){ return sky; }

	@Override
	public boolean farSight(){ return true; }

	//one lamp in three still burns, and all of the government's floodlights. By cell: which lamp lights it best, or null
	private static final float LAMP = 3.6f, FLOOD = 6f;
	private float[][] lamps = null;

	private void lightLamps(){
		float[][] all = new float[W * H][];
		for (int i = 0; i < W * H; i++){
			String key = thingAt( i );
			boolean flood = "floodlight".equals( key );
			if (!flood && !("lamp".equals( key ) && (i * 2654435761L >>> 7) % 3 == 0)) continue;
			if (flood && i % W > 0 && "floodlight".equals( thingAt( i - 1 ) ) || i >= W && key.equals( thingAt( i - W ) )) continue;
			float r = flood ? FLOOD : LAMP;
			float[] lamp = { i % W + .5f, i / W + .5f, r };
			for (int y = Math.max( 0, i / W - 7 ); y <= Math.min( H - 1, i / W + 7 ); y++) for (int x = Math.max( 0, i % W - 7 ); x <= Math.min( W - 1, i % W + 7 ); x++){
				double d = Math.hypot( x - i % W, y - i / W );
				int c = cellOf( x, y );
				if (d > r || roofed( c )) continue;
				float[] o = all[c];
				if (o == null || Math.hypot( x + .5f - o[0], y + .5f - o[1] ) / o[2] > d / r) all[c] = lamp;
			}
		}
		lamps = all;
	}

	@Override
	public float[] lampAt( int cell ){
		if (lamps == null) lightLamps();
		return lamps[cell];
	}

	@Override
	public boolean lamplit( int cell ){
		if (sky() == com.shatteredpixel.shatteredpixeldungeon.actors.Sky.OVERCAST || sky() == com.shatteredpixel.shatteredpixeldungeon.actors.Sky.RAIN) return false;
		float[] l = lampAt( cell );
		return l != null && Math.hypot( cell % W + .5f - l[0], cell / W + .5f - l[1] ) < l[2] * .7f;
	}

	private boolean[] lit = new boolean[0]; //those in his sight

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		if (c == Dungeon.hero && up( c.pos ) != seesOver) seeOver( !seesOver );
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero) return;
		com.shatteredpixel.shatteredpixeldungeon.actors.Eyes.night( this, fieldOfView );
		boolean[] now = new boolean[blocks];
		//(nobody sees further than this, a corner he leans round counted)
		int far = com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.farthest() + 2;
		for (int y = Math.max( 0, c.pos / W - far ); y <= Math.min( H - 1, c.pos / W + far ); y++) for (int x = Math.max( 0, c.pos % W - far ); x <= Math.min( W - 1, c.pos % W + far ); x++){
			int i = cellOf( x, y );
			if (BLOCK[i] >= 0 && fieldOfView[i]) now[BLOCK[i]] = true;
		}
		if (lit.length != blocks) lit = new boolean[blocks];
		for (int b = 0; b < blocks; b++){
			if (now[b]) for (int i : CELLS[b]) fieldOfView[i] = visited[i] = true;
			//they reach further than the part of the fog drawn anew at each step
			if (now[b] != lit[b] && CELLS[b].length > 0) GameScene.updateFog( ROUND[b][0], ROUND[b][1], ROUND[b][2] - ROUND[b][0], ROUND[b][3] - ROUND[b][1] );
		}
		lit = now;
		com.shatteredpixel.shatteredpixeldungeon.actors.Eyes.cover( this, fieldOfView );
	}

	@Override
	public boolean plainFog() {
		return true;
	}

	@Override
	public int tileVisual( int pos, int visual, boolean walls, String tex ) {
		return -1;
	}

	@Override
	public boolean regionFeatures() {
		return false;
	}


	private static final int STAIRS = cellOf( 296, 162 ), FOOT = cellOf( 297, 162 ), HATCH = cellOf( 295, 151 ), HEAD = cellOf( 295, 152 );
	private static final float STAIR_TURNS = 3f;

	//in its top room
	public static boolean up( int cell ){
		return D == CityMap.BAY && cell % W >= 295 && cell % W <= 297 && cell / W >= 151 && cell / W <= 153;
	}

	//in the room at its foot, or its door
	public static boolean inLighthouse( int cell ){
		return D == CityMap.BAY && cell % W >= 295 && cell % W <= 297 && cell / W >= 162 && cell / W <= 165;
	}

	//what he goes up to for the stairs that a tap is on, or -1 (Hero.handle)
	public int stairsAt( int cell ){
		if (Dungeon.hero == null || !visited[cell] || apart( cell )) return -1;
		if (lockAt( cell ) != null) return cell;
		if (gimmick( cell ) != -1) return gimmick( cell );
		Way way = wayAt( cell );
		if (way != null) return way.step;
		if (up( Dungeon.hero.pos )) return cell == HATCH ? HATCH : -1;
		return D == CityMap.BAY && (cell == STAIRS || cell == STAIRS - 1) ? STAIRS : -1;
	}

	//up there nothing of the house below stands in the way of his sight or his rounds, and he looks past the gun locker, which stands against the glass
	private boolean seesOver = false;

	private void seeOver( boolean over ){
		seesOver = over;
		com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.wallsMoved( this );
		for (int y = 161; y <= 165; y++) for (int x = 294; x <= 298; x++){
			int c = cellOf( x, y );
			losBlocking[c] = !over && (Terrain.flags[map[c]] & Terrain.LOS_BLOCKING) != 0;
			solid[c] = !over && (Terrain.flags[map[c]] & Terrain.SOLID) != 0;
		}
		for (int y = 151; y <= 153; y++) for (int x = 295; x <= 297; x++){
			int c = cellOf( x, y );
			losBlocking[c] = !over && (Terrain.flags[map[c]] & Terrain.LOS_BLOCKING) != 0;
		}
	}

	//he stands beside them (Hero.actUseLift)
	public void useStairs( final Hero hero ){
		final int to = up( hero.pos ) ? FOOT : HEAD;
		if (Actor.findChar( to ) != null) return;
		hero.busy();
		for (int i = 0; i < 3; i++) Sample.INSTANCE.playDelayed( stepOn( Assets.Sounds.STEP_CONCRETE ), i * 0.28f, 0.5f, 0.5f, 0.95f + 0.05f * (i % 2) ); //his own
		hero.sprite.parent.add( new AlphaTweener( hero.sprite, 0, 0.35f ){
			@Override
			protected void onComplete() {
				super.onComplete();
				hero.move( to, false );
				hero.sprite.place( to );
				Dungeon.observe();
				GameScene.updateFog();
				hero.sprite.parent.add( new AlphaTweener( hero.sprite, 1, 0.35f ) );
				hero.spendAndNext( STAIR_TURNS );
			}
		} );
	}


	public static int CITY = D.CITY; //the rows of the city; the floors are below

	public static class Floor {
		public final int x, y, w, h, no; //its place on this map; which floor (-1: under the ground)
		private final int overX, overY;
		public final String house;

		Floor( String s ){
			String[] a = s.split( " " );
			x = Integer.parseInt( a[0] );
			y = Integer.parseInt( a[1] );
			w = Integer.parseInt( a[2] );
			h = Integer.parseInt( a[3] );
			overX = Integer.parseInt( a[4] );
			overY = Integer.parseInt( a[5] );
			no = Integer.parseInt( a[6] );
			house = a[7];
		}

		//its rim: nobody sees past it
		private boolean rim( int cx, int cy ){
			return cx == x || cy == y || cx == x + w - 1 || cy == y + h - 1;
		}
	}

	public static Floor[] FLOORS;
	private static byte[] FLOOR_OF; //from 1; 0: none
	private static void makeFloors(){
		FLOORS = new Floor[D.FLOORS.length];
		FLOOR_OF = new byte[W * (H - CITY)];
		for (int i = 0; i < FLOORS.length; i++){
			Floor f = FLOORS[i] = new Floor( D.FLOORS[i] );
			for (int y = f.y; y < f.y + f.h; y++) for (int x = f.x; x < f.x + f.w; x++) FLOOR_OF[x + (y - CITY) * W] = (byte) (i + 1);
		}
	}

	//null: in the city
	public static Floor floorAt( int cell ){
		if (cell < CITY * W || cell >= W * H) return null;
		int i = FLOOR_OF[cell - CITY * W];
		return i == 0 ? null : FLOORS[i - 1];
	}

	@Override
	public boolean apart( int cell ) {
		return Dungeon.hero != null && Dungeon.hero.pos >= 0 && (cell >= CITY * W || Dungeon.hero.pos >= CITY * W) && floorAt( cell ) != floorAt( Dungeon.hero.pos )
				|| cell < CITY * W && roomAt( cell ) != -1;
	}

	private int roomAt( int cell ){
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at = Dungeon.hero == null || Dungeon.level != this ? null : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( Dungeon.hero );
		if (at == null || at.ahead( cell ) > 0) return -1;
		Floor f = floorAt( at.inside() );
		if (f == null) return -1;
		int x = cell % W - f.overX, y = cell / W - f.overY;
		if (x < 0 || y < 0 || x >= f.w || y >= f.h) return -1;
		int up = cellOf( f.x + x, f.y + y );
		return roofed( cell ) || losBlocking[up] || losBlocking[cell] || glass( up ) ? up : -1;
	}

	private static final int ROOM_SEEN = 9;

	//how it is seen: only what he saw of it from where he stood, dim (he looks out); bright right round him, and the front of the house, along which he looks
	@Override
	public int fogLook( int cell ) {
		if (cell >= CITY * W) return -1;
		int up = roomAt( cell );
		if (up == -1) return -1;
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( Dungeon.hero );
		if (at == null) return -1;
		int from = at.inside();
		if (distance( from, up ) > ROOM_SEEN) return 0;
		if (up == from || at.ahead( cell ) == 0) return 2;
		int seen = distance( from, up ) == 1 ? 2 : 1;
		if (losBlocking[up] || glass( up )){
			for (int n : PathFinder.NEIGHBOURS8) if (up + n >= 0 && up + n < length() && !losBlocking[up + n] && !glass( up + n ) && floorAt( up + n ) != null && roofed( groundOf( up + n ) )
					&& com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.lineClear( from, up + n )) return seen;
			return 0;
		}
		return com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.lineClear( from, up ) ? seen : 0;
	}

	//the room round him at a window: made as he steps up to it, gone as he steps back. over: what of it stands before people
	private static class WindowRoom extends Group {
		private final BayLevel level;
		private final boolean over;
		private com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow shown = null;

		WindowRoom( BayLevel level, boolean over ){
			this.level = level;
			this.over = over;
		}

		@Override
		public synchronized void update() {
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at = Dungeon.level != level || Dungeon.hero == null ? null : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( Dungeon.hero );
			if (at != shown){
				shown = at;
				clear();
				if (at != null) make( at );
			}
			super.update();
		}

		private void make( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at ){
			Floor f = floorAt( at.inside() );
			if (f == null) return;
			int dx = (f.overX - f.x) * 16, dy = (f.overY - f.y) * 16;
			for (int y = f.overY; !over && y < f.overY + f.h; y++) for (int x = f.overX; x < f.overX + f.w; x++){
				int cell = x < 0 || y < 0 || x >= W || y >= CITY ? -1 : cellOf( x, y ), up = cell == -1 ? -1 : level.roomAt( cell );
				if (up == -1) continue;
				Image i = groundAt( up % W, up / W );
				if (i == null) continue;
				i.x = x * 16;
				i.y = y * 16;
				add( i );
			}
			if (!over) for (int[] p : PANES){
				int up = cellOf( p[1], p[2] );
				if (floorAt( up ) != f || !level.glassBroken( up ) && !level.glassBroken( level.groundOf( up ) ) || level.roomAt( level.groundOf( up ) ) != up) continue;
				Image i = new Image( broken( p[0] ), p[3], p[4], 16, 16 );
				i.x = p[1] * 16 + dx;
				i.y = p[2] * 16 + dy;
				add( i );
			}
			if (!over) for (Heap h : level.heaps.valueList()) if (h.sprite != null && h.sprite.visible && floorAt( h.pos ) == f && level.roomAt( level.groundOf( h.pos ) ) == h.pos){
				Image i = new Image( h.sprite );
				i.x = h.sprite.x + dx;
				i.y = h.sprite.y + dy;
				add( i );
			}
			if (over) for (String s : D.OVER) if (!room( s )){
				int[] n = Piece.numbers( s );
				int up = cellOf( n[7], n[9] );
				if (floorAt( up ) != f || level.roomAt( level.groundOf( up ) ) != up || level.fogLook( level.groundOf( up ) ) == 0) continue;
				Image i = new Image( over( n[0] ), n[5], n[6], n[3], n[4] );
				i.x = n[1] + dx;
				i.y = n[2] + dy;
				add( i );
			}
		}
	}

	//the wall under the window in front of the legs of whoever stands at it, as seen from the street
	private static class Sills extends Group {
		private static final int FROM = 12, HIGH = 6;

		@Override
		public synchronized void update() {
			super.update();
			clear();
			if (!(Dungeon.level instanceof BayLevel)) return;
			for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
				if (m.sprite == null || !m.sprite.visible) continue;
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( m );
				if (at == null || at.out() != W) continue;
				for (int k = 0; k < 2; k++){
					Image i = groundAt( m.pos % W, m.pos / W + k );
					if (i == null) continue;
					i.frame( i.texture.uvRect( part( i, true ), part( i, false ) + (k == 0 ? FROM : 0), part( i, true ) + 16, part( i, false ) + (k == 0 ? 16 : HIGH - (16 - FROM)) ) );
					i.x = m.pos % W * 16;
					i.y = m.pos / W * 16 + (k == 0 ? FROM : 16);
					add( i );
				}
			}
		}

		private static int part( Image i, boolean across ){
			return Math.round( across ? i.frame().left * i.texture.width : i.frame().top * i.texture.height );
		}
	}

	@Override
	public int groundOf( int cell ) {
		Floor f = floorAt( cell );
		if (f == null) return cell;
		return cellOf( Math.max( 0, Math.min( W - 1, cell % W - f.x + f.overX ) ), Math.max( 0, Math.min( CITY - 1, cell / W - f.y + f.overY ) ) );
	}

	//one end of some stairs (or of the car park's ramp)
	public static class Way {
		public final String house;
		public final int no; //the floor it is on
		public final int foot; //where one steps off
		private final int x, y, w, h;
		private int step = -1; //what one goes up to: its cell nearest to the foot

		Way( String s ){
			String[] a = s.split( " " );
			house = a[0];
			no = Integer.parseInt( a[1] );
			x = Integer.parseInt( a[2] );
			y = Integer.parseInt( a[3] );
			w = Integer.parseInt( a[4] );
			h = Integer.parseInt( a[5] );
			foot = cellOf( Integer.parseInt( a[6] ), Integer.parseInt( a[7] ) );
			int near = 99;
			for (int cy = y; cy < y + h; cy++) for (int cx = x; cx < x + w; cx++){
				int c = cellOf( cx, cy ), d = Math.abs( cx - foot % W ) + Math.abs( cy - foot / W );
				if (d < near && is( c )){
					near = d;
					step = c;
				}
			}
		}

		//(the floor between two escalators is not of them; the ramp is walked on)
		boolean is( int c ){
			return c % W >= x && c % W < x + w && c / W >= y && c / W < y + h && (house.equals( "ramp" ) || kindAt( c ) != '.');
		}
	}

	public static Way[] WAYS;
	private static void makeWays(){
		WAYS = new Way[D.LINKS.length];
		for (int i = 0; i < WAYS.length; i++) WAYS[i] = new Way( D.LINKS[i] );
	}

	private static Way wayAt( int cell ){
		for (Way w : WAYS) if (w.is( cell )) return w;
		return null;
	}

	//the other ends of it, from the lowest floor up
	public static ArrayList<Way> others( Way way ){
		ArrayList<Way> all = new ArrayList<>();
		for (Way w : WAYS) if (w != way && w.house.equals( way.house )) all.add( w );
		java.util.Collections.sort( all, (a, b) -> a.no - b.no );
		return all;
	}

	//how long it takes: a floor in a turn and a half, one alone in three
	public static int turns( Way from, Way to ){
		int a = from.no < 0 ? from.no + 1 : from.no, b = to.no < 0 ? to.no + 1 : to.no;
		return Math.max( 3, Math.round( 1.5f * Math.abs( a - b ) ) );
	}

	private static String floorName( Way w ){
		int top = 0;
		for (Way o : WAYS) if (o.house.equals( w.house )) top = Math.max( top, o.no );
		return w.no < 0 ? Messages.get( BayLevel.class, "below" ) : w.no == top && top > 2 ? Messages.get( BayLevel.class, "top", w.no ) : Messages.get( BayLevel.class, "floor", w.no );
	}

	//what he has come up to (Hero.actUseLift): a locked door, or stairs
	public void use( final Hero hero, int at ){
		if (lockAt( at ) != null){
			unlock( hero, at );
			return;
		}
		if (gimmick( at ) != -1){
			useGimmick( hero, at );
			return;
		}
		final Way way = wayAt( at );
		if (way == null){
			useStairs( hero );
			return;
		}
		final ArrayList<Way> to = others( way );
		if (to.size() == 1){
			climbTo( hero, way, to.get( 0 ) );
			return;
		}
		final String[] names = new String[to.size()];
		for (int i = 0; i < names.length; i++) names[i] = Messages.get( this, "option", floorName( to.get( i ) ), turns( way, to.get( i ) ) );
		Game.runOnRenderThread( () -> GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions( Messages.get( BayLevel.class, "stairs" ), Messages.get( BayLevel.class, "which", floorName( way ) ), names ){
			@Override
			protected void onSelect( int index ) {
				if (index >= 0 && hero.isAlive() && hero.ready) climbTo( hero, way, to.get( index ) );
			}
		} ) );
	}

	//somewhere to stand by this cell, itself first; -1: nowhere
	public int free( int foot ){
		if (passable[foot] && Actor.findChar( foot ) == null) return foot;
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (passable[foot + n] && Actor.findChar( foot + n ) == null) return foot + n;
		return -1;
	}

	public void climbTo( final Hero hero, final Way from, final Way way ){
		final int to = free( way.foot ), turns = turns( from, way );
		if (to == -1){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( this, "taken" ) );
			return;
		}
		hero.busy();
		String step = stepSound( from.foot );
		for (int i = 0; i < 4; i++) Sample.INSTANCE.playDelayed( step, i * 0.26f, 0.5f, 0.5f, 0.94f + 0.05f * (i % 2) ); //his own
		//those after him, and how far they are from here
		com.watabou.utils.PathFinder.buildDistanceMap( from.foot, passable, CHASED );
		for (Mob m : mobs.toArray( new Mob[0] )){
			if (!(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) || !((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) m).follows()) continue;
			int d = com.watabou.utils.PathFinder.distance[m.pos];
			if (d == Integer.MAX_VALUE || deadly( to )) continue;
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.StairChase.class )
					.add( (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) m, turns + d + 2, way.foot );
		}
		hero.sprite.parent.add( new AlphaTweener( hero.sprite, 0, 0.45f ){
			@Override
			protected void onComplete() {
				super.onComplete();
				com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.stopWatch();
				com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.forgetFacing();
				for (Mob m : mobs.toArray( new Mob[0] )) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) m).holdStairs( from.foot );
				takesStairs( hero.pos, to, turns );
				hero.move( to, false );
				hero.sprite.place( to );
				com.watabou.noosa.Camera.main.snapTo( hero.sprite.center() );
				Dungeon.observe();
				GameScene.updateFog();
				hero.sprite.parent.add( new AlphaTweener( hero.sprite, 1, 0.35f ) );
				hero.spendAndNext( turns );
			}
		} );
	}

	private float hiddenFrom = 0, hiddenTo = -1;
	private int cameFrom = -99;
	private float leftIt = -999f;
	private static final float STRAIGHT_BACK = 40;

	public static boolean onStairs(){
		if (!(Dungeon.level instanceof BayLevel)) return false;
		BayLevel l = (BayLevel) Dungeon.level;
		return Actor.now() >= l.hiddenFrom && Actor.now() < l.hiddenTo - 0.001f;
	}

	public static boolean waitsFor( Char ch ){
		if (Dungeon.hero == null || !Dungeon.hero.isAlive() || !onStairs()) return false;
		return floorId( ch.pos ) == floorId( Dungeon.hero.pos ) && com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.inSight( Dungeon.hero.pos, ch.pos, com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.range() )
				&& com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( Dungeon.hero.pos, ch.pos );
	}

	private boolean[] landings = null;

	public synchronized boolean inRoom( int cell ){
		if (floorAt( cell ) == null || !passable[cell] || door( cell )) return false;
		if (landings == null){
			boolean[] l = new boolean[length()];
			java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
			for (Way w : WAYS) if (floorAt( w.foot ) != null && !l[w.foot]){
				l[w.foot] = true;
				next.add( w.foot );
			}
			while (!next.isEmpty()){
				int c = next.poll();
				for (int n : PathFinder.NEIGHBOURS4){
					int t = c + n;
					if (l[t] || !passable[t] || door( t )) continue;
					l[t] = true;
					next.add( t );
				}
			}
			landings = l;
		}
		return !landings[cell];
	}

	private boolean door( int cell ){
		return map[cell] == Terrain.DOOR || map[cell] == Terrain.OPEN_DOOR || map[cell] == Terrain.LOCKED_DOOR;
	}

	//how many of those put on a floor are put in a room of it, if it has any to stand in
	private static final float IN_ROOM = 0.8f;

	private static int floorId( int cell ){
		return cell < CITY * W ? -1 : FLOOR_OF[cell - CITY * W];
	}

	private void takesStairs( int from, int to, int turns ){
		float now = Actor.now();
		boolean back = floorId( to ) == cameFrom && now - leftIt < STRAIGHT_BACK;
		cameFrom = floorId( from );
		leftIt = now + turns;
		hiddenFrom = now;
		hiddenTo = now + turns - (back ? 1 : 0);
	}

	private static final int CHASED = 14; //how near one of them must be (steps to the stairs)

	//a shot of his on one floor of a house, for those on another: a floor between them takes this much of how far it is heard. Two come at most
	private static final int THROUGH_FLOOR = 4, COME = 2;

	public void heardOnFloors( int at, int cells ){
		Hero hero = Dungeon.hero;
		if (hero == null || at != hero.pos) return;
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow window = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( hero );
		int where = window != null ? window.inside() : at, over = groundOf( where );
		Floor f = floorAt( where );
		int coming = 0;
		java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy> all = new java.util.ArrayList<>();
		for (Mob m : mobs.toArray( new Mob[0] )) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy && m.isAlive()){
			if (((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) m).onItsWay()) coming++;
			else if (floorAt( m.pos ) != f) all.add( (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) m );
		}
		java.util.Collections.sort( all, (a, b) -> Float.compare( trueDistance( groundOf( a.pos ), over ), trueDistance( groundOf( b.pos ), over ) ) );
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy m : all){
			Floor his = floorAt( m.pos );
			int apart = Math.abs( (f == null ? 1 : f.no) - (his == null ? 1 : his.no) );
			if (trueDistance( groundOf( m.pos ), over ) + THROUGH_FLOOR * apart > cells) continue;
			//the stairs from his floor to the hero's, the nearest of them
			Way from = null, to = null;
			for (Way w : WAYS){
				if (floorAt( w.foot ) != his || from != null && trueDistance( w.foot, m.pos ) >= trueDistance( from.foot, m.pos )) continue;
				for (Way o : others( w )) if (floorAt( o.foot ) == f && (f != null || house( o.foot ) == house( where ))){
					from = w;
					to = o;
				}
			}
			if (from == null) continue;
			boolean go = coming < COME && !deadly( to.foot );
			m.called( from.foot, to.foot, turns( from, to ), go );
			if (m.onItsWay()) coming++;
		}
	}

	//where one of them was shot as he came off the stairs: nobody follows there for a while
	private static final float DEADLY = 60;
	private int deadlyFloor = -99;
	private float deadlyTill = -1;

	public void diedOnStairs( int cell ){
		deadlyFloor = floorId( cell );
		deadlyTill = Actor.now() + DEADLY;
	}

	public boolean deadly( int cell ){
		return floorId( cell ) == deadlyFloor && Actor.now() < deadlyTill;
	}


	private final java.util.HashSet<Integer> opened = new java.util.HashSet<>();
	private static int[] LOCKS;
	private static com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind[] WANTS;
	private static void makeLocks(){
		LOCKS = new int[D.LOCKS.length];
		WANTS = new com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind[LOCKS.length];
		for (int i = 0; i < LOCKS.length; i++){
			String[] a = D.LOCKS[i].split( " " );
			LOCKS[i] = cellOf( Integer.parseInt( a[1] ), Integer.parseInt( a[2] ) );
			WANTS[i] = com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind.of( a[0] );
		}
	}

	//the key that a door still shut wants, or null
	public com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind lockAt( int cell ){
		if (cell < 0 || map[cell] != Terrain.LOCKED_DOOR) return null;
		for (int i = 0; i < LOCKS.length; i++) if (LOCKS[i] == cell) return WANTS[i];
		return null;
	}

	//the door whose bolt is about to go back; seconds from the start of the sound until it does (art/tools/KeySnd.java, CardSnd.java)
	private int freeing = -1;
	private static final float KEY_BOLT = 1.38f, CARD_BOLT = 0.26f;

	private void unlock( Hero hero, int door ){
		com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind wants = lockAt( door );
		com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey key = null;
		for (com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey k : hero.belongings.getAllItems( com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.class )) if (k.kind() == wants && (key == null || k.left() < key.left())) key = k;
		hero.sprite.turnTo( hero.pos, door );
		if (key == null){
			Sample.INSTANCE.play( Assets.Sounds.DOOR_LOCKED, 0.6f, Random.Float( 0.97f, 1.03f ) ); //his own
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( this, "no_key", new com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey( wants ).name() ) );
			return;
		}
		//(the most worn of them; its last time it breaks, or the card is used up)
		key.left( key.left() - 1 );
		final boolean last = key.left() <= 0;
		if (last) key.detach( hero.belongings.backpack );
		else com.shatteredpixel.shatteredpixeldungeon.items.Item.updateQuickslot();
		opened.add( door );
		Sample.INSTANCE.play( wants.card() ? Assets.Sounds.DOOR_CARD : Assets.Sounds.DOOR_UNLOCK, 0.7f, 1f ); //his own
		set( door, Terrain.DOOR, this );
		GameScene.updateMap( door );
		final String told = Messages.get( this, "unlocked", key.name() );
		freeing = door;
		hero.sprite.parent.add( new com.watabou.noosa.tweeners.Delayer( wants.card() ? CARD_BOLT : KEY_BOLT ) {
			@Override
			protected void onComplete() {
				super.onComplete();
				freeing = -1;
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p( told );
				if (last) com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( BayLevel.class, wants.card() ? "card_spent" : "key_broke" ) );
			}
		} );
		hero.sprite.operate( door );
		Dungeon.observe();
		hero.spendAndNext( 2f );
	}

	//the padlock on it, seen while the door is
	private class Padlock extends Image {
		private final int cell;

		Padlock( int cell ){
			super( picture() + "lock.png" );
			this.cell = cell;
			//(a side door is seen from its edge; before a front one a head comes up to its lower part)
			x = cell % W * 16 + 4;
			y = cell / W * 16 + (side( cell ) ? -1 : 4);
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			visible = (map[cell] == Terrain.LOCKED_DOOR || cell == freeing) && !apart( cell ) && (heroFOV[cell] || visited[cell]);
		}
	}

	private boolean side( int cell ){
		return kindAt( cell - W ) == '=' && kindAt( cell + W ) == '=' && kindAt( cell - 1 ) != '=';
	}

	//--- what can be searched

	private static class Box {
		final int part;
		final LootChest.Kind kind;
		final String place;
		final int cell; //where it is opened, and its heap is
		final int x, y, w, h; //its cells
		final int[] mark = new int[6];

		Box( String s ){
			String[] a = s.split( " " );
			part = Integer.parseInt( a[0] );
			kind = LootChest.Kind.valueOf( a[1] );
			place = a[2];
			int[] n = new int[a.length];
			for (int i = 3; i < a.length; i++) n[i] = Integer.parseInt( a[i] );
			cell = cellOf( n[3], n[4] );
			x = n[5];
			y = n[6];
			w = n[7];
			h = n[8];
			System.arraycopy( n, 9, mark, 0, 6 );
		}

		boolean at( int c ){
			return c % W >= x && c % W < x + w && c / W >= y && c / W < y + h;
		}

		//does its picture cover the larger part of that cell?
		boolean shows( int c ){
			int cx = c % W * 16, cy = c / W * 16;
			int over = Math.min( cx + 16, mark[0] + mark[2] ) - Math.max( cx, mark[0] ), down = Math.min( cy + 16, mark[1] + mark[3] ) - Math.max( cy, mark[1] );
			return over >= 8 && down >= 8;
		}
	}

	private static Box[] BOXES;
	private static void makeBoxes(){
		BOXES = new Box[D.BOXES.length];
		for (int i = 0; i < BOXES.length; i++) BOXES[i] = new Box( D.BOXES[i] );
	}

	private static final java.util.HashSet<String> BY_LOOK = new java.util.HashSet<>( Arrays.asList( "cloth_rack", "fitting_room", "lockers", "shelf", "cartons", "pallet",
			"fish_boxes", "tool_shelf", "workbench", "copier", "server_rack", "tv_shelf", "med_cart", "pill_shelf", "grain", "evidence", "bank_counter",
			"tall_rack", "battery_rack", "boxed_goods", "cold_box", "open_container", "safe_boxes", "stove", "car_lift", "boxes" ) );

	@Override
	public String boxKey( int cell, LootChest.Kind kind ){
		String key = thingAt( cell );
		return BY_LOOK.contains( key ) ? key : null;
	}

	public int openedAt( int cell ){
		for (Box b : BOXES) if (b.at( cell ) && heaps.get( b.cell ) != null) return CellSelector.byKey && !besideBox( Dungeon.hero.pos, b.cell ) ? cell : b.cell;
		//(what of its picture stands over the cells behind it)
		if (!CellSelector.byKey && cell >= 0 && cell < length() && solid[cell] && lockAt( cell ) == null)
			for (Box b : BOXES) if (b.shows( cell ) && heaps.get( b.cell ) != null) return b.cell;
		return cell;
	}

	@Override
	public boolean besideBox( int from, int box ){
		if (super.besideBox( from, box )) return true;
		for (Box b : BOXES) if (b.cell == box){
			int fx = from % W, fy = from / W;
			return fx >= b.x - 1 && fx <= b.x + b.w && fy >= b.y - 1 && fy <= b.y + b.h && floorAt( from ) == floorAt( box );
		}
		return false;
	}

	private static final int SEALED = 4;
	protected boolean fullerLocked(){ return false; }
	private java.util.HashSet<Integer> behindLocks = null;
	private boolean behindLock( int cell ){
		if (behindLocks == null){
			behindLocks = new java.util.HashSet<>();
			for (int i = 0; i < LOCKS.length; i++) behindLocks.addAll( boxesBehind( i ) );
		}
		return behindLocks.contains( cell );
	}

	@Override
	protected void createItems() {
		//(tools: the toolboxes of the hardware store)
		ArrayList<Heap> tools = new ArrayList<>(), cars = new ArrayList<>();
		//(of the containers with a seal on them only a few have anything in them, other ones every time)
		ArrayList<Integer> sealed = new ArrayList<>();
		for (Box b : BOXES) if (b.kind == LootChest.Kind.SEALED) sealed.add( b.cell );
		Random.shuffle( sealed );
		while (sealed.size() > SEALED) sealed.remove( 0 );
		for (Box b : BOXES){
			if (b.kind == LootChest.Kind.SEALED && !sealed.contains( b.cell )) continue;
			com.shatteredpixel.shatteredpixeldungeon.items.Item[] in = CityLoot.fill( b.kind, b.place );
			//(behind a lock there is seldom nothing)
			if (in.length == 0 && fullerLocked() && Random.Int( 2 ) == 0 && behindLock( b.cell )) in = CityLoot.fill( b.kind, b.place );
			Heap h = LootChest.place( this, b.cell, b.kind, in );
			if (b.kind == LootChest.Kind.TRUNK) cars.add( h );
			if (b.kind == LootChest.Kind.TOOLBOX && b.place.equals( "HARDWARE" )) tools.add( h );
		}
		for (int i = 0; i < LOCKS.length; i++) hideBehind( i );
		CityLoot.ensure( tools, CityMaterial.Kind.TOOL_SET );
		CityLoot.ensure( cars, CityMaterial.Kind.DIESEL_CAN );
		for (String s : D.SPOTS){
			String[] a = s.split( " " );
			if (Random.Int( 100 ) >= CityLoot.LYING) continue;
			drop( CityLoot.lying( CityLoot.Place.valueOf( a[0] ) ), cellOf( Integer.parseInt( a[1] ), Integer.parseInt( a[2] ) ) );
		}
		for (String s : D.PRIZES){
			String[] a = s.split( " " );
			if (Random.Int( 100 ) >= Integer.parseInt( a[3] )) continue;
			drop( CityLoot.prize( CityLoot.Spot.valueOf( a[0] ) ), cellOf( Integer.parseInt( a[1] ), Integer.parseInt( a[2] ) ) );
		}
		com.shatteredpixel.shatteredpixeldungeon.Quests.hideIn( this );
	}

	//(Quests) the boxes behind the door this key opens
	public ArrayList<Heap> boxesOf( com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind key ){
		ArrayList<Heap> in = new ArrayList<>();
		for (int i = 0; i < LOCKS.length; i++) if (WANTS[i] == key) for (int c : boxesBehind( i )) if (heaps.get( c ) != null && heaps.get( c ).chestKind != null) in.add( heaps.get( c ) );
		return in;
	}

	//all the ways out there are, open now or not
	public int[] allWays(){
		int[] a = outs(), b = otherWays(), all = Arrays.copyOf( a, a.length + b.length );
		System.arraycopy( b, 0, all, a.length, b.length );
		return all;
	}

	//what only this locked room has, into one of its boxes (CityLoot.behind)
	private void hideBehind( int lock ){
		ArrayList<Heap> in = new ArrayList<>();
		for (int c : boxesBehind( lock )) if (heaps.get( c ) != null) in.add( heaps.get( c ) );
		for (com.shatteredpixel.shatteredpixeldungeon.items.Item i : CityLoot.behind( WANTS[lock] )) putIn( in, i );
	}

	//into one of these boxes, whatever has to go for it
	public void putIn( ArrayList<Heap> in, com.shatteredpixel.shatteredpixeldungeon.items.Item i ){
		{
			Random.shuffle( in );
			boolean put = false;
			for (Heap h : in){
				if (put = new LootChest( h ).findSpotInside( i, true )){
					LootChest.hide( i );
					h.items.add( i );
					break;
				}
			}
			//no room in any of them: it takes the place of what is in one
			for (Heap h : in){
				if (put) break;
				LinkedList<com.shatteredpixel.shatteredpixeldungeon.items.Item> before = new LinkedList<>( h.items );
				while (!h.items.isEmpty() && !put){
					h.items.removeLast();
					put = new LootChest( h ).findSpotInside( i, true );
				}
				if (put){
					LootChest.hide( i );
					h.items.add( i );
				} else {
					h.items = before;
				}
			}
		}
	}

	//the boxes behind a locked door (the cells they are opened at): those on the side no stairs lead to; the bank's are down in its vault
	private boolean walkable( int cell ){
		return (Terrain.flags[map[cell]] & Terrain.PASSABLE) != 0;
	}

	public ArrayList<Integer> boxesBehind( int lock ){
		ArrayList<Integer> found = new ArrayList<>();
		if (WANTS[lock] == com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind.BANK){
			for (Box b : BOXES) if (floorAt( b.cell ) != null && floorAt( b.cell ).house.equals( "bank" )) found.add( b.cell );
			return found;
		}
		java.util.HashSet<Integer> room = null;
		for (int n : PathFinder.NEIGHBOURS4){
			if (!walkable( LOCKS[lock] + n )) continue;
			java.util.HashSet<Integer> side = new java.util.HashSet<>();
			java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
			side.add( LOCKS[lock] + n );
			next.add( LOCKS[lock] + n );
			while (!next.isEmpty()){
				int c = next.poll();
				for (int m : PathFinder.NEIGHBOURS8) if (c + m != LOCKS[lock] && walkable( c + m ) && side.add( c + m )) next.add( c + m );
			}
			boolean stairs = false;
			for (Way w : WAYS) stairs |= side.contains( w.foot );
			if (!stairs) room = side;
		}
		if (room == null) return found;
		for (Box b : BOXES) for (int n : PathFinder.NEIGHBOURS8) if (room.contains( b.cell + n )){
			found.add( b.cell );
			break;
		}
		return found;
	}

	private static final int MARK_NEAR = 6;
	private static final float MARK_FADE = 0.25f;

	private class Mark extends Image {
		private final Box box;

		Mark( Box box ){
			super( marks( box.part ), box.mark[4], box.mark[5], box.mark[2], box.mark[3] );
			this.box = box;
			x = box.mark[0];
			y = box.mark[1];
			am = wanted() ? 1 : 0;
			visible = am > 0;
		}

		private boolean wanted(){
			if (Dungeon.level != BayLevel.this || Dungeon.hero == null) return false;
			//the tower stands before them, unless he is in it
			if (up( box.cell ) ? !up( Dungeon.hero.pos ) : inLighthouse( box.cell ) && !inLighthouse( Dungeon.hero.pos )) return false;
			Heap heap = heaps.get( box.cell );
			if (heap == null || heap.chestKind == null || heap.chestOpened && !new LootChest( heap ).hasHidden()) return false;
			for (int cy = box.y; cy < box.y + box.h; cy++) for (int cx = box.x; cx < box.x + box.w; cx++){
				int c = cellOf( cx, cy );
				if (heroFOV[c] && distance( Dungeon.hero.pos, c ) <= MARK_NEAR) return true;
			}
			return false;
		}

		@Override
		public void update() {
			super.update();
			float step = Game.elapsed / MARK_FADE;
			am = wanted() ? Math.min( 1, am + step ) : Math.max( 0, am - step );
			visible = am > 0;
		}
	}

	//--- what is drawn

	//what rises above a thing's own cells: bright while any of its cells is in sight, dim once seen, not at all before. A roof he stands under lets him be seen
	private static class Piece extends Image {
		private final BayLevel level;
		private final int c0, c1, r0, r1;
		private final int kind;
		//a roof one can stand under; the lighthouse's tower and its cap; its top room, and what stands in that and may hide him
		private static final int ROOF = 1, TOWER = 2, CAP = 3, ROOM = 4, IN_ROOM = 5;

		Piece( BayLevel level, String s ){
			this( level, numbers( s ) );
		}

		//(which part, then the rest)
		private Piece( BayLevel level, int[] all ){
			super( over( all[0] ) );
			int[] n = Arrays.copyOfRange( all, 1, all.length );
			frame( texture.uvRect( n[4], n[5], n[4] + n[2], n[5] + n[3] ) );
			this.level = level;
			x = n[0];
			y = n[1];
			c0 = n[6];
			c1 = n[7];
			r0 = n[8];
			r1 = n[9];
			kind = n[10];
			am = seenThrough();
		}

		private static int[] numbers( String s ){
			String[] a = s.split( " " );
			int[] n = new int[a.length];
			for (int i = 0; i < n.length; i++) n[i] = Integer.parseInt( a[i] );
			return n;
		}

		private static final float UNDER = 0.2f, BEHIND = 0.5f, INSIDE = 0.12f;

		private float seenThrough(){
			if (Dungeon.hero == null) return 1;
			int hx = Dungeon.hero.pos % W * 16 + 8, hy = Dungeon.hero.pos / W * 16 + 8;
			boolean top = up( Dungeon.hero.pos );
			if (kind == ROOM || kind == IN_ROOM && !top) return top ? 1 : 0;
			if (kind == CAP && top) return 0;
			if ((kind == TOWER || kind == CAP) && inLighthouse( Dungeon.hero.pos )) return INSIDE;
			if (kind == ROOF) return hx > x && hx < x + width && hy > y && hy < y + height + 16 ? UNDER : 1;
			//hidden: a third of him or more is behind it (he is 12 x 15)
			float w = Math.min( hx + 6, x + width ) - Math.max( hx - 6, x ), h = Math.min( hy + 7, y + height ) - Math.max( hy - 8, y );
			return w > 0 && h > 0 && w * h > 60 ? BEHIND : 1;
		}

		@Override
		public void update() {
			super.update();
			if (Dungeon.level != level) return;
			if (level.apart( cellOf( c0, r0 ) )){
				visible = false;
				return;
			}
			int state = 0;
			for (int r = r0; r <= r1 && state < 2; r++) for (int c = c0; c <= c1 && state < 2; c++){
				int cell = cellOf( c, r );
				if (level.heroFOV[cell]) state = 2;
				else if (level.visited[cell]) state = 1;
			}
			visible = state > 0;
			if (visible) brightness( state == 2 ? 1f : 0.4f );
			float to = seenThrough(), step = Game.elapsed * 4;
			am = am > to ? Math.max( to, am - step ) : Math.min( to, am + step );
			if (am <= 0) visible = false;
		}
	}

	//the panes: part, column, row, the place of the broken one in its picture
	private static int[][] PANES;
	private static void makePanes(){
		PANES = new int[D.GLASS.length][];
		for (int i = 0; i < PANES.length; i++) PANES[i] = Piece.numbers( D.GLASS[i] );
	}

	//a door while someone stands in it: the leaf is folded away (the picture reaches over the wall above it, as a side door's leaf does)
	private static class OpenDoor extends Image {
		private final BayLevel level;
		private final int cell;

		OpenDoor( BayLevel level, int[] n ){
			super( doors( n[0] ), n[3], n[4], 16, 32 );
			this.level = level;
			cell = cellOf( n[1], n[2] );
			x = n[1] * 16;
			y = n[2] * 16 - 16;
			visible = open();
		}

		private boolean open(){
			return kindAt( cell ) == GLASS_DOOR ? Actor.findChar( cell ) != null : level.map[cell] == Terrain.OPEN_DOOR;
		}

		@Override
		public void update() {
			super.update();
			visible = open();
		}
	}

	//the pictures of the ground; those of the other floors once he is on one
	private Group sheets;
	private boolean spread = false;

	private void spreadSheets(){
		if (spread || sheets == null || Dungeon.hero == null || floorAt( Dungeon.hero.pos ) == null) return;
		spread = true;
		for (String s : D.GROUNDS) if (upstairs( s )) spread( s );
	}

	private void spread( String s ){
		Image sheet = new Image( ground( s ) );
		String[] a = s.split( "_" );
		sheet.x = Integer.parseInt( a[0] ) * D.SHEET;
		sheet.y = Integer.parseInt( a[1] ) * D.SHEET;
		sheets.add( sheet );
	}

	private static boolean room( String over ){
		return over.endsWith( " " + Piece.ROOM );
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		sheets = new Group(){
			@Override
			public synchronized void update() {
				spreadSheets();
				super.update();
			}
		};
		g.add( sheets );
		if (Dungeon.level == this) g.add( new BayRaid( this ) );
		spread = false;
		for (String s : D.GROUNDS) if (!upstairs( s )) spread( s );
		spreadSheets();
		com.watabou.noosa.NearGroup near = new com.watabou.noosa.NearGroup();
		g.add( near );
		addExits( near );
		BayWater.addTo( near );
		for (int[] p : PANES) near.add( new com.shatteredpixel.shatteredpixeldungeon.effects.GlassChips.Pane( broken( p[0] ), p[3], p[4], 16, 16, p[1] * 16, p[2] * 16, cellOf( p[1], p[2] ) ) );
		for (String s : D.DOORS) near.add( new OpenDoor( this, Piece.numbers( s ) ) );
		for (String s : D.OVER) if (room( s )) near.add( new Piece( this, s ) );
		for (int l : LOCKS) near.add( new Padlock( l ) );
		g.add( new WindowRoom( this, false ) );
		g.add( new com.shatteredpixel.shatteredpixeldungeon.scenes.TacticsOverlay() );
		return g;
	}

	@Override
	public Image brokenPicture( int cell ) {
		for (int[] p : PANES) if (cellOf( p[1], p[2] ) == cell) return new Image( broken( p[0] ), p[3], p[4], 16, 16 );
		return null;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		com.watabou.noosa.NearGroup near = new com.watabou.noosa.NearGroup();
		for (String s : D.OVER) if (!room( s )){
			Piece piece = new Piece( this, s );
			near.add( piece );
			if (kindAt( cellOf( piece.c0, piece.r0 ) ) == 'o' && thingAt( cellOf( piece.c0, piece.r0 ) ).equals( "fountain" )) BayWater.addTo( near, piece, piece.c0, piece.c1, piece.r0 - 1 );
		}
		for (Box b : BOXES) near.add( new Mark( b ) );
		GameScene.highThing( near );
		g.add( new Sills() );
		g.add( new com.shatteredpixel.shatteredpixeldungeon.effects.QuestMark( this ) );
		g.add( new WindowRoom( this, true ) );
		return g;
	}

	@Override
	protected void createMobs() {
		sky = com.shatteredpixel.shatteredpixeldungeon.Raid.sky();
		settle( arrive );
		garrison();
		others();
		com.shatteredpixel.shatteredpixeldungeon.Quests.populate( this );
		if (sky == com.shatteredpixel.shatteredpixeldungeon.actors.Sky.NIGHT) for (Mob m : mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) m).forTheDark();
	}

	//---- the houses, as those who loot or guard them know them (Raider, GovSoldier)

	private int[] part = null; //of each cell: the house (or street corner) it is of
	private int[] boxHouse = null;
	private final java.util.HashSet<Integer> searched = new java.util.HashSet<>(); //boxes a raider has been at

	//the rooms one walks through without going out under the sky or through a lock are one house (a floor of a high one is one of its own); 0: under the sky
	private synchronized void houses(){
		if (boxHouse != null) return;
		int[] p = new int[length()];
		int n = 0;
		java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
		for (int c = 0; c < p.length; c++){
			if (p[c] != 0 || !passable[c] || !roofed( c )) continue;
			p[c] = ++n;
			next.add( c );
			while (!next.isEmpty()){
				int at = next.poll();
				for (int d : PathFinder.NEIGHBOURS4){
					int to = at + d;
					if (to >= 0 && to < p.length && p[to] == 0 && passable[to] && roofed( to )){
						p[to] = n;
						next.add( to );
					}
				}
			}
		}
		for (int[] y : yards()){
			n++;
			for (int cy = y[1]; cy < y[1] + y[3]; cy++) for (int cx = y[0]; cx < y[0] + y[2]; cx++) if (passable[cellOf( cx, cy )] && !roofed( cellOf( cx, cy ) )) p[cellOf( cx, cy )] = n;
		}
		int[] of = new int[BOXES.length];
		for (int i = 0; i < of.length; i++){
			for (int d : PathFinder.NEIGHBOURS8) if (of[i] == 0 && p[BOXES[i].cell + d] != 0) of[i] = p[BOXES[i].cell + d];
			//(in the street: what stands about one corner)
			if (of[i] == 0) of[i] = -1 - BOXES[i].cell % W / 16 - BOXES[i].cell / W / 16 * 64;
		}
		part = p;
		boxHouse = of;
	}

	//places under the sky that are held like a house: left, top, width, height
	protected int[][] yards(){ return new int[0][]; }

	public int house( int cell ){
		houses();
		return part[cell];
	}

	public int boxes(){
		return BOXES.length;
	}

	public int boxCell( int i ){
		return BOXES[i].cell;
	}

	public int boxHouse( int i ){
		houses();
		return boxHouse[i];
	}

	//worth going to for a raider: nobody has been at it, as far as he can tell
	public boolean untouched( int i ){
		Heap h = heaps.get( BOXES[i].cell );
		return h != null && h.chestKind != null && h.chestKind != LootChest.Kind.SEALED && !h.chestOpened && !searched.contains( BOXES[i].cell );
	}

	public void searched( int i ){
		searched.add( BOXES[i].cell );
	}

	private int[] outs = null;
	public int[] outs(){
		if (outs == null){
			ArrayList<Integer> all = new ArrayList<>();
			for (int y : new int[]{ 39, 123 }) for (int x = 1; x < 4; x++) if (passable[cellOf( x, y )]){
				all.add( cellOf( x, y ) );
				break;
			}
			int x0 = W, x1 = -1, low = -1;
			for (int c = 0; c < CITY * W; c++) if ("subway".equals( thingAt( c ) )){
				x0 = Math.min( x0, c % W );
				x1 = Math.max( x1, c % W );
				low = c / W;
			}
			for (int y = low + 1; low != -1 && y < low + 4; y++) if (passable[cellOf( (x0 + x1) / 2, y )]){
				all.add( cellOf( (x0 + x1) / 2, y ) );
				break;
			}
			all.add( HOLE );
			all.add( TUNNEL );
			outs = new int[all.size()];
			for (int i = 0; i < outs.length; i++) outs[i] = all.get( i );
		}
		//the storm drain is last of them: full of water while it rains
		return wet() ? Arrays.copyOf( outs, outs.length - 1 ) : outs;
	}

	private static final String[] GUARDED = { "hospital", "it", "police", "gym" };
	private static final int[] GUARDS = { 4, 3, 3, 3 };
	private static final int[] ON_GROUND = { 3, 2, 3, 2 }, ABOVE = { 2, 2, 1, 1 };
	//(how many of each: on the ground, on other floors; twice as many here once the story has opened the second map)
	protected String[] guardedPlaces(){ return GUARDED; }
	protected int[] onGround(){ return later( ON_GROUND ); }
	protected int[] onFloors(){ return later( ABOVE ); }
	//the locked room of a guarded place whose key its soldiers may have
	protected com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind keyOf( String place ){ return com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityKey.Kind.of( place ); }
	private static int[] later( int[] n ){
		int[] all = n.clone();
		if (com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen) for (int i = 0; i < all.length; i++) all[i] *= 2;
		return all;
	}

	protected int guardedHouse( String name ){
		for (Way w : WAYS) if (w.house.equals( name ) && floorAt( w.foot ) == null){
			houses();
			if (part[w.foot] != 0) return part[w.foot];
			for (int d : PathFinder.NEIGHBOURS8) if (part[w.foot + d] != 0) return part[w.foot + d];
		}
		return 0;
	}

	public boolean guarded( int house ){
		if (house <= 0) return false;
		if (guardedHouses == null){
			String[] places = guardedPlaces();
			int[] g = new int[places.length];
			for (int i = 0; i < g.length; i++) g[i] = guardedHouse( places[i] );
			guardedHouses = g;
		}
		for (int g : guardedHouses) if (g == house) return true;
		return false;
	}

	private int[] held = null; //the cells of those houses

	public boolean[] clearOfGuards( int from ){
		if (guarded( house( from ) )) return passable;
		if (held == null){
			ArrayList<Integer> all = new ArrayList<>();
			for (int c = 0; c < CITY * W; c++) if (part[c] > 0 && guarded( part[c] )) all.add( c );
			int[] h = new int[all.size()];
			for (int i = 0; i < h.length; i++) h[i] = all.get( i );
			held = h;
		}
		boolean[] p = passable.clone();
		for (int c : held) p[c] = false;
		return p;
	}

	private int[] guardedHouses = null;
	//what the soldiers of the later maps have; here too once the port is open
	protected boolean betterArmed(){ return com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen; }
	private static final int INFECTED_LEAST = 2, INFECTED_MOST = 3;
	protected void others(){
		if (!com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen) return;
		int no = 0;
		for (String s : D.SPOTS) if (s.startsWith( "AETHER " )){
			String[] f = s.split( " " );
			no += infected( cellOf( Integer.parseInt( f[1] ), Integer.parseInt( f[2] ) ), Random.IntRange( INFECTED_LEAST, INFECTED_MOST ), no );
		}
	}

	//some of them about that cell, in the same place as it (its room, or the street), not near where he comes in. How many found a place
	protected int infected( int a, int many, int no ){
		int there = 0;
		PathFinder.buildDistanceMap( a, passable, 9 );
		int[] far = PathFinder.distance.clone();
		for (int n = 0; n < many; n++) for (int tries = 0; tries < 200; tries++){
			int c = a + Random.IntRange( -4, 4 ) + width() * Random.IntRange( -4, 4 );
			if (c < 0 || c >= length() || !passable[c] || avoid[c] || findMob( c ) != null || heaps.get( c ) != null || distance( c, arrive ) < 20 || house( c ) != house( a ) || far[c] > 8) continue;
			mobs.add( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant.at( c, (no + there++) % 3 ) );
			break;
		}
		return there;
	}

	private void garrison(){
		int no = 0;
		String[] places = guardedPlaces();
		for (int i = 0; i < places.length; i++){
			int house = guardedHouse( places[i] );
			if (house == 0) continue;
			//(whoever wandered in there goes)
			for (Mob m : mobs.toArray( new Mob[0] )) if (!(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier) && m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && part[m.pos] == house) mobs.remove( m );
			int[] posts = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.posts( this, house );
			int many = onGround()[i];
			for (int k = 0; k < many; k++){
				int at = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.free( this, house, posts, k );
				if (at != -1) mobs.add( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.create( ++no, house, at, keyOf( places[i] ), at % W / (float) W, betterArmed() ) );
			}
			ArrayList<Floor> floors = new ArrayList<>();
			for (Floor f : FLOORS) if (f.house.equals( places[i] )) floors.add( f );
			com.watabou.utils.Random.shuffle( floors );
			for (int k = 0; k < onFloors()[i] && !floors.isEmpty(); k++){
				Floor f = floors.get( k % floors.size() );
				//(any raider there goes)
				for (Mob m : mobs.toArray( new Mob[0] )) if (floorAt( m.pos ) == f && m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier)) mobs.remove( m );
				int[] up = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.posts( this, f );
				int at = -1;
				//(in a room, mostly, not with his gun on the stairs from the first)
				boolean room = com.watabou.utils.Random.Float() < IN_ROOM;
				for (Way w : WAYS) if (room && at == -1 && floorAt( w.foot ) == f){
					boolean[] reach = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.reach( this, w.foot );
					for (int tries = 0; tries < 600 && at == -1; tries++){
						int c = cellOf( f.x + com.watabou.utils.Random.Int( f.w ), f.y + com.watabou.utils.Random.Int( f.h ) );
						if (inRoom( c ) && com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.standable( this, reach, c ) && findMob( c ) == null) at = c;
					}
				}
				for (int j = 0; j < up.length && at == -1; j += 2) if (findMob( up[j] ) == null) at = up[j];
				//(while the map is still being made nobody sees anything: anywhere there, he goes to his post by himself)
				if (at == -1) for (Way w : WAYS) if (at == -1 && floorAt( w.foot ) == f){
					boolean[] reach = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.reach( this, w.foot );
					for (int tries = 0; tries < 400 && at == -1; tries++){
						int c = cellOf( f.x + com.watabou.utils.Random.Int( f.w ), f.y + com.watabou.utils.Random.Int( f.h ) );
						if (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.standable( this, reach, c ) && distance( c, w.foot ) >= 4 && findMob( c ) == null) at = c;
					}
				}
				if (at != -1) mobs.add( com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier.create( ++no, house, at, keyOf( places[i] ), groundOf( at ) % W / (float) W, betterArmed() ) );
			}
		}
	}

	private static final int PEOPLE = 23, UPSTAIRS = 8, FROM_HERO = 30, APART = 16;
	protected int people(){ return PEOPLE; }
	protected int peopleOnFloors(){ return UPSTAIRS; }

	public static final int LIMIT = 40 * 60, LAST = 60;
	public int limit(){ return LIMIT; }
	public static final int TURNS = 2500;
	private float seconds = 0;

	void pass( float s ){ seconds += s; }

	public int played(){ return (int) seconds; }

	//seconds left
	public int left(){
		return Math.max( 0, (int) Math.ceil( limit() - seconds ) );
	}

	//seconds left of the last minute, once the time is over; 0: too late
	public int last(){
		return Math.max( 0, (int) Math.ceil( limit() + LAST - seconds ) );
	}

	//how far the raid is, in the turns it was once planned in
	public int clock(){
		return (int)(Math.min( 1, seconds / limit() ) * TURNS);
	}
	private static final int SOON = 1600, LEAVE_FIRST = 7, LEAVE_LATER = 12;
	private float began = -1;
	private int gone = 0;

	private static float now(){
		return com.shatteredpixel.shatteredpixeldungeon.Statistics.duration + Actor.now();
	}

	public int turn(){
		if (began == -1){
			began = now();
			slain = com.shatteredpixel.shatteredpixeldungeon.Statistics.enemiesSlain;
			worth = BayRaid.worth();
		}
		return (int)(now() - began);
	}

	//---- what is told of the raid as it ends (BayRaid): whom he shot down, and how much more what he has on him is worth than as he came
	private int theirs = 0, slain = 0, worth = -1;

	int kills(){
		return Math.max( 0, com.shatteredpixel.shatteredpixeldungeon.Statistics.enemiesSlain - slain - theirs );
	}

	int found(){
		return Math.max( 0, BayRaid.worth() - Math.max( 0, worth ) );
	}

	//shot down by another of them, not by him
	public void notHis(){
		theirs++;
	}

	//the ways out he may use: not those near where he came in, as for those who wait at them (campers)
	public int[] hisOuts(){
		ArrayList<Integer> his = new ArrayList<>();
		for (int o : outs()) if (distance( o, arrive ) >= campAway()) his.add( o );
		int[] all = new int[his.size()];
		for (int i = 0; i < all.length; i++) all[i] = his.get( i );
		return all;
	}

	public void gone(){
		gone++;
	}

	public void fell(){
		gone++;
	}

	public boolean mayLeave(){
		int out = gone;
		for (Mob m : mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) m).leaving()) out++;
		return out < mayBeOut( clock() < SOON );
	}

	protected int mayBeOut( boolean soon ){ return soon ? LEAVE_FIRST : LEAVE_LATER; }

	private void settle( int from ){
		ArrayList<Integer> looks = new ArrayList<>();
		for (int i = 1; i <= com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.LOOKS; i++) looks.add( i );
		int there = 0;
		for (Mob m : mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier)){
			there++;
			looks.remove( (Integer) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) m).look );
		}
		com.watabou.utils.Random.shuffle( looks );
		boolean[] reach = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.reach( this, arrive );
		int apart = APART;
		for (int tries = 0; there < people() && !looks.isEmpty() && tries < 4000; tries++){
			if (tries % 1000 == 999) apart -= 4;
			int c = com.watabou.utils.Random.Int( length() );
			if (!com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.standable( this, reach, c ) || distance( c, from ) < (com.shatteredpixel.shatteredpixeldungeon.Quests.gentle() && tries < 3000 ? FROM_HERO + 15 : FROM_HERO) || guarded( house( c ) )) continue;
			//(three in ten indoors)
			if (there % 10 < 3 && tries < 3000 && !roofed( c )) continue;
			boolean near = false;
			for (Mob m : mobs) if (distance( m.pos, c ) < apart) near = true;
			if (near) continue;
			Mob r = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.create( looks.remove( 0 ), com.shatteredpixel.shatteredpixeldungeon.Quests.gentle() ? 0f : c % width() / (float) width() );
			r.pos = c;
			mobs.add( r );
			there++;
		}
		upstairs();
		if (!com.shatteredpixel.shatteredpixeldungeon.Quests.gentle()) campers( from );
	}

	private static final int HOLE = cellOf( 268, 10 ), TUNNEL = cellOf( 347, 117 ), SHUTTER = cellOf( 171, 201 ), GENERATOR = cellOf( 179, 202 ), RAMP = cellOf( 214, 73 );
	//bundles; less once it can be called from the hideout (Hideout, the radio's second level)
	public static int taxiPrice(){ return com.shatteredpixel.shatteredpixeldungeon.Hideout.callsTaxi() ? 12 : 20; }
	private static final int LIFTS = 6, LOUD = 40, LOUD_ABOVE = 25; //turns until it is up; cells it is heard in down there, and round the ramp
	private int lifted = -1; //the turn the generator was started

	//what lies before the driver
	com.shatteredpixel.shatteredpixeldungeon.items.TaxiFare fare = null;

	public boolean taxi( int out ){ return out == TAXI; }
	public boolean wet(){ return sky() == com.shatteredpixel.shatteredpixeldungeon.actors.Sky.RAIN; }
	//he stands at it: by the taxi on any side of it
	public boolean atWay( int pos, int out ){ return distance( pos, out ) <= 1 || taxi( out ) && distance( pos, out + 1 ) <= 1; }
	//(it is there but cannot be used yet)
	public boolean shut( int out ){ return out == SHUTTER && shutterUp() < 1; }
	//what he has to have on him to go that way, or null (BayRaid.ask)
	public com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind pass( int out ){ return null; }
	protected int[] otherWays(){ return new int[]{ TAXI, SHUTTER }; }

	//all the ways out he may use this time, those that want something of him too
	public int[] hisWays(){
		ArrayList<Integer> his = new ArrayList<>();
		for (int o : hisOuts()) his.add( o );
		for (int o : otherWays()) if (distance( groundOf( o ), arrive ) >= campAway()) his.add( o );
		int[] all = new int[his.size()];
		for (int i = 0; i < all.length; i++) all[i] = his.get( i );
		return all;
	}

	public String wayName( int out ){
		return out == HOLE ? "out_hole" : out == TAXI ? "out_taxi" : out == TUNNEL ? "out_tunnel" : out == SHUTTER ? "out_shutter" : out / W < 60 ? out % W > 60 ? "out_2" : "out_0" : "out_1";
	}

	//how far up the shutter is, 0 to 1
	public float shutterUp(){
		return lifted < 0 ? 0 : Math.max( 0, Math.min( 1, (turn() - lifted) / (float) LIFTS ) );
	}

	//what a tap there is on: the hole, the taxi, the storm drain, the shutter, the generator; -1: none of them
	protected int gimmick( int cell ){
		int x = cell % W, y = cell / W;
		if (x == 268 && (y == 8 || y == 9)) return cellOf( 268, 9 );
		if (cell == TAXI || cell == TAXI + 1) return cell;
		if (x >= 346 && x <= 348 && (y == 115 || y == 116)) return cellOf( x, 116 );
		if (x >= 170 && x <= 172 && y == 200) return cellOf( x, 200 );
		if (cell == GENERATOR || cell == GENERATOR + 1 || cell == GENERATOR - W || cell == GENERATOR - W + 1) return GENERATOR;
		return -1;
	}

	//its key among the texts of BayInfo, or null
	public String gimmickName( int cell ){
		int g = gimmick( cell );
		return g == -1 || g == GENERATOR || g / W == 116 ? null : g / W == 200 ? "shutter" : g % W == 268 ? "fence_hole" : "taxi";
	}

	protected void useGimmick( Hero hero, int at ){
		if (at == GENERATOR) start( hero );
		else if (at / W == 116 && wet()) com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( this, "flooded" ) );
		else BayRaid.askAgain();
	}

	private void start( Hero hero ){
		hero.sprite.turnTo( hero.pos, GENERATOR );
		if (lifted >= 0){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i( Messages.get( this, "runs" ) );
			return;
		}
		lifted = turn();
		Sample.INSTANCE.play( Assets.Sounds.GENERATOR, 0.9f ); //his own
		Sample.INSTANCE.playDelayed( Assets.Sounds.SHUTTER, 1.4f, 0.9f, 0.9f, 1f ); //his own
		com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( this, "started" ) );
		com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.heard( GENERATOR, LOUD );
		com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.heard( RAMP, LOUD_ABOVE );
		hero.sprite.operate( GENERATOR );
		hero.spendAndNext( 1f );
	}

	private static final String EXITS = "environment/bay_exits.png";

	protected void addExits( Group g ){
		Image hole = new Image( EXITS, 0, 0, 26, 34 ), taxi = new Image( EXITS, 32, 0, 58, 20 ), frame = new Image( EXITS, 0, 44, 52, 23 );
		hole.x = 4278;
		hole.y = 124;
		taxi.x = TAXI % W * 16;
		taxi.y = TAXI / W * 16 - 1;
		frame.x = 2710;
		frame.y = 3201;
		g.add( hole );
		g.add( taxi );
		g.add( frame );
		//the leaf goes up behind the box over it
		g.add( new Image( EXITS, 56, 44, 46, 18 ){
			private float up = shutterUp();
			private int cut = -1;
			{
				x = 2713;
				y = 3206;
				cut();
			}

			private void cut(){
				int c = Math.round( up * 15 );
				if (c == cut) return;
				cut = c;
				frame( texture.uvRect( 56, 44 + c, 102, 62 ) );
			}

			@Override
			public void update(){
				super.update();
				float to = shutterUp();
				up = up < to ? Math.min( to, up + Game.elapsed * 0.35f ) : to;
				cut();
			}
		} );
	}

	//--- those who wait at a way out (Raider.camp): none in four raids of ten, mostly one. Only ways out far enough from where he comes in (those near there are no use to him)
	private static final float[] CAMPERS = { 50, 37, 13 };
	protected int campAway(){ return CAMP_AWAY; }
	private static final int CAMP_AWAY = 60, CAMP_LEAST = 30, CAMP_NEAR = 5, CAMP_FAR = 9;

	private void campers( int from ){
		ArrayList<Integer> ways = new ArrayList<>();
		for (int o : outs()) if (distance( o, from ) >= campAway()) ways.add( o );
		ArrayList<com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider> who = new ArrayList<>();
		for (Mob m : mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier) && floorAt( m.pos ) == null && ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) m).ability() >= CAMP_LEAST) who.add( (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) m );
		com.watabou.utils.Random.shuffle( ways );
		com.watabou.utils.Random.shuffle( who );
		for (int n = com.watabou.utils.Random.chances( CAMPERS ); n > 0 && !ways.isEmpty() && !who.isEmpty(); n--)
		{
			int out = ways.remove( 0 );
			com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider r = who.remove( 0 );
			int at = campSpot( out, r );
			if (at == -1) continue;
			r.pos = at;
			r.camp( out, at, com.watabou.utils.Random.IntRange( 900, 2200 ), true );
		}
	}

	//the best places near a way out to wait at, one of the few best (not the same every time); -1 if there is none. What counts: cover toward it, how much of the ways there he sees and how well he is covered
	// against those who come along them, walls round him, being indoors, and how little he is seen from behind
	public int campSpot( int out, com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider who ){
		boolean[] reach = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.reach( this, out );
		ArrayList<Integer> best = new ArrayList<>(), near = waysTo( out );
		ArrayList<Float> worth = new ArrayList<>();
		float most = -100;
		for (int y = -CAMP_FAR; y <= CAMP_FAR; y++) for (int x = -CAMP_FAR; x <= CAMP_FAR; x++){
			int cx = out % W + x, cy = out / W + y;
			if (cx < 1 || cy < 1 || cx >= W - 1 || cy >= height() - 1) continue;
			int c = cx + W * cy;
			float d = trueDistance( c, out );
			if (d < CAMP_NEAR || d > CAMP_FAR || !com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.standable( this, reach, c ) || !com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( c, out )) continue;
			boolean taken = false;
			for (Mob m : mobs) if (m != who && m.pos == c) taken = true;
			if (taken) continue;
			float s = campWorth( c, out, near );
			best.add( c );
			worth.add( s );
			most = Math.max( most, s );
		}
		for (int i = best.size() - 1; i >= 0; i--) if (worth.get( i ) < most - 0.6f) best.remove( i );
		return best.isEmpty() ? -1 : com.watabou.utils.Random.element( best );
	}

	public float campWorth( int c, int out, ArrayList<Integer> near ){
		int ox = out % W - c % W, oy = out / W - c / W;
		float s = com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.behindCover( out, c ) ? 3 : 0;
		int seen = 0, covered = 0;
		for (int n : near){
			if (n == c || !com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( c, n )) continue;
			seen++;
			if (com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.behindCover( n, c )) covered++;
		}
		s += 4f * seen / Math.max( 1, near.size() );
		if (seen > 0) s += 2f * covered / seen;
		int walls = 0;
		for (int n : PathFinder.NEIGHBOURS8) if (solid[c + n]) walls++;
		s += 0.4f * Math.min( 4, walls );
		if (roofed( c )) s += 0.8f;
		//from behind: seen from there
		int open = 0, all = 0;
		for (int y = -7; y <= 7; y++) for (int x = -7; x <= 7; x++){
			int cx = c % W + x, cy = c / W + y;
			if (x * ox + y * oy >= 0 || x * x + y * y > 49 || cx < 1 || cy < 1 || cx >= W - 1 || cy >= height() - 1) continue;
			all++;
			if (passable[cx + W * cy] && com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( cx + W * cy, c )) open++;
		}
		return s - 3f * open / Math.max( 1, all );
	}

	//the ways to it: every third cell from which it is 4 to 13 steps
	public ArrayList<Integer> waysTo( int out ){
		ArrayList<Integer> near = new ArrayList<>();
		PathFinder.buildDistanceMap( out, passable, 13 );
		int k = 0;
		for (int y = -13; y <= 13; y++) for (int x = -13; x <= 13; x++){
			int cx = out % W + x, cy = out / W + y;
			if (cx < 1 || cy < 1 || cx >= W - 1 || cy >= height() - 1) continue;
			int d = PathFinder.distance[cx + W * cy];
			if (d >= 4 && d <= 13 && k++ % 3 == 0) near.add( cx + W * cy );
		}
		return near;
	}

	//these stairs lead into a house the soldiers hold
	public boolean held( Way w ){
		for (Way o : others( w )) if (floorAt( o.foot ) == null && guarded( house( o.foot ) )) return true;
		return false;
	}

	//a few of them on other floors, one on each
	private void upstairs(){
		ArrayList<Way> ends = new ArrayList<>();
		//(not where the soldiers are)
		for (Way w : WAYS){
			if (floorAt( w.foot ) != null && !Arrays.asList( guardedPlaces() ).contains( w.house ) && !held( w )) ends.add( w );
		}
		com.watabou.utils.Random.shuffle( ends );
		int n = 0;
		for (Mob m : mobs) if (floorAt( m.pos ) != null) n++;
		for (Way w : ends){
			if (n >= peopleOnFloors()) break;
			boolean there = false;
			for (Mob m : mobs) if (floorAt( m.pos ) == floorAt( w.foot )) there = true;
			if (there) continue;
			boolean[] reach = com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.reach( this, w.foot );
			Mob who = null;
			for (Mob m : mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier) && floorAt( m.pos ) == null && roofed( m.pos )) who = m;
			if (who == null) for (Mob m : mobs) if (m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider && !(m instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GovSoldier) && floorAt( m.pos ) == null) who = m;
			if (who == null) return;
			boolean room = com.watabou.utils.Random.Float() < IN_ROOM;
			for (int tries = 0; tries < 800; tries++){
				Floor f = floorAt( w.foot );
				int c = cellOf( f.x + com.watabou.utils.Random.Int( f.w ), f.y + com.watabou.utils.Random.Int( f.h ) );
				if (!com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider.standable( this, reach, c ) || distance( c, w.foot ) < 4 || room && tries < 600 && !inRoom( c )) continue;
				who.pos = c;
				n++;
				break;
			}
		}
	}

	//what ails him is over (as he comes home)
	void mend( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero ){
		for (Class<?> c : new Class<?>[]{ com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.class,
				com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dazzled.class, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Deafened.class }){
			for (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff b : hero.buffs().toArray( new com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff[0] )) if (b.getClass() == c) b.detach();
		}
		hero.HP = hero.HT;
		//(starved: not to starve on at once)
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger hunger = hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.class );
		if (hunger != null && hunger.isStarving()) hunger.satisfy( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger.STARVING );
		com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.stopWatch();
		com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.forgetFacing();
		GrenadeFuse.clearAll();
		SoundCloud.clear();
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	public Actor addRespawner() {
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		return null;
	}

	private static final String DRAWING = "drawing", SETTLED = "settled", GARRISON = "garrison", SEARCHED = "searched", OPENED = "opened", BEGAN = "began", GONE = "gone";

	private static int drawing( CityMap m ){
		return 31 * (31 * (31 * m.W + m.H) + Arrays.hashCode( m.LAYOUT )) + Arrays.hashCode( m.BOXES );
	}

	private static final String SKY = "sky";

	public static boolean outOfDate( Bundle saved, CityMap map ){
		return saved.getInt( DRAWING ) != drawing( map );
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (fare != null && fare.paid() > 0) bundle.put( "taxi_fare", fare.paid() );
		bundle.put( DRAWING, drawing( map() ) );
		bundle.put( SETTLED, true );
		int[] open = new int[opened.size()];
		int n = 0;
		for (int o : opened) open[n++] = o;
		bundle.put( OPENED, open );
		int[] been = new int[searched.size()];
		n = 0;
		for (int c : searched) been[n++] = c;
		bundle.put( SEARCHED, been );
		bundle.put( GARRISON, true );
		turn();
		bundle.put( SKY, sky.name() );
		bundle.put( BEGAN, began );
		bundle.put( "seconds", seconds );
		bundle.put( "arrive", arrive );
		bundle.put( "lifted", lifted );
		bundle.put( "theirs", theirs );
		bundle.put( "slain", slain );
		bundle.put( "worth", worth );
		bundle.put( GONE, gone );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		if (bundle.contains( "taxi_fare" )){
			fare = new com.shatteredpixel.shatteredpixeldungeon.items.TaxiFare( this, TAXI );
			fare.notes.add( new com.shatteredpixel.shatteredpixeldungeon.items.Banknotes( bundle.getInt( "taxi_fare" ) ) );
		}
		if (bundle.contains( "arrive" )) arrive = bundle.getInt( "arrive" );
		lifted = bundle.contains( "lifted" ) ? bundle.getInt( "lifted" ) : -1;
		opened.clear();
		if (bundle.contains( OPENED )) for (int o : bundle.getIntArray( OPENED )) opened.add( o );
		lay();
		buildFlagMaps();
		cleanWalls();
		//(a save from before anyone walked about there)
		if (!bundle.getBoolean( SETTLED )) settle( Dungeon.hero != null && Dungeon.hero.pos > 0 && Dungeon.hero.pos < length() ? Dungeon.hero.pos : arrive );
		searched.clear();
		if (bundle.contains( SEARCHED )) for (int c : bundle.getIntArray( SEARCHED )) searched.add( c );
		if (!bundle.getBoolean( GARRISON )) garrison();
		if (bundle.contains( SKY )) sky = com.shatteredpixel.shatteredpixeldungeon.actors.Sky.valueOf( bundle.getString( SKY ) );
		began = bundle.contains( BEGAN ) ? bundle.getFloat( BEGAN ) : -1;
		//(a save from when it was turns: as far as it was then)
		seconds = bundle.contains( "seconds" ) ? bundle.getFloat( "seconds" ) : began == -1 ? 0 : Math.min( limit() * 0.8f, (now() - began) / TURNS * limit() );
		theirs = bundle.getInt( "theirs" );
		slain = bundle.contains( "slain" ) ? bundle.getInt( "slain" ) : com.shatteredpixel.shatteredpixeldungeon.Statistics.enemiesSlain;
		worth = bundle.contains( "worth" ) ? bundle.getInt( "worth" ) : -1;
		gone = bundle.getInt( GONE );
	}

	static { make(); }
}
