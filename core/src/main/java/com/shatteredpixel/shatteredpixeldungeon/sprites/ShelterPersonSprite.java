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
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

//Extract Pixel Dungeon: the people in the shelter, one sheet each (sprites/shelter/<who>.png), painted by art/tools/ShelterPeople.java over
// the heroes' sheets, so the frames are the heroes'. The soldiers in there are the ones from the street (sprites/soldier.png)
public class ShelterPersonSprite extends MobSprite {

	public static String sheet( String who ){
		return who.equals( ShelterPerson.SOLDIER ) ? "sprites/soldier.png" : "sprites/shelter/" + who + ".png";
	}

	public ShelterPersonSprite() {
		this( ShelterPerson.SOLDIER, false );
	}

	public ShelterPersonSprite( String who, boolean atDesk ) {
		super();

		texture( sheet( who ) );
		TextureFilm frames = new TextureFilm( texture, 12, 15 );

		idle = new Animation( 1, true );
		idle.frames( frames, 0, 0, 0, 1, 0, 0, 1, 1 );

		run = new Animation( 20, true );
		run.frames( frames, 2, 3, 4, 5, 6, 7 );

		attack = new Animation( 15, false );
		attack.frames( frames, 13, 14, 15, 0 );

		die = new Animation( 20, false );
		die.frames( frames, 8, 9, 10, 11, 12, 11 );

		//behind a desk he stands close up to it, his feet at its edge and not on it
		if (atDesk) perspectiveRaise = 1 / 16f;

		play( idle );
		//each at a moment of his own, or the whole hall would turn their heads as one
		curFrame = Random.Int( idle.frames.length );
		frameTimer = Random.Float( idle.delay );
		frame( idle.frames[curFrame] );
	}

	//a pistol held out before him, only while he aims (the pictures and the places of the hand are the heroes': HeroSprite)
	private Animation aimed, kick;
	private Image gun, flash;
	//his arm still out, the pistol taken from it
	private boolean empty = false;
	//he keeps it in his hand when he lowers it, until it is taken from him or he puts it away
	private boolean keeps = false;
	//how much he shakes, 0 to 1: his body a little, the pistol in his hand more (BacklaneStory)
	private float trembles = 0;

	public void taken(){
		empty = true;
		keeps = false;
	}

	public void keep( boolean inHand ){
		keeps = inHand;
	}

	public void tremble( float much ){
		trembles = much;
	}

	//from side to side and never quite even: 20 times a second, half a pixel
	private static final int[] SHAKE = { 1, 0, -1, 1, -1, 0, 1, -1, 0, -1, 1, 0, -1 };

	private float shake( int from ){
		return trembles * 0.5f * SHAKE[((int) (Game.timeTotal * 20) + from) % SHAKE.length];
	}

	public void aim( boolean up ){
		if (gun == null){
			TextureFilm frames = new TextureFilm( texture, 12, 15 );
			aimed = new Animation( 1, true );
			aimed.frames( frames, 14 );
			kick = new Animation( 14, false );
			kick.frames( frames, 15, 14 );
			gun = new Image( Assets.Sprites.GUNS_HELD, 0, 0, 4, 4 );
			flash = new Image( Assets.Sprites.GUNS_HELD, 8, 0, 2, 3 );
		}
		empty = false;
		play( up ? aimed : idle );
	}

	public void fired(){
		if (kick != null) play( kick, true );
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		if (anim == kick && kick != null) play( aimed );
		else super.onComplete( anim );
	}

	@Override
	public void draw() {
		float still = x;
		x += shake( 0 );
		super.draw();
		if (gun != null && !empty){
			float hand = trembles == 0 ? 0 : 1.4f * shake( 5 );
			if (curAnim == aimed || curAnim == kick){
				boolean back = curAnim == kick && curFrame == 0;
				over( gun, 11, (back ? 7 : 8) + hand );
				if (back) over( flash, 15, 6 + hand );
			} else if (keeps) over( gun, 10, 9 + hand );
		}
		x = still;
	}

	private void over( Image what, int px, float py ){
		what.flipHorizontal = flipHorizontal;
		what.frame( what.frame() );
		what.x = flipHorizontal ? x + width - px - what.width : x + px;
		what.y = y + py;
		what.camera = camera();
		what.draw();
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		renderShadow = false;
	}
}
