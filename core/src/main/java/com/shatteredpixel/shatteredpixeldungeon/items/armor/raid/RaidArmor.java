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
package com.shatteredpixel.shatteredpixeldungeon.items.armor.raid;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Locale;

public class RaidArmor extends Armor {

	public enum Weight {
		//cells its wearer's steps are heard from, and how often in 100 an armour found is one of these
		LEATHER( 2, 50 ), CHAIN( 3, 35 ), PLATE( 4, 15 );

		final int heard;
		final float odds;

		Weight( int heard, float odds ){
			this.heard = heard;
			this.odds = odds;
		}
	}

	public enum Model {
		OLD_LEATHER ( Weight.LEATHER, 1, 10, 1, 2 ),
		LEATHER     ( Weight.LEATHER, 2, 13, 1, 2 ),
		LIGHT       ( Weight.LEATHER, 3, 16, 2, 2 ),
		CAVALRY     ( Weight.LEATHER, 4, 18, 3, 2 ),

		OLD_CHAIN   ( Weight.CHAIN, 1, 22, 0, 3 ),
		CHAIN       ( Weight.CHAIN, 2, 26, 0, 3 ),
		SCALE       ( Weight.CHAIN, 3, 31, 0, 3 ),
		SILVER_SCALE( Weight.CHAIN, 4, 36, 0, 3 ),

		OLD_PLATE   ( Weight.PLATE, 1, 28, -1, 5 ),
		PLATE       ( Weight.PLATE, 2, 33, -1, 5 ),
		HEAVY       ( Weight.PLATE, 3, 38, -2, 5 ),
		KNIGHT      ( Weight.PLATE, 4, 45, -3, 5 );

		public final Weight weight;
		public final ItemGrade grade;
		public final int defense, evasion, clothes;

		Model( Weight weight, int grade, int defense, int evasion, int clothes ){
			this.weight = weight;
			this.grade = ItemGrade.values()[grade-1];
			this.defense = defense;
			this.evasion = evasion;
			this.clothes = clothes;
		}

		//"armor_leather", so that the names of an armour and of its weight are not mixed up
		String key(){
			return "armor_" + name().toLowerCase( Locale.ENGLISH );
		}
	}

	private Model model;

	//only for loading a save, which then sets the right model
	public RaidArmor(){
		this( Model.OLD_LEATHER );
	}

	private RaidArmor( Model model ){
		super( model.clothes );
		set( model );
		levelKnown = cursedKnown = true;
	}

	public static RaidArmor make( Model model ){
		return new RaidArmor( model );
	}

	public Model model(){
		return model;
	}

	private void set( Model model ){
		this.model = model;
		tier = model.clothes;
		image = ItemSpriteSheet.ARMORS + model.ordinal();
	}

	//--- which one turns up

	private static final float[] GRADE_ODDS = { 62, 28, 8, 2 };

	public static RaidArmor found(){
		float[] odds = new float[Weight.values().length];
		for (Weight w : Weight.values()) odds[w.ordinal()] = w.odds;
		Weight weight = Weight.values()[Random.chances( odds )];
		ItemGrade grade = ItemGrade.values()[Random.chances( GRADE_ODDS )];
		for (Model m : Model.values()){
			if (m.weight == weight && m.grade == grade) return make( m );
		}
		return null;
	}

	//what a new hero comes in, whatever the school (item doc)
	public static RaidArmor starter(){
		return make( Model.OLD_LEATHER );
	}

	//--- what it is

	@Override
	public ItemGrade grade() { return model.grade; }

	@Override
	public int gridW() { return 2; }

	@Override
	public int gridH() { return 3; }

	//in the bag. Its own image is how it lies on the floor
	@Override
	public Image gridIcon() {
		return new Image( Assets.Sprites.ARMORS_INV, model.ordinal() * 32, 0, 32, 48 );
	}

	@Override
	public String name() { return Messages.get( RaidArmor.class, model.key() ); }

	@Override
	public String desc() { return Messages.get( RaidArmor.class, model.key() + "_desc" ); }

	@Override
	public String info() {
		String weight = model.weight.name().toLowerCase( Locale.ENGLISH );
		String info = itemInfo()
				+ "\n\n" + Messages.get( RaidArmor.class, "stats", Messages.get( RaidArmor.class, weight ), model.defense,
						(model.evasion > 0 ? "+" : "") + model.evasion, model.weight.heard )
				+ "\n" + Messages.get( RaidArmor.class, weight + "_rule" );
		if (seal != null) info += "\n\n" + Messages.get( Armor.class, "seal_attached", seal.maxShield( tier, level() ) );
		return info;
	}

	//it stops a part of each blow (proc), not a fixed amount
	@Override
	public int DRMin( int lvl ) { return 0; }

	@Override
	public int DRMax( int lvl ) { return 0; }

	@Override
	public int STRReq( int lvl ) { return 0; }

	@Override
	public float speedFactor( Char owner, float speed ) { return speed; }

	@Override
	public float evasionFactor( Char owner, float evasion ) {
		return testingNoArmDefSkill ? evasion : evasion + model.evasion;
	}

	@Override
	public boolean isUpgradable() { return false; }

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public int value() { return 0; }

	@Override
	public Item random() { return this; }

	@Override
	public boolean isSimilar( Item item ) {
		return super.isSimilar( item ) && ((RaidArmor) item).model == model;
	}

	@Override
	public Item virtual() {
		return make( model ).quantity( 0 );
	}

	//--- wearing it

	//a blow by hand, claw or arrow. What is left over a whole point is a chance of one more, or 10% of a small blow would be nothing
	@Override
	public int proc( Char attacker, Char defender, int damage ) {
		float left = super.proc( attacker, defender, damage ) * (100 - model.defense) / 100f;
		int whole = (int) left;
		return whole + (Random.Float() < left - whole ? 1 : 0);
	}

	public static int stops( Char ch, int damage ){
		Armor worn = ch instanceof Hero ? ((Hero) ch).belongings.armor() : null;
		if (!(worn instanceof RaidArmor)) return 0;
		float taken = damage * ((RaidArmor) worn).model.defense / 100f;
		int whole = (int) taken;
		if (Random.Float() < taken - whole) whole++;
		return Math.max( 0, Math.min( whole, damage - 1 ) );
	}

	//the hero has taken a step: whoever is near enough to hear it comes to look. Nothing worn is as quiet as leather
	public static void step( Hero hero ){
		Armor worn = hero.belongings.armor();
		int heard = worn instanceof RaidArmor ? ((RaidArmor) worn).model.weight.heard : Weight.LEATHER.heard;
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance( m.pos, hero.pos ) <= heard) m.hearStep( hero.pos );
		}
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
