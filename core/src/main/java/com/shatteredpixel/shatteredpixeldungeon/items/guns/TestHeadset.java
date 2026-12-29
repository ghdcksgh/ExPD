/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class TestHeadset extends Item {

	public enum Kind {
		BEACON( Headset.NORMAL, 9, 1.2f, 1.4f, 0.75f, 0.85f, 0.9f, 4 ),
		LITTLEBIRD( Headset.NORMAL, 13, 1.35f, 1.6f, 0.55f, 0.5f, 0.85f, 3 ),
		HARBORTON( Headset.NORMAL, 16, 1.5f, 1.7f, 0.25f, 0.6f, 0.85f, 3 ),
		SONAR( Headset.GOOD, 27, 1.65f, 2f, 0.5f, 0.7f, 0.75f, 2 ),
		OWL( Headset.GOOD, 32, 1.65f, 2.4f, 0.65f, 0.75f, 0.6f, 1 ),
		ECHOLINE( Headset.GOOD, 38, 1.85f, 2.4f, 0.35f, 0.55f, 0.7f, 1 );

		public final int tier, worth, marks;
		public final float reach, quiet, around, shots, tight;

		Kind( int tier, int worth, float reach, float quiet, float around, float shots, float tight, int marks ){
			this.reach = reach;
			this.quiet = quiet;
			this.around = around;
			this.shots = shots;
			this.tight = tight;
			this.marks = marks;
			this.tier = tier;
			this.worth = worth;
		}
	}

	private Kind kind;
	public int tier;

	public TestHeadset(){
		this( Kind.BEACON );
	}

	public TestHeadset( Kind kind ){
		set( kind );
	}

	private void set( Kind kind ){
		this.kind = kind;
		tier = kind.tier;
		image = ItemSpriteSheet.HEADSETS + kind.ordinal();
	}

	public Kind kind(){ return kind; }

	public TestHeadset good(){
		set( Kind.SONAR );
		return this;
	}

	@Override
	public boolean takesCells() { return true; }

	@Override
	public int gridW() { return 2; }

	@Override
	public int gridH() { return 2; }

	@Override
	public com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade grade() {
		return tier >= Headset.GOOD ? com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade.JANYEONG : com.shatteredpixel.shatteredpixeldungeon.items.ItemGrade.JANHEUN;
	}

	@Override
	public int value() { return kind.worth; }

	@Override
	public boolean isSimilar( Item item ) { return super.isSimilar( item ) && ((TestHeadset) item).kind == kind; }

	@Override
	public com.watabou.noosa.Image gridIcon() {
		return new com.watabou.noosa.Image( Assets.Sprites.HEADGEAR_INV, kind.ordinal() * 41 + 1, 42, 39, 39 );
	}

	@Override
	public String kindName() { return Messages.get( TestHeadset.class, "kind" ); }

	@Override
	public String[][] stats() {
		return new String[][]{
				{ Messages.get( TestHeadset.class, "stat_steps" ), Messages.get( TestHeadset.class, "value_steps", Math.round( com.shatteredpixel.shatteredpixeldungeon.levels.Trial.BARE * kind.reach ), com.shatteredpixel.shatteredpixeldungeon.levels.Trial.BARE ) },
				{ Messages.get( TestHeadset.class, "stat_quiet" ), "+" + Math.round( (kind.quiet - 1) * 100 ) + "%" },
				{ Messages.get( TestHeadset.class, "stat_around" ), "-" + Math.round( (1 - kind.around) * 100 ) + "%" },
				{ Messages.get( TestHeadset.class, "stat_shots" ), "-" + Math.round( (1 - kind.shots) * 100 ) + "%" },
				{ Messages.get( TestHeadset.class, "stat_marks" ), Messages.get( TestHeadset.class, "marks_" + kind.marks ) } };
	}

	private String key() { return kind.name().toLowerCase( java.util.Locale.ENGLISH ); }

	public static final String AC_WEAR = "WEAR", AC_OFF = "OFF";

	{
		stackable = false;
	}

	private boolean worn( Hero hero ){
		return hero != null && hero.belongings.headset == this;
	}

	@Override
	public boolean isEquipped( Hero hero ) {
		return worn( hero );
	}

	@Override
	public boolean keepsBagOpen( String action ) {
		return action.equals( AC_WEAR ) || action.equals( AC_OFF );
	}

	public static void change( Hero hero, TestHeadset to ){
		hero.belongings.headset = to;
		if (to != null){
			to.gridX = to.gridY = -1;
			to.gridRotated = false;
			Headset.wear( hero, to.kind );
		} else {
			Buff.detach( hero, Headset.class );
		}
		BuffIndicator.refreshHero();
		updateQuickslot();
		WndBag.refreshSoon();
		Sample.INSTANCE.play( Assets.Sounds.PICK_UP, 0.6f, to != null ? 1.05f : 1.12f ); //his own
	}

	@Override
	public void doDrop( Hero hero ) {
		if (worn( hero )){
			hero.belongings.headset = null;
			Buff.detach( hero, Headset.class );
			BuffIndicator.refreshHero();
		}
		super.doDrop( hero );
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( worn( hero ) ? AC_OFF : AC_WEAR );
		actions.remove( AC_THROW );
		return actions;
	}

	@Override
	public String defaultAction() { return null; }

	@Override
	public void execute( Hero hero, String action ) {
		if (action.equals( AC_WEAR ) || action.equals( AC_OFF )){
			TestHeadset old = hero.belongings.headset;
			if (action.equals( AC_WEAR )){
				if (old == this) return;
				int quick = Dungeon.quickslot.getSlot( this );
				detachAll( hero.belongings.backpack );
				hero.belongings.headset = null;
				if (old != null && !old.collect()) Dungeon.level.drop( old, hero.pos ).sprite.drop();
				if (quick != -1) Dungeon.quickslot.setSlot( quick, this );
				change( hero, this );
			} else if (old == this){
				if (!hero.belongings.backpack.canHold( this )){
					GLog.w( Messages.get( WndBag.class, "no_space" ) );
					return;
				}
				hero.belongings.headset = null;
				collect();
				change( hero, null );
			}
		} else {
			super.execute( hero, action );
		}
	}

	@Override
	public String desc() {
		return Messages.get( TestHeadset.class, key() + "_desc" );
	}

	@Override
	public String name() {
		return Messages.get( TestHeadset.class, key() );
	}

	private static final String TIER = "tier", KIND = "kind";

	@Override
	public void storeInBundle( com.watabou.utils.Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( KIND, kind );
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//(from before there were kinds: only its tier)
		set( bundle.contains( KIND ) ? bundle.getEnum( KIND, Kind.class ) : bundle.getInt( TIER ) >= Headset.GOOD ? Kind.SONAR : Kind.BEACON );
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
