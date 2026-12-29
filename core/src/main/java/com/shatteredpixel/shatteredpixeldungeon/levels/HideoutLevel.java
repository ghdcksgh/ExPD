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
import com.shatteredpixel.shatteredpixeldungeon.Hideout;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RangeTarget;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.materials.CityMaterial;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

public class HideoutLevel extends Level {

	private static final String GROUND = "environment/hideout_ground.png", PARTS = "environment/hideout_parts.png", OVER = "environment/hideout_over.png";
	//as it is now: made by compose()
	static final String NOW = "environment/hideout_now", NOW_OVER = "environment/hideout_now_over";

	//where it is: Dungeon.newLevel (see ShelterLevel.DEPTH). Not a boss's or a shop's depth
	public static final int DEPTH = 14, BRANCH = 2;

	private static final int W = 25, H = 26;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
		viewDistance = 25;
	}

	public static final String SCIENTIST = PrintlaneLevel.MAN, MAN = "resist_m", WOMAN = "resist_f", OWNER = "owner";

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, PARTS, OVER, ShelterPersonSprite.sheet( SCIENTIST ), ShelterPersonSprite.sheet( MAN ), ShelterPersonSprite.sheet( WOMAN ), ShelterPersonSprite.sheet( OWNER ), ShelterPersonSprite.sheet( com.shatteredpixel.shatteredpixeldungeon.Quests.SMUGGLER ) };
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
	public boolean ofTheCity() {
		return true;
	}

	@Override
	public float[] ambience( int cell ) {
		return new float[]{ 0f, 1f, 0f };
	}

	@Override
	public String stepSound( int cell ) {
		return stepOn( Assets.Sounds.STEP_CONCRETE );
	}

	@Override
	public boolean noGuns() {
		return !inRange( Dungeon.hero );
	}

	//the range's room, behind the paper store's door (its cells: DOOR)
	private static final int DOOR = 9 + W * 8, RANGE_X0 = 4, RANGE_X1 = 18, RANGE_Y0 = 1, RANGE_Y1 = 7;

	private static boolean inRoom( int cell ){
		int x = cell % W, y = cell / W;
		return x >= RANGE_X0 && x <= RANGE_X1 && y >= RANGE_Y0 && y <= RANGE_Y1;
	}

	private static boolean inRange( Hero hero ){
		return hero != null && Hideout.level( Hideout.Facility.RANGE ) > 0 && inRoom( hero.pos );
	}

	public static boolean atRange(){
		return Dungeon.level instanceof HideoutLevel && inRange( Dungeon.hero );
	}

	public static int cellOf( int x, int y ){
		return x + W * y;
	}

	//--- how it is with what is built: per cell what it is, and the key of what stands there (-1: nothing)

	private final char[] kinds = new char[W * H];
	private final int[] keys = new int[W * H];

	//(the door first: it opens the room the range is in)
	private static final int[] ORDER = { 12, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 };

	private static int levelOf( int facility ){
		return Hideout.level( Hideout.Facility.values()[facility] );
	}

	private void read(){
		for (int i = 0; i < W * H; i++){
			kinds[i] = HideoutData.LAYOUT[i / W].charAt( i % W );
			char k = HideoutData.INFO[i / W].charAt( i % W );
			keys[i] = k == ' ' ? -1 : HideoutData.CODES.indexOf( k );
		}
		for (int f : ORDER) for (int[] c : HideoutData.CELLS) if (c[0] == f && c[1] == levelOf( f )) for (int i = 2; i < c.length; i += 3){
			kinds[c[i]] = "#o.".charAt( c[i + 1] );
			keys[c[i]] = c[i + 2];
		}
		//(where a target hangs RangeTarget stands)
		if (levelOf( Hideout.Facility.RANGE.ordinal() ) > 0) for (int t : TARGETS) kinds[t] = '.';
	}

	@Override
	public String thingAt( int cell ){
		return keys[cell] < 0 ? null : HideoutData.KEYS[keys[cell]];
	}

	//inside the steel door; the middle of the shelf in the storeroom, where what he leaves here is kept
	private static final int ARRIVE = cellOf( 12, 22 ), STORE = cellOf( 2, 19 );
	//the range's three
	private static final int[] TARGETS = { cellOf( 18, 1 ), cellOf( 18, 2 ), cellOf( 18, 3 ) };

	@Override
	protected boolean build() {
		setSize( W, H );
		lay();
		transitions.add( new LevelTransition( this, ARRIVE, LevelTransition.Type.REGULAR_ENTRANCE, PrintlaneLevel.DEPTH, PrintlaneLevel.BRANCH, LevelTransition.Type.REGULAR_EXIT ) );
		return true;
	}

	//(again for every one loaded: one saved before the drawing changed then has the new one)
	private void lay(){
		terrain();
		customTiles.clear();
		customTiles.add( new HideoutInfo( W, H, keys.clone() ) );
	}

	private void terrain(){
		read();
		for (int i = 0; i < W * H; i++) map[i] = kinds[i] == '#' ? Terrain.WALL : kinds[i] == 'o' ? Terrain.STATUE : Terrain.EMPTY;
	}

	//something was built, or the light went on or out (Hideout)
	public void changed(){
		terrain();
		for (com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap t : customTiles) if (t instanceof HideoutInfo) ((HideoutInfo) t).set( keys.clone() );
		buildFlagMaps();
		cleanWalls();
		makeRoom();
		if (ground == null || Dungeon.level != this) return;
		compose();
		layOver();
	}

	//what lies or stands where something has been put up now goes to the next free cell
	private void makeRoom(){
		Hero hero = Dungeon.hero;
		if (hero != null && Dungeon.level == this && solid[hero.pos]){
			hero.pos = freeBy( hero.pos );
			if (hero.sprite != null) hero.sprite.place( hero.pos );
			Dungeon.observe();
		}
		for (Heap h : heaps.valueList()) if (h.pos != STORE && solid[h.pos]){
			heaps.remove( h.pos );
			int to = freeBy( h.pos );
			Heap there = heaps.get( to );
			if (there != null){
				for (Item i : h.items) there.drop( i );
				if (h.sprite != null) h.sprite.killAndErase();
			} else {
				h.pos = to;
				heaps.put( to, h );
				if (h.sprite != null) h.sprite.place( to );
			}
		}
	}

	public int freeBy( int cell ){
		int best = ARRIVE;
		for (int i = 0; i < W * H; i++) if (passable[i] && Actor.findChar( i ) == null && trueDistance( i, cell ) < trueDistance( best, cell )) best = i;
		return best;
	}

	//(the range's door is closed behind him: no round goes out to the others)
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		if (kinds[DOOR] == '.') losBlocking[DOOR] = true;
	}

	//his shelf in the storeroom
	public Heap store(){
		return heaps.get( STORE );
	}

	//--- its picture

	private Image ground;
	private final ArrayList<Image> over = new ArrayList<>();

	//the ground in the light there is now, on it what each facility's level changes, and what of all that lies over people
	private static void compose(){
		Pixmap first = TextureCache.getBitmap( GROUND ), parts = TextureCache.getBitmap( PARTS ), shapes = TextureCache.getBitmap( OVER );
		int w = W * 16, h = H * 16, light = Hideout.light();
		Pixmap now = new Pixmap( w, h, Pixmap.Format.RGBA8888 ), above = new Pixmap( shapes.getWidth(), shapes.getHeight(), Pixmap.Format.RGBA8888 );
		now.drawPixmap( first, 0, 0, 0, light * h, w, h );
		for (int f : ORDER) for (int[] p : HideoutData.PARTS) if (p[0] == f && p[1] == levelOf( f ) && p[2] == light) now.drawPixmap( parts, p[7], p[8], p[3], p[4], p[5], p[6] );
		above.setBlending( Pixmap.Blending.None );
		for (int[] o : HideoutData.OVER) if (fits( o )) for (int y = 0; y < o[3]; y++) for (int x = 0; x < o[2]; x++)
			if ((shapes.getPixel( o[4] + x, o[5] + y ) & 0xFF) != 0) above.drawPixel( o[4] + x, o[5] + y, now.getPixel( o[0] + x, o[1] + y ) );
		first.dispose();
		parts.dispose();
		shapes.dispose();
		keep( NOW, now );
		keep( NOW_OVER, above );
	}

	//(the one there is takes the new picture: whatever shows it shows it at once)
	private static void keep( String key, Pixmap picture ){
		if (!TextureCache.contains( key )){
			TextureCache.add( key, new SmartTexture( picture ) );
			return;
		}
		SmartTexture t = TextureCache.get( key );
		Pixmap old = t.bitmap;
		t.bitmap( picture );
		if (old != null) old.dispose();
	}

	//do the levels it needs hold
	private static boolean fits( int[] o ){
		for (int i = 9; i < o.length; i += 2) if ((o[i + 1] >> levelOf( o[i] ) & 1) == 0) return false;
		return true;
	}

	private void layOver(){
		for (Image i : over) i.killAndErase();
		over.clear();
		for (int[] o : HideoutData.OVER) if (fits( o )){
			Image i = new BacklaneLevel.OverPiece( this, NOW_OVER, o );
			GameScene.effectOverFog( i );
			over.add( i );
		}
	}

	//nothing leads back out to the alley
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		return false;
	}

	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}

	//he is at home: all of it is in sight
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero) return;
		for (int i = 0; i < W * H; i++) fieldOfView[i] = visited[i] = true;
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

	//--- what he goes up to and uses (Hero.handle, Hero.actUseLift): the map table, the steel door, and whatever belongs to a facility

	//what a tap there is on, or -1
	public int spotAt( int cell ){
		return cell < 0 || cell >= W * H || !leads( cell ) && facilityAt( cell ) == null ? -1 : cell;
	}

	private boolean leads( int cell ){
		String key = thingAt( cell );
		return "map_table".equals( key ) || "steel_door".equals( key );
	}

	//whose thing stands there; null: nobody's. By places, as on the plan
	public Hideout.Facility facilityAt( int cell ){
		int x = cell % W, y = cell / W;
		//(the heap before it, too)
		if (cell == DOOR || kinds[DOOR] == '#' && kinds[cell] == 'o' && x >= 8 && x <= 9 && y >= 9 && y <= 10) return kinds[DOOR] == '#' ? Hideout.Facility.DOOR : null;
		if ("lab_door".equals( thingAt( cell ) )) return Hideout.Facility.LAB;
		if (kinds[cell] != 'o' || shelf( cell ) || "youth".equals( thingAt( cell ) )) return null;
		if (inRoom( cell )) return levelOf( Hideout.Facility.DOOR.ordinal() ) > 0 ? Hideout.Facility.RANGE : null;
		if (x >= 3 && x <= 6 && y >= 9 && y <= 11) return Hideout.Facility.GEN;
		if (x >= 11 && x <= 12 && y >= 9 && y <= 12) return Hideout.Facility.RADIO;
		if (x >= 14 && x <= 16 && y >= 9 && y <= 12) return Hideout.Facility.WASH;
		if (x >= 18 && y >= 9 && y <= 14) return Hideout.Facility.REST;
		if (x >= 18 && y >= 16 && y <= 20) return Hideout.Facility.KITCHEN;
		if (x >= 18 && y >= 22) return Hideout.Facility.LAB;
		if (x >= 15 && x <= 16 && y >= 20 && y <= 21) return Hideout.Facility.CLINIC;
		if (x <= 6 && y >= 19 && y <= 22) return Hideout.Facility.STORE;
		if (x <= 4 && y == 17) return Hideout.Facility.BENCH;
		if (x <= 3 && y >= 13 && y <= 14) return Hideout.Facility.PRESS;
		return null;
	}

	public void use( Hero hero, int cell ){
		hero.sprite.turnTo( hero.pos, cell );
		if (!leads( cell )){
			Hideout.Facility f = facilityAt( cell );
			if (f != null) Game.runOnRenderThread( () -> GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndFacility( f ) ) );
			return;
		}
		Game.runOnRenderThread( () -> GameScene.show( new com.shatteredpixel.shatteredpixeldungeon.windows.WndIslandMap( port -> leave( hero, port ) ) ) );
	}

	//what is known here of how it is out there
	public static String state(){
		return Hideout.sky( Raid.sky() );
	}

	private void leave( Hero hero, boolean port ){
		hero.interrupt();
		int depth = port ? PortLevel.DEPTH : BayLevel.DEPTH, branch = port ? PortLevel.BRANCH : BayLevel.BRANCH;
		Dungeon.generatedLevels.remove( (Integer) (depth + 1000 * branch) );
		Dungeon.droppedItems.remove( depth );
		go( this, hero, depth, branch );
	}

	//back here, from a raid or out of the tutorial
	public static void home( Level from, Hero hero ){
		//(what was told of the raid is over)
		com.shatteredpixel.shatteredpixeldungeon.ui.GameLog.wipe();
		go( from, hero, DEPTH, BRANCH );
	}

	private static void go( Level from, Hero hero, int depth, int branch ){
		Level.beforeTransition();
		InterlevelScene.curTransition = new LevelTransition( from, hero.pos, LevelTransition.Type.REGULAR_EXIT, depth, branch, LevelTransition.Type.REGULAR_ENTRANCE );
		InterlevelScene.plain = true;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	//--- the storeroom's shelf: three cells wide, opened from beside any of them

	private static boolean shelf( int cell ){
		return cell / W == STORE / W && Math.abs( cell - STORE ) <= 1;
	}

	public int openedAt( int cell ){
		return shelf( cell ) ? STORE : cell;
	}

	@Override
	public boolean besideBox( int from, int box ){
		return box == STORE ? distance( from, STORE - 1 ) <= 1 || distance( from, STORE ) <= 1 || distance( from, STORE + 1 ) <= 1 : super.besideBox( from, box );
	}

	@Override
	protected void createItems() {
		//(what those who live here had put by: enough for the first few things)
		java.util.List<Item> first = new ArrayList<>();
		for (int i = 0; i < 5; i++) first.add( new CityMaterial( CityMaterial.Kind.BOARD ) );
		for (int i = 0; i < 2; i++) first.add( new CityMaterial( CityMaterial.Kind.NAIL_BOX ) );
		for (int i = 0; i < 4; i++) first.add( new CityMaterial( CityMaterial.Kind.SCRAP_METAL ) );
		for (int i = 0; i < 2; i++) first.add( new CityMaterial( CityMaterial.Kind.WIRE ) );
		first.add( new CityMaterial( CityMaterial.Kind.OLD_CLOTHES ) );
		LootChest.place( this, STORE, LootChest.Kind.STORE, first.toArray( new Item[0] ) );
	}

	//--- those who live here

	@Override
	protected void createMobs() {
		mobs.add( ShelterPerson.of( SCIENTIST, cellOf( 10, 18 ), false ) );
		mobs.add( ShelterPerson.of( MAN, cellOf( 14, 17 ), false ) );
		mobs.add( ShelterPerson.of( WOMAN, cellOf( 10, 15 ), false ) );
		mobs.add( ShelterPerson.of( OWNER, cellOf( 4, 14 ), false ) );
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		compose();
		g.add( ground = new Image( NOW ) );
		g.add( new Keeper() );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		over.clear();
		layOver();
		g.add( new com.shatteredpixel.shatteredpixeldungeon.effects.QuestMark( this ) );
		return g;
	}

	//tells him what went on while he was away; hangs up the range's targets as he comes in there, and takes them down as he leaves
	private boolean told = false;

	private class Keeper extends Gizmo {
		@Override
		public void update() {
			Hero hero = Dungeon.hero;
			if (Dungeon.level != HideoutLevel.this || hero == null || !hero.ready) return;
			if (!told){
				told = true;
				Hideout.arrive();
				com.shatteredpixel.shatteredpixeldungeon.Quests.deliver();
				com.shatteredpixel.shatteredpixeldungeon.Quests.people( HideoutLevel.this );
			}
			ArrayList<RangeTarget> up = targets();
			if (inRange( hero ) == !up.isEmpty()) return;
			if (up.isEmpty()) for (int i = 0; i < TARGETS.length; i++) GameScene.add( new RangeTarget().of( i, TARGETS[i] ) );
			else for (RangeTarget t : up) takeDown( t );
		}
	}

	private ArrayList<RangeTarget> targets(){
		ArrayList<RangeTarget> all = new ArrayList<>();
		for (Mob m : mobs) if (m instanceof RangeTarget) all.add( (RangeTarget) m );
		return all;
	}

	private void takeDown( RangeTarget t ){
		mobs.remove( t );
		Actor.remove( t );
		if (t.sprite != null) t.sprite.killAndErase();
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

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		for (RangeTarget t : targets()) mobs.remove( t );
		lay();
		buildFlagMaps();
		cleanWalls();
		makeRoom();
	}
}
