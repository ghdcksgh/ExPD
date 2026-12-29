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
import com.watabou.utils.Random;

//Extract Pixel Dungeon: the hero's own pistol, SIG P365, 9x19mm, 10-round magazines (Mag365). It waits in the drawer of
// the nightstand at home (HomeLevel). 2x1 cells in the bag. Very small and light: it does little at a distance and
// its short barrel jumps, but it comes up on a target fast (Family.PISTOL).
// Pictures: art/tools/Guns.java (bag: guns_inventory.png at 48,0; floor: ItemSpriteSheet.P365).
public class P365 extends MagGun {

	{
		image = ItemSpriteSheet.P365;
	}

	@Override
	public int value() { return 22; }

	@Override public String art()       { return "p365"; }
	@Override public String rig()       { return "9 P"; }
	@Override public String places()    { return "MS"; }


	@Override public int baseSure()        { return 3; }
	@Override public Family family()   { return Family.PISTOL; }
	@Override public int rpm()         { return 130; }
	@Override public int baseErgonomics()  { return 90; }
	@Override public int baseAccuracy()    { return 40; }
	@Override public int baseNoise()       { return 7; }
	@Override public float holdTime()  { return 0.4f; }
	@Override public float baseVertical()   { return 0.35f; }
	@Override public float baseHorizontal() { return 0.12f; }

	@Override
	public int heldRow()    { return 0; }
	@Override
	public int heldLength() { return 4; }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "pistol_mag_in", cell, volume ); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) {
		GunSounds.theirs( this, "p365", near ? 0.7f : 0.4f, off );
	}

	@Override
	public void playShot() {
		GunSounds.fire( this, "p365", 0, 1, 0.85f );
	}

	//9 mm brass
	@Override
	public void playCase() {
		dropCase( new String[]{ Assets.Sounds.CASE_BRASS_OUT_1 }, new String[]{ Assets.Sounds.CASE_BRASS_1, Assets.Sounds.CASE_BRASS_2, Assets.Sounds.CASE_BRASS_3 } );
	}

	@Override
	public void playClick() {
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK );
	}

	@Override
	public void playDraw() {
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_DRAW );
	}

	@Override
	public void playWear() {
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_HOLSTER, 0.8f );
	}

	@Override
	public void playRaise() {
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_RAISE, 0.3f, Random.Float( 0.95f, 1.05f ) );
	}

	@Override
	public void playMagOut() {
		Sample.INSTANCE.play( Assets.Sounds.PISTOL_MAG_OUT, 0.45f );
	}

	//one after another, as the hands do it: out, in, the slide
	@Override
	public void playReload( boolean swapped, boolean racked ) {
		float t = 0;
		if (swapped){
			playMagOut();
			t += 0.35f;
		}
		Sample.INSTANCE.playDelayed( Assets.Sounds.PISTOL_MAG_IN, t, 0.45f );
		if (racked) Sample.INSTANCE.playDelayed( Assets.Sounds.PISTOL_SLIDE, t + 0.35f, 0.42f );
	}

	@Override
	public Class<? extends Magazine> magazine() {
		return Mag365.class;
	}


}
