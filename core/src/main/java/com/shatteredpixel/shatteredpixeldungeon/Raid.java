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
package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Silver;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineArt;
import com.shatteredpixel.shatteredpixeldungeon.levels.TollGate;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndFallen;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Locale;

//Extract Pixel Dungeon: one raid from going down to coming back. Coming back through an exit ends it: the hero keeps what
// they carry, is patched up at the camp (CampLevel), and the next way down leads to a
// newly made map. XP for a raid (kills, value, time) will be counted here later.
public class Raid {

	//how many raids were finished in this game: every raid's maps come from a different seed (Dungeon.seedForDepth)
	public static int finished = 0;

	public static int hole = -1;

	//false = no monsters on the raid floors made from now on, for trying out gimmicks in peace
	public static final boolean MONSTERS = true;

	private static float startTurn;
	private static int startKills;

	//how the hero got out
	public enum Way { GATE, LIFT, SEWER, REFUGE }
	private static Way way = Way.GATE;

	//the result to show once the camp is on screen
	private static String report;

	//the hero died and nobody has taken their place yet. Saved, so that closing the game does not bring them back
	private static boolean fallen;
	private static String fallenReport;
	//someone new has just come to the camp
	private static boolean newcomer;

	// the time of day and the weather out there: settled as he comes home, so that the hideout can tell of it before he goes (HideoutLevel.state). The first raid is by day
	private static com.shatteredpixel.shatteredpixeldungeon.actors.Sky sky = com.shatteredpixel.shatteredpixeldungeon.actors.Sky.DAY;
	public static com.shatteredpixel.shatteredpixeldungeon.actors.Sky sky(){ return Quests.night() ? com.shatteredpixel.shatteredpixeldungeon.actors.Sky.NIGHT : sky; }

	private static int escapes = 0;
	public static int escapes(){ return escapes; }

	//he is out of a raid map of the city
	public static void over( boolean alive ){
		if (alive) escapes++;
		Quests.raidOver( alive );
		over();
	}

	private static void over(){
		finished++;
		sky = com.shatteredpixel.shatteredpixeldungeon.actors.Sky.next( false );
	}

	public static void reset(){
		finished = escapes = 0;
		sky = com.shatteredpixel.shatteredpixeldungeon.actors.Sky.DAY;
		hole = -1;
		startTurn = 0;
		startKills = 0;
		report = null;
		fallen = false;
		fallenReport = null;
		newcomer = false;
	}

	private static float now(){
		return Statistics.duration + Actor.now();
	}

	//a new raid map has been made and the hero is about to arrive in it
	public static void begin(){
		startTurn = now();
		startKills = Statistics.enemiesSlain;
	}

	//turns spent on this raid so far
	public static int turns(){
		return Math.max( 0, Math.round( now() - startTurn ) );
	}

	//the hero leaves through an exit, alive
	public static void escape( Way by ){
		Hero hero = Dungeon.hero;
		way = by;

		int things = 0;
		for (Item i : hero.belongings.backpack) if (!(i instanceof Silver) && !(i instanceof Bag)) things += i.quantity();
		report = Messages.get( Raid.class, "result",
				turns(), Statistics.enemiesSlain - startKills,
				things, Silver.carried( hero ), Messages.get( Raid.class, "by_" + by.name().toLowerCase( Locale.ENGLISH ) ) );

		end();

		for (Buff b : hero.buffs().toArray( new Buff[0] )){
			if (b.type == Buff.buffType.NEGATIVE) b.detach();
		}
		Hunger hunger = hero.buff( Hunger.class );
		if (hunger != null) hunger.satisfy( Hunger.STARVING );
		hero.HP = hero.HT;
	}

	//the raid is over, however it went
	private static void end(){
		finished++;
		//the raid's floors are gone: next time down they are made anew
		for (Integer d : new ArrayList<>( Dungeon.generatedLevels )){
			if (d % 1000 <= 1) continue;
			Dungeon.generatedLevels.remove( d );
			Dungeon.droppedItems.remove( d % 1000 );
		}
	}

