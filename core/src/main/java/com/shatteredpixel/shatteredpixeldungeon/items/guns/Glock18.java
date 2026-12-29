package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Glock18 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+2;
	}

	@Override public String art()       { return "glock18"; }
	@Override public String rig()       { return "9 P glock"; }
	@Override public String places()    { return "SDKP"; }

	@Override public int value()        { return 130; }
	@Override public Family family()    { return Family.PISTOL; }
	@Override public int baseSure()     { return 3; }
	@Override public int rpm()          { return 1100; }
	@Override public int maxRounds()    { return 9; }
	@Override public int baseErgonomics() { return 84; }
	@Override public int baseAccuracy() { return 35; }
	@Override public int baseNoise()    { return 7; }
	//0.34 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.34f ); }
	@Override public float baseVertical()   { return 0.25f; }
	@Override public float baseHorizontal() { return 0.45f; }
	@Override public int watchRounds()  { return 3; }

	@Override public int heldRow()      { return 8; }
	@Override public int[] heldPicture(){ return new int[]{ 0,64,6,3,0,1,0 }; }

	@Override
	public Class<? extends Magazine> magazine() { return MagGlock.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "glock18", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "glock18", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "glock17_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 1f ); }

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
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "glock17_mag_in", t );
		if (racked) GunSounds.hand( "glock17_slide", t + 0.6f );
	}
}
