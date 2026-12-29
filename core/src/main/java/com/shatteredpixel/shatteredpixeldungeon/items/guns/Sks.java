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
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

//Extract Pixel Dungeon: SKS, 7.62x39mm, two heavy rounds a turn. Ten rounds in its belly: from a clip at once (ClipSks), or loose, three a turn
public class Sks extends InnerGun {

	{
		image = ItemSpriteSheet.SKS;
	}

	@Override
	public int value() { return 40; }

	public static class Box extends Magazine {

		private static final float GAP = 0.3f;

		@Override public int capacity()      { return 10; }
		@Override public int roundsPerTurn() { return 3; }
		@Override public Class<? extends Ammo> ammo() { return Ammo762.class; }

		@Override
		public float stepDelay() {
			return GAP * roundsPerTurn();
		}

		@Override
		public void playRounds( int n, boolean in ) {
			Mag9.playRounds( n, in, GAP, 0.85f );
		}
	}

	@Override
	protected Magazine inner() { return new Box(); }

	@Override
	protected Class<? extends Magazine> clip() { return ClipSks.class; }

	@Override
	protected void playRack( int n ) {
		GunSounds.hand( "sks_bolt", n * Box.GAP );
	}

	@Override public String art()       { return "sks"; }
	@Override public String rig()       { return "39 A stock butt ar sks"; }
	@Override public String places()    { return "MSK"; }
	@Override public String opens()     { return "PGD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_SKS; }


	@Override public int baseSure()        { return 6; }
	@Override public Family family()   { return Family.SEMI_RIFLE; }
	@Override public int rpm()         { return 260; }
	@Override public float roundGap()  { return 0.3f; }
	@Override public int baseErgonomics()  { return 42; }
	@Override public int baseAccuracy()    { return 55; }
	@Override public int baseNoise()       { return 11; }
	//0.41 seconds between the two as they are aimed
	@Override public float holdTime()  { return 0.438f; }
	@Override public float baseVertical()   { return 0.45f; }
	@Override public float baseHorizontal() { return 0.12f; }

	@Override public int heldRow()     { return 4; }
	@Override public int[] heldPicture(){ return new int[]{ 0, 32, 13, 4, 3, 2, 1 }; }
	@Override public boolean longGun() { return true; }

	@Override
	public void playRound( int i, int n ) { GunSounds.fire( this, "sks", i, n ); }

	//(steel cases, as TestGun.playCase has them)
	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "sks_rounds_down", cell, volume ); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "sks", near, off ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.85f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1.03f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "sks_bolt_back", 0 ); }

	//from a clip: the bolt back, the clip in, the rounds down, the clip off, the bolt home
	@Override
	public void playReload( boolean swapped, boolean racked ) {
		GunSounds.hand( "sks_bolt_back", 0 );
		GunSounds.hand( "sks_clip_in", 0.5f );
		GunSounds.hand( "sks_rounds_down", 0.9f );
		GunSounds.hand( "sks_clip_out", 1.7f );
		GunSounds.hand( "sks_bolt", 2.1f );
	}

}
