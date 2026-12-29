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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.SoundCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.StreetAfterLevel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MutantSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Mutant extends Mob implements Tactics.Listener {

	public static final int SIGHT = 3;
	public static final float SPEED = 1.25f, RUN_PAST_SPEED = 2f;
	private static final int LOOK = 5, REST = 2;

	{
		spriteClass = MutantSprite.class;
		//three rounds of the P365 in the body, two in the head (HeadWound)
		HP = HT = 20;
		defenseSkill = 0;
		baseSpeed = SPEED;
		EXP = 0;
		maxLvl = 0;
		state = PASSIVE;
	}

	public int clothes = 0;

	private static final int POST = 0, CHASE = 1, LOOKING = 2, BACK = 3;
	private int mode = POST;
	//where it belongs, and the other end of its walk (-1: it stands)
	private int post = -1, walkTo = -1;
	private boolean goingOut = true;
	private int lastKnown = -1, left = 0;
	//it has found the hero and is after him: no stone turns it away
	private boolean found = false;
	//it comes for a shot: that told it where he is, and it goes there whatever it hears or does not hear afterwards (Hush)
	private boolean certain = false;
	//the way it runs past (null: an ordinary one), how far along it is, and whether it has started
	private int[] way = null;
	private int along = 0;
	private boolean started = false;

	public static Mutant at( int cell, int clothes ){
		Mutant m = new Mutant();
		m.pos = m.post = cell;
		m.clothes = clothes;
		return m;
	}

	public Mutant patrol( int to ){
		walkTo = to;
		return this;
	}

	public Mutant runPast( int... way ){
		this.way = way;
		return this;
	}

	public boolean runsPast(){
		return way != null;
	}

	//where it belongs
	public int post(){
		return post;
	}

	public boolean chasing(){
		return mode == CHASE;
	}

	@Override
	public float speed() {
		return way != null ? RUN_PAST_SPEED : super.speed();
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 14 );
	}

	//its blow makes one bleed at times
	@Override
	public int attackProc( Char enemy, int damage ) {
		damage = super.attackProc( enemy, damage );
		if (damage > 0) com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.wound( enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleed.MUTANT );
		if (damage > 0) com.shatteredpixel.shatteredpixeldungeon.items.guns.Voices.hit( enemy );
		return damage;
	}

	@Override
	public int attackSkill( Char target ) {
		return 12;
	}

	@Override
	public int drRoll() {
		return 0;
	}

	private Raider prey = null;

	public Raider prey(){ return mode == CHASE && prey != null && prey.isAlive() ? prey : null; }

	private Raider nearest(){
		if (!roams()) return null;
		Raider best = null;
		int sight = Math.min( SIGHT, Tactics.sightOf( this ) );
		for (Mob m : Dungeon.level.mobs){
			if (!(m instanceof Raider) || !m.isAlive() || Dungeon.level.distance( pos, m.pos ) > sight || best != null && Dungeon.level.distance( pos, m.pos ) >= Dungeon.level.distance( pos, best.pos )) continue;
			if (Tactics.inSight( pos, m.pos, sight ) && Tactics.exposedTo( m.pos, pos ) > 0) best = (Raider) m;
		}
		return best;
	}

	//one of them fired
	public void drawnBy( Char by ){
		if (found || prey() != null && Dungeon.level.distance( pos, prey.pos ) <= SIGHT) return;
		goTo( by.pos );
		if (mode == CHASE && by instanceof Raider) prey = (Raider) by;
	}

	private boolean sees( Hero hero ){
		if (com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel.onStairs()) return false;
		return hero != null && hero.isAlive() && hero.invisible <= 0 && !StreetAfterLevel.safe( hero.pos )
				&& Tactics.inSight( pos, hero.pos, Math.min( SIGHT, Tactics.sightOf( this ) ) )
				&& Tactics.exposedTo( hero.pos, pos ) > 0;
	}

	@Override
	protected boolean act() {
		state = PASSIVE;
		alerted = false;
		sprite.hideAlert();
		sprite.hideLost();
		sprite.hideInvestigate();
		if (com.shatteredpixel.shatteredpixeldungeon.levels.BayLevel.waitsFor( this )){
			spend( TICK );
			return true;
		}
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//(BacklaneStory moves them itself)
		if (paralysed > 0 || Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel && com.shatteredpixel.shatteredpixeldungeon.scenes.InputHold.on()){
			spend( TICK );
			return true;
		}
		if (way != null) return runOn();

		Hero hero = Dungeon.hero;
		Raider other = nearest();
		if (other != null && !(sees( hero ) && Dungeon.level.distance( pos, hero.pos ) <= Dungeon.level.distance( pos, other.pos ))){
			if (mode != CHASE && Dungeon.level.heroFOV[pos]){
				sprite.turnTo( pos, other.pos );
				sprite.showAlert();
				TestGun.playAt( Assets.Sounds.ALERT, pos, 0.4f, TestGun.LOUD_FALL, 0.9f );
			}
			mode = CHASE;
			prey = other;
			lastKnown = other.pos;
			enemy = other;
			if (Dungeon.level.adjacent( pos, other.pos )) return doAttack( other );
			if (!step( other.pos )) spend( TICK );
			return true;
		}
		if (sees( hero )){
			prey = null;
			boolean fresh = mode == POST || mode == BACK;
			mode = CHASE;
			found = true;
			lastKnown = hero.pos;
			enemy = hero;
			enemySeen = true;
			if (fresh){
				sprite.turnTo( pos, hero.pos );
				sprite.showAlert();
				TestGun.playAt( Assets.Sounds.ALERT, pos, 0.4f, TestGun.LOUD_FALL, 0.9f );
			}
			if (Dungeon.level.adjacent( pos, hero.pos )) return doAttack( hero );
			if (!step( hero.pos )) spend( TICK );
			return true;
		}
		enemySeen = false;

		switch (mode){
			case CHASE:
				if (pos != lastKnown && step( lastKnown )) return true;
				//lost him, or nothing here
				found = certain = false;
				prey = null;
				mode = LOOKING;
				left = LOOK;
				break;
			case LOOKING:
				if (--left <= 0){
					mode = BACK;
					if (Dungeon.level.heroFOV[pos]) sprite.showLost();
				}
				break;
			case BACK:
				if (roams()){
					mode = POST;
					left = REST;
					break;
				}
				if (pos != post && step( post )) return true;
				mode = POST;
				goingOut = true;
				left = REST;
				break;
			default:
				if (roams()) return roam();
				if (walkTo == -1) break;
				//to and fro, a short rest at each end
				if (left > 0){
					left--;
					break;
				}
				int to = goingOut ? walkTo : post;
				if (pos != to && step( to )) return true;
				goingOut = !goingOut;
				left = REST;
				break;
		}
		spend( TICK );
		return true;
	}

	//---- roaming
	private static final int NEAR = 8, FAR = 40, LONGEST = 90;
	private PathFinder.Path walk = null;
	private int waited = 0;

	private boolean roams(){ return Dungeon.level instanceof BayLevel; }

	//a walk of its own to some place, a rest there, and on. At a man's pace: it only runs after somebody
	private boolean roam(){
		if (left > 0){
			left--;
			spend( TICK );
			return true;
		}
		if (walk == null || walk.isEmpty() || !Dungeon.level.adjacent( pos, walk.getFirst() )){
			walk = somewhere( (BayLevel) Dungeon.level );
			if (walk == null){
				left = LOOK;
				spend( TICK );
				return true;
			}
		}
		int next = walk.getFirst();
		if (!Dungeon.level.passable[next]) walk = null;
		else if (Actor.findChar( next ) != null){
			//someone in the way: he lets him by, then goes elsewhere
			if (++waited > 2){
				walk = null;
				waited = 0;
			}
		} else {
			waited = 0;
			walk.removeFirst();
			int from = pos;
			move( next );
			moveSprite( from, pos );
			if (walk.isEmpty()) left = Random.IntRange( 2, 10 );
		}
		spend( TICK );
		return true;
	}

	private PathFinder.Path somewhere( BayLevel l ){
		boolean[] reach = Raider.reach( l, pos );
		BayLevel.Floor f = BayLevel.floorAt( pos );
		int w = l.width();
		for (int i = 0; i < 3; i++) for (int k = 0; k < 80; k++){
			int x = f != null ? f.x + Random.Int( f.w ) : pos % w + Random.IntRange( -FAR, FAR ), y = f != null ? f.y + Random.Int( f.h ) : pos / w + Random.IntRange( -FAR, FAR );
			if (x < 1 || y < 1 || x >= w - 1 || y >= l.height() - 1) continue;
			int c = x + w * y;
			if (l.distance( pos, c ) < (f != null ? 3 : NEAR) || !Raider.standable( l, reach, c ) || l.guarded( l.house( c ) )) continue;
			PathFinder.Path p = PathFinder.find( pos, c, l.clearOfGuards( pos ) );
			if (p != null && !p.isEmpty() && p.size() <= LONGEST) return p;
			break;
		}
		return null;
	}

	//a step toward the cell, if there is a way
	private boolean step( int to ){
		int from = pos;
		if (!getCloser( to )) return false;
		moveSprite( from, pos );
		spend( TICK / speed() );
		if (way == null && Dungeon.level instanceof StreetAfterLevel && SoundCloud.hears( this )){
			((StreetAfterLevel) Dungeon.level).heardOne( this );
		}
		return true;
	}

	@Override
	protected boolean cellIsPathable( int cell ) {
		return !StreetAfterLevel.safe( cell ) && super.cellIsPathable( cell );
	}

	//the first sight of them: waits by the lane until the hero comes near it, runs across, and is gone once out of sight
	private boolean runOn(){
		if (!started){
			started = Dungeon.hero != null && Dungeon.level.distance( Dungeon.hero.pos, way[0] ) <= 6;
			if (!started){
				spend( TICK );
				return true;
			}
		}
		while (along < way.length && pos == way[along]) along++;
		if (along < way.length && step( way[along] )) return true;
		if (along >= way.length && !Dungeon.level.heroFOV[pos]){
			//gone: not a kill
			HP = 0;
			Actor.remove( this );
			Dungeon.level.mobs.remove( this );
			sprite.killAndErase();
			return true;
		}
		spend( TICK );
		return true;
	}

	//a shot heard (Tactics.heard), whatever it was doing
	public void hearShot( int at ){
		if (isAlive() && way == null && Dungeon.level instanceof StreetAfterLevel) ((StreetAfterLevel) Dungeon.level).shotHeard( this );
		goTo( at );
		certain = mode == CHASE;
	}

	//after him from here on, and where he is
	public void hunt( int at ){
		goTo( at );
		found = mode == CHASE;
	}

	//no sound of him any more (Hush): it stands and looks about, unless it sees him or knows from a shot where he is
	public void lose(){
		if (!isAlive() || way != null || mode != CHASE || certain || sees( Dungeon.hero )) return;
		found = false;
		mode = LOOKING;
		left = LOOK;
		if (sprite != null && Dungeon.level.heroFOV[pos]) sprite.showLost();
	}

	//in a scene
	public void walkTo( int cell ){
		sprite.move( pos, cell );
		pos = cell;
		sprite.visible = Dungeon.level.heroFOV[cell];
	}

	//the hero's steps and the like
	@Override
	public void hearStep( int cell ) {
		goTo( cell );
	}

	//something landed there (Pebble): only while it has not found the hero
	@Override
	public void hear( int at ) {
		if (!found) goTo( at );
	}

	//it goes to look at that cell
	private void goTo( int at ){
		if (!isAlive() || way != null || sees( Dungeon.hero )) return;
		int to = at;
		if (!Dungeon.level.passable[to]){
			for (int n : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[at + n]) to = at + n;
		}
		if (StreetAfterLevel.safe( to )) return;
		if (mode != CHASE && sprite != null){
			sprite.turnTo( pos, to );
			if (Dungeon.level.heroFOV[pos]) sprite.showInvestigate();
		}
		mode = CHASE;
		lastKnown = to;
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		if (src instanceof TestGun) shotBy();
		else if (src instanceof Raider) drawnBy( (Raider) src );
	}

	//hit by the hero (in the head: HeadWound): wherever he is, it knows. The one running past turns on him
	public void shotBy(){
		if (!isAlive() || Dungeon.hero == null) return;
		if (way != null){
			way = null;
			post = pos;
		}
		//out of nowhere, without a sound (Hush)
		if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush.on() && !sees( Dungeon.hero )){
			mode = CHASE;
			lose();
			return;
		}
		goTo( Dungeon.hero.pos );
		if (mode == CHASE) found = true;
	}

	private static final String CLOTHES = "clothes", MODE = "mode", POST_AT = "post", WALK_TO = "walk_to", OUT = "going_out",
			KNOWN = "last_known", LEFT = "left", WAY = "way", ALONG = "along", STARTED = "started", FOUND = "found", CERTAIN = "certain";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( CLOTHES, clothes );
		bundle.put( MODE, mode );
		bundle.put( POST_AT, post );
		bundle.put( WALK_TO, walkTo );
		bundle.put( OUT, goingOut );
		bundle.put( KNOWN, lastKnown );
		bundle.put( LEFT, left );
		if (way != null) bundle.put( WAY, way );
		bundle.put( ALONG, along );
		bundle.put( STARTED, started );
		bundle.put( FOUND, found );
		bundle.put( CERTAIN, certain );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		clothes = bundle.getInt( CLOTHES );
		mode = bundle.getInt( MODE );
		post = bundle.getInt( POST_AT );
		walkTo = bundle.getInt( WALK_TO );
		goingOut = bundle.getBoolean( OUT );
		lastKnown = bundle.getInt( KNOWN );
		left = bundle.getInt( LEFT );
		way = bundle.contains( WAY ) ? bundle.getIntArray( WAY ) : null;
		along = bundle.getInt( ALONG );
		started = bundle.getBoolean( STARTED );
		found = bundle.getBoolean( FOUND );
		certain = bundle.getBoolean( CERTAIN );
	}
}
