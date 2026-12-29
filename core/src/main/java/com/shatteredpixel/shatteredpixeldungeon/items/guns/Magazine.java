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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public abstract class Magazine extends Item {

	public static final String AC_FILL  = "FILL";
	public static final String AC_COUNT = "COUNT";
	public static final String AC_EMPTY = "EMPTY";

	//rounds pushed into a magazine in one turn
	public int roundsPerTurn(){
		return 5;
	}

	//its name in the drawings (GunArt), null for one that never leaves the gun; which of them is seen on the gun; what it does to how handy the gun is while it is in
	public String art(){ return null; }
	public int onGun(){ return 0; }
	public int ergo(){ return 0; }

	@Override
	public int gridW(){
		GunArt.Mag m = GunArt.mag( art() );
		return m == null ? super.gridW() : m.w;
	}

	@Override
	public int gridH(){
		GunArt.Mag m = GunArt.mag( art() );
		return m == null ? super.gridH() : m.h;
	}

	private char top(){ return rounds <= 0 ? '0' : ((Ammo) Reflection.newInstance( kind() )).tip(); }

	@Override
	public com.watabou.noosa.Image gridIcon(){
		GunArt.Mag m = GunArt.mag( art() );
		return m == null ? super.gridIcon() : GunArt.picture( m, top() );
	}

	@Override
	public int gridLook(){ return image() * 128 + (art() == null ? 0 : rounds <= 0 ? 1 : 2 + kind().hashCode() % 100); }

	{
		if (art() != null) image = com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.MAGS + GunArt.mag( art() ).index;
	}

	public int rounds = 0;

	//which kind of its calibre is in it (Ammo9Ap); null: the plain one. Only one kind at a time
	private Class<? extends Ammo> loaded = null;

	public Class<? extends Ammo> kind(){
		return rounds > 0 && loaded != null ? loaded : ammo();
	}

	public Magazine of( Class<? extends Ammo> kind ){
		loaded = kind;
		return this;
	}

	{
		defaultAction = AC_FILL;
	}

	public abstract int capacity();
	public abstract Class<? extends Ammo> ammo();

	public Magazine with( int rounds ){
		this.rounds = Math.max( 0, Math.min( capacity(), rounds ) );
		return this;
	}

	public Magazine full(){
		return with( capacity() );
	}

	//how full it looks from the outside, in 3 steps and empty (the gauge in its cell, Item.fillLevel)
	public static int level( int rounds, int capacity ){
		if (rounds <= 0)                return 0;
		if (rounds * 3 <= capacity)     return 1;
		if (rounds < capacity * 0.8f)   return 2;
		return 3;
	}

	public static String look( int rounds, int capacity ){
		return Messages.get( Magazine.class, "look_" + level( rounds, capacity ) );
	}

	public String look(){
		return look( rounds, capacity() );
	}

	@Override
	public int fillLevel() {
		return level( rounds, capacity() );
	}

	//no number in the corner: the gauge shows it
	@Override
	public String status() {
		return null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		//(rounds are dragged onto it)
		if (rounds > 0) actions.add( AC_EMPTY );
		actions.add( AC_COUNT );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_FILL )){
			fill( hero );
		} else if (action.equals( AC_EMPTY )){
			empty( hero );
		} else if (action.equals( AC_COUNT )){
			GLog.i( Messages.get( Magazine.class, "counted", rounds, capacity() ) );
			com.shatteredpixel.shatteredpixeldungeon.ui.PointerNote.show( Messages.get( Magazine.class, "counted_short", rounds, capacity() ) );
			hero.sprite.operate( hero.pos );
			hero.spendAndNext( 1f );
		}
	}

	//can these rounds go into it now? Another kind of its calibre can, too: what is in it comes out first (Job)
	public boolean takes( Item item ){
		return ammo().isInstance( item ) && (rounds < capacity() || otherKind( item ));
	}

	//rounds of its calibre, but not of the kind that is in it
	public boolean otherKind( Item item ){
		return ammo().isInstance( item ) && rounds > 0 && item.getClass() != kind();
	}

	private void fill( Hero hero ){
		if (rounds >= capacity()){
			GLog.i( Messages.get( Magazine.class, "already_full" ) );
			return;
		}
		Ammo ammo = Ammo.nearest( hero, ammo() );
		//(more of what is in it, if he has any)
		if (ammo != null && otherKind( ammo )){
			ammo = Ammo.exactly( hero, kind() );
			if (ammo == null){
				GLog.w( Messages.get( Magazine.class, "other_kind" ) );
				return;
			}
		}
		if (ammo == null){
			GLog.w( Messages.get( Magazine.class, "no_ammo" ) );
			return;
		}
		fill( hero, ammo );
	}

	//loads from this pile of rounds the hero carries (also by dragging them onto it in the bag, WndBag)
	public void fill( Hero hero, Ammo ammo ){
		if (!takes( ammo )) return;
		hero.startMagJob( new Job( this, ammo ) );
	}

	//takes the rounds out, back into the bag (at his feet when there is no room)
	private void empty( Hero hero ){
		if (rounds <= 0) return;
		hero.startMagJob( new Job( this, null ) );
	}

	//seconds between two handfuls, so each is heard on its own and the world moves a turn in between
	public static final float STEP_DELAY = 0.35f;

	public float stepDelay(){
		return STEP_DELAY;
	}

	//n rounds going in, or out
	public void playRounds( int n, boolean in ){
		Sample.INSTANCE.play( Assets.Sounds.ITEM, 0.8f, in ? 1.35f : 1.1f );
	}

	public static class Job {

		public final Magazine mag;
		private final Ammo ammo;
		private int moved = 0;
		private boolean clearing;
		private int cleared = 0;
		private Class<? extends Ammo> was = null;
		private int atFeet = 0;
		//the gun it is a part of, if it never comes out (InnerGun); then the turns this handful took
		private InnerGun gun = null;
		public float time = 1f;

		Job of( InnerGun gun ){
			this.gun = gun;
			return this;
		}

		Job( Magazine mag, Ammo ammo ){
			this.mag = mag;
			this.ammo = ammo;
			clearing = ammo != null && mag.otherKind( ammo );
			com.shatteredpixel.shatteredpixeldungeon.items.InBox.keep();
		}

		private boolean in(){
			return ammo != null;
		}

		private boolean canGoOn( Hero hero ){
			if (!com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.moving && !com.shatteredpixel.shatteredpixeldungeon.items.InBox.atHand( gun == null ? mag : gun )) return false;
			//(six into an empty tube, though the first has gone up into the chamber by then)
			if (gun != null && moved >= mag.capacity()) return false;
			if (clearing) return ammo.quantity() > 0 && com.shatteredpixel.shatteredpixeldungeon.items.InBox.atHand( ammo );
			if (in()) return mag.rounds < mag.capacity() && ammo.quantity() > 0 && com.shatteredpixel.shatteredpixeldungeon.items.InBox.atHand( ammo );
			return mag.rounds > 0;
		}

		//one handful; false if there was nothing left to do (no time is taken then)
		public boolean step( Hero hero ){
			if (!canGoOn( hero )) return false;
			int n;
			boolean out = clearing || !in();
			if (!out){
				n = Math.min( mag.roundsPerTurn(), Math.min( mag.capacity() - mag.rounds, ammo.quantity() ) );
				if (mag.rounds == 0) mag.loaded = ammo.getClass();
				if (n >= ammo.quantity()) ammo.detachAll( hero.belongings.backpack );
				else ammo.quantity( ammo.quantity() - n );
				mag.rounds += n;
			} else {
				n = Math.min( mag.roundsPerTurn(), mag.rounds );
				was = mag.kind();
				Ammo loose = (Ammo) Reflection.newInstance( was );
				mag.rounds -= n;
				loose.quantity( n );
				if (!loose.collect()){
					Dungeon.level.drop( loose, hero.pos ).sprite.drop();
					atFeet += n;
				}
			}
			if (clearing){
				cleared += n;
				if (mag.rounds <= 0) clearing = false;
			} else {
				moved += n;
			}
			mag.playRounds( n, !out );
			time = 1f;
			if (gun != null && !out) time += gun.pushedIn( hero, n );
			hero.sprite.operate( hero.pos );
			hero.sprite.showStatus( CharSprite.NEUTRAL, (out ? "-" : "+") + n );
			updateQuickslot();
			return true;
		}

		public boolean done( Hero hero ){
			return !canGoOn( hero );
		}

		//what fell to his feet, if by now there is room for it
		private void pickUpAgain(){
			if (atFeet <= 0 || was == null) return;
			com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.heaps.get( Dungeon.hero.pos );
			if (heap == null) return;
			for (Item i : heap.items.toArray( new Item[0] )){
				if (i.getClass() != was) continue;
				Item mine = i.quantity() > atFeet ? i.split( atFeet ) : i;
				if (mine.collect()){
					if (mine == i) heap.remove( i );
					atFeet = 0;
				} else if (mine != i){
					i.quantity( i.quantity() + mine.quantity() );
				}
				return;
			}
		}

		//the line in the log at the end (stopped: cut short by interrupt)
		public void report( boolean stopped ){
			pickUpAgain();
			if (cleared > 0) GLog.i( Messages.get( Magazine.class, "cleared", cleared ) );
			if (atFeet > 0) GLog.w( Messages.get( Magazine.class, "at_feet" ) );
			if (moved <= 0) return;
			if (gun != null){
				GLog.i( Messages.get( InnerGun.class, stopped ? "loaded_stopped" : "loaded", moved, gun.loaded() ) );
				return;
			}
			String key = (in() ? "loaded" : "unloaded") + (stopped ? "_stopped" : "");
			if (stopped) GLog.w( Messages.get( Magazine.class, key, moved, mag.rounds ) );
			else GLog.i( Messages.get( Magazine.class, key, moved, mag.rounds ) );
		}
	}

	@Override
	public boolean keepsBagOpen( String action ) {
		return true;
	}

	@Override
	public String magazineLook() {
		return look();
	}

	@Override
	public String[][] stats() {
		String[] most = { Messages.get( Magazine.class, "stat_capacity" ), Messages.get( Magazine.class, "value_capacity", capacity() ) };
		String[] next = kind() != ammo() ? new String[]{ Messages.get( Magazine.class, "stat_kind" ), Reflection.newInstance( kind() ).name() }
				: new String[]{ Messages.get( Magazine.class, "stat_fill" ), Messages.get( Magazine.class, "value_fill", roundsPerTurn() ) };
		if (ergo() == 0) return new String[][]{ most, next };
		return new String[][]{ most, next, { Messages.get( GunPart.class, "stat_ergo" ), (ergo() > 0 ? "+" : "") + ergo() } };
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private static final String ROUNDS = "rounds", LOADED = "loaded";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ROUNDS, rounds );
		if (kind() != ammo()) bundle.put( LOADED, kind() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		rounds = bundle.getInt( ROUNDS );
		loaded = bundle.contains( LOADED ) ? bundle.getClass( LOADED ) : null;
	}
}
