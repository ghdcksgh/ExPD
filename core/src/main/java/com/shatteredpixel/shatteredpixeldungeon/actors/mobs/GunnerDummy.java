/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Eyes;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Headset;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Pain;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

import com.shatteredpixel.shatteredpixeldungeon.effects.Bullet;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.StandInRifle;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.InnerGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeAim;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GrenadeFuse;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//Extract Pixel Dungeon: TEMPORARY a training dummy with a gun and a mind of its own, for trying the angle rules
// (Tactics) against someone who shoots back. It can die (as the hero: 40 for the body, four rifle rounds; the head its own 11, HeadWound),
// and its rounds hurt (its gun's damage each, to the body or, in the head, to the head's own health). Its gun is the
// a stand-in till the new rifle is made (GUN), with every stat the same: damage, rate of fire, spread, climb, shake, magazines.
//  - sees the hero (in the open, or leaning out at a corner it can see): shoots, as many rounds as its gun fires in a turn (TestGun.maxRounds, by its rate of fire), every turn. But the
//    turn it first sees him: if it was not expecting him (by its Skill: no sound or sight of him in knowTurns turns,
//    or he is more than knowNear cells from where it thought) it is taken by surprise and only turns to him (no shot, he
//    gets the first move); if it was, it only fires one hasty round ("!": as many rounds as its gun's family allows a hasty shot, never in the head), unless it was holding
//    an angle on where he is: walking into someone's sight hurts but never kills outright, and he gets a turn.
//    A hero leaning out is behind his wall, and one right behind low cover is behind that: each, half the time,
//    stops a round that would hit him.
//  - loses sight of him, or hears him shoot, or is hit: holds an angle toward where he was ("click"), skill.watchTurns
//    turns. Its fan is red, and shown while the hero sees it. The hero stepping into it, where it can see him,
//    is shot at once (one round), and the watch is over.
//  - a grenade burning near (GrenadeFuse): before anything else it steps out of the cells it will blow up.
//  - the watch runs out with nothing: it walks to where he was, a cell a turn, and gives up when there.
public class GunnerDummy extends TrainingDummy implements Tactics.Listener {

	{
		properties.remove( Property.IMMOVABLE );
		HP = HT = 40;
	}

	public static final int WATCH_RANGE = Tactics.SIGHT, HEAR_RANGE = 10;
	protected MagGun gun = new StandInRifle();
	private int size = sizeOf( gun );

	private static int sizeOf( MagGun gun ){
		return Reflection.newInstance( gun.magazine() ).capacity();
	}

	//this gun, loaded, and what he carries for it
	public MagGun inHand(){ return gun; }

	protected void give( MagGun gun ){
		this.gun = gun;
		com.shatteredpixel.shatteredpixeldungeon.items.guns.GunSounds.need( gun );
		size = sizeOf( gun );
		arm();
	}
	private static final float COS_HALF = (float)Math.cos( Math.toRadians( 45 ) );

	private static final int IDLE = 0, ALERT = 1, WATCH = 2, HUNT = 3, DOOR = 4, ROUND = 5;
	private int mode = IDLE;
	//where it last knew the hero to be
	private int lastKnown = -1;
	public boolean watching = false;
	private float dirX, dirY;
	private int watchLeft = 0;
	//the hero stepped into its fan: it shoots as soon as it acts
	public boolean react = false;
	//he came upon it with his gun already on it, its own not on him or only as soon (Tactics.turnMuzzle)
	public boolean outdrawn = false;
	//where it last saw him with its own eyes, and when (TacticsOverlay: his faint figure there); -1 none
	private int sawAt = -1;
	private float sawWhen = -999f;
	//it saw the hero in its last turn too (so it has its gun on him)
	private boolean spotted = false;
	//its head stunned, it keeps its gun where he was (act, ALERT)
	private boolean gunUp = false;
	//when it last heard or saw where the hero is (lastKnown)
	private float knownAt = -999f;
	public static final class Skill {
		//three points on the way, for the range and the tests
		public static final Skill ROOKIE = new Skill( 0.1f, 0f ), VETERAN = new Skill( 0.5f, 0f ), ELITE = new Skill( 0.95f, 0.1f );
		//how good those are who are nearest the way in, and those at the far end of the map; how far off that one may be
		private static final float FIRST = 0.3f, LAST = 0.55f, FIRST_OFF = 0.12f, LAST_OFF = 0.05f;
		private static final float EARLY_FIRST = 0.15f, EARLY_LAST = 0.45f, EARLY_FIRST_OFF = 0.1f, EARLY_LAST_OFF = 0.05f;
		//from here on one never lets its guard down again
		private static final float RELENTLESS = 0.85f;

		public final float wits;
		private static final float WISE = 0.6f;

		public final float v;
		public final float knowTurns, aimError, tells, grenadeChance, throwMiss, rollsAtOnce;
		public final int knowNear, watchTurns, mags, headset;
		public final boolean hunts, relentless, topsUp = true;

		private Skill( float v, float luck ){
			this.v = v = Math.max( 0f, Math.min( 1f, v ) );
			wits = Math.min( 1f, v / WISE );
			relentless = v >= RELENTLESS;
			hunts = v + luck >= 0.5f;
			knowTurns = relentless ? 1e9f : between( wits, 4, 8, 16 );
			knowNear = Math.round( between( wits, 2, 3, 4 ) );
			watchTurns = Math.round( between( wits, 5, 8, 12 ) );
			aimError = between( v, 0.45f, 0.3f, 0.12f );
			headset = (int)Math.min( Headset.GOOD, between( v, 0, 1, 2 ) + luck );
			mags = Math.round( between( v, 2, 3, 4 ) );
			tells = v < WISE ? 1f - 0.8f * wits : 0.2f * (1f - v) / (1f - WISE);
			grenadeChance = between( v, 0.05f, 0.2f, 0.5f );
			throwMiss = between( v, 1.5f, 0.5f, 0 );
			rollsAtOnce = between( v, 0.05f, 0.3f, 0.7f );
		}

		//none, half way, all the way
		public static float between( float v, float none, float half, float all ){
			return v < 0.5f ? none + (half - none) * v * 2 : half + (all - half) * (v - 0.5f) * 2;
		}

		public static Skill of( int number ){
			return new Skill( number / 100f, Random.Float() );
		}

		//one of those so far into the map (0 where he comes in, 1 the far end)
		public static Skill at( float way ){
			way = Math.max( 0f, Math.min( 1f, way ) );
			boolean early = !com.shatteredpixel.shatteredpixeldungeon.Statistics.nextMapOpen;
			float off = early ? EARLY_FIRST_OFF + (EARLY_LAST_OFF - EARLY_FIRST_OFF) * way : FIRST_OFF + (LAST_OFF - FIRST_OFF) * way;
			float mid = early ? EARLY_FIRST + (EARLY_LAST - EARLY_FIRST) * way : FIRST + (LAST - FIRST) * way;
			return new Skill( mid + Random.Float( -off, off ), Random.Float() );
		}

		public int number(){
			return Math.round( v * 100 );
		}

		public static Skill[] values(){
			return new Skill[]{ ROOKIE, VETERAN, ELITE };
		}

		public static Skill valueOf( String name ){
			return name.equals( "ROOKIE" ) ? ROOKIE : name.equals( "ELITE" ) ? ELITE : VETERAN;
		}
	}

	private Skill skill = Skill.VETERAN;

	public int ability(){
		return skill.number();
	}

	public GunnerDummy skill( Skill skill ){
		this.skill = skill;
		Headset.wear( this, skill.headset );
		arm();
		return this;
	}

	//---- its gun's magazines: the hero's rules (MagGun) ----
	//a magazine in (inMag rounds) and a round in the chamber; spare magazines, each with its rounds. Each round fired
	// takes the chambered one and brings the next up. Reloading: the fullest spare goes in (one of them at random when
	// some are as full), the old one is kept if anything is left in it; MagGun.RELOAD_TIME, and MagGun.RACK_TIME more
	// when the chamber was empty. It is heard (SoundCloud.RELOAD) round walls, and while it reloads it holds no angle.
	private static final float TOP_UP = 1 / 3f;
	// A gun whose magazine never comes out (InnerGun) is filled by the handful, or by the clip: each spare is one of those.
	private int inMag = 0;
	private boolean chambered = true;
	private final ArrayList<Integer> spares = new ArrayList<>();
	//it put its gun down to reload while holding an angle: it brings it up again (no click) in its next turn
	private boolean resumeWatch = false;
	//it has said it is out of rounds
	private boolean saidDry = false;
	//when it last fired: a shot the very next turn has a wider circle (TestGun.followUp)
	private float lastShot = -999f;
	//grenades it carries (by its skill: Skill.grenadeChance), and when it last saw him (throwing waits on him hiding)
	private int grenades;
	private com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind nade = com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.M67;
	private float lastSawAt = -999f;

	{
		arm();
	}

	//a full magazine in and one chambered, and its skill's spares, full
	private void arm(){
		chambered = true;
		grenades = Random.Float() < skill.grenadeChance ? 1 : 0;
		nade = nadeKind();
		inMag = size;
		spares.clear();
		int each = gun instanceof InnerGun ? ((InnerGun) gun).handful() : size;
		for (int i = 0; i < skill.mags * size / each; i++) spares.add( each );
		saidDry = false;
	}

	protected com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind nadeKind(){
		return Random.Int( 100 ) < 55 ? com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.M67 : com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.V40;
	}

	//the one it has not thrown, null: none
	public com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade nadeLeft(){
		return grenades > 0 ? new com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade( nade ) : null;
	}

	//(for the checks)
	public void nade( com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind kind ){
		grenades = 1;
		nade = kind;
	}

	public float frontX(){ return dirX; }
	public float frontY(){ return dirY; }

	public int rounds(){
		return (chambered ? 1 : 0) + inMag;
	}

	//a spare with any rounds in it, the fullest (at random among as full ones); -1 if none
	private int fullestSpare(){
		if (endless() && spares.isEmpty()) spares.add( gun instanceof InnerGun ? ((InnerGun) gun).handful() : size );
		ArrayList<Integer> best = new ArrayList<>();
		int most = 0;
		for (int i = 0; i < spares.size(); i++){
			int r = spares.get( i );
			if (r <= 0 || r < most) continue;
			if (r > most) best.clear();
			most = r;
			best.add( i );
		}
		return best.isEmpty() ? -1 : Random.element( best );
	}

	protected boolean endless(){ return false; }

	//the chambered round goes, the next one comes up
	private void fireRound(){
		if (!chambered) return;
		chambered = false;
		if (inMag > 0){
			inMag--;
			chambered = true;
		}
	}

	//should it reload now: empty with a spare, or (a skill that tops up, the hero out of sight) running low with a
	// fuller spare
	private boolean wantsReload( boolean heroSeen ){
		int s = fullestSpare();
		if (s == -1) return false;
		if (rounds() == 0) return true;
		//(by the handful: whenever one goes in whole)
		if (gun instanceof InnerGun && !heroSeen && size - inMag >= spares.get( s )) return true;
		return !heroSeen && skill.topsUp && inMag < size * TOP_UP && spares.get( s ) > inMag;
	}

