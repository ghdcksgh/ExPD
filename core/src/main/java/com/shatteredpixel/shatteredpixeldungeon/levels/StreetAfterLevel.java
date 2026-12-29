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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Pebble;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.P365;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Soldier;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGuide;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndPhone;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.ArrayList;

public class StreetAfterLevel extends StreetLevel {

	public static final String GROUND_AFTER = "environment/street_ground_after.png";
	public static final String OVER_AFTER = "environment/street_over_after.png";

	//the soldiers: right in front of the outer two doors, the middle two left as the way in
	private static final int GUARD_L = cellOf( DOOR_L, DOOR_Y + 1 ), GUARD_R = cellOf( DOOR_R, DOOR_Y + 1 );

	@Override protected String[] layoutRows(){ return StreetDataAfter.LAYOUT; }
	@Override protected String[] infoRows(){ return StreetDataAfter.INFO; }
	@Override protected String codes(){ return StreetDataAfter.CODES; }
	@Override protected String[] keys(){ return StreetDataAfter.KEYS; }
	@Override protected int[][] overPieces(){ return StreetDataAfter.OVER; }
	@Override protected String groundTex(){ return GROUND_AFTER; }
	@Override protected String overTex(){ return OVER_AFTER; }
	@Override protected StreetInfo newInfo( int[] info ){ return new StreetAfterInfo( 112, 64, info ); }

	@Override protected int brokenRow(){ return 56; }
	//the glass broken before he fell (StreetLevel.shardTaken)
	static int[] glassBefore = null;

	@Override
	public String[] pictures() {
		return new String[]{ GROUND_AFTER, OVER_AFTER, "sprites/mutant.png", "sprites/soldier.png" };
	}

	@Override
	protected void addTransitions() {
		if (glassBefore != null) brokenGlass( glassBefore );
		glassBefore = null;
		//where he woke: the way in to this level only (nothing to go back to)
		transitions.add( new LevelTransition( this, SHARD, LevelTransition.Type.REGULAR_ENTRANCE,
				2, 2, LevelTransition.Type.REGULAR_EXIT ) );
		//on: into the shelter (ShelterLevel), and there is no way back from it
		transitions.add( toShelter() );
	}

