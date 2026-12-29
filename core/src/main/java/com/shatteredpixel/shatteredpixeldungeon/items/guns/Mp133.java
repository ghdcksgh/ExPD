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

public class Mp133 extends InnerGun {

	{
		image = ItemSpriteSheet.MP133;
	}

	@Override
	public int value() { return 29; }

	//the tube under its barrel
	public static class Tube extends Magazine {

		//a shell every so many seconds (GunHand's mp133_load3); the pump on top of the first three into an empty gun
		private static final float GAP = 0.72f, PUMP = 0.75f;

		@Override public int capacity()      { return 6; }
		@Override public int roundsPerTurn() { return 3; }
		@Override public Class<? extends Ammo> ammo() { return Ammo12.class; }

		private boolean pumps = false;

		@Override
		public float stepDelay() {
			return GAP * roundsPerTurn() + (pumps ? PUMP : 0f);
		}

		@Override
		public void playRounds( int n, boolean in ) {
			for (int i = 0; i < n; i++) GunSounds.hand( "mp133_shell_" + (1 + (rounds + i) % 3), i * GAP );
		}
	}

	@Override
	protected Magazine inner() { return new Tube(); }

	@Override
	public void push( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, Ammo ammo ) {
		((Tube) mag).pumps = !chambered;
		super.push( hero, ammo );
	}

	@Override
	protected void playRack( int n ) {
		((Tube) mag).pumps = false;
		GunSounds.hand( "mp133_pump", n * Tube.GAP );
	}

	@Override public String art()       { return "mp133"; }
	@Override public String rig()       { return "12 G stock butt mp133"; }
	@Override public String places()    { return "MKD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_MP133; }


	@Override public int baseSure()        { return 2; }
	//its shot flies apart faster than single rounds stray: nearly all of it at 4 cells, half at 6, a pellet or two at 10
	@Override public float spreadGrow()    { return 0.12f; }
	@Override public Family family()   { return Family.SHOTGUN; }
	@Override public int rpm()         { return 130; }
	@Override public int baseErgonomics()  { return 52; }
	@Override public int baseAccuracy()    { return 20; }
	@Override public int baseNoise()       { return 11; }
	@Override public float holdTime()  { return 0.4f; }
	@Override public float baseVertical()   { return 0.8f; }
	@Override public float baseHorizontal() { return 0.2f; }

	@Override public int heldRow()     { return 3; }
	@Override public int[] heldPicture(){ return new int[]{ 0, 24, 14, 3, 3, 1, 0 }; }
	@Override public boolean longGun() { return true; }

	//the pump after the shot: the hull flies out as it comes back, and lands a fall later
	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "mp133", i, n );
		GunSounds.hand( "mp133_pump", GunSounds.PUMP_AT );
		GunSounds.hull();
	}

	@Override
	public void playCase() {}

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "mp133_shell_1", cell, volume ); }

	@Override
	public float enemyActionAfter() { return GunSounds.PUMP_AT; }

	@Override
	public void playEnemyAction( int cell ) { GunSounds.at( "mp133_pump", cell, 0.7f ); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "mp133", near, off ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.8f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.9f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "mp133_pump", 0 ); }

}
