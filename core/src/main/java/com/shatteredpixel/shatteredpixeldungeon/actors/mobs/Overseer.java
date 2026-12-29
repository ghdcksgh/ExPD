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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.DirtParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.levels.MineFalls;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.OverseerSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.Arrays;

public class Overseer extends Mob implements WarnedCells.Source {

	private static final float DEFENSE = 0.15f;
	//how far from its place it follows
	public static final int LEASH = 15;
	private static final int REACH = 3;
	private static final int WARNING = 2, STUCK = 2, WHISTLE = 3;
	private static final int WHISTLE_HEARD = 20, WHISTLE_BREAKS = 10;
	//this many turns beside it and it swings
	private static final int CROWDED = 3;

	private static final int NONE = 0, SLAM = 1, SWING = 2;

	private int home = -1;
	//the attack on its way: which, the cells it will hit, turns until then, and where it looks
	private int move = NONE;
	private int[] cells = null;
	private int turns = 0;
	private int aim = -1;

	private int stuck = 0;
	private int beside = 0;
	private boolean whistled = false;
	private int whistling = 0;
	private int whistleHP = 0;
	//the attack being dealt right now, for the damage
	private int dealing = NONE;

	{
		spriteClass = OverseerSprite.class;

		HP = HT = 60;
		defenseSkill = 4;

		EXP = 12;
		maxLvl = 14;

		properties.add( Property.MINIBOSS );
		properties.add( Property.INORGANIC );

		WANDERING = new Wandering(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (enemyInFOV && Dungeon.level.distance( home, enemy.pos ) <= LEASH
						&& (justAlerted || Random.Float() < detectionChance( enemy ))) return noticeEnemy();
				enemySeen = false;
				target = home;
				int oldPos = pos;
				if (pos != home && getCloser( home )){
					spend( 1 / speed() );
					return moveSprite( oldPos, pos );
				}
				spend( TICK );
				return true;
			}

			@Override
			protected int randomDestination() {
				return home;
			}
		};

