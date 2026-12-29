package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim;

public class Eyes {

	public static final int NOTHING = 0, SHAPE = 1, CLEAR = 2;

	//---- lights

	//the light on this one's gun that is on, or null
	public static GunPart.Kind lamp( Char ch ){
		TestGun gun = ch instanceof Hero ? ((Hero) ch).belongings.gunInHand() : ch instanceof GunnerDummy ? ((GunnerDummy) ch).inHand() : null;
		return gun != null && gun.lightOn && ch.isAlive() ? gun.light() : null;
	}

	//which way his light points (radians): where he aims or the cursor is (SkyLayer), else the way he faces
	public static float heroWay = 0;

	private static float way( Char ch ){
		return ch instanceof Hero ? heroWay : ((GunnerDummy) ch).lookWay();
	}

	//how much of this one's light falls on the point (cells), 0 to 1, walls not counted
	public static float shine( GunPart.Kind lamp, int from, float way, float x, float y ){
		int w = Dungeon.level.width();
		double dx = x - from % w, dy = y - from / w, d = Math.hypot( dx, dy );
		//(what spills from it round his feet)
		float spill = (float) Math.max( 0, 1 - d / 2.2 ) * .7f;
		if (d > lamp.light()) return spill;
		double off = Math.abs( Math.atan2( dy, dx ) - way );
		if (off > Math.PI) off = 2 * Math.PI - off;
		double half = Math.toRadians( lamp.beam() ), edge = Math.max( 0, Math.min( 1, (half - off) / (half * .35) ) );
		return Math.max( spill, (float)( edge * Math.min( 1, (lamp.light() - d) / (lamp.light() * .4) ) ) );
	}

	private static boolean shinesOn( Char ch, int cell ){
		GunPart.Kind lamp = lamp( ch );
		if (lamp == null) return false;
		int w = Dungeon.level.width();
		return shine( lamp, ch.pos, way( ch ), cell % w, cell / w ) > .25f && Tactics.los( ch.pos, cell );
	}