	private boolean reload(){
		int s = fullestSpare();
		if (s == -1) return false;
		int fresh = spares.remove( s );
		if (gun instanceof InnerGun){
			int in = Math.min( size - inMag, fresh );
			if (fresh > in) spares.add( fresh - in );
			inMag += in;
		} else {
			if (inMag > 0 && !endless()) spares.add( inMag );
			inMag = fresh;
		}
		float time = MagGun.RELOAD_TIME;
		if (!chambered){
			inMag--;
			chambered = true;
			time += MagGun.RACK_TIME;
		}
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this )) time *= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.RELOAD_TIME;
		saidDry = false;
		if (watching){
			stopWatch();
			resumeWatch = true;
		}
		//the magazine going in: heard round walls, louder when close; unseen, a cloud shows where it might be
		float near = Math.max( 0.25f, 1f - Dungeon.level.distance( pos, Dungeon.hero.pos ) / 12f );
		gun.playEnemyReload( pos, near );
		SoundCloud.heard( this, SoundCloud.RELOAD );
		if (Dungeon.level.heroFOV[pos]) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "reload" ) );
		spend( time );
		return true;
	}

	@Override
	public String name() {
		return Messages.get( this, "gunner", ability() );
	}

	@Override
	public String description() {
		return super.description() + "\n\n" + Messages.get( this, "ears_" + Headset.tier( this ) );
	}

	@Override
	protected boolean act() {
		state = PASSIVE;
		alerted = false;
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//a flash grenade went off before its eyes: it stands there, its gun down
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dazzled.on( this )){
			stopWatch();
			spend( TICK );
			return true;
		}

		//a grenade burning near: getting out of its reach comes first
		if (GrenadeFuse.danger( pos ) > 0){
			//less danger first, then farther from the grenades (to get out of a wide blast in a few steps)
			int best = -1, bestDanger = GrenadeFuse.danger( pos ), bestFar = GrenadeFuse.farness( pos );
			for (int n : PathFinder.NEIGHBOURS8){
				int c = pos + n;
				if (!Dungeon.level.passable[c] || Actor.findChar( c ) != null) continue;
				int d = GrenadeFuse.danger( c ), far = GrenadeFuse.farness( c );
				if (d < bestDanger || (d == bestDanger && far > bestFar)){
					best = c;
					bestDanger = d;
					bestFar = far;
				}
			}
			//two cells at once where a step does not get it out
			if (bestDanger > 0 && mayRoll()){
				int to = -1;
				for (int n : PathFinder.NEIGHBOURS8){
					int c = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roll.end( pos, n );
					if (c != -1 && GrenadeFuse.danger( c ) < bestDanger){
						to = c;
						bestDanger = GrenadeFuse.danger( c );
					}
				}
				if (to != -1){
					rollTo( to );
					return true;
				}
			}
			if (best != -1){
				stopWatch();
				int from = pos;
				move( best );
				moveSprite( from, pos );
				spend( TICK / speed() );
				return true;
			}
		}

		Hero hero = Dungeon.hero;
		int seen = hero.isAlive() && notices( hero.pos ) ? Tactics.exposedTo( hero.pos, pos ) : 0;
		//standing at a corner it leans out by itself, as the hero does (leanSeen): him in that strip, it sees him from
		// there, and shoots from there
		leanCell = -1;
		if (seen == 0 && hero.isAlive() && notices( hero.pos )){
			int[] ls = leanSeen( hero.pos );
			if (ls != null){
				leanCell = ls[0];
				leanAhead = ls[1];
				seen = Tactics.exposedTo( hero.pos, leanCell );
			}
		}
		//a stunned head sees less far (Concussion): him out there, it does not see him
		boolean dazed = false;
		int blind = 0;
		if (seen > 0 && !Tactics.inSight( leanCell != -1 ? leanCell : pos, hero.pos, Tactics.sightOf( this ) )){
			blind = mode == ALERT && lastKnown == hero.pos && knownAt >= Actor.now() - BLIND || hurt && !ambushed ? seen : 0;
			if (blind == 0) leanCell = -1;
			seen = 0;
			dazed = true;
		}
		if (seen > 0){
			lastSawAt = Actor.now();
			triedRound = false;
			sawAt = hero.pos;
			sawWhen = Actor.now();
		}
		boolean beaten = outdrawn;
		outdrawn = false;
		if (pinPulled){
			pinPulled = false;
			//knocked out holding it (Blackout): it drops at its feet
			if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this )){
				grenadeLands( pos );
				spend( TICK );
				return true;
			}
			return throwGrenade( pinAim );
		}
		//hit by him since it last acted (damage): only this turn counts
		boolean wasHurt = hurt, outOfNowhere = ambushed;
		hurt = false;
		ambushed = false;
		if (wasHurt && dazed && blind == 0){
			//(the first hit out of nowhere: this turn it comes round to him, as one does that is not stunned)
			know( hero.pos );
			stopWatch();
			mode = ALERT;
			faceToward( hero.pos );
			startle( hero.pos );
			spend( TICK );
			return true;
		}

		if (wasHurt || seen > 0) calm = 0;
		else calm++;
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this ) && surgeries() > 0 && calm >= SAFE_TURNS){
			return operate();
		}
		if (calm >= SAFE_TURNS && bandages()) return true;

		//reloaded while holding an angle: the gun comes up the same way again, quietly
		if (resumeWatch){
			resumeWatch = false;
			if (mode == WATCH && !watching && (dirX != 0 || dirY != 0)){
				watching = true;
				Tactics.changed();
			}
		}

		if (react){
			react = false;
			stopWatch();
			mode = ALERT;
			if (seen > 0 && rounds() > 0){
				know( hero.pos );
				//both had their guns there: one hasty round, then he has his turn
				if (beaten) return shoot( 1, seen, true );
				return shoot( com.shatteredpixel.shatteredpixeldungeon.levels.Trial.oldMuzzle() ? 1 : Math.max( 1, Math.min( gun.watchRounds(), gun.maxRounds() ) ), seen );
			}
		}

		if (seen > 0){
			//it has only just seen him (not last turn), and was not holding an angle on where he is. Expecting him there
			// (expecting), a hasty shot ("!"): as many rounds as its gun's family fires hastily (TestGun.Family), a
			// slightly wider circle, never in the head; not expecting him, only surprise. The aimed bursts come from its
			// next turn.
			if (!spotted) caughtSight();
			boolean ready = spotted || aimsAt( hero.pos );
			boolean elsewhere = !ready && com.shatteredpixel.shatteredpixeldungeon.levels.Trial.swings() && !Tactics.within( pos, dirX, dirY, hero.pos, com.shatteredpixel.shatteredpixeldungeon.levels.Trial.SWING );
			gunUp = false;
			//hit before it knew of him: quick enough, it is off to the side already; else it only comes round (below)
			if (wasHurt && outOfNowhere && !ready && mayRoll() && Random.Float() < skill.rollsAtOnce){
				int r = rollStep( !Tactics.behindCover( hero.pos, pos ) );
				if (r != -1){
					know( hero.pos );
					mode = ALERT;
					spotted = true;
					rollTo( r );
					faceToward( hero.pos );
					return true;
				}
			}
			if (elsewhere){
				//its gun is somewhere else altogether: this turn it only comes round (Trial.swings), and that is seen
				know( hero.pos );
				stopWatch();
				mode = ALERT;
				spotted = true;
				faceToward( hero.pos );
				sprite.turnTo( pos, hero.pos );
				sprite.showStatus( CharSprite.WARNING, Messages.get( this, "surprised" ) );
				TestGun.notice( pos );
				spend( TICK );
				return true;
			}
			//(the round that took him by surprise does not put him on his guard until the turn after)
			if (!ready && (wasHurt && outOfNowhere || !expecting( hero.pos ) && !onEdge())){
				//it was not expecting him there (heard nothing of him lately, or not near where it heard him): he takes
				// it by surprise. It only turns to him this turn (no shot); he gets the first move, its aimed bursts
				// start the turn after
				know( hero.pos );
				mode = ALERT;
				spotted = true;
				//a rookie always shows it; a better one may not (startle): then nothing changes that he could see
				if (startle( hero.pos )) stopWatch();
				spend( TICK );
				return true;
			}
			if (!ready && beaten){
				//he had his gun on it first: this turn it only brings its own round
				know( hero.pos );
				stopWatch();
				mode = ALERT;
				spotted = true;
				faceToward( hero.pos );
				sprite.turnTo( pos, hero.pos );
				spend( TICK );
				return true;
			}
			know( hero.pos );
			stopWatch();
			mode = ALERT;
			spotted = true;
			//hit, or its gun empty: one that knows better steps into cover, if a single step gets it there (coverStep);
			// else it stands and fights
			if (leavesWindow( wasHurt )) return true;
			// (hit again where it has gone, it does not go on dodging: it shoots)
			boolean dodged = Actor.now() - dodgedAt < 2.5f;
			if (!stays() && covers() && (wasHurt && !dodged || rounds() == 0) && takeCover()){
				dodgedAt = Actor.now();
				return true;
			}
			if (!stays() && tooFar( hero.pos ) && runForCover()) return true;
			//nothing left in the gun: a new magazine first, in his sight (his chance), or nothing at all to shoot
			if (rounds() == 0){
				if (reload()) return true;
				dry();
				spend( TICK );
				return true;
			}
			if (!ready){
				sprite.showStatus( CharSprite.NEGATIVE, "!" );
				TestGun.notice( pos );
				return shoot( gun.hastyRounds(), seen, true );
			}
			return shoot( gun.maxRounds(), seen );
		}

		//its head stunned in the middle of it: it goes on shooting at where he was, hastily (blind, above)
		if (blind > 0){
			faceToward( hero.pos );
			if (rounds() == 0 && reload()) return true;
			if (rounds() > 0) return shoot( gun.maxRounds(), blind, true );
		}

		spotted = false;

		//he is hiding where it knows he is: a grenade, if it has one and a throw gets one there (throwGrenade)
		if (mayThrow()){
			PointF aim = aimGrenade( lastKnown );
			if (aim != null) return pullPin( aim );
		}

		//out of his sight: empty, or (by its skill) running low, it reloads now
		if (wantsReload( false ) && reload()) return true;

		//knowing roughly where he is, a veteran or an elite goes to a corner it can lean out at toward there
		// (peekSpot), a step a turn, then holds an angle there (and leans out at him when he shows in the strip)
		if (!stays() && (mode == ALERT || mode == WATCH) && lastKnown != -1 && leanAt( lastKnown ) == null){
			int spot = peekSpot( lastKnown );
			int from = pos;
			//(a shut door on the way there: as on the way to him)
			if (spot != -1 && spot != pos && comesToDoor( spot )){
				stopWatch();
				Float at = atTheDoor();
				if (at != null) spend( at );
				return true;
			}
			if (spot != -1 && spot != pos && getCloser( spot )){
				stopWatch();
				mode = ALERT;
				moveSprite( from, pos );
				spend( TICK / speed() );
				return true;
			}
		}

		float took = TICK;
		switch (mode){
			case IDLE:
				took = idleTurn();
				break;
			case ALERT:
				if (dazed){
					if (lastKnown != -1) faceToward( lastKnown );
					gunUp = true;
					break;
				}
				gunUp = false;
				int out = com.shatteredpixel.shatteredpixeldungeon.levels.Trial.opening( this, lastKnown );
				startWatch( out != -1 ? out : lastKnown );
				guess = -1;
				mode = WATCH;
				watchLeft = skill.watchTurns;
				break;
			case ROUND:
				took = goRound();
				break;
			case WATCH:
				if (goesRound()){
					stopWatch();
					mode = ROUND;
					took = goRound();
					break;
				}
				lookOver();
				if (--watchLeft <= 0){
					stopWatch();
					if (stays){
						guardAgain();
					} else if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this ) != null){
						standDown();
					} else if (HP < HT / 2 && Random.Float() < 0.8f * skill.wits){
						//badly hurt, it does not go after him: he has to come to it
						guardAgain();
					} else if (hunts() && lastKnown != -1 && lastKnown != pos){
						mode = HUNT;
					} else if (skill.relentless){
						//it never lets its guard down: on holding the same angle (quietly)
						guardAgain();
					} else {
						standDown();
					}
				}
				break;
			case DOOR:
				Float at = atTheDoor();
				//(null: the pin is out)
				if (at == null) return true;
				took = at;
				break;
			case HUNT:
				Float stairs = toTheStairs();
				if (stairs != null){
					took = stairs;
					break;
				}
				if (mode == HUNT && comesToDoor()){
					took = atTheDoor();
					break;
				}
				int from = pos;
				if (lastKnown != -1 && lastKnown != pos && getCloser( lastKnown )){
					moveSprite( from, pos );
					took = TICK / speed();
					//it keeps its gun the way it goes
					int w = Dungeon.level.width();
					float mx = pos % w - from % w, my = pos / w - from / w;
					float ml = (float)Math.hypot( mx, my );
					if (ml > 0){
						dirX = mx / ml;
						dirY = my / ml;
					}
				} else if (skill.relentless){
					//got there, nothing: it stays on guard here, its gun on the way it came looking
					guardAgain();
				} else {
					standDown();
				}
				break;
		}
		spend( took );
		return true;
	}

	private static final float ROUND_FROM = 0.695f;
	private static final int ROUND_AFTER = 4, ROUND_FRESH = 30, ROUND_REACH = 18, ROUND_LONGEST = 34;
	private boolean triedRound = false;
	private int roundAt = -1, held = 0;
	private java.util.ArrayDeque<Integer> round = null;

	private boolean goesRound(){
		if (triedRound || skill.v < ROUND_FROM || lastKnown == -1 || stays() || Actor.now() - lastSawAt > ROUND_FRESH || Actor.now() - lastSawAt < ROUND_AFTER || HP < HT / 2 || rounds() == 0) return false;
		triedRound = true;
		//(70: every second time, 90: nine times in ten)
		if (Random.Float() >= Math.min( 0.9f, 0.5f + (skill.v - 0.7f) * 2 )) return false;
		for (Mob m : Dungeon.level.mobs) if (m != this && m instanceof GunnerDummy && ((GunnerDummy) m).mode == ROUND) return false;
		round = wayRound( lastKnown );
		roundAt = lastKnown;
		held = 0;
		return round != null;
	}

	//the cheapest way to a cell from which that place is seen from quite another side than from here. A cell he could see costs much, one near the straight way some, so it keeps out of both
	private java.util.ArrayDeque<Integer> wayRound( int at ){
		Level l = Dungeon.level;
		final int w = l.width();
		float ax = pos % w - at % w, ay = pos / w - at / w, al = (float)Math.hypot( ax, ay );
		if (al < 2) return null;
		final java.util.HashMap<Integer, Float> cost = new java.util.HashMap<>();
		java.util.HashMap<Integer, Integer> back = new java.util.HashMap<>(), steps = new java.util.HashMap<>(), open = new java.util.HashMap<>();
		java.util.HashSet<Integer> done = new java.util.HashSet<>();
		java.util.PriorityQueue<float[]> next = new java.util.PriorityQueue<>( 64, new java.util.Comparator<float[]>(){
			
			public int compare( float[] a, float[] b ){ return Float.compare( a[0], b[0] ); }
		} );
		java.util.HashMap<Integer, Boolean> eyed = new java.util.HashMap<>();
		eyed.put( pos, false );
		cost.put( pos, 0f );
		steps.put( pos, 0 );
		open.put( pos, 0 );
		next.add( new float[]{ 0, pos } );
		while (!next.isEmpty()){
			int c = (int)next.poll()[1];
			if (!done.add( c )) continue;
			float cx = c % w - at % w, cy = c / w - at / w, cl = (float)Math.hypot( cx, cy );
			//(more than 75 degrees round from where it was)
			if (eyed.get( c ) && cl <= Math.min( 9, gun.effectiveRange() ) && cl >= 1.5f && (cx * ax + cy * ay) / (cl * al) < 0.26f){
				if (open.get( c ) > 2) return null;
				java.util.ArrayDeque<Integer> way = new java.util.ArrayDeque<>();
				for (int s = c; s != pos; s = back.get( s )) way.addFirst( s );
				return way;
			}
			if (steps.get( c ) >= ROUND_LONGEST) continue;
			for (int n : PathFinder.NEIGHBOURS8){
				int to = c + n;
				if (to < 0 || to >= l.length() || done.contains( to ) || !l.passable[to] || l.avoid[to] || GrenadeFuse.danger( to ) > 0 || l.distance( to, at ) > ROUND_REACH) continue;
				if (c == pos && Actor.findChar( to ) != null) continue;
				Boolean seen = eyed.get( to );
				if (seen == null) eyed.put( to, seen = Tactics.exposedTo( at, to ) > 0 );
				float tx = to % w - at % w, ty = to / w - at / w, along = (tx * ax + ty * ay) / al, off = Math.abs( tx * ay - ty * ax ) / al;
				float k = cost.get( c ) + (n == 1 || n == -1 || n == w || n == -w ? 1f : 1.01f) + (seen ? 14 : 0) + (off < 2 && along > 0 && along < al - 1 ? 3 : 0) + (shut( to ) ? 5 : 0);
				if (cost.containsKey( to ) && cost.get( to ) <= k) continue;
				cost.put( to, k );
				back.put( to, c );
				steps.put( to, steps.get( c ) + 1 );
				open.put( to, open.get( c ) + (seen ? 1 : 0) );
				next.add( new float[]{ k, to } );
			}
		}
		return null;
	}

	//a step of it. He has gone from there meanwhile, as far as it knows, or it is there and sees nobody: it holds an angle on where it thinks he is
	private float goRound(){
		if (round == null || round.isEmpty() || lastKnown == -1 || Dungeon.level.distance( lastKnown, roundAt ) > 3 || held > 2){
			round = null;
			mode = ALERT;
			if (lastKnown != -1) faceToward( lastKnown );
			return lastKnown == -1 ? TICK : 0.01f;
		}
		//it still expects him there
		knownAt = Actor.now();
		int c = round.peekFirst();
		if (!Dungeon.level.adjacent( pos, c )){
			held = 9;
			return 0.01f;
		}
		if (Actor.findChar( c ) != null || !Dungeon.level.passable[c] || GrenadeFuse.danger( c ) > 0){
			held++;
			return TICK;
		}
		held = 0;
		round.pollFirst();
		int from = pos;
		move( c );
		moveSprite( from, pos );
		//the last steps with its gun his way
		faceToward( round.size() < 3 ? lastKnown : round.peekFirst() );
		return TICK / speed();
	}

	private static final int DOOR_NEAR = 3, DOOR_FOR = 13;
	private int door = -1, beside = -1, doorStage = 0, doorTurns = 0, doorDone = -1;

	private boolean comesToDoor(){ return comesToDoor( lastKnown ); }

	//(on its way to `goal`: him, or a corner to look in from)
	private boolean comesToDoor( int goal ){
		Level l = Dungeon.level;
		if (stays() || lastKnown == -1 || l.map[pos] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR || l.map[pos] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.OPEN_DOOR) return false;
		int w = l.width();
		boolean any = false;
		for (int y = -DOOR_NEAR; y <= DOOR_NEAR && !any; y++) for (int x = -DOOR_NEAR; x <= DOOR_NEAR; x++){
			int c = pos + x + y * w;
			if (c >= 0 && c < l.length() && shut( c ) && c != doorDone) any = true;
		}
		if (!any) return false;
		PathFinder.Path way = PathFinder.find( pos, goal, l.passable );
		if (way == null) return false;
		int before = pos, k = 0;
		for (int c : way){
			if (++k > DOOR_NEAR) return false;
			if (shut( c ) && c != doorDone && l.distance( c, lastKnown ) <= DOOR_FOR){
				if (Random.Float() >= Skill.between( skill.wits, 0.65f, 0.9f, 1f )){
					doorDone = c;
					return false;
				}
				//(the way through it is straight: walls to both sides)
				int in = c - before, side = Math.abs( in ) == 1 ? w : 1, best = -1;
				if (Math.abs( in ) != 1 && Math.abs( in ) != w) in = l.solid[c - 1] || l.losBlocking[c - 1] ? (before / w < c / w ? w : -w) : (before % w < c % w ? 1 : -1);
				side = Math.abs( in ) == 1 ? w : 1;
				int out = c - in;
				for (int to : new int[]{ out + side, out - side, out + 2 * side, out - 2 * side }){
					if (!l.passable[to] || shut( to ) || to != pos && Actor.findChar( to ) != null || !besides( to, c )) continue;
					if (best == -1 || l.distance( out, to ) <= l.distance( out, best ) && l.trueDistance( pos, to ) < l.trueDistance( pos, best )) best = to;
				}
				if (best == -1){
					//(a narrow passage: a few steps back from it)
					for (int n = 3; n > 0 && best == -1; n--){
						boolean free = true;
						for (int i = 1; i <= n; i++) free &= l.passable[out - i * in] && (out - i * in == pos || Actor.findChar( out - i * in ) == null);
						if (free) best = out - n * in;
					}
					if (best == -1){
						doorDone = c;
						return false;
					}
				}
				door = c;
				beside = best;
				doorStage = 0;
				doorTurns = 12;
				mode = DOOR;
				return true;
			}
			before = c;
		}
		return false;
	}

	//can it get to that side of the door without going through it?
	private boolean besides( int to, int door ){
		if (to == pos) return true;
		boolean[] free = Dungeon.level.passable.clone();
		free[door] = false;
		PathFinder.Path way = PathFinder.find( pos, to, free );
		return way != null && way.size() <= 8;
	}

	private boolean shut( int c ){
		return Dungeon.level.map[c] == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR && Dungeon.level.losBlocking[c];
	}

	//how long its turn took; null: it has pulled the pin (its turn is spent)
	private Float atTheDoor(){
		if (door == -1 || lastKnown == -1 || !shut( door ) || Dungeon.level.distance( door, lastKnown ) > DOOR_FOR + 2){
			//someone opened it, or he is somewhere else: it holds the opening as any other
			doorDone = door;
			door = -1;
			if (watching) watchAgain();
			else mode = lastKnown == -1 ? IDLE : ALERT;
			return TICK;
		}
		int from = pos;
		if (doorStage == 0){
			if (pos == beside){
				doorStage = 1;
				doorTurns = Math.max( 1, Math.round( Skill.between( skill.wits, 3, 8, 16 ) * Random.Float( 0.6f, 1.4f ) ) );
				startWatch( door );
				return TICK;
			}
			if (--doorTurns > 0 && getCloser( beside )){
				moveSprite( from, pos );
				faceToward( door );
				return TICK / speed();
			}
			doorDone = door;
			door = -1;
			mode = HUNT;
			return TICK;
		}
		if (--doorTurns > 0) return TICK;
		//enough waited. Now and then it leaves it at that and keeps its gun on the door
		if (Random.Float() < Skill.between( skill.v, 0f, 0.15f, 0.4f )){
			doorTurns = Math.round( Skill.between( skill.v, 4, 10, 20 ) );
			return TICK;
		}
		stopWatch();
		com.shatteredpixel.shatteredpixeldungeon.levels.features.Door.enter( door );
		faceToward( door );
		if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.turnTo( pos, door );
		doorDone = door;
		door = -1;
		mode = ALERT;
		//a grenade in through it, if it has one and thinks him in reach
		if (grenades > 0 && GrenadeFuse.lit.isEmpty() && Random.Float() < Skill.between( skill.wits, 0.4f, 0.7f, 0.95f )){
			PointF aim = aimGrenade( lastKnown );
			if (aim != null){
				pullPin( aim );
				return null;
			}
		}
		return TICK;
	}

	//(its gun is up already)
	private void watchAgain(){
		mode = WATCH;
		watchLeft = skill.watchTurns;
	}

	//its gun up that way with nothing known of him (Raider, waiting at a way out)
	protected void hold( int toward ){
		faceToward( toward );
		if (watching) return;
		watching = true;
		Tactics.changed();
	}

	protected void letGo(){
		stopWatch();
	}

	//for how long after it last made him out it still shoots at that spot with a stunned head (Concussion.DURATION and a turn)
	private static final float BLIND = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Concussion.DURATION + 1f;

	//a turn with nothing going on: it stands there (Raider walks about). How long that took
	protected float idleTurn(){
		return TICK;
	}

	//nothing to do or to look out for: whoever is far from the hero need not think it all over
	protected boolean atEase(){
		return mode == IDLE && !react && !pinPulled && !hurt && !resumeWatch && GrenadeFuse.lit.isEmpty() && !wantsReload( false )
				&& !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this );
	}

	//after him, and one that goes looking: it takes the stairs he took (StairChase)
	public boolean follows(){
		return isAlive() && hunts() && mode != IDLE && lastKnown != -1 && !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this );
	}

	//does it go looking for him
	protected boolean hunts(){
		return skill.hunts;
	}

	//it has him in sight, and had not the turn before
	protected void caughtSight(){}

	public boolean climbs(){
		return isAlive() && !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this );
	}

	private static final int HOLDS_STAIRS = 25;

	public void holdStairs( int foot ){
		if (!climbs() || pinPulled || !spotted && Actor.now() - lastSawAt > 3) return;
		//(and it is not taken by surprise when he comes back)
		hitAt = Actor.now();
		know( foot );
		spotted = false;
		startWatch( foot );
		mode = WATCH;
		watchLeft = Math.max( skill.watchTurns, HOLDS_STAIRS );
	}

	private int goFoot = -1, goTo = -1, goTurns = 0;
	private float cameUp = -999f;
	private static final float SHOT_ON_STAIRS = 12;

	//does it go to another floor after him (soldiers hold theirs)
	protected boolean comesUp(){
		return hunts();
	}

	public boolean onItsWay(){
		return goFoot != -1 && isAlive();
	}

	//he is up (or down) there, and those are the stairs. go: may it go itself
	public void called( int foot, int to, int turns, boolean go ){
		if (!climbs() || pinPulled || seen() || spotted || onItsWay()) return;
		if (go && comesUp()){
			stopWatch();
			know( foot );
			mode = HUNT;
			goFoot = foot;
			goTo = to;
			goTurns = turns;
			//(a door on the way is no door he is behind)
			doorDone = -1;
			return;
		}
		if (mode == WATCH) return;
		know( foot );
		startWatch( foot );
		mode = WATCH;
		watchLeft = Math.max( skill.watchTurns, HOLDS_STAIRS );
	}

	private boolean seen(){
		return Dungeon.hero != null && Tactics.exposedTo( pos, Dungeon.hero.pos ) > 0;
	}

	//a step nearer to the stairs, or up them; null: he is not going there any more
	private Float toTheStairs(){
		if (goFoot == -1) return null;
		if (lastKnown != goFoot || !(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel)){
			goFoot = -1;
			return null;
		}
		com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel l = (com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) Dungeon.level;
		if (Dungeon.level.adjacent( pos, goFoot ) || pos == goFoot){
			goFoot = -1;
			if (l.deadly( goTo )){
				know( lastKnown );
				startWatch( lastKnown );
				mode = WATCH;
				watchLeft = Math.max( skill.watchTurns, HOLDS_STAIRS );
				return TICK;
			}
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.StairChase.class ).add( this, goTurns, goTo );
			//(his steps on them are heard up there before he is)
			for (int i = 0; i < 2; i++) TestGun.playAt( l.stepSound( goTo ), goTo, 0.6f, TestGun.SMALL_FALL, 0.95f + 0.05f * i );
			return goTurns + 2f;
		}
		int from = pos;
		if (!getCloser( goFoot )){
			goFoot = -1;
			return null;
		}
		moveSprite( from, pos );
		int w = Dungeon.level.width();
		float mx = pos % w - from % w, my = pos / w - from / w, ml = (float)Math.hypot( mx, my );
		if (ml > 0){
			dirX = mx / ml;
			dirY = my / ml;
		}
		return TICK / speed();
	}

	@Override
	public void die( Object cause ) {
		if (Actor.now() - cameUp <= SHOT_ON_STAIRS && Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) ((com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel) Dungeon.level).diedOnStairs( pos );
		super.die( cause );
	}

	public void offTheStairs( int to ){
		cameUp = Actor.now();
		goFoot = -1;
		stopWatch();
		react = false;
		spotted = false;
		leanCell = -1;
		move( to, false );
		if (sprite != null){
			sprite.place( to );
			sprite.visible = Dungeon.level.heroFOV[to];
		}
		//(up the stairs it knows no more than what it hears there of him)
		int his = Dungeon.hero.pos;
		know( !Dungeon.level.apart( to ) && SoundCloud.steps( his, to, SoundCloud.reach( SoundCloud.STEP, this ) ) >= 0 ? SoundCloud.rough( his, this ) : to );
		mode = HUNT;
		timeToNow();
		spend( TICK );
	}

	//its gun is up: on him, or on where he may come from
	public boolean gunUp(){
		return watching || spotted || gunUp;
	}

	//the hero is back on his feet elsewhere (RangeLevel, BayLevel): it no longer knows where he is, and the rounds still to come are not fired
	private boolean ceased = false;

	public void forget(){
		outdrawn = false;
		sawAt = -1;
		ceased = true;
		pinPulled = false;
		hurt = false;
		resumeWatch = false;
		stopWatch();
		react = false;
		spotted = false;
		gunUp = false;
		lastKnown = -1;
		knownAt = -999f;
		mode = IDLE;
		door = doorDone = -1;
	}

	//(levels.TrialLevel) this gun; its gun up on that cell from the first. One that stays does not leave its place, throws nothing and hears no steps
	public void arm( MagGun gun ){
		give( gun );
	}

	private boolean stays = false;

	//it does not move from there (at a window: AtWindow)
	private boolean stays(){
		return stays || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this ) != null;
	}

	//(Raider) hit at a window, or with nothing left in his gun: back into the room
	protected boolean leavesWindow( boolean wasHurt ){ return false; }

	//one that stays and yet hears his steps, and turns its gun after them
	public boolean listens = false;
	private boolean minds = true;
	private float minding = -999f;
	//the way out it now takes him to come by, and since when it does
	private int guess = -1;
	private float guessedAt = 0, looksOver = 0;

	private void lookOver(){
		if (guess == -1 || !watching || Actor.now() - guessedAt < looksOver) return;
		faceToward( guess );
		guess = -1;
		Tactics.changed();
	}

	public void post( int toward, boolean stays, boolean expects ){ post( Dungeon.level, toward, stays, expects ); }
	//(level: while a map is being made it is not Dungeon.level yet)
	public void post( com.shatteredpixel.shatteredpixeldungeon.levels.Level level, int toward, boolean stays, boolean expects ){
		this.stays = stays;
		grenades = 0;
		if (expects) know( toward );
		faceToward( toward, level.width() );
		mode = WATCH;
		watching = true;
		watchLeft = skill.watchTurns;
		if (sprite != null) sprite.turnTo( pos, toward );
		Tactics.changed();
	}

	//nothing more of him for a while: it lets its guard down (back to idle, expecting no one)
	private void standDown(){
		mode = IDLE;
		doorDone = -1;
		lastKnown = -1;
		knownAt = -999f;
		if (Dungeon.level.heroFOV[pos]) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "stand_down" ) );
	}

	//on guard again where it stands, the same way, with no click: a relentless one never stands down
	private void guardAgain(){
		if (dirX == 0 && dirY == 0) dirY = 1;
		watching = true;
		mode = WATCH;
		watchLeft = skill.watchTurns;
		Tactics.changed();
	}

	private boolean startle( int at ){
		if (!isAlive() || Random.Float() >= skill.tells) return false;
		Hero hero = Dungeon.hero;
		sprite.turnTo( pos, at );
		boolean seen = Dungeon.level.heroFOV[pos];
		if (seen) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "surprised" ) );
		else SoundCloud.heard( this, SoundCloud.STARTLE );
		if (seen || SoundCloud.steps( pos, hero.pos, SoundCloud.reach( SoundCloud.STARTLE, hero ) ) >= 0){
			TestGun.notice( pos );
		}
		return true;
	}

	//it learns where the hero is (or roughly is), now
	private void know( int at ){
		lastKnown = at;
		calm = 0;
		knownAt = Actor.now();
	}

	//is it expecting the hero at `cell`: it knew where he was a short while ago, and that is near
	private boolean expecting( int cell ){
		return lastKnown != -1 && (stays || Actor.now() - knownAt <= skill.knowTurns)
				&& Dungeon.level.distance( lastKnown, cell ) <= skill.knowNear;
	}

	//it heard the hero's steps (Tactics): only roughly where, a cell or so off; a headset tells it better (as his
	// tighter cloud, SoundCloud.tighter): a normal one only a cell straight off, a good one the very cell. It turns to hold an angle that way;
	// one already holding an angle turns it there quietly (no click for every step)
	public void hearStep( int at ){
		if (stays && !listens || seesHero()) return;
		if (Actor.now() >= minding){
			//(whether it minds a sound is settled for some turns, not with each step: else someone walking on would always be heard in the end)
			minds = Random.Float() < com.shatteredpixel.shatteredpixeldungeon.levels.Trial.minds( skill );
			minding = Actor.now() + com.shatteredpixel.shatteredpixeldungeon.levels.Trial.MINDS_FOR;
		}
		if (!minds && !com.shatteredpixel.shatteredpixeldungeon.levels.Trial.close( at, this )) return;
		boolean fresh = !expecting( at );
		ArrayList<Integer> near = new ArrayList<>();
		near.add( at );
		int ears = Headset.tier( this );
		if (ears < Headset.GOOD){
			for (int n : ears >= Headset.NORMAL ? PathFinder.NEIGHBOURS4 : PathFinder.NEIGHBOURS8){
				if (!Dungeon.level.losBlocking[at + n]) near.add( at + n );
			}
		}
		//(from farther off, less well: SoundCloud.rough)
		know( Dungeon.level.trueDistance( at, pos ) > 5 ? SoundCloud.rough( at, this ) : Random.element( near ) );
		int way = com.shatteredpixel.shatteredpixeldungeon.levels.Trial.opening( this, lastKnown );
		if (way != -1){
			//it does not see through the wall: it holds the one way out it takes him to be nearest to (guess, and lookOver in its turn)
			if (way != guess){
				guess = way;
				guessedAt = Actor.now();
				looksOver = com.shatteredpixel.shatteredpixeldungeon.levels.Trial.lookOver( skill ) * Random.Float( 0.7f, 1.3f );
			}
			if (watching) watchLeft = skill.watchTurns;
			else if (mode == IDLE || mode == HUNT || mode == ROUND && Dungeon.level.distance( lastKnown, roundAt ) > 3) mode = ALERT;
			if (fresh) startle( way );
			return;
		}
		if (watching){
			int w = Dungeon.level.width();
			float dx = lastKnown % w - pos % w, dy = lastKnown / w - pos / w;
			float len = (float)Math.hypot( dx, dy );
			if (len > 0){
				dirX = dx / len;
				dirY = dy / len;
				Tactics.changed();
			}
			watchLeft = skill.watchTurns;
		} else if (mode == IDLE || mode == HUNT){
			mode = ALERT;
		}
		if (fresh) startle( lastKnown );
	}

	public int leanCell = -1, leanAhead = 0;

	//the way it leans out through which it and the hero at heroPos see each other; null if none
	public int[] leanSeen( int heroPos ){
		if (!isAlive() || heroPos < 0) return null;
		if (Tactics.inSight( pos, heroPos, Tactics.range() ) && Tactics.los( pos, heroPos ) || Tactics.sameWall( pos, heroPos )) return null;
		for (int[] lean : Tactics.leans( pos, Math.round( dirX ), Math.round( dirY ) )){
			if (Actor.findChar( lean[0] ) != null) continue;
			if (Tactics.inCone( lean[0], lean[1], heroPos ) && Tactics.exposedTo( heroPos, lean[0] ) > 0) return lean;
		}
		return null;
	}

	//does it see the hero, from its cell or leaning out
	//it holds its gun toward `cell` (the way it faces: where it leans out, leanSeen)
	protected int facingX(){ return Math.round( dirX ); }
	protected int facingY(){ return Math.round( dirY ); }

	protected void faceToward( int cell ){ faceToward( cell, Dungeon.level.width() ); }
	private void faceToward( int cell, int w ){
		float dx = cell % w - pos % w, dy = cell / w - pos / w;
		float len = (float)Math.hypot( dx, dy );
		if (len == 0) return;
		dirX = dx / len;
		dirY = dy / len;
	}

	//farther off than SIGHT he is only made out by one who has reason to look that way: it has him in sight already, was just hit by him, takes him to be about there, or is on its guard and has him before it
	private boolean notices( int cell ){
		//(on his way up or down the stairs)
		if (Dungeon.hero != null && cell == Dungeon.hero.pos && com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel.onStairs()) return false;
		//(in the dark: Eyes)
		if (!Eyes.made( pos, cell )) return false;
		return Eyes.noticed( pos, cell ) || spotted || hurt || expecting( cell ) || mode != IDLE && ahead( cell );
	}

	private boolean seesHero(){
		Hero h = Dungeon.hero;
		return h != null && h.isAlive() && notices( h.pos ) && (Tactics.exposedTo( h.pos, pos ) > 0 || leanSeen( h.pos ) != null);
	}

	//it moved or turned: if that changes whether the hero sees it leaning out, his sight is worked out again
	private boolean leanShown = false;

	@Override
	protected void spend( float time ){
		super.spend( time );
		Hero h = Dungeon.hero;
		boolean now = h != null && h.isAlive() && leanSeen( h.pos ) != null;
		if (now != leanShown){
			leanShown = now;
			seenAgain();
		}
	}

	//a way to lean out from here that has the hero at `target` in its strip, the two seeing each other; null if none
	private int[] leanAt( int target ){
		return leanFrom( pos, target );
	}

	//the same from `at`
	private int[] leanFrom( int at, int target ){
		if (!covers() || target < 0 || Tactics.sameWall( at, target )) return null;
		int w = Dungeon.level.width();
		int fx = Integer.signum( target % w - at % w ), fy = Integer.signum( target / w - at / w );
		for (int[] lean : Tactics.leans( at, fx, fy )){
			if (Actor.findChar( lean[0] ) != null) continue;
			if (Tactics.inCone( lean[0], lean[1], target ) && Tactics.exposedTo( target, lean[0] ) > 0) return lean;
		}
		return null;
	}

	private static final int PEEK_RANGE = 6;

	private int peekSpot( int target ){
		if (!covers() || target < 0) return -1;
		com.shatteredpixel.shatteredpixeldungeon.levels.Level l = Dungeon.level;
		int w = l.width();
		int best = -1, bestD = Integer.MAX_VALUE;
		for (int dy = -PEEK_RANGE; dy <= PEEK_RANGE; dy++) for (int dx = -PEEK_RANGE; dx <= PEEK_RANGE; dx++){
			int x = pos % w + dx, y = pos / w + dy;
			if (x < 0 || y < 0 || x >= w || y >= l.height()) continue;
			int c = x + w * y;
			if (!l.passable[c] || (c != pos && Actor.findChar( c ) != null) || GrenadeFuse.danger( c ) > 0) continue;
			if (Tactics.exposedTo( target, c ) > 0 || leanFrom( c, target ) == null) continue;
			int d = l.distance( pos, c );
			if (d < bestD){
				best = c;
				bestD = d;
			}
		}
		return best;
	}

	//which way it looks (radians), for the light on its gun
	public float lookWay(){ return (float) Math.atan2( dirY, dirX ); }

	//its own shots just showed where it is
	public boolean justFired(){ return Actor.now() - lastShot <= 1f; }

	//what the hero sees changed (it leaned out or back): his sight is worked out again
	private void seenAgain(){
		Tactics.changed();
		if (Dungeon.hero != null && Dungeon.hero.isAlive()){
			Dungeon.observe();
			GameScene.updateFog();
		}
	}

	private boolean hurt = false;

	private boolean ambushed = false;

	private boolean mayRoll(){
		return !stays() && !rooted && Dungeon.level.rolling() && com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roll.rest( this ) == 0 && !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this );
	}

	//where a roll gets it out of his sight; low: behind low cover will do. One it could lean out from next first. -1: nowhere
	private int rollStep( boolean low ){
		Hero hero = Dungeon.hero;
		ArrayList<Integer> hard = new ArrayList<>(), behind = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roll.end( pos, n );
			if (c == -1 || shut( c ) || GrenadeFuse.danger( c ) > 0) continue;
			if (Tactics.exposedTo( hero.pos, c ) == 0) hard.add( c );
			else if (low && Tactics.behindCover( hero.pos, c )) behind.add( c );
		}
		for (int c : hard) if (leanFrom( c, hero.pos ) != null) return c;
		return !hard.isEmpty() ? Random.element( hard ) : !behind.isEmpty() ? Random.element( behind ) : -1;
	}

	private void rollTo( int c ){
		int from = pos;
		stopWatch();
		//seen or not, it is heard as his own is
		TestGun.playAt( Assets.Sounds.CLIMB, pos, 0.8f, TestGun.SMALL_FALL, Random.Float( 0.96f, 1.05f ) );
		move( c );
		Buff.affect( this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roll.class );
		if (sprite instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.RaiderSprite && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[c])) ((com.shatteredpixel.shatteredpixeldungeon.sprites.RaiderSprite) sprite).roll( from, c );
		else moveSprite( from, c );
		spend( TICK );
	}

	//out of his sight or behind something: a step if that hides it (the roll is kept for when it is needed), a roll if only that does, or its step is a slow one. false: neither
	private float dodgedAt = -999f;

	private boolean takeCover(){
		int c = coverStep();
		boolean hidden = c != -1 && Tactics.exposedTo( Dungeon.hero.pos, c ) == 0;
		if (mayRoll() && (!hidden || speed() < 1f)){
			int r = rollStep( c == -1 && !Tactics.behindCover( Dungeon.hero.pos, pos ) );
			if (r != -1){
				rollTo( r );
				faceToward( Dungeon.hero.pos );
				return true;
			}
		}
		if (c == -1) return false;
		int from = pos;
		move( c );
		moveSprite( from, pos );
		//it keeps its gun his way: at a corner, that is the way it leans out
		faceToward( Dungeon.hero.pos );
		spend( TICK / speed() );
		return true;
	}

	//farther than SIGHT, and than half as much again as its gun's effective range: a pistol, a shotgun or a submachine gun against someone across a square
	private boolean tooFar( int cell ){
		return !Tactics.inSight( pos, cell ) && Dungeon.level.trueDistance( pos, cell ) > gun.effectiveRange() * 1.5f;
	}

	//a step on to the nearest cell he does not see, RUN of them off at most
	private static final int RUN = 6;

	private boolean runForCover(){
		java.util.HashMap<Integer, Integer> first = new java.util.HashMap<>(), far = new java.util.HashMap<>();
		java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
		far.put( pos, 0 );
		next.add( pos );
		while (!next.isEmpty()){
			int c = next.poll(), d = far.get( c );
			if (c != pos && Tactics.exposedTo( Dungeon.hero.pos, c ) == 0){
				int from = pos;
				move( first.get( c ) );
				moveSprite( from, pos );
				faceToward( Dungeon.hero.pos );
				spend( TICK / speed() );
				return true;
			}
			if (d >= RUN) continue;
			for (int n : PathFinder.NEIGHBOURS8){
				int to = c + n;
				if (far.containsKey( to ) || !Dungeon.level.passable[to] || shut( to ) || Actor.findChar( to ) != null || GrenadeFuse.danger( to ) > 0) continue;
				far.put( to, d + 1 );
				first.put( to, c == pos ? to : first.get( c ) );
				next.add( to );
			}
		}
		return false;
	}

	private boolean covers(){
		return true;
	}

	private int coverStep(){
		Hero hero = Dungeon.hero;
		ArrayList<Integer> hard = new ArrayList<>(), low = new ArrayList<>();
		boolean lowHere = Tactics.behindCover( hero.pos, pos );
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			//(a shut door hides nobody who opens it by standing in it)
			if (!Dungeon.level.passable[c] || shut( c ) || Actor.findChar( c ) != null || GrenadeFuse.danger( c ) > 0) continue;
			if (Tactics.exposedTo( hero.pos, c ) == 0) hard.add( c );
			else if (!lowHere && Tactics.behindCover( hero.pos, c )) low.add( c );
		}
		//one it could lean out from at him next turn first
		for (int c : hard) if (leanFrom( c, hero.pos ) != null) return c;
		if (!hard.isEmpty()) return Random.element( hard );
		if (!low.isEmpty()) return Random.element( low );
		return -1;
	}

	//it heard the hero shoot, or was hit: it knows where he is, but only acts on it in its turn
	public void hear( int at ){
		if (seesHero()) return;
		boolean fresh = !expecting( at );
		//(a stone or a blast is heard where it is; his own shot tells only about where he is)
		if (at == Dungeon.hero.pos) at = SoundCloud.roughShot( at, this );
		know( at );
		if (mode == ROUND && Dungeon.level.distance( at, roundAt ) <= 3) return;
		stopWatch();
		mode = ALERT;
		if (fresh) startle( at );
	}

	//he knows nothing of the hero where he is now
	public boolean unwary(){
		int at = Dungeon.hero.pos;
		return !spotted && !onEdge() && !aimsAt( at ) && !expecting( at );
	}

	private static final float ON_EDGE = 40;
	private float hitAt = -999f;

	private boolean onEdge(){
		return hurt || Actor.now() >= hitAt && Actor.now() - hitAt < ON_EDGE;
	}

	@Override
	public void damage( int dmg, Object src ) {
		//(the first round of it settles whether he was taken by surprise: he had neither seen nor expected the hero there)
		if (src instanceof TestGun && Dungeon.hero != null && !hurt) ambushed = unwary();
		super.damage( dmg, src );
		hit( src );
	}

	private void hit( Object src ){
		if (src instanceof TestGun && Dungeon.hero != null) {
			hitAt = Actor.now();
			hurt = true;
			hear( Dungeon.hero.pos );
		}
	}

	public void struck( Object src ){
		if (src instanceof TestGun && Dungeon.hero != null && !hurt) ambushed = unwary();
		hit( src );
	}

	//---- holding an angle ----

	private void startWatch( int toward ){
		int w = Dungeon.level.width();
		float dx = toward % w - pos % w, dy = toward / w - pos / w;
		float len = (float)Math.hypot( dx, dy );
		if (len == 0) return;
		dirX = dx / len;
		dirY = dy / len;
		watching = true;
		Tactics.changed();
		boolean seenByHero = Dungeon.level.heroFOV[pos];
		//the click of the gun coming up: heard even when it is not seen, louder when close
		float near = Math.max( 0.25f, 1f - Dungeon.level.distance( pos, Dungeon.hero.pos ) / 12f );
		TestGun.playAt( Assets.Sounds.UNLOCK, pos, near, 0, 0.9f );
		//unseen, the click still shows where it might be
		SoundCloud.heard( this, SoundCloud.CLICK );
		if (seenByHero) sprite.showStatus( CharSprite.NEGATIVE, Messages.get( this, "watch" ) );
	}

	private void stopWatch(){
		if (!watching) return;
		watching = false;
		Tactics.changed();
	}

	//is the cell inside its fan (walls not counted): as far as it sees now, less with a stunned head (Tactics.sightOf)
	public boolean inFan( int cell ){
		return watching && cell != pos && Tactics.inSight( pos, cell, Tactics.sightOf( this ) ) && ahead( cell );
	}

	//is its gun, held up, on that cell (Tactics.MUZZLE_HALF): whoever steps there is shot at once
	public boolean aimsAt( int cell ){
		if (com.shatteredpixel.shatteredpixeldungeon.levels.Trial.oldMuzzle()) return inFan( cell ) || gunUp && ahead( cell );
		return (watching || gunUp) && cell != pos && Tactics.inSight( pos, cell, Tactics.sightOf( this ) ) && Tactics.covers( pos, dirX, dirY, cell );
	}

	public float aimX(){ return dirX; }
	public float aimY(){ return dirY; }

	//where it still takes him to be, having seen him there; -1 when it has him in sight, gave up, or it is long ago
	private static final float SAW_FOR = 8;
	public int lastSeenAt(){
		return isAlive() && mode != IDLE && sawAt != -1 && Actor.now() - sawWhen <= SAW_FOR && !seesHero() ? sawAt : -1;
	}

	//is the cell the way it holds its gun, 45 degrees to each side
	private boolean ahead( int cell ){
		int w = Dungeon.level.width();
		float dx = cell % w - pos % w, dy = cell / w - pos / w;
		float d = (float)Math.hypot( dx, dy );
		return d > 0 && (dx * dirX + dy * dirY) / d >= COS_HALF - 0.001f;
	}

	//---- shooting ----

	//its gun jumps with each shot, where that is drawn (Raider)
	protected void kick(){}

	//seen: 2 the hero is in the open, 1 he leans out at a corner
	private boolean shoot( int rounds, int seen ){
		return shoot( rounds, seen, false );
	}

	//hasty: just spotted him, no time to aim well: a slightly wider circle (by its gun's family), never a headshot

	//the gun clicks on nothing: no rounds and no magazine left with any (said once, until it has rounds again)
	private void dry(){
		if (saidDry) return;
		saidDry = true;
		TestGun.playAt( Assets.Sounds.UNLOCK, pos, 0.8f, TestGun.SMALL_FALL, 0.7f );
		if (Dungeon.level.heroFOV[pos]) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( this, "dry" ) );
	}

	private boolean shoot( int rounds, int seen, boolean hasty ){
		//no more than it has in the gun; each one fired takes the chambered round
		rounds = Math.min( rounds, rounds() );
		int most = rounds;
		rounds = Pain.burst( this, rounds );
		final boolean cut = rounds < most;
		for (int i = 0; i < rounds; i++) fireRound();
		ceased = false;
		//a shell: all its pellets at one pull, each anywhere in the circle (RecoilAim, as his own)
		final int per = gun.pellets();
		rounds *= per;
		int struck = 0;
		Hero hero = Dungeon.hero;
		int w = Dungeon.level.width();
		//leaning out: the rounds leave from the cell it leans into
		int from = leanCell != -1 ? leanCell : pos;
		float dx = hero.pos % w - from % w, dy = hero.pos / w - from / w;
		float len = (float)Math.hypot( dx, dy );
		float ux = dx / len, uy = dy / len;
		float radius = gun.spread( pos, hero.pos );
		double ea = Random.Float( (float)(Math.PI * 2) );
		float er = com.shatteredpixel.shatteredpixeldungeon.levels.Trial.aimError( skill ) * (float)Math.sqrt( Random.Float() );
		float aimX = hero.pos % w + (float)Math.cos( ea ) * er, aimY = hero.pos / w + (float)Math.sin( ea ) * er;
		if (hasty) radius += gun.hastySpread();
		//hurting: a wider circle; shaking hands: each round knocked aside too
		radius *= Pain.spread( this );
		//it fired last turn too: the recoil has not settled, as for the hero (TestGun.followUp)
		radius *= TestGun.followUp( lastShot );
		radius += com.shatteredpixel.shatteredpixeldungeon.levels.Trial.sideways( from, hero );
		float glare = Eyes.dazzles( this );
		radius *= glare;
		er *= glare;
		if (glare > 1 && sprite != null && Dungeon.level.heroFOV[pos]) sprite.showStatus( CharSprite.NEUTRAL, Messages.get( GunnerDummy.class, "dazzled" ) );
		lastShot = Actor.now();
		float shake = Pain.shaking( this ) ? Pain.TREMOR : 0;
		//horizontal recoil (TestGun.horizontalRecoil): after each round the sight is knocked sideways, as the hero's
		float knockX = 0, knockY = 0;

		int[] cells = new int[rounds];
		//where each stopped on its line (cells), for its trail (TestGun.fly)
		PointF[] ends = new PointF[rounds];
		PointF[] sent = new PointF[rounds];
		//each one's share of the damage (TestGun.bodyHit)
		float[] ks = new float[rounds];
		//0 missed, 1 hit, 2 stopped by the wall he leans behind, 3 hit in the head (HeadWound, as his own), 4 someone
		// else in the way took it
		int[] result = new int[rounds];
		for (int i = 0; i < rounds; i++){
			double a = Random.Float( (float)(Math.PI * 2) );
			float r = radius * (float)Math.sqrt( Random.Float() );
			//(the knock comes after a round, so it moves the ones after it, as for the hero)
			if (i > 0 && i % per == 0){
				float k = gun.horizontalKick();
				knockX += -uy * k;
				knockY += ux * k;
			}
			float x = aimX + ux * gun.verticalRecoil() * (i / per) + knockX + (float)Math.cos( a ) * r + Random.Float( -shake, shake );
			float y = aimY + uy * gun.verticalRecoil() * (i / per) + knockY + (float)Math.sin( a ) * r + Random.Float( -shake, shake );
			//(his head is drawn over the cell above: a round there is on him too, RecoilAim.onHead)
			//(pellets are all for the body: a wide shot would put a few in his head from any distance)
			boolean onHead = RecoilAim.onHead( x, y, hero.pos );
			//a hasty shell never goes home whole: walking into someone's sight hurts, it does not kill (half of it at most)
			if (hasty && per > 1 && struck >= per / 2){
				float side = Random.Int( 2 ) == 0 ? 1f : -1f, wide = Random.Float( 1.2f, 1.8f );
				x = hero.pos % w - uy * side * wide;
				y = hero.pos / w + ux * side * wide;
				onHead = false;
			}
			//the round flies on through the point (TestGun.fly), as the hero's: the first one in its way takes it, so a
			// round a little short of him still finds him, and how far before or past him it was sent sets how well it
			// goes in (TestGun.bodyHit: too far past, over his head). Him leaning out at a corner there is no straight
			// line to his cell: a round sent along his line reaches him, as before, by the same rule
			float k = 1f;
			int land = -1;
			if (seen == 1 && (onHead || TestGun.beside( from, x, y, hero.pos ) <= 0.5f)){
				k = onHead ? 1f : TestGun.bodyHit( from, x, y, hero.pos );
				if (k > 0) land = hero.pos;
			}
			if (land == -1){
				land = onHead ? TestGun.fly( from, hero.pos, this ) : TestGun.fly( from, x, y, this );
				k = TestGun.flyK;
				ends[i] = new PointF( TestGun.flyX, TestGun.flyY );
				sent[i] = new PointF( x, y );
			}
			ks[i] = k;
			cells[i] = land;
			if (land == hero.pos){
				boolean stopped = (seen == 1 && Random.Float() < Tactics.LEAN_BLOCKS)
						|| Random.Float() < Tactics.coverStops( from, hero.pos )
						|| (seen == 2 && Random.Float() < Tactics.cornerStops( from, hero.pos ));
				result[i] = stopped ? 2 : !hasty && onHead && per == 1 ? 3 : 1;
				struck++;
			} else {
				//4: someone else in the way takes it
				result[i] = Actor.findChar( land ) != null ? 4 : 0;
			}
		}

		//heard: unseen (round a corner, in the dark), where it shoots from shows as a cloud (SoundCloud.SHOT)
		if (!Tactics.leanSees( this, hero.pos )) SoundCloud.heard( this, SoundCloud.SHOT );
		Tactics.drawn( this, gun.noise() );
		faceToward( hero.pos );
		sprite.turnTo( pos, hero.pos );
		spend( TICK );
		sprite.parent.add( new Volley( from, cells, result, ends, sent, ks, per ).cut( cut ) );
		return false;
	}

	protected int mode(){ return mode; }

	//(Raider) nothing of the hero on its mind: it neither sees him nor looks out for him, was not just hit by him
	protected boolean mindsHero(){
		return mode != IDLE || react || pinPulled || hurt || Dungeon.hero != null && Dungeon.level.distance( pos, Dungeon.hero.pos ) <= Tactics.SIGHT + 2 && seesHero();
	}

	//he is busy with one of the others: the turns he needs to be safe again start over
	protected void notCalm(){
		calm = 0;
	}

	protected boolean reloads(){
		return wantsReload( false ) && reload();
	}

	//a burst at another of them, with the same hand and the same gun as at the hero. Out of the hero's sight it is worked out at once, and only heard from there. Returns whether its turn is over already
	protected boolean shootAt( Char foe ){
		int most = Math.min( gun.maxRounds(), rounds() ), rounds = Pain.burst( this, most );
		final boolean cut = rounds < most;
		for (int i = 0; i < rounds; i++) fireRound();
		ceased = false;
		leanCell = -1;
		final int per = gun.pellets();
		rounds *= per;
		int w = Dungeon.level.width(), from = pos, to = foe.pos;
		float dx = to % w - from % w, dy = to / w - from / w, len = (float)Math.hypot( dx, dy );
		float ux = dx / len, uy = dy / len;
		float radius = gun.spread( from, to ) * Pain.spread( this ) * TestGun.followUp( lastShot );
		lastShot = Actor.now();
		double ea = Random.Float( (float)(Math.PI * 2) );
		float er = com.shatteredpixel.shatteredpixeldungeon.levels.Trial.aimError( skill ) * (float)Math.sqrt( Random.Float() );
		float aimX = to % w + (float)Math.cos( ea ) * er, aimY = to / w + (float)Math.sin( ea ) * er;
		float shake = Pain.shaking( this ) ? Pain.TREMOR : 0, knockX = 0, knockY = 0;
		int[] cells = new int[rounds], result = new int[rounds];
		PointF[] ends = new PointF[rounds], sent = new PointF[rounds];
		float[] ks = new float[rounds];
		for (int i = 0; i < rounds; i++){
			double a = Random.Float( (float)(Math.PI * 2) );
			float r = radius * (float)Math.sqrt( Random.Float() );
			if (i > 0 && i % per == 0){
				float k = gun.horizontalKick();
				knockX += -uy * k;
				knockY += ux * k;
			}
			float x = aimX + ux * gun.verticalRecoil() * (i / per) + knockX + (float)Math.cos( a ) * r + Random.Float( -shake, shake );
			float y = aimY + uy * gun.verticalRecoil() * (i / per) + knockY + (float)Math.sin( a ) * r + Random.Float( -shake, shake );
			boolean onHead = RecoilAim.onHead( x, y, to );
			cells[i] = onHead ? TestGun.fly( from, to, this ) : TestGun.fly( from, x, y, this );
			ks[i] = TestGun.flyK;
			ends[i] = new PointF( TestGun.flyX, TestGun.flyY );
			sent[i] = new PointF( x, y );
			Char hit = Actor.findChar( cells[i] );
			if (hit == null) continue;
			boolean stopped = Random.Float() < Tactics.coverStops( from, hit.pos ) || Random.Float() < Tactics.cornerStops( from, hit.pos );
			boolean head = onHead && per == 1 && hit == foe;
			if (hit == Dungeon.hero) result[i] = stopped ? 2 : 1;
			else if (!stopped)       result[i] = head ? 5 : 4;
			else {
				//(into what he stands behind)
				int by = Tactics.stopper( from, hit.pos );
				if (by >= 0 && Dungeon.level.solid[by]) cells[i] = by;
			}
		}
		faceToward( to );
		spend( TICK );
		boolean seen = Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to];
		if (!Dungeon.level.heroFOV[from]) SoundCloud.heard( this, SoundCloud.SHOT );
		Tactics.drawn( this, gun.noise() );
		if (sprite != null && sprite.parent != null){
			if (seen){
				sprite.turnTo( from, to );
				sprite.parent.add( new Volley( from, cells, result, ends, sent, ks, per ).cut( cut ) );
				return false;
			}
			//(nobody waits for what he only hears)
			sprite.parent.add( new Heard( from, rounds / per ) );
		}
		if (cut) Pain.stopped( this );
		Volley v = new Volley( from, cells, result, ends, sent, ks, per );
		if (per == 1) for (int i = 0; i < rounds; i++) v.arrive( cells[i], result[i], ks[i] );
		else {
			java.util.LinkedHashMap<Integer, Float> in = new java.util.LinkedHashMap<>();
			for (int i = 0; i < rounds; i++) if (result[i] != 0) in.merge( cells[i] * 8 + result[i], ks[i], Float::sum );
			for (int key : in.keySet()) v.arrive( key / 8, key % 8, in.get( key ) );
		}
		return true;
	}

	//shots somewhere out of his sight, one after another
	private class Heard extends Group {
		private final int origin;
		private int left;
		private float wait = 0;

		Heard( int origin, int shots ){
			this.origin = origin;
			left = shots;
		}

		@Override
		public void update() {
			super.update();
			wait -= Game.elapsed;
			while (left > 0 && wait <= 0){
				left--;
				wait += gun.roundGap();
				report( origin );
			}
			if (left <= 0) killAndErase();
		}
	}

	//(far off, another recording: only the low part of it comes that far)
	private static final int FAR_OFF = 24;

	private void report( int origin ){
		int w = Dungeon.level.width(), at = Dungeon.hero.pos;
		PointF off = new PointF( origin % w - at % w, origin / w - at / w );
		//(on another floor, which lies elsewhere on the map: not at all)
		if (Dungeon.level.apart( origin ) != Dungeon.level.apart( at )) return;
		gun.playEnemyShot( off.length() <= FAR_OFF, off );
	}

	//the rounds, one after another, then its turn is over
	private class Volley extends Group {

		private final int[] cells, result;
		private final PointF[] ends, sent;
		private final float[] ks;
		//the cell the rounds leave from (the one it leans into, or its own)
		private final int origin;
		//fired at one pull
		private final int per;
		private int next = 0;
		private float wait = 0;
		//the rounds in flight: each does its damage when it arrives (Bullet)
		private final Bullet.Landings landings = new Bullet.Landings();

		Volley( int origin, int[] cells, int[] result, PointF[] ends, PointF[] sent, float[] ks, int per ){
			this.per = per;
			this.origin = origin;
			this.ks = ks;
			this.cells = cells;
			this.ends = ends;
			this.sent = sent;
			this.result = result;
		}

		//pain cut it short (Pain.burst): told as the last round goes
		private boolean cut = false;

		Volley cut( boolean was ){
			cut = was;
			return this;
		}

		@Override
		public void update() {
			super.update();
			wait -= Game.elapsed;
			//taken away in the middle of it (the range starting over when the hero went down): no more rounds
			if (!GunnerDummy.this.isAlive() || ceased){
				next = cells.length;
				landings.clear();
			}
			landings.update();
			while (wait <= 0 && next < cells.length){
				if (per > 1) fireShell();
				else fire( cells[next], result[next], ends[next], sent[next], ks[next] );
				next += per;
				wait += gun.roundGap();
			}
			if (cut && next >= cells.length){
				cut = false;
				if (!ceased) Pain.stopped( GunnerDummy.this );
			}
			if (next >= cells.length && wait <= 0 && landings.isEmpty()){
				killAndErase();
				GunnerDummy.this.next();
			}
		}

		//a shell: one sound, all its pellets seen; those that go into the same one are one wound together
		private void fireShell(){
			Hero hero = Dungeon.hero;
			int w = Dungeon.level.width();
			bang( hero, w );
			java.util.LinkedHashMap<Integer, Float> in = new java.util.LinkedHashMap<>();
			java.util.HashMap<Integer, Float> times = new java.util.HashMap<>();
			boolean past = false;
			for (int i = next; i < next + per; i++){
				PointF[] path = TestGun.path( GunnerDummy.this, origin, sent[i], ends[i], cells[i] );
				TestGun.showRound( GunnerDummy.this, gun, origin, path[0], path[1], Actor.findChar( cells[i] ) == null );
				TestGun.breakOnWay( origin, ends[i], cells[i], path[0], path[1], landings, false );
				float time = Bullet.time( path[0], path[1] );
				if (result[i] == 0){
					if (!past){
						final PointF off = TestGun.passedBy( origin % w, origin / w, ends[i], hero.pos % w, hero.pos / w );
						if (off != null){
							past = true;
							final float across = ends[i].x - origin % w;
							landings.add( Math.min( time, Bullet.time( path[0], DungeonTilemap.raisedTileCenterToWorld( hero.pos ) ) ), new Callback() {
								@Override
								public void call() {
									TestGun.playPast( off, across );
								}
							} );
						}
					}
					if (!Dungeon.level.solid[cells[i]]) continue;
				}
				int key = cells[i] * 8 + result[i];
				in.put( key, (in.containsKey( key ) ? in.get( key ) : 0f) + ks[i] );
				times.put( key, Math.max( time, times.containsKey( key ) ? times.get( key ) : 0f ) );
			}
			int walls = 0;
			for (final int key : in.keySet()){
				final int cell = key / 8, result = key % 8;
				final float k = in.get( key );
				//(two of them heard going into walls are enough; what his cover stops is only told when nothing got through)
				if (result == 0 && ++walls > 2 || result == 2 && in.containsKey( cell * 8 + 1 )) continue;
				landings.add( times.get( key ), new Callback() {
					@Override
					public void call() {
						if (result == 0){
							int at = Dungeon.hero.pos, w = Dungeon.level.width();
							TestGun.playStopped( cell, new PointF( cell % w - at % w, cell / w - at / w ) );
						} else arrive( cell, result, k );
					}
				} );
			}
		}

		private void bang( Hero hero, int width ){
			PointF off = new PointF( origin % width - hero.pos % width, origin / width - hero.pos / width );
			gun.playEnemyShot( mode != IDLE || off.length() <= FAR_OFF, off );
			kick();
			float after = gun.enemyActionAfter();
			if (after > 0) landings.add( after, new Callback() {
				@Override
				public void call() {
					gun.playEnemyAction( pos );
				}
			} );
		}

		private void fire( final int cell, final int result, PointF end, PointF at, final float k ){
			Hero hero = Dungeon.hero;
			PointF[] path = TestGun.path( GunnerDummy.this, origin, at, end, cell );
			PointF from = path[0], to = path[1];
			TestGun.showRound( GunnerDummy.this, gun, origin, from, to, Actor.findChar( cell ) == null );
			TestGun.breakOnWay( origin, end, cell, from, to, landings, false );
			bang( hero, Dungeon.level.width() );
			boolean before = false;
			//missed him, but close: heard going by (TestGun.passedBy), or hitting the wall before him
			if (result == 0 || result == 4){
				int w = Dungeon.level.width();
				final PointF off = TestGun.passedBy( origin % w, origin / w, end, hero.pos % w, hero.pos / w );
				if (off != null){
					final float across = end.x - origin % w;
					final boolean stopped = result == 0 && TestGun.stoppedShort( origin % w, origin / w, end, hero.pos % w, hero.pos / w );
					//(as it goes by him, or as it hits)
					float time = Bullet.time( from, to );
					before = stopped;
					if (!stopped) time = Math.min( time, Bullet.time( from, DungeonTilemap.raisedTileCenterToWorld( hero.pos ) ) );
					landings.add( time, new Callback() {
						@Override
						public void call() {
							if (stopped) TestGun.playStopped( Dungeon.level.solid[cell] ? cell : Tactics.wallBefore( origin, hero.pos ), off );
							else         TestGun.playPast( off, across );
						}
					} );
				}
			}
			final boolean into = result == 0 && !before && Dungeon.level.solid[cell];
			landings.add( Bullet.time( from, to ), new Callback() {
				@Override
				public void call() {
					if (into){
						int w = Dungeon.level.width(), at = Dungeon.hero.pos;
						TestGun.playStopped( cell, new PointF( cell % w - at % w, cell / w - at / w ) );
					}
					arrive( cell, result, k );
				}
			} );
		}

		private void arrive( int cell, int result, float k ){
			Hero hero = Dungeon.hero;
			//an earlier round of it brought him down (and he may be back on his feet elsewhere by now: forget)
			if (!hero.isAlive() || ceased) return;
			if (result == 1 || result == 3){
				if (result == 3){
					hero.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( TestGun.class, "headshot" ) );
				}

				//shot: it hurts (his aim is worse). In the head, from the head's own health (HeadWound)
				Pain.hit( hero );
				//(less beyond its gun's effective range, TestGun.damageAt)
				int dmg = gun.damageAt( pos, cell );
				if (result == 3){
					TestGun.hitHead( hero, dmg, GunnerDummy.this, gun.round() );
				} else {
					TestGun.hitBody( hero, Math.max( 1, Math.round( dmg * k ) ), GunnerDummy.this, origin, gun.round() );
				}
				PixelScene.shake( 2, 0.15f );
			} else if (result == 2){
				hero.sprite.showStatus( CharSprite.NEUTRAL, Messages.get( GunnerDummy.class, "cover" ) );
				int w = Dungeon.level.width();
				float dx = origin % w - hero.pos % w, dy = origin / w - hero.pos / w, d = Math.max( 1f, (float)Math.hypot( dx, dy ) );
				int by = Tactics.stopper( origin, hero.pos );
				TestGun.playStopped( by, new PointF( dx / d * 0.5f, dy / d * 0.5f ) );
			} else if (result == 4 || result == 5){
				//someone else in the way (another of them): it goes into him. 5: into his head (shootAt)
				Char ch = Actor.findChar( cell );
				if (ch != null && ch.isAlive()){
					Pain.hit( ch );
					if (result == 5){
						if (ch.sprite != null && Dungeon.level.heroFOV[cell]) ch.sprite.showStatus( CharSprite.NEGATIVE, Messages.get( TestGun.class, "headshot" ) );
						TestGun.hitHead( ch, gun.damageAt( pos, cell ), GunnerDummy.this, gun.round() );
						return;
					}
					TestGun.hitBody( ch, Math.max( 1, Math.round( gun.damageAt( pos, cell ) * k ) ), GunnerDummy.this, origin, gun.round() );
				}
			}
		}
	}

	//---- surgery (a blacked-out body, Blackout) ----
	//surgeries its kit has left (one kit each, SurgeryKit.USES), and turns on end it has been safe
	private int kitUses = com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit.USES;
	private int calm = 0;
	private static final int SAFE_TURNS = 3;

	//(the raiders have a kit or have none: Raider)
	protected int surgeries(){ return kitUses; }
	protected void operated(){ kitUses--; }
	//bleeding, and something on it to bind the wound with: a turn of that. False: nothing done
	protected boolean bandages(){ return false; }

	private static final float HIDDEN_TURNS = 2f, SAW_LATELY = 10f, KNEW_LATELY = 3f;
	private static final int THROW_NEAR = 3, THROW_FAR = 8;

	private boolean mayThrow(){
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( this ) != null || com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.at( lastKnown ) != null) return false;
		float now = Actor.now();
		return grenades > 0 && lastKnown != -1 && GrenadeFuse.lit.isEmpty()
				&& !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( this )
				&& now - lastSawAt >= HIDDEN_TURNS && now - lastSawAt <= SAW_LATELY
				&& now - knownAt <= KNEW_LATELY;
	}

	//where to throw so it drops within a cell of `target` (on it if it can), or null
	private PointF aimGrenade( int target ){
		Level l = Dungeon.level;
		int w = l.width(), r = (int)GrenadeAim.MAX_REACH;
		int px = pos % w, py = pos / w;
		ArrayList<PointF> path = new ArrayList<>();
		ArrayList<int[]> panes = new ArrayList<>();
		ArrayList<PointF> best = new ArrayList<>();
		int bestScore = 0;
		for (int y = Math.max( 0, py - r ); y <= Math.min( l.height() - 1, py + r ); y++){
			for (int x = Math.max( 0, px - r ); x <= Math.min( w - 1, px + r ); x++){
				int land = GrenadeAim.trace( this, x, y, GrenadeAim.MAX_REACH, path, panes );
				int score = throwScore( land, target );
				if (score == 0 || score < bestScore) continue;
				if (score > bestScore) best.clear();
				bestScore = score;
				best.add( new PointF( x, y ) );
			}
		}
		if (best.isEmpty()) return null;
		//of those, a line that still gets there when its hand slips a little, not one that grazes a door's frame: the better it judges, the more of them it weighs
		PointF pick = null;
		int sure = -1;
		float off = Math.max( 0.2f, skill.throwMiss );
		for (int i = Math.round( 1 + 11 * skill.wits ); i > 0; i--){
			PointF p = Random.element( best );
			int n = 0;
			for (int k = 0; k < 4; k++){
				if (throwScore( GrenadeAim.trace( this, p.x + (k % 2 == 0 ? off : -off), p.y + (k < 2 ? off : -off), GrenadeAim.MAX_REACH, path, panes ), target ) > 0) n++;
			}
			if (n > sure){
				sure = n;
				pick = p;
			}
		}
		return pick;
	}

	//how good a throw that lands on `land` is: 2 on him, 1 a cell off, 0 no good (too near, too far, or itself or
	// its own would be hit)
	private int throwScore( int land, int target ){
		if (land < 0) return 0;
		int d = Dungeon.level.distance( pos, land );
		if (d < THROW_NEAR || d > THROW_FAR) return 0;
		//(smoke: on him, whoever else stands there)
		if (nade == com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.M18) return land == target ? 2 : Dungeon.level.distance( land, target ) == 1 && GrenadeAim.blast( nade, land, target ) > 0 ? 1 : 0;
		//(the flash: before his eyes, near)
		if (GrenadeAim.blast( nade, land, target ) < (nade.kills() ? 2 : 1) || !nade.kills() && Dungeon.level.trueDistance( land, target ) > 3.3f) return 0;
		if (GrenadeAim.blast( nade, land, pos ) > 0) return 0;
		for (Mob m : Dungeon.level.mobs){
			if (m != this && m instanceof GunnerDummy && m.isAlive() && GrenadeAim.blast( nade, land, m.pos ) > 0) return 0;
		}
		return land == target || !nade.kills() ? 2 : 1;
	}

	private boolean pinPulled = false;
	protected boolean pinPulled(){ return pinPulled; }
	private PointF pinAim = null;

	private boolean pullPin( PointF aim ){
		grenades--;
		pinPulled = true;
		pinAim = aim;
		stopWatch();
		faceToward( lastKnown );
		sprite.turnTo( pos, lastKnown );
		SoundCloud.heard( this, SoundCloud.PIN );
		Hero hero = Dungeon.hero;
		boolean seenBy = Dungeon.level.heroFOV[pos];
		if (seenBy){
			sprite.showStatus( CharSprite.WARNING, Messages.get( GunnerDummy.class, "pin" ) );
		}
		if (hero.isAlive() && (seenBy
				|| SoundCloud.steps( pos, hero.pos, SoundCloud.reach( SoundCloud.PIN, hero ) ) >= 0)){
			TestGun.playAt( Assets.Sounds.GRENADE_PIN, pos, 1f, TestGun.STOP_FALL, 1f );
			hero.interrupt();
		}
		spend( TICK );
		return true;
	}

	private boolean throwGrenade( PointF aim ){
		stopWatch();
		//its hand is not perfect (Skill.throwMiss); off the mark, it goes where it goes
		float miss = skill.throwMiss;
		ArrayList<PointF> path = new ArrayList<>();
		ArrayList<int[]> panes = new ArrayList<>();
		int land = -1;
		//(off a door's frame and back at its own feet: it sees that coming, and does not throw it so)
		for (int i = 0; i < 4 && (land < 0 || nade != com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.M18 && GrenadeAim.blast( nade, land, pos ) > 0); i++){
			land = GrenadeAim.trace( this, aim.x + Random.Float( -miss, miss ), aim.y + Random.Float( -miss, miss ),
					GrenadeAim.MAX_REACH, path, panes );
		}
		if (land < 0) land = GrenadeAim.trace( this, aim.x, aim.y, GrenadeAim.MAX_REACH, path, panes );
		//no way out of its hand at all (should not happen): it drops at its feet
		if (land < 0) land = pos;
		final int at = land;
		faceToward( at );
		sprite.turnTo( pos, at );
		boolean shown = com.shatteredpixel.shatteredpixeldungeon.effects.ThrownGrenade.seen( path );
		if (Dungeon.level.heroFOV[pos]){
			TestGun.playAt( Assets.Sounds.MISS, pos, 0.8f, TestGun.SMALL_FALL, 0.8f );
		}
		spend( TICK );
		if (!shown){
			for (int i = 1; i < path.size(); i++) GrenadeAim.crash( panes, i, false );
			grenadeLands( at );
			return true;
		}
		//seen: it flies the path, bounce by bounce
		Dungeon.hero.interrupt();
		sprite.parent.add( new com.shatteredpixel.shatteredpixeldungeon.effects.ThrownGrenade( path, nade, new com.shatteredpixel.shatteredpixeldungeon.effects.ThrownGrenade.Way() {
			@Override
			public void passed( int point ){
				if (!GrenadeAim.crash( panes, point, false ) && point < path.size() - 1){
					PointF b = path.get( point );
					TestGun.playAt( Assets.Sounds.HIT_PARRY, Math.round( b.x ) + Dungeon.level.width() * Math.round( b.y ), 0.6f, TestGun.STOP_FALL, 1.6f );
				}
			}
			@Override
			public void there(){
				grenadeLands( at );
				next();
			}
		} ) );
		return false;
	}


	private static PointF world( PointF cell ){
		return new PointF( (cell.x + 0.5f) * DungeonTilemap.SIZE, (cell.y + 0.1f) * DungeonTilemap.SIZE );
	}

	//it has landed: its fuse burns (its cells lit for him, seen or not: he hears it land), and he is told
	private void grenadeLands( int at ){
		TestGun.playAt( Assets.Sounds.HIT_PARRY, at, 0.6f, TestGun.STOP_FALL, 1.3f );
		GrenadeFuse.light( at, new com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade( nade ), nade.turns );
		Hero hero = Dungeon.hero;
		if (hero.isAlive()){
			hero.sprite.showStatus( CharSprite.WARNING, Messages.get( GunnerDummy.class, nade.kills() ? "grenade" : nade == com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.M18 ? "smoke" : "flash" ) );
			if (nade.kills()) com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w( Messages.get( GunnerDummy.class, "grenade_log" ) );
			hero.interrupt();
		}
	}

	private boolean operate(){
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout b = buff( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class );
		stopWatch();
		b.done++;
		//a little noise, as a step: heard by him round walls when near enough (a cloud where it is)
		SoundCloud.heard( this, SoundCloud.SURGERY );
		if (Dungeon.level.heroFOV[pos]){
			sprite.showStatus( CharSprite.NEUTRAL, Messages.get( com.shatteredpixel.shatteredpixeldungeon.items.guns.SurgeryKit.class, "turn",
					b.done, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.SURGERY_TURNS ) );
		}
		if (b.done >= com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.SURGERY_TURNS){
			operated();
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.operated( this );
		}
		spend( TICK );
		return true;
	}

	private static final String STAYS = "stays", SKILL = "skill", ABILITY = "ability", HUNTS = "hunts", KNOWN_AT = "known_at";
	private static final String DOORS = "doors", MODE = "mode", LAST = "last_known", WATCHING = "watching",
			DIR_X = "dir_x", DIR_Y = "dir_y", LEFT = "watch_left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( MODE, mode );
		bundle.put( DOORS, new int[]{ door, beside, doorStage, doorTurns, doorDone } );
		bundle.put( ABILITY, skill.v );
		bundle.put( HUNTS, skill.hunts );
		bundle.put( STAYS, stays );
		bundle.put( "listens", listens );
		bundle.put( KNOWN_AT, knownAt );
		bundle.put( LAST, lastKnown );
		bundle.put( WATCHING, watching );
		bundle.put( DIR_X, dirX );
		bundle.put( DIR_Y, dirY );
		bundle.put( LEFT, watchLeft );
		bundle.put( IN_MAG, inMag );
		bundle.put( CHAMBERED, chambered );
		int[] s = new int[spares.size()];
		for (int i = 0; i < s.length; i++) s[i] = spares.get( i );
		bundle.put( SPARES, s );
		bundle.put( RESUME, resumeWatch );
		bundle.put( SAID_DRY, saidDry );
		bundle.put( LAST_SHOT, lastShot );
		bundle.put( KIT_USES, kitUses );
		bundle.put( GRENADES, grenades );
		bundle.put( NADE, nade );
		bundle.put( SAW_AT, lastSawAt );
		bundle.put( PIN, pinPulled );
		if (pinAim != null) bundle.put( PIN_AIM, new float[]{ pinAim.x, pinAim.y } );
		bundle.put( CALM, calm );
	}

	private static final String IN_MAG = "in_mag", CHAMBERED = "chambered", SPARES = "spares",
			RESUME = "resume_watch", SAID_DRY = "said_dry", LAST_SHOT = "last_shot",
			KIT_USES = "kit_uses", CALM = "calm",
			GRENADES = "grenades", NADE = "nade", SAW_AT = "saw_at", PIN = "pin", PIN_AIM = "pin_aim";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		mode = bundle.getInt( MODE );
		if (mode == ROUND) mode = ALERT;
		if (bundle.contains( DOORS )){
			int[] d = bundle.getIntArray( DOORS );
			door = d[0];
			beside = d[1];
			doorStage = d[2];
			doorTurns = d[3];
			doorDone = d[4];
		}
		stays = bundle.getBoolean( STAYS );
		listens = bundle.getBoolean( "listens" );
		if (bundle.contains( ABILITY )) skill = new Skill( bundle.getFloat( ABILITY ), bundle.getBoolean( HUNTS ) ? 0.5f : 0f );
		else if (bundle.contains( SKILL )) skill = Skill.valueOf( bundle.getString( SKILL ) );
		if (bundle.contains( KNOWN_AT )) knownAt = bundle.getFloat( KNOWN_AT );
		lastKnown = bundle.getInt( LAST );
		watching = bundle.getBoolean( WATCHING );
		dirX = bundle.getFloat( DIR_X );
		dirY = bundle.getFloat( DIR_Y );
		watchLeft = bundle.getInt( LEFT );
		if (bundle.contains( IN_MAG )){
			inMag = bundle.getInt( IN_MAG );
			chambered = bundle.getBoolean( CHAMBERED );
			spares.clear();
			for (int r : bundle.getIntArray( SPARES )) spares.add( r );
			resumeWatch = bundle.getBoolean( RESUME );
			saidDry = bundle.getBoolean( SAID_DRY );
			lastShot = bundle.getFloat( LAST_SHOT );
			if (bundle.contains( KIT_USES )){
				kitUses = bundle.getInt( KIT_USES );
				calm = bundle.getInt( CALM );
			}
			if (bundle.contains( GRENADES )){
				grenades = bundle.getInt( GRENADES );
				if (bundle.contains( NADE )) nade = bundle.getEnum( NADE, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind.class );
				lastSawAt = bundle.getFloat( SAW_AT );
				pinPulled = bundle.getBoolean( PIN );
				if (bundle.contains( PIN_AIM )){
					float[] a = bundle.getFloatArray( PIN_AIM );
					pinAim = new PointF( a[0], a[1] );
				}
			}
		} else {
			arm();
		}
	}
}
