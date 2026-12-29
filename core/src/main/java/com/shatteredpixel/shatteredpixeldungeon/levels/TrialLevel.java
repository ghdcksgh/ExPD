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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mending;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roll;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Glock17;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.MagMp5;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Mp5;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.TacticsOverlay;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class TrialLevel extends Level {

	public static final int DEPTH = 5, BRANCH = 2;

	private static final int RW = 15, RH = 13;
	private static final int W = 1 + 3 * (RW + 1), H = 1 + 2 * (RH + 1) + 9;
	private static final int HALL_X = 1 + RW + 1, HALL_Y = 1 + 2 * (RH + 1);

	//# wall, o low cover, S where he comes in, X the light that leads out, G where he has to get to, A B C enemies, a one of them only, at random; * what they watch, % the same in a wall
	private static final String[][] PLAN = {
		{	//SLICE: a doorway, someone somewhere behind it with his gun on it
			"###############",
			"###############",
			"###..a...a..###",
			"###a.......a###",
			"###.........###",
			"###.........###",
			"###a.......a###",
			"#######*#######",
			"...............",
			"...............",
			"...............",
			".S...........X.",
			"..............." },
		{	//MOVE_ON: three gaps to shoot from
			"...............",
			"...............",
			".......A.......",
			"...............",
			"...............",
			"...............",
			"...............",
			"###..##.#%..###",
			"...............",
			"...............",
			"...............",
			".....S.......X.",
			"..............." },
		{	//SIDEWAYS: across the open to the other wall
			"...............",
			"...............",
			".......A.......",
			"...............",
			"...............",
			"...............",
			"...............",
			"#####..*.######",
			".S...........G.",
			"X..............",
			"...............",
			"###############",
			"###############" },
		{	//COVER: one ahead, one at the side
			"...............",
			".....A.........",
			"...............",
			"...............",
			"...............",
			"...............",
			"...ooo..ooo..B.",
			"......*........",
			"...............",
			"...............",
			"...............",
			"......S......X.",
			"..............." },
		{	//AIM: one after another, each better than the one before
			"...............",
			".......A.......",
			"...............",
			"...............",
			"..o..#...#..o..",
			"...............",
			"...............",
			".......*.......",
			"...#...o...#...",
			"...............",
			"...............",
			".......S.....X.",
			"..............." },
		{	//GRENADE: one behind low cover, two beside each other, one round a corner
			"...............",
			"...A.......B...",
			"...o........C..",
			"...............",
			"...............",
			"...............",
			"...............",
			".....##*##.....",
			"...............",
			"...o.......o...",
			"...............",
			".......S.....X.",
			"..............." }
	};
	private static final String[] KEYS = { "slice", "move_on", "sideways", "cover", "aim", "grenade" };

	{
		color1 = 0x48763c;
		color2 = 0x59994a;
	}

	@Override public boolean shootsBack() { return true; }
	@Override public boolean rolling() { return true; }
	@Override public boolean ofTheCity() { return true; }
	@Override public String tilesTex() { return Assets.Environment.TILES_CITY; }
	@Override public String waterTex() { return Assets.Environment.WATER_CITY; }

	private static int cellOf( int x, int y ){
		return x + W * y;
	}

	//the first cell of that kind in a room, -1 if none
	private static int find( int room, char what ){
		for (int c : all( room, what )) return c;
		return -1;
	}

	private static ArrayList<Integer> all( int room, char what ){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int y = 0; y < RH; y++) for (int x = 0; x < RW; x++)
			if (PLAN[room][y].charAt( x ) == what) cells.add( cellOf( 1 + room % 3 * (RW + 1) + x, 1 + room / 3 * (RH + 1) + y ) );
		return cells;
	}

	//the lights in the hall, three in each of two rows
	private static int lightOf( int room ){
		return cellOf( HALL_X + 2 + room % 3 * 5, HALL_Y + 1 + room / 3 * 3 );
	}

	private static final int ENTRANCE = cellOf( HALL_X + RW / 2, HALL_Y + 6 );

	@Override
	protected boolean build() {
		setSize( W, H );
		Arrays.fill( map, Terrain.WALL );
		for (int room = 0; room < Trial.ROOMS; room++) for (int y = 0; y < RH; y++) for (int x = 0; x < RW; x++){
			char c = PLAN[room][y].charAt( x );
			map[cellOf( 1 + room % 3 * (RW + 1) + x, 1 + room / 3 * (RH + 1) + y )] = c == '#' || c == '%' ? Terrain.WALL : c == 'o' ? Terrain.STATUE : Terrain.EMPTY;
		}
		for (int y = 0; y < 8; y++) for (int x = 0; x < RW; x++) map[cellOf( HALL_X + x, HALL_Y + y )] = Terrain.EMPTY;
		transitions.add( new LevelTransition( this, ENTRANCE, LevelTransition.Type.REGULAR_ENTRANCE, 1, 0, LevelTransition.Type.REGULAR_EXIT ) );
		return true;
	}

	@Override protected void createMobs() {}
	@Override protected void createItems() {}
	@Override public Mob createMob() { return null; }
	@Override public int randomRespawnCell( Char ch ) { return ENTRANCE; }

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		g.add( new TacticsOverlay() );
		for (int room = 0; room < Trial.ROOMS; room++){
			g.add( new Light( lightOf( room ), KEYS[room], room, 0xFFCC66 ) );
			g.add( new Light( find( room, 'X' ), "leave", -1, 0x55CCFF ) );
		}
		g.add( new Light( find( Trial.SIDEWAYS, 'G' ), "goal", -2, 0x66EE88 ) );
		return g;
	}

	//---- what is going on

	//the room he is in, -1 the hall; with the new rule; how many have come one after another (AIM)
	private int room = -1, wave = 0;
	private boolean fresh = true;
	//0 the old rule, 1 the new one, 2 the new one with a headset on the enemy (MOVE_ON), and not very good, 3 that one very good
	private int way = 1;
	private static final int LOW = 30, HIGH = 90;
	//on his way in or out: nothing is looked at meanwhile (the turns run beside the drawing)
	private volatile boolean changing = false;
	private boolean met = false;
	//times done and times gone in, the old way and the new
	private final int[][] won = new int[4][Trial.ROOMS], gone = new int[4][Trial.ROOMS];
	//what was left of him when he had done it, all added up; at the doorway (SLICE) what he had lost by the time it was first his turn with someone in sight
	private final int[][] left = new int[4][Trial.ROOMS];
	//what he lost to each of the three (AIM), and how often he fought them
	private final int[][] lost = new int[4][3], fought = new int[4][3];
	//his own vest, taken off him where the rounds are to be felt on the bare body
	private Vest vest = null;

	public boolean trying( int which, boolean fresh ){
		return room == which && this.fresh == fresh;
	}

	public int room(){ return room; }

	public void enter( int which, boolean fresh ){
		enter( which, fresh ? 1 : 0 );
	}

	public void enter( int which, int way ){
		boolean fresh = way > 0;
		this.way = way;
		Hero hero = Dungeon.hero;
		changing = true;
		clean();
		room = which;
		met = false;
		wave = 0;
		this.fresh = fresh;
		gone[way][which]++;
		mend( hero );
		outfit( hero );
		put( hero, find( which, 'S' ) );
		people();
		changing = false;
		Tactics.changed();
		forgetOthers();
		Dungeon.observe();
		GameScene.updateFog();
		hero.sprite.showStatus( fresh ? 0x88FF88 : 0xFFCC66, Messages.get( this, name( which, way ) ) );
	}

	//whoever is to be there
	private void people(){
		int watch = Math.max( find( room, '*' ), find( room, '%' ) );
		if (room == Trial.SLICE){
			person( Random.element( all( room, 'a' ) ), GunnerDummy.Skill.VETERAN, watch, true );
		}
		else if (room == Trial.AIM) person( find( room, 'A' ), GunnerDummy.Skill.values()[wave], watch, true );
		else for (char c = 'A'; c <= 'C'; c++) if (find( room, c ) != -1) person( find( room, c ), GunnerDummy.Skill.VETERAN, watch, true );
	}

	//(one who stays at his place and hears no steps: what is felt here is the rule, not his ears)
	private void person( int at, GunnerDummy.Skill skill, int watch, boolean stays ){
		Raider r = new Raider();
		r.look = 1 + Random.Int( Raider.LOOKS );
		r.skill( skill );
		r.arm( room == Trial.SLICE || room == Trial.MOVE_ON ? new Mp5() : new Glock17() );
		//(not down at once: how it aims is to be felt over some turns)
		if (room == Trial.AIM || room == Trial.MOVE_ON) r.HP = r.HT = 60;
		r.pos = at;
		GameScene.add( r );
		//(he does not know anyone is coming to the three gaps, nor where only the aim is to be told: the first shot is free there)
		if (room == Trial.MOVE_ON){
			//(his ears are part of what is tried there)
			r.listens = true;
			if (way >= 2) r.skill( GunnerDummy.Skill.of( way == 2 ? LOW : HIGH ) ).arm( new Mp5() );
			if (way > 0) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.wear( r, way >= 2 ? com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.NORMAL : 0 );
		}
		r.post( watch, stays, room != Trial.MOVE_ON && room != Trial.AIM );
	}

	//over: back in the hall by its light, and asked again
	private void over( final boolean did ){
		final int was = room;
		if (was == -1 || changing) return;
		changing = true;
		if (did){
			won[way][was]++;
			if (was != Trial.SLICE) left[way][was] += Dungeon.hero.HP;
		}
		if (was == Trial.AIM && !did) fought( Dungeon.hero.HT );
		if (was == Trial.SLICE && !met) meet( did ? 0 : Dungeon.hero.HT );
		//(whole at once, and nothing more is fired at him; the rest once this is over)
		mend( Dungeon.hero );
		for (Mob mob : mobs.toArray( new Mob[0] )) if (mob instanceof GunnerDummy) ((GunnerDummy) mob).forget();
		Dungeon.hero.interrupt();
		Game.runOnRenderThread( new Callback() {
			@Override
			public void call() {
				leave();
				ask( was, Messages.get( TrialLevel.class, did ? "did" : "fell" ) );
			}
		} );
	}

	public void leave(){
		int was = room;
		Hero hero = Dungeon.hero;
		changing = true;
		clean();
		room = -1;
		mend( hero );
		dress( hero, true );
		put( hero, was == -1 ? ENTRANCE : lightOf( was ) + W );
		changing = false;
		Tactics.changed();
		forgetOthers();
		Dungeon.observe();
		GameScene.updateFog();
	}

	//Hero.die
	public boolean respawnHero( Hero hero ){
		mend( hero );
		over( false );
		return true;
	}

	public void ask( final int which, String first ){
		String text = (first == null ? "" : first + "\n\n") + Messages.get( this, KEYS[which] + "_do" ) + "\n\n" + tally( which );
		final int[] ways = which == Trial.MOVE_ON ? new int[]{ 1, 2, 3, 0 } : new int[]{ 1, 0 };
		String[] buttons = new String[ways.length + 1];
		for (int i = 0; i < ways.length; i++) buttons[i] = Messages.get( this, "go_" + name( which, ways[i] ) );
		buttons[ways.length] = Messages.get( this, "other" );
		GameScene.show( new WndOptions( Messages.get( this, KEYS[which] ), text, buttons ){
			@Override
			protected void onSelect( int index ) {
				if (index < ways.length) enter( which, ways[index] );
			}
		} );
	}

	private static String name( int which, int way ){
		return way == 0 ? "old" : which != Trial.MOVE_ON ? "new" : way == 1 ? "bare" : way == 2 ? "low" : "high";
	}

	private String each( int v, int skill ){
		return fought[v][skill] == 0 ? "-" : Integer.toString( Math.round( lost[v][skill] / (float) fought[v][skill] ) );
	}

	private String tally( int which ){
		StringBuilder s = new StringBuilder();
		for (int v : which == Trial.MOVE_ON ? new int[]{ 1, 2, 3, 0 } : new int[]{ 1, 0 }){
			if (v != 1) s.append( "\n" );
			s.append( Messages.get( this, name( which, v ) ) ).append( ": " );
			if (gone[v][which] == 0) s.append( Messages.get( this, "not_yet" ) );
			else if (which == Trial.AIM) s.append( Messages.get( this, "tally_aim", gone[v][which], won[v][which], each( v, 0 ), each( v, 1 ), each( v, 2 ) ) );
			else if (which == Trial.SLICE) s.append( Messages.get( this, "tally_slice", gone[v][which], won[v][which], Math.round( left[v][which] / (float) gone[v][which] ) ) );
			else if (won[v][which] == 0) s.append( Messages.get( this, "tally_none", gone[v][which] ) );
			else s.append( Messages.get( this, "tally", gone[v][which], won[v][which], Math.round( left[v][which] / (float) won[v][which] ) ) );
		}
		return s.toString();
	}

	private void fought( int lost ){
		int i = Math.min( wave, 2 );
		this.lost[way][i] += lost;
		fought[way][i]++;
	}

	private static int lost(){
		Hero hero = Dungeon.hero;
		return Math.min( hero.HT, hero.HT - hero.HP + HeadWound.MAX - HeadWound.left( hero ) );
	}

	private void meet( int lost ){
		met = true;
		left[way][Trial.SLICE] += lost;
	}

	private void lookOut(){
		Hero hero = Dungeon.hero;
		if (room != Trial.SLICE || met || changing || hero == null || !hero.ready) return;
		for (Mob mob : mobs.toArray( new Mob[0] )) if (mob instanceof GunnerDummy && mob.isAlive() && heroFOV[mob.pos]) meet( lost() );
	}

	//---- setting out

	private static void put( Hero hero, int cell ){
		hero.interrupt();
		ScrollOfTeleportation.appear( hero, cell );
		Tactics.stopWatch();
		Tactics.forgetFacing();
	}

	private static void mend( Hero hero ){
		for (Class<?> c : new Class<?>[]{ Blackout.class, Pain.class, HeadWound.class, Bleed.class, Concussion.class, Roll.class })
			for (Buff b : hero.buffs().toArray( new Buff[0] )) if (b.getClass() == c) b.detach();
		Mending.clear( hero );
		hero.HT = 40;
		hero.HP = hero.HT;
		Hunger hunger = hero.buff( Hunger.class );
		if (hunger != null) hunger.satisfy( Hunger.STARVING );
	}

	//the MP5 full and in his hands, two full magazines, grenades where they are tried. What is his stays his
	private void outfit( Hero hero ){
		Belongings b = hero.belongings;
		int slot = -1;
		for (int i = 0; i < b.guns.length; i++) if (b.guns[i] instanceof Mp5) slot = i;
		if (slot == -1){
			slot = b.guns[Belongings.GUN1] == null ? Belongings.GUN1 : Belongings.GUN2;
			if (b.guns[slot] != null) b.takeGun( slot ).collect( b.backpack );
			b.putGun( slot, new Mp5() );
		}
		Mp5 gun = (Mp5) b.guns[slot];
		gun.chambered = false;
		gun.loadedWith( new MagMp5().with( 30 ) );
		gun.identify();
		b.inHand = slot;
		int mags = 0;
		for (MagMp5 m : b.getAllItems( MagMp5.class )) if (m.capacity() == 30){
			m.full();
			mags++;
		}
		for (; mags < 2; mags++) new MagMp5().full().identify().collect( b.backpack );
		if (room == Trial.GRENADE){
			TestGrenade g = b.getItem( TestGrenade.class );
			//(it does not run out here)
			if (g == null) new TestGrenade().collect( b.backpack );
		}
		dress( hero, room == Trial.GRENADE );
		Item.updateQuickslot();
	}

	private void dress( Hero hero, boolean on ){
		Belongings b = hero.belongings;
		if (on){
			if (b.vest == null) b.vest = vest;
			vest = null;
			if (b.vest == null && room == Trial.GRENADE) b.vest = new Vest( Vest.Kind.PATROL ).with( new Plate( Plate.Kind.OLDFORGE_S3 ), false );
			if (b.vest == null) return;
			b.vest.owner = hero;
			for (boolean behind : new boolean[]{ false, true }){
				b.vest.left( b.vest.most( behind ), behind );
				Plate p = b.vest.plate( behind );
				if (p != null) p.left( p.kind().most );
			}
		} else if (b.vest != null){
			vest = b.vest;
			b.vest = null;
		}
	}

	//nobody left, nothing burning, nothing heard
	private void clean(){
		for (GrenadeFuse fuse : GrenadeFuse.lit.toArray( new GrenadeFuse[0] )) Actor.remove( fuse );
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		Trial.clear();
		for (Mob mob : mobs.toArray( new Mob[0] )){
			if (!(mob instanceof GunnerDummy)) continue;
			//(quietly: HP 0 also stops a volley it is in the middle of; blacked out, HP 0 alone would leave it alive)
			((GunnerDummy) mob).forget();
			Buff.detach( mob, Blackout.class );
			mob.HP = 0;
			Actor.remove( mob );
			mobs.remove( mob );
			if (mob.sprite != null) mob.sprite.killAndErase();
		}
	}

	//only the room he is in is to be seen
	private void forgetOthers(){
		Arrays.fill( visited, false );
		Arrays.fill( mapped, false );
		GameScene.updateFog();
	}

	//every turn: is it done
	@Override
	public Actor addRespawner() {
		GrenadeFuse.clearAll();
		SoundCloud.clear();
		Trial.clear();
		Actor watch = new Actor() {
			{
				actPriority = BUFF_PRIO;
			}

			@Override
			protected boolean act() {
				if (room != -1 && !changing && Dungeon.hero != null && Dungeon.hero.isAlive()) look();
				spend( TICK );
				return true;
			}
		};
		Actor.addDelayed( watch, 1f );
		return watch;
	}

	private void look(){
		if (room == Trial.SIDEWAYS){
			if (Dungeon.hero.pos == find( room, 'G' )) over( true );
			return;
		}
		for (Mob mob : mobs.toArray( new Mob[0] )) if (mob instanceof GunnerDummy && mob.isAlive()) return;
		if (room == Trial.AIM) fought( lost() );
		if (room == Trial.AIM && ++wave < GunnerDummy.Skill.values().length){
			//(whole for the next one: each is to be told from the others)
			mend( Dungeon.hero );
			outfit( Dungeon.hero );
			people();
			Dungeon.hero.interrupt();
			Dungeon.hero.sprite.showStatus( 0xFFCC66, Messages.get( this, "next_" + wave ) );
			return;
		}
		over( true );
	}

	//---- a light on the floor: a room's, or the way out (-1), or the end of the way (-2, only to be seen)

	private class Light extends Group {

		private final int cell, leads;
		private final Halo light;
		private float t = 0;
		//he has to step off it before it asks again
		private boolean on = false;

		Light( int cell, String key, int leads, int color ){
			this.cell = cell;
			this.leads = leads;
			float x = cell % W * 16 + 8, y = cell / W * 16 + 8;
			light = new Halo( 9, color, 0.6f );
			light.point( x, y );
			add( light );
			RenderedTextBlock name = PixelScene.renderTextBlock( Messages.get( TrialLevel.class, key ), 5 );
			name.hardlight( color );
			name.setPos( x - name.width() / 2f, y + 8 );
			PixelScene.align( name );
			add( name );
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			if (leads == 0) lookOut();
			light.am = 0.45f + 0.2f * (float) Math.sin( t * 3 );
			Hero hero = Dungeon.hero;
			visible = heroFOV != null && cell < heroFOV.length && (heroFOV[cell] || visited[cell]);
			if (leads == -2 || hero == null || hero.sprite == null) return;
			if (hero.pos != cell){
				on = false;
				return;
			}
			if (on || hero.sprite.isMoving || !hero.ready || InputHold.on()) return;
			on = true;
			hero.interrupt();
			if (leads == -1) leave();
			else ask( leads, null );
		}
	}

	private static final String ROOM = "room", WAVE = "wave", FRESH = "fresh", WON = "won", GONE = "gone", HP_LEFT = "hp_left", VEST = "vest";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ROOM, room );
		bundle.put( WAVE, wave );
		bundle.put( FRESH, fresh );
		bundle.put( "way", way );
		for (int i = 0; i < 4; i++){
			bundle.put( WON + i, won[i] );
			bundle.put( GONE + i, gone[i] );
			bundle.put( HP_LEFT + i, left[i] );
			bundle.put( "lost" + i, lost[i] );
			bundle.put( "fought" + i, fought[i] );
		}
		if (vest != null) bundle.put( VEST, vest );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		room = bundle.getInt( ROOM );
		wave = bundle.getInt( WAVE );
		fresh = bundle.getBoolean( FRESH );
		way = bundle.contains( "way" ) ? bundle.getInt( "way" ) : fresh ? 1 : 0;
		for (int i = 0; i < 4; i++){
			if (!bundle.contains( WON + i )) continue;
			System.arraycopy( bundle.getIntArray( WON + i ), 0, won[i], 0, Trial.ROOMS );
			System.arraycopy( bundle.getIntArray( GONE + i ), 0, gone[i], 0, Trial.ROOMS );
			if (bundle.contains( HP_LEFT + i )) System.arraycopy( bundle.getIntArray( HP_LEFT + i ), 0, left[i], 0, Trial.ROOMS );
			if (bundle.contains( "lost" + i )) System.arraycopy( bundle.getIntArray( "lost" + i ), 0, lost[i], 0, 3 );
			if (bundle.contains( "fought" + i )) System.arraycopy( bundle.getIntArray( "fought" + i ), 0, fought[i], 0, 3 );
		}
		if (bundle.contains( VEST )) vest = (Vest) bundle.get( VEST );
	}
}
