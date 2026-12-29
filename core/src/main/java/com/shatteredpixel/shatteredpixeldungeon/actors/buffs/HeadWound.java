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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class HeadWound extends Buff {

	public static final int MAX = 11;

	private int hp = MAX;

	{
		type = buffType.NEGATIVE;
		announced = false;
	}

	public static int left( Char ch ){
		HeadWound w = ch == null ? null : ch.buff( HeadWound.class );
		return w == null ? MAX : w.hp;
	}

	//a round of `dmg` in ch's head, from src
	public static void hit( Char ch, int dmg, Object src ){
		hit( ch, dmg, src, true );
	}

	//medicine (Mending)
	public static void heal( Char ch, int n ){
		HeadWound w = ch.buff( HeadWound.class );
		if (w == null) return;
		w.hp = Math.min( MAX, w.hp + n );
		if (w.hp >= MAX) w.detach();
		if (ch == Dungeon.hero) BuffIndicator.refreshHero();
	}

	//stuns: whether it stuns the head (Concussion); not when it is damage from a blacked-out body (Blackout.toHead)
	public static void hit( Char ch, int dmg, Object src, boolean stuns ){
		if (ch == null || !ch.isAlive()) return;
		if (stuns && ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy) ch).struck( src );
		HeadWound w = Buff.affect( ch, HeadWound.class );
		w.hp = Math.max( 0, w.hp - dmg );
		boolean hero = ch == Dungeon.hero, hunger = src instanceof Hunger || src instanceof Blackout;
		if (hero){
			//(hunger does not stop what he is doing)
			if (!hunger) ((Hero) ch).interrupt();
			BuffIndicator.refreshHero();
		}
		if (w.hp <= 0){
			//the head is gone: dead, whatever the body has left
			Buff.detach( ch, Blackout.class );
			ch.HP = 0;
			ch.die( src );
			return;
		}
		//stunned for a few turns (Concussion)
		if (stuns) Concussion.hit( ch );
		if (stuns) com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.hit( ch );
		if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant && src instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun) ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant) ch).shotBy();
		//an enemy's is a bar over its head (CharHealthIndicator)
		if (hero && ch.sprite != null){
			ch.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( HeadWound.class, "status", w.hp, MAX ) );
		}
		if (hero && !hunger) GLog.n( Messages.get( HeadWound.class, "hit", w.hp, MAX ) );
	}

	@Override
	public int icon() {
		return BuffIndicator.HEART;
	}

	@Override
	public void tintIcon( Image icon ) {
		icon.hardlight( 1f, 0.2f, 0.2f );
	}

	@Override
	public float iconFadePercent() {
		return Math.max( 0, (MAX - hp) / (float)MAX );
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString( hp );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", hp, MAX );
	}

	private static final String HP = "hp";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HP, hp );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		hp = bundle.getInt( HP );
	}
}
