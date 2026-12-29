package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Halo;

import java.util.ArrayList;

public class BayRaid extends Group {

	private static final int[] WARN = { 600, 300, 60 }; //seconds left

	private final BayLevel level;
	private final int[] outs;
	private final ArrayList<Halo> lights = new ArrayList<>();
	private float t = 0;
	private int warned = 0;
	//asked already, since he came into this one
	private int asked = -1, taxi = -1;
	private boolean over = false, late = false;
	//he fell: this long until he is home, and what shuts out the light meanwhile
	private static final float LIES = 1.8f;
	private float falling = 0;
	private Float lies = null; //how high his picture stood
	private com.watabou.noosa.ColorBlock dark;
	private static BayRaid now;

	public BayRaid( BayLevel level ){
		this.level = level;
		now = this;
		if (Dungeon.hero != null && Dungeon.hero.belongings.pouch == null) com.shatteredpixel.shatteredpixeldungeon.Hideout.pouch( Dungeon.hero );
		outs = level.hisWays();
		int w = level.width();
		for (int o : outs){
			Halo light = new Halo( 17, 0xA8E6B0, 0.5f );
			light.point( o % w * 16 + (level.taxi( o ) ? 16 : 8), o / w * 16 + 8 );
			lights.add( light );
			add( light );
		}
		while (warned < WARN.length && level.left() <= WARN[warned]) warned++;
		//(his printed map: Hideout) the ways out are marked on it
		if (com.shatteredpixel.shatteredpixeldungeon.Hideout.printed()) for (int o : outs) level.mapped[o] = level.visited[o] = true;
		//(the map table's second level: the nearest of them)
		else if (com.shatteredpixel.shatteredpixeldungeon.Hideout.level( com.shatteredpixel.shatteredpixeldungeon.Hideout.Facility.MAP ) > 1){
			int nearest = -1;
			for (int o : outs) if (nearest == -1 || level.distance( o, level.entrance() ) < level.distance( nearest, level.entrance() )) nearest = o;
			if (nearest != -1) level.mapped[nearest] = level.visited[nearest] = true;
		}
		level.ashore( Dungeon.hero );
	}

	private boolean told = false;
	//as he comes in: which ways lead out this time
	private void tell(){
		told = true;
		if (level.turn() > 1) return;
		StringBuilder names = new StringBuilder();
		for (int o : outs) names.append( names.length() == 0 ? "" : ", " ).append( Messages.get( this, level.wayName( o ), BayLevel.taxiPrice() ) );
		GLog.i( Messages.get( this, "ways", names ) );
	}

	@Override
	public void update() {
		super.update();
		t += Game.elapsed;
		for (int i = 0; i < outs.length; i++){
			Halo l = lights.get( i );
			l.visible = (level.visited[outs[i]] || level.heroFOV[outs[i]]) && !level.apart( outs[i] ) && !level.shut( outs[i] );
			l.am = 0.46f + 0.14f * (float) Math.sin( t * 2.4f );
		}
		Hero hero = Dungeon.hero;
		if (falling > 0){
			if (dark != null) dark.alpha( Math.min( 1, 1.25f * (1 - falling / LIES) ) );
			//(he tips over and lies there: the old game's skull is not for this one)
			if (hero != null && hero.sprite != null && lies != null){
				float down = Math.min( 1, (LIES - falling) / 0.3f );
				hero.sprite.origin.set( hero.sprite.width / 2, hero.sprite.height / 2 );
				hero.sprite.angle = (hero.sprite.flipHorizontal ? 90 : -90) * down * down;
				hero.sprite.y = lies + 3 * down * down;
			}
			if ((falling -= Game.elapsed) <= 0) home( level, 0, false );
			return;
		}
		if (over || hero == null || !hero.isAlive() || hero.sprite == null) return;
		if (!Game.away) level.pass( Game.elapsed );
		if (!told) tell();
		int left = level.left();
		if (warned < WARN.length && left <= WARN[warned]){
			GLog.w( Messages.get( this, "left", WARN[warned] / 60 ) );
			while (warned < WARN.length && left <= WARN[warned]) warned++;
		}
		if (left <= 0 && !late){
			late = true;
			if (level.last() > 1){
				hero.interrupt();
				GLog.w( Messages.get( this, "last" ) );
			}
		}
		if (level.last() <= 0){
			com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.closeAll();
			if (hero.ready && !hero.sprite.isMoving) hero.die( this );
			return;
		}
		if (level.fare != null && level.fare.gone){
			com.shatteredpixel.shatteredpixeldungeon.Quests.left( level, taxi );
			level.fare = null;
			com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.closeAll();
			leave();
			return;
		}
		giveBack();
		if (!hero.ready || hero.sprite.isMoving || InputHold.on() || GameScene.showingWindow()) return;
		com.shatteredpixel.shatteredpixeldungeon.Quests.tick( level );
		int in = -1;
		for (int o : outs) if (hero.pos == o || again && level.atWay( hero.pos, o )) in = o;
		boolean tapped = again;
		again = false;
		if (in == -1 || level.shut( in )) asked = -1;
		else if (tapped || in != asked){
			asked = in;
			if (level.taxi( in )){
				taxi = in;
				if (level.fare == null) level.fare = new com.shatteredpixel.shatteredpixeldungeon.items.TaxiFare( level, in );
				com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.showChest( level.fare );
			} else if (level.pass( in ) == null){
				com.shatteredpixel.shatteredpixeldungeon.Quests.left( level, in );
				leave();
			}
			else {
				Item p = passOf( level.pass( in ) );
				if (p == null){
					hero.interrupt();
					GLog.w( Messages.get( this, "gate_none" ) );
				} else {
					p.detach( hero.belongings.backpack );
					GLog.i( Messages.get( this, "gate_text" ) );
					com.shatteredpixel.shatteredpixeldungeon.Quests.left( level, in );
					leave();
				}
			}
		}
	}

