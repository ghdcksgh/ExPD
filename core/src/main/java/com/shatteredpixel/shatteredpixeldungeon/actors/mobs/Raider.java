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
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LootChest;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RaiderSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

public class Raider extends GunnerDummy {

	{
		spriteClass = RaiderSprite.class;
	}

	//how many there are to look like (sprites/raiders, art/tools/Raiders.java)
	public static final int LOOKS = 23;
	public int look = 1;
	//(the last nine of them)
	public boolean woman(){
		return false;
	}

	@SuppressWarnings("unchecked")
	private static final Class<? extends MagGun>[] GUNS = new Class[]{ P365.class, Glock17.class, Mp5.class, Mp133.class, Sks.class, M9a3.class, M1911.class,
			M870.class, Aks74u.class, Mosin.class, Ak74m.class, Akm.class, M4a1.class, Saiga12.class };

	private static final float[][] ARMED = {
			{ 30, 25, 0, 0, 0, 25, 20 },
			{ 20, 17, 7, 16, 11, 9, 7, 4, 3, 3, 1.5f, 1.5f, 0, 0 },
			{ 4, 9, 20, 13, 16, 4, 4, 9, 9, 3, 5, 4, 0, 0 },
			{ 0, 3, 24, 6, 14, 0, 0, 10, 13, 2, 14, 10, 3, 1 } };
	//of a hundred, how many places on his gun have something on them
	private static final int[] FITTED = { 0, 8, 18, 30 };
	private static final float WORSE = 0.15f, BETTER = 0.15f;
	//with a headset: any at all, and a good one, by the same steps
	private static final float[] HEARS = { 0, 0.15f, 0.45f, 0.75f }, HEARS_WELL = { 0, 0.02f, 0.12f, 0.35f };

	//one, two or three: how well he is armed for the time being
	protected static int armed(){
		//(until he has come back once: pistols and the like, mostly)
		if (com.shatteredpixel.shatteredpixeldungeon.Quests.gentle()) return Random.Float() < .85f ? 0 : 1;
		float luck = Random.Float();
		int now = com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen ? 2 : 1;
		return luck < WORSE ? now - 1 : luck > 1 - BETTER ? now + 1 : now;
	}

	protected void equip( int level ){
		give( (MagGun) com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.dressed( Reflection.newInstance( GUNS[Random.chances( ARMED[level] )] ), FITTED[level], false ) );
		float ear = Random.Float();
		giveEars( ear < HEARS_WELL[level] ? 2 : ear < HEARS[level] ? 1 : 0 );
		dress( VESTED[level], HELMED[level], com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.PLATES_RAIDER );
		medicine( KIT, BANDAGE );
		carry( PACKED[level] );
		if (level > 1 && Random.Int( 100 ) < 6) hardRounds();
	}

	//the rounds with a hard core for his gun, if there are any about yet: those for the rifles are only on the next maps
	protected void hardRounds(){
		load( com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo9Ap.class );
		if (load == null && Random.Int( 3 ) == 0) load( com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo545Ap.class );
	}

	//by night most of them have a light on the gun; it is on as long as it is dark
	public void forTheDark(){
		if (gun.light() != null || Random.Int( 100 ) >= 65) return;
		if (Random.Int( 2 ) == 0) com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.railed( gun );
		gun.fitted( com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart.Kind.XC1, com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart.Kind.M600 );
	}

	private static final float[][] VESTED = { { 90, 10, 0 }, { 66, 30, 4 }, { 45, 38, 17 }, { 25, 40, 35 } };
	private static final float[][] HELMED = { { 97, 3, 0 }, { 84, 13, 3 }, { 65, 22, 13 }, { 45, 28, 27 } };

	private com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest vest = null;
	private com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet = null;
	private com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset ears = null;
	private static final float[][] PACKED = { { 60, 20, 17, 3, 0, 0, 0 }, { 45, 23, 21, 9.5f, 1.5f, 0, 0 }, { 28, 20, 25, 20, 5.5f, 1.5f, 0 }, { 15, 15, 25, 27, 12, 5.5f, 0.5f } };
	private com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack pack = null;

	public com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack pack(){ return pack; }

	@SuppressWarnings("unchecked")
	private static final Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack>[] PACKS = new Class[]{ com.shatteredpixel.shatteredpixeldungeon.items.gear.SlingBag.class, com.shatteredpixel.shatteredpixeldungeon.items.gear.SchoolBag.class, com.shatteredpixel.shatteredpixeldungeon.items.gear.SportsBag.class,
			com.shatteredpixel.shatteredpixeldungeon.items.gear.HikingPack.class, com.shatteredpixel.shatteredpixeldungeon.items.gear.TacticalPack.class, com.shatteredpixel.shatteredpixeldungeon.items.gear.ArmyPack.class };

	protected void carry( float[] chances ){
		int c = Random.chances( chances );
		carry( c == 0 ? null : Reflection.newInstance( PACKS[c - 1] ) );
	}

	//(for the checks too)
	public void carry( com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack pack ){ this.pack = pack; }

	//what he shoots; null: the plain round. Without end while he lives, but he has to reload (GunnerDummy.endless)
	private Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo> load = null;

	public com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest vest(){ return vest; }
	public com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet(){ return helmet; }
	public com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset ears(){ return ears; }

	@Override
	protected boolean endless(){ return !(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.TrialLevel); }

	//0 nothing, 1 one of the plain headsets, 2 one of the good ones
	protected void giveEars( int well ){
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind[] k = com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.values();
		ears = well == 0 ? null : new com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset( k[Random.Int( 3 ) + (well == 2 ? 3 : 0)] );
		if (ears == null) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.wear( this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.NONE );
		else com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.wear( this, ears.kind() );
	}

	protected void dress( float[] vests, float[] helmets, int[] plates ){
		int c = Random.chances( vests );
		vest = c == 0 ? null : com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.wornVest( c, plates );
		c = Random.chances( helmets );
		helmet = c == 0 ? null : com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.wornHelmet( c );
	}

	//(for the checks and the trial hall)
	public void wear( com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest vest, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet ){
		this.vest = vest;
		this.helmet = helmet;
		if (sprite instanceof RaiderSprite) sprite.link( this );
	}

	//what is chambered is of this kind, if it goes into his gun
	protected void load( Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo> kind ){
		load = Reflection.newInstance( gun.magazine() ).ammo().isAssignableFrom( kind ) ? kind : null;
		gun.firing( load );
	}

	public int vestStops( int origin, int dmg, com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo round ){
		return com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.strike( vest, com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.sideOf( pos, origin, facingX(), facingY() ), dmg, round );
	}

	//his picture, with what he wears
	public String sheet(){
		return com.shatteredpixel.shatteredpixeldungeon.sprites.VestLook.worn( RaiderSprite.sheet( look ), vest, helmet );
	}

	protected int[] inGun(){ return new int[]{ 15, 50 }; }
	protected int[] loose(){ return new int[]{ 4, 11 }; }

