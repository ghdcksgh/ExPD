package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.noosa.Game;
import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.audio.Sample;

public class Ambience {

	private static final String[] FILES = { Assets.Sounds.AMB_STREET, Assets.Sounds.AMB_INDOORS, Assets.Sounds.AMB_SEA,
			"sounds/rain_open.wav", "sounds/rain_roof.wav", "sounds/night_open.wav" };
	private static final float[] LOUD = { 0.121f, 0.106f, 0.169f, 0.2f, 0.17f, 0.15f };
	private static final float GLIDE = 3.5f;
	private static final float SETTING = 0.3f; //how often the setting is looked at

	private static final Music[] players = new Music[FILES.length];
	private static final boolean[] failed = new boolean[FILES.length];
	private static final float[] now = new float[FILES.length], given = new float[FILES.length];
	private static float setting = 0, wait = 0;
	private static float[] want = null;
	private static int wantAt = -1;

	//a headset takes some of it away, and at once: he hears that he has put it on (TestHeadset.Kind.around)
	private static float ears = 1f;

	public static void update(){
		com.shatteredpixel.shatteredpixeldungeon.items.guns.TestHeadset.Kind on = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset.of( Dungeon.hero );
		float left = on == null ? 1f : on.around;
		ears += (left - ears) * Math.min( 1f, Game.elapsed * 8f );
		int at = Dungeon.level == null || Dungeon.hero == null ? -1 : Dungeon.hero.pos;
		if ((wait -= Game.elapsed) <= 0){
			wait = SETTING;
			wantAt = -1;
			setting = SPDSettings.soundFx() ? SPDSettings.SFXVol() * SPDSettings.SFXVol() / 100f : 0;
		}
		if (com.watabou.noosa.audio.Music.INSTANCE.paused()){ //(the game is in the background)
			silence();
			return;
		}
		if (at < 0) want = null;
		else if (at != wantAt) want = weather( Dungeon.level.ambience( at ) );
		wantAt = at;
		for (int i = 0; i < FILES.length; i++){
			float to = want == null ? 0 : want[i] * want[i], step = Game.elapsed / GLIDE;
			now[i] = to > now[i] ? Math.min( to, now[i] + step ) : Math.max( to, now[i] - step );
			play( i, (float) Math.sqrt( now[i] ) * LOUD[i] * setting * Sample.muffle * ears );
		}
	}

	//the rain, outside and on the roof, over what is heard there anyway; by night the street is quieter and the wind is heard
	private static float[] weather( float[] w ){
		if (w == null) return null;
		float[] all = java.util.Arrays.copyOf( w, FILES.length );
		Level l = Dungeon.level;
		Sky sky = l.farSight() ? Sky.now() : Sky.DAY;
		float out = Math.min( 1f, (float) Math.hypot( w[0], w[2] ) ), in = w[1];
		if (sky == Sky.RAIN){
			all[0] *= .5f;
			all[3] = out;
			//(not under the ground)
			all[4] = out < .05f ? 0 : in;
			if (Game.elapsed < 1f && (thunder -= SETTING) <= 0){
				if (thunder > -99) com.watabou.noosa.audio.Sample.INSTANCE.play( "sounds/thunder_" + com.watabou.utils.Random.IntRange( 1, 2 ) + ".wav", out < .05f ? .12f : in > .5f ? .3f : .6f );
				thunder = com.watabou.utils.Random.Float( 45, 130 );
			}
		} else {
			thunder = Math.max( thunder, 12 );
			if (sky == Sky.NIGHT){
				all[0] *= .45f;
				all[5] = out;
			}
		}
		return all;
	}
	private static float thunder = 20;

	private static void play( int i, float volume ){
		if (volume <= 0.0005f){
			if (players[i] != null && given[i] > 0){
				players[i].pause();
				given[i] = 0;
			}
			return;
		}
		if (failed[i]) return;
		try {
			if (players[i] == null){
				players[i] = Gdx.audio.newMusic( Gdx.files.internal( FILES[i] ) );
				if (players[i] == null){
					failed[i] = true;
					return;
				}
				players[i].setLooping( true );
			}
			if (given[i] == 0){
				players[i].setVolume( volume );
				players[i].play();
				given[i] = volume;
			} else if (Math.abs( volume - given[i] ) > 0.001f){
				players[i].setVolume( volume );
				given[i] = volume;
			}
		} catch (Exception e){
			failed[i] = true;
			Game.reportException( e );
		}
	}

	private static void silence(){
		for (int i = 0; i < FILES.length; i++) if (players[i] != null && given[i] > 0){
			players[i].pause();
			given[i] = 0;
		}
	}

	//leaving the map: they come up again from nothing
	public static void stop(){
		for (int i = 0; i < FILES.length; i++){
			if (players[i] != null) players[i].dispose();
			players[i] = null;
			now[i] = given[i] = 0;
		}
		wait = 0;
		wantAt = -1;
	}
}
