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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Headset extends Buff {

	public static final int NONE = 0, NORMAL = 1, GOOD = 2;

	public int tier = NORMAL;
	private com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind kind = com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.BEACON;

	private boolean there(){
		return !(target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) || ((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) target).belongings.headset != null
				|| com.shatteredpixel.shatteredpixeldungeon.Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.TrialLevel;
	}

	private static Headset on( Char ch ){
		Headset h = ch == null ? null : ch.buff( Headset.class );
		return h != null && h.there() ? h : null;
	}

	//the one ch wears; null: none
	public static com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind of( Char ch ){
		Headset h = on( ch );
		return h == null ? null : h.kind;
	}

	public static void wear( Char ch, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind kind ){
		Headset h = Buff.affect( ch, Headset.class );
		h.kind = kind;
		h.tier = kind.tier;
	}

	//how a sound of the world comes to the hero through it: gunfire is cut, steps and hands are brought up, each by its kind (TestGun.playFrom)
	private static final String[] QUIET = { "step", "mag_", "_mag", "mp133_shell", "pump", "bolt", "slide", "slap", "clip", "rounds_down", "hull", "unlock", "climb", "pick_up", "bandage", "surgery", "door", "click", "voice_" };
	private static final String[] SHOTS = { "_shot", "_room", "_hall", "_alley", "_open", "rifle_", "blast" };

	public static float loud( String sound ){
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind k = of( com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero );
		if (k == null) return 1f;
		String name = sound.substring( sound.lastIndexOf( '/' ) + 1 );
		for (String s : QUIET) if (name.contains( s )) return k.quiet;
		for (String s : SHOTS) if (name.contains( s )) return k.shots;
		return 1f;
	}

	{
		type = buffType.POSITIVE;
	}

	//the tier ch wears (NONE without one)
	public static int tier( Char ch ){
		Headset h = on( ch );
		return h == null ? NONE : h.tier;
	}

	public static void wear( Char ch, int tier ){
		if (tier <= NONE){
			Buff.detach( ch, Headset.class );
			return;
		}
		//(only how good a one is known: TrialLevel)
		wear( ch, tier >= GOOD ? com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.SONAR : com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.LITTLEBIRD );
	}

	@Override
	public boolean act() {
		if (!there()) detach();
		else spend( TICK * 100 );
		return true;
	}

	@Override
	public int icon() {
		return there() ? BuffIndicator.MIND_VISION : BuffIndicator.NONE;
	}

	@Override
	public void tintIcon( Image icon ) {
		if (tier >= GOOD) icon.hardlight( 0.4f, 0.8f, 1f );
		else icon.hardlight( 0.6f, 1f, 0.6f );
	}

	@Override
	public String name() {
		return Messages.get( com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.class, kind.name().toLowerCase( java.util.Locale.ENGLISH ) );
	}

	@Override
	public String desc() {
		return Messages.get( this, "desc", name(), SoundCloud.reach( SoundCloud.STEP, target ) );
	}

	private static final String TIER = "tier", KIND = "kind";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TIER, tier );
		bundle.put( KIND, kind );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		tier = bundle.contains( TIER ) ? bundle.getInt( TIER ) : NORMAL;
		kind = bundle.contains( KIND ) ? bundle.getEnum( KIND, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.class ) : tier >= GOOD ? com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.SONAR : com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind.BEACON;
	}
}
