package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class M1a extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+10;
	}

	@Override public String art()       { return "m1a"; }
	@Override public String rig()       { return "51 D stock butt ar m1a"; }
	@Override public String places()    { return "MSK"; }
	@Override public String opens()     { return "PGD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_M1A; }

	@Override public int value()        { return 140; }
	@Override public Family family()    { return Family.DMR; }
	@Override public int baseSure()     { return 8; }
	@Override public int rpm()          { return 260; }
	@Override public int maxRounds()    { return 2; }
	@Override public float roundGap()   { return 0.32f; }
	@Override public int baseErgonomics() { return 38; }
	@Override public int baseAccuracy() { return 75; }
	@Override public int baseNoise()    { return 13; }
	//0.4 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.4f ); }
	@Override public float baseVertical()   { return 0.6f; }
	@Override public float baseHorizontal() { return 0.18f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 16; }
	@Override public int[] heldPicture(){ return new int[]{ 0,128,15,5,5,2,1 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagM1a.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "m1a", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "m1a", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "m1a_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.87f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "m1a_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "m1a_mag_in", t );
		if (racked) GunSounds.hand( "m1a_bolt", t + 0.6f );
	}
}
