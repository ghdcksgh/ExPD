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
package com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

public class RaidWeapon extends Weapon {

	public enum Family {
		//cells it is heard from, accuracy, sound of a hit and its pitch
		SWORD  ( 3,  0,     Assets.Sounds.HIT_SLASH, 1.0f ), //the next blow after waiting always hits
		DAGGER ( 3,  0,     Assets.Sounds.HIT_STAB,  1.1f ), //sneak attacks x2, and quiet ones
		SPEAR  ( 3,  0,     Assets.Sounds.HIT_STAB,  0.9f ), //reaches 2 cells, worse up close
		BLUNT  ( 4, -0.15f, Assets.Sounds.HIT_CRUSH, 1.0f ), //ignores 30% of armour, stuns against a wall
		SHIELD ( 4,  0,     Assets.Sounds.HIT,       1.0f ), //its bearer takes 30% less damage
		BOW    ( 3,  0,     Assets.Sounds.HIT_ARROW, 1.0f ); //shoots 7 cells (RaidBow)

		final int heard;
		final float accuracy;
		final String sound;
		final float pitch;

		Family( int heard, float accuracy, String sound, float pitch ){
			this.heard = heard;
			this.accuracy = accuracy;
			this.sound = sound;
			this.pitch = pitch;
		}
	}

	//the damage of each kind is already in the list below (heavy +15%, light -15%)
	public enum Kind {
		PLAIN( 0, 0 ), HEAVY( -0.10f, 1 ), LIGHT( 0.10f, -1 );

		final float accuracy;
		final int heard;

		Kind( float accuracy, int heard ){
			this.accuracy = accuracy;
			this.heard = heard;
		}
	}

	public enum Model {
		OLD_SWORD        ( Family.SWORD, 1, Kind.PLAIN, 1, 10, 1, 3 ),
		BLUNT_GREATSWORD ( Family.SWORD, 1, Kind.HEAVY, 1, 12, 1, 4 ),
		TRAINING_SWORD   ( Family.SWORD, 1, Kind.LIGHT, 1, 8, 1, 2 ),
		SWORD            ( Family.SWORD, 2, Kind.PLAIN, 2, 12, 1, 3 ),
		GREATSWORD       ( Family.SWORD, 2, Kind.HEAVY, 2, 14, 1, 4 ),
		SHORT_SWORD      ( Family.SWORD, 2, Kind.LIGHT, 2, 10, 1, 2 ),
		STEEL_SWORD      ( Family.SWORD, 3, Kind.PLAIN, 5, 13, 1, 3 ),
		STEEL_GREATSWORD ( Family.SWORD, 3, Kind.HEAVY, 5, 16, 1, 4 ),
		RAPIER           ( Family.SWORD, 3, Kind.LIGHT, 4, 11, 1, 2 ),
		KNIGHT_SWORD     ( Family.SWORD, 4, Kind.PLAIN, 3, 20, 1, 3 ),
		KNIGHT_GREATSWORD( Family.SWORD, 4, Kind.HEAVY, 3, 23, 1, 4 ),

		OLD_DAGGER       ( Family.DAGGER, 1, Kind.PLAIN, 1, 8, 1, 2 ),
		RUSTY_SHIV       ( Family.DAGGER, 1, Kind.LIGHT, 1, 7, 1, 1 ),
		DAGGER           ( Family.DAGGER, 2, Kind.PLAIN, 2, 10, 1, 2 ),
		KNIFE            ( Family.DAGGER, 2, Kind.LIGHT, 2, 8, 1, 1 ),
		STEEL_DAGGER     ( Family.DAGGER, 3, Kind.PLAIN, 4, 11, 1, 2 ),
		STEEL_KNIFE      ( Family.DAGGER, 3, Kind.LIGHT, 3, 10, 1, 1 ),
		KNIGHT_DAGGER    ( Family.DAGGER, 4, Kind.PLAIN, 2, 17, 1, 2 ),
		SILVER_KNIFE     ( Family.DAGGER, 4, Kind.LIGHT, 2, 14, 1, 1 ),

		OLD_SPEAR        ( Family.SPEAR, 1, Kind.PLAIN, 1, 11, 1, 4 ),
		OLD_SHORT_SPEAR  ( Family.SPEAR, 1, Kind.LIGHT, 1, 9, 1, 3 ),
		SPEAR            ( Family.SPEAR, 2, Kind.PLAIN, 2, 13, 1, 4 ),
		PIKE             ( Family.SPEAR, 2, Kind.HEAVY, 2, 15, 1, 5 ),
		STEEL_SPEAR      ( Family.SPEAR, 3, Kind.PLAIN, 6, 14, 1, 4 ),
		STEEL_SHORT_SPEAR( Family.SPEAR, 3, Kind.LIGHT, 5, 12, 1, 3 ),
		LANCE            ( Family.SPEAR, 4, Kind.PLAIN, 4, 21, 1, 4 ),
		KNIGHT_PIKE      ( Family.SPEAR, 4, Kind.HEAVY, 4, 25, 1, 5 ),

