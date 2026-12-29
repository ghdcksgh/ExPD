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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Pebble;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.DoctorStory;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ShelterArrival;
import com.shatteredpixel.shatteredpixeldungeon.scenes.ShelterRest;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;

public class ShelterLevel extends Level {

	public static final String GROUND = "environment/shelter_ground.png";
	public static final String OVER = "environment/shelter_over.png";
	//the night the doctor leaves: the yard round the gate, open and with no truck, and the truck by itself
	public static final String YARD_OPEN = "environment/shelter_yard_open.png", TRUCK = "environment/shelter_truck.png";

	//where it is: Dungeon.newLevel (not 5, 10 .. or 6, 11 ..: those numbers mean bosses and shops)
	public static final int DEPTH = 7, BRANCH = 2;

	private static final int W = 65, H = 30;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
		//lit by the generator: he sees to the end of a room. Walls block sight as usual
		viewDistance = 20;
	}

	@Override
	public String[] pictures() {
		LinkedHashSet<String> all = new LinkedHashSet<>( Arrays.asList( GROUND, OVER, YARD_OPEN, TRUCK ) );
		for (Mob m : mobs) if (m instanceof ShelterPerson) all.add( ShelterPersonSprite.sheet( ((ShelterPerson) m).who() ) );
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

	//no stone stairs down into a dungeon here
	@Override
	public boolean ofTheCity() {
		return true;
	}

	@Override
	public float[] ambience( int cell ) {
		return new float[]{ 0f, 1f, 0f };
	}

	@Override
	public String doorSound( int cell, boolean open ) {
		return open ? Assets.Sounds.DOOR_STEEL : Assets.Sounds.DOOR_STEEL_SHUT;
	}

	@Override
	public String stepSound( int cell ) {
		return stepOn( Assets.Sounds.STEP_CONCRETE );
	}

	@Override
	public boolean noGuns() {
		return true;
	}

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	//the four glass doors to the street, and where he stands when he has come in
	private static final int DOOR_L = 14, DOOR_R = 17, DOOR_Y = 27;
	private static final int ARRIVE = cellOf( 15, DOOR_Y - 1 );

	@Override
	protected boolean build() {

		setSize( W, H );
		lay();

		//the way in, and only that (activateTransition)
		LevelTransition in = new LevelTransition( this, ARRIVE, LevelTransition.Type.REGULAR_ENTRANCE,
				4, 2, LevelTransition.Type.REGULAR_EXIT );
		in.set( DOOR_L, DOOR_Y, DOOR_R, DOOR_Y );
		in.centerCell = ARRIVE;
		transitions.add( in );

		return true;
	}

	//walls, things and what each cell is when looked at, as drawn (ShelterData). Again for every shelter loaded: one saved before
	// the drawing changed then has the new one
	private void lay(){
		int[] info = new int[W * H];
		for (int y = 0; y < H; y++){
			for (int x = 0; x < W; x++){
				int cell = cellOf( x, y );
				char c = ShelterData.LAYOUT[y].charAt( x ), k = ShelterData.INFO[y].charAt( x );
				map[cell] = c == '#' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
				info[cell] = k == ' ' ? -1 : ShelterData.CODES.indexOf( k );
				//the truck has left; the gate stands open
				if (doctor >= DOC_YARD && x >= TRUCK_X && x < TRUCK_X + 2 && y >= TRUCK_Y && y < TRUCK_Y + 4){
					map[cell] = Terrain.EMPTY;
					info[cell] = ShelterInfo.index( "yard" );
				}
				if (gateOpen() && y == 0 && x >= GATE_L && x <= GATE_R) info[cell] = ShelterInfo.index( ShelterInfo.GATE_OPEN );
			}
		}
		customTiles.clear();
		customTiles.add( new ShelterInfo( W, H, info ) );
	}

	//the doors stay shut behind him
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		StreetLevel.say( hero, Messages.get( ShelterLevel.class, "shut" ) );
		return false;
	}

	//he tries them from before them, not standing in the glass
	@Override
	public boolean besideTransition( Hero hero, LevelTransition transition ) {
		int x = hero.pos % W;
		return hero.pos / W == DOOR_Y - 1 && x >= DOOR_L && x <= DOOR_R;
	}

	//solid things are drawn in the picture; without this SPD would draw them pitch black (see HomeLevel)
	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}

	//--- what is drawn: all of it is in the picture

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

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( GROUND ) );
		g.add( new Yard() );
		//he has just come in: the scene at the desks (ShelterArrival). Or the doctor was left in the middle of a talk
		if (!arrived || doctor == DOC_TALK || doctor == DOC_KNOWS || doctor == DOC_PASSED_ON) g.add( new Gizmo(){
			@Override
			public void update() {
				if (Dungeon.hero == null || Dungeon.hero.sprite == null) return;
				killAndErase();
				Game.scene().add( !arrived ? new ShelterArrival( ShelterLevel.this ) : new DoctorStory( ShelterLevel.this,
						doctor == DOC_TALK ? DoctorStory.Part.TALK : doctor == DOC_KNOWS ? DoctorStory.Part.EVENING : DoctorStory.Part.NIGHT ) );
			}
		} );
		return g;
	}

	//over the fog, as on the street: a thing seen is seen whole
	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		for (int[] o : ShelterData.OVER) GameScene.effectOverFog( new OverPiece( o ) );
		GameScene.effectOverFog( new Mark() );
		return g;
	}

	//what rises above a thing's own cells. Bright while the thing is in sight, dim once seen, not at all before; it turns
	// see-through while it hides the hero altogether. A plastic curtain hangs over whoever walks through it
	private static class OverPiece extends Image {
		private static final float SEE_THROUGH = 0.45f, SPEED = 4f, DIM = 0.4f;
		private final int c0, c1, row;
		private final boolean veil, truck;
		private float shown = 1f;

		OverPiece( int[] o ){
			super( OVER, o[4], o[5], o[2], o[3] );
			x = o[0];
			y = o[1];
			c0 = o[6];
			c1 = o[7];
			row = o[8];
			veil = o[9] == 1;
			truck = c0 == TRUCK_X && row == TRUCK_Y;
		}

		@Override
		public void update() {
			super.update();
			if (!(Dungeon.level instanceof ShelterLevel)) return;

			int state = 0;
			for (int c = c0; c <= c1 && state < 2; c++){
				int cell = cellOf( c, row );
				if (Dungeon.level.heroFOV[cell]) state = 2;
				else if (Dungeon.level.visited[cell]) state = 1;
			}
			visible = state > 0 && !(truck && ((ShelterLevel) Dungeon.level).truckAway > 0);
			if (!visible) return;
			brightness( state == 2 ? 1f : DIM );

			boolean under = false;
			if (!veil && Dungeon.hero != null && Dungeon.hero.sprite != null){
				float hx = Dungeon.hero.sprite.x + Dungeon.hero.sprite.width() / 2f, hy = Dungeon.hero.sprite.y + 1;
				under = hx >= x && hx < x + width && hy >= y && hy < y + height;
			}
			float to = under ? SEE_THROUGH : 1f;
			if (shown < to) shown = Math.min( to, shown + Game.elapsed * SPEED );
			else if (shown > to) shown = Math.max( to, shown - Game.elapsed * SPEED );
			alpha( shown );
		}
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Mob createMob() {
		return null;
	}

	//who is where: no two alike but for the soldiers in their helmets, who are never in sight together
	private static ShelterPerson[] people(){
		return new ShelterPerson[]{
				//the foyer
				ShelterPerson.of( "staff_w", cellOf( 11, 23 ), true ),
				ShelterPerson.of( ShelterPerson.SOLDIER, cellOf( 20, 23 ), true ).saying( "soldier_desk" ),
				ShelterPerson.of( "medic", cellOf( 9, 25 ), false ),
				//the gym
				ShelterPerson.of( "staff_m", cellOf( 13, 9 ), false ),
				ShelterPerson.of( "woman", cellOf( 7, 12 ), false ),
				ShelterPerson.of( "boy", cellOf( 8, 12 ), false ),
				ShelterPerson.of( "uncle", cellOf( 10, 12 ), false ),
				ShelterPerson.of( "office", cellOf( 16, 12 ), false ),
				ShelterPerson.of( "blanket", cellOf( 24, 14 ), false ),
				ShelterPerson.of( "youth", cellOf( 14, 15 ), false ),
				ShelterPerson.of( "student", cellOf( 17, 17 ), false ),
				ShelterPerson.of( "granny", cellOf( 19, 19 ), false ),
				ShelterPerson.of( "grandpa", cellOf( 21, 19 ), false ),
				//the school building: the soldier in its doorway (guard), canteen, clinic, and past the sprayer the way to the ward
				ShelterPerson.of( ShelterPerson.SOLDIER, GATE, false ).saying( GUARD ),
				ShelterPerson.of( "worker", cellOf( 32, 14 ), false ),
				ShelterPerson.of( "girl", cellOf( 35, 14 ), false ),
				ShelterPerson.of( "auntie", cellOf( 34, 17 ), true ),
				ShelterPerson.of( "medic2", cellOf( 45, 14 ), false ),
				ShelterPerson.of( "cleaner", cellOf( 51, 9 ), false ),
		};
	}


	private static final int GATE_X = 27;
	private static final int GATE = cellOf( GATE_X, 9 ), GATE_2 = cellOf( GATE_X, 10 );
	private static final String GUARD = "soldier_gate";
	//his post afterwards, before the headquarters
	private static final int POST = cellOf( 40, 9 );

	private ShelterPerson guard(){
		for (Mob m : mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).isSaying( GUARD )) return (ShelterPerson) m;
		return null;
	}

	//Hero.getCloser: no way past him
	public boolean letsStep( Hero hero, int step ){
		if (doctor >= DOC_PAPERS && !InputHold.on() && !nightStep( hero, step )) return false;
		if (rested || hero.pos % W >= GATE_X || step % W < GATE_X || step / W < 9 || step / W > 10) return true;
		ShelterPerson guard = guard();
		if (guard == null) return true;
		guard.stepTo( step );
		guard.interact( hero );
		return false;
	}

	//a turn of his: he keeps before the hero
	public int guardCell( ShelterPerson who ){
		Hero hero = Dungeon.hero;
		if (rested || hero == null || !who.isSaying( GUARD ) || hero.pos % W >= GATE_X || hero.pos % W < GATE_X - 4) return who.pos;
		return hero.pos / W <= 9 ? GATE : GATE_2;
	}

	//--- his cot, with a folded blanket on it. The mark over it shows him where to go

	private static final int BED = cellOf( 11, 17 );

	private boolean rested = false;

	public boolean isBed( int cell ){
		return arrived && (!rested || isDoctor() && doctor == DOC_NOT_YET) && (cell == BED || cell == BED + W);
	}

	//he has walked up to it
	public void lieDown( Hero hero ){
		StreetLevel.say( hero, Messages.get( ShelterLevel.class, "bed" ) );
		Game.scene().add( isDoctor() ? new DoctorStory( this, DoctorStory.Part.SLEEP ) : new ShelterRest( this ) );
	}

	//while it is dark
	public void rested(){
		ShelterPerson guard = guard();
		rested = true;
		if (guard == null) return;
		//(the doctor works in there: he is not sent away)
		guard.saying( isDoctor() ? "soldier_doctor" : "soldier_hall" );
		guard.pos = POST;
		if (guard.sprite != null) guard.sprite.place( POST );
		Dungeon.observe();
		GameScene.updateFog();
	}

	//--- the doctor's story (DoctorStory): how far it has gone

	private static final int DOC_NOT_YET = 0, DOC_TALK = 1, DOC_RECORDS = 2, DOC_BLOOD = 3, DOC_KNOWS = 4, DOC_MOTHER = 5, DOC_GIRL = 6, DOC_PASSED_ON = 7,
			DOC_PAPERS = 8, DOC_LEAVE = 9, DOC_YARD = 10, DOC_OUT = 11;
	private int doctor = DOC_NOT_YET;

	//where he wakes to his work, beside the government's doctor; where that one goes afterwards
	private static final int CLINIC = cellOf( 44, 14 ), HQ = cellOf( 36, 6 );
	//the desk with the records (two cells) and the cart with the tests
	private static final int DESK = cellOf( 46, 16 ), CART = cellOf( 47, 13 );
	//that evening: he at the desk, the other coming along the corridor. The patient beside her bed in the ward
	private static final int AT_DESK = cellOf( 45, 15 ), OUTSIDE = cellOf( 44, 10 ), WARD = cellOf( 54, 13 );

	private static boolean isDoctor(){
		return Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.SILVER;
	}

	//four days later, while it is dark
	public void doctorWakes(){
		rested();
		doctor = DOC_TALK;
		if (one( MOTHER ) == null) GameScene.add( mother() );
		put( CLINIC );
		//he knows his way about by now
		Arrays.fill( visited, true );
		lookFrom();
	}

	private void put( int cell ){
		Hero hero = Dungeon.hero;
		hero.interrupt();
		hero.pos = cell;
		hero.sprite.place( cell );
	}

	private void lookFrom(){
		Dungeon.observe();
		GameScene.updateFog();
		Camera.main.snapTo( Dungeon.hero.sprite.center() );
	}

	private static final String MOTHER = "mother", GIRL = "girl", MEDIC = "medic2";

	//the girl's, taken in by the men in white; in the ward from the day the doctor works there
	private static ShelterPerson mother(){
		return ShelterPerson.of( MOTHER, WARD, false );
	}

	private ShelterPerson one( String who ){
		for (Mob m : mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).who().equals( who )) return (ShelterPerson) m;
		return null;
	}

	private void move( ShelterPerson who, int cell ){
		who.pos = cell;
		if (who.sprite != null) who.sprite.place( cell );
	}

	//the other has said what he wanted and is in the headquarters; the first time and that evening
	public void doctorTold(){
		boolean evening = doctor == DOC_KNOWS;
		doctor = evening ? DOC_MOTHER : DOC_RECORDS;
		ShelterPerson medic = one( MEDIC );
		if (medic != null){
			medic.saying( evening ? "medic2_sign" : "medic2_busy" );
			move( medic, HQ );
		}
		Dungeon.observe();
		GameScene.updateFog();
	}

	//while it is dark
	public void doctorEvening(){
		ShelterPerson medic = one( MEDIC );
		if (medic != null) move( medic, OUTSIDE );
		put( AT_DESK );
		Arrays.fill( visited, true );
		lookFrom();
	}

	public void doctorAsked(){
		doctor = DOC_GIRL;
		one( MOTHER ).saying( "mother_asked" );
	}

	public void doctorPassedOn(){
		doctor = DOC_PASSED_ON;
		one( GIRL ).saying( "girl_told" );
		one( MOTHER ).saying( "mother_told" );
	}

	//spoken to (ShelterPerson.interact): is it their turn in the story?
	public boolean hasTurn( Char ch ){
		if (!(ch instanceof ShelterPerson)) return false;
		String who = ((ShelterPerson) ch).who();
		return doctor == DOC_MOTHER && who.equals( MOTHER ) || doctor == DOC_GIRL && who.equals( GIRL );
	}

	public void playTurn(){
		Game.scene().add( new DoctorStory( this, doctor == DOC_MOTHER ? DoctorStory.Part.MOTHER : DoctorStory.Part.GIRL ) );
	}

	public void doctorRead(){
		doctor = DOC_BLOOD;
	}

	public void doctorTested(){
		doctor = DOC_KNOWS;
	}

	//--- the night he leaves. In the corridor they talk; then the soldier looks for him in the canteen, the others go to the ward

	private static final String CLEANER = "cleaner", YARD_SOLDIER = "soldier_yard";
	//beside the clinic's door, out of sight of the corridor
	private static final int LISTENING = cellOf( 43, 12 );
	private static final int GATE_L = 50, GATE_R = 53, TRUCK_X = 51, TRUCK_Y = 2;
	private static final int HIDING = cellOf( 48, 7 ), STONES = cellOf( 49, 7 ), STONE_COUNT = 3;

	private boolean gateOpen(){
		return doctor >= DOC_PASSED_ON;
	}

	private static boolean isYardDoor( int cell ){
		return cell / W == 8 && (cell % W == 47 || cell % W == 48);
	}

	private void set( String who, int cell ){
		ShelterPerson p = one( who );
		if (p != null) move( p, cell );
	}

	private ShelterPerson saying( String line ){
		for (Mob m : mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).isSaying( line )) return (ShelterPerson) m;
		return null;
	}

	//while it is dark
	public void doctorNight(){
		lay();
		//to the right of the door, where he hears them and does not see them
		set( MEDIC, cellOf( 47, 10 ) );
		set( "medic", cellOf( 48, 10 ) );
		gone( CLEANER );
		ShelterPerson soldier = saying( "soldier_doctor" );
		if (soldier != null) move( soldier, cellOf( 48, 9 ) );
		put( LISTENING );
		lookFrom();
	}

	public void doctorHeard(){
		doctor = DOC_PAPERS;
		set( MEDIC, cellOf( 56, 15 ) );
		set( "medic", cellOf( 58, 15 ) );
		ShelterPerson soldier = saying( "soldier_doctor" );
		if (soldier != null) move( soldier, cellOf( 36, 12 ) );
		Dungeon.observe();
		GameScene.updateFog();
	}

	public void doctorTookPapers(){
		doctor = DOC_LEAVE;
	}

	//where he may go meanwhile: they are after him on both sides
	private boolean nightStep( Hero hero, int step ){
		int x = step % W, y = step / W;
		String no = null;
		if (doctor >= DOC_YARD) {
			if (y >= 8) no = "doc_not_in";
		} else if (isYardDoor( step )) {
			if (doctor == DOC_LEAVE) {
				hero.interrupt();
				Game.scene().add( new DoctorStory( this, DoctorStory.Part.LEAVE ) );
				return false;
			}
			no = "doc_not_yet";
		}
		else if (y < 11 && x < 43) no = "doc_not_west";
		else if (y < 11 && x > 48) no = "doc_not_east";
		if (no == null) return true;
		StreetLevel.say( hero, Messages.get( ShelterLevel.class, no ) );
		return false;
	}

	//a soldier waits by the truck, his back to the door he comes out of
	public void yardReady(){
		if (saying( YARD_SOLDIER ) == null) GameScene.add( ShelterPerson.of( ShelterPerson.SOLDIER, BY_TRUCK, false ).saying( YARD_SOLDIER ) );
		ShelterPerson soldier = saying( YARD_SOLDIER );
		if (soldier.sprite != null) soldier.sprite.turnTo( soldier.pos, soldier.pos + 1 );
		soldierDir = 1;
		stones();
	}

	//she is brought out by the ward's own door
	public void motherOut(){
		set( MOTHER, cellOf( 60, 7 ) );
		set( "medic", cellOf( 60, 8 ) );
	}

	//the stones back in their corner, as many as he has not got on him
	private void stones(){
		//(not heap.destroy(): it clears Dungeon.level, which is not yet this one while a save is being read)
		for (Heap heap : heaps.valueList()){
			if (!(heap.peek() instanceof Pebble)) continue;
			heaps.remove( heap.pos );
			if (heap.sprite != null) heap.sprite.kill();
		}
		int more = STONE_COUNT - stonesOn( Dungeon.hero );
		if (more > 0) drop( new Pebble().quantity( more ), STONES );
	}

	private static int stonesOn( Hero hero ){
		Pebble p = hero == null ? null : hero.belongings.getItem( Pebble.class );
		return p == null ? 0 : p.quantity();
	}

	public void motherAboard(){
		gone( MOTHER );
		gone( "medic" );
	}

	private void gone( String who ){
		ShelterPerson p = one( who );
		if (p == null) return;
		p.destroy();
		if (p.sprite != null) p.sprite.killAndErase();
	}

	//0: it stands where it always has; then the seconds since it started
	private float truckAway = 0;
	private static final float TRUCK_TIME = 3.2f;

	public void truckGoes(){
		truckAway = 0.001f;
	}

	public boolean truckGone(){
		return truckAway >= TRUCK_TIME;
	}

	//from here on he is on his own
	public void yardBegins(){
		doctor = DOC_YARD;
		truckAway = TRUCK_TIME;
		lay();
		buildFlagMaps();
		cleanWalls();
		onGuard();
		Dungeon.observe();
		GameScene.updateFog();
	}

	//seen: from behind the crates once more
	public void yardAgain(){
		put( HIDING );
		ShelterPerson soldier = saying( YARD_SOLDIER );
		if (soldier != null){
			move( soldier, GUARDING );
			if (soldier.sprite != null) soldier.sprite.hideEmo();
		}
		onGuard();
		stones();
		lookFrom();
	}

	public void doctorOut(){
		doctor = DOC_OUT;
		ShelterPerson soldier = saying( YARD_SOLDIER );
		if (soldier != null){
			soldier.destroy();
			if (soldier.sprite != null) soldier.sprite.killAndErase();
		}
		beforeTransition();
		InterlevelScene.curTransition = new LevelTransition( this, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				AlleyLevel.DEPTH, AlleyLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE );
		InterlevelScene.plain = true;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}


	private static final int BY_TRUCK = cellOf( 53, 4 ), GUARDING = cellOf( 52, 2 ), NEAR = 2;
	//turns: before he looks the other way at the gate; at the stone, before he looks the other way and before he goes back
	private static final int LOOKS = 3, SEARCHES = 5, GIVES_UP = 7;
	private static final int GUARDS = 0, GOES = 1, SEARCHING = 2, RETURNS = 3;
	private int soldierDir = -1, soldierDoes = GUARDS, soldierTurns = 0, soldierGoal = GUARDING;

	//the way he is turned is all the player has to go by
	private void face(){
		ShelterPerson soldier = saying( YARD_SOLDIER );
		if (soldier != null && soldier.sprite != null) soldier.sprite.turnTo( soldier.pos, soldier.pos + soldierDir );
	}

	private void onGuard(){
		soldierDir = -1;
		soldierDoes = GUARDS;
		soldierTurns = 0;
	}

	private boolean sees( ShelterPerson soldier, int cell ){
		if (distance( soldier.pos, cell ) <= NEAR) return true;
		int dx = cell % W - soldier.pos % W, dy = cell / W - soldier.pos / W, steps = Math.max( Math.abs( dx ), Math.abs( dy ) );
		if (dx * soldierDir <= 0) return false;
		//crates and the like between them
		for (int i = 1; i < steps; i++) if (map[cellOf( Math.round( soldier.pos % W + dx * i / (float) steps ), Math.round( soldier.pos / W + dy * i / (float) steps ) )] == Terrain.STATUE) return false;
		return true;
	}

	//a stone fell where he can hear it (Tactics.landed)
	public void heard( ShelterPerson who, int at ){
		if (doctor != DOC_YARD || !who.isSaying( YARD_SOLDIER ) || InputHold.on()) return;
		//(he does not leave the yard)
		soldierGoal = cellOf( Math.max( 47, at % W ), Math.min( 7, Math.max( 1, at / W ) ) );
		soldierDoes = GOES;
		soldierTurns = 0;
		if (soldierGoal % W != who.pos % W) soldierDir = soldierGoal % W < who.pos % W ? -1 : 1;
		if (who.sprite == null) return;
		who.sprite.showInvestigate();
		who.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( ShelterPerson.class, "soldier_heard" ) );
	}

	private void soldierTurn( ShelterPerson who ){
		switch (soldierDoes){
			case GUARDS:
				if (++soldierTurns < LOOKS) return;
				soldierDir = -soldierDir;
				soldierTurns = 0;
				return;
			case SEARCHING:
				if (++soldierTurns == SEARCHES) soldierDir = -soldierDir;
				if (soldierTurns < GIVES_UP) return;
				soldierDoes = RETURNS;
				if (who.sprite != null) who.sprite.hideEmo();
				return;
		}
		int to = soldierDoes == GOES ? soldierGoal : GUARDING;
		int step = who.pos == to ? -1 : PathFinder.getStep( who.pos, to, passable );
		if (step >= 0 && Actor.findChar( step ) == null){
			if (step % W != who.pos % W) soldierDir = step % W < who.pos % W ? -1 : 1;
			who.stepTo( step );
			if (who.pos != to) return;
		}
		if (soldierDoes == GOES){
			soldierDoes = SEARCHING;
			soldierTurns = 0;
		} else if (who.pos == GUARDING) onGuard();
	}

	//on a narrow screen he would see no farther than the soldier: the middle of the yard
	@Override
	public com.watabou.utils.PointF aimView() {
		return doctor == DOC_YARD && Camera.main.width < 15 * 16 ? new com.watabou.utils.PointF( 52.3f * 16, 4.2f * 16 ) : null;
	}

	//a turn of anybody's in here (ShelterPerson.act)
	public void turnOf( ShelterPerson who ){
		if (doctor != DOC_YARD || !who.isSaying( YARD_SOLDIER ) || InputHold.on()){
			who.stepTo( guardCell( who ) );
			return;
		}
		Hero hero = Dungeon.hero;
		//(he has just stepped into it)
		if (!sees( who, hero.pos )){
			soldierTurn( who );
			if (!sees( who, hero.pos )) return;
		}
		hero.interrupt();
		Game.scene().add( new DoctorStory( this, DoctorStory.Part.CAUGHT ) );
	}

	private static class Yard extends Group {
		private static final int X = 49 * 16, TOP = 20;
		private final Image ground, truck;

		Yard(){
			ground = new Image( YARD_OPEN );
			ground.x = X;
			add( ground );
			truck = new Image( TRUCK );
			truck.x = TRUCK_X * 16 - 1;
			truck.y = TOP;
			add( truck );
			look();
		}

		private void look(){
			ShelterLevel level = Dungeon.level instanceof ShelterLevel ? (ShelterLevel) Dungeon.level : null;
			visible = level != null && level.gateOpen();
			if (!visible) return;
			truck.visible = level.doctor < DOC_YARD && !level.truckGone();
			if (!truck.visible) return;
			//slowly at first. Nothing of it is seen beyond the picture's edge
			float y = TOP - 11f * level.truckAway * level.truckAway;
			int cut = (int) Math.min( truck.texture.height - 1, Math.max( 0, -y ) );
			truck.frame( 0, cut, truck.texture.width, truck.texture.height - cut );
			truck.y = y + cut;
		}

		@Override
		public void update() {
			super.update();
			if (Dungeon.level instanceof ShelterLevel){
				ShelterLevel level = (ShelterLevel) Dungeon.level;
				if (level.truckAway > 0 && level.truckAway < TRUCK_TIME) level.truckAway += Game.elapsed;
				if (level.doctor == DOC_YARD && !InputHold.on()) level.face();
			}
			look();
		}
	}

	//--- what he is to go up to and use, one thing at a time (Hero.actUseLift); the mark hangs over it

	public boolean isSpot( int cell ){
		//(a scene walks him about by the same orders as a tap: it must not begin another one)
		if (InputHold.on()) return false;
		return isBed( cell )
				|| (doctor == DOC_RECORDS || doctor == DOC_PAPERS) && (cell == DESK || cell == DESK + 1)
				|| doctor == DOC_LEAVE && isYardDoor( cell )
				//(DOC_OUT: saved when there was nothing beyond it yet)
				|| doctor >= DOC_YARD && cell / W == 0 && cell % W >= GATE_L && cell % W <= GATE_R
				|| doctor == DOC_BLOOD && cell == CART;
	}

	public void use( Hero hero, int cell ){
		if (isBed( cell )) lieDown( hero );
		else if (isSpot( cell )) Game.scene().add( new DoctorStory( this, doctor == DOC_RECORDS ? DoctorStory.Part.RECORDS
				: doctor == DOC_BLOOD ? DoctorStory.Part.BLOOD
				: doctor == DOC_PAPERS ? DoctorStory.Part.PAPERS
				: doctor == DOC_LEAVE ? DoctorStory.Part.LEAVE : DoctorStory.Part.OUT ) );
	}

	//in pixels: the middle of it and its upper edge
	private int[] markAt(){
		int s = DungeonTilemap.SIZE;
		if (isBed( BED )) return new int[]{ BED % W * s + s / 2, BED / W * s };
		if (doctor == DOC_LEAVE) return new int[]{ 48 * s, 8 * s - 2 };
		if (doctor == DOC_YARD && heaps.get( STONES ) != null && stonesOn( Dungeon.hero ) == 0) return new int[]{ STONES % W * s + s / 2, STONES / W * s - 2 };
		if (doctor >= DOC_YARD) return new int[]{ 52 * s, s + 6 };
		if (doctor == DOC_RECORDS || doctor == DOC_PAPERS) return new int[]{ (DESK % W + 1) * s, DESK / W * s - 8 };
		if (doctor == DOC_BLOOD) return new int[]{ CART % W * s + s / 2, CART / W * s - 4 };
		for (Mob m : mobs) if (hasTurn( m )) return new int[]{ m.pos % W * s + s / 2, m.pos / W * s - 4 };
		return null;
	}

	//the original's own "!", nodding a little, as over the drawer at home
	private static class Mark extends Image {
		private float t = 0;

		Mark(){
			copy( Icons.get( Icons.ALERT ) );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			int[] at = Dungeon.level instanceof ShelterLevel && !InputHold.on() ? ((ShelterLevel) Dungeon.level).markAt() : null;
			visible = at != null;
			if (!visible) return;
			t += Game.elapsed;
			x = at[0] - width() / 2f;
			y = at[1] - height() - 1 - Math.abs( (float) Math.sin( t * 4 ) ) * 2;
		}
	}

	@Override
	protected void createMobs() {
		for (ShelterPerson p : people()) mobs.add( p );
	}

	//--- coming in: he is registered and hands in what he can shoot with (ShelterArrival). The soldiers keep it here

	private boolean arrived = false;
	private final ArrayList<Item> locker = new ArrayList<>();
	private static final String ARRIVED = "arrived", LOCKER = "locker", RESTED = "rested", DOCTOR = "doctor", SOLDIER_DIR = "torch_dir",
			SOLDIER_DOES = "soldier_does", SOLDIER_TURNS = "torch_turns", SOLDIER_GOAL = "torch_goal";

	public void arrived(){
		arrived = true;
	}

	//out of his hands or his bag, into the soldiers' keeping
	public void handIn( Item item ){
		Hero hero = Dungeon.hero;
		int slot = hero.belongings.gunSlot( item );
		if (slot >= 0){
			hero.belongings.takeGun( slot );
			Dungeon.quickslot.clearItem( item );
			Item.updateQuickslot();
		} else {
			item.detachAll( hero.belongings.backpack );
		}
		locker.add( item );
		if (hero.sprite != null) hero.sprite.idle();
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ARRIVED, arrived );
		bundle.put( RESTED, rested );
		bundle.put( LOCKER, locker );
		bundle.put( DOCTOR, doctor );
		bundle.put( SOLDIER_DIR, soldierDir );
		bundle.put( SOLDIER_DOES, soldierDoes );
		bundle.put( SOLDIER_TURNS, soldierTurns );
		bundle.put( SOLDIER_GOAL, soldierGoal );
	}

	//a shelter saved before there was anybody in it
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		doctor = bundle.getInt( DOCTOR );
		soldierDir = bundle.contains( SOLDIER_DIR ) ? bundle.getInt( SOLDIER_DIR ) : -1;
		soldierDoes = bundle.getInt( SOLDIER_DOES );
		soldierTurns = bundle.getInt( SOLDIER_TURNS );
		soldierGoal = bundle.getInt( SOLDIER_GOAL );
		truckAway = doctor >= DOC_YARD ? TRUCK_TIME : 0;
		lay();
		buildFlagMaps();
		cleanWalls();
		//saved while the soldier still had a torch
		if (doctor == DOC_YARD && !bundle.contains( SOLDIER_DOES )){
			if (saying( YARD_SOLDIER ) != null) saying( YARD_SOLDIER ).pos = GUARDING;
			if (Dungeon.hero != null) Dungeon.hero.pos = HIDING;
			onGuard();
			stones();
		}
		arrived = bundle.getBoolean( ARRIVED );
		rested = bundle.getBoolean( RESTED );
		//saved before there was anybody in the ward
		if (doctor != DOC_NOT_YET && doctor < DOC_YARD && one( MOTHER ) == null) mobs.add( mother() );
		//.. or the soldier knew the doctor
		if (doctor != DOC_NOT_YET) for (Mob m : mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).isSaying( "soldier_hall" )) ((ShelterPerson) m).saying( "soldier_doctor" );
		//.. or while he was still there at night
		if (doctor >= DOC_PAPERS && one( CLEANER ) != null) mobs.remove( one( CLEANER ) );
		locker.clear();
		if (bundle.contains( LOCKER )) for (Bundlable b : bundle.getCollection( LOCKER )) locker.add( (Item) b );
		//saved before the soldier stood in the doorway
		if (!rested && guard() == null) for (Mob m : mobs){
			if (!(m instanceof ShelterPerson) || !((ShelterPerson) m).isSaying( "soldier_hall" )) continue;
			((ShelterPerson) m).saying( GUARD );
			m.pos = Dungeon.hero != null && Dungeon.hero.pos == GATE ? GATE_2 : GATE;
		}
		for (Mob m : mobs) if (m instanceof ShelterPerson) return;
		for (ShelterPerson p : people()) if (Dungeon.hero == null || Dungeon.hero.pos != p.pos) mobs.add( p );
	}

	//no monsters in here; a new level: no grenade from before is burning, no sound heard
	@Override
	public Actor addRespawner() {
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		return null;
	}
}
