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

//Extract Pixel Dungeon: MP5, 9x19mm, six rounds a turn at 800 a minute and hardly any climb
public class Mp5 extends MagGun {

	{
		image = ItemSpriteSheet.MP5;
	}

	@Override
	public int value() { return 75; }

	@Override public String art()       { return "mp5"; }
	@Override public String rig()       { return "9 S stock butt mp5"; }
	@Override public String places()    { return "MSKH"; }
	@Override public String opens()     { return "GD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_MP5; }


	@Override public int baseSure()        { return 4; }
	@Override public Family family()   { return Family.SMG; }
	@Override public int rpm()         { return 800; }
	@Override public int baseErgonomics()  { return 70; }
	@Override public int baseAccuracy()    { return 55; }
	@Override public int baseNoise()       { return 8; }
	@Override public float holdTime()  { return 0.276f; }
	@Override public float baseVertical()   { return 0.1f; }
	@Override public float baseHorizontal() { return 0.2f; }
	@Override public int watchRounds() { return 3; }

	@Override public int heldRow()     { return 2; }
	@Override public int[] heldPicture(){ return new int[]{ 0, 16, 9, 5, 2, 2, 1 }; }
	@Override public boolean longGun() { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagMp5.class; }

	@Override
	public void playRound( int i, int n ) { GunSounds.fire( this, "mp5", i, n ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "mp5_mag_in", cell, volume ); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "mp5", near, off ); }

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.9f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1.06f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.94f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "mp5_mag_out", 0 ); }

	//with nothing in the chamber the handle is locked back first and slapped down at the end
	@Override
	public void playReload( boolean swapped, boolean racked ) {
		float t = 0;
		if (racked){
			GunSounds.hand( "mp5_bolt_back", 0 );
			t = 0.5f;
		}
		if (swapped){
			GunSounds.hand( "mp5_mag_out", t );
			t += 0.6f;
		}
		GunSounds.hand( "mp5_mag_in", t );
		if (racked) GunSounds.hand( "mp5_slap", t + 0.6f );
	}


}
