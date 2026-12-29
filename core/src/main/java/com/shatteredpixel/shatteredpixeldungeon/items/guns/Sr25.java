package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Sr25 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+11;
	}

	@Override public String art()       { return "sr25"; }
	@Override public String rig()       { return "51 D stock butt ar"; }
	@Override public String places()    { return "MSGKDP"; }

	@Override public int value()        { return 210; }
	@Override public Family family()    { return Family.DMR; }
	@Override public int baseSure()     { return 8; }
	@Override public int rpm()          { return 280; }
	@Override public int maxRounds()    { return 2; }
	@Override public float roundGap()   { return 0.32f; }
	@Override public int baseErgonomics() { return 44; }
	@Override public int baseAccuracy() { return 82; }
	@Override public int baseNoise()    { return 13; }
	//0.41 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.41f ); }
	@Override public float baseVertical()   { return 0.5f; }
	@Override public float baseHorizontal() { return 0.12f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 17; }
	@Override public int[] heldPicture(){ return new int[]{ 0,136,15,5,5,2,1 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagSr25.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "sr25", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "sr25", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "m4_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.87f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "m4_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "m4_mag_in", t );
		if (racked) GunSounds.hand( "m4_catch", t + 0.6f );
	}
}
