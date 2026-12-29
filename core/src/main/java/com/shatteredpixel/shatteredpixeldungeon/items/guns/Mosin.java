package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Mosin extends InnerGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+14;
	}

	@Override public String art()       { return "mosin"; }
	@Override public String rig()       { return "54 N ar mosin"; }
	@Override public String places()    { return "MSK"; }
	@Override public String opens()     { return "P"; }

	@Override public int value()        { return 42; }
	@Override public Family family()    { return Family.SNIPER; }
	@Override protected float power()  { return 1.35f; }
	@Override public int baseSure()     { return 8; }
	@Override public int rpm()          { return 50; }
	@Override public int maxRounds()    { return 1; }
	@Override public int baseErgonomics() { return 30; }
	@Override public int baseAccuracy() { return 84; }
	@Override public int baseNoise()    { return 13; }
	//0.5 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.5f ); }
	@Override public float baseVertical()   { return 1f; }
	@Override public float baseHorizontal() { return 0.12f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 20; }
	@Override public int[] heldPicture(){ return new int[]{ 0,160,16,4,5,2,1 }; }
	@Override public boolean longGun()  { return true; }

	public static class Inner extends Magazine {

		private static final float GAP = 0.45f;

		@Override public int capacity()      { return 5; }
		@Override public int roundsPerTurn() { return 2; }
		@Override public Class<? extends Ammo> ammo() { return Ammo762x54.class; }
		@Override public float stepDelay()   { return GAP * roundsPerTurn() + 0.35f; }

		@Override
		public void playRounds( int n, boolean in ) {
			Mag9.playRounds( n, in, GAP, 0.85f );
		}
	}

	@Override
	protected Magazine inner() { return new Inner(); }

	@Override
	protected Class<? extends Magazine> clip() { return ClipMosin.class; }

	@Override
	protected void playRack( int n ) { GunSounds.hand( "mosin_bolt", n * Inner.GAP ); }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "mosin", i, n );
		GunSounds.hand( "mosin_bolt", 0.5f );
		GunSounds.brassLater( 0.5f + 0.2f );
	}

	@Override
	public void playCase() {}

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "mosin", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "mosin_clip_in", cell, volume ); }

	@Override
	public float enemyActionAfter() { return 0.5f; }

	@Override
	public void playEnemyAction( int cell ) { GunSounds.at( "mosin_bolt", cell, 0.7f ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.87f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "mosin_bolt", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		GunSounds.hand( "mosin_clip_in", 0.1f );
		GunSounds.hand( "mosin_bolt", 1.1f );
	}
}
