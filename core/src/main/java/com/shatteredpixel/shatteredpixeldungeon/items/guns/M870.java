package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class M870 extends InnerGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+7;
	}

	@Override public String art()       { return "m870"; }
	@Override public String rig()       { return "12 G stock butt m870"; }
	@Override public String places()    { return "MSKH"; }
	@Override public String opens()     { return "GD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_M870; }

	@Override public int value()        { return 36; }
	@Override public Family family()    { return Family.SHOTGUN; }
	@Override public int baseSure()     { return 3; }
	@Override public int rpm()          { return 130; }
	@Override public int maxRounds()    { return 1; }
	@Override public float spreadGrow() { return round().pellets() > 1 ? 0.105f : super.spreadGrow(); }
	@Override public int baseErgonomics() { return 56; }
	@Override public int baseAccuracy() { return 25; }
	@Override public int baseNoise()    { return 11; }
	//0.4 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.4f ); }
	@Override public float baseVertical()   { return 0.8f; }
	@Override public float baseHorizontal() { return 0.2f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 13; }
	@Override public int[] heldPicture(){ return new int[]{ 0,104,13,3,3,1,0 }; }
	@Override public boolean longGun()  { return true; }

	public static class Inner extends Magazine {

		private static final float GAP = 0.72f;

		@Override public int capacity()      { return 6; }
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
	protected void playRack( int n ) { GunSounds.hand( "m870_pump", n * Inner.GAP ); }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "m870", i, n );
		GunSounds.hand( "m870_pump", GunSounds.PUMP_AT );
		GunSounds.hull();
	}

	@Override
	public void playCase() {}

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "m870", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "m870_shell_1", cell, volume ); }

	@Override
	public float enemyActionAfter() { return GunSounds.PUMP_AT; }

	@Override
	public void playEnemyAction( int cell ) { GunSounds.at( "m870_pump", cell, 0.7f ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.8f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "m870_pump", 0 ); }
}
