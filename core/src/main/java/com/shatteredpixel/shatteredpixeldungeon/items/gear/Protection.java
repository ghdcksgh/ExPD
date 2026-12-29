package com.shatteredpixel.shatteredpixeldungeon.items.gear;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.Ammo;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class Protection {

	private static final float WEARS = 3f;
	private static final float LEAST_THROUGH = 0.6f;

	//how the last round fared
	public enum Fate { BARE, STOPPED, THROUGH }

	public static Fate fate = Fate.BARE;

	//one side of what he wears
	private static class Side {
		final Vest vest;
		final Plate plate; //null: armour sewn in
		final boolean behind;
		final int level, most;
		final Plate.Stuff stuff;

		Side( Vest vest, boolean behind ){
			this.vest = vest;
			this.behind = behind;
			plate = vest.plate( behind );
			level = vest.level( behind );
			most = plate != null ? plate.kind().most : vest.most( behind );
			stuff = plate != null ? plate.kind().stuff : vest.kind().stuff;
		}

		float left(){ return plate != null ? plate.left() : vest.left( behind ); }

		float strength(){ return strengthOf( level, left() / most ); }

		void wear( float by ){
			float before = left();
			if (plate != null) plate.left( before - by );
			else               vest.left( before - by, behind );
			if (before > 0 && left() <= 0 && Dungeon.hero != null && Dungeon.hero.belongings.vest == vest) GLog.w( Messages.get( Protection.class, behind ? "back_gone" : "front_gone" ) );
		}
	}

	//what is stopped: 100% left all of it, 75% .95, 50% .87, 25% .68, nothing left nothing
	public static float strengthOf( int level, float left ){
		if (level == 0 || !(left > 0)) return 0;
		return level * 10 * Math.min( 1f, (121f - 5000f / (45f + 200f * left)) / 100f );
	}

	//how often a round of that penetration goes through what still holds `strength` (strengthOf): 0 to 1
	public static float chance( float pen, float strength ){
		if (!(strength > 0)) return 1;
		if (pen >= strength) return 1 + pen / (0.9f * strength - pen) / 100f;
		float under = strength - pen;
		return under >= 15 ? 0 : 0.4f * (15 - under) * (15 - under) / 100f;
	}

	//how many of so many pellets go through
	static int pierce( float pen, float strength, int pellets ){
		float chance = chance( pen, strength );
		int through = 0;
		for (int i = 0; i < pellets; i++) if (com.watabou.utils.Random.Float() < chance) through++;
		return through;
	}

	//0 in front, 1 from the side, 2 behind; he faces the way his gun points (Tactics.frontX), an enemy the way he last turned
	public static int sideOf( int pos, int origin, float faceX, float faceY ){
		if (faceX == 0 && faceY == 0) return 0;
		int w = Dungeon.level.width();
		float dx = origin % w - pos % w, dy = origin / w - pos / w, len = (float) Math.hypot( dx, dy );
		if (len == 0) return 0;
		double cos = (dx * faceX + dy * faceY) / (len * Math.hypot( faceX, faceY ));
		//(eight ways, each an eighth of the circle: straight and the two aslant beside it)
		return cos > 0.3827 ? 0 : cos < -0.3827 ? 2 : 1;
	}

	private static Side meeting( Vest vest, int side ){
		Side front = new Side( vest, false ), back = new Side( vest, true );
		Side s = side == 0 ? front : side == 2 ? back : back.strength() > front.strength() ? back : front;
		return s.level == 0 ? null : s;
	}

	//what is left of `dmg` for his body
	public static int strike( Hero hero, int origin, int dmg, Ammo round ){
		return strike( hero.belongings.vest, sideOf( hero.pos, origin, Tactics.frontX(), Tactics.frontY() ), dmg, round );
	}

	//how many pellets of a shell went in together
	static int pellets( int dmg, Ammo round ){
		return round.pellets() <= 1 ? 1 : Math.max( 1, Math.min( round.pellets(), Math.round( dmg / (float) round.damage() ) ) );
	}

	//side: sideOf
	public static int strike( Vest vest, int side, int dmg, Ammo round ){
		fate = Fate.BARE;
		if (vest == null || round == null) return dmg;
		Side s = meeting( vest, side );
		if (s == null) return dmg;

		float pen = round.penetration(), strength = s.strength();
		int pellets = pellets( dmg, round );
		float wear = pen * round.armorDamage() * s.stuff.wears * WEARS * pellets;
		int in = pierce( pen, strength, pellets );
		if (in == 0){
			fate = Fate.STOPPED;
			s.wear( wear * Math.max( 0.6f, Math.min( 1.1f, pen / (s.level * 10f) ) ) );
			//(a pellet is a light blow, whatever it hits)
			int blow = round.pellets() > 1 ? pellets : Math.round( dmg * s.stuff.blunt );
			if (vest.kind() == Vest.Kind.BASTION) blow--;
			return Math.max( 1, Math.min( dmg, blow ) );
		}
		fate = Fate.THROUGH;
		s.wear( wear * Math.max( 0.5f, Math.min( 0.9f, strength / pen ) ) );
		//(the pellets it stopped are a light blow each)
		float share = in / (float) pellets;
		return Math.max( 1, Math.min( dmg, Math.round( dmg * share * Math.max( LEAST_THROUGH, 1f - (1f - LEAST_THROUGH) * strength / pen ) ) + pellets - in ) );
	}
}
