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
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hush;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mutant;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.P365;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.BacklaneLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ShelterPersonSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGuide;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class BacklaneStory extends ShelterPlay {

	public enum Part { MEET, AGAIN, LEAVE, END }

	private static final String MAN = BacklaneLevel.MAN;
	private static final int FRAMES = 40;

	private final BacklaneLevel level;
	private final Part part;

	public BacklaneStory( BacklaneLevel level, Part part ){
		super( level );
		this.level = level;
		this.part = part;
	}

	@Override
	protected Class<?> texts() {
		return BacklaneLevel.class;
	}

	//--- what goes on while they speak

	private interface Going { boolean done(); }
	private final ArrayList<Going> going = new ArrayList<>();

	@Override
	public void update() {
		if (Dungeon.hero != null && Dungeon.hero.sprite != null)
			for (Going g : going.toArray( new Going[0] )) if (g.done()) going.remove( g );
		super.update();
	}

	private void allThere(){
		until( going::isEmpty );
	}

	//along the alley, the man a step behind (he does not trust him yet: AlleyStory), and beside him where they stop: first while they speak, then on to
	// the corner without a word
	private static final int TALKED = 25;

	private class March implements Going {
		private final ArrayList<Integer> way = new ArrayList<>();
		private final int beside;
		private int h = 1, m = 0;

		March( boolean on ){
			if (!on){
				for (int x = 4; x <= 13; x++) way.add( BacklaneLevel.cellOf( x, 22 ) );
				for (int y = 21; y >= 13; y--) way.add( BacklaneLevel.cellOf( 14, y ) );
				way.add( BacklaneLevel.cellOf( 15, 12 ) );
				for (int x = 16; x <= TALKED; x++) way.add( BacklaneLevel.cellOf( x, 11 ) );
				beside = BacklaneLevel.cellOf( TALKED, 12 );
			} else {
				way.add( BacklaneLevel.cellOf( TALKED, 12 ) );
				for (int c = BacklaneLevel.cellOf( TALKED, 11 ); c <= BacklaneLevel.CORNER; c++) way.add( c );
				beside = BacklaneLevel.BY_CORNER;
			}
		}

		@Override
		public boolean done() {
			Hero hero = Dungeon.hero;
			ShelterPerson man = person( MAN );
			if (man == null || man.sprite == null) return true;
			if (h + 1 < way.size() && hero.pos == way.get( h + 1 )) h++;
			boolean last = h == way.size() - 1;
			if (!last && hero.ready && !hero.sprite.isMoving && h - m <= 2 && hero.handle( way.get( h + 1 ) )) hero.next();
			if (!man.sprite.isMoving){
				if (m < h - 1) man.stepTo( way.get( ++m ) );
				else if (last && man.pos != beside) man.stepTo( beside );
				else if (last){
					man.sprite.idle();
					return true;
				}
			}
			return false;
		}
	}

	//the first, round the corner and right before them
	private Mutant first = null;

	private class Springs implements Going {
		private final int[] way = BacklaneLevel.WAYS[0];
		private int k = 1;

		Springs(){
			first = level.comes( 0 );
		}

		@Override
		public boolean done() {
			if (first.sprite == null) return true;
			if (first.sprite.isMoving) return false;
			if (k * 2 >= way.length){
				first.sprite.idle();
				first.sprite.turnTo( first.pos, Dungeon.hero.pos );
				return true;
			}
			first.walkTo( BacklaneLevel.cellOf( way[k * 2], way[k * 2 + 1] ) );
			k++;
			return false;
		}
	}

	//a shot right in its ears: it starts back a cell
	private void recoils(){
		if (first == null || first.sprite == null) return;
		int back = first.pos + 1;
		first.sprite.jump( first.pos, back, 4, 0.2f, null );
		first.sprite.turnTo( back, Dungeon.hero.pos );
		first.pos = back;
	}

	//both away from it, as far as they have to be when it is the player's turn
	private class BackOff implements Going {
		private float t = 0;

		@Override
		public boolean done() {
			t += Game.elapsed;
			Hero hero = Dungeon.hero;
			ShelterPerson man = person( MAN );
			if (man == null || man.sprite == null || t > 5) return true;
			if (hero.pos != BacklaneLevel.HERE && hero.ready && !hero.sprite.isMoving && hero.handle( BacklaneLevel.HERE )) hero.next();
			if (!man.sprite.isMoving && man.pos > BacklaneLevel.BESIDE) man.stepTo( man.pos - 1 );
			if (hero.pos != BacklaneLevel.HERE || hero.sprite.isMoving || man.pos != BacklaneLevel.BESIDE || man.sprite.isMoving) return false;
			man.sprite.idle();
			man.sprite.turnTo( man.pos, first.pos );
			hero.sprite.turnTo( hero.pos, first.pos );
			return true;
		}
	}

	//one of the others, along its way but for the last step (Omen)
	private class Comes implements Going {
		private final int[] way;
		private final Mutant one;
		private int k = 1;

		Comes( int i ){
			way = BacklaneLevel.WAYS[i];
			one = level.comes( i );
		}

		@Override
		public boolean done() {
			if (one.sprite == null) return true;
			if (one.sprite.isMoving) return false;
			if (k * 2 >= way.length - 2){
				one.sprite.idle();
				one.sprite.turnTo( one.pos, Dungeon.hero.pos );
				return true;
			}
			one.walkTo( BacklaneLevel.cellOf( way[k * 2], way[k * 2 + 1] ) );
			k++;
			return false;
		}
	}

	//he does not even aim: two rounds, one right after the other
	private class Shots implements Going {
		private float t = 0;
		private int n = 0;

		@Override
		public boolean done() {
			t += Game.elapsed;
			if (n == 0 && t > 0.1f){
				n++;
				misses( 36, 13 );
				recoils();
			} else if (n == 1 && t > 0.55f){
				n++;
				misses( 41, 12.2f );
			}
			return t > 1.2f;
		}
	}

	private class Doubts implements Going {
		private float t = 0;
		private boolean out = false;

		@Override
		public boolean done() {
			t += Game.elapsed;
			if (!out){
				out = true;
				man().aim( true );
			}
			if (t < 0.7f) return false;
			man().aim( false );
			return true;
		}
	}

	//the man holds the pistol out, he reaches for it and has it
	private class HandOver implements Going {
		private float t = 0;
		private int n = 0;

		@Override
		public boolean done() {
			t += Game.elapsed;
			HeroSprite his = (HeroSprite) Dungeon.hero.sprite;
			if (n == 0 && t > 0.5f){
				n++;
				his.reach( true );
			} else if (n == 1 && t > 1.1f){
				n++;
				man().taken();
				level.handOver( Dungeon.hero );
			} else if (n == 2 && t > 1.7f){
				his.reach( false );
				man().aim( false );
				return true;
			}
			return false;
		}
	}

	//before it comes over him: the three take another step, and their steps are heard less and less
	private class Omen implements Going {
		private static final float EACH = 0.65f, LONG = 2.3f;
		private float t = 0;
		private int n = 0;

		@Override
		public boolean done() {
			t += Game.elapsed;
			Sample.muffle = Math.max( 0.1f, 1 - t / LONG );
			ArrayList<Mutant> three = level.mutants();
			if (n < 2 * three.size() && t > 0.15f + EACH * (n / 2) + 0.2f * (n % 2)){
				Mutant m = three.get( n / 2 );
				if (n % 2 == 0){
					//(each to the place it stands at when it is the player's turn, the one beside it)
					for (int to : BacklaneLevel.STAND) if (m.pos != to && level.adjacent( m.pos, to )){
						m.walkTo( to );
						break;
					}
				}
				TestGun.playAt( com.shatteredpixel.shatteredpixeldungeon.levels.Level.stepOn( Assets.Sounds.STEP_CONCRETE ), m.pos, 0.9f, TestGun.LOUD_FALL, 0.85f );
				n++;
			}
			if (t < LONG) return false;
			for (Mutant m : three){
				m.sprite.idle();
				m.sprite.turnTo( m.pos, Dungeon.hero.pos );
			}
			return true;
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		Sample.muffle = 1;
		if (Dungeon.hero != null && Dungeon.hero.sprite != null) {
			((HeroSprite) Dungeon.hero.sprite).reach( false );
			((HeroSprite) Dungeon.hero.sprite).stare( false );
		}
	}

	private void look( float x, float y, float speed ){
		act( () -> Camera.main.panTo( new PointF( (x + 0.5f) * 16, (y + 0.5f) * 16 ), speed ) );
	}

	private void lookBack(){
		act( () -> Camera.main.panFollow( Dungeon.hero.sprite, 5f ) );
	}

	private ShelterPersonSprite man(){
		ShelterPerson man = person( MAN );
		return man == null ? null : (ShelterPersonSprite) man.sprite;
	}

	//he has never fired before: it goes past, into whatever is behind
	private void misses( float x, float y ){
		ShelterPerson man = person( MAN );
		if (man == null) return;
		int w = level.width();
		int cell = TestGun.fly( man.pos, x, y, man );
		PointF end = new PointF( TestGun.flyX, TestGun.flyY );
		PointF[] path = TestGun.path( man, man.pos, new PointF( x, y ), end, cell );
		TestGun.showRound( man, null, man.pos, path[0], path[1], true );
		man().fired();
		int at = Dungeon.hero.pos;
		new P365().playEnemyShot( true, new PointF( man.pos % w - at % w, man.pos / w - at / w ) );
		TestGun.playStopped( cell, new PointF( cell % w - at % w, cell / w - at / w ) );
		PixelScene.shake( 1, 0.12f );
	}

	private void hush( boolean on ){
		if (!on) Sample.muffle = 1;
		Buff.affect( Dungeon.hero, Hush.class ).inScene( on );
		for (Mutant m : level.mutants()){
			m.sprite.hideInvestigate();
			m.sprite.hideLost();
			if (on) m.sprite.showLost();
			else m.sprite.showInvestigate();
			m.sprite.turnTo( m.pos, on ? 2 * m.pos - Dungeon.hero.pos : Dungeon.hero.pos );
		}
	}

	@Override
	protected void script() {
		switch (part){
			case MEET:
				dark();
				act( level::begins );
				page( "long_way" );
				pause( 0.4f );
				act( () -> going.add( new March( false ) ) );
				fade( false );
				say( null, "where_to" );
				say( MAN, "that_much" );
				say( null, "others" );
				say( MAN, "first_see" );
				allThere();
				pause( 0.2f );
				act( () -> going.add( new March( true ) ) );
				allThere();
				act( () -> going.add( new Springs() ) );
				until( () -> first.pos % level.width() == 33 && first.pos / level.width() == 11 || first.pos == BacklaneLevel.STAND[0] );
				act( () -> {
					person( MAN ).startleTo( BacklaneLevel.BY_CORNER - 1, BacklaneLevel.STAND[0] );
					Dungeon.hero.sprite.turnTo( Dungeon.hero.pos, BacklaneLevel.STAND[0] );
					Dungeon.hero.sprite.showAlert();
				} );
				pause( 0.35f );
				act( () -> {
					man().aim( true );
					man().keep( true );
					man().tremble( 1 );
					going.add( new Shots() );
				} );
				say( MAN, "keep_away" );
				allThere();
				act( () -> {
					going.add( new BackOff() );
					man().hideAlert();
					Dungeon.hero.sprite.hideAlert();
					man().aim( false );
					man().tremble( BacklaneLevel.SHAKES );
					going.add( new Comes( 1 ) );
					going.add( new Comes( 2 ) );
				} );
				say( null, "stop" );
				until( () -> Dungeon.hero.pos == BacklaneLevel.HERE );
				look( 24, 11, 5f );
				say( MAN, "behind" );
				allThere();
				lookBack();
				act( () -> ((HeroSprite) Dungeon.hero.sprite).stare( true ) );
				say( null, "give_me" );
				//he comes up to him with it
				walk( MAN, 26, 11 );
				act( () -> {
					man().turnTo( person( MAN ).pos, Dungeon.hero.pos );
					Dungeon.hero.sprite.turnTo( Dungeon.hero.pos, person( MAN ).pos );
					going.add( new Doubts() );
				} );
				allThere();
				pause( 0.2f );
				say( MAN, "why_trust" );
				say( null, "or_die" );
				pause( 0.5f );
				act( () -> {
					man().aim( true );
					going.add( new HandOver() );
				} );
				say( MAN, "take_it" );
				allThere();
				pause( 0.2f );
				act( () -> ((HeroSprite) Dungeon.hero.sprite).stare( false ) );
				walk( MAN, 27, 12 );
				act( () -> going.add( new Omen() ) );
				think( "omen" );
				allThere();
				sayLost( null, "cover_back", () -> hush( true ) );
				think( "no_sound" );
				look( 31, 11, 4f );
				pause( 1f );
				lookBack();
				pause( 0.3f );
				act( () -> hush( false ) );
				pause( 0.5f );
				say( MAN, "your_doing" );
				say( null, "did_what" );
				say( MAN, "once_more" );
				act( () -> { for (Mutant m : level.mutants()) m.sprite.hideInvestigate(); } );
				break;
			case AGAIN:
				think( "again" );
				break;
			case LEAVE:
				act( () -> hush( false ) );
				pause( 0.4f );
				say( MAN, level.firedQuietly() ? "shots_too" : "learned_fast" );
				say( null, "dont_know" );
				//out of it: it leaves him little by little
				act( () -> { if (man() != null) man().tremble( BacklaneLevel.SHAKES / 2 ); } );
				say( MAN, "changed_mind" );
				say( null, "trusted" );
				act( () -> { if (man() != null) man().tremble( 0 ); } );
				say( MAN, "saved_me" );
				goOn();
				fade( true );
				break;
			case END:
				dark();
				break;
		}
	}

	//the man first, out of the alley in the east; the hero behind him
	private void goOn(){
		act( () -> going.add( new Going() {
			private static final int OUT = 45;
			private float t = 0;
			@Override
			public boolean done() {
				t += Game.elapsed;
				ShelterPerson man = person( MAN );
				if (man == null || man.sprite == null || t > 4) return true;
				if (man.sprite.isMoving) return false;
				int w = level.width();
				if (man.pos % w >= OUT){
					goesOut( MAN );
					return true;
				}
				int to = man.pos + 1;
				if (to == Dungeon.hero.pos) to += man.pos / w == 11 ? w : -w;
				man.stepTo( to );
				return false;
			}
		} ) );
		allThere();
		walk( 44, 12 );
	}

	@Override
	protected void played() {
		switch (part){
			case MEET:
				level.fights();
				GLog.i( Messages.get( BacklaneLevel.class, "goal" ) );
			case AGAIN:
				Game.scene().add( new InputHold() );
				WndGuide.again( "hush" );
				WndGuide.after( "hush", FRAMES );
				break;
			case LEAVE: case END:
				level.onward();
				break;
		}
	}
}