	//the hero died: they and all they carried are gone for good, the camp and its storage stay
	public static void fall( Object cause ){
		Hero hero = Dungeon.hero;

		int things = 0;
		for (Item i : hero.belongings) if (!(i instanceof Silver) && !(i instanceof Bag)) things += i.quantity();
		String killer = cause == null ? Messages.NO_TEXT_FOUND : Messages.get( cause, "rankings_desc", Messages.get( cause, "name" ) );
		if (killer.contains( Messages.NO_TEXT_FOUND )) killer = Messages.get( Raid.class, "fallen_unknown" );
		if (com.shatteredpixel.shatteredpixeldungeon.actors.Fell.told() != null) killer = com.shatteredpixel.shatteredpixeldungeon.actors.Fell.told().replace( "_", "" );
		fallenReport = Messages.get( Raid.class, "fallen", killer,
				turns(), Statistics.enemiesSlain - startKills,
				things, Silver.carried( hero ) );

		end();
		fallen = true;
	}

	public static boolean fallen(){
		return fallen;
	}

	public static void showFallen(){
		if (fallenReport != null) GameScene.show( new WndFallen( fallenReport ) );
	}

	//the save of a fallen hero has been loaded: someone new takes their place.
	//TEMPORARY: the same kind of hero with the first equipment, for nothing, until heroes are hired at the camp
	public static void replaceFallen(){
		HeroClass heroClass = Dungeon.hero.heroClass;

		Dungeon.quickslot.reset();
		QuickSlotButton.reset();
		Dungeon.gold = 0;
		Dungeon.energy = 0;

		Dungeon.hero = new Hero();
		Dungeon.hero.live();
		heroClass.initHero( Dungeon.hero );

		fallen = false;
		fallenReport = null;
		newcomer = true;
	}

	public static void greetNewcomer(){
		if (!newcomer) return;
		newcomer = false;
		GLog.p( Messages.get( Raid.class, "newcomer" ) );
	}

	//the hero has just come back and has not seen the result yet
	public static boolean returning(){
		return report != null;
	}

	//and came through the toll gate, which lights up in the camp
	public static boolean returningByGate(){
		return report != null && way == Way.GATE;
	}

	private static Image icon(){
		switch (way){
			case LIFT:    return MineArt.Thing.LIFT_CAGE.image();
			case SEWER:   return new Image( MineArt.THINGS, MineArt.DOOR_SLUICE[2][0], MineArt.DOOR_SLUICE[2][1], 14, 15 );
			case REFUGE:  return MineArt.Thing.PLUG.image();
			default:      return TollGate.openIcon();
		}
	}

	//called when a floor comes on screen; in the camp once the gate's light has gone out
	public static void showReport(){
		if (report == null) return;
		final String text = report;
		report = null;
		Game.runOnRenderThread( () -> GameScene.show(
				new WndTitledMessage( icon(), Messages.get( Raid.class, "title" ), text ) ) );
	}

	private static final String FINISHED = "raids_finished";
	private static final String START_TURN = "raid_start_turn";
	private static final String START_KILLS = "raid_start_kills";
	private static final String FALLEN = "raid_fallen";

	public static void storeInBundle( Bundle bundle ){
		bundle.put( FINISHED, finished );
		bundle.put( "raids_escaped", escapes );
		bundle.put( START_TURN, startTurn );
		bundle.put( START_KILLS, startKills );
		bundle.put( FALLEN, fallen );
		bundle.put( "sky", sky.name() );
	}

	public static void restoreFromBundle( Bundle bundle ){
		finished = bundle.getInt( FINISHED );
		escapes = bundle.getInt( "raids_escaped" );
		startTurn = bundle.getFloat( START_TURN );
		startKills = bundle.getInt( START_KILLS );
		fallen = bundle.getBoolean( FALLEN );
		sky = bundle.contains( "sky" ) ? com.shatteredpixel.shatteredpixeldungeon.actors.Sky.valueOf( bundle.getString( "sky" ) ) : com.shatteredpixel.shatteredpixeldungeon.actors.Sky.next( finished == 0 );
		report = null;
		fallenReport = null;
		newcomer = false;
	}
}