	//is there light enough on this cell to see as by day
	public static boolean lit( int cell ){
		if (Sky.now() == Sky.DAY || Dungeon.level.lamplit( cell )) return true;
		Hero hero = Dungeon.hero;
		if (hero != null && shinesOn( hero, cell )) return true;
		if (Sky.now() == Sky.NIGHT || Sky.now() == Sky.DAWN)
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) if (mob instanceof GunnerDummy && lamp( mob ) != null && shinesOn( mob, cell )) return true;
		return false;
	}

	//is there an enemy he can make out, if only as a shape
	public static boolean anyone(){
		for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) if (mob.isAlive() && mob.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[mob.pos] && (!(mob instanceof GunnerDummy) || see( mob ) > 0)) return true;
		return false;
	}

	//how much wider this one shoots with his strong light in its eyes: much more in the dark than in daylight
	public static float dazzles( GunnerDummy e ){
		Hero hero = Dungeon.hero;
		GunPart.Kind lamp = lamp( hero );
		if (lamp == null || lamp.glare() == 0 || !Tactics.inSight( hero.pos, e.pos, lamp.glare() ) || !shinesOn( hero, e.pos )) return 1f;
		return Sky.now() == Sky.NIGHT ? 2.1f : Sky.now() == Sky.DAWN || Dungeon.level.roofed( e.pos ) ? 1.8f : 1.3f;
	}

	//---- seeing

	//how far somebody in this cell is told from others (near), or made out at all
	public static int reach( Char who, int cell, boolean near ){
		Sky sky = Sky.now();
		if (sky == Sky.DAY || who != null && lamp( who ) != null || lit( cell )) return near ? Sky.DAY.near : Sky.DAY.far;
		boolean in = Dungeon.level.roofed( cell );
		return near ? in ? sky.nearIn : sky.near : in ? sky.farIn : sky.far;
	}

	//is the hero, in this cell, near and plain enough for an enemy at `from` to notice him without having had him in sight
	public static boolean noticed( int from, int cell ){
		Hero hero = Dungeon.hero;
		GunPart.Kind lamp = hero != null && hero.pos == cell ? lamp( hero ) : null;
		if (lamp != null && lamp.glare() > 0) return Tactics.inSight( from, cell, Sky.now() == Sky.DAY ? 12 : 16 );
		if (lamp != null && Sky.now() != Sky.DAY) return Tactics.inSight( from, cell, 14 );
		return Tactics.inSight( from, cell, reach( hero, cell, true ) );
	}

	//can he be made out at all from there: an enemy that has him in sight already loses him in the dark
	public static boolean made( int from, int cell ){
		Hero hero = Dungeon.hero;
		if (Sky.now() == Sky.DAY) return true;
		//(the flash of his own shots)
		if (hero != null && hero.pos == cell && RecoilAim.flashed()) return true;
		return Tactics.inSight( from, cell, reach( hero, cell, false ) );
	}

	public static boolean spots( Char ch ){
		Hero hero = Dungeon.hero;
		if (hero == null || !Dungeon.level.heroFOV[ch.pos]) return false;
		return RecoilAim.glass() == null || Tactics.inSight( hero.pos, ch.pos, Tactics.bare() ) || see( ch ) > NOTHING;
	}

	//how well the hero makes this one out
	public static int see( Char ch ){
		Hero hero = Dungeon.hero;
		if (hero == null || ch == null || ch == hero || !Dungeon.level.farSight()) return CLEAR;
		GunPart.Scope glass = RecoilAim.glass();
		//(from high up they stand out against the street: actors.buffs.AtWindow.higher)
		int up = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.higher( hero );
		if (glass != null && hero.pos != ch.pos){
			int tells = glass.tells + up;
			if (!RecoilAim.inGlass( ch.pos )) return NOTHING;
			if (Tactics.inSight( hero.pos, ch.pos, tells )) return glass == GunPart.Scope.NIGHT || Sky.now() == Sky.DAY || Tactics.inSight( hero.pos, ch.pos, reach( ch, ch.pos, true ) + tells - Sky.DAY.near ) ? CLEAR : dark( hero, ch );
			return glass == GunPart.Scope.NIGHT ? SHAPE : dark( hero, ch );
		}
		int near = reach( ch, ch.pos, true );
		if (Tactics.inSight( hero.pos, ch.pos, near < Sky.DAY.near ? near : near + up / 2 )) return CLEAR;
		return dark( hero, ch );
	}

	private static int dark( Hero hero, Char ch ){
		if (ch instanceof GunnerDummy && ((GunnerDummy) ch).justFired()) return SHAPE;
		return Sky.now() == Sky.DAY || RecoilAim.glass() != null && plain( ch ) || Tactics.inSight( hero.pos, ch.pos, reach( ch, ch.pos, false ) ) ? SHAPE : NOTHING;
	}

	//in a light, or with one that is on
	private static boolean plain( Char ch ){
		return lamp( ch ) != null || lit( ch.pos );
	}

	//in his field of view, but not seen for the dark (a scope only takes away what is drawn)
	public static boolean hidden( Mob mob ){
		Hero hero = Dungeon.hero;
		if (Sky.now() == Sky.DAY || hero == null || !Dungeon.level.farSight() || !(mob instanceof GunnerDummy || mob instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant)) return false;
		GunPart.Scope glass = RecoilAim.glass();
		if (glass == GunPart.Scope.NIGHT && RecoilAim.inGlass( mob.pos )) return false;
		if (glass != null && RecoilAim.inGlass( mob.pos ) && plain( mob )) return false;
		return !Tactics.inSight( hero.pos, mob.pos, reach( mob, mob.pos, false ) ) && !(mob instanceof GunnerDummy && ((GunnerDummy) mob).justFired());
	}

	//by night: out of his field of view all that is farther off than Sky.GROUND, but what light falls on, whoever he can make out there, and what the night scope shows. As far as his own light goes he sees all
	// round, or it would have to be worked out anew at each turn of it; the dark lies over the rest (SkyLayer)
	public static void night( Level level, boolean[] field ){
		Hero hero = Dungeon.hero;
		if (Sky.now() != Sky.NIGHT || !level.farSight() || hero == null) return;
		GunPart.Kind lamp = lamp( hero );
		int near = Math.max( Sky.GROUND, lamp == null ? 0 : lamp.light() ), far = Tactics.farthest() + 2, w = level.width(), h = level.height(), at = hero.pos;
		boolean glass = RecoilAim.glass() == GunPart.Scope.NIGHT;
		int x0 = Math.max( 0, at % w - far ), x1 = Math.min( w - 1, at % w + far ), y0 = Math.max( 0, at / w - far ), y1 = Math.min( h - 1, at / w + far );
		boolean[] someone = new boolean[field.length];
		for (Mob mob : level.mobs.toArray( new Mob[0] )) if (field[mob.pos] && !hidden( mob )) someone[mob.pos] = true;
		for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++){
			int c = y * w + x;
			if (!field[c] || level.losBlocking[c] || someone[c] || Tactics.inSight( at, c, near ) || glass && RecoilAim.thatWay( at, c, far - 2 )) continue;
			//(a street lamp: all it lights, to its soft edge)
			if (level.lampAt( c ) == null && !lit( c )) field[c] = false;
		}
		//(walls go with the ground before them)
		for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++){
			int c = y * w + x;
			if (!field[c] || !level.losBlocking[c] || Tactics.inSight( at, c, near )) continue;
			boolean by = false;
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
				int k = c + n;
				if (k >= 0 && k < field.length && Math.abs( k % w - x ) <= 1 && field[k] && !level.losBlocking[k]) by = true;
			}
			if (!by) field[c] = false;
		}
	}

	//---- the dark: those in it are taken out of his field of view, which the whole game goes by; the ground there stays in it for the fog (shadowed)

	private static boolean[] shadowed = new boolean[0];
	private static boolean any = false;

	public static boolean shadowed( int cell ){
		return any && cell < shadowed.length && shadowed[cell];
	}

	//his field of view was worked out anew: `field` is his
	public static void cover( Level level, boolean[] field ){
		if (shadowed.length != field.length) shadowed = new boolean[field.length];
		else if (any) java.util.Arrays.fill( shadowed, false );
		any = false;
		if (Sky.now() == Sky.DAY || !level.farSight()) return;
		for (Mob mob : level.mobs.toArray( new Mob[0] )) if (field[mob.pos] && hidden( mob )){
			field[mob.pos] = false;
			shadowed[mob.pos] = true;
			any = true;
		}
	}

	//somebody moved, or a light did: true if that changes whom he sees
	public static boolean again( Level level ){
		if (Sky.now() == Sky.DAY || !level.farSight() || Dungeon.hero == null) return false;
		boolean changed = false;
		boolean[] now = null;
		for (Mob mob : level.mobs.toArray( new Mob[0] )){
			if (mob.pos >= shadowed.length || !level.heroFOV[mob.pos] && !shadowed[mob.pos]) continue;
			boolean hide = hidden( mob );
			if (hide == shadowed[mob.pos]) continue;
			changed = true;
			shadowed[mob.pos] = hide;
			level.heroFOV[mob.pos] = !hide;
			if (hide) any = true;
		}
		//cells somebody has left
		if (any){
			now = new boolean[shadowed.length];
			any = false;
			for (Mob mob : level.mobs.toArray( new Mob[0] )) if (shadowed[mob.pos]) now[mob.pos] = any = true;
			for (int i = 0; i < now.length; i++) if (shadowed[i] && !now[i]){
				shadowed[i] = false;
				level.heroFOV[i] = true;
			}
		}
		return changed;
	}
}
