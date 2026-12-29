package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Saiga12 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+9;
	}

	@Override public String art()       { return "saiga12"; }
	@Override public String rig()       { return "12 G ak stock butt side ak74m saiga"; }
	@Override public String places()    { return "MSKHP"; }
	@Override public String opens()     { return "GD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_AK74M; }

	@Override public int value()        { return 52; }
	@Override public Family family()    { return Family.SHOTGUN; }
	@Override public int baseSure()     { return 2; }
	@Override public int rpm()          { return 350; }
	@Override public int maxRounds()    { return 2; }
	@Override public float roundGap()   { return 0.3f; }
	@Override public float spreadGrow() { return round().pellets() > 1 ? 0.12f : super.spreadGrow(); }
	@Override public int baseErgonomics() { return 46; }
	@Override public int baseAccuracy() { return 20; }
	@Override public int baseNoise()    { return 11; }
	//0.41 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.41f ); }
	@Override public float baseVertical()   { return 0.9f; }
	@Override public float baseHorizontal() { return 0.4f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 15; }
	@Override public int[] heldPicture(){ return new int[]{ 0,120,13,5,4,2,1 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagSaiga.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "saiga12", i, n );
	}

	@Override
	public void playCase() { GunSounds.hullOut(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "saiga12", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "saiga_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.8f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "saiga_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "saiga_mag_in", t );
		if (racked) GunSounds.hand( "ak_bolt", t + 0.6f );
	}
}
