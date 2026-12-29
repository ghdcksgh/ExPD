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
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Mag365;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.P365;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.shatteredpixel.shatteredpixeldungeon.effects.GlassChips;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public class HomeLevel extends Level implements LiftLevel {

	public static final String GROUND = "environment/home_ground.png";
	public static final String LIFT_OPEN = "environment/home_lift_open.png";
	public static final String DOORS_OPEN = "environment/home_doors_open.png";

	private static final int W = 21, H = 18;
	//rows 0 to 4: the city and the balcony, seen from inside only
	private static final int OUTSIDE = 5;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, LIFT_OPEN, DOORS_OPEN, BROKEN };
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

	//boards in the rooms; the bathroom, the entry and the hall outside are tiled
	@Override
	public float[] ambience( int cell ) {
		return new float[]{ 0f, 1f, 0f };
	}

	@Override
	public String stepSound( int cell ) {
		char c = LAYOUT[cell / W].charAt( cell % W );
		return stepOn( c == 'b' || c == 'k' ? Assets.Sounds.STEP_WOOD : Assets.Sounds.STEP_TILE );
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	//the whole map, each row from the top (the same as the preview's MAP):
	// o outside, # wall, W G windows, C kitchen cabinets on the wall, T the wall with the TV,
	// b bedroom, k living room and kitchen, w bathroom, h entry, . corridor, + door,
	// E lift door, P lift call button (on the wall), S emergency stairs door, N a neighbour's door
	private static final String[] LAYOUT = {
			"ooooooooooooooooooooo",
			"ooooooooooooooooooooo",
			"ooooooooooooooooooooo",
			"ooooooooooooooooooooo",
			"ooooooooooooooooooooo",
			"#WW####CCC#GGTTT#####",
			"#bbbbb#kkkkkkkkk#####",
			"#bbbbb#kkkkkkkkk#####",
			"#bbbbb+kkkkkkkkk#####",
			"#bbbbb#kkkkkkkkk#####",
			"#######kkkkkkkkk#####",
			"#wwww+hh#############",
			"#wwww#hh########PEE##",
			"######+#########....#",
			"#...................#",
			"#...................#",
			"#...................#",
			"#S##N#####N###N######"
	};

	//what stands where: x, y, the key of its name and description. These are solid
	private static final Object[][] THINGS = {
			{ 1, 6, "bed" }, { 1, 7, "bed" }, { 2, 6, "nightstand" }, { 3, 6, "wardrobe" },
			{ 4, 6, "desk" }, { 5, 6, "desk" }, { 4, 7, "chair" },
			{ 7, 6, "kitchen" }, { 8, 6, "kitchen" }, { 9, 6, "kitchen" }, { 10, 6, "fridge" }, { 12, 6, "plant" },
			{ 8, 8, "table" }, { 9, 8, "table" },
			{ 8, 9, "chair" }, { 9, 9, "chair" },
			{ 13, 9, "sofa" }, { 14, 9, "sofa" }, { 15, 9, "sofa" },
			{ 1, 11, "bathtub" }, { 1, 12, "bathtub" }, { 2, 11, "sink" }, { 3, 11, "toilet" },
			{ 7, 12, "shoes" },
			{ 19, 13, "extinguisher" }
	};
	//the windows, a pane a cell, and their broken pictures side by side (art/tools/GlassBreak.java): each its cell and the floor below
	private static final int[] WINDOWS = { cellOf( 1, 5 ), cellOf( 2, 5 ), cellOf( 11, 5 ), cellOf( 12, 5 ) };
	private static final String BROKEN = "environment/glass_home.png";

	@Override
	public Image brokenPicture( int cell ) {
		for (int i = 0; i < WINDOWS.length; i++) if (WINDOWS[i] == cell) return new Image( BROKEN, i * 16, 0, 16, 16 );
		return null;
	}

	//what can only be looked at: x, y, key
	private static final Object[][] SIGHTS = {
			{ 1, 5, "window" }, { 2, 5, "window" }, { 11, 5, "window" }, { 12, 5, "window" },
			{ 7, 5, "kitchen" }, { 8, 5, "kitchen" }, { 9, 5, "kitchen" },
			{ 13, 5, "tv" }, { 14, 5, "tv" }, { 15, 5, "tv" },
			{ 8, 7, "chair" }, { 9, 7, "chair" },
			{ 13, 7, "rug" }, { 14, 7, "rug" }, { 15, 7, "rug" }
	};

	//where the hero stands when the game starts: in the middle of the bedroom
	private static final int START = cellOf( 3, 8 );
	private static final int BUTTON = cellOf( 16, 12 );
	private static final int LIFT_A = cellOf( 17, 12 ), LIFT_B = cellOf( 18, 12 );
	private static final int STAIRS = cellOf( 1, 17 );
	//the drawer with the pistol
	private static final int DRAWER = cellOf( 2, 6 );
	private static final int FRONT_DOOR = cellOf( 6, 13 );

	//turns from pressing the button until the lift is here and open (a stand-in)
	private static final int ARRIVE = 4;
	//turns the lift waits with its doors open before they shut again (and it must be called anew)
	private static final int STAY = 8;

	private static final int IDLE = 0, CALLED = 1, OPEN = 2;
	private int lift = IDLE;
	private int arriveIn = 0;
	private int stayIn = 0;
	//the floor the lift is on (at the start it waits down in the lobby), where it was called from and how long it takes
	private int liftAt = 1, from = 1, travel = ARRIVE;

	//(indoors, among furniture)
	@Override
	public boolean climbing() {
		return false;
	}

	@Override
	protected boolean build() {

		setSize( W, H );

		//the old guidebook must not wait on floor 1
		SPDSettings.intro( false );

		Arrays.fill( map, Terrain.WALL );
		int[] info = new int[W * H];
		Arrays.fill( info, -1 );
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				int cell = cellOf( x, y );
				switch (LAYOUT[y].charAt( x )){
					//outside: not solid, so the hero sees it through the windows; never walked on (buildFlagMaps)
					case 'o': map[cell] = Terrain.EMPTY; break;
					case 'b': case 'k': case 'h': case 'w': map[cell] = Terrain.EMPTY_SP; break;
					case '.': map[cell] = Terrain.EMPTY; break;
					case '+': map[cell] = Terrain.DOOR; break;
					//closed: a door that cannot be walked through until the lift is here
					case 'E': map[cell] = Terrain.LOCKED_DOOR; break;
					case 'P': map[cell] = Terrain.WALL_DECO; break;
					case 'S': map[cell] = Terrain.DOOR; break;
					case 'N': map[cell] = Terrain.LOCKED_DOOR; break;
					default: map[cell] = Terrain.WALL;
				}
			}
		}

		for (int i = 0; i < THINGS.length; i++){
			int cell = cellOf( (Integer) THINGS[i][0], (Integer) THINGS[i][1] );
			map[cell] = Terrain.STATUE;
			info[cell] = HomeInfo.index( (String) THINGS[i][2] );
		}
		for (Object[] s : SIGHTS){
			info[cellOf( (Integer) s[0], (Integer) s[1] )] = HomeInfo.index( (String) s[2] );
		}
		for (int x = 0; x < W; x++){
			for (int y = 0; y < OUTSIDE; y++) info[cellOf( x, y )] = HomeInfo.index( y == OUTSIDE - 1 ? "balcony" : "view" );
		}
		info[BUTTON] = HomeInfo.index( "button" );
		info[LIFT_A] = info[LIFT_B] = HomeInfo.index( "lift" );
		info[STAIRS] = HomeInfo.index( "stairs" );
		for (int x = 0; x < W; x++){
			if (LAYOUT[H - 1].charAt( x ) == 'N') info[cellOf( x, H - 1 )] = HomeInfo.index( "neighbour" );
		}
		customTiles.add( new HomeInfo( W, H, info ) );

		//the only way on: down with the lift to the lobby (1F). Coming back up, the hero arrives in the lift
		LevelTransition down = new LevelTransition( this, LIFT_A, LevelTransition.Type.REGULAR_EXIT,
				1, 2, LevelTransition.Type.REGULAR_ENTRANCE );
		down.set( 17, 12, 18, 12 );
		transitions.add( down );

		return true;
	}

	//no way in: the game starts here, by the bed
	@Override
	public int entrance() {
		return START;
	}

	//the emergency stairs door is a door, but nobody goes through it here
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		passable[STAIRS] = false;
		//the city and the balcony are only looked at. They stay sight-blocking (the map's edge must, for ShadowCaster):
		// updateFieldOfView shows them anyway
		for (int i = 0; i < W * OUTSIDE; i++){
			passable[i] = false;
			avoid[i] = false;
			losBlocking[i] = solid[i] = true;
		}
		//windows are seen through (Level.glass)
		for (int c : WINDOWS) losBlocking[c] = false;
	}

	@Override
	public String thingAt( int cell ){
		String key = HomeInfo.at( this, cell );
		//china here; the street's is a plastic cabin
		return "toilet".equals( key ) ? "toilet_bowl" : key;
	}

	//furniture is solid and never walked into, so SPD would call it undiscoverable and draw it pitch black, a
	// shadow that spreads onto the floor around it. Here everything can be seen (also after loading: Level.create and
	// restoreFromBundle both end with this)
	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}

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

	//the doors that open when someone stands in them, and the piece of DOORS_OPEN each shows while open: the doorway and
	// the opened leaf standing beside it {cell, sheet x, width, height, left cell x, top cell y}
	private static final int[][] DOORS = {
			{ cellOf( 6, 8 ),  0,  16, 32, 6, 7 },   //bedroom
			{ cellOf( 5, 11 ), 16, 16, 32, 5, 10 },  //bathroom
			{ cellOf( 6, 13 ), 32, 16, 32, 6, 12 }   //the steel front door
	};

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( GROUND ) );
		for (int i = 0; i < WINDOWS.length; i++) g.add( new GlassChips.Pane( BROKEN, i * 16, 0, 16, 32, WINDOWS[i] % W * 16, WINDOWS[i] / W * 16, WINDOWS[i] ) );
		for (int[] d : DOORS) g.add( new OpenDoor( d ) );
		g.add( new LiftDoors() );
		g.add( new LiftDisplay( (LIFT_A % W) * DungeonTilemap.SIZE, (LIFT_A / W) * DungeonTilemap.SIZE - 8 ) );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		for (int i = 0; i < 2; i++){
			int x = DOORS[i][0] % W * DungeonTilemap.SIZE, y = DOORS[i][0] / W * DungeonTilemap.SIZE + 12;
			Image jamb = new Image( GROUND, x, y, 16, 4 );
			jamb.x = x;
			jamb.y = y;
			g.add( jamb );
		}
		g.add( new Mark() );
		return g;
	}

	//a door's open picture, shown while the door is open, inside its own cell: a side door's leaf is gone, like the original's and
	// the mine's side doors; the front door's folds against its left jamb
	private static class OpenDoor extends Image {
		private final int cell;

		OpenDoor( int[] d ){
			super( DOORS_OPEN, d[1], 0, d[2], d[3] );
			this.cell = d[0];
			x = d[4] * DungeonTilemap.SIZE;
			y = d[5] * DungeonTilemap.SIZE;
		}

		@Override
		public void update() {
			super.update();
			visible = Dungeon.level != null && Dungeon.level.map[cell] == Terrain.OPEN_DOOR;
		}
	}

	//the lift's doors slide open when it arrives and shut when it leaves: three pictures, each shown for a moment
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
			boolean open = Dungeon.level instanceof HomeLevel && ((HomeLevel) Dungeon.level).liftOpen();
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
	}

	@Override
	protected void createItems() {
		fillDrawer( true );
	}

	//the lift's button and doors, the stairs door and the neighbours' doors: tapping them walks the hero up to them
	// (Hero.handle, HeroAction.UseLift)
	@Override
	public boolean isSpecial( int cell ){
		return cell == BUTTON || cell == LIFT_A || cell == LIFT_B || cell == STAIRS
				|| (cell / W == H - 1 && LAYOUT[H - 1].charAt( cell % W ) == 'N');
	}

	//where the hero walks to for that cell: next to the button for the lift
	@Override
	public int foot( int cell ){
		return cell == LIFT_A || cell == LIFT_B ? BUTTON : cell;
	}

	@Override
	public boolean liftOpen(){
		return lift == OPEN;
	}

	private static final int FLOOR = 10;

	//coming up: the number climbs from where it was called to the 10th floor, one step a turn
	@Override
	public int liftFloor(){
		if (lift == CALLED) return FLOOR - Math.round( (FLOOR - from) * arriveIn / (float) travel );
		return liftAt;
	}

	//up while coming, down (lit) while open here: it goes down next; else unlit down
	@Override
	public int liftArrow(){
		return lift == CALLED ? LiftDisplay.UP : lift == OPEN ? LiftDisplay.DOWN : LiftDisplay.OFF_DOWN;
	}

	//the hero has walked up to it
	@Override
	public void use( Hero hero, int cell ){
		if (cell == STAIRS){
			say( hero, "stairs_no" );
		} else if (cell == BUTTON && !packed( hero, false )){
			//he says what he still needs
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
		} else {
			GLog.i( Messages.get( this, "neighbour_locked" ) );
		}
	}

	private void fillDrawer( boolean full ){
		LootChest drawer = new LootChest( LootChest.place( this, DRAWER, LootChest.Kind.NIGHTSTAND ) );
		if (!full) return;
		for (Item item : new Item[]{ new P365(), new Mag365(), new Mag365(), new Ammo9().quantity( 20 ) }) LootTable.addHidden( drawer, item );
	}

	private boolean packed( Hero hero, boolean inside ){
		String missing = missing( inside );
		if (missing == null) return true;
		reminded = true;
		//held down, a key tries the door again and again
		if (Game.timeTotal - saidAt > 1.5f || Game.timeTotal < saidAt){
			saidAt = Game.timeTotal;
			say( hero, missing );
		}
		return false;
	}

	private float saidAt = -10;
	//he has been told once: from then on the mark shows what he still leaves behind
	private boolean reminded = false;

	//in the order he thinks of them
	private static final String[] NEEDS = { "need_gun", "need_mags", "need_rounds" };

	private static boolean isNeed( String need, Item item ){
		switch (need){
			case "need_gun":  return item instanceof P365;
			case "need_mags": return item instanceof Mag365;
			default:          return item instanceof Ammo9;
		}
	}

	private String missing( boolean inside ){
		for (String need : NEEDS) if (whereIs( need, inside ) != -1) return need;
		return null;
	}

	//where such a thing still lies, or -1
	private int whereIs( String need, boolean inside ){
		for (Heap heap : heaps.valueList()){
			if (heap.pos != DRAWER && !passable[heap.pos]) continue;
			if (inside && heap.pos / W >= FRONT_DOOR / W) continue;
			for (Item item : heap.items) if (isNeed( need, item )) return heap.pos;
		}
		return -1;
	}

	//Hero.getCloser: the front door, from the inside
	public boolean letsStep( Hero hero, int step ){
		return step != FRONT_DOOR || hero.pos / W >= FRONT_DOOR / W || packed( hero, true );
	}

	//the mark over what he leaves behind, the original's own "!", nodding a little
	private static class Mark extends Image {
		private float t = 0;

		Mark(){
			copy( Icons.get( Icons.ALERT ) );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			HomeLevel home = Dungeon.level instanceof HomeLevel ? (HomeLevel) Dungeon.level : null;
			String need = home == null || !home.reminded ? null : home.missing( false );
			visible = need != null;
			if (!visible) return;
			int cell = home.whereIs( need, false );
			t += Game.elapsed;
			x = cell % W * DungeonTilemap.SIZE + (DungeonTilemap.SIZE - width()) / 2f;
			y = cell / W * DungeonTilemap.SIZE - height() - 1 - Math.abs( (float) Math.sin( t * 4 ) ) * 2;
		}
	}

	//the lift may already be here (coming back up from the lobby): still not without them
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		return packed( hero, false ) && super.activateTransition( hero, transition );
	}

	private static void say( Hero hero, String key ){
		String line = Messages.get( HomeLevel.class, key );
		hero.sprite.showStatus( CharSprite.NEUTRAL, line );
		GLog.i( line );
	}

	private void arrive(){
		lift = OPEN;
		liftAt = FLOOR;
		stayIn = STAY;
		set( LIFT_A, Terrain.OPEN_DOOR );
		set( LIFT_B, Terrain.OPEN_DOOR );
		GameScene.updateMap( LIFT_A );
		GameScene.updateMap( LIFT_B );
		TestGun.playAt( Assets.Sounds.LIFT_HERE, LIFT_A, 0.5f, TestGun.LOUD_FALL, 1f );
		GLog.p( Messages.get( this, "arrived" ) );
		if (Dungeon.hero != null) Dungeon.hero.interrupt();
	}

	//nobody got in: the doors slide shut
	private void shut(){
		lift = IDLE;
		set( LIFT_A, Terrain.LOCKED_DOOR );
		set( LIFT_B, Terrain.LOCKED_DOOR );
		GameScene.updateMap( LIFT_A );
		GameScene.updateMap( LIFT_B );
		TestGun.playAt( Assets.Sounds.OPEN, LIFT_A, 1f, TestGun.STOP_FALL, 1f );
		GLog.i( Messages.get( this, "shut" ) );
	}

	//counts the lift up to the floor
	@Override
	public Actor addRespawner() {
		//a new level: no grenade from before is burning, no sound heard
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		Actor liftClock = new Actor() {
			{
				actPriority = BUFF_PRIO;
			}

			@Override
			protected boolean act() {
				//back from the lobby: the hero stands in the lift, and its doors open
				boolean inLift = Dungeon.hero != null && (Dungeon.hero.pos == LIFT_A || Dungeon.hero.pos == LIFT_B);
				if (inLift && lift != OPEN) arrive();
				else if (lift == CALLED && --arriveIn <= 0) arrive();
				//the doors do not shut on someone standing in them
				else if (lift == OPEN && !inLift && --stayIn <= 0) shut();
				spend( TICK );
				return true;
			}
		};
		Actor.addDelayed( liftClock, 1f );
		return liftClock;
	}

	private static final String LIFT = "lift", ARRIVE_IN = "arrive_in", STAY_IN = "stay_in", LIFT_AT = "lift_at", FROM = "from", TRAVEL = "travel", REMINDED = "reminded";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LIFT, lift );
		bundle.put( ARRIVE_IN, arriveIn );
		bundle.put( STAY_IN, stayIn );
		bundle.put( LIFT_AT, liftAt );
		bundle.put( FROM, from );
		bundle.put( TRAVEL, travel );
		bundle.put( REMINDED, reminded );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lift = bundle.getInt( LIFT );
		reminded = bundle.getBoolean( REMINDED );
		//a save from before the drawer could be opened
		if (heaps.get( DRAWER ) == null) fillDrawer( !bundle.getBoolean( "armed" ) );
		arriveIn = bundle.getInt( ARRIVE_IN );
		stayIn = bundle.getInt( STAY_IN );
		if (bundle.contains( LIFT_AT )){
			liftAt = bundle.getInt( LIFT_AT );
			from = bundle.getInt( FROM );
			travel = Math.max( 1, bundle.getInt( TRAVEL ) );
		}
	}
}
