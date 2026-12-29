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
package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.raid.RaidArmor;

import com.shatteredpixel.shatteredpixeldungeon.effects.Bullet;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class TestGun extends Item {

	public static final String AC_AIM = "AIM";
	//hold an angle (Tactics): a cell to watch toward, then waiting keeps it
	public static final String AC_WATCH = "WATCH";

	{
		defaultAction = AC_AIM;
		unique = true;
	}

	public static final String AC_WEAR = "WEAR", AC_OFF = "OFF", AC_HOLD = "HOLD";

	public boolean held( Hero hero ){
		return hero != null && hero.belongings.gunInHand() == this;
	}

	@Override
	public boolean isEquipped( Hero hero ) {
		return hero != null && hero.belongings.gunSlot( this ) >= 0;
	}

	//what a quickslot does with it
	@Override
	public String defaultAction() {
		return held( Dungeon.hero ) ? AC_AIM : isEquipped( Dungeon.hero ) ? AC_HOLD : AC_WEAR;
	}

	@Override
	public boolean keepsBagOpen( String action ) {
		return super.keepsBagOpen( action ) || action.equals( AC_WEAR ) || action.equals( AC_OFF ) || action.equals( AC_HOLD ) || action.equals( AC_FOLD ) || action.equals( AC_LIGHT );
	}

	//he puts away what he holds and takes this one, worn already
	public void takeToHand( Hero hero ){
		int slot = hero.belongings.gunSlot( this );
		if (slot < 0 || hero.belongings.inHand == slot) return;
		hero.belongings.inHand = slot;
		Tactics.stopWatch();
		hero.sprite.operate( hero.pos );
		hero.sprite.showStatus( CharSprite.NEUTRAL, name() );
		playDraw();
		updateQuickslot();
		WndBag.refreshSoon();
		//(with the highest agility the pistol is there at once)
		if (!com.shatteredpixel.shatteredpixeldungeon.actors.hero.Agility.atOnce( this )) hero.spendAndNext( drawTime() );
	}

	public static void drawFrom( Hero hero, int slot ){
		if (hero == null || !hero.hands()) return;
		TestGun gun = hero.belongings.guns[slot], held = hero.belongings.gunInHand();
		if (gun != null)       gun.takeToHand( hero );
		else if (held != null) held.putAway( hero );
		else                   GLog.i( Messages.get( TestGun.class, "none_worn" ) );
	}

	//out of his hands, still worn in its place: takes no time (taking it up again does)
	public void putAway( Hero hero ){
		if (!held( hero )) return;
		hero.belongings.inHand = -1;
		Tactics.stopWatch();
		hero.sprite.idle();
		playWear();
		updateQuickslot();
		WndBag.refreshSoon();
	}

	//into its place, from its menu: an empty one, else the first, and the gun that was there into the bag, or at his
	// feet when there is no room
	private void wear( Hero hero ){
		Belongings b = hero.belongings;
		int slot = b.freeGunSlot( this );
		if (slot < 0) slot = Belongings.slotTakes( Belongings.HOLSTER, this ) ? Belongings.HOLSTER : Belongings.GUN1;
		int quick = Dungeon.quickslot.getSlot( this );
		detachAll( b.backpack );
		TestGun old = b.takeGun( slot );
		b.putGun( slot, this );
		if (quick != -1) Dungeon.quickslot.setSlot( quick, this );
		if (old != null && !old.collect()) Dungeon.level.drop( old, hero.pos ).sprite.drop();
		playWear();
		updateQuickslot();
		WndBag.refreshSoon();
	}

	private void takeOff( Hero hero ){
		Belongings b = hero.belongings;
		int slot = b.gunSlot( this );
		if (slot < 0) return;
		if (!b.backpack.canHold( this )){
			GLog.w( Messages.get( WndBag.class, "no_space" ) );
			return;
		}
		b.takeGun( slot );
		collect();
		updateQuickslot();
		WndBag.refreshSoon();
	}

	//off the floor straight into its place, if that is empty
	@Override
	public boolean doPickUp( Hero hero, int pos ) {
		int slot = hero.belongings.freeGunSlot( this );
		if (slot < 0) return super.doPickUp( hero, pos );
		hero.belongings.putGun( slot, this );
		GameScene.pickUp( this, pos );
		Sample.INSTANCE.play( Assets.Sounds.PICK_UP, 0.7f, Random.Float( 0.93f, 1.07f ) );
		updateQuickslot();
		hero.spendAndNext( pickupDelay() );
		return true;
	}

	@Override
	public void doDrop( Hero hero ) {
		int slot = hero.belongings.gunSlot( this );
		if (slot >= 0) hero.belongings.takeGun( slot );
		super.doDrop( hero );
	}

	//damage of one round, or of each pellet of a shell
	public abstract int damage();

	//how many fly off at one pull: the pellets of a shell, each anywhere in the circle
	public int pellets(){
		return 1;
	}
	//cells within which the circle stays small
	public abstract int baseSure();
	public int sure(){
		GunPart p = part( GunPart.SIGHT );
		return baseSure() + (p == null ? 0 : p.kind().sure);
	}
	//the kind of gun: its usual rate of fire (rounds a minute), which sets how many rounds one turn can fire (rpm,
	// maxRounds), and its hasty shot
	public enum Family {
		//rate of fire (rounds a minute; for one fired by the finger, as fast as it can be fired well); the rounds of a hasty
		// shot (fired the moment someone is first seen, no time to aim; how wide it goes: hastySpread)
		// effective: cells within which a round does its full damage (effectiveRange)
		PISTOL(        400, 1, 5  ),
		SMG(           900, 3, 6  ),
		ASSAULT_RIFLE( 650, 2, 9  ),
		LMG(           700, 4, 10 ),
		SHOTGUN(       400, 1, 4  ),
		SEMI_RIFLE(    450, 1, 11 ),
		DMR(           450, 1, 14 ),
		SNIPER(        50,  1, 20 );

		public final int rpm, hastyRounds, effective;

		Family( int rpm, int hastyRounds, int effective ){
			this.rpm = rpm;
			this.hastyRounds = hastyRounds;
			this.effective = effective;
		}

		public String title(){
			return Messages.get( TestGun.class, "family_" + name() );
		}
	}

	public abstract Family family();

	public abstract int baseErgonomics();
	public int ergonomics(){
		int e = baseErgonomics() + (stockless() ? BARE_ERGO : 0) + (folded ? FOLDED_ERGO : 0);
		for (GunPart p : counting()) e += p.kind().ergo;
		return Math.max( 10, Math.min( 100, e ) );
	}
	// Accuracy, 0 to 100: how small its circle is up close (spread)
	public abstract int baseAccuracy();
	public int accuracy(){ return baseAccuracy(); }
	// Noise: cells within which enemies hear it fired (Tactics.heard)
	public abstract int baseNoise();
	public int noise(){
		int n = baseNoise();
		GunPart p = part( GunPart.MUZZLE );
		if (p != null && p.kind().noise > 0) n = Math.max( 2, n - p.kind().noise - (round() != null && round().quiet() ? 2 : 0) );
		return n;
	}

	//---- parts (GunPart)

	public final GunPart[] parts = new GunPart[GunPart.PLACES];

	{
		if (ownStock() != null) parts[GunPart.STOCK] = new GunPart( ownStock() );
	}

	//the stock it comes with, if it can be taken off; without any: it climbs more, but is handier
	public GunPart.Kind ownStock(){ return null; }
	private static final float BARE_CLIMB = 1.35f;
	private static final int BARE_ERGO = 4;

	//what lies under a rubber pad on the butt (SUPERCELL): the stock itself stays on
	private GunPart under = null;

	boolean stockless(){ return ownStock() != null && parts[GunPart.STOCK] == null; }

	//the parts that change its numbers: all but its own stock, and what is under a pad too
	private java.util.ArrayList<GunPart> counting(){
		java.util.ArrayList<GunPart> all = new java.util.ArrayList<>();
		for (GunPart p : parts) if (p != null && p.kind() != ownStock()) all.add( p );
		if (under != null && under.kind() != ownStock() && parts[GunPart.STOCK] != null && parts[GunPart.STOCK].kind().pad()) all.add( under );
		return all;
	}

	public String rig(){ return ""; }
	public String places(){ return ""; }
	public String opens(){ return ""; }

	public java.util.ArrayList<String> marks(){
		java.util.ArrayList<String> all = new java.util.ArrayList<>( java.util.Arrays.asList( rig().split( " " ) ) );
		return all;
	}

	//(what is on it already has its place)
	public boolean hasPlace( int place ){ return parts[place] != null || stays( place ); }

	private boolean stays( int place ){
		if (place == GunPart.DEVICE2) return family() != Family.PISTOL && stays( GunPart.DEVICE );
		char l = GunPart.LETTERS.charAt( place );
		if (places().indexOf( l ) >= 0) return true;
		for (int i : new int[]{ GunPart.HANDGUARD, GunPart.STOCK }) if (parts[i] != null && parts[i].kind().opens().indexOf( l ) >= 0) return true;
		return false;
	}

	public boolean mayOpen( int place ){ return place == GunPart.DEVICE2 ? family() != Family.PISTOL && mayOpen( GunPart.DEVICE ) : opens().indexOf( GunPart.LETTERS.charAt( place ) ) >= 0; }

	@Override
	public int gridW(){
		GunArt.Gun g = GunArt.gun( art() );
		if (g == null) return 3;
		//(a pistol with a stock put on it is longer)
		boolean longer = parts[GunPart.STOCK] != null && parts[GunPart.STOCK].kind() == GunPart.Kind.GLR17;
		return g.w + (longer ? 1 : 0) - (folded ? 1 : 0);
	}

	@Override
	public int gridH(){
		GunArt.Gun g = GunArt.gun( art() );
		if (g == null) return 1;
		return g.h + (magLook() >= 0 && g.tall[magLook()] ? 1 : 0);
	}

	//which of its magazines is seen on it (GunArt); -1: none
	int magLook(){ return -1; }

	@Override
	public int gridLook(){ return GunLook.key( this ).hashCode(); }

	private boolean folded = false;
	private static final float FOLDED_CLIMB = 1.35f;
	private static final int FOLDED_ERGO = 6;
	public static final String AC_FOLD = "FOLD";

	public boolean folded(){ return folded; }

	public boolean canFold(){
		GunPart s = parts[GunPart.STOCK];
		if (s != null && s.kind().pad()) return false;
		return s != null && s.kind().folds();
	}

	public void fold( Hero hero ){
		if (!canFold()) return;
		folded = !folded;
		if (!Cells.settle( this )){
			folded = !folded;
			GLog.w( Messages.get( WndBag.class, "no_space" ) );
			return;
		}
		Sample.INSTANCE.play( folded ? "sounds/part_off.wav" : "sounds/part_on.wav", 0.8f, Random.Float( 0.97f, 1.03f ) ); //his own
		updateQuickslot();
		WndBag.refreshSoon();
		hero.sprite.operate( hero.pos );
		hero.spendAndNext( 1f );
	}

	public GunPart part( int place ){ return parts[place]; }

	//where this part goes: of the two places for devices the one with its like in it (a light for a light, a laser for a laser), else the empty one
	public int placeFor( GunPart p ){
		int place = p.kind().place;
		if (place != GunPart.DEVICE || !hasPlace( GunPart.DEVICE2 )) return place;
		for (int i : DEVICES) if (parts[i] != null && (parts[i].kind().light() > 0) == (p.kind().light() > 0)) return i;
		return parts[GunPart.DEVICE] == null ? GunPart.DEVICE : GunPart.DEVICE2;
	}

	private static final int[] DEVICES = { GunPart.DEVICE, GunPart.DEVICE2 };

	//puts it on, for whoever makes the gun
	public TestGun fitted( GunPart.Kind... kinds ){
		for (GunPart.Kind k : kinds){
			GunPart p = new GunPart( k );
			if (p.fits( this )) parts[placeFor( p )] = p;
		}
		return this;
	}

	public boolean suppressed(){
		GunPart p = part( GunPart.MUZZLE );
		return p != null && p.kind().suppressor();
	}

	public GunPart.Scope scope(){
		GunPart p = part( GunPart.SIGHT );
		return p == null ? null : p.kind().scope();
	}

	//the light on it, if it has one, and whether it is on
	public boolean lightOn = false;

	public GunPart.Kind light(){
		//(of two the one that reaches farther)
		GunPart.Kind best = null;
		for (int i : DEVICES) if (parts[i] != null && parts[i].kind().light() > (best == null ? 0 : best.light())) best = parts[i].kind();
		return best;
	}

	public static boolean fixedHere( int place ){
		return (place == GunPart.STOCK || place == GunPart.HANDGUARD || place == GunPart.PISTOL) && Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
	}

	//what stands in the way of putting this part on, or null
	public String refuses( GunPart p ){
		if (!p.couldFit( this )) return Messages.get( GunPart.class, "does_not_fit", name() );
		if (!hasPlace( p.kind().place )) return needs( p.kind().place );
		if (fixedHere( p.kind().place )) return Messages.get( GunPart.class, "fixed" );
		return null;
	}

	//what it takes before there is this place on it
	public String needs( int place ){
		return Messages.get( GunPart.class, places().indexOf( 'H' ) < 0 ? "needs_chassis" : place == GunPart.GRIP ? "needs_rail" : "needs_guard" );
	}

	//puts this part on, wherever he has it; the old one goes where it was, else into his bags, else at his feet
	public void fit( Hero hero, GunPart p ){ fit( hero, p, placeFor( p ) ); }

	public void fit( Hero hero, GunPart p, int place ){
		String no = refuses( p );
		if (no != null){
			GLog.w( no );
			return;
		}
		GunPart old = parts[place], below = under;
		//(it may not have the room to become longer)
		boolean was = folded;
		folded &= place != GunPart.STOCK;
		parts[place] = p;
		if (!Cells.settle( this, p )){
			parts[place] = old;
			folded = was;
			GLog.w( Messages.get( WndBag.class, "no_space" ) );
			return;
		}
		com.shatteredpixel.shatteredpixeldungeon.items.InBox.keep();
		p.detachAll( hero.belongings.backpack );
		if (p.kind().pad() && old != null && !old.kind().pad()){
			under = old;
			old = null;
		} else if (place == GunPart.STOCK && !p.kind().pad() && below != null){
			under = null;
			give( hero, below );
		}
		if (old != null) give( hero, old );
		shut( hero );
		fitted( hero, "sounds/part_on.wav" );
	}

	public void unfit( Hero hero, int place ){
		if (parts[place] == null || fixedHere( place )) return;
		GunPart old = parts[place];
		parts[place] = place == GunPart.STOCK ? under : null;
		if (place == GunPart.STOCK) under = null;
		if (place == GunPart.STOCK && !canFold()){
			boolean was = folded;
			folded = false;
			if (was && !Cells.settle( this )){
				folded = true;
				parts[place] = old;
				GLog.w( Messages.get( WndBag.class, "no_space" ) );
				return;
			}
		}
		give( hero, old );
		shut( hero );
		fitted( hero, "sounds/part_off.wav" );
	}

	//what sat on a rail that is gone comes off with it
	private void shut( Hero hero ){
		for (int i : new int[]{ GunPart.GRIP, GunPart.DEVICE, GunPart.DEVICE2, GunPart.PISTOL }){
			if (parts[i] == null || stays( i )) continue;
			GunPart p = parts[i];
			parts[i] = null;
			give( hero, p );
		}
	}

	//down to its bare body; how many things came off
	public int strip(){
		int n = 0;
		for (int i = 0; i < parts.length; i++) if (parts[i] != null){
			parts[i] = null;
			n++;
		}
		under = null;
		folded = lightOn = false;
		return n;
	}

	private void give( Hero hero, GunPart old ){
		if (!old.collect( hero.belongings.backpack )) Dungeon.level.drop( old, hero.pos ).sprite.drop();
	}

	private void fitted( Hero hero, String sound ){
		Sample.INSTANCE.play( sound, 0.8f, Random.Float( 0.97f, 1.03f ) ); //his own
		if (light() == null) lightOn = false;
		GunSounds.need( this );
		updateQuickslot();
		WndBag.refreshSoon();
		if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).idle();
		//(at home it takes no time)
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel && hero.hands()){
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( GunPart.TIME );
		}
	}

	private static final String PARTS = "parts", LIGHT = "light_on", UNDER = "under_pad", FOLDED = "folded";

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle( bundle );
		java.util.ArrayList<GunPart> on = new java.util.ArrayList<>();
		for (GunPart p : parts) if (p != null) on.add( p );
		bundle.put( PARTS, on );
		if (under != null) bundle.put( UNDER, under );
		bundle.put( LIGHT, lightOn );
		bundle.put( FOLDED, folded );
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//(one saved before there were parts: as it comes)
		if (bundle.contains( PARTS )){
			java.util.Arrays.fill( parts, null );
			for (com.watabou.utils.Bundlable b : bundle.getCollection( PARTS )) if (b instanceof GunPart){
				int at = ((GunPart) b).kind().place;
				parts[at == GunPart.DEVICE && parts[at] != null ? GunPart.DEVICE2 : at] = (GunPart) b;
			}
			//(a light and a laser in one, from before they were told apart: both, where there is room)
			GunPart both = parts[GunPart.DEVICE];
			if (both != null && both.joined){
				if (!both.couldFit( this )) parts[GunPart.DEVICE] = new GunPart( GunPart.Kind.KLESCH2U );
				if (hasPlace( GunPart.DEVICE2 ) && parts[GunPart.DEVICE2] == null) parts[GunPart.DEVICE2] = new GunPart( GunPart.Kind.TBL );
			}
			under = bundle.contains( UNDER ) ? (GunPart) bundle.get( UNDER ) : null;
			lightOn = bundle.getBoolean( LIGHT );
			//(one saved before its stock could be changed: with its own)
			if (parts[GunPart.STOCK] == null && ownStock() == GunPart.Kind.AKSFOLD && !bundle.contains( FOLDED )) parts[GunPart.STOCK] = new GunPart( ownStock() );
			folded = bundle.getBoolean( FOLDED ) && canFold();
		}
	}

	//how far along its picture this place is, 0 to 1 (WndGear)
	public float at( int place ){ return GunLook.share( this, place ); }

	//its name in the drawings (GunArt)
	public String art(){ return null; }

	//its picture with what is on it (GunLook)
	@Override
	public Image gridIcon(){ return GunLook.of( this, false ); }

	@Override
	public Image wornIcon(){ return GunLook.of( this, true ); }

	//which sounds its shot has: its own, or through a suppressor those of its calibre
	protected String voice( String own ){
		if (!suppressed()) return own;
		for (String m : marks()) switch (m){
			case "9":   return "sup_9";
			case "45":  return "sup_45";
			case "545": return "sup_545";
			case "556": return "sup_556";
			case "12":  return "sup_12";
			default: break;
		}
		return "sup_762";
	}

	//holdTime for so many seconds between the rounds with nothing fitted to it (roundTime)
	protected float aimed( float seconds ){ return seconds / (0.6f + 0.008f * baseErgonomics()); }

	//turns to take it in hand in place of another
	public float drawTime(){
		return ergonomics() >= 75 ? 0.5f : ergonomics() >= 40 ? 1f : 1.5f;
	}

	//cells the circle is wider by, fired in haste
	public float hastySpread(){
		float k = 5f / ergonomics();
		//(two lasers do no more than the better of them)
		float laser = 1f;
		for (GunPart p : counting()){
			if (p.kind().place == GunPart.DEVICE) laser = Math.min( laser, p.kind().hasty );
			else k *= p.kind().hasty;
		}
		return k * laser;
	}

	public static final float RPM_PER_ROUND = 650f / 5f;

	//rounds a minute: its family's, unless the gun says otherwise
	public int rpm(){
		return family().rpm;
	}

	//most rounds one press (one turn) can fire
	public int maxRounds(){
		return Math.max( 1, Math.round( rpm() / RPM_PER_ROUND ) );
	}

	//seconds between the rounds of a burst, as it really fires (AK: 650 a minute, 0.09). A gun of one round a turn has none:
	// its rpm only says how many rounds a turn
	public float roundGap(){
		return Math.min( 0.12f, 60f / rpm() );
	}

	//rounds of a hasty shot: its family's, no more than a turn can fire
	public int hastyRounds(){
		return Math.min( family().hastyRounds, maxRounds() );
	}

	public static final float FOLLOW_UP = 1.5f;

	public static float followUp( float lastShot ){
		return Actor.now() - lastShot <= Actor.TICK + 0.01f ? FOLLOW_UP : 1f;
	}
	//seconds of holding for each further round, before its ergonomics (roundTime)
	public abstract float holdTime();

	public float roundTime(){
		return holdTime() * (0.6f + 0.008f * ergonomics());
	}
	public abstract float baseVertical();
	public abstract float baseHorizontal();

	public float verticalRecoil(){
		float k = baseVertical() * (stockless() ? BARE_CLIMB : 1f) * (folded ? FOLDED_CLIMB : 1f) * (round() == null ? 1f : round().recoil());
		for (GunPart p : counting()) k *= p.kind().climb;
		return k;
	}

	public float horizontalRecoil(){
		float k = baseHorizontal() * (round() == null ? 1f : round().recoil());
		for (GunPart p : counting()) k *= p.kind().side;
		return k;
	}

	//a sideways knock for one round, up to horizontalRecoil, either way
	public float horizontalKick(){
		return Random.Float( -horizontalRecoil(), horizontalRecoil() );
	}
	//rounds ready to fire (MagGun: the chamber and the magazine). Guns without magazines never run dry.
	public int loaded(){
		return Integer.MAX_VALUE;
	}
	//one round has gone (RecoilAim, as it is heard)
	public void spendRound(){}

	public static void showRound( Char ch, TestGun gun, int origin, PointF from, PointF to, boolean dust ){
		boolean dark = Dungeon.level.farSight() && com.shatteredpixel.shatteredpixeldungeon.actors.Sky.now().dark > 0;
		Bullet b = new Bullet( from, to, dust );
		if (dark){
			b.overNight = true;
			GameScene.effectOverFog( b );
		} else GameScene.effect( b );
		com.shatteredpixel.shatteredpixeldungeon.effects.MuzzleFlash.of( ch, gun, origin, from, to );
	}

	//how much of the flash at its muzzle is left with what is on it, and how large the flame is (MuzzleFlash)
	public float flash(){
		GunPart p = part( GunPart.MUZZLE );
		return p == null ? 1f : p.kind().flash();
	}
	public float flameSize(){
		return pellets() > 1 ? .95f : family() == Family.PISTOL ? .6f : verticalRecoil() > .5f ? .9f : .75f;
	}

	//how far off its true line a round may be seen to start (world pixels), and that as a share of the way it goes (0.1:
	// under 6 degrees aslant)
	private static final float OFF_LINE = 3f, OFF_SHARE = 0.1f;

	public static PointF[] path( Char ch, int origin, PointF sent, PointF end, int cell ){
		int w = Dungeon.level.width();
		float ox = (origin % w + 0.5f) * DungeonTilemap.SIZE, oy = (origin / w + 0.5f) * DungeonTilemap.SIZE;
		PointF to = null;
		if (sent != null && end != null){
			float sx = (sent.x + 0.5f) * DungeonTilemap.SIZE - ox, sy = (sent.y + 0.5f) * DungeonTilemap.SIZE - oy;
			float toSent = (float)Math.hypot( sx, sy );
			float k = (float)Math.hypot( (end.x + 0.5f) * DungeonTilemap.SIZE - ox, (end.y + 0.5f) * DungeonTilemap.SIZE - oy ) / Math.max( 0.01f, toSent );
			if (toSent >= 0.3f * DungeonTilemap.SIZE) to = new PointF( ox + sx * k, oy + sy * k );
		}
		if (to == null) to = trailEnd( cell, end );

		float way = (float)Math.max( 1, Math.hypot( to.x - ox, to.y - oy ) );
		float dx = (to.x - ox) / way, dy = (to.y - oy) / way;
		PointF m = null;
		if (ch.sprite instanceof HeroSprite) m = ((HeroSprite) ch.sprite).muzzle();
		else if (ch.sprite instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.RaiderSprite) m = ((com.shatteredpixel.shatteredpixeldungeon.sprites.RaiderSprite) ch.sprite).muzzle();
		if (m == null) m = new PointF( (ch.pos % w + 0.5f) * DungeonTilemap.SIZE, (ch.pos / w + 0.35f) * DungeonTilemap.SIZE );
		if (origin != ch.pos) m.offset( (origin % w - ch.pos % w) * DungeonTilemap.SIZE / 2f, (origin / w - ch.pos / w) * DungeonTilemap.SIZE / 2f );
		//along the line and beside it. At least clear of his body: he is drawn taller above the middle of his cell
		float along = (m.x - ox) * dx + (m.y - oy) * dy, beside = (m.x - ox) * -dy + (m.y - oy) * dx;
		if (origin == ch.pos) along = Math.max( along, dx * dx * 8 + dy * dy * (dy < 0 ? 13 : 8) );
		along = Math.min( along, way / 2 );
		float off = Math.min( OFF_LINE, (way - along) * OFF_SHARE );
		beside = Math.max( -off, Math.min( off, beside ) );
		return new PointF[]{ new PointF( ox + dx * along - dy * beside, oy + dy * along + dx * beside ), to };
	}

	//its picture in his hands (HeroSprite, Assets.Sprites.GUNS_HELD): its row there, or -1 for none yet, and its length
	public int heldRow(){
		return -1;
	}

	public int heldLength(){
		return 0;
	}

	//where that picture is: x, y, width, height, the hand on the grip (x, y in it), the row of the muzzle
	public int[] heldPicture(){
		return new int[]{ 0, heldRow() * 4, heldLength(), 4, 0, 1, 0 };
	}

	//the same as it is now: with a silencer on it is longer (art/tools/HeldLong.java)
	public final int[] inHands(){
		int[] p = heldPicture();
		return suppressed() && heldRow() >= 0 ? new int[]{ p[0] + 24, p[1], p[2] + 3, p[3], p[4], p[5], p[6] } : p;
	}

	//held in both hands, drawn in to the shoulder to aim (hero_*_long.png)
	public boolean longGun(){
		return false;
	}

	public void playEnemyShot( boolean near, PointF off ){
		if (!near) playFrom( nextRifle( RIFLE_FAR ), off, 0.4f, SHOT_FALL, Random.Float( 0.96f, 1.04f ) );
		else       playFrom( nextRifle( off.length() <= 3.5f ? RIFLE : RIFLE_MID ), off, 0.62f, SHOT_FALL, Random.Float( 0.96f, 1.04f ) );
	}

	//what is heard when someone else loads it: one sound, `volume` by how near he is (GunnerDummy.reload)
	public void playEnemyReload( int cell, float volume ){
		playAt( Assets.Sounds.UNLOCK, cell, volume, 0, 1.1f );
	}

	//someone else works it by hand after the shot (a pump gun), so many seconds after; 0: nothing to hear
	public float enemyActionAfter(){
		return 0;
	}

	public void playEnemyAction( int cell ){}

	//in his own hands, the i-th of n rounds: only the last has the long tail, or the tails of a burst pile up
	protected static void playRifle( int i, int n ){
		Sample.INSTANCE.play( nextRifle( i == n - 1 ? RIFLE_END : RIFLE_BURST ), 1f, Random.Float( 0.97f, 1.03f ) );
	}

	public void playCase(){
		dropCase( CASE_STEEL_OUT, CASE_STEEL );
	}

	protected static void dropCase( String[] out, String[] floor ){
		lastCase++;
		Sample.INSTANCE.playDelayed( out[lastCase % out.length], 0.045f, 0.38f * 0.75f, 0.38f, Random.Float( 0.94f, 1.06f ) );
		float v = 0.51f * Random.Float( 0.8f, 1.2f ), side = Random.Float( 0.2f, 0.5f );
		Sample.INSTANCE.playDelayed( floor[lastCase % floor.length], Random.Float( 0.17f, 0.29f ), v * (1f - side), v, Random.Float( 0.93f, 1.07f ) );
	}

	private static int lastCase = 0;
	private static final String[] CASE_STEEL = { Assets.Sounds.CASE_STEEL_1, Assets.Sounds.CASE_STEEL_2, Assets.Sounds.CASE_STEEL_3, Assets.Sounds.CASE_STEEL_4 };
	private static final String[] CASE_STEEL_OUT = { Assets.Sounds.CASE_STEEL_OUT_1, Assets.Sounds.CASE_STEEL_OUT_2, Assets.Sounds.CASE_STEEL_OUT_3 };

	//never the same recording twice in a row: a burst of one sounds like a machine
	private static String nextRifle( String[] shots ){
		lastRifle = (lastRifle + 1 + Random.Int( shots.length - 1 )) % shots.length;
		return shots[lastRifle];
	}

	public static final float SHOT_FALL = 0.05f, STOP_FALL = 0.18f, HIT_FALL = 0.28f;

	//a sound from `off` cells away: quieter the farther, more on its side (stereo ones are not moved sideways)
	// (nothing from right beside him while the doctor's ability works: Hush)
	public static boolean fromAfar = false;
	private static boolean apart = false;
	//seconds until it is heard (a voice comes a moment after the hit)
	static float late = 0;
	// From behind a wall it is heard dull (GunSounds.through), if it has a dull twin. Returns how freely it came: 1 nothing between
	public static float playFrom( String sound, PointF off, float volume, float fall, float pitch ){
		if (!apart && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.on() && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.covers( cellAt( off ) )) return 0;
		volume = Math.min( 1f, volume / (1f + fall * off.length()) * com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.loud( sound ) );
		//(his ears ring)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Deafened.on( Dungeon.hero )) volume *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Deafened.DULL;
		float side = Math.max( -1f, Math.min( 1f, off.x / 6f ) ) * 0.5f;
		String wall = GunSounds.wall( sound );
		float open = wall == null ? 1f : apart ? 0.05f : GunSounds.through( cellAt( off ) ), left = volume * (side > 0 ? 1f - side : 1f), right = volume * (side < 0 ? 1f + side : 1f);
		fromAfar = true;
		if (open > 0.03f){
			float k = (float) Math.sqrt( open );
			Sample.INSTANCE.playDelayed( sound, late, left * k, right * k, pitch );
		}
		if (open < 0.97f){
			float k = (float) Math.sqrt( 1f - open );
			Sample.INSTANCE.playDelayed( wall, late, left * k, right * k, pitch );
		}
		fromAfar = false;
		return open;
	}

	//the cell `off` cells from him (a round in the face of a wall: the wall's)
	static int cellAt( PointF off ){
		int w = Dungeon.level.width(), pos = Dungeon.hero.pos;
		return Math.round( pos % w + off.x * 1.02f ) + w * Math.round( pos / w + off.y * 1.02f );
	}

	private static float noticedAt = -1;
	public static void notice( int cell ){
		if (Math.abs( com.watabou.noosa.Game.timeTotal - noticedAt ) < 0.5f) return;
		noticedAt = com.watabou.noosa.Game.timeTotal;
		playAt( Assets.Sounds.NOTICE, cell, 0.5f, LOUD_FALL, Random.Float( 0.96f, 1.04f ) );
	}

	public static final float SMALL_FALL = 0.28f, LOUD_FALL = 0.12f;
	public static void playAt( String sound, int cell, float volume, float fall, float pitch ){
		if (Dungeon.hero == null || Dungeon.level == null || cell < 0){
			Sample.INSTANCE.play( sound, volume, pitch );
			return;
		}
		int w = Dungeon.level.width(), at = Dungeon.level.groundOf( cell ), ear = Dungeon.level.groundOf( Dungeon.hero.pos );
		//(on another floor: through the ceiling, dull)
		apart = Dungeon.level.apart( cell );
		playFrom( sound, new PointF( at % w - ear % w, at / w - ear / w ), apart ? volume * 0.6f : volume, fall, pitch );
		apart = false;
	}

	protected static final String[] RIFLE = { Assets.Sounds.RIFLE_SHOT_1, Assets.Sounds.RIFLE_SHOT_2, Assets.Sounds.RIFLE_SHOT_3, Assets.Sounds.RIFLE_SHOT_4 };
	private static final String[] RIFLE_BURST = { Assets.Sounds.RIFLE_BURST_1, Assets.Sounds.RIFLE_BURST_2, Assets.Sounds.RIFLE_BURST_3, Assets.Sounds.RIFLE_BURST_4 };
	private static final String[] RIFLE_END = { Assets.Sounds.RIFLE_END_1, Assets.Sounds.RIFLE_END_2, Assets.Sounds.RIFLE_END_3, Assets.Sounds.RIFLE_END_4 };
	private static final String[] RIFLE_MID = { Assets.Sounds.RIFLE_MID_1, Assets.Sounds.RIFLE_MID_2, Assets.Sounds.RIFLE_MID_3, Assets.Sounds.RIFLE_MID_4 };
	private static final String[] RIFLE_FAR = { Assets.Sounds.RIFLE_FAR_1, Assets.Sounds.RIFLE_FAR_2 };
	private static int lastRifle = 0;

	//its sounds, each gun its own (P365); these stand in for the guns that have none yet
	public void playShot(){
		Sample.INSTANCE.play( Assets.Sounds.BLAST, 0.35f, Random.Float( 1.7f, 1.9f ) );
	}

	//the i-th of the n rounds of one press, as it leaves (RecoilAim)
	public void playRound( int i, int n ){
		playShot();
	}

	public void playHold( int i ){
		Sample.INSTANCE.play( Assets.Sounds.GUN_GRIP, 0.5f * (1f + 0.08f * i), Random.Float( 0.98f, 1.02f ) );
	}

	public void playClick(){
		Sample.INSTANCE.play( Assets.Sounds.CLICK, 1f, 0.6f );
	}

	//out of its place into his hands
	public void playDraw(){
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.8f, 1.2f );
	}

	//into its place
	public void playWear(){
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.8f, 1f );
	}

	//up to his eye, about to aim (RecoilAim)
	public void playRaise(){
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.8f, 1.3f );
	}

	//the trigger with nothing to fire: only a click
	public void dryClick( Hero hero ){
		playClick();
		hero.sprite.showStatus( CharSprite.WARNING, Messages.get( TestGun.class, "click" ) );
		GLog.w( Messages.get( TestGun.class, "dry" ) );
	}

	//rounds fired by itself at an enemy stepping into the watched fan (Tactics)
	public int watchRounds(){
		return Math.min( 3, maxRounds() );
	}

	public float watchLoose(){
		return family() == Family.SNIPER || family() == Family.DMR ? 2f : 1f;
	}

	public static final float SPREAD = 0.4f, SPREAD_GROW = 0.07f;

	public float spreadGrow(){
		GunPart.Scope s = scope();
		return s == null ? SPREAD_GROW : SPREAD_GROW * (1f - s.power * (family() == Family.SNIPER ? 0.065f : 0.03f));
	}

	public float spread( int from, int to ){
		int w = Dungeon.level.width();
		float d = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.flat( from, to );
		float near = SPREAD * (1f - accuracy() / 100f), k = round() == null ? 1f : round().circle();
		for (GunPart p : counting()) k *= p.kind().circle;
		//(someone at arm's length, through glass that enlarges)
		GunPart.Scope s = scope();
		if (s != null && d < s.near) k *= 1.5f;
		if (d <= sure()) return near * k + clumsy( d );
		return (near + spreadGrow() * (d - sure())) * k;
	}

	private static final float CLOSE = 6f, CLOSE_LONG = 0.3f, CLOSE_GLASS = 0.25f;

	private float clumsy( float d ){
		GunPart.Scope s = scope();
		float wide = family() == Family.SNIPER && d < CLOSE ? CLOSE_LONG * (CLOSE - d) / CLOSE : 0;
		if (s != null && d < s.near) wide += CLOSE_GLASS * (s.near - d) / s.near;
		return wide;
	}

	//the cell a point (in cells, cell centres on whole numbers) is in
	public static int pointCell( float x, float y ){
		int w = Dungeon.level.width(), h = Dungeon.level.height();
		int cx = Math.max( 0, Math.min( w - 1, Math.round( x ) ) );
		int cy = Math.max( 0, Math.min( h - 1, Math.round( y ) ) );
		return cx + w * cy;
	}

	public static final int FLY = 60;
	public static float flyX, flyY;

	public static int fly( int from, float tx, float ty, Char shooter ){
		Level l = Dungeon.level;
		int w = l.width(), h = l.height();
		float x = from % w, y = from / w;
		flyX = x;
		flyY = y;
		flyK = 1f;
		float dx = tx - x, dy = ty - y;
		float len = (float)Math.hypot( dx, dy );
		if (len < 0.01f) return from;
		dx /= len;
		dy /= len;
		int last = from;
		int cover = -1, sentTo = pointCell( tx, ty );
		float coverX = 0, coverY = 0;
		for (float t = 0.05f; t <= FLY; t += 0.05f){
			float px = x + dx * t, py = y + dy * t;
			int cx = Math.round( px ), cy = Math.round( py );
			if (cx < 0 || cy < 0 || cx >= w || cy >= h) break;
			int c = cx + w * cy;
			if (l.losBlocking[c] && c != from && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( c ) == null && !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.clears( from, sentTo, c )){
				boolean beside = Dungeon.level.adjacent( c, from ) || (shooter != null && Dungeon.level.adjacent( c, shooter.pos ));
				if (wallStops( c, px - cx, py - cy, beside ? COVER_GRAZE : GRAZE )){
					last = c;
					break;
				}
				continue;
			}
			if (cover < 0 && l.solid[c] && c != from && t >= len - 0.5f && !l.glass( c )){
				//through its middle part, or sent right at it; drawn ending near its middle
				float middle = (cx - x) * dx + (cy - y) * dy, off = Math.abs( (cx - x) * dy - (cy - y) * dx );
				if (off <= COVER_WIDE || Math.round( tx ) == cx && Math.round( ty ) == cy){
					cover = c;
					float stop = Math.max( t, middle - 0.1f );
					coverX = x + dx * stop;
					coverY = y + dy * stop;
				}
			}
			flyX = px;
			flyY = py;
			if (c == last) continue;
			Char ch = Actor.findChar( c );
			last = c;
			if (ch != null && ch != shooter && c != from){
				//how well it goes into him, by how far before or past him the point it was sent at is (bodyHit);
				// sent too far past him, it goes over his head and on
				float k = bodyHit( from, tx, ty, c );
				if (k <= 0) continue;
				flyK = k;
				return c;
			}
		}
		if (cover >= 0){
			flyX = coverX;
			flyY = coverY;
			return cover;
		}
		return last;
	}

	private static final float COVER_WIDE = 0.4f;

	public static final float SOLID = 0.5f, FAR = 1.5f, LOW = 0.4f;
	//of the last round flown (fly): its share of the damage, 1 for full
	public static float flyK = 1f;

	public static float bodyHit( int from, float tx, float ty, int c ){
		float along = along( from, tx, ty, c );
		float a = Math.abs( along );
		if (a <= SOLID) return 1f;
		if (along > FAR) return 0f;
		if (a >= FAR) return LOW;
		return 1f - (1f - LOW) * (a - SOLID) / (FAR - SOLID);
	}

	//how far past the middle of cell c (less than 0: before it) the point (tx, ty) is, along the line from `from`
	public static float along( int from, float tx, float ty, int c ){
		int w = Dungeon.level.width();
		float ox = from % w, oy = from / w;
		float dx = tx - ox, dy = ty - oy;
		float len = (float)Math.hypot( dx, dy );
		if (len < 0.01f) return 0;
		return ((tx - c % w) * dx + (ty - c / w) * dy) / len;
	}

	//how far beside the line of fire (from `from` through (tx, ty)) the middle of cell c is
	public static float beside( int from, float tx, float ty, int c ){
		int w = Dungeon.level.width();
		float ox = from % w, oy = from / w;
		float dx = tx - ox, dy = ty - oy;
		float len = (float)Math.hypot( dx, dy );
		if (len < 0.01f) return 0;
		return Math.abs( (c % w - ox) * dy - (c / w - oy) * dx ) / len;
	}

	//before a shot: the share of damage a round sent at (tx, ty) would do to whoever it would reach (0: no one)
	public static float aimHit( int from, float tx, float ty, Char shooter ){
		int c = fly( from, tx, ty, shooter );
		Char ch = Actor.findChar( c );
		return ch != null && ch != shooter ? flyK : 0f;
	}

	//how much of a wall's cell, on each side that faces open ground, a round can pass through (cells). Where the wall
	// goes on into the next wall cell it is whole, so no round slips between two walls side by side.
	public static final float GRAZE = 0.2f;
	//the same for a wall right beside the shooter (his cover): almost all of it on its open sides
	public static final float COVER_GRAZE = 0.45f;

	public static boolean lineClear( int a, int b ){
		Level l = Dungeon.level;
		int w = l.width();
		float ax = a % w, ay = a / w, dx = b % w - ax, dy = b / w - ay;
		float len = (float)Math.hypot( dx, dy );
		if (len < 0.01f) return true;
		int steps = (int)Math.ceil( len / 0.05f ), last = -1;
		boolean up = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( a ) != null || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( b ) != null;
		for (int s = 1; s < steps; s++){
			float t = s / (float)steps;
			float px = ax + dx * t, py = ay + dy * t;
			int cx = Math.round( px ), cy = Math.round( py );
			int c = cx + w * cy;
			if (up && c != last && c != a && c != b && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.roof( a, b, c )) return false;
			last = c;
			if (c == a || c == b || !l.losBlocking[c] || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.clears( a, b, c )) continue;
			if (wallStops( c, px - cx, py - cy, GRAZE )) return false;
		}
		return true;
	}

	//does a round at (ox, oy) from the middle of wall cell c (cells, each from -0.5 to 0.5) hit it
	public static boolean wallStops( int c, float ox, float oy, float graze ){
		Level l = Dungeon.level;
		int w = l.width();
		int cx = c % w, cy = c / w;
		float limX = 0.5f - (wallAt( cx + (ox > 0 ? 1 : -1), cy ) ? 0 : graze);
		float limY = 0.5f - (wallAt( cx, cy + (oy > 0 ? 1 : -1) ) ? 0 : graze);
		return Math.abs( ox ) <= limX && Math.abs( oy ) <= limY;
	}

	private static boolean wallAt( int x, int y ){
		Level l = Dungeon.level;
		if (x < 0 || y < 0 || x >= l.width() || y >= l.height()) return true;
			return l.losBlocking[x + l.width() * y] || l.glass( x + l.width() * y );
		}

		public static void breakOnWay( int origin, PointF end, int cell, PointF from, PointF to, com.shatteredpixel.shatteredpixeldungeon.effects.Bullet.Landings landings, final boolean mine ){
			Level l = Dungeon.level;
			int w = l.width();
			float x = origin % w, y = origin / w, tx = end != null ? end.x : cell % w, ty = end != null ? end.y : cell / w;
			float len = (float)Math.hypot( tx - x, ty - y );
			float drawn = com.shatteredpixel.shatteredpixeldungeon.effects.Bullet.time( from, to );
			int last = origin;
			ArrayList<Integer> seen = new ArrayList<>();
			for (float t = 0.05f; t <= len; t += 0.05f){
				int cx = Math.round( x + (tx - x) * t / len ), cy = Math.round( y + (ty - y) * t / len );
				if (cx < 0 || cy < 0 || cx >= w || cy >= l.height()) break;
				final int c = cx + w * cy;
				if (c == last) continue;
				last = c;
				if (seen.contains( c ) || !l.glassShut( c )) continue;
				for (int p : l.pane( c )) seen.add( p );
				//when it gets there: the middle of the pane, by how much of the way is left
				float left = Math.max( 0, len - t - 0.5f ) * DungeonTilemap.SIZE;
				float way = (float)Math.hypot( to.x - from.x, to.y - from.y );
				landings.add( way <= 0 ? 0 : drawn * Math.max( 0, way - left ) / way, new com.watabou.utils.Callback() {
					@Override
					public void call() {
						//an earlier round of the burst may have done it
						if (Dungeon.level.glassBroken( c )) return;
						Dungeon.level.breakGlass( c );
						playGlass( c, mine );
					}
				} );
			}
		}

		public static void playGlass( int cell, boolean mine ){
			int w = Dungeon.level.width(), at = Dungeon.hero.pos;
			PointF off = new PointF( cell % w - at % w, cell / w - at / w );
			if (mine) playMyStopped( cell, off );
			else      playStopped( cell, off );
		}

	public static final float NEAR_MISS = 1.5f;

	//from someone at (cx, cy) to the nearest point of a round's way from (ox, oy) to its end (cells), or null if it did not
	// come that close
	public static PointF passedBy( float ox, float oy, PointF end, float cx, float cy ){
		if (end == null) return null;
		float dx = end.x - ox, dy = end.y - oy, len = (float)Math.hypot( dx, dy );
		if (len < 0.01f) return null;
		dx /= len;
		dy /= len;
		float along = (cx - ox) * dx + (cy - oy) * dy;
		if (along <= 0) return null;
		along = Math.min( along, len );
		PointF off = new PointF( ox + dx * along - cx, oy + dy * along - cy );
		return off.length() <= NEAR_MISS ? off : null;
	}

	private static final float HIT_VOLUME = 0.8f, HELMET_VOLUME = 0.65f, STOP_VOLUME = 0.58f;
	private static final float HEAD_PITCH = 1.15f;
	private static final float NEAR_HIT = 0.55f, SEEN_HIT = 0.72f, UNSEEN_HIT = 0.48f;

	public static void playHit( boolean head ){
		playHit( head, false );
	}

	//what it fires, or null (MagGun)
	public Ammo round(){
		return null;
	}

	//a round from `origin` into the hero's body: his vest may stop it (Protection), and it says so. Only a blow comes through then: no wound, no groan
	public static void hitBody( Hero hero, int dmg, Object src, int origin, Ammo round ){
		com.shatteredpixel.shatteredpixeldungeon.actors.Fell.shot( src, round, false );
		dmg = com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.strike( hero, origin, dmg, round );
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate fate = com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.fate;
		if (fate != com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.BARE) sayFate( hero, fate );
		if (fate != com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.STOPPED){
			hitBody( hero, dmg, src );
			return;
		}
		playHit( false, true );
		int stood = hero.pos;
		hero.damage( dmg, src );
		if (hero.pos != stood) Voices.down( hero );
	}

	//(once for the pellets of a shell, which come all together)
	private static com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate said;
	private static float saidAt = -1;

	//a round into one of them: his vest, if he wears one (Raider)
	public static void hitBody( Char ch, int dmg, Object src, int origin, Ammo round ){
		if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RangeTarget){
			((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RangeTarget) ch).shot( dmg, src, round, false );
			return;
		}
		if (ch != Dungeon.hero && src instanceof TestGun) com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.hit();
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.fate = com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.BARE;
		if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider){
			dmg = ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider) ch).vestStops( origin, dmg, round );
			com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate fate = com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.fate;
			if (fate != com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.BARE) sayFate( ch, fate );
			if (fate == com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.STOPPED){
				playHitAt( ch.pos, false, true, src instanceof TestGun );
				ch.damage( dmg, src );
				return;
			}
		}
		hitBody( ch, dmg, src );
	}

	//a round into someone's head, his helmet first (Helmet)
	public static void hitHead( Char ch, int dmg, Object src, Ammo round ){
		if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RangeTarget){
			((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RangeTarget) ch).shot( dmg, src, round, true );
			return;
		}
		if (ch == Dungeon.hero) com.shatteredpixel.shatteredpixeldungeon.actors.Fell.shot( src, round, true );
		else if (src instanceof TestGun) com.shatteredpixel.shatteredpixeldungeon.actors.hero.Strength.hit();
		dmg = com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet.strike( ch, dmg, round );
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate fate = com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.fate;
		if (fate != com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.BARE) sayFate( ch, fate );
		boolean stopped = fate == com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.STOPPED;
		if (ch == Dungeon.hero) playHit( true, stopped );
		else                    playHitAt( ch.pos, true, stopped, src instanceof TestGun );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound.hit( ch, dmg, src );
	}

	private static void sayFate( Char hero, com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate fate ){
		if (fate == said && com.watabou.noosa.Game.timeTotal - saidAt < 0.05f && com.watabou.noosa.Game.timeTotal >= saidAt) return;
		said = fate;
		saidAt = com.watabou.noosa.Game.timeTotal;
		boolean stopped = fate == com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.STOPPED;
		if (hero.sprite != null) hero.sprite.showStatus( stopped ? CharSprite.NEUTRAL : CharSprite.NEGATIVE, Messages.get( com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.class, stopped ? "stopped" : "through" ) );
	}

	//a round of `dmg` into ch's body: his armour takes some of it (RaidArmor.stops), and is then heard doing it
	public static void hitBody( Char ch, int dmg, Object src ){
		int stopped = RaidArmor.stops( ch, dmg );
		if (ch == Dungeon.hero) playHit( false, stopped > 0 );
		else                    playHitAt( ch.pos, false, stopped > 0, src instanceof TestGun );
		int stood = ch.pos;
		ch.damage( dmg - stopped, src );
		if (dmg > stopped && ch.pos == stood) Voices.hit( ch );
		//(he fell here, and is back on his feet elsewhere)
		else if (dmg > stopped && ch == Dungeon.hero) Voices.down( ch );
		//(brought down and back on his feet elsewhere: no wound goes with him)
		if (dmg > stopped && ch.pos == stood) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.wound( ch, src instanceof TestGun && ((TestGun) src).round() != null && ((TestGun) src).round().bleeds() >= 0 ? ((TestGun) src).round().bleeds() : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.ROUND );
	}

	public static void playHitAt( int cell, boolean head, boolean stopped, boolean mine ){
		boolean seen = Dungeon.level.heroFOV[cell];
		if (!seen && !mine) return;
		int w = Dungeon.level.width();
		PointF off = new PointF( cell % w - Dungeon.hero.pos % w, cell / w - Dungeon.hero.pos / w );
		float d = off.length();
		String sound;
		if (stopped)                sound = hitSound( head, true );
		else if (d < 2 && seen)     sound = hitSound( head, false );
		else if (d < 6 && seen)     sound = Random.oneOf( Assets.Sounds.HIT_BODY_MID_1, Assets.Sounds.HIT_BODY_MID_2, Assets.Sounds.HIT_BODY_MID_3 );
		else                        sound = Random.oneOf( Assets.Sounds.HIT_BODY_FAR_1, Assets.Sounds.HIT_BODY_FAR_2, Assets.Sounds.HIT_BODY_FAR_3 );
		playFrom( sound, off, !seen ? UNSEEN_HIT : d < 2 ? NEAR_HIT : SEEN_HIT, HIT_FALL, Random.Float( 0.95f, 1.05f ) * (head && !stopped ? HEAD_PITCH : 1f) );
	}

	public static void playHit( boolean head, boolean stopped ){
		Sample.INSTANCE.play( hitSound( head, stopped ), head && stopped ? HELMET_VOLUME : HIT_VOLUME, Random.Float( 0.95f, 1.05f ) * (head && !stopped ? HEAD_PITCH : 1f) );
	}

	private static String hitSound( boolean head, boolean stopped ){
		if (head && stopped) return Random.oneOf( Assets.Sounds.HIT_HELMET_1, Assets.Sounds.HIT_HELMET_2, Assets.Sounds.HIT_HELMET_3 );
		else      return stopped ? Random.oneOf( Assets.Sounds.HIT_VEST_1, Assets.Sounds.HIT_VEST_2, Assets.Sounds.HIT_VEST_3 )
				: Random.oneOf( Assets.Sounds.HIT_BODY_1, Assets.Sounds.HIT_BODY_2, Assets.Sounds.HIT_BODY_3 );
	}

	//did it stop before it came past him: in the wall he is behind
	public static boolean stoppedShort( float ox, float oy, PointF end, float cx, float cy ){
		float dx = end.x - ox, dy = end.y - oy, len = (float)Math.hypot( dx, dy );
		return len > 0.01f && ((cx - ox) * dx + (cy - oy) * dy) / len > len + 0.3f;
	}

	public enum Stuff {
		BRICK( new String[]{ Assets.Sounds.BULLET_STOP_1, Assets.Sounds.BULLET_STOP_2, Assets.Sounds.BULLET_STOP_3 },
				new String[]{ Assets.Sounds.BULLET_STOP_FAR_1, Assets.Sounds.BULLET_STOP_FAR_2, Assets.Sounds.BULLET_STOP_FAR_3 } ),
		//sinks, baths, toilets
		TILE( Assets.Sounds.BULLET_TILE, Assets.Sounds.BULLET_TILE_FAR ),
		STEEL( new String[]{ Assets.Sounds.BULLET_STEEL_1, Assets.Sounds.BULLET_STEEL_2, Assets.Sounds.BULLET_STEEL_3 },
				new String[]{ Assets.Sounds.BULLET_STEEL_FAR_1, Assets.Sounds.BULLET_STEEL_FAR_2, Assets.Sounds.BULLET_STEEL_FAR_3 } ),
		WOOD( new String[]{ Assets.Sounds.BULLET_WOOD_1, Assets.Sounds.BULLET_WOOD_2, Assets.Sounds.BULLET_WOOD_3 },
				new String[]{ Assets.Sounds.BULLET_WOOD_FAR_1, Assets.Sounds.BULLET_WOOD_FAR_2, Assets.Sounds.BULLET_WOOD_FAR_3 } ),
		GLASS( new String[]{ Assets.Sounds.BULLET_GLASS_1, Assets.Sounds.BULLET_GLASS_2, Assets.Sounds.BULLET_GLASS_3 },
				new String[]{ Assets.Sounds.BULLET_GLASS_FAR_1, Assets.Sounds.BULLET_GLASS_FAR_2, Assets.Sounds.BULLET_GLASS_FAR_3 } ),
		//bulletproof: stops it with a dull knock and a faint crackle (government cars, checkpoints, banks: none on the maps yet)
		ARMOR_GLASS( new String[]{ Assets.Sounds.BULLET_ARMOR_GLASS_1, Assets.Sounds.BULLET_ARMOR_GLASS_2, Assets.Sounds.BULLET_ARMOR_GLASS_3 },
				new String[]{ Assets.Sounds.BULLET_ARMOR_GLASS_FAR_1, Assets.Sounds.BULLET_ARMOR_GLASS_FAR_2, Assets.Sounds.BULLET_ARMOR_GLASS_FAR_3 } ),
		EARTH( new String[]{ Assets.Sounds.BULLET_EARTH_1, Assets.Sounds.BULLET_EARTH_2, Assets.Sounds.BULLET_EARTH_3 },
				new String[]{ Assets.Sounds.BULLET_EARTH_FAR_1, Assets.Sounds.BULLET_EARTH_FAR_2, Assets.Sounds.BULLET_EARTH_FAR_3 } );

		private final String[] near, far;

		Stuff( String[] near, String[] far ){
			this.near = near;
			this.far = far;
		}
	}

	//a round hitting cover or a wall (the cell `at`, or -1), this far off the hero (cells): quieter the farther, more on its side
	public static void playStopped( int at, PointF off ){
		playStopped( at, off, 5, STOP_VOLUME, STOP_FALL );
	}

	public static void playMyStopped( int at, PointF off ){
		playStopped( at, off, 5, 0.85f, STOP_FALL );
	}

	private static void playStopped( int at, PointF off, float clear, float volume, float fall ){
		Stuff stuff = at < 0 ? Stuff.BRICK : Dungeon.level.stuffOf( at );
		if (stuff == null) return;
		playFrom( Random.oneOf( off.length() < clear ? stuff.near : stuff.far ), off, volume, fall, Random.Float( 0.92f, 1.1f ) );
	}

	public static void playPast( PointF off, float dx ){
		String sound;
		boolean beside = Math.abs( off.x ) > 0.35f;
		if (beside || Math.abs( dx ) < 0.5f){
			boolean right = beside ? off.x > 0 : Random.Int( 2 ) == 0;
			sound = right ? Random.oneOf( Assets.Sounds.BULLET_BY_RIGHT_1, Assets.Sounds.BULLET_BY_RIGHT_2, Assets.Sounds.BULLET_BY_RIGHT_3 )
					: Random.oneOf( Assets.Sounds.BULLET_BY_LEFT_1, Assets.Sounds.BULLET_BY_LEFT_2, Assets.Sounds.BULLET_BY_LEFT_3 );
		} else {
			sound = dx > 0 ? Random.oneOf( Assets.Sounds.BULLET_ACROSS_RIGHT_1, Assets.Sounds.BULLET_ACROSS_RIGHT_2, Assets.Sounds.BULLET_ACROSS_RIGHT_3 )
					: Random.oneOf( Assets.Sounds.BULLET_ACROSS_LEFT_1, Assets.Sounds.BULLET_ACROSS_LEFT_2, Assets.Sounds.BULLET_ACROSS_LEFT_3 );
		}
		Sample.INSTANCE.play( sound, 1f - 0.2f * off.length(), Random.Float( 0.95f, 1.06f ) );
	}

	//where to draw a round's trail to: into the one it reached (his body, as drawn), else the point where it stopped
	public static PointF trailEnd( int cell, PointF end ){
		if (end == null || Actor.findChar( cell ) != null) return DungeonTilemap.raisedTileCenterToWorld( cell );
		return new PointF( (end.x + 0.5f) * DungeonTilemap.SIZE, (end.y + 0.5f) * DungeonTilemap.SIZE );
	}


	//towards a cell's centre
	public static int fly( int from, int cell, Char shooter ){
		int w = Dungeon.level.width();
		return fly( from, cell % w, cell / w, shooter );
	}

	public int effectiveRange(){
		return family().effective;
	}

	public static final float FALLOFF = 0.08f, FALLOFF_MIN = 0.5f;
	//(a long rifle's round loses little on its way)
	private float falloff(){ return family() == Family.SNIPER ? 0.03f : family() == Family.DMR ? 0.05f : FALLOFF; }

	//damage of one round from `from` reaching `to`
	public int damageAt( int from, int to ){
		int w = Dungeon.level.width();
		float d = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.far( from, to );
		if (d <= effectiveRange()) return damage();
		float k = Math.max( FALLOFF_MIN, 1f - falloff() * (d - effectiveRange()) );
		return Math.max( 1, Math.round( damage() * k ) );
	}

	//where a round sent at a cell ends: walls on the way stop it, low cover does not (Tactics)
	public static int trace( int from, int cell ){
		if (cell == from) return cell;
		return Tactics.traceShot( from, cell );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (held( hero )){
			if (!Dungeon.level.noGuns()){
				actions.add( AC_AIM );
				actions.add( AC_WATCH );
			}
		}
		if (held( hero ) && light() != null) actions.add( AC_LIGHT );
		if (canFold()) actions.add( AC_FOLD );
		if (isEquipped( hero )){
			actions.add( AC_OFF );
		}
		actions.remove( AC_THROW );
		actions.remove( AC_DROP );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_WEAR )){
			if (!isEquipped( hero )) wear( hero );
		} else if (action.equals( AC_OFF )){
			takeOff( hero );
		} else if (action.equals( AC_HOLD )){
			takeToHand( hero );
		} else if ((action.equals( AC_AIM ) || action.equals( AC_WATCH )) && Dungeon.level.noGuns()){
			//in the shelter, by whatever way he tries: the quickslot, the right button, a key
			GLog.w( Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel ? Messages.get( com.shatteredpixel.shatteredpixeldungeon.levels.HideoutLevel.class, com.shatteredpixel.shatteredpixeldungeon.Hideout.level( com.shatteredpixel.shatteredpixeldungeon.Hideout.Facility.RANGE ) > 0 ? "range_only" : "not_here" ) : Messages.get( TestGun.class, "not_here" ) );
		} else if ((action.equals( AC_AIM ) || action.equals( AC_WATCH )) && !isEquipped( hero )){
			GLog.w( Messages.get( TestGun.class, "not_worn" ) );
		} else if ((action.equals( AC_AIM ) || action.equals( AC_WATCH )) && !held( hero )){
			takeToHand( hero );
		} else if ((action.equals( AC_AIM ) || action.equals( AC_WATCH )) && loaded() <= 0){
			dryClick( hero );
		} else if (action.equals( AC_AIM )){
			GameScene.selectCell( new RecoilAim( this ) );
		} else if (action.equals( AC_WATCH )){
			GameScene.selectCell( watcher );
		} else if (action.equals( AC_FOLD )){
			fold( hero );
		} else if (action.equals( AC_LIGHT )){
			switchLight();
		}
	}

	public static final String AC_LIGHT = "LIGHT";

	//takes no time
	public void switchLight(){
		if (light() == null) return;
		lightOn = !lightOn;
		Sample.INSTANCE.play( "sounds/light_click.wav", 0.7f, Random.Float( 0.97f, 1.03f ) ); //his own
		com.shatteredpixel.shatteredpixeldungeon.Dungeon.observe();
		GameScene.updateFog();
	}

	private final CellSelector.Listener watcher = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			asksWatch = false;
			if (cell == null || cell == Dungeon.hero.pos) return;
			watch( cell );
		}

		@Override
		public String prompt() {
			asksWatch = true;
			return Messages.get( TestGun.class, "watch_prompt" );
		}
	};

	//is it being asked which way to watch? (ui.WatchIndicator)
	private static boolean asksWatch = false;
	public static boolean asksWatch(){ return asksWatch; }

	//a way instead of a cell: the cell farthest that way within the map's edge
	public void watch( float dx, float dy ){
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width(), h = Dungeon.level.height(), to = -1;
		for (int n = 1; n <= 12; n++){
			int x = hero.pos % w + Math.round( dx * n ), y = hero.pos / w + Math.round( dy * n );
			if (x < 0 || y < 0 || x >= w || y >= h) break;
			if (x + y * w != hero.pos) to = x + y * w;
		}
		if (to != -1) watch( to );
	}

	public void watch( int cell ){
		Hero hero = Dungeon.hero;
		Tactics.face( hero.pos, cell, true );
		Tactics.startWatch( this, cell );
		hero.sprite.turnTo( hero.pos, cell );
		hero.holdOn = Hero.HOLD_TURNS - 1;
		hero.spendAndNext( Actor.TICK );
	}

	@Override
	public String kindName() {
		return family().title();
	}

	@Override
	public String[][] stats() {
		return new String[][]{
				pellets() > 1 ? new String[]{ Messages.get( TestGun.class, "stat_damage" ), Messages.get( TestGun.class, "value_pellets", damage(), pellets() ) } : stat( "damage", damage() ),
				stat( "rate",   maxRounds() ),
				stat( "accuracy", accuracy() ),
				stat( "hasty",  Messages.decimalFormat( "#.##", com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim.SNAP * hastySpread() ) ),
				stat( "range",  effectiveRange() ),
				stat( "vertical",   Messages.decimalFormat( "#.##", verticalRecoil() ) ),
				stat( "horizontal", Messages.decimalFormat( "#.##", horizontalRecoil() ) ),
				stat( "ergonomics", ergonomics() ),
				stat( "noise",  noise() ) };
	}

	//how much of its bar each of them fills in the gun's window (WndGear), in the same order: of about the most any gun has
	public float[] statShares(){
		return new float[]{ damage() * pellets() / 60f, maxRounds() / 10f, accuracy() / 100f, com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim.SNAP * hastySpread() / 0.35f, effectiveRange() / 20f, verticalRecoil(), horizontalRecoil() / 0.4f, ergonomics() / 100f, noise() / 15f };
	}

	//of which of them less is better
	public static final boolean[] LESS_IS_BETTER = { false, false, false, true, false, true, true, false, true };

	//for a look at the numbers with another part, null for none, or another magazine (WndGear): to be put back at once. Returns what was there
	public Item swapped( int place, Item other ){
		if (place < parts.length){
			GunPart old = parts[place], next = (GunPart) other;
			parts[place] = next;
			//(a pad goes over the stock; when that is put back, there is nothing under it any more)
			if (place == GunPart.STOCK && next != null){
				if (next.kind().pad() && old != null && !old.kind().pad() && under == null) under = old;
				else if (next == under) under = null;
			}
			return old;
		}
		Item old = ((MagGun) this).mag;
		((MagGun) this).mag = (Magazine) other;
		return old;
	}

	//what stands under a part that is added over this place's own one
	public GunPart below( int place ){ return place == GunPart.STOCK ? under : null; }

	//what taking it in hand costs stands on its button
	@Override
	public String actionName( String action, Hero hero ) {
		if (action.equals( AC_FOLD )) return Messages.get( TestGun.class, folded ? "ac_unfold" : "ac_fold" );
		if (action.equals( AC_HOLD )) return Messages.get( TestGun.class, "hold_time", Messages.decimalFormat( "#.#", com.shatteredpixel.shatteredpixeldungeon.actors.hero.Agility.atOnce( this ) ? 0 : drawTime() ) );
		return super.actionName( action, hero );
	}

	private static String[] stat( String key, Object value ){
		return new String[]{ Messages.get( TestGun.class, "stat_" + key ), Messages.get( TestGun.class, "value_" + key, value ) };
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