	//(Quests) one with this gun and nothing on
	public void settledIn( MagGun gun, int skill ){
		skill( Skill.of( skill ) );
		arm( gun );
		giveEars( 0 );
		vest = null;
		helmet = null;
		carry( (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) null );
	}

	public static Raider create( int look ){
		return create( look, Random.Float( 0.5f ) );
	}

	//way: how far into the map he is (Skill.at)
	public static Raider create( int look, float way ){
		Raider r = new Raider();
		r.look = look;
		r.skill( Skill.at( way ) );
		r.equip( armed() );
		Item own = com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.carried();
		if (own != null) r.bag.add( own );
		r.enough = Random.IntRange( ENOUGH_MIN, ENOUGH_MAX );
		return r;
	}


	//what he has besides his gun, and how much of it is enough (in bundles of banknotes)
	private final java.util.ArrayList<Item> bag = new java.util.ArrayList<>();
	private static final int ENOUGH_MIN = 25, ENOUGH_MAX = 90;
	private static final int HOUSE_MIN = 1, HOUSE_MAX = 3, LISTENS_MIN = 30, LISTENS_MAX = 65, MOVES_ON_MIN = 60, MOVES_ON_MAX = 130;
	private int more = Random.IntRange( HOUSE_MIN, HOUSE_MAX );
	private final java.util.HashSet<Integer> done = new java.util.HashSet<>();
	private int enough = ENOUGH_MAX;
	private static final int NOTHING = 0, BOX = 1, STAIRS = 2, OUT = 3, CAMP = 4, WINDOW = 5;

	private static final int LOOKS_OUT = 55, OUT_MIN = 35, OUT_MAX = 90;
	private int lookOut = 0;
	private boolean looked = false;

	//a cell beside a window, not far. -1: none
	private int seat( BayLevel l ){
		boolean[] reach = reach( l, pos );
		BayLevel.Floor f = BayLevel.floorAt( pos );
		java.util.ArrayList<Integer> all = new java.util.ArrayList<>();
		//(from the high ones only the hero shoots)
		if (f == null || f.no > 7) return -1;
		for (int y = f.y; y < f.y + f.h; y++) for (int x = f.x; x < f.x + f.w; x++){
			int c = BayLevel.cellOf( x, y );
			if (reach[c] && l.passable[c] && (c == pos || Actor.findChar( c ) == null) && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.beside( c, 0 ) != null) all.add( c );
		}
		return all.isEmpty() ? -1 : Random.element( all );
	}

