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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Blackout extends Buff implements Hero.Doom {


	public static final int SURGERY_TURNS = 4;
	public static final int AFTER_SURGERY = 7;
	public static final float HEAD_SHARE = 2 / 3f;
	public static final int STEP = 8, FLOOR = 24;
	public static final float STEP_TIME = 2f, RELOAD_TIME = 1.5f, SPREAD = 1.3f;

	public int done = 0;

	public static int ROUNDS = 2;
	public static int knocked = 0; //(all of them so far, for the checks)
	private int struck = 0;

	public static final int EVERY = 15;
	private int turns = 0;

	public int untilLoss(){ return EVERY - turns % EVERY; }

	{
		type = buffType.NEGATIVE;
		announced = false;
	}

	public static boolean applies( Char ch ){
		return ch instanceof Hero || ch instanceof GunnerDummy;
	}

	public static boolean down( Char ch ){
		return ch != null && ch.buff( Blackout.class ) != null;
	}

	//Char.damage: the body just came to 0. Blacked out instead of dead, if the head still holds
	public static boolean knockOut( Char ch ){
		if (!applies( ch ) || down( ch ) || HeadWound.left( ch ) <= 0) return false;
		ch.HP = 0;
		Buff.affect( ch, Blackout.class );
		knocked++;
		//nothing more to bleed
		Bleed.stop( ch );
		boolean hero = ch == Dungeon.hero;
		if (ch.sprite != null && (hero || Dungeon.level.heroFOV[ch.pos])){
			ch.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( Blackout.class, "status" ) );
		}
		if (hero){
			((Hero) ch).interrupt();
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.warn( Assets.Sounds.HEALTH_CRITICAL, 1 );
			GLog.n( Messages.get( Blackout.class, "down" ) );
			BuffIndicator.refreshHero();
		}
		return true;
	}

	//Char.damage, the body already blacked out: HEAD_SHARE of the round (rounded up) goes on into the head, without
	// stunning it, and surgery begun is lost
	public static void toHead( Char ch, int dmg, Object src ){
		Blackout b = ch.buff( Blackout.class );
		if (b != null) b.done = 0;
		if (dmg <= 0) return;
		boolean stopped = src instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun || src instanceof GunnerDummy;
		stopped &= com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.fate == com.shatteredpixel.shatteredpixeldungeon.items.gear.Protection.Fate.STOPPED;
		if (b != null && !stopped && ++b.struck >= ROUNDS) dmg = 1000;
		HeadWound.hit( ch, (int)Math.ceil( dmg * HEAD_SHARE - 0.001f ), src, false );
	}

	//surgery over: the body back at AFTER_SURGERY, its most STEP less (not under FLOOR) until the raid ends
	public static void operated( Char ch ){
		Blackout b = ch.buff( Blackout.class );
		if (b == null) return;
		b.detach();
		ch.HT = Math.max( FLOOR, ch.HT - STEP );
		ch.HP = Math.min( ch.HT, AFTER_SURGERY );
		if (ch.sprite != null) ch.sprite.showStatus( CharSprite.POSITIVE, Messages.get( Blackout.class, "operated_status" ) );
		if (ch == Dungeon.hero){
			GLog.p( Messages.get( Blackout.class, "operated", ch.HP, ch.HT ) );
			BuffIndicator.refreshHero();
		}
	}

	@Override
	public boolean act() {
		//no healing but surgery
		if (target.HP > 0) target.HP = 0;
		if (!Hunger.atCamp() && ++turns % EVERY == 0) HeadWound.hit( target, 1, this, false );
		spend( TICK );
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.PARALYSIS;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 1f, 0.15f, 0.15f );
	}

	@Override
	public String iconTextDisplay() {
		return done > 0 ? done + "/" + SURGERY_TURNS : "";
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", SURGERY_TURNS, AFTER_SURGERY, STEP, FLOOR, EVERY, untilLoss(), ROUNDS - struck )
				+ (done > 0 ? "\n\n" + Messages.get( this, "progress", done, SURGERY_TURNS ) : "");
	}

	@Override
	public void onDeath() {
		Dungeon.fail( this );
		GLog.n( Messages.get( this, "ondeath" ) );
	}

	private static final String DONE = "done", TURNS = "turns", STRUCK = "struck";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DONE, done );
		bundle.put( TURNS, turns );
		bundle.put( STRUCK, struck );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		done = bundle.getInt( DONE );
		turns = bundle.getInt( TURNS );
		struck = bundle.getInt( STRUCK );
	}
}