		OLD_MACE         ( Family.BLUNT, 1, Kind.PLAIN, 1, 9, 1, 3 ),
		OLD_HAMMER       ( Family.BLUNT, 1, Kind.HEAVY, 1, 11, 1, 4 ),
		MACE             ( Family.BLUNT, 2, Kind.PLAIN, 2, 11, 1, 3 ),
		CUDGEL           ( Family.BLUNT, 2, Kind.LIGHT, 2, 9, 1, 2 ),
		SPIKED_MACE      ( Family.BLUNT, 3, Kind.PLAIN, 5, 12, 1, 3 ),
		WAR_HAMMER       ( Family.BLUNT, 3, Kind.HEAVY, 5, 15, 1, 4 ),
		KNIGHT_MACE      ( Family.BLUNT, 4, Kind.PLAIN, 3, 18, 1, 3 ),
		SHORT_MACE       ( Family.BLUNT, 4, Kind.LIGHT, 3, 15, 1, 2 ),

		OLD_SHIELD       ( Family.SHIELD, 1, Kind.PLAIN, 1, 6, 2, 2 ),
		RUSTY_SHIELD     ( Family.SHIELD, 1, Kind.LIGHT, 1, 5, 1, 1 ),
		SHIELD           ( Family.SHIELD, 2, Kind.PLAIN, 2, 7, 2, 2 ),
		ROUND_SHIELD     ( Family.SHIELD, 2, Kind.LIGHT, 2, 6, 1, 1 ),
		STEEL_SHIELD     ( Family.SHIELD, 3, Kind.PLAIN, 4, 7, 2, 2 ),
		TOWER_SHIELD     ( Family.SHIELD, 3, Kind.HEAVY, 4, 9, 2, 3 ),
		KNIGHT_SHIELD    ( Family.SHIELD, 4, Kind.PLAIN, 2, 13, 2, 2 ),
		SCALE_SHIELD     ( Family.SHIELD, 4, Kind.HEAVY, 2, 15, 2, 3 ),

		OLD_BOW          ( Family.BOW, 1, Kind.PLAIN, 1, 5, 1, 3 ),
		PRACTICE_BOW     ( Family.BOW, 1, Kind.LIGHT, 1, 4, 1, 2 ),
		BOW              ( Family.BOW, 2, Kind.PLAIN, 2, 6, 1, 3 ),
		LONGBOW          ( Family.BOW, 2, Kind.HEAVY, 2, 8, 1, 4 ),
		SHORT_BOW        ( Family.BOW, 2, Kind.LIGHT, 1, 5, 1, 2 ),
		HORN_BOW         ( Family.BOW, 3, Kind.PLAIN, 3, 7, 1, 3 ),
		GREAT_BOW        ( Family.BOW, 3, Kind.HEAVY, 4, 9, 1, 4 ),
		ROYAL_BOW        ( Family.BOW, 4, Kind.PLAIN, 2, 11, 1, 3 ),
		CAVALRY_BOW      ( Family.BOW, 4, Kind.LIGHT, 2, 8, 1, 2 );

		public final Family family;
		public final ItemGrade grade;
		public final Kind kind;
		public final int min, max, w, h;

		Model( Family family, int grade, Kind kind, int min, int max, int w, int h ){
			this.family = family;
			this.grade = ItemGrade.values()[grade-1];
			this.kind = kind;
			this.min = min;
			this.max = max;
			this.w = w;
			this.h = h;
		}

		String key(){
			return name().toLowerCase( Locale.ENGLISH );
		}
	}

	private Model model;

	//only for loading a save, which then sets the right model
	public RaidWeapon(){
		this( Model.OLD_SWORD );
	}

	protected RaidWeapon( Model model ){
		set( model );
		levelKnown = cursedKnown = true;
	}

	public static RaidWeapon make( Model model ){
		return model.family == Family.BOW ? new RaidBow( model ) : new RaidWeapon( model );
	}

	public Model model(){
		return model;
	}

	private void set( Model model ){
		this.model = model;
		image = ItemSpriteSheet.WEAPONS + model.ordinal();
		hitSound = model.family.sound;
		hitSoundPitch = model.family.pitch;
		RCH = model.family == Family.SPEAR ? 2 : 1;
	}

	//--- which one turns up

	private static final float[] GRADE_ODDS = { 62, 28, 8, 2 };

