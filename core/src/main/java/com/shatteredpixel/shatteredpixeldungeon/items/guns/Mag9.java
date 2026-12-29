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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

//Extract Pixel Dungeon: a magazine of 9x19 rounds: four a turn, each heard (Mag365 was the first)
public abstract class Mag9 extends Magazine {

	@Override
	public int roundsPerTurn() {
		return 4;
	}

	private static final float ROUND_GAP = 0.12f;

	@Override
	public float stepDelay() {
		return ROUND_GAP * roundsPerTurn();
	}

	@Override
	public void playRounds( int n, boolean in ) {
		playRounds( n, in, ROUND_GAP, 1f );
	}

	static void playRounds( int n, boolean in, float gap, float pitch ) {
		for (int i = 0; i < n; i++){
			String sound = Random.oneOf( Assets.Sounds.ROUND_IN_1, Assets.Sounds.ROUND_IN_2, Assets.Sounds.ROUND_IN_3 );
			Sample.INSTANCE.playDelayed( sound, i * gap, in ? 1f : 0.7f, pitch * Random.Float( 0.95f, 1.05f ) * (in ? 1f : 1.1f) );
		}
	}

	@Override
	public Class<? extends Ammo> ammo() {
		return Ammo9.class;
	}
}