	private void leave(){
		com.shatteredpixel.shatteredpixeldungeon.Hideout.tell( Messages.get( this, "what", level.played() / 60, level.played() % 60, level.kills(), level.found() ) );
		again( level );
	}

	//what he had laid out for the driver, when he does not go after all
	private void giveBack(){
		com.shatteredpixel.shatteredpixeldungeon.items.TaxiFare f = level.fare;
		if (f == null || f.notes.isEmpty() || f.gone || com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.openChest == f) return;
		for (Item i : f.notes.toArray( new Item[0] )){
			f.notes.remove( i );
			if (!i.collect( Dungeon.hero.belongings.backpack )) level.drop( i, Dungeon.hero.pos ).sprite.drop();
		}
	}

	//he tapped the way out itself while he stands before it
	private static boolean again = false;
	static void askAgain(){ again = true; }

	private static Item passOf( com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind.Kind kind ){
		for (Item i : Dungeon.hero.belongings) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind && ((com.shatteredpixel.shatteredpixeldungeon.items.valuables.CityFind) i).kind() == kind) return i;
		return null;
	}

	//what he has on him is worth, in bundles
	static int worth(){
		int all = 0;
		if (Dungeon.hero != null) for (Item i : Dungeon.hero.belongings) all += Math.max( 0, i.value() );
		return all;
	}

	//home
	static void again( BayLevel level ){
		Hero hero = Dungeon.hero;
		hero.interrupt();
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow w = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( hero );
		if (w != null) w.detach();
		home( level, hero.HP, hero.buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class ) != null );
	}

	//he fell (Hero.die): all he had on him is lost but what lies in the safe pouch, and he comes to in the hideout
	public static boolean fell( BayLevel level, Hero hero ){
		if (now == null || now.level != level) now = new BayRaid( level );
		if (now.falling > 0) return true;
		hero.interrupt();
		int had = worth();
		int things = hero.belongings.loseAll();
		com.shatteredpixel.shatteredpixeldungeon.actors.Fell.lost( things, had - worth(), hero.belongings.pouch == null ? 0 : hero.belongings.pouch.items.size(), hero.belongings.guns[com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.HOLSTER] );
		hero.HP = 0;
		now.fall();
		return true;
	}

	private void fall(){
		falling = LIES;
		over = true;
		final Hero hero = Dungeon.hero;
		Game.runOnRenderThread( () -> {
			com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.closeAll();
			com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton.reset();
			com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene scene = (com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene) Game.scene();
			dark = new com.watabou.noosa.ColorBlock( com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera.width, com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera.height, 0xFF000000 );
			dark.camera = com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera;
			dark.alpha( 0 );
			scene.addToFront( dark );
			if (hero.sprite != null){
				hero.sprite.interruptMotion();
				hero.sprite.idle();
				hero.sprite.paused = true;
				lies = hero.sprite.y;
			}
		} );
	}

	private static void home( BayLevel level, int before, boolean out ){
		Hero hero = Dungeon.hero;
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.raidOver( before > 0 || out, hero.belongings.fullPack() );
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Agility.raidOver( before > 0 || out );
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.reset();
		level.mend( hero );
		com.shatteredpixel.shatteredpixeldungeon.Hideout.raidOver();
		com.shatteredpixel.shatteredpixeldungeon.Hideout.rest( hero, before, out );
		Raid.over( before > 0 || out );
		HideoutLevel.home( level, hero );
	}
}