		HUNTING = new Hunting(){
			@Override
			public boolean act( boolean enemyInFOV, boolean justAlerted ) {
				if (stuck > 0){
					stuck--;
					if (stuck == 0) sprite.idle();
					spend( TICK );
					return true;
				}
				if (cells != null){
					if (--turns <= 0) return strike();
					spend( TICK );
					return true;
				}
				if (whistling > 0){
					if (--whistling == 0) call();
					spend( TICK );
					return true;
				}

				if (enemy != null && Dungeon.level.distance( home, pos ) >= LEASH && !canAttack( enemy )){
					sprite.showLost();
					state = WANDERING;
					enemySeen = false;
					target = home;
					spend( TICK );
					return true;
				}

				if (enemyInFOV && !isCharmedBy( enemy )){
					boolean near = Dungeon.level.adjacent( pos, enemy.pos );
					beside = near ? beside + 1 : 0;
					if (!whistled && HP <= HT/2){
						startWhistle();
						return true;
					}
					if (buff( Rest.class ) == null){
						if (near && beside > CROWDED){
							warn( SWING, around() );
							return true;
						}
						int[] ahead = ahead( enemy.pos );
						if (ahead != null && (!near || Random.Int( 2 ) == 0)){
							warn( SLAM, ahead );
							return true;
						}
					}
				} else {
					beside = 0;
				}
				return super.act( enemyInFOV, justAlerted );
			}
		};
		state = WANDERING;
	}

	//between two shown attacks
	public static class Rest extends FlavourBuff {}
	//a knife works only now and then
	public static class KnifeRest extends FlavourBuff {}

	public void guard( int cell ){
		home = cell;
	}

	public int home(){
		return home;
	}

	//--- shown attacks

	private int[] ahead( int to ){
		int w = Dungeon.level.width();
		int dx = to % w - pos % w, dy = to / w - pos / w;
		int n = Math.max( Math.abs( dx ), Math.abs( dy ) );
		if (n == 0 || n > REACH || dx != 0 && dy != 0 && Math.abs( dx ) != Math.abs( dy )) return null;
		int step = Integer.signum( dx ) + w*Integer.signum( dy );
		int[] c = new int[REACH];
		int k = 0;
		for (int i = pos + step; k < REACH && !Dungeon.level.solid[i]; i += step) c[k++] = i;
		return k < n ? null : Arrays.copyOf( c, k );
	}

	private int[] around(){
		int[] c = new int[8];
		int k = 0;
		for (int d : PathFinder.NEIGHBOURS8) if (!Dungeon.level.solid[pos + d]) c[k++] = pos + d;
		return Arrays.copyOf( c, k );
	}

	private void warn( int which, int[] where ){
		enemySeen = true;
		target = aim = enemy.pos;
		move = which;
		turns = WARNING;
		beside = 0;
		cells = where;
		sprite.turnTo( pos, aim );
		sprite.idle();
		if (Dungeon.level.heroFOV[pos]){
			Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 1f, which == SLAM ? 0.8f : 1f );
			Dungeon.hero.interrupt();
		}
		spend( TICK );
	}

	private boolean strike(){
		final int which = move;
		final int[] where = cells;
		cells = null;
		move = NONE;
		Buff.affect( this, Rest.class, 5f );
		spend( TICK );

		if (sprite instanceof OverseerSprite && sprite.parent != null && Dungeon.level.heroFOV[pos]){
			Callback done = new Callback() {
				@Override
				public void call() {
					land( which, where );
					if (which == SLAM) ((OverseerSprite) sprite).landed( aim );
					else               sprite.idle();
					next();
				}
			};
			if (which == SLAM) ((OverseerSprite) sprite).slam( aim, done );
			else               ((OverseerSprite) sprite).spin( done );
			return false;
		}
		land( which, where );
		return true;
	}

	private void land( int which, int[] where ){
		boolean seen = Dungeon.level.heroFOV[pos], hit = false;
		if (which == SLAM && seen){
			Sample.INSTANCE.play( Assets.Sounds.ROCKS, 0.8f, 1.1f );
			PixelScene.shake( 2, 0.3f );
			//most of it flies up where the pickaxe went in, the rest of the ground only shakes
			for (int c : where){
				CellEmitter.get( c ).burst( DirtParticle.CHIPS, 3 );
				CellEmitter.bottom( c ).burst( DirtParticle.HAZE, 4 );
			}
			if (sprite instanceof OverseerSprite) ((OverseerSprite) sprite).dig( aim );
		} else if (seen){
			Sample.INSTANCE.play( Assets.Sounds.MISS, 1f, 0.6f );
		}
		dealing = which;
		for (int c : where){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == this || !ch.isAlive()) continue;
			boolean landed = attack( ch, 1, 0, INFINITE_ACCURACY );
			if (ch.alignment != alignment) hit |= landed;
		}
		dealing = NONE;
		boolean broke = which == SLAM && MineFalls.slammed( this, where );
		if (which == SLAM && (!hit || broke)){
			stuck = STUCK;
			if (seen) sprite.showStatus( CharSprite.WARNING, Messages.get( this, "stuck" ) );
		}
	}

	//--- the whistle

	private void startWhistle(){
		whistled = true;
		whistling = WHISTLE;
		whistleHP = HP;
		sprite.turnTo( pos, enemy.pos );
		sprite.idle();
		if (Dungeon.level.heroFOV[pos]){
			sprite.showStatus( CharSprite.WARNING, Messages.get( this, "whistle" ) );
			GLog.w( Messages.get( this, "whistle_start" ) );
			Dungeon.hero.interrupt();
		}
		Sample.INSTANCE.play( Assets.Sounds.ALERT, 0.6f, 1.6f );
		spend( TICK );
	}

	private void call(){
		sprite.idle();
		Sample.INSTANCE.play( Assets.Sounds.ALERT, 1f, 1.5f );
		GLog.n( Messages.get( this, "whistle_done" ) );
		for (Mob m : Dungeon.level.mobs.toArray( new Mob[0] )){
			if (m != this && m.isAlive() && m.alignment == alignment && Dungeon.level.distance( pos, m.pos ) <= WHISTLE_HEARD) m.beckon( Dungeon.hero.pos );
		}
	}

	@Override
	public void damage( int dmg, Object src ) {
		super.damage( dmg, src );
		if (whistling > 0 && isAlive() && whistleHP - HP > WHISTLE_BREAKS){
			whistling = 0;
			sprite.idle();
			sprite.showStatus( CharSprite.POSITIVE, Messages.get( this, "whistle_broken" ) );
		}
	}

	//--- what it is doing, for the sprite and the marks

	public boolean raising(){
		return cells != null && move == SLAM;
	}

	public boolean winding(){
		return cells != null && move == SWING;
	}

	public boolean isStuck(){
		return stuck > 0;
	}

	public boolean whistling(){
		return whistling > 0;
	}

	public int aim(){
		return aim;
	}

	@Override
	public int[] warnedCells() {
		return cells;
	}

	@Override
	public boolean strongWarning() {
		return true;
	}

	@Override
	public boolean hitsNext() {
		return turns <= 1;
	}

	//---

	@Override
	protected boolean act() {
		if (home == -1) home = pos;
		//scared off or put to sleep: whatever it was doing is over
		if (state != HUNTING && (cells != null || stuck > 0 || whistling > 0)){
			cells = null;
			move = NONE;
			stuck = whistling = 0;
			sprite.idle();
		}
		return super.act();
	}

	//the lift's bell brings it back there from wherever it is
	public void hearBell( int cell ){
		notice();
		if (state == HUNTING || state == FLEEING) return;
		state = HUNTING;
		target = cell;
	}

	//nothing calls it away from the lift
	@Override
	public void beckon( int cell ) {
		if (state != HUNTING) notice();
	}

	@Override
	public int damageRoll() {
		switch (dealing){
			case SLAM:  return Random.NormalIntRange( 10, 15 );
			case SWING: return Random.NormalIntRange( 6, 10 );
			default:    return Random.NormalIntRange( 4, 8 );
		}
	}

	@Override
	public int attackSkill( Char target ) {
		return 13;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return stuck > 0 ? 0 : super.defenseSkill( enemy );
	}

	@Override
	public int defenseProc( Char enemy, int damage ) {
		if (cells != null && enemy instanceof Hero && ((Hero) enemy).belongings.attackingWeapon() instanceof ThrowingKnife
				&& buff( KnifeRest.class ) == null){
			turns++;
			Buff.affect( this, KnifeRest.class, 10f );
			sprite.showStatus( CharSprite.POSITIVE, Messages.get( this, "delayed" ) );
		}
		return EmptyClothes.lowered( super.defenseProc( enemy, damage ), DEFENSE );
	}

	private static final String HOME = "home", MOVE = "shown_move", CELLS = "shown_cells", TURNS = "shown_turns", AIM = "aim",
			IN_GROUND = "stuck", BESIDE = "beside", WHISTLED = "whistled", BLOWING = "whistling", BLOWING_HP = "whistle_hp";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( HOME, home );
		if (cells != null){
			bundle.put( CELLS, cells );
			bundle.put( MOVE, move );
			bundle.put( TURNS, turns );
		}
		bundle.put( AIM, aim );
		bundle.put( IN_GROUND, stuck );
		bundle.put( BESIDE, beside );
		bundle.put( WHISTLED, whistled );
		bundle.put( BLOWING, whistling );
		bundle.put( BLOWING_HP, whistleHP );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		home = bundle.getInt( HOME );
		if (bundle.contains( CELLS )){
			cells = bundle.getIntArray( CELLS );
			move = bundle.getInt( MOVE );
			turns = bundle.getInt( TURNS );
		}
		aim = bundle.getInt( AIM );
		stuck = bundle.getInt( IN_GROUND );
		beside = bundle.getInt( BESIDE );
		whistled = bundle.getBoolean( WHISTLED );
		whistling = bundle.getInt( BLOWING );
		whistleHP = bundle.getInt( BLOWING_HP );
	}
}
