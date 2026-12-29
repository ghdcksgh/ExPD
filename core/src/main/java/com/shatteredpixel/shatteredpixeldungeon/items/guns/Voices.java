package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider;
import com.watabou.noosa.Game;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class Voices {

	private static final String[] WHO = { "m1", "m3", "f1", "f2", "onyx", "silver", "raven" };
	private static final int HURT = 4, DOWN = 3, ACHE = 3;

	public static final String[] ALL;
	//the ones with a dull twin for behind a wall (GunSounds.wall): all
	static final ArrayList<String> NAMES = new ArrayList<>();
	static {
		for (String w : WHO){
			for (int i = 1; i <= HURT; i++)   NAMES.add( "voice_" + w + "_hurt_" + i );
			for (int i = 1; i <= DOWN; i++)   NAMES.add( "voice_" + w + "_down_" + i );
			for (int i = 1; i <= ACHE; i++)   NAMES.add( "voice_" + w + "_ache_" + i );
		}
		ALL = new String[NAMES.size()];
		for (int i = 0; i < ALL.length; i++) ALL[i] = file( NAMES.get( i ) );
	}

	private static String file( String name ){
		return "sounds/" + name + ".wav";
	}

	//whose voice: 0 and 1 men, 2 and 3 women, then the heroes' own, -1 none
	public static int of( Char ch ){
		if (ch instanceof Hero){
			HeroClass c = ((Hero) ch).heroClass;
			return c == HeroClass.RAVEN ? 6 : c == HeroClass.GOLD ? 2 : c == HeroClass.ONYX ? 4 : 5;
		}
		if (ch instanceof Raider) return (((Raider) ch).woman() ? 2 : 0) + ((Raider) ch).look % 2;
		return ch instanceof GunnerDummy ? 1 : -1;
	}

	//one breath at a time: when each may be heard again (seconds of the game's clock)
	private static final HashMap<Integer, Float> until = new HashMap<>();
	private static final HashMap<Integer, Float> cried = new HashMap<>();
	private static final HashSet<Integer> gone = new HashSet<>();
	private static final int[] last = new int[WHO.length];
	private static final float OWN = 0.75f, OTHERS = 0.93f, OWN_ACHE = 0.48f, OTHERS_ACHE = 0.6f;
	private static final float AFTER = 0.09f, HURT_GAP = 1.1f;

	private static boolean busy( Char ch ){
		Float t = until.get( ch.id() );
		//(the clock starts anew with the program, never backwards while it runs)
		return t != null && Game.timeTotal < t;
	}

	private static String pick( int who, String what, int n ){
		last[who] = (last[who] + 1 + Random.Int( n - 1 )) % n;
		return file( "voice_" + WHO[who] + "_" + what + "_" + (last[who] + 1) );
	}

	//what he cries out at `src`'s hit, after the damage: nothing while the last one still sounds. 
	public static void hit( Char ch ){
		hit( ch, AFTER );
	}

	//after: seconds from now (a blast is over first)
	public static void hit( Char ch, float after ){
		int who = ch == null ? -1 : of( ch );
		if (who < 0) return;
		//his body gives out (Blackout): the same cry as going down, once; dying right after it he is silent
		boolean out = Blackout.down( ch );
		if (!out) gone.remove( ch.id() );
		if (out && gone.add( ch.id() )) down( ch );
		else if (!ch.isAlive()){
			if (!busy( ch )) down( ch );
		} else if (!busy( ch )){
			until.put( ch.id(), Game.timeTotal + after + HURT_GAP * Random.Float( 0.9f, 1.4f ) );
			cried.put( ch.id(), Game.timeTotal + after );
			say( ch, pick( who, "hurt", HURT ), ch == Dungeon.hero ? OWN : OTHERS, 0.18f, after );
		}
	}

	public static void down( Char ch ){
		int who = of( ch );
		if (who < 0) return;
		//(the cry before it is let out first: one mouth)
		Float before = cried.remove( ch.id() );
		float after = before == null ? AFTER : Math.max( AFTER, Math.min( 0.6f, before + 0.35f - Game.timeTotal ) );
		until.put( ch.id(), Game.timeTotal + 3f );
		say( ch, pick( who, "down", DOWN ), ch == Dungeon.hero ? OWN : OTHERS, 0.18f, after );
	}

	private static final float ACHE_GAP = 4f;
	public static void ache( Char ch ){
		int who = ch == null || !ch.isAlive() ? -1 : of( ch );
		if (who < 0 || busy( ch )) return;
		boolean own = ch == Dungeon.hero;
		if (!own && (Dungeon.hero == null || Dungeon.level.distance( ch.pos, Dungeon.hero.pos ) > HEARD)) return;
		until.put( ch.id(), Game.timeTotal + ACHE_GAP );
		say( ch, pick( who, "ache", ACHE ), own ? OWN_ACHE : OTHERS_ACHE, 0.2f, 0 );
		if (!own) SoundCloud.heard( ch, SoundCloud.GROAN );
		else com.shatteredpixel.shatteredpixeldungeon.actors.Tactics.heroGroaned( Dungeon.hero );
	}

	private static final int HEARD = 14, CRY_HEARD = 24;

	private static void say( Char ch, String sound, float volume, float fall, float after ){
		if (ch != Dungeon.hero && Dungeon.hero != null){
			float d = Dungeon.level.trueDistance( ch.pos, Dungeon.hero.pos ) / (sound.contains( "_ache_" ) ? HEARD : CRY_HEARD);
			if (d >= 1) return;
			volume *= 1 - d * d;
		}
		TestGun.late = after;
		//(two recorded voices for all enemies: each man's own is a little lower or higher)
		float own = ch instanceof Hero ? 1 : 0.94f + 0.03f * (ch.id() % 5);
		TestGun.playAt( sound, ch.pos, volume, fall, own * Random.Float( 0.98f, 1.02f ) );
		TestGun.late = 0;
	}
}
