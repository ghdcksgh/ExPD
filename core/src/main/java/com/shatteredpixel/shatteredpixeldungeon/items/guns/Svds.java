package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Svds extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+12;
	}

	@Override public String art()       { return "svds"; }
	@Override public String rig()       { return "54 D butt side svds"; }
	@Override public String places()    { return "MSKH"; }
	@Override public String opens()     { return "GD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_SVDS; }

	@Override public int value()        { return 190; }
	@Override public Family family()    { return Family.DMR; }
	@Override public int baseSure()     { return 8; }
	@Override public int rpm()          { return 260; }
	@Override public int maxRounds()    { return 2; }
	@Override public float roundGap()   { return 0.32f; }
	@Override public int baseErgonomics() { return 42; }
	@Override public int baseAccuracy() { return 76; }
	@Override public int baseNoise()    { return 13; }
	//0.41 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.41f ); }
	@Override public float baseVertical()   { return 0.55f; }
	@Override public float baseHorizontal() { return 0.16f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 18; }
	@Override public int[] heldPicture(){ return new int[]{ 0,144,15,5,5,2,1 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagSvds.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "svds", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "svds", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "svd_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.87f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "svd_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "svd_mag_in", t );
		if (racked) GunSounds.hand( "svd_bolt", t + 0.6f );
	}
}
