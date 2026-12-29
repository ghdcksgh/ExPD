package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class M1911 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+1;
	}

	@Override public String art()       { return "m1911"; }
	@Override public String rig()       { return "45 P"; }
	@Override public String places()    { return "MSP"; }

	@Override public int value()        { return 34; }
	@Override public Family family()    { return Family.PISTOL; }
	@Override public int baseSure()     { return 3; }
	@Override public int rpm()          { return 360; }
	@Override public int maxRounds()    { return 2; }
	@Override public float roundGap()   { return 0.2f; }
	@Override public int baseErgonomics() { return 80; }
	@Override public int baseAccuracy() { return 45; }
	@Override public int baseNoise()    { return 8; }
	//0.47 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.47f ); }
	@Override public float baseVertical()   { return 0.45f; }
	@Override public float baseHorizontal() { return 0.12f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 7; }
	@Override public int[] heldPicture(){ return new int[]{ 0,56,5,3,0,1,0 }; }

	@Override
	public Class<? extends Magazine> magazine() { return MagM1911.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "m1911", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "m1911", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "m1911_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 1f ); }

	@Override
	public void playDraw() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_DRAW ); }

	@Override
	public void playWear() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_HOLSTER, 0.8f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "m1911_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "m1911_mag_in", t );
		if (racked) GunSounds.hand( "m1911_slide", t + 0.6f );
	}
}
