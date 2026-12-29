package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

public class M700 extends MagGun {

	{
		image = ItemSpriteSheet.NEW_GUNS+13;
	}

	@Override public String art()       { return "m700"; }
	@Override public String rig()       { return "51 N D stock butt ar m700"; }
	@Override public String places()    { return "MSK"; }
	@Override public String opens()     { return "PG"; }
	@Override public GunPart.Kind ownStock() { return GunPart.Kind.ST_M700; }

	@Override public int value()        { return 130; }
	@Override public Family family()    { return Family.SNIPER; }
	@Override protected float power()  { return 1.4f; }
	@Override public int baseSure()     { return 9; }
	@Override public int rpm()          { return 50; }
	@Override public int maxRounds()    { return 1; }
	@Override public int baseErgonomics() { return 36; }
	@Override public int baseAccuracy() { return 92; }
	@Override public int baseNoise()    { return 13; }
	//0.5 seconds between the rounds as they are aimed
	@Override public float holdTime()   { return aimed( 0.5f ); }
	@Override public float baseVertical()   { return 0.9f; }
	@Override public float baseHorizontal() { return 0.1f; }
	@Override public int watchRounds()  { return 1; }

	@Override public int heldRow()      { return 19; }
	@Override public int[] heldPicture(){ return new int[]{ 0,152,15,4,5,2,0 }; }
	@Override public boolean longGun()  { return true; }

	@Override
	public Class<? extends Magazine> magazine() { return MagM700.class; }

	@Override
	public void playRound( int i, int n ) {
		GunSounds.fire( this, "m700", i, n );
		GunSounds.hand( "m700_bolt", 0.5f );
		GunSounds.brassLater( 0.5f + 0.2f );
	}

	@Override
	public void playCase() {}

	@Override
	public void playEnemyShot( boolean near, PointF off ) { GunSounds.theirs( this, "m700", near, off ); }

	@Override
	public void playEnemyReload( int cell, float volume ) { GunSounds.at( "sniper_mag_in", cell, volume ); }

	@Override
	public float enemyActionAfter() { return 0.5f; }

	@Override
	public void playEnemyAction( int cell ) { GunSounds.at( "m700_bolt", cell, 0.7f ); }

	@Override
	public void playClick() { Sample.INSTANCE.play( Assets.Sounds.PISTOL_CLICK, 1f, 0.87f ); }

	@Override
	public void playDraw() { GunSounds.sling( 1f ); }

	@Override
	public void playWear() { GunSounds.sling( 0.92f ); }

	@Override
	public void playRaise() { GunSounds.raise(); }

	@Override
	public void playMagOut() { GunSounds.hand( "sniper_mag_out", 0 ); }

	@Override
	public void playReload( boolean swapped, boolean racked ) {
		if (swapped) playMagOut();
		float t = swapped ? 0.6f : 0f;
		GunSounds.hand( "sniper_mag_in", t );
		if (racked) GunSounds.hand( "m700_bolt", t + 0.6f );
	}
}
