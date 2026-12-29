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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RunningDummy;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.HikingPack;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TacticsOverlay;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class RangeLevel extends Level {

	@Override
	public boolean shootsBack(){
		return true;
	}

	private static final int ROOM_W = 23, ROOM_H = 17;
	private static final int W = ROOM_W + 2;
	private static final int H = ROOM_H + 2;

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	//no stone stairs down into a dungeon here
	@Override
	public boolean rolling() {
		return true;
	}

	@Override
	public boolean ofTheCity() {
		return true;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	//the floor, each row from the top, x = 1 .. 23: # wall, o low cover, . floor
	private static final String[] LAYOUT = {
			".......................",
			"..oo.....#.....oo......",
			".........#.............",
			"....###......o.....###.",
			"......#......o......#..",
			".......................",
			"..o.......ooo.......o..",
			".......................",
			"###.######.###.######.#",
			".......................",
			"..o...#.........#...o..",
			"......#...ooo...#......",
			".......................",
			"...##.............##...",
			".......................",
			".......................",
			"......................."
	};

	//where the hero comes in (x, y on the floor counted from the top-left wall corner)
	private static final int ENTRANCE = cellOf( 12, ROOM_H );
	//how good each gunner is, in spawn order: a mix to feel the difference (a raid's difficulty would set this)
	private static final GunnerDummy.Skill[] SKILLS = { GunnerDummy.Skill.ROOKIE, GunnerDummy.Skill.ELITE,
			GunnerDummy.Skill.VETERAN, GunnerDummy.Skill.ROOKIE };
	//where gunners stand at first and come in later, all above the long wall
	//the new guns lie from here to the right
	private static final int GUNS_AT = cellOf( 6, 14 );

	private static final int[] SPAWNS = { cellOf( 6, 2 ), cellOf( 12, 3 ), cellOf( 20, 2 ), cellOf( 4, 6 ),
			cellOf( 18, 6 ), cellOf( 16, 1 ), cellOf( 8, 5 ) };
	private static final int GUNNERS = 4;
	//the running dummy's lane: the open row just above the long wall
	private static final int LANE_A = cellOf( 1, 8 ), LANE_B = cellOf( ROOM_W, 8 );

	@Override
	protected boolean build() {

		setSize( W, H );

		//same as the old start room: no guidebook page on floor 1, so the tutorial must not wait for it
		SPDSettings.intro( false );

		Arrays.fill( map, Terrain.WALL );
		for (int y = 1; y <= ROOM_H; y++){
			for (int x = 1; x <= ROOM_W; x++){
				char c = LAYOUT[y - 1].charAt( x - 1 );
				map[cellOf( x, y )] = c == '#' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
			}
		}

		//back: to the shelter door on the street (this range stands in for the shelter for now)
		transitions.add( new LevelTransition( this, ENTRANCE, LevelTransition.Type.REGULAR_ENTRANCE,
				2, 2, LevelTransition.Type.REGULAR_EXIT ) );
		map[ENTRANCE] = Terrain.ENTRANCE;

		int exit = cellOf( 1, 1 );
		transitions.add( new LevelTransition( this, exit, LevelTransition.Type.REGULAR_EXIT,
				2, 0, LevelTransition.Type.REGULAR_ENTRANCE ) );
		map[exit] = Terrain.EXIT;

		return true;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		for (int i = 0; i < GUNNERS; i++){
			GunnerDummy dummy = new GunnerDummy();
			dummy.skill( SKILLS[i % SKILLS.length] );
			dummy.pos = SPAWNS[i];
			mobs.add( dummy );
		}
		mobs.add( runner( LANE_A ) );
	}

	private static RunningDummy runner( int at ){
		RunningDummy runner = new RunningDummy();
		runner.pos = at;
		runner.endA = LANE_A;
		runner.endB = LANE_B;
		runner.goal = at == LANE_A ? LANE_B : LANE_A;
		return runner;
	}

	//the watched cells, the leaning and cover marks are drawn on the floor, under the characters
	@Override
	public Group addVisuals() {
		Group visuals = super.addVisuals();
		visuals.add( new TacticsOverlay() );
		return visuals;
	}

	//the dead stay dead. Every turn it looks whether any dummy is still standing; once none is, it asks whether to
	// start over (and asks again ASK_AGAIN turns later if he would rather look around first)
	@Override
	public Actor addRespawner() {
		//a new level: no grenade from before is burning, no sound heard
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		Actor watch = new Actor() {
			{
				actPriority = BUFF_PRIO;
			}

			private float waitAsk = 0;

			@Override
			protected boolean act() {
				if (waitAsk > 0) waitAsk--;
				else if (Dungeon.hero != null && Dungeon.hero.isAlive() && cleared()){
					waitAsk = ASK_AGAIN;
					askRestart();
				}
				spend( TICK );
				return true;
			}
		};
		Actor.addDelayed( watch, 1f );
		return watch;
	}

	private static final float ASK_AGAIN = 10f;

	//no dummy left standing
	private boolean cleared(){
		for (Mob mob : mobs.toArray( new Mob[0] )){
			if (mob.isAlive() && (mob instanceof GunnerDummy || mob instanceof RunningDummy)) return false;
		}
		return true;
	}

	private void askRestart(){
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				GameScene.show( new WndOptions( Messages.get( RangeLevel.class, "cleared_title" ),
						Messages.get( RangeLevel.class, "cleared_msg" ),
						Messages.get( RangeLevel.class, "restart" ),
						Messages.get( RangeLevel.class, "look_around" ) ){
					@Override
					protected void onSelect( int index ) {
						if (index == 0) restart();
					}
				} );
			}
		} );
	}

	//everything back as it was at first: the dummies on their spots, the hero whole at the entrance, nothing burning,
	// nothing heard
	private void restart(){
		Hero hero = Dungeon.hero;
		//the body as it was before any surgery (Blackout lowers the most it holds for the raid)
		Buff.detach( hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class );
		hero.HT = 40;
		hero.HP = hero.HT;
		Buff.detach( hero, Pain.class );
		Buff.detach( hero, HeadWound.class );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mending.clear( hero );
		Tactics.forgetFacing();
		hero.interrupt();
		ScrollOfTeleportation.appear( hero, freeNear( ENTRANCE - W ) );

		resetDummies();

		Dungeon.observe();
		GameScene.updateFog();
		hero.sprite.showStatus( CharSprite.POSITIVE, Messages.get( RangeLevel.class, "restarted" ) );
		GLog.p( Messages.get( RangeLevel.class, "restarted_log" ) );
	}

	//all the dummies back on their first spots (those still standing are taken away first), and nothing left
	// burning, heard or watched
	private void resetDummies(){
		for (GrenadeFuse fuse : GrenadeFuse.lit.toArray( new GrenadeFuse[0] )) Actor.remove( fuse );
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		Tactics.stopWatch();

		for (Mob mob : mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy || mob instanceof RunningDummy)) continue;
			//quietly: not a kill. HP 0 also stops a volley it is in the middle of
			//(blacked out, HP 0 alone would leave it alive: Blackout)
			Buff.detach( mob, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class );
			mob.HP = 0;
			Actor.remove( mob );
			mobs.remove( mob );
			if (mob.sprite != null) mob.sprite.killAndErase();
		}

		for (int i = 0; i < GUNNERS; i++){
			GunnerDummy dummy = new GunnerDummy();
			dummy.skill( SKILLS[i % SKILLS.length] );
			dummy.pos = freeNear( SPAWNS[i] );
			GameScene.add( dummy );
		}
		GameScene.add( runner( freeNear( LANE_A ) ) );
		Tactics.changed();
	}

	//the cell, or a free one next to it if someone (other than the hero, for his own spot) stands there
	private int freeNear( int cell ){
		Char there = Actor.findChar( cell );
		if (there == null || there == Dungeon.hero) return cell;
		for (int n : PathFinder.NEIGHBOURS8){
			if (passable[cell + n] && Actor.findChar( cell + n ) == null) return cell + n;
		}
		return cell;
	}

	//Hero.die: instead of dying here, he is back at the entrance, whole, and all the dummies are back on their first
	// spots, five again
	public boolean respawnHero( Hero hero ){
		Buff.detach( hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class );
		hero.HT = 40;
		hero.HP = hero.HT;
		Buff.detach( hero, Pain.class );
		Buff.detach( hero, HeadWound.class );
		Tactics.forgetFacing();
		hero.interrupt();
		ScrollOfTeleportation.appear( hero, freeNear( ENTRANCE - W ) );
		resetDummies();
		Dungeon.observe();
		GameScene.updateFog();
		hero.sprite.showStatus( CharSprite.POSITIVE, Messages.get( RangeLevel.class, "respawn" ) );
		GLog.w( Messages.get( RangeLevel.class, "died" ) );
		return true;
	}

	@Override
	protected void createItems() {
		//a backpack first: without one only the small pockets can carry
		drop( new HikingPack(), ENTRANCE - 1 );
		drop( new TestSmg(),   ENTRANCE - W + 1 );
		int[] by = { ENTRANCE - 2 * W, ENTRANCE - 2 * W + 1, ENTRANCE - 2 * W + 2, ENTRANCE - 3 * W };
		for (TestGrenade.Kind k : TestGrenade.Kind.values()) drop( new TestGrenade( k ), by[k.ordinal()] );
		drop( new TestHeadset(), ENTRANCE - 2 * W + 3 );
		drop( new TestHeadset().good(), ENTRANCE - 2 * W + 4 );
		//two surgery kits (a blacked-out body comes back only by surgery)
		drop( new com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit(), ENTRANCE - W + 2 );
		drop( new com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit(), ENTRANCE - W + 3 );
		//the new guns with what they fire, beside where he comes in
		Item[] guns = { new Glock17().loadedWith( new MagGlock().with( 17 ) ), new MagGlock().with( 17 ), new MagGlock33().with( 0 ), new Ammo9().quantity( 60 ),
				new Mp5().loadedWith( new MagMp5().with( 30 ) ), new MagMp5().with( 30 ), new MagMp5Drum().with( 0 ), new Ammo9().quantity( 60 ),
				new Mp133().with( 6 ), new Ammo12().quantity( 24 ), new Sks().with( 10 ), new ClipSks().with( 10 ), new ClipSks().with( 0 ), new Ammo762().quantity( 40 ) };
		for (int i = 0; i < guns.length; i++) drop( guns[i].identify(), i < 13 ? GUNS_AT + i : GUNS_AT + 12 - W );
		TestGun[] more = { new M9a3(), new M1911(), new Glock18(), new Aks74u(), new Ak74m(), new Akm(), new M4a1(), new M870(),
				new Mp153(), new Saiga12(), new M1a(), new Sr25(), new Svds(), new Mosin(), new M700(), new Sv98() };
		for (int i = 0; i < more.length; i++){
			int at = cellOf( i < 8 ? 1 + i : 8 + i, 15 );
			MagGun g = (MagGun) more[i];
			Magazine mag = (Magazine) com.watabou.utils.Reflection.newInstance( g.magazine() );
			drop( ((Item) com.watabou.utils.Reflection.newInstance( mag.ammo() )).quantity( 60 ), at );
			if (g instanceof InnerGun){
				((InnerGun) g).with( 5 );
				if (g instanceof Mosin) drop( mag.with( 5 ).identify(), at );
			} else {
				g.loadedWith( ((Magazine) com.watabou.utils.Reflection.newInstance( g.magazine() )).with( mag.capacity() ) );
				drop( mag.with( mag.capacity() ).identify(), at );
			}
			drop( g.identify(), at );
		}
		java.util.ArrayList<Item> rest = new java.util.ArrayList<>();
		for (GunPart.Kind k : GunPart.Kind.values()) if (!k.standard() && !k.gone()) rest.add( new GunPart( k ) );
		for (Item m : new Item[]{ new Mag365Long(), new MagM9a3Long(), new MagM1911Long(), new MagAk45(), new MagAkm40(), new MagAkmDrum(), new MagStanag20(), new MagStanagDrum(), new MagSaiga10(), new MagSaigaDrum(), new MagM1a10(), new MagSr2510(), new MagSvds20(), new MagM70010() }) rest.add( m.identify() );
		for (Ammo a : new Ammo[]{ new Ammo9Hp(), new Ammo9Ap(), new Ammo45Hp(), new Ammo45Ap(), new Ammo545Hp(), new Ammo545Ap(), new Ammo545Us(), new Ammo556Hp(), new Ammo556Ap(), new Ammo762Hp(), new Ammo762Ap(), new Ammo762Us(),
				new Ammo762x51Hp(), new Ammo762x51Ap(), new Ammo762x54Hp(), new Ammo762x54Ap(), new Ammo12Slug(), new Ammo12Flechette(), new Ammo12Magnum(),
				new Ammo9Rip(), new Ammo9Gt(), new Ammo9Pbp(), new Ammo45Match(), new Ammo545T(), new Ammo545Core(), new Ammo545Ig(), new Ammo556T(), new Ammo556Sost(), new Ammo556M995(), new Ammo762Mai(), new Ammo762x51Tcw(),
				new Ammo762x51M993(), new Ammo762x54Ps(), new Ammo12Piranha(), new Ammo12Dual(), new Ammo12Rip(), new Ammo12Ap20() }) rest.add( a.quantity( 60 ) );
		for (int i = 0; i < 10 && !rest.isEmpty(); i++){
			com.shatteredpixel.shatteredpixeldungeon.items.LootChest box = new com.shatteredpixel.shatteredpixeldungeon.items.LootChest(
					com.shatteredpixel.shatteredpixeldungeon.items.LootChest.place( this, cellOf( i < 5 ? 1 + i * 2 : 6 + i * 2, 16 ), com.shatteredpixel.shatteredpixeldungeon.items.LootChest.Kind.ARMORY ) );
			for (java.util.Iterator<Item> it = rest.iterator(); it.hasNext(); ){
				Item one = it.next();
				if (!box.findSpotInside( one, true )) continue;
				box.contents().add( one );
				it.remove();
			}
		}
		//every medicine, along the bottom wall
		com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine.Kind[] kinds = com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine.Kind.values();
		for (int i = 0; i < kinds.length; i++) drop( new com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine( kinds[i] ), cellOf( i < 7 ? 4 + i : 7 + i, ROOM_H ) );
	}


	@Override
	public int randomRespawnCell( Char ch ) {
		return ENTRANCE - W;
	}
}