	//any weapon that can be put into a container of this many columns and rows and takes no more than this many cells:
	// first the grade by its odds, then one of that grade
	public static RaidWeapon random( int cols, int rows, int cells ){
		ItemGrade grade = ItemGrade.values()[Random.chances( GRADE_ODDS )];
		ArrayList<Model> those = new ArrayList<>();
		for (Model m : Model.values()){
			if (m.grade == grade && m.w * m.h <= cells
					&& (m.w <= cols && m.h <= rows || m.h <= cols && m.w <= rows)) those.add( m );
		}
		return those.isEmpty() ? null : make( Random.element( those ) );
	}

	private static final Model[] STARTERS = {
			Model.OLD_SWORD, Model.BLUNT_GREATSWORD, Model.OLD_MACE,
			Model.OLD_SPEAR, Model.OLD_BOW, Model.TRAINING_SWORD,
			Model.OLD_SHIELD, Model.RUSTY_SHIELD, Model.OLD_SHORT_SPEAR,
			Model.OLD_DAGGER, Model.RUSTY_SHIV, Model.PRACTICE_BOW
	};

	public static RaidWeapon starter(){
		return make( Random.element( STARTERS ) );
	}

	//--- what it is

	@Override
	public ItemGrade grade() { return model.grade; }

	@Override
	public int gridW() { return model.w; }

	@Override
	public int gridH() { return model.h; }

	//in the bag, 13 to a row, each in a place of 2x5 cells. Its own image is how it lies on the floor
	@Override
	public Image gridIcon() {
		int i = model.ordinal();
		return new Image( Assets.Sprites.WEAPONS_INV, i % 13 * 32, i / 13 * 80, model.w * 16, model.h * 16 );
	}

	@Override
	public String name() { return Messages.get( RaidWeapon.class, model.key() ); }

	@Override
	public String desc() { return Messages.get( RaidWeapon.class, model.key() + "_desc" ); }

	@Override
	public String info() {
		String family = model.family.name().toLowerCase( Locale.ENGLISH );
		return super.info()
				+ "\n\n" + Messages.get( RaidWeapon.class, "stats", Messages.get( RaidWeapon.class, family ),
						Messages.get( RaidWeapon.class, model.kind.name().toLowerCase( Locale.ENGLISH ) ), model.min, model.max )
				+ "\n" + Messages.get( RaidWeapon.class, family + "_rule" );
	}

	@Override
	public int min( int lvl ) { return model.min; }

	@Override
	public int max( int lvl ) { return model.max; }

