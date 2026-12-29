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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.AlleyLevel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGuide;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;

public class AlleyStory extends ShelterPlay {

	public enum Part { COME, CAUGHT, MEET, END }

	private static final String MAN = AlleyLevel.MAN, SOLDIER = ShelterPerson.SOLDIER;

	private final AlleyLevel level;
	private final Part part;

	public AlleyStory( AlleyLevel level, Part part ){
		super( level );
		this.level = level;
		this.part = part;
	}

	@Override
	protected Class<?> texts() {
		return AlleyLevel.class;
	}

	@Override
	protected void script() {
		switch (part){
			case COME:
				dark();
				pause( 0.4f );
				fade( false );
				think( "steps" );
				look( 22, 8, 4f );
				think( "wall" );
				act( () -> Camera.main.panFollow( Dungeon.hero.sprite, 5f ) );
				pause( 0.4f );
				break;
			case CAUGHT:
				say( SOLDIER, "halt" );
				fade( true );
				act( level::again );
				pause( 0.3f );
				fade( false );
				think( "again" );
				break;
			case MEET:
				act( level::somebody );
				pause( 0.25f );
				startled();
				say( MAN, "quiet" );
				//the soldier looks up and down the lane, and goes back in
				act( level::soldierOut );
				look( 17, 8, 4f );
				walk( SOLDIER, 9, 8, 10, 7, 11, 7, 12, 7, 13, 7, 14, 7, 15, 7, 16, 7, 17, 7, 18, 7, 19, 7 );
				pause( 0.9f );
				walk( SOLDIER, 18, 7, 17, 7, 16, 7, 15, 7, 14, 7, 13, 7, 12, 7, 11, 7, 10, 7, 9, 8, 8, 9, 8, 10 );
				act( level::soldierBack );
				act( () -> Camera.main.panFollow( Dungeon.hero.sprite, 5f ) );
				pause( 0.3f );
				say( MAN, "who" );
				think( "gun" );
				say( null, "not_them" );
				say( MAN, "hiding" );
				say( null, "you_first" );
				say( MAN, "followed" );
				think( "shows" );
				say( MAN, "certificate" );
				say( null, "refused" );
				say( MAN, "worked" );
				say( null, "so_you" );
				say( MAN, "ran" );
				say( null, "what_became" );
				say( MAN, "not_here" );
				say( null, "how" );
				say( MAN, "ahead" );
				leave();
				break;
			case END:
				//(saved when there was nothing beyond it yet)
				dark();
				break;
		}
	}

	private void startled(){
		act( () -> {
			ShelterPerson man = person( MAN );
			Hero hero = Dungeon.hero;
			if (man == null || man.sprite == null) return;
			man.sprite.turnTo( man.pos, hero.pos );
			hero.sprite.turnTo( hero.pos, man.pos );
			start( man.sprite, man.pos );
			start( hero.sprite, hero.pos );
		} );
		pause( 1.1f );
		act( () -> {
			ShelterPerson man = person( MAN );
			if (man != null && man.sprite != null) man.sprite.hideAlert();
			Dungeon.hero.sprite.hideAlert();
		} );
		pause( 0.2f );
	}

	private static void start( CharSprite who, int cell ){
		who.showAlert();
		who.jump( cell, cell, 4, 0.2f, null );
	}

	private void look( int x, int y, float speed ){
		act( () -> Camera.main.panTo( new PointF( (x + 0.5f) * 16, (y + 0.5f) * 16 ), speed ) );
	}

	//he goes over the wall first, the other behind him
	private void leave(){
		//(they cannot stand in each other's way: whichever side the man is on, he comes to the wall when the hero is over it)
		walk( 22, 10 );
		act( () -> Dungeon.hero.climb( 22 + level.width() * 9 ) );
		until( () -> Dungeon.hero.pos == 22 + level.width() * 8 && Dungeon.hero.ready && !Dungeon.hero.sprite.isMoving );
		walk( 24, 7 );
		walkMan();
		walk( 26, 7 );
		walk( MAN, 23, 8, 24, 7 );
		fade( true );
		act( level::left );
	}

	private void walkMan(){
		beats.add( new Beat() {
			private int k = 0;
			@Override public void start() {}
			@Override public boolean over( float t ) {
				ShelterPerson man = person( MAN );
				if (man == null || man.sprite == null || t > 6) return true;
				if (man.sprite.isMoving) return false;
				int w = level.width();
				switch (k++){
					case 0: man.stepTo( (man.pos % w < 22 ? 21 : 23) + w * 11 ); return false;
					case 1: man.stepTo( 22 + w * 10 ); return false;
					case 2: man.climbTo( 22 + w * 8 ); return false;
					default: return true;
				}
			}
		} );
	}

	@Override
	protected void played() {
		switch (part){
			case COME:
				level.hides();
				WndGuide.after( "climb", 30 );
				break;
			case MEET: case END:
				level.onward();
				break;
		}
	}
}
