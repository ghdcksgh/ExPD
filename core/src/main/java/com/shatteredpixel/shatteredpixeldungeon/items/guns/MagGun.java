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
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//Extract Pixel Dungeon: a gun fed by magazines (combat doc, magazines). A round in the chamber and a magazine
// under it. Firing takes the chambered round, then the next one comes up from the magazine; the last one leaves the
// chamber empty and the trigger only clicks.
// - reload: the fullest magazine of its kind from the bag goes in, the one in the gun goes to the bag (1 turn)
// - an empty chamber needs the bolt pulled as well: half a turn more
// - check: the exact count of the magazine and the chamber (1 turn); from the outside only roughly (its status)
// - unload: the magazine comes out into the bag (half a turn); the chambered round stays
public abstract class MagGun extends TestGun {

	public static final String AC_RELOAD = "RELOAD";
	public static final String AC_CHECK  = "CHECK";
	public static final String AC_UNLOAD = "UNLOAD";

	public static final float RELOAD_TIME = 1f, RACK_TIME = 0.5f, UNLOAD_TIME = 0.5f, AT_HAND = 0.3f; //AT_HAND: taken off for a magazine in a pocket of his vest

	public Magazine mag = null;
	public boolean chambered = false;

	//the kind of magazine it takes
	public abstract Class<? extends Magazine> magazine();

	public String calibreName(){
		return ((Item) Reflection.newInstance( ((Magazine) Reflection.newInstance( magazine() )).ammo() )).name().replace( " Buckshot", "" );
	}

	//what it fires: the damage is the round's (Ammo)
	private Ammo round = null;
	//the kind in the chamber, and of the last one fired (it is still on its way when the next one is up); null: the plain one
	private Class<? extends Ammo> inChamber = null;

	@Override
	public Ammo round(){
		Class<? extends Ammo> kind = chambered || mag == null || mag.rounds == 0 ? inChamber : mag.kind();
		if (kind == null) kind = ((Magazine) Reflection.newInstance( magazine() )).ammo();
		if (round == null || round.getClass() != kind) round = (Ammo) Reflection.newInstance( kind );
		return round;
	}

	//an enemy's gun: what he shoots with it (Raider)
	public MagGun firing( Class<? extends Ammo> kind ){
		inChamber = kind;
		return this;
	}

	//the next one up from the magazine
	protected void chamberOne(){
		inChamber = mag.kind();
		mag.rounds--;
		chambered = true;
	}

	//a long bolt gun, one careful round a turn: it hits harder than the same round out of one that loads itself
	protected float power(){ return 1f; }

	@Override
	public int damage() {
		return Math.round( round().damage() * power() );
	}

	//the one that is in it, as it is seen on the gun; the tube of a shotgun, the box of an SKS are drawn with it anyway
	@Override
	int magLook(){ return mag == null || mag.art() == null ? -1 : mag.onGun(); }

	@Override
	public int ergonomics(){ return Math.max( 10, Math.min( 100, super.ergonomics() + (mag == null ? 0 : mag.ergo()) ) ); }

	@Override
	public int pellets() {
		return round().pellets();
	}

	//puts a magazine in, ready to fire: one round goes up into the chamber
	public MagGun loadedWith( Magazine m ){
		mag = m;
		if (!chambered && mag != null && mag.rounds > 0){
			chamberOne();
		}
		return this;
	}

	@Override
	public int loaded() {
		return (chambered ? 1 : 0) + (mag == null ? 0 : mag.rounds);
	}

	@Override
	public void spendRound() {
		if (!chambered) return;
		chambered = false;
		if (mag != null && mag.rounds > 0){
			chamberOne();
		}
		updateQuickslot();
	}

