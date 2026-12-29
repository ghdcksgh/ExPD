package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class M9a3 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS;
	}

	@Override public String art()       { return "m9a3"; }
	@Override public String rig()       { return "9 P"; }
	@Override public String places()    { return "MSDP"; }

	@Override public int value()        { return 30; }
	@Override public Family family()    { return Family.PISTOL; }
	@Override public int baseSure()     { return 4; }
	@Override public int rpm()          { return 400; }
	@Override public int maxRounds()    { return 3; }
	@Override public float roundGap()   { return 0.2f; }
	@Override public int baseErgonomics() { return 82; }
	@Override public int baseAccuracy() { return 50; }
	@Override public int baseNoise()    { return 7; }
	//0.47 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.47f ); }
	@Override public float baseVertical()   { return 0.28f; }
	@Override public float baseHorizontal() { return 0.1f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 6; }
	@Override public int[] heldPicture(){ return new int[]{ 0,48,5,3,0,1,0 }; }

	@Override
	public Class<? extends Magazine> magazine() { return MagM9a3.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "m9a3", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "m9a3", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "m9a3_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 1f ); }

	@Override
	public void playDraw() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_DRAW ); }

	@Override
	public void playWear() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_HOLSTER, 0.8f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "m9a3_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "m9a3_mag_in", t );
		if (racked) GunSounds.hand( "m9a3_slide", t + 0.6f );
	}
}