	private LevelTransition toShelter(){
		LevelTransition out = new LevelTransition( this, cellOf( DOOR_L, DOOR_Y ), LevelTransition.Type.REGULAR_EXIT,
				ShelterLevel.DEPTH, ShelterLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE );
		out.set( DOOR_L, DOOR_Y, DOOR_R, DOOR_Y );
		return out;
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) return false;
		if (transition.type == LevelTransition.Type.REGULAR_EXIT){
			if (locked) return false;
			beforeTransition();
			com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.curTransition = toShelter(); //(a street saved before there was a shelter still leads to the range)
			//through the dark straight into the scene at the desks (ShelterArrival)
			com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.plain = true;
			com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.mode = com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.Mode.DESCEND;
			Game.switchScene( com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene.class );
			return true;
		}
		return super.activateTransition( hero, transition );
	}

	private static final int FIRST = cellOf( 34, 37 ), BEHIND = cellOf( 51, 49 ), MIDDLE = cellOf( 62, 41 ), GATE = cellOf( 79, 36 );

	//the stones lie at the villa's corner, where the alley begins
	private static final int STONES = cellOf( 46, 41 );
	private static final int STONES_LOW = cellOf( 49, 56 );
	private static final int STONES_ROAD = cellOf( 47, 15 );

	//the schoolyard: no mutant goes in, or minds him in there
	public static boolean safe( int cell ){
		int x = cell % 112, y = cell / 112;
		return Dungeon.level instanceof StreetAfterLevel && x >= 80 && y >= 17 && y <= 48;
	}

	private ArrayList<Mob> mutants(){
		ArrayList<Mob> all = new ArrayList<>();
		all.add( Mutant.at( cellOf( 41, 29 ), 1 ).runPast( cellOf( 41, 36 ), cellOf( 42, 46 ), cellOf( 43, 57 ) ) );
		all.add( Mutant.at( FIRST, 2 ) );
		all.add( Mutant.at( BEHIND, 0 ).patrol( cellOf( 51, 43 ) ) );
		all.add( Mutant.at( MIDDLE, 1 ) );
		all.add( Mutant.at( GATE, 2 ) );
		all.add( Mutant.at( cellOf( 54, 35 ), 2 ) );
		all.add( Mutant.at( cellOf( 72, 34 ), 0 ) );
		all.add( Mutant.at( cellOf( 64, 13 ), 2 ).patrol( cellOf( 70, 13 ) ) );
		return all;
	}

	@Override
	protected void createItems() {
		drop( new Pebble().quantity( 5 ), STONES );
		drop( new Pebble().quantity( 5 ), STONES_LOW );
		drop( new Pebble().quantity( 5 ), STONES_ROAD );
	}

	@Override
	protected void createMobs() {
		for (int cell : new int[]{ GUARD_L, GUARD_R }){
			Soldier s = new Soldier();
			s.pos = cell;
			mobs.add( s );
		}
		mobs.addAll( mutants() );
	}

	//what he says to himself, and a line of help in the log, each once
	private boolean glimpsed = false, heardOne = false, stonesSeen = false, sawOne = false, shotHeard = false, blocked = false, atGate = false;
	private static final String GLIMPSED = "glimpsed", HEARD_ONE = "heard_one", STONES_SEEN = "stones_seen", SAW_ONE = "saw_one", SHOT_HEARD = "shot_heard", BLOCKED = "blocked", AT_GATE = "at_gate";

	private static void lesson( String key ){
		say( Dungeon.hero, Messages.get( StreetAfterLevel.class, key ) );
		GLog.i( Messages.get( StreetAfterLevel.class, key + "_hint" ) );
	}

	//what does not go with the mood of his lines, in a window of its own once the line has been read (WndGuide)
	private static void guide( String key, String film ){
		say( Dungeon.hero, Messages.get( StreetAfterLevel.class, key ) );
		WndGuide.after( film, 40 );
	}

	//Mutant: a cloud shows where one walks unseen
	public void heardOne( Mutant m ){
		if (heardOne || m.post() != BEHIND) return;
		heardOne = true;
		lesson( "heard" );
	}

	//Mutant: a shot of his brings one
	public void shotHeard( Mutant m ){
		//(the first is meant to be shot)
		if (shotHeard || m.post() == FIRST) return;
		shotHeard = true;
		GLog.w( Messages.get( StreetAfterLevel.class, "shot_hint" ) );
	}

	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero || Dungeon.level != this || c.sprite == null) return;
		for (Mob m : mobs){
			if (!(m instanceof Mutant) || !fieldOfView[m.pos]) continue;
			if (((Mutant) m).runsPast()){
				if (!glimpsed){
					glimpsed = true;
					say( Dungeon.hero, Messages.get( StreetAfterLevel.class, sawOne ? "glimpse_again" : "glimpse" ) );
				}
			} else if (!sawOne){
				sawOne = true;
				//only the first is far enough from the others to be shot unheard
				if (((Mutant) m).post() == FIRST) guide( "saw", "shoot" );
				else say( Dungeon.hero, Messages.get( StreetAfterLevel.class, "saw" ) );
			} else if (!blocked && ((Mutant) m).post() == MIDDLE){
				blocked = true;
				lesson( "blocked" );
			} else if (!atGate && ((Mutant) m).post() == GATE){
				atGate = true;
				lesson( "gate" );
			}
		}
		//(whichever he comes to first)
		for (int cell : new int[]{ STONES, STONES_LOW, STONES_ROAD }){
			if (!stonesSeen && fieldOfView[cell] && heaps.get( cell ) != null && distance( c.pos, cell ) <= 4){
				stonesSeen = true;
				guide( "stones", "stone" );
			}
		}
	}


	private static final int WAKE_ROUNDS = 20;
	private int found = 0;

	private static int rounds( Hero hero ){
		int n = 0;
		for (Item i : hero.belongings){
			if (i instanceof Ammo9) n += i.quantity();
			else if (i instanceof Magazine && ((Magazine) i).ammo() == Ammo9.class) n += ((Magazine) i).rounds;
			else if (i instanceof P365) n += ((P365) i).loaded();
		}
		return n;
	}

	private void refill( Hero hero ){
		int missing = WAKE_ROUNDS - rounds( hero );
		if (missing <= 0) return;
		Item more = new Ammo9().quantity( missing );
		//no room in the bag: by his feet
		if (!more.collect( hero.belongings.backpack )) drop( more, hero.pos );
		found += missing;
	}

	private boolean kept = false;
	private static final String KEPT = "kept";
	//he has just been put back: a line says so once the screen is there again
	private static boolean fell = false;

	private static String keptFile( String what ){
		//(named as the level files are, so that they go when the game is deleted: Dungeon.deleteGame)
		return GamesInProgress.gameFolder( GamesInProgress.curSlot ) + "/depth_woke_" + what + ".dat";
	}

	private void keepWaking(){
		kept = true;
		try {
			Dungeon.saveAll();
			copy( GamesInProgress.gameFile( GamesInProgress.curSlot ), keptFile( "game" ) );
			copy( GamesInProgress.depthFile( GamesInProgress.curSlot, Dungeon.depth, Dungeon.branch ), keptFile( "level" ) );
		} catch (IOException e){
			kept = false;
			ShatteredPixelDungeon.reportException( e );
		}
	}

	private static void copy( String from, String to ) throws IOException {
		FileUtils.bundleToFile( to, FileUtils.bundleFromFile( from ) );
	}

	//Hero.die: he falls, and after a moment the game goes on from there
	public boolean respawnHero( Hero hero ){
		if (!kept || !FileUtils.fileExists( keptFile( "game" ) ) || !FileUtils.fileExists( keptFile( "level" ) )) return false;
		if (falling) return true;
		falling = true;
		hero.HP = 0;
		hero.interrupt();
		Tactics.stopWatch();
		final int depth = Dungeon.depth, branch = Dungeon.branch;
		hero.sprite.die();
		hero.sprite.parent.add( new Gizmo(){
			private float t = 0;
			@Override
			public void update() {
				super.update();
				t += Game.elapsed;
				if (t < 1.6f) return;
				killAndErase();
				try {
					copy( keptFile( "game" ), GamesInProgress.gameFile( GamesInProgress.curSlot ) );
					copy( keptFile( "level" ), GamesInProgress.depthFile( GamesInProgress.curSlot, depth, branch ) );
				} catch (IOException e){
					ShatteredPixelDungeon.reportException( e );
				}
				fell = true;
				Tactics.forgetFacing();
				SoundCloud.clear();
				InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
				InterlevelScene.plain = true;
				Game.switchScene( InterlevelScene.class );
			}
		} );
		return true;
	}
	private boolean falling = false;

	//waking up: a moment after the screen comes back, he comes to and hears the sirens
	private boolean woke = false;
	private static final String WOKE = "woke";

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		//the sound clouds, what covers him, the angle he holds (as on the range)
		g.add( new com.shatteredpixel.shatteredpixeldungeon.scenes.TacticsOverlay() );
		if (!kept) g.add( new Gizmo(){
			@Override
			public void update() {
				super.update();
				//as soon as his turn has come, before he has done anything
				if (Dungeon.hero == null || Dungeon.hero.sprite == null || !Dungeon.hero.ready || !Dungeon.hero.isAlive()) return;
				killAndErase();
				refill( Dungeon.hero );
				keepWaking();
			}
		} );
		if (!woke) g.add( new Gizmo(){
			private float t = 0;
			@Override
			public void update() {
				super.update();
				if (Dungeon.hero == null || Dungeon.hero.sprite == null) return;
				//he can do nothing yet: not until the phone has been read and put away
				if (t == 0 && !InputHold.on() && !WndGuide.seen( "phone" )) Game.scene().add( new InputHold() );
				t += Game.elapsed;
				if (t < 0.9f || !kept) return;
				killAndErase();
				if (fell) GLog.w( Messages.get( StreetAfterLevel.class, "died" ) );
				fell = false;
				woke = true;
				say( Dungeon.hero, Messages.get( StreetAfterLevel.class, "wake" ) );
				GLog.i( Messages.get( StreetAfterLevel.class, "wake_hint" ) );
				//(a game saved aside before there was a refill)
				refill( Dungeon.hero );
				if (found > 0) GLog.i( Messages.get( StreetAfterLevel.class, "found_rounds", found ) );
				found = 0;
				//the magazines come empty: he should not find that out in front of the first one
				TestGun gun = Dungeon.hero.belongings.gunInHand();
				if (gun == null || gun.loaded() == 0) GLog.w( Messages.get( StreetAfterLevel.class, "load_hint" ) );
				//where to go: the message that came while he lay there
				WndGuide.after( "phone", () -> GameScene.show( new WndPhone() ) );
			}
		} );
		return g;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( WOKE, woke );
		bundle.put( KEPT, kept );
		bundle.put( GLIMPSED, glimpsed );
		bundle.put( HEARD_ONE, heardOne );
		bundle.put( STONES_SEEN, stonesSeen );
		bundle.put( SAW_ONE, sawOne );
		bundle.put( SHOT_HEARD, shotHeard );
		bundle.put( BLOCKED, blocked );
		bundle.put( AT_GATE, atGate );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		woke = bundle.getBoolean( WOKE );
		kept = bundle.getBoolean( KEPT );
		glimpsed = bundle.getBoolean( GLIMPSED );
		heardOne = bundle.getBoolean( HEARD_ONE );
		stonesSeen = bundle.getBoolean( STONES_SEEN );
		sawOne = bundle.getBoolean( SAW_ONE );
		shotHeard = bundle.getBoolean( SHOT_HEARD );
		blocked = bundle.getBoolean( BLOCKED );
		atGate = bundle.getBoolean( AT_GATE );
	}
}
