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

public class Glock17 extends MagGun {

	{
		image = ItemSpriteSheet.GLOCK17;
	}

	@Override
	public int value() { return 27; }

	@Override public String art()       { return "glock17"; }
	@Override public String rig()       { return "9 P glock"; }
	@Override public String places()    { return "MSDKP"; }


	@Override public int baseSure()        { return 3; }
	@Override public Family family()   { return Family.PISTOL; }
	@Override public int rpm()         { return 400; }
	//fired by the finger, one after another
	@Override public float roundGap()  { return 0.2f; }
	@Override public int baseErgonomics()  { return 88; }
	@Override public int baseAccuracy()    { return 45; }
	@Override public int baseNoise()       { return 7; }
	//0.48 seconds between the rounds as they are aimed (roundTime)
	@Override public float holdTime()  { return 0.368f; }
	@Override public float baseVertical()   { return 0.3f; }
	@Override public float baseHorizontal() { return 0.12f; }

	@Override public int heldRow()     { return 1; }
	@Override public int[] heldPicture(){ return new int[]{ 0, 8, 5, 3, 0, 1, 0 }; }

	@Override
	public Class<? extends Magazine> magazine() { return MagGlock.class; }

	@Override
	public void playRound( int i, int n ) { GunSounds.fire( this, "glock17", i, n ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "glock17_mag_in", cell, volume ); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "glock17", near, off ); }

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK ); }

	@Override
	public void playDraw() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_DRAW ); }

	@Override
	public void playWear() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_HOLSTER, 0.8f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "glock17_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		float t = swapped ? 0.55f : 0f;
		if (swapped) playMagOut();
		GunSounds.hand( "glock17_mag_in", t );
		if (racked) GunSounds.hand( "glock17_slide", t + 0.45f );
	}


}
