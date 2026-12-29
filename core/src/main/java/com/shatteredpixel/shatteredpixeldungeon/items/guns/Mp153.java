package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Mp153 extends InnerGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+8;
	}

	@Override public String art()       { return "mp153"; }
	@Override public String rig()       { return "12 G butt mp153"; }
	@Override public String places()    { return "MKD"; }

	@Override public int value()        { return 44; }
	@Override public Family family()    { return Family.SHOTGUN; }
	@Override public int baseSure()     { return 3; }
	@Override public int rpm()          { return 300; }
	@Override public int maxRounds()    { return 2; }
	@Override public float roundGap()   { return 0.34f; }
	@Override public float spreadGrow() { return round().pellets() > 1 ? 0.11f : super.spreadGrow(); }
	@Override public int baseErgonomics() { return 48; }
	@Override public int baseAccuracy() { return 25; }
	@Override public int baseNoise()    { return 11; }
	//0.42 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.42f ); }
	@Override public float baseVertical()   { return 0.9f; }
	@Override public float baseHorizontal() { return 0.25f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 14; }
	@Override public int[] heldPicture(){ return new int[]{ 0,112,14,3,4,1,0 }; }
	@Override public boolean longGun()  { return true; }

	public static class Inner extends Magazine {

		private static final float GAP = 0.72f;

		@Override public int capacity()      { return 5; }
		@Override public int roundsPerTurn() { return 3; }
		@Override public Class<? extends Ammo> ammo() { return Ammo12.class; }
		@Override public float stepDelay()   { return GAP * roundsPerTurn() + 0.35f; }

		@Override
		public void playRounds( int n, boolean in ) {
			for (int i = 0; i < n; i++) GunSounds.hand( "m870_shell_" + (1 + i % 3), i * GAP );
		}
	}

	@Override
	protected Magazine inner() { return new Inner(); }

	@Override
	protected void playRack( int n ) { GunSounds.hand( "mp153_bolt", n * Inner.GAP ); }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "mp153", i, n );
	}

	@Override
	public void playCase() { GunSounds.hullOut(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "mp153", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "m870_shell_1", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.8f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "mp153_bolt", 0 ); }
}
