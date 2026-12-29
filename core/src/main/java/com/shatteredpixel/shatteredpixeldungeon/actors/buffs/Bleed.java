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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Bleed extends Buff {

	public static final int EVERY = 5, TURNS = 75;
	//how often a wound of each kind bleeds
	public static final float ROUND = 0.3f, BLAST = 0.5f, MUTANT = 0.2f;

	private int left = TURNS;

	{
		type = buffType.NEGATIVE;
		announced = false;
	}

	//ch is wounded in the body: does it bleed
	public static void wound( Char ch, float chance ){
		if (Random.Float() < chance) start( ch );
	}

	public static void start( Char ch ){
		if (ch == null || !ch.isAlive() || !Blackout.applies( ch ) || Blackout.down( ch )) return;
		if (ch instanceof Hero && Hunger.atCamp()) return;
		boolean had = ch.buff( Bleed.class ) != null;
		Bleed b = Buff.affect( ch, Bleed.class );
		b.left = TURNS;
		if (had) return;
		b.spend( TICK );
		if (ch.sprite != null && (ch == Dungeon.hero || Dungeon.level.heroFOV[ch.pos])) ch.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( Bleed.class, "status" ) );
		if (ch == Dungeon.hero) GLog.w( Messages.get( Bleed.class, "begins" ) );
	}

	//true if there was any
	public static boolean stop( Char ch ){
		Bleed b = ch.buff( Bleed.class );
		if (b == null) return false;
		b.detach();
		return true;
	}

	@Override
	public boolean act() {
		left--;
		//(straight off the body, not as a blow: it does not stop what he is doing)
		if (left % EVERY == 0){
			target.HP = Math.max( 0, target.HP - 1 );
			if (target.sprite != null && (target == Dungeon.hero || Dungeon.level.heroFOV[target.pos])) target.sprite.showStatus( CharSprite.NEGATIVE, "1" );
			if (target.HP == 0){
				detach();
				Blackout.knockOut( target );
				return true;
			}
		}
		if (left > 0 && left < TURNS - 5 && Random.Int( Pain.GROAN ) == 0 && target.buff( Pain.class ) == null && !Dulled.on( target )) com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.ache( target );
		if (left <= 0) detach();
		else spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.BLEEDING;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 1f, 0.3f, 0.3f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (TURNS - left) / (float) TURNS );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( left );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", EVERY, left );
	}

	private static final String LEFT = "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		left = bundle.getInt( LEFT );
	}
}
