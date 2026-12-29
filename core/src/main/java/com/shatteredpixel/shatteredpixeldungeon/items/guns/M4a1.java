package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class M4a1 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+6;
	}

	@Override public String art()       { return "m4a1"; }
	@Override public String rig()       { return "556 R stock butt ar m4"; }
	@Override public String places()    { return "MSKHP"; }
	@Override public String opens()     { return "GD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_M4; }

	@Override public int value()        { return 120; }
	@Override public Family family()    { return Family.ASSAULT_RIFLE; }
	@Override public int baseSure()     { return 6; }
	@Override public int rpm()          { return 800; }
	@Override public int maxRounds()    { return 6; }
	@Override public int baseErgonomics() { return 58; }
	@Override public int baseAccuracy() { return 60; }
	@Override public int baseNoise()    { return 10; }
	//0.31 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.31f ); }
	@Override public float baseVertical()   { return 0.24f; }
	@Override public float baseHorizontal() { return 0.12f; }
	@Override public int watchRounds()  { return 3; }

	@Override public int heldRow()      { return 12; }
	@Override public int[] heldPicture(){ return new int[]{ 0,96,11,5,3,2,1 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagStanag.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "m4a1", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "m4a1", near, off ); }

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
