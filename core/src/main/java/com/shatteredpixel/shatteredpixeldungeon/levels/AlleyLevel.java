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
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlleyStory;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public class AlleyLevel extends Level {

	public static final String GROUND = "environment/alley_ground.png", OVER = "environment/alley_over.png";

	//where it is: Dungeon.newLevel (see ShelterLevel.DEPTH)
	public static final int DEPTH = 8, BRANCH = 2;

	private static final int W = 36, H = 20;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
		viewDistance = 16;
	}

	@Override
	public String[] pictures() {
		return new String[]{ GROUND, OVER, ShelterPersonSprite.sheet( ShelterPerson.SOLDIER ), ShelterPersonSprite.sheet( MAN ) };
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

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	private static char kindAt( int cell ){
		return AlleyData.LAYOUT[cell / W].charAt( cell % W );
	}

	@Override
	public String thingAt( int cell ){
		char k = AlleyData.INFO[cell / W].charAt( cell % W );
		return k == ' ' ? null : AlleyData.KEYS[AlleyData.CODES.indexOf( k )];
	}

	//out by the gate; the lane, the wall, the court behind it
	private static final int ARRIVE = cellOf( 8, 8 );

	@Override
	protected boolean build() {
		setSize( W, H );
		lay();
		LevelTransition in = new LevelTransition( this, ARRIVE, LevelTransition.Type.REGULAR_ENTRANCE,
				ShelterLevel.DEPTH, ShelterLevel.BRANCH, LevelTransition.Type.REGULAR_EXIT );
		transitions.add( in );
		return true;
	}

	//(again for every alley loaded: one saved before the drawing changed then has the new one)
	private void lay(){
		int[] info = new int[W * H];
		for (int i = 0; i < W * H; i++){
			char c = kindAt( i );
			map[i] = c == '#' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
			info[i] = AlleyInfo.index( thingAt( i ) );
			if (c == '#') visited[i] = true;
		}
		customTiles.clear();
		customTiles.add( new AlleyInfo( W, H, info ) );
	}

	//no way back in
	@Override
	public boolean activateTransition( Hero hero, LevelTransition transition ) {
		return false;
	}

	//the yard and the road: seen, not walked on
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

	//the houses round about are seen whole (as on the street), and so is the road at the end of the lane. The court is too dark to see into from
	// the lane: who hides there is seen by one who has come over the wall
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c != Dungeon.hero) return;
		boolean within = inCourt( c.pos );
		for (int i = 0; i < W * H; i++){
			if (kindAt( i ) == '#' || i % W > 26) fieldOfView[i] = visited[i] = true;
			else if (!within && inCourt( i )){
				visited[i] = true;
				fieldOfView[i] = false;
			}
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

	//--- the story (AlleyStory): he has just come out; he is to get over the wall; he has, and there is somebody; they have gone

	private static final int COMES = 0, HIDES = 1, MEETS = 2, GONE = 3;
	private int story = COMES;
	//turns since he may move; the soldier sets out from the far end of the yard after so many, and is at the gate GATE_WAY turns later. The wall is eleven
	// steps away and takes two turns
	private int waited = 0;
	private static final int SETS_OUT = 16;

	public static final String MAN = "scientist";
	private static final int YARD = cellOf( 8, 15 ), GATE = cellOf( 8, 9 );
	//the soldier at the gate
	private static final String LOOKING = "soldier_alley";

	private static boolean inCourt( int cell ){
		return cell % W >= 19 && cell % W <= 25 && cell / W >= 10 && cell / W <= 13;
	}

	private ShelterPerson one( String who ){
		for (Mob m : mobs) if (m instanceof ShelterPerson && ((ShelterPerson) m).who().equals( who )) return (ShelterPerson) m;
		return null;
	}

	private ShelterPerson bring( String who, int cell ){
		ShelterPerson p = one( who );
		if (p == null){
			p = ShelterPerson.of( who, cell, false );
			if (who.equals( ShelterPerson.SOLDIER )) p.saying( LOOKING );
			GameScene.add( p );
		} else {
			p.pos = cell;
			if (p.sprite != null) p.sprite.place( cell );
		}
		return p;
	}

	private void gone( String who ){
		ShelterPerson p = one( who );
		if (p == null) return;
		p.destroy();
		if (p.sprite != null) p.sprite.killAndErase();
	}

	//from here on he is on his own
	public void hides(){
		story = HIDES;
		waited = 0;
		bring( ShelterPerson.SOLDIER, YARD );
	}

	//a turn of anybody's (ShelterPerson.act)
	public void turnOf( ShelterPerson who ){
		if (story != HIDES || InputHold.on() || !who.isSaying( LOOKING )) return;
		if (++waited > SETS_OUT && who.pos != GATE){
			int step = who.pos - W;
			if (Actor.findChar( step ) == null) who.stepTo( step );
		}
		Hero hero = Dungeon.hero;
		if (who.pos != GATE || inCourt( hero.pos )) return;
		hero.interrupt();
		Game.scene().add( new AlleyStory( this, AlleyStory.Part.CAUGHT ) );
	}

	//seen: from the gate once more
	public void again(){
		Hero hero = Dungeon.hero;
		hero.interrupt();
		hero.pos = ARRIVE;
		hero.sprite.place( ARRIVE );
		Tactics.forgetFacing();
		waited = 0;
		bring( ShelterPerson.SOLDIER, YARD );
		Dungeon.observe();
		GameScene.updateFog();
		Camera.main.snapTo( hero.sprite.center() );
	}

	//he has come down behind the wall
	@Override
	public void occupyCell( Char ch ) {
		super.occupyCell( ch );
		if (ch != Dungeon.hero || story != HIDES || !inCourt( ch.pos ) || InputHold.on()) return;
		story = MEETS;
		Game.runOnRenderThread( () -> Game.scene().add( new AlleyStory( this, AlleyStory.Part.MEET ) ) );
	}

	//the one who was there before him, at the other side of the court
	public void somebody(){
		bring( MAN, Dungeon.hero.pos % W >= 23 ? cellOf( 20, 12 ) : cellOf( 23, 12 ) );
	}

	public boolean manIsLeft(){
		ShelterPerson man = one( MAN );
		return man != null && man.pos % W < 22;
	}

	public void soldierOut(){
		bring( ShelterPerson.SOLDIER, GATE );
	}

	public void soldierBack(){
		gone( ShelterPerson.SOLDIER );
	}

	public void left(){
		story = GONE;
		gone( MAN );
	}

	//to the lane that leads to the hideout
	public void onward(){
		Dungeon.hero.interrupt();
		beforeTransition();
		InterlevelScene.curTransition = new LevelTransition( this, Dungeon.hero.pos, LevelTransition.Type.REGULAR_EXIT,
				BacklaneLevel.DEPTH, BacklaneLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE );
		InterlevelScene.plain = true;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new Image( GROUND ) );
		if (story != HIDES) g.add( new Gizmo(){
			@Override
			public void update() {
				if (Dungeon.hero == null || Dungeon.hero.sprite == null) return;
				killAndErase();
				Game.scene().add( new AlleyStory( AlleyLevel.this, story == COMES ? AlleyStory.Part.COME : story == MEETS ? AlleyStory.Part.MEET : AlleyStory.Part.END ) );
			}
		} );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		for (int[] o : AlleyData.OVER) GameScene.effectOverFog( new OverPiece( o ) );
		GameScene.effectOverFog( new Mark() );
		return g;
	}

	//what rises above a thing's own cells (as in the shelter): bright while the thing is in sight, dim once seen, not at all before
	private static class OverPiece extends Image {
		private final int c0, c1, row;

		OverPiece( int[] o ){
			super( OVER, o[4], o[5], o[2], o[3] );
			x = o[0];
			y = o[1];
			c0 = o[6];
			c1 = o[7];
			row = o[8];
		}

		@Override
		public void update() {
			super.update();
			if (!(Dungeon.level instanceof AlleyLevel)) return;
			int state = 0;
			for (int c = c0; c <= c1 && state < 2; c++){
				int cell = cellOf( c, row );
				if (Dungeon.level.heroFOV[cell]) state = 2;
				else if (Dungeon.level.visited[cell]) state = 1;
			}
			visible = state > 0;
			if (visible) brightness( state == 2 ? 1f : 0.4f );
		}
	}

	//the "!" over the wall he is to climb, until he stands before it: then the arrow on it (ClimbIndicator) takes over
	private static class Mark extends Image {
		private float t = 0;

		Mark(){
			copy( Icons.get( Icons.ALERT ) );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			Hero hero = Dungeon.hero;
			visible = Dungeon.level instanceof AlleyLevel && ((AlleyLevel) Dungeon.level).story == HIDES && !InputHold.on() && hero != null && hero.pos / W < 9 && Climb.over( hero ) == -1;
			if (!visible) return;
			t += Game.elapsed;
			x = 22.5f * 16 - width() / 2f;
			y = 9 * 16 - height() - 1 - Math.abs( (float) Math.sin( t * 4 ) ) * 2;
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

	private static final String STORY = "story", WAITED = "waited";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( STORY, story );
		bundle.put( WAITED, waited );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		story = bundle.getInt( STORY );
		waited = bundle.getInt( WAITED );
		lay();
		buildFlagMaps();
		cleanWalls();
	}
}
