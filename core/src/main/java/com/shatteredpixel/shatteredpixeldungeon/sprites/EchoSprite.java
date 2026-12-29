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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Echo;
import com.shatteredpixel.shatteredpixeldungeon.effects.EchoArt;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;

//Extract Pixel Dungeon: the frames are painted by EchoArt from the sheet of whoever hit it. The rules only say whose outline it has and
// what it holds; this looks at that each frame and changes by itself
public class EchoSprite extends LightSprite {

	private static final float LUNGE = 0.2f;

	private String sheet = null;
	private int row = 0;
	private boolean holds = false;

	private Animation morph;
	private float lunge = 0;
	//a blow that waits until it has changed, or -1
	private int blow = -1;

	public EchoSprite() {
		super();
		//a hazy echo looks the same whatever the sheet
		take( Assets.Sprites.WARRIOR, 0 );
		choose();
		shadowWidth = 0.45f;
		shadowHeight = 0.2f;
		play( idle );
	}

	private void take( String sheet, int row ){
		texture( EchoArt.sheet( sheet, row ) );
		width = EchoArt.W;
		height = EchoArt.H;
	}

	private Animation film( int fps, boolean loops, int... f ){
		TextureFilm frames = new TextureFilm( texture, EchoArt.W, EchoArt.H );
		Animation a = new Animation( fps, loops );
		Object[] keys = new Object[f.length];
		for (int i = 0; i < f.length; i++) keys[i] = f[i];
		a.frames( frames, keys );
		return a;
	}

	private void choose(){
		if (sheet == null){
			idle = film( 4, true, 0, 1, 2, 3 );
			run = film( 8, true, 0, 1, 2, 3 );
			attack = film( 12, false, 0, 1, 2 );
			die = film( 8, false, 32, 33, 34 );
		} else {
			int h = holds ? 11 : 0;
			idle = film( 2, true, 10+h, 10+h, 10+h, 11+h );
			run = film( 20, true, 12+h, 13+h, 14+h, 15+h, 16+h, 17+h );
			attack = film( 15, false, 18+h, 19+h, 20+h );
			die = film( 8, false, 35, 36, 37 );
		}
		morph = film( 14, false, 4, 5, 6, 7, 8, 9 );
	}

	private void look( boolean show ){
		if (!(ch instanceof Echo) || !ch.isAlive()) return;
		//the rules wait for the end of a blow: cutting it short would stop the whole game
		if (curAnim == attack && !curAnim.looped && !finished) return;
		Echo e = (Echo) ch;
		boolean changes = e.sheet() != null && (!e.sheet().equals( sheet ) || e.row() != row);
		if (!changes && holds == e.held() > 0) return;
		boolean standing = curAnim == idle || curAnim == morph;
		boolean morphing = curAnim == morph && !changes;
		holds = e.held() > 0;
		if (changes){
			sheet = e.sheet();
			row = e.row();
			take( sheet, row );
		}
		choose();
		if (changes && show) play( morph );
		else if (changes || standing && !morphing) idle();
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		look( false );
	}

	//it strikes back in the very turn it was hit: first the change, then the blow
	@Override
	public synchronized void attack( int cell ) {
		blow = cell;
	}

	@Override
	public synchronized void update() {
		look( true );
		if (blow != -1 && curAnim != morph){
			int cell = blow;
			blow = -1;
			super.attack( cell );
		}
		if (lunge > 0) lunge -= Game.elapsed;
		super.update();
	}

	@Override
	public synchronized void play( Animation anim ) {
		super.play( anim );
		if (anim == attack) lunge = LUNGE;
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		super.onComplete( anim );
		if (anim == morph) idle();
	}

	//it leans into its blows
	@Override
	public void draw() {
		float was = x;
		if (lunge > 0) x += Math.round( 4 * Math.sin( Math.PI * lunge / LUNGE ) ) * (flipHorizontal ? -1 : 1);
		super.draw();
		x = was;
	}

	@Override
	public float bodyX() {
		return x + 9;
	}

	@Override
	public float bodyY() {
		return y + 5;
	}

	@Override
	public float bodyWidth() {
		return 12;
	}
}
