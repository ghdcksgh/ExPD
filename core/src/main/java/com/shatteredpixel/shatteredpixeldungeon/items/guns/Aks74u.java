package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class Aks74u extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+4;
	}

	@Override public String art()       { return "aks74u"; }
	@Override public String rig()       { return "545 R ak aks74u"; }
	@Override public String places()    { return "MSKHP"; }
	@Override public String opens()     { return "GD"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.AKSFOLD; }

	@Override public int value()        { return 48; }
	@Override public Family family()    { return Family.ASSAULT_RIFLE; }
	@Override public int baseSure()     { return 4; }
	@Override public int rpm()          { return 650; }
	@Override public int maxRounds()    { return 5; }
	@Override public int baseErgonomics() { return 60; }
	@Override public int baseAccuracy() { return 42; }
	@Override public int baseNoise()    { return 11; }
	//0.31 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.31f ); }
	@Override public float baseVertical()   { return 0.34f; }
	@Override public float baseHorizontal() { return 0.22f; }
	@Override public int watchRounds()  { return 3; }

	@Override public int heldRow()      { return 10; }
	@Override public int[] heldPicture(){ return new int[]{ 0,80,10,5,3,2,1 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagAk74.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "aks74u", i, n );
	}

	@Override
	public void playCase() { GunSounds.brass(); }

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "aks74u", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "ak_mag_in", cell, volume ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.87f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "ak_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "ak_mag_in", t );
		if (racked) GunSounds.hand( "ak_bolt", t + 0.6f );
	}
}