	@Override
	public int STRReq( int lvl ) { return 0; }

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public Item random() { return this; }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((RaidWeapon) item).model == model;
	}

	@Override
	public Item virtual() {
		return make( model ).quantity( 0 );
	}

	//--- fighting

	protected boolean adjacent( Char a, Char b ){
		return Dungeon.level.adjacent( a.pos, b.pos );
	}

	//was the blow under way struck at someone who did not see it coming? Set when its accuracy is asked for,
	// which is before anything else
	private boolean sneak = false;

	protected float accuracy( Char owner, Char target ){
		float accuracy = 1 + model.family.accuracy + model.kind.accuracy;
		if (model.family == Family.SPEAR && adjacent( owner, target )) accuracy -= 0.15f;
		if (model.family == Family.SWORD && steady( owner )) accuracy = Float.POSITIVE_INFINITY;
		return accuracy;
	}

	@Override
	public float accuracyFactor( Char owner, Char target ) {
		look( owner, target );
		return accuracy( owner, target );
	}

	protected void look( Char owner, Char target ){
		sneak = target instanceof Mob && ((Mob) target).surprisedBy( owner );
	}

	//sneak attacks always hit (Mob.defenseSkill) and do more: x2 with a dagger, x1.3 with anything else
	protected int sneaky( int damage ){
		return sneak ? Math.round( damage * (model.family == Family.DAGGER ? 2f : 1.3f) ) : damage;
	}

	@Override
	public int damageRoll( Char owner ) {
		return sneaky( super.damageRoll( owner ) );
	}

	//how much of an enemy's armour is left against it
	public int pierce( int armor ){
		return model.family == Family.BLUNT ? Math.round( armor * 0.7f ) : armor;
	}

	//an enemy's blow on the hero who holds this
	public float taken( float damage ){
		return model.family == Family.SHIELD ? damage * 0.7f : damage;
	}

	private static final float STUN_AGAIN = 10f;

	//after the hero has struck with it, whether it hit or not
	public void struck( Hero hero, Char enemy, boolean hit ){
		if (model.family == Family.SWORD) Buff.detach( hero, Steady.class );

		//a blow that drives the enemy into the wall behind it
		if (hit && model.family == Family.BLUNT && enemy.isAlive() && adjacent( hero, enemy )
				&& enemy.buff( WallStun.class ) == null && wall( 2*enemy.pos - hero.pos )){
			//it loses the turn it is about to take, and no more: the stun is over just before the one after it
			if (Buff.prolong( enemy, Paralysis.class, 0.9f ).target != null) Buff.affect( enemy, WallStun.class, STUN_AGAIN );
		}

		noise( hero.pos );
	}

	private static boolean wall( int cell ){
		return Dungeon.level.insideMap( cell ) ? Dungeon.level.solid[cell] && !Dungeon.level.passable[cell] : true;
	}

	//who has been stunned against a wall a short while ago is not stunned again
	public static class WallStun extends FlavourBuff { }

	//whoever is near enough to hear the fight comes to look
	protected void noise( int cell ){
		int cells = (sneak && model.family == Family.DAGGER ? 1 : model.family.heard + model.kind.heard);
		sneak = false;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY
					&& (m.state == m.SLEEPING || m.state == m.WANDERING || m.state == m.INVESTIGATING)
					&& Dungeon.level.distance( m.pos, cell ) <= cells) m.beckon( cell );
		}
	}

	//--- waiting a turn in place: a sword's next blow always hits, a bow is aimed

	//called for every turn the hero waits
	public static void waited( Hero hero ){
		KindOfWeapon w = hero.belongings.weapon();
		if (w instanceof RaidWeapon && (((RaidWeapon) w).model.family == Family.SWORD || w instanceof RaidBow)){
			Steady s = Buff.affect( hero, Steady.class );
			s.pos = hero.pos;
			s.bow = w instanceof RaidBow;
			if (s.bow) faceNearest( hero );
			BuffIndicator.refreshHero();
		}
	}

	//an archer aims at the nearest enemy in sight
	private static void faceNearest( Hero hero ){
		Mob nearest = null;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
					&& (nearest == null || Dungeon.level.distance( hero.pos, m.pos ) < Dungeon.level.distance( hero.pos, nearest.pos ))) nearest = m;
		}
		if (nearest != null && hero.sprite != null) hero.sprite.turnTo( hero.pos, nearest.pos );
	}

	protected static boolean steady( Char owner ){
		Steady s = owner.buff( Steady.class );
		return s != null && s.pos == owner.pos;
	}

	public static class Steady extends Buff {

		{
			type = buffType.POSITIVE;
			announced = false;
		}

		private int pos = -1;
		private boolean bow = false;

		@Override
		public boolean act() {
			if (pos != target.pos) detach();
			else spend( TICK );
			return true;
		}

		@Override
		public int icon() { return bow ? BuffIndicator.TARGETED : BuffIndicator.TIME; }

		@Override
		public String name() { return Messages.get( this, bow ? "aim" : "name" ); }

		@Override
		public String desc() { return Messages.get( this, bow ? "aim_desc" : "desc" ); }

		private static final String POS = "pos", BOW = "bow";

		@Override
		public void storeInBundle( Bundle bundle ) {
			super.storeInBundle( bundle );
			bundle.put( POS, pos );
			bundle.put( BOW, bow );
		}

		@Override
		public void restoreFromBundle( Bundle bundle ) {
			super.restoreFromBundle( bundle );
			pos = bundle.getInt( POS );
			bow = bundle.getBoolean( BOW );
		}
	}

	//--- two weapons: the one in the second slot comes to hand in a turn, and the other goes back (weapon doc)

	public static final String AC_SWAP = "SWAP";

	private boolean canSwap( Hero hero ){
		return hero.belongings.secondWep == this || hero.belongings.weapon == this && hero.belongings.secondWep != null;
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (canSwap( hero )) actions.add( AC_SWAP );
		return actions;
	}

	//what a quickslot does with it
	@Override
	public String defaultAction() {
		return Dungeon.hero != null && canSwap( Dungeon.hero ) ? AC_SWAP : null;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_SWAP ) && canSwap( hero )) swapHands( hero );
	}

	public static void swapHands( Hero hero ){
		KindOfWeapon main = hero.belongings.weapon;
		hero.belongings.weapon = hero.belongings.secondWep;
		hero.belongings.secondWep = main;
		Buff.detach( hero, Steady.class );
		hero.sprite.operate( hero.pos );
		Sample.INSTANCE.play( Assets.Sounds.UNLOCK );
		hero.spendAndNext( Actor.TICK );
		updateQuickslot();
		AttackIndicator.updateState();
	}

	@Override
	public boolean doEquip( Hero hero ) {
		Buff.detach( hero, Steady.class );
		return super.doEquip( hero );
	}

	//--- saving

	private static final String MODEL = "model";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MODEL, model );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		set( bundle.getEnum( MODEL, Model.class ) );
	}
}
