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
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.LootTable;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import static com.shatteredpixel.shatteredpixeldungeon.levels.MineLayout.N;

public class ShaftBottomLevel extends Level {

	{
		color1 = 0x86705A;
		color2 = 0xB9D6D2;
	}

	protected MineLayout layout;

	public MineLayout layout(){
		return layout;
	}

	@Override
	protected boolean build() {
		feeling = Feeling.NONE;
		viewDistance = Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;
		layout = MineLayout.bottom( Random.Int( 1, 1000000 ) );
		setSize( N, N );
		for (int c = 0; c < map.length; c++){
			int x = c % N, y = c / N;
			map[c] = !layout.open( x, y ) ? Terrain.WALL : c == layout.down ? Terrain.LOCKED_DOOR : layout.PUD[y][x] ? Terrain.WATER : Terrain.EMPTY;
		}
		map[layout.start] = Terrain.ENTRANCE;
		transitions.add( new LevelTransition( this, layout.start, LevelTransition.Type.REGULAR_ENTRANCE ) );
		customTiles.add( new MineInfo( N, N ) );
		return true;
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		if (layout == null) return;
		for (int c = 0; c < length(); c++) if (layout.solid[c / N][c % N]){
			passable[c] = avoid[c] = false;
			solid[c] = true;
		}
	}

	@Override
	public int fallCell( boolean fallIntoPit ) {
		return layout.landing;
	}

	//what was thrown into the shaft lies where the hero lands
	@Override
	public int randomRespawnCell( Char ch ) {
		return ch == null ? layout.landing : super.randomRespawnCell( ch );
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	public Actor addRespawner() {
		return hasMonsters() ? super.addRespawner() : null;
	}

	protected boolean hasMonsters(){
		return false;
	}

	@Override
	protected void createItems() {
		for (int[] c : layout.chests) LootTable.fill( new LootChest( LootChest.place( this, c[0], LootChest.Kind.values()[c[1]] ) ), VillageLevel.MAX_GRADE, this instanceof VeinLevel );
	}


	public boolean isBarred( int cell ){
		return cell == layout.down && map[cell] == Terrain.LOCKED_DOOR;
	}

	//on the side of the door from which the bar can be lifted?
	protected boolean isInside( int cell ){
		int door = layout.down;
		return (cell % N - door % N)*Integer.signum( door % N - MineLayout.MID ) < 0;
	}

	public boolean liftBar( Hero hero ){
		int door = layout.down;
		if (!isInside( hero.pos )){
			GLog.w( Messages.get( this, "barred" ) );
			return false;
		}
		Level.set( door, Terrain.DOOR );
		GameScene.updateMap( door );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		GLog.i( Messages.get( this, "unbarred" ) );
		hero.sprite.operate( door );
		hero.spendAndNext( 1f );
		return true;
	}

	@Override
	public int tileVisual( int pos, int visual, boolean walls, String tex ) {
		return -1; //all of it is in the picture
	}

	@Override
	public boolean regionFeatures() {
		return false;
	}

	protected boolean greeted = false;

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( MineArt.ground( layout ) );
		g.add( new MineLevel.Door( this, layout, layout.down, false ) );
		if (!greeted) GLog.i( Messages.get( this, greeting() ) );
		greeted = true;
		return g;
	}

	protected String greeting(){
		return "arrive";
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		g.add( new MineLevel.Door( this, layout, layout.down, true ) );
		g.add( MineArt.over( layout ) );
		return g;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks( CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false );
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES; //all of it lies under the picture
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	public String tileName( int tile ) {
		return tile == Terrain.WATER ? Messages.get( MineLevel.class, "water_name" ) : super.tileName( tile );
	}

	private static final String GREETED = "greeted";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		layout.store( bundle );
		bundle.put( GREETED, greeted );
	}

	protected MineLayout restoreLayout( Bundle bundle ){
		return MineLayout.restore( bundle );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		//read first: the flag maps need it
		layout = restoreLayout( bundle );
		greeted = bundle.getBoolean( GREETED );
		super.restoreFromBundle( bundle );
	}
}
