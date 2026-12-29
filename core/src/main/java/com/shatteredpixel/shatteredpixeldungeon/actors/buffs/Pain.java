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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Extract Pixel Dungeon: TEMPORARY pain, as in Tarkov: being shot or caught in a blast hurts for DURATION turns
// (each new wound starts it over). The aiming circle is SPREAD times as wide. Left TREMOR_AFTER turns without a
// painkiller it becomes tremor: the circle TREMOR_SPREAD times as wide and the sight shaking by itself (TREMOR cells;
// the finger has to fight it). A painkiller (Numb) takes it away and keeps new wounds from hurting while it lasts.
public class Pain extends Buff {

	public static final int DURATION = 100, TREMOR_AFTER = 20;
	public static final int GROAN = 14;
	public static final float SPREAD = 1.3f, TREMOR_SPREAD = 1.7f, TREMOR = 0.4f;

	public static final int CUT = 20, CUT_TREMOR = 35;
	private boolean spared = false;

	//how many of `most` rounds ch gets off in one go
	public static int burst( Char ch, int most ){
		Pain pain = ch == null ? null : ch.buff( Pain.class );
		if (pain == null || most < 2 || Dulled.on( ch ) || ch.buff( Numb.class ) != null) return most;
		if (pain.spared){
			pain.spared = false;
			return most;
		}
		return Random.Int( 100 ) < (pain.tremor() ? CUT_TREMOR : CUT) ? Random.IntRange( 1, most - 1 ) : most;
	}

	//it was cut short: seen and heard
	public static void stopped( Char ch ){
		Pain pain = ch.buff( Pain.class );
		if (pain != null) pain.spared = true;
		if (!ch.isAlive() || ch.sprite == null) return;
		if (ch == Dungeon.hero || Dungeon.level.heroFOV[ch.pos]) ch.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( Pain.class, "cut" ) );
		if (!shaking( ch )) com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.ache( ch );
	}

	private int left = DURATION;
	private int age = 0;

	{
		type = buffType.NEGATIVE;
		announced = false;
	}

	//wounded: it hurts (unless a painkiller is working), from the start again
	public static void hit( Char ch ){
		if (ch == null || !ch.isAlive() || ch.buff( Numb.class ) != null) return;
		boolean had = ch.buff( Pain.class ) != null;
		Pain pain = Buff.affect( ch, Pain.class );
		pain.left = DURATION;
		if (!had && ch.sprite != null){
			ch.sprite.showStatus( CharSprite.WARNING, Messages.get( Pain.class, "status" ) );
		}
	}

	public boolean tremor(){
		return age >= TREMOR_AFTER;
	}

	//how much wider the aiming circle is for ch
	public static float spread( Char ch ){
		//Extract Pixel Dungeon: a stunned head (Concussion) and a blacked-out body (Blackout) widen it too; a painkiller does not
		// take those away
		float k = (Concussion.on( ch ) ? Concussion.SPREAD : 1f) * (Blackout.down( ch ) ? Blackout.SPREAD : 1f) * Rush.spread( ch );
		Pain pain = ch == null ? null : ch.buff( Pain.class );
		if (pain == null) return k;
		//(aspirin takes the pain, not the tremor)
		boolean dulled = Dulled.on( ch );
		return k * (pain.tremor() ? (dulled ? SPREAD : TREMOR_SPREAD) : (dulled ? 1f : SPREAD));
	}

	public static boolean shaking( Char ch ){
		Pain pain = ch == null ? null : ch.buff( Pain.class );
		return pain != null && pain.tremor();
	}

	@Override
	public boolean act() {
		age++;
		if (age == TREMOR_AFTER){
			//an enemy's hands shaking show over it (when seen); only the hero's own are told in the log
			boolean hero = target == Dungeon.hero;
			if (target.sprite != null && (hero || Dungeon.level.heroFOV[target.pos])){
				target.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "tremor_status" ) );
			}
			if (hero){
				GLog.w( Messages.get( this, "tremor_begins" ) );
				BuffIndicator.refreshHero();
			}
		}
		//(aspirin holds it back; the stronger ones take the pain itself away)
		if (Random.Int( GROAN ) == 0 && age > 5 && !tremor() && !Dulled.on( target )) com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.ache( target );
		if (--left <= 0){
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.VERTIGO;
	}

	@Override
	public void tintIcon( Image icon ) {
		if (tremor()) icon.hardlight( 1f, 0.15f, 0.15f );
		else icon.hardlight( 1f, 0.55f, 0.4f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (DURATION - left) / (float)DURATION );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left );
	}

	@Override
	public String name() {
		return tremor() ? Messages.get( this, "tremor_name" ) : Messages.get( this, "name" );
	}

	@Override
	public String desc() {
		if (Dulled.on( target )) return tremor() ? Messages.get( this, "tremor_dulled", left ) : Messages.get( this, "dulled", left, TREMOR_AFTER - age );
		return tremor() ? Messages.get( this, "tremor_desc", left )
				: Messages.get( this, "desc", left, TREMOR_AFTER - age );
	}

	private static final String LEFT = "left", AGE = "age";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
		bundle.put( AGE, age );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
		age = bundle.getInt( AGE );
	}
}
