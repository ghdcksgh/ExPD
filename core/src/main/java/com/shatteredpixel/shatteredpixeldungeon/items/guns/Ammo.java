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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

//Extract Pixel Dungeon: loose rounds of one calibre. Like Tarkov, one picture of a single round and the number
// in the corner of its cell; they stack. They are put into magazines (Magazine, "fill"), not into the gun.
public abstract class Ammo extends Item {

	public static Ammo nearest( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Class<? extends Ammo> kind ){
		Ammo his = hero.belongings.getItem( kind );
		if (his != null) return his;
		java.util.ArrayList<? extends Ammo> there = com.shatteredpixel.shatteredpixeldungeon.items.InBox.all( kind );
		return there.isEmpty() ? null : there.get( 0 );
	}

	//of just this kind (Ammo9Ap and the plain one go into the same magazines)
	public static Ammo exactly( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Class<? extends Ammo> kind ){
		java.util.ArrayList<Ammo> all = new java.util.ArrayList<>( hero.belongings.getAllItems( Ammo.class ) );
		all.addAll( com.shatteredpixel.shatteredpixeldungeon.items.InBox.all( Ammo.class ) );
		for (Ammo a : all) if (a.getClass() == kind) return a;
		return null;
	}

	{
		stackable = true;
	}

	public abstract int roubles();

	//in bundles of notes (1000 roubles) for the whole stack
	@Override
	public int value() { return Math.max( 1, Math.round( quantity * roubles() / 1000f ) ); }

	//Extract Pixel Dungeon: the damage is the round's, not the gun's, as in Tarkov: that of one round, or of each pellet of a shell
	public abstract int damage();

	//what it goes through, and how hard it is on what stops it (Protection): Tarkov's numbers for the plain round of its calibre
	public abstract float penetration();
	public abstract float armorDamage();

	@Override
	public final com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade grade(){
		int most = through();
		return com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade.values()[most <= 2 ? 0 : most <= 4 ? 1 : 2];
	}
	//how rare it is, which the grade said before: for how long it takes to be found out (LootChest) and whether it may lie about loose (LooseItems)
	public com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade rarity(){ return com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade.provisional( this ); }
	//the highest class of armour it goes through nine times in ten or more while that is whole, 0 to 6 (Protection.chance)
	public int through(){ return Math.max( 0, Math.min( 6, (int) (penetration() / 10f) ) ); }

	public int pellets(){
		return 1;
	}

	//how much harder it kicks, and how much wider it goes, than the plain round of its calibre
	public float recoil(){ return 1f; }
	public float circle(){ return 1f; }
	//how often a wound of it bleeds; below 0: as any other
	public float bleeds(){ return -1f; }
	//slower than sound: quieter still through a suppressor
	public boolean quiet(){ return false; }
	//it glows all the way: whoever it is fired at sees at once where from (SoundCloud.offBy), whatever is on the muzzle
	public boolean traced(){ return false; }
	@Override
	public String desc(){ return ""; }

	@Override
	public String[][] stats(){
		java.util.ArrayList<String[]> s = new java.util.ArrayList<>();
		s.add( line( "damage", pellets() > 1 ? Messages.get( Ammo.class, "pellets", damage(), pellets() ) : Integer.toString( damage() ) ) );
		s.add( line( "penetration", Integer.toString( Math.round( penetration() ) ) ) );
		int most = through();
		//(and how often the class above it)
		int next = most == 6 ? 0 : Math.round( 100 * com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.chance( penetration(), (most + 1) * 10 ) );
		String to = most < 1 ? Messages.get( Ammo.class, "none" ) : Messages.get( Ammo.class, "class", most );
		s.add( line( "through", next < 1 ? to : Messages.get( Ammo.class, "next", to, most + 1, next ) ) );
		s.add( line( "armor", percent( armorDamage() ) + "%" ) );
		s.add( line( "bleeds", percent( bleeds() < 0 ? com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.ROUND : bleeds() ) + "%" ) );
		if (recoil() != 1) s.add( line( "recoil", signed( recoil() ) ) );
		if (circle() != 1) s.add( line( "circle", signed( circle() ) ) );
		if (quiet())  s.add( line( "quiet", Messages.get( Ammo.class, "quiet_value" ) ) );
		if (traced()) s.add( line( "traced", Messages.get( Ammo.class, "traced_value" ) ) );
		return s.toArray( new String[0][] );
	}

	private static int percent( float k ){ return Math.round( k * 100 ); }
	private static String signed( float k ){ return (k > 1 ? "+" : "-") + Math.abs( percent( k ) - 100 ) + "%"; }
	private static String[] line( String key, String value ){ return new String[]{ Messages.get( Ammo.class, key ), value }; }

	//how its tip looks on top of a magazine (sprites/magazines.png)
	public char tip(){ return 'P'; }

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
