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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PrintlaneStory;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;

public class PrintlaneLevel extends Level {

	public static final String GROUND = "environment/printlane_ground.png", OVER = "environment/printlane_over.png";

	//where it is: Dungeon.newLevel (see ShelterLevel.DEPTH). Not 10 or 11: the first is a boss's depth, the second a shop's
	public static final int DEPTH = 12, BRANCH = 2;

	private static final int W = 28, H = 22;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
		viewDistance = 16;
	}

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, OVER, ShelterPersonSprite.sheet( MAN ) };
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
		return PrintlaneData.LAYOUT[cell / W].charAt( cell % W );
	}

	@Override
	public String thingAt( int cell ){
		char k = PrintlaneData.INFO[cell / W].charAt( cell % W );
		return k == ' ' ? null : PrintlaneData.KEYS[PrintlaneData.CODES.indexOf( k )];
	}

	private static final int ARRIVE = cellOf( 6, 20 ), MAN_ARRIVES = cellOf( 6, 18 );

	@Override
	protected boolean build() {
		setSize( W, H );
		lay();
		transitions.add( new LevelTransition( this, ARRIVE, LevelTransition.Type.REGULAR_ENTRANCE,
				BacklaneLevel.DEPTH, BacklaneLevel.BRANCH, LevelTransition.Type.REGULAR_EXIT ) );
		//a new game without the tutorial: he is in there already
		if (Dungeon.skipTutorial){
			story = INSIDE;
			skipped = true;
		}
		Dungeon.skipTutorial = false;
		return true;
	}

	//(again for every one loaded: one saved before the drawing changed then has the new one)
	private void lay(){
		int[] info = new int[W * H];
		for (int i = 0; i < W * H; i++){
			char c = kindAt( i );
			map[i] = c == '#' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
			info[i] = PrintlaneInfo.index( thingAt( i ) );
			if (c == '#') visited[i] = true;
		}
		customTiles.clear();
		customTiles.add( new PrintlaneInfo( W, H, info ) );
	}

	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		return false;
	}

	//where the alley leaves the map: seen, not walked on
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

	//the houses are seen whole, as on the street
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero) return;
		for (int i = 0; i < W * H; i++){
			if (kindAt( i ) == '#') fieldOfView[i] = visited[i] = true;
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

	//--- the story (PrintlaneStory): they come to the print shop; they are in the hideout

	private static final int COMES = 0, INSIDE = 1;
	private int story = COMES;
	private boolean skipped = false;

	public static final String MAN = BacklaneLevel.MAN;

	private void takeMan(){
		for (Mob m : new ArrayList<>( mobs )) if (m instanceof ShelterPerson){
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}
	}

	//the beginning of the scene, also of one left in the middle
	public void begins(){
		takeMan();
		Hero hero = Dungeon.hero;
		hero.interrupt();
		hero.pos = ARRIVE;
		hero.sprite.place( ARRIVE );
		GameScene.add( ShelterPerson.of( MAN, MAN_ARRIVES, false ) );
		Dungeon.observe();
		GameScene.updateFog();
	}

	//the tutorial is over
	public void inside(){
		story = INSIDE;
		SPDSettings.tutorialDone( true );
		//(what he would have been given on the way)
		if (skipped) BacklaneLevel.kit( Dungeon.hero );
		skipped = false;
		takeMan();
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( GROUND ) );
		g.add( new com.shatteredpixel.shatteredpixeldungeon.scenes.TacticsOverlay() );
		g.add( new Gizmo(){
			@Override
			public void update() {
				if (Dungeon.hero == null || Dungeon.hero.sprite == null) return;
				killAndErase();
				Game.scene().add( new PrintlaneStory( PrintlaneLevel.this, story == COMES ? PrintlaneStory.Part.COME : PrintlaneStory.Part.END ) );
			}
		} );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		for (int[] o : PrintlaneData.OVER) GameScene.effectOverFog( new BacklaneLevel.OverPiece( this, OVER, o ) );
		return g;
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

	private static final String STORY = "story", SKIPPED = "skipped";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STORY, story );
		bundle.put( SKIPPED, skipped );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		story = bundle.getInt( STORY );
		skipped = bundle.getBoolean( SKIPPED );
		lay();
		buildFlagMaps();
		cleanWalls();
	}
}