	//one turn at it. false: he goes back in, that is his turn
	private float outlook( BayLevel l ){
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow w = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this );
		if (--lookOut <= 0) return stepIn( w );
		if (lookOut % 9 == 0){
			int along = w.out() == 1 || w.out() == -1 ? l.width() : 1;
			int to = pos + w.out() * 3 + along * Random.IntRange( -2, 2 );
			faceToward( to );
			if (sprite != null && l.heroFOV[pos]) sprite.turnTo( pos, to );
		}
		return TICK;
	}

	private float stepIn( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow w ){
		int back = w.back();
		if (back == -1) return TICK;
		boolean was = Dungeon.level.heroFOV[pos];
		letGo();
		w.detach();
		move( back, false );
		if (sprite != null){
			sprite.place( back );
			sprite.visible = Dungeon.level.heroFOV[back];
		}
		lookOut = 0;
		return TICK;
	}

	@Override
	protected boolean leavesWindow( boolean wasHurt ){
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow w = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this );
		if (w == null || !(rounds() == 0 || wasHurt && (HP < HT * 0.5f || Random.Int( 100 ) < ability()))) return false;
		float t = stepIn( w );
		forget();
		rest = Random.IntRange( 15, 30 );
		spend( t );
		return true;
	}


	private static final int SHIFTS_MIN = 14, SHIFTS_MAX = 34;
	private int campBy = -1, campAt = -1, campFrom = 0, campFor = 0, shifts = SHIFTS_MIN;

	public void camp( int out, int from, int turns ){
		campBy = out;
		campFrom = from;
		campFor = turns;
	}

	//there from the start of the raid on
	public void camp( int out, int at, int turns, boolean there ){
		camp( out, 0, turns );
		campAt = at;
	}

	public boolean camps(){ return campBy != -1 && campFor > 0; }
	public int campBy(){ return campBy; }
	public boolean camping(){ return camps() && pos == campAt; }

	private boolean campNow( BayLevel l ){ return camps() && !leaving && Math.max( l.turn(), l.clock() ) >= campFrom; }

	private float campTurn( BayLevel l ){
		if (--campFor <= 0){
			letGo();
			campBy = campAt = -1;
			return TICK;
		}
		hold( campBy );
		if (sprite != null && l.heroFOV[pos]) sprite.turnTo( pos, campBy );
		if (--shifts <= 0){
			shifts = Random.IntRange( SHIFTS_MIN, SHIFTS_MAX );
			com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.heard( this, com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.CLICK );
			com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.playAt( com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.PICK_UP, pos, 0.45f, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.SMALL_FALL, 0.9f );
		}
		return TICK;
	}
	private int doing = NOTHING, box = -1, busy = 0;
	private boolean leaving = false, full = false;
	//boxes he can not get to or has no wish for
	private final java.util.HashSet<Integer> not = new java.util.HashSet<>();
	private final java.util.HashSet<Integer> climbed = new java.util.HashSet<>();

	public int worth(){
		int sum = 0;
		for (Item i : bag) sum += i.value();
		return sum;
	}

	public java.util.ArrayList<Item> bag(){ return bag; }

	protected static final int KIT = 28, BANDAGE = 40, WRAP_TURNS = 2;
	private com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit kit = null;
	private com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine dressing = null;
	private int wrapped = 0;

	//(of a hundred)
	protected void medicine( int kits, int bandages ){
		if (Random.Int( 100 ) < kits) (kit = new com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit()).uses = Random.IntRange( 1, com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit.USES );
		if (Random.Int( 100 ) < bandages) (dressing = new com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine( com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine.Kind.BANDAGE )).quantity( Random.IntRange( 1, 2 ) );
	}

	public com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit kit(){
		if (kit != null) return kit;
		for (Item i : bag) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit) return (com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit) i;
		return null;
	}

	public com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine dressing(){
		if (dressing != null) return dressing;
		for (Item i : bag) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine && ((com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine) i).kind() == com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine.Kind.BANDAGE) return (com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine) i;
		return null;
	}

	//(bleeding with something to stop it, he sees to that wherever the hero is)
	@Override
	protected boolean atEase(){
		return super.atEase() && !(buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.class ) != null && dressing() != null);
	}

	@Override
	protected int surgeries(){ return kit() == null ? 0 : kit().uses; }

	@Override
	protected void operated(){
		com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit k = kit();
		if (k == null || --k.uses > 0) return;
		if (k == kit) kit = null;
		else bag.remove( k );
	}

	@Override
	protected boolean bandages(){
		com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine m = buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.class ) == null ? null : dressing();
		if (m == null){
			wrapped = 0;
			return false;
		}
		letGo();
		com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.heard( this, com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud.SURGERY );
		if (wrapped == 0) com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.playAt( com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.USE_BANDAGE, pos, 0.6f, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.SMALL_FALL, 1f );
		if (Dungeon.level.heroFOV[pos]) sprite.showStatus( com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.NEUTRAL, m.name() );
		if (++wrapped >= WRAP_TURNS){
			wrapped = 0;
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.stop( this );
			//(bit by bit, as his)
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mending.start( this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Mending.Kind.BANDAGE );
			if (m.quantity() > 1) m.quantity( m.quantity() - 1 );
			else if (m == dressing) dressing = null;
			else bag.remove( m );
		}
		spend( TICK );
		return true;
	}

	private static final int CLOSE = 9, LOSES = 14, PEACE = 160;
	private static final float PICKS = 0.42f, STANDS = 0.6f, HURT = 0.35f;
	private Raider foe = null;
	private int foeId = -1, foeAt = -1, runTo = -1, held = 0;
	private float foeSeen = 0;
	private boolean flees = false, took = false, byThem = false;
	private final java.util.HashMap<Integer, Float> peace = new java.util.HashMap<>();
	//(for the checks: fights begun, run from, let be)
	public static final int[] MET = new int[3];

	public Raider foe(){ return foe; }
	public boolean flees(){ return foe != null && flees; }

	private boolean soldier(){ return this instanceof GovSoldier; }

	public float strength(){
		float fire = (float) Math.sqrt( gun.damage() * Math.min( 4, gun.pellets() ) * Math.max( 1.5f, gun.maxRounds() ) );
		float wears = 1f + (vest == null ? 0 : 0.2f * Math.max( vest.kind().level, Math.max( vest.plate( false ) == null ? 0 : vest.plate( false ).kind().level, vest.plate( true ) == null ? 0 : vest.plate( true ).kind().level ) )) + (helmet == null ? 0 : 0.1f);
		return fire * wears * (0.5f + ability() / 100f) * (0.15f + 0.85f * HP / HT);
	}

	private boolean sees( Char r ){
		return Dungeon.level.distance( pos, r.pos ) <= com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.sightOf( this )
				&& com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.inSight( pos, r.pos ) && com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( pos, r.pos );
	}

	private boolean before( int cell ){
		int w = Dungeon.level.width();
		float dx = cell % w - pos % w, dy = cell / w - pos / w;
		return aimX() == 0 && aimY() == 0 || dx * aimX() + dy * aimY() > 0;
	}

	//someone else he comes on
	private void lookAbout(){
		if (!(Dungeon.level instanceof BayLevel)) return;
		for (Mob m : Dungeon.level.mobs){
			if (!(m instanceof Raider) || m == this || !m.isAlive() || Dungeon.level.distance( pos, m.pos ) > com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.SIGHT) continue;
			Raider r = (Raider) m;
			if (soldier() && (r.soldier() || Dungeon.level.distance( pos, r.pos ) > CLOSE && r.foe != this)) continue;
			Float till = peace.get( r.id() );
			if (till != null && till > Actor.now() || !sees( r )) continue;
			//(behind his back: only what he happens to hear)
			if (!before( r.pos ) && Random.Int( 100 ) >= 8 + ability() / 5) continue;
			meet( r );
			if (foe != null) return;
		}
	}

	private float against( Raider r ){
		float theirs = 0;
		for (Mob m : Dungeon.level.mobs) if (m == r || r.soldier() && m instanceof GovSoldier && m.isAlive() && Dungeon.level.distance( m.pos, r.pos ) <= CLOSE) theirs += ((Raider) m).strength() * (m == r ? 1f : 0.6f);
		return strength() / Math.max( 0.1f, theirs );
	}

	private void meet( Raider r ){
		float odds = against( r );
		if (soldier()){
			against( r, false );
			return;
		}
		boolean may = ((BayLevel) Dungeon.level).mayLeave();
		if (r.soldier()){
			//(from far off he only keeps clear of them)
			if (odds > 0.6f && Dungeon.level.distance( pos, r.pos ) <= CLOSE + 3 && Random.Float() < STANDS) against( r, false );
			else if (Dungeon.level.distance( pos, r.pos ) <= CLOSE + 2) against( r, true );
			else peace.put( r.id(), Actor.now() + 20 );
			return;
		}
		if (may && !leaving && odds > 0.75f && Random.Float() < Math.min( 0.75f, PICKS * odds )) against( r, false );
		else if (odds < 0.6f && Random.Int( 2 ) == 0) against( r, true );
		else {
			MET[2]++;
			peace.put( r.id(), Actor.now() + PEACE );
			//(both see it that way)
			if (r.foe != this) r.peace.put( id(), Actor.now() + PEACE );
		}
	}

	private void against( Raider r, boolean run ){
		MET[run ? 1 : 0]++;
		foe = r;
		foeAt = r.pos;
		foeSeen = Actor.now();
		flees = run;
		took = false;
		runTo = -1;
		held = 0;
		busy = rest = 0;
		doing = NOTHING;
		goal = -1;
		way = null;
		letGo();
	}

	private void letBe(){
		if (foe != null) peace.put( foe.id(), Actor.now() + (flees ? 40 : 70) );
		foe = null;
		foeId = -1;
		flees = false;
		runTo = -1;
	}

	private boolean turnTo( int cell ){
		boolean was = before( cell );
		faceToward( cell );
		if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.turnTo( pos, cell );
		return was;
	}

	private float stepTo( int c ){
		int from = pos;
		move( c );
		moveSprite( from, pos );
		return TICK / speed();
	}

	private boolean open( int c ){
		return Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar( c ) == null && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this ) == null;
	}

	private static final int SHUNS = 7, KEEPS = 4, TOO_NEAR = 2, COMES = 4, COMES_CAREFUL = 6;
	private int shunned = -1;
	private float shunTill = 0;
	//(for the checks: turns he shot at them, steps out of their way)
	public static final int[] BEASTS = new int[2];

	protected boolean holds( int cell ){ return false; }

	private Boolean infected(){
		if (!(Dungeon.level instanceof BayLevel) || pinPulled() || com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse.danger( pos ) > 0) return null;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dazzled.on( this )) return null;
		Mutant near = null;
		int d = 0;
		boolean after = false;
		for (Mob m : Dungeon.level.mobs){
			if (!(m instanceof Mutant) || !m.isAlive()) continue;
			int x = Dungeon.level.distance( pos, m.pos );
			if (x > SHUNS) continue;
			boolean his = ((Mutant) m).prey() == this;
			//(behind his back: he hears it when it is close)
			if (!sees( m ) || !before( m.pos ) && x > 3) continue;
			if (near == null || his && !after || his == after && x < d){
				near = (Mutant) m;
				d = x;
				after = his;
			}
		}
		if (near == null) return null;
		if (mindsHero() && !(after && d <= TOO_NEAR && d < Dungeon.level.distance( pos, Dungeon.hero.pos ))) return null;
		//(enough of them are gone already: he lets it come less near)
		if (!(after && d <= (((BayLevel) Dungeon.level).mayLeave() ? COMES : COMES_CAREFUL) || d <= TOO_NEAR || soldier() && holds( near.pos ))){
			if (soldier() || foe != null && sees( foe )) return null;
			if (shunned == -1 || Actor.now() > shunTill){
				way = null;
				goal = -1;
				doing = NOTHING;
			}
			shunned = near.pos;
			shunTill = Actor.now() + 12;
			int best = -1;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = pos + n;
				if (open( c ) && Dungeon.level.trueDistance( c, near.pos ) > Dungeon.level.trueDistance( best == -1 ? pos : best, near.pos ) && !((BayLevel) Dungeon.level).guarded( ((BayLevel) Dungeon.level).house( c ) )) best = c;
			}
			if (best == -1) return null;
			BEASTS[1]++;
			busy = rest = 0;
			look( best - pos );
			spend( stepTo( best ) );
			return true;
		}
		state = PASSIVE;
		notCalm();
		busy = 0;
		if (!turnTo( near.pos )){
			spend( TICK );
			return true;
		}
		if (rounds() == 0){
			if (!reloads()) spend( TICK );
			return true;
		}
		BEASTS[0]++;
		return shootAt( near );
	}

	//a turn of it. null: nobody, the turn is still to be used; else whether it is over
	private Boolean rivals(){
		if (foe == null && foeId != -1){
			Actor a = Actor.findById( foeId );
			foeId = -1;
			if (a instanceof Raider) foe = (Raider) a;
		}
		if (mindsHero()){
			//both before him: the nearer one
			if (foe == null || !foe.isAlive() || !sees( foe ) || Dungeon.level.distance( pos, foe.pos ) >= Dungeon.level.distance( pos, Dungeon.hero.pos ) || super.mode() != 0){
				if (foe != null) letBe();
				return null;
			}
		}
		if (com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse.danger( pos ) > 0) return null;
		if (foe == null) lookAbout();
		if (foe == null) return null;
		state = PASSIVE;
		notCalm();
		if (!foe.isAlive() || !Dungeon.level.mobs.contains( foe )){
			letBe();
			rest = Random.IntRange( 6, 14 );
			return null;
		}
		boolean sees = sees( foe );
		float now = Actor.now();
		if (sees){
			foeAt = foe.pos;
			foeSeen = now;
		} else if (now - foeSeen > LOSES){
			letBe();
			return null;
		}
		if (!flees && !soldier() && sees && (HP < HT * HURT || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this )) && against( foe ) < 1.1f){
			flees = true;
			runTo = -1;
		}
		if (flees){
			Float f = run( sees );
			if (f != null){
				spend( f );
				return true;
			}
			//nowhere to go: he has to fight, or he is out of it
			if (!sees){
				spend( TICK );
				return true;
			}
		}
		if (sees){
			//(he was looking elsewhere: this turn his gun only comes round)
			if (!turnTo( foeAt )){
				spend( TICK );
				return true;
			}
			if (rounds() == 0 || !took && !com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.behindCover( foeAt, pos ) && ability() >= 25){
				took = true;
				int c = rounds() == 0 ? hidden( 1 ) : shelter();
				if (c != -1){
					spend( stepTo( c ) );
					return true;
				}
			}
			if (rounds() == 0){
				if (!reloads()) spend( TICK );
				return true;
			}
			if (!soldier() && Dungeon.level.distance( pos, foeAt ) > gun.effectiveRange() * 1.5f){
				int c = PathFinder.getStep( pos, foeAt, Dungeon.level.passable );
				if (c != -1 && open( c )){
					spend( stepTo( c ) );
					return true;
				}
			}
			return shootAt( foe );
		}
		if (reloads()) return true;
		turnTo( foeAt );
		if (soldier() || ++held <= 3 + ability() / 20){
			spend( TICK );
			return true;
		}
		//after him, to where he was last
		PathFinder.Path p = pos == foeAt ? null : PathFinder.find( pos, foeAt, clear( pos ) );
		if (p == null || p.isEmpty() || p.size() > 20 || !open( p.getFirst() )){
			letBe();
			return null;
		}
		spend( stepTo( p.getFirst() ) );
		return true;
	}

	//a cell beside him behind something low, from which he still sees the other
	private int shelter(){
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (open( c ) && com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.behindCover( foeAt, c ) && com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( c, foeAt )) return c;
		}
		return -1;
	}

	private int hidden( int far ){
		for (int n : PathFinder.NEIGHBOURS8) if (open( pos + n ) && !com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( pos + n, foeAt )) return pos + n;
		return -1;
	}

	//off, to where the other does not see him, the farther the better. null: he is there, or there is no such place
	private Float run( boolean seen ){
		if (runTo == pos) runTo = seen ? -1 : pos;
		if (runTo == -1){
			Level l = Dungeon.level;
			boolean[] may = clear( pos );
			java.util.HashMap<Integer, Integer> far = new java.util.HashMap<>();
			java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
			far.put( pos, 0 );
			next.add( pos );
			float best = -999;
			while (!next.isEmpty()){
				int c = next.poll(), d = far.get( c );
				if (d > 0){
					float is = l.trueDistance( c, foeAt ) - 0.35f * d + (com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( c, foeAt ) ? 0 : 7);
					if (is > best){
						best = is;
						runTo = c;
					}
				}
				if (d < 12) for (int n : PathFinder.NEIGHBOURS8) if (!far.containsKey( c + n ) && may[c + n] && open( c + n )){
					far.put( c + n, d + 1 );
					next.add( c + n );
				}
			}
		}
		if (runTo == -1 || runTo == pos) return null;
		PathFinder.Path p = PathFinder.find( pos, runTo, clear( pos ) );
		if (p == null || p.isEmpty() || !open( p.getFirst() )){
			runTo = -1;
			return null;
		}
		look( p.getFirst() - pos );
		return stepTo( p.getFirst() );
	}

	@Override
	public void damage( int dmg, Object src ) {
		boolean theirs = shotBy( src );
		super.damage( dmg, src );
		minds( src, theirs );
	}

	@Override
	public void struck( Object src ) {
		boolean theirs = shotBy( src );
		super.struck( src );
		minds( src, theirs );
	}

	private boolean shotBy( Object src ){
		if (src instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun) byThem = false;
		boolean theirs = src instanceof Raider && src != this && ((Raider) src).foe != null;
		if (theirs || src instanceof Mutant) byThem = true;
		return theirs;
	}

	//one of the others shoots at him: now he knows of him
	private void minds( Object src, boolean theirs ){
		if (!theirs || !isAlive() || foe == src || foe != null && sees( foe ) || soldier() && ((Raider) src).soldier()) return;
		against( (Raider) src, !soldier() && against( (Raider) src ) < 0.7f );
	}

	//what he has of his own besides the gun and what he wears
	private Item[] own(){ return new Item[]{ kit, dressing }; }

	public boolean leaving(){ return leaving; }
	public boolean searching(){ return busy > 0; }

	//is there room for it on him? What does not fit on a body does not go with him either (LootChest.Kind.BODY)
	private boolean fits( Item more ){
		//(he has his own on, and does not carry another about)
		if (more instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest || more instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet || more instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset) return false;
		Heap h = new Heap();
		h.chestKind = LootChest.Kind.BODY;
		h.bodyHolds( pack, vest );
		LootChest c = new LootChest( h );
		java.util.ArrayList<Item> all = new java.util.ArrayList<>( bag );
		all.add( 0, gun );
		for (Item i : own()) if (i != null && i != more) all.add( i );
		all.add( more );
		for (Item i : all){
			int x = i.gridX, y = i.gridY;
			boolean turned = i.gridRotated;
			boolean room = c.findSpotInside( i, true );
			if (room) h.items.add( i );
			if (i == more && !room){
				i.gridX = x;
				i.gridY = y;
				i.gridRotated = turned;
				return false;
			}
		}
		return true;
	}

	//what he sets out to do next, with one search of the way at most. false: nothing about
	private boolean plan( BayLevel l ){
		if (campNow( l )){
			if (campAt == -1) campAt = l.campSpot( campBy, this );
			if (campAt != -1 && set( CAMP, campAt, Integer.MAX_VALUE )) return true;
			campBy = campAt = -1;
		}
		if (!leaving && (full || worth() >= enough || HP < HT * 0.4f)){
			if (l.mayLeave()) leaving = true;
			//too many are gone already: with room left he goes on looting, else he keeps to where he is for a while
			// (full: he still looks for something better than what he has)
			else if (HP < HT * 0.4f) return false;
		}
		BayLevel.Floor on = BayLevel.floorAt( pos );
		if (leaving){
			if (on != null) return toStairs( l );
			int best = -1;
			for (int o : l.outs()) if (best == -1 || l.trueDistance( pos, o ) < l.trueDistance( pos, best )) best = o;
			return best != -1 && set( OUT, best, Integer.MAX_VALUE );
		}
		if (on != null && on.no == 2 && !looked && Random.Int( 100 ) < LOOKS_OUT){
			looked = true;
			int c = seat( l );
			if (c != -1 && set( WINDOW, c, Integer.MAX_VALUE )) return true;
		}
		box = pick( l, on );
		if (box == -1) return on != null && toStairs( l );
		if (doing == STAIRS) return toStairs( l );
		int at = beside( l, l.boxCell( box ) );
		if (at == -1 || !set( BOX, at, WAY )){
			not.add( box );
			box = -1;
			doing = NOTHING;
			rest = 5;
		}
		return true;
	}

	private boolean set( int what, int to, int most ){
		doing = what;
		goal = to;
		way = to == pos ? null : PathFinder.find( pos, to, clear( pos ) );
		if (to == pos || way != null && !way.isEmpty() && way.size() <= most) return true;
		doing = NOTHING;
		goal = -1;
		way = null;
		return false;
	}

	private int beside( Level l, int cell ){
		boolean[] reach = reach( l, pos );
		int best = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (c == pos) return c;
			if (reach[c] && l.passable[c] && Actor.findChar( c ) == null && (best == -1 || l.trueDistance( pos, c ) < l.trueDistance( pos, best ))) best = c;
		}
		return best;
	}

	//the next box: another in the house he is at, then (now and then) one on another of its floors, then the next house, the near and full ones first. doing = STAIRS: it is up or down the stairs
	private int pick( BayLevel l, BayLevel.Floor on ){
		doing = NOTHING;
		int here = l.house( pos );
		if (here == 0 && box != -1) here = l.boxHouse( box );
		int near = -1;
		java.util.HashMap<Integer, float[]> houses = new java.util.HashMap<>();
		java.util.HashSet<Integer> taken = new java.util.HashSet<>();
		for (Mob m : l.mobs) if (m != this && m instanceof Raider) taken.add( ((Raider) m).box );
		boolean[] reach = reach( l, pos );
		for (int i = 0; i < l.boxes(); i++){
			int c = l.boxCell( i );
			if (BayLevel.floorAt( c ) != on || not.contains( i ) || taken.contains( i ) || !l.untouched( i ) || done.contains( l.boxHouse( i ) )) continue;
			boolean get = false;
			for (int n : PathFinder.NEIGHBOURS8) get |= reach[c + n];
			if (!get) continue;
			int h = l.boxHouse( i );
			float d = l.trueDistance( pos, c );
			if (h == here || on != null){
				if (near == -1 || d < l.trueDistance( pos, l.boxCell( near ) )) near = i;
			} else if (d <= FAR * 2 && !l.guarded( h )){
				float[] s = houses.get( h );
				if (s == null) houses.put( h, s = new float[]{ 0, d, i } );
				s[0]++;
				if (d < s[1]){
					s[1] = d;
					s[2] = i;
				}
			}
		}
		if (near != -1) return near;
		if (on == null && here > 0){
			for (BayLevel.Way w : BayLevel.WAYS) if (BayLevel.floorAt( w.foot ) == null && l.house( w.foot ) == here && climbed.add( here ) && Random.Int( 2 ) == 0){
				doing = STAIRS;
				return Integer.MAX_VALUE;
			}
		}
		float[] w = new float[houses.size()];
		int[] which = new int[w.length];
		int k = 0;
		for (float[] s : houses.values()){
			w[k] = (float) (Math.min( 8, s[0] ) / Math.pow( 6 + s[1], 1.5 ));
			which[k++] = (int) s[2];
		}
		return k == 0 ? -1 : which[Random.chances( w )];
	}

	//to the stairs of the house he is in
	private boolean toStairs( BayLevel l ){
		boolean[] reach = reach( l, pos );
		int here = l.house( pos );
		box = -1;
		//(the nearest of them, and not into the soldiers' house: a cellar may lead up into several)
		BayLevel.Way best = null;
		for (BayLevel.Way w : BayLevel.WAYS){
			if (!reach[w.foot] || BayLevel.floorAt( w.foot ) != BayLevel.floorAt( pos ) || BayLevel.floorAt( pos ) == null && l.house( w.foot ) != here) continue;
			if (best == null || l.held( best ) && !l.held( w ) || l.held( best ) == l.held( w ) && l.trueDistance( pos, w.foot ) < l.trueDistance( pos, best.foot )) best = w;
		}
		if (best != null) return set( STAIRS, best.foot, Integer.MAX_VALUE );
		doing = NOTHING;
		return false;
	}

	//he is where he was going
	private float arrive( BayLevel l ){
		int what = doing;
		doing = NOTHING;
		goal = -1;
		if (what == BOX && box != -1 && l.adjacent( pos, l.boxCell( box ) )){
			Heap h = l.heaps.get( l.boxCell( box ) );
			if (h == null || !l.untouched( box )) return TICK;
			int turns = (int) Math.ceil( h.chestKind.openTime );
			for (Item i : h.items) turns += LootChest.searchTime( i );
			//(he goes about it with an ear to the door)
			busy = Math.max( 4, Math.min( LONGEST, turns * 2 ) );
			faceToward( h.pos );
			if (sprite != null && l.heroFOV[pos]) sprite.turnTo( pos, h.pos );
			return TICK;
		}
		if (what == STAIRS){
			BayLevel.Way from = null;
			for (BayLevel.Way w : BayLevel.WAYS) if (w.foot == pos) from = w;
			if (from == null) return TICK;
			java.util.ArrayList<BayLevel.Way> to = new java.util.ArrayList<>();
			for (BayLevel.Way w : BayLevel.others( from )) if ((BayLevel.floorAt( pos ) == null) == (BayLevel.floorAt( w.foot ) != null)) to.add( w );
			if (to.isEmpty()) return TICK;
			BayLevel.Way w = Random.element( to );
			int at = l.free( w.foot );
			if (at == -1) return TICK;
			for (int i = 0; i < 2; i++) com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.playAt( l.stepSound( pos ), pos, 0.7f, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.SMALL_FALL, 0.95f + 0.05f * i );
			looked = false;
			move( at, false );
			if (sprite != null){
				sprite.place( at );
				sprite.visible = l.heroFOV[at];
			}
			return BayLevel.turns( from, w );
		}
		if (what == WINDOW){
			int[] spot = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.beside( pos, 0 );
			if (spot == null) return TICK;
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.step( this, spot );
			if (sprite != null){
				sprite.place( pos );
				sprite.visible = l.heroFOV[pos];
			}
			faceToward( pos + spot[1] );
			if (sprite != null && l.heroFOV[pos]) sprite.turnTo( pos, pos + spot[1] );
			lookOut = Random.IntRange( OUT_MIN, OUT_MAX );
			return TICK;
		}
		if (what == CAMP){
			rest = 0;
			return campTurn( l );
		}
		if (what == OUT){
			//gone, with all he has
			l.gone();
			l.mobs.remove( this );
			Actor.remove( this );
			final com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s = sprite;
			if (s != null) com.watabou.noosa.Game.runOnRenderThread( () -> {
				if (s.parent != null && s.visible) s.parent.add( new com.watabou.noosa.tweeners.AlphaTweener( s, 0, 0.5f ){
					
					protected void onComplete() {
						super.onComplete();
						s.killAndErase();
					}
				} );
				else s.killAndErase();
			} );
			return TICK;
		}
		rest = Random.IntRange( 3, 12 );
		return TICK;
	}

	private static final int LONGEST = 20;

	public boolean suits( Item i ){
		if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo) return Reflection.newInstance( gun.magazine() ).ammo().isInstance( i );
		return !(i instanceof Magazine) || gun.magazine().isInstance( i );
	}
	private static final int OTHERS = 20;

	//one turn of going through a box; at the last he has what he wants of it
	private float search( BayLevel l ){
		Heap h = box == -1 ? null : l.heaps.get( l.boxCell( box ) );
		if (h == null || h.chestKind == null || !l.adjacent( pos, h.pos )){
			busy = 0;
			return TICK;
		}
		if (busy % 2 == 0 && h.chestKind.rustles != null && h.chestKind.rustles.length > 0){
			LootChest.Rustle r = h.chestKind.rustles[Random.Int( h.chestKind.rustles.length )];
			com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.playAt( r.sound, pos, 0.6f, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.SMALL_FALL, r.pitch );
		}
		if (--busy > 0) return TICK;
		l.searched( box );
		boolean left = false;
		for (Item i : h.items.toArray( new Item[0] )){
			if (com.shatteredpixel.shatteredpixeldungeon.items.CityLoot.leftBehind( i ) || !suits( i ) && Random.Int( OTHERS ) != 0) continue;
			if (fits( i )){
				h.items.remove( i );
				bag.add( i );
			} else if (!swap( h, i )) left = true;
		}
		//(two things that would not go in: he has no more room)
		if (left && fullOnce) full = true;
		fullOnce |= left;
		if (--more <= 0){
			done.add( l.boxHouse( box ) );
			more = Random.IntRange( HOUSE_MIN, HOUSE_MAX );
			rest = Random.IntRange( MOVES_ON_MIN, MOVES_ON_MAX );
		} else rest = Random.IntRange( LISTENS_MIN, LISTENS_MAX );
		return TICK;
	}

	//no room: something worth much less of what he has stays there instead
	private boolean swap( Heap h, Item better ){
		Item least = null;
		for (Item i : bag) if (i.value() < better.value() * 0.6f && (least == null || i.value() < least.value())) least = i;
		if (least == null) return false;
		int x = least.gridX, y = least.gridY;
		boolean turned = least.gridRotated;
		bag.remove( least );
		if (fits( better )){
			h.items.remove( better );
			if (new LootChest( h ).findSpotInside( least, true )){
				LootChest.hide( least );
				h.items.add( least );
				bag.add( better );
				return true;
			}
			h.items.add( better );
		}
		least.gridX = x;
		least.gridY = y;
		least.gridRotated = turned;
		bag.add( least );
		return false;
	}

	private boolean fullOnce = false;

	public MagGun gun(){
		return gun;
	}

	//---- walking about

	//how far off the next place is, and how long the way there may be (steps)
	private static final int NEAR = 10, FAR = 40, WAY = 110;
	//too far for either to see or hear the other: he only walks
	private static final int OUT_OF_REACH = 24;
	private int goal = -1, rest = Random.Int( 60 ), waited = 0;
	private PathFinder.Path way = null;

	@Override
	protected boolean act() {
		gun.lightOn = gun.light() != null && com.shatteredpixel.shatteredpixeldungeon.actors.Sky.now() == com.shatteredpixel.shatteredpixeldungeon.actors.Sky.NIGHT;
		if (BayLevel.waitsFor( this ) && com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse.danger( pos ) <= 0){
			spend( TICK );
			return true;
		}
		Boolean over = infected();
		if (over == null) over = rivals();
		if (over != null) return over;
		//(disturbed: what he was at waits)
		if (busy > 0 && !atEase()) busy = 0;
		if (atEase() && Dungeon.level.distance( pos, Dungeon.hero.pos ) > OUT_OF_REACH){
			state = PASSIVE;
			spend( idleTurn() );
			return true;
		}
		return super.act();
	}

	@Override
	protected float idleTurn() {
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this ) != null) return outlook( (BayLevel) Dungeon.level );
		if (Dungeon.level instanceof BayLevel && campNow( (BayLevel) Dungeon.level )){
			if (campAt == pos) return campTurn( (BayLevel) Dungeon.level );
			//(whatever he was at: he sets out for it now)
			if (doing != CAMP){
				busy = rest = 0;
				way = null;
			}
		}
		if (rest > 0){
			//now and then he looks another way
			if (--rest % 3 == 1) look( Random.element( new Integer[]{ -1, 1, -Dungeon.level.width(), Dungeon.level.width() } ) );
			return TICK;
		}
		BayLevel bay = Dungeon.level instanceof BayLevel ? (BayLevel) Dungeon.level : null;
		if (bay != null && busy > 0) return search( bay );
		if (bay != null && findsPack()) return TICK;
		if (bay != null && doing != NOTHING && goal == pos) return arrive( bay );
		if (way == null || way.isEmpty() || !Dungeon.level.adjacent( pos, way.getFirst() )){
			doing = NOTHING;
			if (bay != null && plan( bay )) return TICK;
			if (!setOut()){
				rest = 3;
				return TICK;
			}
		}
		int next = way.getFirst();
		if (!Dungeon.level.passable[next]){
			way = null;
			return TICK;
		}
		if (Actor.findChar( next ) != null){
			//someone in the way: he lets him by, then takes another
			if (++waited > 2){
				doing = NOTHING;
				goal = -1;
				way = null;
				waited = 0;
			}
			return TICK;
		}
		waited = 0;
		way.removeFirst();
		int from = pos;
		look( next - pos );
		move( next );
		moveSprite( from, pos );
		if (way.isEmpty() && doing == NOTHING){
			goal = -1;
			rest = Random.IntRange( 3, 12 );
		}
		return TICK / speed();
	}

	//the backpack the hero put down (Rucksack.left): one who comes by goes to it, and has the best of what is in it, once
	private boolean robbed = false;
	private static final int SEES_PACK = 7, TAKES = 3;

	private boolean findsPack(){
		if (robbed || leaving || full || soldier()) return false;
		int at = com.shatteredpixel.shatteredpixeldungeon.actors.hero.Load.left();
		if (at == -1 || at == goal && way != null || Dungeon.level.distance( pos, at ) > SEES_PACK || at == Dungeon.hero.pos) return false;
		if (Dungeon.level.distance( pos, at ) > 1){
			if (!com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.los( pos, at )) return false;
			PathFinder.Path p = PathFinder.find( pos, at, clear( pos ) );
			if (p == null || p.size() > 2 * SEES_PACK) return false;
			doing = NOTHING;
			goal = at;
			way = p;
			return false;
		}
		robbed = true;
		com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack found = null;
		for (Item i : Dungeon.level.heaps.get( at ).items) if (i instanceof com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack && ((com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) i).left) found = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) i;
		java.util.ArrayList<Item> in = new java.util.ArrayList<>( found.items );
		java.util.Collections.sort( in, ( a, b ) -> b.value() - a.value() );
		int took = 0;
		for (Item i : in) if (took < TAKES && !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag) && suits( i ) && fits( i )){
			found.items.remove( i );
			bag.add( i );
			took++;
		}
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.playAt( com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.SEARCH_CLOSET[0], pos, 0.6f, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun.SMALL_FALL, 1f );
		way = null;
		goal = -1;
		rest = 4;
		return true;
	}

	private void look( int step ){
		int to = pos + step;
		if (to < 0 || to >= Dungeon.level.length()) return;
		faceToward( to );
		if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.turnTo( pos, to );
	}

	//where he walks: nowhere the government holds (one who got in there on somebody's heels has to come out again)
	// (nor nearer to the infected he has just seen)
	private boolean[] clear( int from ){
		if (!(Dungeon.level instanceof BayLevel)) return Dungeon.level.passable;
		boolean[] may = ((BayLevel) Dungeon.level).clearOfGuards( from );
		if (shunned == -1 || Actor.now() > shunTill) return may;
		if (may == Dungeon.level.passable) may = may.clone();
		Level l = Dungeon.level;
		int w = l.width(), near = Math.min( KEEPS + 1, l.distance( from, shunned ) );
		for (int dy = -KEEPS; dy <= KEEPS; dy++) for (int dx = -KEEPS; dx <= KEEPS; dx++){
			int x = shunned % w + dx, y = shunned / w + dy;
			if (x >= 0 && y >= 0 && x < w && y < l.height() && Math.max( Math.abs( dx ), Math.abs( dy ) ) < near) may[x + w * y] = false;
		}
		return may;
	}

	//on to where he was going, or to a new place
	private boolean setOut(){
		Level l = Dungeon.level;
		boolean[] reach = reach( l, pos );
		int w = l.width();
		for (int i = 0; i < 3; i++){
			//(three times in ten into a building, if there is one about: few of the cells are indoors)
			boolean in = Random.Int( 10 ) < 3;
			for (int k = 0; goal == -1 && k < 80; k++){
				int x = pos % w + Random.IntRange( -FAR, FAR ), y = pos / w + Random.IntRange( -FAR, FAR );
				if (x < 1 || y < 1 || x >= w - 1 || y >= l.height() - 1) continue;
				int c = x + w * y;
				if (l.distance( pos, c ) >= NEAR && standable( l, reach, c ) && (!in || k >= 60 || l.roofed( c )) && !(l instanceof BayLevel && ((BayLevel) l).guarded( ((BayLevel) l).house( c ) ))) goal = c;
			}
			//on a floor of its own (BayLevel.floorAt) all is near: anywhere on it
			BayLevel.Floor f = goal == -1 && l instanceof BayLevel ? BayLevel.floorAt( pos ) : null;
			for (int k = 0; f != null && goal == -1 && k < 80; k++){
				int c = f.x + Random.Int( f.w ) + w * (f.y + Random.Int( f.h ));
				if (l.distance( pos, c ) >= 3 && standable( l, reach, c )) goal = c;
			}
			if (goal == -1) return false;
			way = goal == pos ? null : PathFinder.find( pos, goal, clear( pos ) );
			if (way != null && !way.isEmpty() && way.size() <= WAY) return true;
			goal = -1;
			way = null;
		}
		return false;
	}

	//somewhere to stop: nobody there, nothing lying there, not in a doorway
	public static boolean standable( Level l, boolean[] reach, int c ){
		return reach[c] && l.passable[c] && !l.solid[c] && !l.avoid[c]
				//(nobody stands in a glass doorway)
				&& !(l instanceof BayLevel && ((BayLevel) l).glassDoor( c )) && l.map[c] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR
				&& l.map[c] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR && l.heaps.get( c ) == null && Actor.findChar( c ) == null;
	}

	private static Level reachOf = null;
	private static final java.util.ArrayList<boolean[]> PARTS = new java.util.ArrayList<>();

	public static synchronized boolean[] reach( Level l, int from ){
		if (reachOf != l) PARTS.clear();
		reachOf = l;
		for (boolean[] r : PARTS) if (r[from]) return r;
		{
			PathFinder.buildDistanceMap( from, l.passable );
			boolean[] r = new boolean[l.length()];
			for (int i = 0; i < r.length; i++) r[i] = PathFinder.distance[i] != Integer.MAX_VALUE;
			PARTS.add( r );
			return r;
		}
	}

	@Override
	public void forget() {
		super.forget();
		goal = -1;
		way = null;
		doing = NOTHING;
		busy = 0;
		if (foe != null) letBe();
		letGo();
	}

	//----

	@Override
	protected void kick() {
		if (sprite instanceof RaiderSprite) ((RaiderSprite) sprite).kick();
	}

	@Override
	public void die( Object cause ) {
		int left = rounds();
		//(shot down at a window: he falls back into the room)
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow w = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this );
		if (w != null){
			int in = w.back();
			w.detach();
			if (in != -1) pos = in;
		}
		if (byThem && !soldier() && Dungeon.level instanceof BayLevel) ((BayLevel) Dungeon.level).fell();
		if (byThem && Dungeon.level instanceof BayLevel) ((BayLevel) Dungeon.level).notHis();
		super.die( cause );
		//(there he only falls: nothing to be searched is left behind)
		if (Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.TrialLevel) return;
		if (left < 0 || pos < 0) return;
		if (gun.mag == null || gun instanceof InnerGun){
			int holds = Reflection.newInstance( gun.magazine() ).capacity() + 1;
			left = Math.max( 1, Math.round( holds * Random.IntRange( inGun()[0], inGun()[1] ) / 100f ) );
		}
		if (gun instanceof InnerGun) ((InnerGun) gun).with( left );
		else {
			Magazine m = Reflection.newInstance( gun.magazine() ).of( load );
			//(the chambered one first: a full magazine and one more would not go into the magazine)
			gun.chambered = left > 0;
			gun.firing( load );
			gun.loadedWith( m.with( left - 1 ) );
		}
		gun.identify();
		com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo few = load != null ? Reflection.newInstance( load ) : (com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo) Reflection.newInstance( Reflection.newInstance( gun.magazine() ).ammo() );
		few.quantity( Math.max( 1, Math.round( Random.IntRange( loose()[0], loose()[1] ) * (few.pellets() > 1 ? 0.5f : few.damage() > 9 ? 0.7f : 1f) ) ) );
		//(his own things first: what he was seen using is on him)
		for (Item i : own()) if (i != null) bag.add( 0, i );
		kit = null;
		dressing = null;
		//(he always has a few rounds left: rather than those the least of what he found is not on him)
		while (!fits( few ) && !bag.isEmpty()){
			Item least = null;
			for (Item i : bag) if (least == null || i.value() < least.value()) least = i;
			bag.remove( least );
		}
		if (fits( few )) bag.add( few );
		int at = LootChest.placeForBody( Dungeon.level, pos );
		if (at == -1){
			for (Item i : new Item[]{ vest, helmet, ears, pack }) if (i != null) Dungeon.level.drop( i, pos );
			for (Item i : bag) Dungeon.level.drop( i, pos );
			Dungeon.level.drop( gun, pos ).sprite.drop();
			return;
		}
		//he lies there and can be searched. The gun is seen at once, what he had on him and what he found only with searching
		if (nadeLeft() != null) bag.add( nadeLeft() );
		for (Item i : bag) LootChest.hide( i );
		java.util.ArrayList<Item> all = new java.util.ArrayList<>( bag );
		all.add( 0, gun );
		//(what he wears is in sight as well)
		for (Item i : new Item[]{ vest, helmet, ears, pack }) if (i != null) all.add( 1, i );
		Heap body = LootChest.placeBody( Dungeon.level, at, sheet(), all.toArray( new Item[0] ) );
		body.bodyOf = kindOfMan();
		if (sprite instanceof RaiderSprite) ((RaiderSprite) sprite).leave( body );
	}

	//what is said over his body (LootChest.title): one of the raiders, or of which of the government's units (GovSoldier.Unit)
	protected String kindOfMan(){ return "raider"; }

	@Override
	public String name() {
		return Messages.get( Raider.class, "name" );
	}

	@Override
	public String description() {
		return Messages.get( Raider.class, "desc", gun.name() ) + (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this ) != null ? "\n" + Messages.get( Raider.class, "at_window" ) : "");
	}

	private static final String PACK_ON = "pack_on", PACKED_ON = "packed_on";
	private static final String LOOK = "look", GUN = "gun", GOAL = "goal", REST = "rest", BAG = "bag", ENOUGH = "enough", LEAVING = "leaving", VEST = "vest", HELMET = "helmet", EARS = "ears", LOAD = "load", CAMPS = "camps", KIT_ON = "kit_on", DRESSING = "dressing", WRAPPED = "wrapped", FOE = "foe", LOOK_OUT = "look_out";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LOOK, look );
		bundle.put( GUN, gun );
		bundle.put( GOAL, goal );
		bundle.put( REST, rest );
		bundle.put( BAG, bag );
		bundle.put( ENOUGH, enough );
		bundle.put( LEAVING, leaving );
		bundle.put( "robbed", robbed );
		if (camps()) bundle.put( CAMPS, new int[]{ campBy, campAt, campFrom, campFor } );
		if (vest != null) bundle.put( VEST, vest );
		if (helmet != null) bundle.put( HELMET, helmet );
		if (ears != null) bundle.put( EARS, ears );
		if (load != null) bundle.put( LOAD, load );
		bundle.put( PACKED_ON, pack != null );
		if (pack != null) bundle.put( PACK_ON, pack );
		if (kit != null) bundle.put( KIT_ON, kit );
		if (dressing != null) bundle.put( DRESSING, dressing );
		bundle.put( WRAPPED, wrapped );
		bundle.put( LOOK_OUT, lookOut );
		if (foe != null) bundle.put( FOE, new int[]{ foe.id(), foeAt, flees ? 1 : 0 } );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		give( (MagGun) bundle.get( GUN ) );
		super.restoreFromBundle( bundle );
		look = bundle.getInt( LOOK );
		goal = bundle.getInt( GOAL );
		rest = bundle.getInt( REST );
		bag.clear();
		if (bundle.contains( BAG )) for (com.watabou.utils.Bundlable b : bundle.getCollection( BAG )) bag.add( (Item) b );
		if (bundle.contains( ENOUGH )) enough = bundle.getInt( ENOUGH );
		leaving = bundle.getBoolean( LEAVING );
		robbed = bundle.getBoolean( "robbed" );
		if (bundle.contains( CAMPS )){
			int[] c = bundle.getIntArray( CAMPS );
			camp( c[0], c[2], c[3] );
			campAt = c[1];
		}
		vest = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest) bundle.get( VEST );
		helmet = (com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet) bundle.get( HELMET );
		ears = (com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset) bundle.get( EARS );
		load = bundle.contains( LOAD ) ? bundle.getClass( LOAD ) : null;
		//(saved before they had any: one that takes what he has)
		pack = bundle.contains( PACK_ON ) ? (com.shatteredpixel.shatteredpixeldungeon.items.gear.Rucksack) bundle.get( PACK_ON ) : bundle.contains( PACKED_ON ) || bag.isEmpty() ? null : new com.shatteredpixel.shatteredpixeldungeon.items.gear.SchoolBag();
		kit = bundle.contains( KIT_ON ) ? (com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit) bundle.get( KIT_ON ) : null;
		dressing = bundle.contains( DRESSING ) ? (com.shatteredpixel.shatteredpixeldungeon.items.medicine.CityMedicine) bundle.get( DRESSING ) : null;
		wrapped = bundle.getInt( WRAPPED );
		lookOut = bundle.getInt( LOOK_OUT );
		if (bundle.contains( FOE )){
			int[] f = bundle.getIntArray( FOE );
			foeId = f[0];
			foeAt = f[1];
			flees = f[2] == 1;
			foeSeen = Actor.now();
		}
		gun.firing( load );
	}
}
