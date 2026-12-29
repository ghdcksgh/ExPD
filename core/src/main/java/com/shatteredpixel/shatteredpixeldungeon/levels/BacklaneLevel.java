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
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Mag365;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.P365;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.BacklaneStory;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TacticsOverlay;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class BacklaneLevel extends Level {

	public static final String GROUND = "environment/backlane_ground.png", OVER = "environment/backlane_over.png";

	//where it is: Dungeon.newLevel (see ShelterLevel.DEPTH)
	public static final int DEPTH = 9, BRANCH = 2;

	private static final int W = 46, H = 30;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
		viewDistance = 16;
	}

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, OVER, "sprites/mutant.png", ShelterPersonSprite.sheet( MAN ) };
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
		return new float[]{ 1f, 0f, 0f };
	}

	@Override
	public String stepSound( int cell ) {
		return stepOn( Assets.Sounds.STEP_CONCRETE );
	}

	public static int cellOf( int x, int y ){
		return x + W * y;
	}

	private static char kindAt( int cell ){
		return BacklaneData.LAYOUT[cell / W].charAt( cell % W );
	}

	@Override
	public String thingAt( int cell ){
		char k = BacklaneData.INFO[cell / W].charAt( cell % W );
		return k == ' ' ? null : BacklaneData.KEYS[BacklaneData.CODES.indexOf( k )];
	}

	private static final int ARRIVE = cellOf( 5, 22 ), MAN_ARRIVES = cellOf( 4, 22 );

	@Override
	protected boolean build() {
		setSize( W, H );
		lay();
		transitions.add( new LevelTransition( this, ARRIVE, LevelTransition.Type.REGULAR_ENTRANCE,
				AlleyLevel.DEPTH, AlleyLevel.BRANCH, LevelTransition.Type.REGULAR_EXIT ) );
		return true;
	}

	//(again for every one loaded: one saved before the drawing changed then has the new one)
	private void lay(){
		int[] info = new int[W * H];
		for (int i = 0; i < W * H; i++){
			char c = kindAt( i );
			map[i] = c == '#' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
			info[i] = BacklaneInfo.index( thingAt( i ) );
			if (c == '#') visited[i] = true;
		}
		customTiles.clear();
		customTiles.add( new BacklaneInfo( W, H, info ) );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		return false;
	}

	//the road, and where the alleys leave the map: seen, not walked on
	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		for (int i = 0; i < W * H; i++){
			if (kindAt( i ) == '~') passable[i] = avoid[i] = false;
		}
	}

	@Override
	public void cleanWalls() {
		super.cleanWalls();
		Arrays.fill( discoverable, true );
	}

	//the houses are seen whole, as on the street. The alleys are not, before one stands at their corner
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero) return;
		for (int i = 0; i < W * H; i++){
			if (kindAt( i ) == '#' || i % W <= 2) fieldOfView[i] = visited[i] = true;
		}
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

	//--- the story (BacklaneStory): they walk and are surrounded; he has the pistol and knows what he can do; they are out of it and go on

	private static final int COMES = 0, FIGHTS = 1, LEAVES = 2;
	private int story = COMES;

	public static final String MAN = AlleyLevel.MAN;
	//how much the man shakes from his first shots on (ShelterPersonSprite.tremble)
	public static final float SHAKES = 0.7f;
	public static final int CORNER = cellOf( 31, 11 ), BY_CORNER = cellOf( 31, 12 );
	public static final int HERE = cellOf( 27, 11 ), BESIDE = cellOf( 27, 12 );
	public static final int[] STAND = { cellOf( 32, 11 ), cellOf( 21, 11 ), cellOf( 34, 12 ) };
	//the ways they come: the first and the third out of the north alley, the second out of the south one, behind them
	public static final int[][] WAYS = {
			{ 33, 9, 33, 10, 33, 11, 32, 11 },
			{ 22, 16, 22, 15, 22, 14, 22, 13, 22, 12, 21, 11 },
			{ 34, 7, 34, 8, 34, 9, 34, 10, 34, 11, 34, 12 } };

	private ShelterPerson man(){
		for (Mob m : mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).who().equals( MAN )) return (ShelterPerson) m;
		return null;
	}

	public ArrayList<Mutant> mutants(){
		ArrayList<Mutant> all = new ArrayList<>();
		for (Mob m : mobs) if (m instanceof Mutant && m.isAlive()) all.add( (Mutant) m );
		return all;
	}

	private void take( Mob m ){
		if (m == null) return;
		m.destroy();
		if (m.sprite != null) m.sprite.killAndErase();
	}

	//the beginning of the scene, also of one left in the middle: nobody there but the two
	public void begins(){
		for (Mutant m : mutants()) take( m );
		take( man() );
		Hero hero = Dungeon.hero;
		Buff.detach( hero, Hush.class );
		if (handed) hero.belongings.takeGun( Belongings.HOLSTER );
		handed = false;
		hero.interrupt();
		hero.pos = ARRIVE;
		hero.sprite.place( ARRIVE );
		GameScene.add( ShelterPerson.of( MAN, MAN_ARRIVES, false ) );
		Dungeon.observe();
		GameScene.updateFog();
	}

	//the i-th of the three comes on, at the start of its way
	public Mutant comes( int i ){
		Mutant m = Mutant.at( cellOf( WAYS[i][0], WAYS[i][1] ), i );
		GameScene.add( m );
		return m;
	}

	private boolean handed = false, spare = false;

	//the man's pistol, two rounds short, into his hand
	public void handOver( Hero hero ){
		if (handed || hero.belongings.guns[Belongings.HOLSTER] != null) return;
		handed = true;
		givePistol( hero );
	}

	private static void givePistol( Hero hero ){
		P365 pistol = new P365();
		pistol.identify();
		pistol.loadedWith( new Mag365().with( 8 ) );
		hero.belongings.putGun( Belongings.HOLSTER, pistol );
		hero.belongings.inHand = Belongings.HOLSTER;
	}

	//what he has with him from here on: the pistol, the man's other magazine, and the ability
	public void equip( Hero hero ){
		Buff.affect( hero, Hush.class );
		handOver( hero );
		if (spare) return;
		spare = true;
		giveMagazine( hero );
	}

	private static void giveMagazine( Hero hero ){
		Mag365 more = new Mag365();
		more.full().identify();
		if (!more.collect( hero.belongings.backpack )) Dungeon.level.drop( more, hero.pos );
	}

	//the same for one who has left all this out (PrintlaneLevel.inside)
	public static void kit( Hero hero ){
		Buff.affect( hero, Hush.class );
		if (hero.belongings.guns[Belongings.HOLSTER] == null) givePistol( hero );
		giveMagazine( hero );
	}

	//from here on he is on his own: what comes now can be come back to
	public void fights(){
		story = FIGHTS;
		equip( Dungeon.hero );
		for (Mutant m : mutants()) m.hunt( Dungeon.hero.pos );
		keepMoment();
	}

	private boolean quiet = false, warned = false;
	private int more = 0;
	private static final int FIRST_MORE = 2, THEN_MORE = 1, MOST_MORE = 4;
	//deep enough in the side alleys not to be seen from the lane
	private static final int[][] OUT_OF = { { 33, 7 }, { 34, 7 }, { 22, 15 }, { 23, 15 }, { 33, 5 }, { 34, 5 }, { 22, 17 }, { 23, 17 }, { 14, 16 }, { 15, 16 }, { 33, 3 }, { 34, 3 }, { 22, 20 }, { 23, 20 } };

	public void shotFired( boolean hushed ){
		if (story != FIGHTS) return;
		if (hushed){
			quiet = true;
			return;
		}
		if (more == 0) GLog.w( Messages.get( this, "more" ) );
		int now = Math.min( more == 0 ? FIRST_MORE : THEN_MORE, MOST_MORE - more );
		for (int[] at : OUT_OF){
			int cell = cellOf( at[0], at[1] );
			if (now <= 0) break;
			if (heroFOV[cell] || Actor.findChar( cell ) != null || distance( cell, Dungeon.hero.pos ) < 4) continue;
			Mutant m = Mutant.at( cell, Random.Int( 3 ) );
			GameScene.add( m );
			//(a shot tells them where he is, Mutant.certain: so many that he falls)
			m.hearShot( Dungeon.hero.pos );
			more++;
			now--;
		}
	}

	private static final int HEARS_AGAIN = 10;

	//Hush: over. Those near hear the two of them again
	public void soundIsBack(){
		if (story != FIGHTS) return;
		for (Mutant m : mutants()) if (distance( m.pos, Dungeon.hero.pos ) <= HEARS_AGAIN) m.hunt( Dungeon.hero.pos );
	}

	//a turn of the man's (ShelterPerson.act): he keeps beside the hero, never before him
	public void turnOf( ShelterPerson who ){
		if (story != FIGHTS || InputHold.on()) return;
		Hero hero = Dungeon.hero;
		for (int k = 0; k < 2; k++){
			int best = -1, cost = Integer.MAX_VALUE;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = hero.pos + n;
				if (!passable[c] || Actor.findChar( c ) != null && c != who.pos) continue;
				int d = distance( who.pos, c ) * 2 + (c % W > hero.pos % W ? 3 : 0);
				if (d < cost){
					cost = d;
					best = c;
				}
			}
			if (best == -1 || best == who.pos) break;
			int step = Dungeon.findStep( who, best, passable, passable, true );
			if (step == -1) break;
			who.stepTo( step );
			//(only the one who has fallen behind takes a second one)
			if (distance( who.pos, hero.pos ) <= 1) break;
		}
		atEnd();
	}

	private static boolean byEnd( int cell ){
		return cell % W >= 42 && cell / W >= 11 && cell / W <= 12;
	}

	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch == Dungeon.hero) atEnd();
	}

	//where the alley goes on to the next one. Not with one of them after him: it would find the hideout
	private void atEnd(){
		Hero hero = Dungeon.hero;
		if (story != FIGHTS || InputHold.on() || !hero.isAlive()) return;
		if (!byEnd( hero.pos )){
			warned = false;
			return;
		}
		for (Mutant m : mutants()) if (m.chasing()){
			if (!warned) GLog.w( Messages.get( this, "followed" ) );
			warned = true;
			return;
		}
		story = LEAVES;
		hero.interrupt();
		Game.runOnRenderThread( () -> Game.scene().add( new BacklaneStory( this, BacklaneStory.Part.LEAVE ) ) );
	}

	//has he fired without a sound?
	public boolean firedQuietly(){
		return quiet;
	}

	//to the alley of the print shop
	public void onward(){
		equip( Dungeon.hero );
		Dungeon.hero.interrupt();
		beforeTransition();
		InterlevelScene.curTransition = new LevelTransition( this, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				PrintlaneLevel.DEPTH, PrintlaneLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE );
		InterlevelScene.plain = true;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}


	private boolean kept = false;
	private static boolean fell = false;
	private boolean falling = false;

	private static String keptFile( String what ){
		//(named as the level files are, so that they go when the game is deleted: Dungeon.deleteGame)
		return GamesInProgress.gameFolder( GamesInProgress.curSlot ) + "/depth_met_" + what + ".dat";
	}

	private static void copy( String from, String to ) throws IOException {
		FileUtils.bundleToFile( to, FileUtils.bundleFromFile( from ) );
	}

	private void keepMoment(){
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

	//Hero.die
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

	//---

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( GROUND ) );
		g.add( new TacticsOverlay() );
		//the man shakes for as long as they are in it, also in a game loaded or taken up again
		g.add( new Gizmo(){
			@Override
			public void update() {
				ShelterPerson man = story == FIGHTS ? man() : null;
				if (man != null && man.sprite != null) ((ShelterPersonSprite) man.sprite).tremble( SHAKES );
			}
		} );
		BacklaneStory.Part part = story == COMES ? BacklaneStory.Part.MEET : story == LEAVES ? BacklaneStory.Part.END : fell ? BacklaneStory.Part.AGAIN : null;
		fell = false;
		if (part != null) g.add( new Gizmo(){
			@Override
			public void update() {
				if (Dungeon.hero == null || Dungeon.hero.sprite == null) return;
				killAndErase();
				Game.scene().add( new BacklaneStory( BacklaneLevel.this, part ) );
			}
		} );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		for (int[] o : BacklaneData.OVER) GameScene.effectOverFog( new OverPiece( this, OVER, o ) );
		GameScene.effectOverFog( new Mark() );
		return g;
	}

	//what rises above a thing's own cells (as in the shelter): bright while the thing is in sight, dim once seen, not at all before
	static class OverPiece extends Image {
		private final Level level;
		private final int c0, c1, row;

		OverPiece( Level level, String tex, int[] o ){
			super( tex, o[4], o[5], o[2], o[3] );
			this.level = level;
			x = o[0];
			y = o[1];
			c0 = o[6];
			c1 = o[7];
			row = o[8];
		}

		@Override
		public void update() {
			super.update();
			if (Dungeon.level != level) return;
			int state = 0;
			for (int c = c0; c <= c1 && state < 2; c++){
				int cell = c + row * level.width();
				if (level.heroFOV[cell]) state = 2;
				else if (level.visited[cell]) state = 1;
			}
			visible = state > 0;
			if (visible) brightness( state == 2 ? 1f : 0.4f );
		}
	}

	//the "!" over the way out of the alley
	private static class Mark extends Image {
		private float t = 0;

		Mark(){
			copy( Icons.get( Icons.ALERT ) );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			visible = Dungeon.level instanceof BacklaneLevel && ((BacklaneLevel) Dungeon.level).story == FIGHTS && !InputHold.on();
			if (!visible) return;
			t += Game.elapsed;
			x = 44 * 16 + 8 - width() / 2f;
			y = 12 * 16 - height() - 1 - Math.abs( (float) Math.sin( t * 4 ) ) * 2;
		}
	}

	@Override
	protected void createItems() {
	}

	@Override
	protected void createMobs() {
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

	private static final String STORY = "story", QUIET = "quiet", MORE = "more", KEPT = "kept";

	private static final String HANDED = "handed", SPARE = "spare";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STORY, story );
		bundle.put( QUIET, quiet );
		bundle.put( MORE, more );
		bundle.put( KEPT, kept );
		bundle.put( HANDED, handed );
		bundle.put( SPARE, spare );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		story = bundle.getInt( STORY );
		quiet = bundle.getBoolean( QUIET );
		more = bundle.getInt( MORE );
		kept = bundle.getBoolean( KEPT );
		//(a save from before there were these)
		handed = bundle.contains( HANDED ) ? bundle.getBoolean( HANDED ) : story != COMES;
		spare = bundle.contains( SPARE ) ? bundle.getBoolean( SPARE ) : story != COMES;
		lay();
		buildFlagMaps();
		cleanWalls();
	}
}