	//the gauge of the magazine in it; none without one
	@Override
	public int fillLevel() {
		return mag == null ? -1 : mag.fillLevel();
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_CHECK );
		if (mag != null) actions.add( AC_UNLOAD );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_RELOAD )){
			reload( hero );
		} else if (action.equals( AC_CHECK )){
			String kind = mag == null || mag.rounds <= 0 ? null : ((Ammo) com.watabou.utils.Reflection.newInstance( mag.kind() )).name();
			String told = mag == null ? Messages.get( MagGun.class, "checked_no_mag" ) : kind == null ? Messages.get( MagGun.class, "checked_empty" ) : Messages.get( MagGun.class, "checked", kind );
			GLog.i( told );
			com.shatteredpixel.shatteredpixeldungeon.ui.PointerNote.show( kind == null ? told : kind );
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( 1f );
		} else if (action.equals( AC_UNLOAD ) && mag != null){
			unload( hero );
		}
	}

	@Override
	public int strip(){
		int n = super.strip() + (mag == null ? 0 : 1);
		mag = null;
		chambered = false;
		return n;
	}

	protected void unload( Hero hero ){
		Magazine m = mag;
		mag = null;
		stash( hero, m );
		GLog.i( Messages.get( MagGun.class, "unloaded" ) );
		playMagOut();
		hero.sprite.operate( hero.pos );
		updateQuickslot();
		hero.spendAndNext( UNLOAD_TIME );
	}

	public static void quickReload( Hero hero ){
		if (hero == null || !hero.isAlive() || !hero.canHandleMag()) return;
		MagGun gun = null;
		TestGun held = hero.belongings.gunInHand();
		if (held instanceof MagGun) gun = (MagGun) held;
		if (gun == null) gun = hero.belongings.getItem( MagGun.class );
		if (gun == null){
			GLog.w( Messages.get( MagGun.class, "no_gun" ) );
			return;
		}
		gun.execute( hero, AC_RELOAD );
	}

	protected void reload( Hero hero ){
		//the fullest one of its kind he carries, or in the box he has open; among as full ones, any one of them
		ArrayList<Magazine> fullest = new ArrayList<>(), all = new ArrayList<>( hero.belongings.getAllItems( Magazine.class ) );
		all.addAll( com.shatteredpixel.shatteredpixeldungeon.items.InBox.all( Magazine.class ) );
		for (Magazine m : all){
			if (!magazine().isInstance( m ) || m == mag) continue;
			if (!fullest.isEmpty() && m.rounds < fullest.get( 0 ).rounds) continue;
			if (!fullest.isEmpty() && m.rounds > fullest.get( 0 ).rounds) fullest.clear();
			fullest.add( m );
		}
		Magazine best = fullest.isEmpty() ? null : Random.element( fullest );
		if (best == null){
			GLog.w( Messages.get( MagGun.class, "no_mag" ) );
			return;
		}
		if (best.rounds <= 0){
			GLog.w( Messages.get( MagGun.class, "only_empty" ) );
			return;
		}
		reload( hero, best );
	}

	//handling the magazine is done with the bag open, and it stays open
	@Override
	public boolean keepsBagOpen( String action ) {
		return super.keepsBagOpen( action ) || action.equals( AC_RELOAD ) || action.equals( AC_CHECK ) || action.equals( AC_UNLOAD );
	}

	//can this magazine go into it? (also by dragging it onto the gun in the bag, WndBag)
	public boolean takes( Item item ){
		return magazine().isInstance( item ) && item != mag;
	}

	//puts this magazine, one the hero carries, in; the old one goes to the bag
	public void reload( Hero hero, Magazine m ){
		if (!takes( m )) return;
		//out of a pocket of the vest it is quicker, and the old one goes back there
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest vest = hero.belongings.vest;
		boolean atHand = vest != null && vest.items.contains( m );
		int x = m.gridX, y = m.gridY;
		boolean turned = m.gridRotated;
		Magazine old = mag;
		mag = m;
		if (!Cells.settle( this, m )){
			mag = old;
			GLog.w( Messages.get( com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.class, "no_space" ) );
			return;
		}
		mag = old;
		m.detach( hero.belongings.backpack );
		mag = m;
		float time = RELOAD_TIME;
		if (atHand){
			time -= AT_HAND;
			if (old != null && vest.fitsInside( old, x, y, turned )){
				old.gridX = x;
				old.gridY = y;
				old.gridRotated = turned;
				vest.items.add( old );
				old = null;
			}
		}
		if (old != null) stash( hero, old );
		//heard by enemies round walls, as theirs is by him
		Tactics.heroReloaded( hero );
		playReload( old != null, !chambered && mag.rounds > 0 );
		if (!chambered && mag.rounds > 0){
			//the bolt: one round up into the chamber
			chamberOne();
			time += RACK_TIME;
			hero.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( MagGun.class, "racked" ) );
		}
		//a blacked-out body is slow at it (Blackout)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( hero )) time *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.RELOAD_TIME;
		GLog.i( Messages.get( MagGun.class, "reloaded", mag.look(),
				Messages.decimalFormat( "#.#", time ) ) );
		hero.sprite.operate( hero.pos );
		updateQuickslot();
		hero.spendAndNext( time );
	}

	//its sounds (TestGun.playShot)
	public void playMagOut(){
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.8f, 0.8f );
	}

	//swapped: another magazine comes out first; racked: the bolt is pulled at the end
	public void playReload( boolean swapped, boolean racked ){
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK, 0.8f, 1.1f );
	}

	//into the bag, or at his feet when there is no room
	protected static void stash( Hero hero, Item m ){
		if (!m.collect()) Dungeon.level.drop( m, hero.pos ).sprite.drop();
	}

	@Override
	public String magazineLook() {
		return mag == null ? Messages.get( MagGun.class, "no_mag_status" ) : mag.look();
	}

	private static final String MAG = "mag";
	private static final String CHAMBERED = "chambered", IN_CHAMBER = "in_chamber";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (mag != null) bundle.put( MAG, mag );
		bundle.put( CHAMBERED, chambered );
		if (inChamber != null) bundle.put( IN_CHAMBER, inChamber );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		mag = bundle.contains( MAG ) ? (Magazine)bundle.get( MAG ) : null;
		chambered = bundle.getBoolean( CHAMBERED );
		inChamber = bundle.contains( IN_CHAMBER ) ? bundle.getClass( IN_CHAMBER ) : null;
	}
}
