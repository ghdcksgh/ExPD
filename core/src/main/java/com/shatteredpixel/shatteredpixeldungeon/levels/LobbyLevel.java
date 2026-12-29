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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Doorman;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CutsceneScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.shatteredpixel.shatteredpixeldungeon.effects.GlassChips;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public class LobbyLevel extends Level implements LiftLevel {

	public static final String GROUND = "environment/lobby_ground.png";
	public static final String LIFT_OPEN = "environment/lobby_lift_open.png";
	public static final String DOORS_OPEN = "environment/lobby_doors_open.png";

	private static final int W = 21, H = 18;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, LIFT_OPEN, DOORS_OPEN, GLASS, DOORS_BROKEN };
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	//no stone stairs down into a dungeon here
	@Override
	public boolean ofTheCity() {
		return true;
	}

	//marble, not boards
	@Override
	public float[] ambience( int cell ) {
		return new float[]{ 0.15f, 1f, 0f };
	}

	@Override
	public String stepSound( int cell ) {
		return stepOn( Assets.Sounds.STEP_TILE );
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	//the whole map, each row from the top (the same as the preview's MAP):
	// # wall, E lift door, P lift call button, M mailboxes, L parcel lockers, S emergency stairs door (all on the wall),
	// . lobby, G glass wall, D automatic door, , vestibule, X the building's outer wall,
	// : plaza, _ pavement, r road (never walked on)
	private static final String[] LAYOUT = {
			"#####################",
			"##EEPEE####MMM##LL#S#",
			"#...................#",
			"#...................#",
			"#...................#",
			"#...................#",
			"#...................#",
			"#...................#",
			"#...................#",
			"#######GGDDDGG#######",
			"#######,,,,,,,#######",
			"#######,,,,,,,#######",
			"XXXXXXXGGDDDGGXXXXXXX",
			":::::::::::::::::::::",
			":::::::::::::::::::::",
			"_____________________",
			"rrrrrrrrrrrrrrrrrrrrr",
			"rrrrrrrrrrrrrrrrrrrrr"
	};

	//what stands where: x, y, key. These are solid
	private static final Object[][] THINGS = {
			{ 1, 4, "armchair" }, { 4, 4, "armchair" }, { 2, 5, "coffee_table" }, { 3, 5, "coffee_table" },
			{ 1, 6, "sofa" }, { 2, 6, "sofa" }, { 3, 6, "sofa" },
			{ 15, 6, "desk" }, { 16, 6, "desk" }, { 17, 6, "desk" },
			{ 1, 2, "plant" }, { 18, 2, "plant" }, { 7, 8, "plant" }, { 13, 8, "plant" },
			{ 2, 13, "planter" }, { 18, 13, "planter" }, { 8, 14, "bollard" }, { 12, 14, "bollard" },
			{ 4, 15, "lamp" }, { 16, 15, "lamp" }
	};
	//what can only be looked at: x, y, key
	private static final Object[][] SIGHTS = {
			{ 2, 4, "rug" }, { 3, 4, "rug" }, { 1, 5, "rug" }, { 4, 5, "rug" }, { 4, 6, "rug" },
			{ 7, 9, "glass" }, { 8, 9, "glass" }, { 12, 9, "glass" }, { 13, 9, "glass" },
			{ 7, 12, "glass" }, { 8, 12, "glass" }, { 12, 12, "glass" }, { 13, 12, "glass" },
			{ 4, 12, "nameplate" }, { 5, 12, "nameplate" },
			{ 11, 1, "mailbox" }, { 12, 1, "mailbox" }, { 13, 1, "mailbox" }, { 16, 1, "lockers" }, { 17, 1, "lockers" }
	};

	private static final int LIFT_A = cellOf( 2, 1 ), LIFT_A2 = cellOf( 3, 1 );
	private static final int BUTTON = cellOf( 4, 1 );
	private static final int LIFT_B = cellOf( 5, 1 ), LIFT_B2 = cellOf( 6, 1 );
	private static final int STAIRS = cellOf( 19, 1 );
	private static final int EXIT = cellOf( 19, 15 );
	private static final int OUT_TOP = 13, OUT_BOTTOM = 15;
	private static final int DOORMAN = cellOf( 16, 5 );

	//the automatic doors: the left one of three cells each, and the row of their opening pictures in DOORS_OPEN
	private static final int[][] AUTO_DOORS = { { cellOf( 9, 9 ), 0 }, { cellOf( 9, 12 ), 16 } };

	//---- glass (Level.glass). The walls' panes break one by one, a door's two leaves together. GLASS: the two rows of the front, x 7 to 13,
	// broken, each with the floor before it; DOORS_BROKEN: as DOORS_OPEN, the leaves without their glass (art/tools/GlassBreak.java)
	private static final String GLASS = "environment/glass_lobby.png", DOORS_BROKEN = "environment/lobby_doors_broken.png";
	private static final int GLASS_X = 7;
	private static final int[] GLASS_ROWS = { 9, 12 };

	private static boolean door( int cell ){
		return LAYOUT[cell / W].charAt( cell % W ) == 'D';
	}

	@Override
	public int[] pane( int cell ) {
		if (!door( cell )) return super.pane( cell );
		int left = cellOf( 9, cell / W );
		return new int[]{ left, left + 1, left + 2 };
	}

	//the doors stand open while he is by them: nothing in the way then
	@Override
	public boolean glassShut( int cell ) {
		return super.glassShut( cell ) && !(door( cell ) && nearDoor( cellOf( 9, cell / W ) ));
	}

	private static boolean nearDoor( int left ){
		if (Dungeon.hero == null || Dungeon.level == null) return false;
		for (int i = 0; i < 3; i++) if (Dungeon.level.distance( Dungeon.hero.pos, left + i ) <= 1) return true;
		return false;
	}

	@Override
	public Image brokenPicture( int cell ) {
		for (int r = 0; r < 2; r++) if (cell / W == GLASS_ROWS[r]) return new Image( GLASS, (cell % W - GLASS_X) * 16, r * 32, 16, 16 );
		return null;
	}

	//turns from pressing the button until the lift is down and open, and how long it waits open
	private static final int ARRIVE = 4;
	private static final int STAY = 8;

	private static final int IDLE = 0, CALLED = 1, OPEN = 2;
	//the hero came down in it: it is here, open
	private int lift = OPEN;
	private int arriveIn = 0;
	private int stayIn = STAY;
	//the floor the lift is on, where it was called from and how long it takes
	private int liftAt = FLOOR, from = FLOOR, travel = ARRIVE;
	private static final int FLOOR = 1, HOME = 10;

	//(indoors, among furniture)
	@Override
	public boolean climbing() {
		return false;
	}

	@Override
	protected boolean build() {

		setSize( W, H );

		Arrays.fill( map, Terrain.WALL );
		int[] info = new int[W * H];
		Arrays.fill( info, -1 );
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				int cell = cellOf( x, y );
				switch (LAYOUT[y].charAt( x )){
					case '.': case ',': case 'D': map[cell] = Terrain.EMPTY_SP; break;
					case ':': case '_': case 'r': map[cell] = Terrain.EMPTY; break;
					case 'E': map[cell] = Terrain.LOCKED_DOOR; break;
					case 'P': map[cell] = Terrain.WALL_DECO; break;
					case 'S': map[cell] = Terrain.DOOR; break;
					default: map[cell] = Terrain.WALL;
				}
				char c = LAYOUT[y].charAt( x );
				if (c == 'D') info[cell] = LobbyInfo.index( "autodoor" );
				else if (c == ',') info[cell] = x >= 8 && x <= 12 ? LobbyInfo.index( "mat" ) : -1;
				else if (c == 'r') info[cell] = LobbyInfo.index( "road" );
				else if (c == ':') info[cell] = LobbyInfo.index( "plaza" );
			}
		}
		map[LIFT_A] = map[LIFT_A2] = Terrain.OPEN_DOOR;

		for (Object[] t : THINGS){
			int cell = cellOf( (Integer) t[0], (Integer) t[1] );
			map[cell] = Terrain.STATUE;
			info[cell] = LobbyInfo.index( (String) t[2] );
		}
		for (Object[] s : SIGHTS){
			info[cellOf( (Integer) s[0], (Integer) s[1] )] = LobbyInfo.index( (String) s[2] );
		}
		info[LIFT_A] = info[LIFT_A2] = LobbyInfo.index( "lift" );
		info[LIFT_B] = info[LIFT_B2] = LobbyInfo.index( "lift_other" );
		info[BUTTON] = LobbyInfo.index( "button" );
		info[STAIRS] = LobbyInfo.index( "stairs" );
		for (int y = OUT_TOP; y <= OUT_BOTTOM; y++){
			info[cellOf( W - 1, y )] = LobbyInfo.index( "street" );
			info[cellOf( 0, y )] = LobbyInfo.index( "away" );
		}
		customTiles.add( new LobbyInfo( W, H, info ) );

		//up: the lift, back home on the 10th floor
		LevelTransition up = new LevelTransition( this, LIFT_A, LevelTransition.Type.REGULAR_ENTRANCE,
				1, 0, LevelTransition.Type.REGULAR_EXIT );
		up.set( 2, 1, 3, 1 );
		transitions.add( up );

		//out: off the right end, on to the street (StreetLevel). Back from there the hero stands at EXIT
		LevelTransition out = new LevelTransition( this, EXIT, LevelTransition.Type.REGULAR_EXIT,
				2, 2, LevelTransition.Type.REGULAR_ENTRANCE );
		out.set( W - 1, OUT_TOP, W - 1, OUT_BOTTOM );
		out.centerCell = EXIT;
		transitions.add( out );
		//off the left end: the wrong way, never taken (see activateTransition)
		LevelTransition away = new LevelTransition( this, cellOf( 0, OUT_BOTTOM ), LevelTransition.Type.BRANCH_EXIT,
				2, 2, LevelTransition.Type.REGULAR_ENTRANCE );
		away.set( 0, OUT_TOP, 0, OUT_BOTTOM );
		transitions.add( away );

		return true;
	}

	//walking out to the street: a short text cutscene on a black screen first, then the way on (CutsceneScene)
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		//off the left end: not that way. The hero says so and stays
		if (transition.type == LevelTransition.Type.BRANCH_EXIT){
			String line = Messages.get( this, "wrong_way" );
			hero.sprite.showStatus( CharSprite.NEUTRAL, line );
			GLog.i( line );
			return false;
		}
		if (transition.type != LevelTransition.Type.REGULAR_EXIT) return super.activateTransition( hero, transition );
		if (locked) return false;
		beforeTransition();
		InterlevelScene.curTransition = transition;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		boolean told = false;
		for (Mob m : mobs) if (m instanceof Doorman) told = ((Doorman) m).toldOfPark();
		CutsceneScene.show( Messages.get( this, told ? "to_street_told" : "to_street" ), InterlevelScene.class );
		return true;
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		//the stairs door is a door, but the hero does not go up that way
		passable[STAIRS] = false;
		//the road is only looked at; so are the cells at the map's edge outside (they stay sight-blocking for
		// ShadowCaster, updateFieldOfView shows them anyway)
		for (int y = 13; y < H; y++){
			for (int x = 0; x < W; x++){
				if (y < 16 && x > 0 && x < W - 1) continue;
				int i = cellOf( x, y );
				passable[i] = false;
				avoid[i] = false;
				losBlocking[i] = solid[i] = true;
			}
		}
		//glass is seen through
		for (int i = 0; i < length(); i++) if (LAYOUT[i / W].charAt( i % W ) == 'G') losBlocking[i] = false;
		//except the dark beside the plaza and pavement ends: the ways off (see EXIT)
		for (int y = OUT_TOP; y <= OUT_BOTTOM; y++){
			for (int x : new int[]{ 0, W - 1 }){
				int i = cellOf( x, y );
				passable[i] = true;
				solid[i] = false;
			}
		}
	}

	public int deskToDoorman( int cell ) {
		if (cell / W == 6 && cell % W >= 15 && cell % W <= 17 && Actor.findChar( DOORMAN ) instanceof Doorman){
			return DOORMAN;
		}
		return cell;
	}

	//from an end cell of the plaza or pavement, a step into the dark beside it takes that way at once (the hero does not
	// stand in the dark first)
	@Override
	public boolean besideTransition( Hero hero, LevelTransition transition ) {
		int x = hero.pos % W, y = hero.pos / W;
		if (y < OUT_TOP || y > OUT_BOTTOM) return false;
		return transition.left == 0 ? x == 1 : transition.left == W - 1 && x == W - 2;
	}

	@Override
	public String thingAt( int cell ){
		return HomeInfo.at( this, cell );
	}

	//furniture is solid; without this SPD would draw it pitch black (see HomeLevel)
	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}

	//all of the lobby and the street outside its glass front is in sight
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c == Dungeon.hero) Arrays.fill( fieldOfView, true );
	}

	//--- what is drawn: all of it is in the picture

	@Override
	public int tileVisual( int pos, int visual, boolean walls, String tex ) {
		return -1;
	}

	@Override
	public boolean regionFeatures() {
		return false;
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( GROUND ) );
		for (int r = 0; r < 2; r++) for (int i = 0; i < 7; i++){
			g.add( new GlassChips.Pane( GLASS, i * 16, r * 32, 16, 32, (GLASS_X + i) * 16, GLASS_ROWS[r] * 16, cellOf( GLASS_X + i, GLASS_ROWS[r] ) ) );
		}
		for (int[] d : AUTO_DOORS) g.add( new AutoDoor( d ) );
		g.add( new LiftDoors() );
		g.add( new LiftDisplay( (LIFT_A % W) * DungeonTilemap.SIZE, (LIFT_A / W) * DungeonTilemap.SIZE - 8 ) );
		return g;
	}

	//over characters: the front desk's top, so the doorman behind it stands with his feet hidden
	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		Image deskTop = new Image( GROUND, 15 * 16, 6 * 16, 48, 6 );
		deskTop.x = 15 * DungeonTilemap.SIZE;
		deskTop.y = 6 * DungeonTilemap.SIZE;
		g.add( deskTop );
		return g;
	}

	private static class AutoDoor extends Image {
		private static final float STEP = 0.11f;
		private final int left, row;
		private float shown = -1;
		private boolean broken = false;

		AutoDoor( int[] d ){
			super( DOORS_OPEN, 0, d[1], 48, 16 );
			left = d[0];
			row = d[1];
			x = (left % W) * DungeonTilemap.SIZE;
			y = (left / W) * DungeonTilemap.SIZE;
		}

		@Override
		public void update() {
			super.update();
			boolean near = nearDoor( left );
			boolean gone = Dungeon.level != null && Dungeon.level.glassBroken( left );
			if (gone != broken){
				broken = gone;
				texture( gone ? DOORS_BROKEN : DOORS_OPEN );
			}
			if (shown < 0) shown = near ? 3 : 0;
			float to = near ? 3 : 0;
			if (shown < to) shown = Math.min( to, shown + Game.elapsed / STEP );
			else if (shown > to) shown = Math.max( to, shown - Game.elapsed / STEP );
			int frame = (int) Math.ceil( shown );
			visible = frame > 0;
			if (visible) frame( (frame - 1) * 48, row, 48, 16 );
		}
	}

	//the lift's doors slide open when it is here and shut when it leaves: three pictures, each shown for a moment
	private static class LiftDoors extends Image {
		private static final float STEP = 0.09f;
		private float shown = -1;

		LiftDoors(){
			super( LIFT_OPEN, 0, 0, 32, 24 );
			x = (LIFT_A % W) * DungeonTilemap.SIZE;
			y = (LIFT_A / W) * DungeonTilemap.SIZE - 8;
		}

		@Override
		public void update() {
			super.update();
			boolean open = Dungeon.level instanceof LobbyLevel && ((LobbyLevel) Dungeon.level).liftOpen();
			if (shown < 0) shown = open ? 3 : 0;
			float to = open ? 3 : 0;
			if (shown < to) shown = Math.min( to, shown + Game.elapsed / STEP );
			else if (shown > to) shown = Math.max( to, shown - Game.elapsed / STEP );
			int frame = (int) Math.ceil( shown );
			visible = frame > 0;
			if (visible) frame( (frame - 1) * 32, 0, 32, 24 );
		}
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		Doorman doorman = new Doorman();
		doorman.pos = DOORMAN;
		mobs.add( doorman );
	}

	@Override
	protected void createItems() {
	}

	private boolean isLift( int cell ){
		return cell == LIFT_A || cell == LIFT_A2 || cell == LIFT_B || cell == LIFT_B2;
	}

	@Override
	public boolean isSpecial( int cell ){
		return cell == BUTTON || cell == STAIRS || isLift( cell );
	}

	//both lifts share the one button between them
	@Override
	public int foot( int cell ){
		return isLift( cell ) ? BUTTON : cell;
	}

	@Override
	public boolean liftOpen(){
		return lift == OPEN;
	}

	//coming down: the number falls from where it was called to the 1st floor, one step a turn
	@Override
	public int liftFloor(){
		if (lift == CALLED) return FLOOR + Math.round( (from - FLOOR) * arriveIn / (float) travel );
		return liftAt;
	}

	//down while coming, up (lit) while open here: it goes up next; else unlit up
	@Override
	public int liftArrow(){
		return lift == CALLED ? LiftDisplay.DOWN : lift == OPEN ? LiftDisplay.UP : LiftDisplay.OFF_UP;
	}

	@Override
	public void use( Hero hero, int cell ){
		if (cell == STAIRS){
			String line = Messages.get( this, "stairs_no" );
			hero.sprite.showStatus( CharSprite.NEUTRAL, line );
			GLog.i( line );
		} else if (cell == BUTTON){
			if (lift == IDLE){
				lift = CALLED;
				from = liftAt;
				travel = arriveIn = liftAt == FLOOR ? 1 : ARRIVE;
				Sample.INSTANCE.play( Assets.Sounds.CLICK ); //his own
				GLog.i( Messages.get( this, "called" ) );
			} else if (lift == CALLED){
				GLog.i( Messages.get( this, "coming" ) );
			}
		}
	}

	private void setLift( int terrain ){
		set( LIFT_A, terrain );
		set( LIFT_A2, terrain );
		GameScene.updateMap( LIFT_A );
		GameScene.updateMap( LIFT_A2 );
	}

	private void arrive(){
		lift = OPEN;
		liftAt = FLOOR;
		stayIn = STAY;
		setLift( Terrain.OPEN_DOOR );
		TestGun.playAt( Assets.Sounds.LIFT_HERE, BUTTON, 0.5f, TestGun.LOUD_FALL, 1f );
		GLog.p( Messages.get( this, "arrived" ) );
		if (Dungeon.hero != null) Dungeon.hero.interrupt();
	}

	private void shut(){
		lift = IDLE;
		setLift( Terrain.LOCKED_DOOR );
		TestGun.playAt( Assets.Sounds.OPEN, BUTTON, 1f, TestGun.STOP_FALL, 1f );
		GLog.i( Messages.get( this, "shut" ) );
	}

	@Override
	public Actor addRespawner() {
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		Actor liftClock = new Actor() {
			{
				actPriority = BUFF_PRIO;
			}

			@Override
			protected boolean act() {
				//down again from home: the hero stands in the lift, and its doors open
				boolean inLift = Dungeon.hero != null && (Dungeon.hero.pos == LIFT_A || Dungeon.hero.pos == LIFT_A2);
				if (inLift && lift != OPEN) arrive();
				else if (lift == CALLED && --arriveIn <= 0) arrive();
				else if (lift == OPEN && !inLift && --stayIn <= 0) shut();
				spend( TICK );
				return true;
			}
		};
		Actor.addDelayed( liftClock, 1f );
		return liftClock;
	}

	private static final String LIFT = "lift", ARRIVE_IN = "arrive_in", STAY_IN = "stay_in", LIFT_AT = "lift_at", FROM = "from", TRAVEL = "travel";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LIFT, lift );
		bundle.put( ARRIVE_IN, arriveIn );
		bundle.put( STAY_IN, stayIn );
		bundle.put( LIFT_AT, liftAt );
		bundle.put( FROM, from );
		bundle.put( TRAVEL, travel );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lift = bundle.getInt( LIFT );
		arriveIn = bundle.getInt( ARRIVE_IN );
		stayIn = bundle.getInt( STAY_IN );
		if (bundle.contains( LIFT_AT )){
			liftAt = bundle.getInt( LIFT_AT );
			from = bundle.getInt( FROM );
			travel = Math.max( 1, bundle.getInt( TRAVEL ) );
		}
	}
}
