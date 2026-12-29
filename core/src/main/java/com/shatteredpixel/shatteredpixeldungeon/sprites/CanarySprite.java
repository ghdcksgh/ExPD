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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.VeinLevel;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Canary;
import com.shatteredpixel.shatteredpixeldungeon.effects.BirdFlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.StuckFeathers;
import com.shatteredpixel.shatteredpixeldungeon.effects.WarnedCells;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.PosTweener;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class CanarySprite extends MobSprite {

	public static final int W = 120, H = 116, BELOW = 16;
	//numbers of frames, as in ORDER of canary_export.html
	private static final int SHADOW = 60;

	private final Animation run2, swing, rise, hold, aim, dive, crash, flail, release, getUp, birth;
	private final Animation[] charge = new Animation[5], lying = new Animation[4];
	private final Image shadow;
	private TextureFilm film;

	//scattered into birds: nothing of the body is drawn
	private boolean gone = false;
	private BirdFlock flock;

	public CanarySprite() {
		super();

		texture( Assets.Sprites.CANARY );
		film = new TextureFilm( texture, W, H );

		idle = new Animation( 10, true );
		idle.frames( film, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 );
		run = run2 = new Animation( 14, true );
		run2.frames( film, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 );

		swing = new Animation( 10, false );
		swing.frames( film, 13, 14, 13, 15, 16, 15, 16 );
		attack = swing;

		rise = new Animation( 8, false );
		rise.frames( film, 17, 18, 19, 18, 19, 18 );
		hold = new Animation( 4, true );
		hold.frames( film, 18, 19 );

		aim = new Animation( 6, true );
		aim.frames( film, 13, 14 );
		dive = new Animation( 10, false );
		dive.frames( film, 20, 21, 22 );
		crash = new Animation( 10, false );
		crash.frames( film, 23, 24, 25, 26, 25, 26 );
		flail = new Animation( 5, true );
		flail.frames( film, 28, 28, 29, 27, 27, 29, 28, 28, 28, 29 );

		charge[0] = new Animation( 3, true );
		charge[0].frames( film, 30, 31, 32, 31 );
		for (int i = 1; i <= 4; i++){
			charge[i] = new Animation( 3, true );
			charge[i].frames( film, 47 + i, 51 + i );
		}
		release = new Animation( 8, false );
		release.frames( film, 59, 18, 19, 18, 19, 47, 33, 34, 35 );
		//dark first, the light comes back
		int[][] lie = { {41, 42}, {39, 40}, {37, 38}, {35, 36} };
		for (int i = 0; i < 4; i++){
			lying[i] = new Animation( 2, true );
			lying[i].frames( film, lie[i][0], lie[i][1] );
		}
		getUp = new Animation( 8, false );
		getUp.frames( film, 43, 44, 45, 46, 13, 15 );
		birth = new Animation( 6, false );
		birth.frames( film, 59, 59, 17, 18, 19, 18, 19, 18, 56, 57, 58 );

		die = new Animation( 6, false );
		die.frames( film, 18, 18 );

		shadow = new Image( texture );
		shadow.frame( film.get( SHADOW ) );

		play( idle );
	}

	@Override
	public void link( Char ch ) {
		super.link( ch );
		renderShadow = false;
		WarnedCells.of( ch );
		StuckFeathers.of( (Canary) ch );
		Canary c = (Canary) ch;
		if (c.isGone()) scatterHere();
		else idle();
		c.spriteReady();
	}

	@Override
	public PointF worldToCamera( int cell ) {
		return super.worldToCamera( cell ).offset( 0, BELOW );
	}

	//the middle of its body
	public PointF body(){
		return new PointF( x + W/2f, y + (lowNow() ? 88 : 62) );
	}

	private boolean lowNow(){
		return ch instanceof Canary && !((Canary) ch).aloft();
	}

	public static PointF body( int cell ){
		int w = Dungeon.level.width();
		return new PointF( (cell % w + 0.5f) * DungeonTilemap.SIZE, (cell / w + 1) * DungeonTilemap.SIZE - 6 - 40 );
	}

	//--- what it does between moves follows the rules' state

	@Override
	public void idle() {
		if (!(ch instanceof Canary)){
			super.idle();
			return;
		}
		//a move that plays once is never cut off: the rules may be waiting for its end (the small feathers), and it ends in idle()
		if (playingOnce()) return;
		Canary c = (Canary) ch;
		if (c.down() > 0){
			if (c.flailing()) play( flail );
			else play( lying[Math.min( 3, (c.down() + 1) / 2 )] );
		} else if (c.charging() > 0){
			play( charge[Math.max( 0, Math.min( 4, 5 - c.charging() ) )] );
		} else if (c.raining()){
			play( hold );
		} else if (c.aiming()){
			play( aim );
		} else {
			play( idle );
		}
	}

	private boolean playingOnce(){
		return !finished && (curAnim == swing || curAnim == rise || curAnim == crash || curAnim == release || curAnim == getUp || curAnim == birth || curAnim == dive);
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		if (anim == die){
			BirdFlock.away( body(), 26, () -> {
				//the way out opens only after they are gone
				if (Dungeon.level instanceof VeinLevel) ((VeinLevel) Dungeon.level).scattered();
			} );
			killAndErase();
			return;
		}
		if (animCallback == null && (anim == crash || anim == release || anim == getUp || anim == birth || anim == rise || anim == dive)){
			idle();
			return;
		}
		if (anim == swing && animCallback == null){
			idle();
			quills( ch instanceof Canary ? ((Canary) ch).shotAt() : -1 );
			return;
		}
		super.onComplete( anim );
	}

	//--- moves

	public void rise( Callback launched ){
		animCallback = launched;
		play( rise );
	}

	public void crash(){
		play( crash );
	}

	public void release( Callback done ){
		animCallback = done;
		play( release );
	}

	public void getUp(){
		play( getUp );
	}

	public void born(){
		play( birth );
	}

	//flies to another cell in a given time, playing what fits; done may be null
	public void flyTo( int cell, float time, boolean diving, Callback done ){
		PointF to = worldToCamera( cell );
		turnTo( ch.pos, cell );
		if (Math.abs( to.x - x ) > 1) flipHorizontal = to.x < x;
		if (diving) play( dive );
		else play( run2 );
		interruptMotion();
		PosTweener p = new PosTweener( this, to, Math.max( 0.05f, time ) ){
			@Override
			protected void onComplete() {
				super.onComplete();
				if (!diving && curAnim == run2) idle();
				if (done != null) done.call();
			}
		};
		parent.add( p );
	}

	//the small feathers of the plain attack fly at the hero; the hit is decided when the first arrives
	private void quills( int cell ){
		if (cell < 0 || parent == null){
			ch.onAttackComplete();
			return;
		}
		PointF from = new PointF( x + W/2f + (flipHorizontal ? -14 : 14), y + 58 );
		PointF to = DungeonTilemap.raisedTileCenterToWorld( cell );
		final boolean[] told = { false };
		for (int i = 0; i < 5; i++){
			Image q = new Image( Assets.Sprites.CANARY_FEATHER );
			q.frame( (i % 3) * 26, 64, 26, 26 );
			q.origin.set( 13, 13 );
			float tx = to.x + Random.Float( -7, 7 ), ty = to.y + Random.Float( -6, 6 );
			q.x = from.x - 13 + Random.Float( -5, 5 );
			q.y = from.y - 13 + Random.Float( -6, 6 );
			q.angle = (float) Math.toDegrees( Math.atan2( ty - q.y - 13, tx - q.x - 13 ) );
			parent.add( q );
			float time = 0.16f + i * 0.035f;
			parent.add( new PosTweener( q, new PointF( tx - 13, ty - 13 ), time ){
				@Override
				protected void onComplete() {
					super.onComplete();
					q.killAndErase();
								if (!told[0]){
						told[0] = true;
						ch.onAttackComplete();
					}
				}
			} );
		}
	}

	//--- scattered into birds

	public boolean isGone(){
		return gone;
	}

	//comes apart into a flock that flies to another cell; done when they are there
	public void scatterTo( int cell, Callback done ){
		gone = true;
		if (flock != null) flock.fadeOut();
		flock = null;
		BirdFlock.travel( body(), body( cell ), 16, 0.9f, done );
	}

	//comes apart into a flock circling the middle of the hollow
	public void circle( int middle ){
		gone = true;
		if (flock != null) flock.fadeOut();
		flock = BirdFlock.circle( body( middle ), 44, 22, 14 );
		if (Dungeon.level.heroFOV[ch.pos]) CellEmitterLight( ch.pos );
	}

	private void scatterHere(){
		gone = true;
		if (((Canary) ch).away()) flock = BirdFlock.circle( body( ch.pos ), 44, 22, 14 );
	}

	//the birds come together again into the body where it is now
	public void reform(){
		place( ch.pos );
		if (flock != null){
			BirdFlock f = flock;
			flock = null;
			f.gather( body( ch.pos ), 0.6f, new Callback() {
				@Override
				public void call() {
					back();
				}
			} );
		} else {
			back();
		}
	}

	private void back(){
		gone = false;
		alpha( 0 );
		parent.add( new com.watabou.noosa.tweeners.AlphaTweener( this, 1, 0.3f ) );
		idle();
	}

	private static void CellEmitterLight( int cell ){
		com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get( cell ).burst( Speck.factory( Speck.LIGHT ), 6 );
	}

	@Override
	public void kill() {
		super.kill();
		if (flock != null) flock.fadeOut();
	}

	//--- drawing: its own shadow on the ground while it flies, nothing at all while scattered

	@Override
	public void update() {
		super.update();
		shadow.x = x;
		shadow.y = y;
		shadow.flipHorizontal = flipHorizontal;
		shadow.update();
	}

	@Override
	public void draw() {
		if (gone) return;
		if (ch instanceof Canary && ((Canary) ch).aloft() && visible){
			shadow.alpha( alpha() );
			shadow.camera = camera;
			shadow.draw();
		}
		super.draw();
	}

	@Override
	public void showStatusWithIcon( int color, String text, int icon, Object... args ) {
		if (!visible || gone) return;
		if (args.length > 0) text = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.format( text, args );
		PointF b = body();
		com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.show( b.x, b.y - 20, ch != null ? ch.pos : -1, text, color, icon, true );
	}

	//the health bar and the signs over its head belong to the body, not to the wide frame
	@Override
	public float bodyX() {
		return x + 38;
	}

	@Override
	public float bodyY() {
		return y + (lowNow() ? 72 : 30);
	}

	@Override
	public float bodyWidth() {
		return 44;
	}

	@Override
	public int blood() {
		return 0xFFC9F1EA;
	}


	public static class Copy extends MovieClip implements MovieClip.Listener {

		private final Animation hover, dive;

		public Copy( int cell, boolean left ){
			super( Assets.Sprites.CANARY );
			TextureFilm f = new TextureFilm( texture, W, H );
			hover = new Animation( 10, true );
			hover.frames( f, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11 );
			dive = new Animation( 10, false );
			dive.frames( f, 20, 21, 22 );
			listener = this;
			flipHorizontal = left;
			PointF p = spot( cell );
			x = p.x;
			y = p.y;
			tint( 0xF2FBFF, 0.75f );
			alpha( 0 );
			play( hover );
			GameScene.effect( this );
		}

		private PointF spot( int cell ){
			int w = Dungeon.level.width();
			return new PointF( (cell % w + 0.5f) * DungeonTilemap.SIZE - W/2f,
					(cell / w + 1f) * DungeonTilemap.SIZE - H - 6 + BELOW );
		}

		private float fadeIn = 0;

		@Override
		public void update() {
			super.update();
			if (fadeIn < 1){
				fadeIn = Math.min( 1, fadeIn + Game.elapsed * 2.5f );
				alpha( 0.8f * fadeIn );
			}
		}

		//dives along its way and comes apart into light at the end
		public void diveTo( int cell, float time ){
			play( dive );
			PointF to = spot( cell );
			if (Math.abs( to.x - x ) > 1) flipHorizontal = to.x < x;
			parent.add( new PosTweener( this, to, time ){
				@Override
				protected void onComplete() {
					super.onComplete();
					BirdFlock.away( new PointF( x + W/2f, y + 62 ), 10, null );
					//the double itself, not this tweener
					Copy.this.killAndErase();
				}
			} );
		}

		//goes out without diving (the fight broke off)
		public void vanish(){
			killAndErase();
		}

		@Override
		public void onComplete( Animation anim ) {
		}
	}
}
