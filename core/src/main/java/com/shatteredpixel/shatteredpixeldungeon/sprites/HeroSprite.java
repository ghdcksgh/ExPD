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
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid.RaidBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.raid.RaidWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RecoilAim;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

public class HeroSprite extends CharSprite {
	
	private static final int FRAME_WIDTH	= 12;
	private static final int FRAME_HEIGHT	= 15;
	
	private static final int RUN_FRAMERATE	= 20;
	
	private static TextureFilm tiers;
	
	private Animation fly;
	private Animation read;

	//Extract Pixel Dungeon: with a bow. The arms are in the eighth row of the class sheets, 3 pictures for each armor, and the bow itself is
	// laid over the hero (art/tools/BowDraw.java makes both)
	private static final int BOW_WIDTH  = 22;
	private static final int BOW_HEIGHT = 18;
	private static final int[] LOOSE_STAGES = { 3, 4, 4 };
	private Animation aim, aimed, loose;
	private Image bow;
	private int bowRow = 0;

	private Animation gunRaise, gunAimed, gunKick;
	private Image heldGun, flash;
	private final HeldAim swing = new HeldAim();
	private GuardMarks guard;
	private String sheet;
	//where his hand is while it is out in front: how far down, for pictures 13 to 17 (HeldGun.java prints them)
	private static final int[] HAND_Y = { 10, 9, 8, 10, 11 };

	public HeroSprite() {
		super();
		
		sheet = Dungeon.hero.heroClass.spritesheet();
		texture( sheet );
		updateArmor();
		
		link( Dungeon.hero );

		if (ch.isAlive())
			idle();
		else
			die();
	}

	public void disguise(HeroClass cls){
		sheet = cls.spritesheet();
		texture( sheet );
		updateArmor();
	}
	
	public void updateArmor() {

		TextureFilm film = new TextureFilm( tiers(), Dungeon.hero.tier(), FRAME_WIDTH, FRAME_HEIGHT );
		
		idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );
		
		run = new Animation( RUN_FRAMERATE, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );
		
		die = new Animation( 20, false );
		die.frames( film, 8, 9, 10, 11, 12, 11 );
		
		attack = new Animation( 15, false );
		attack.frames( film, 13, 14, 15, 0 );
		
		zap = attack.clone();
		
		operate = new Animation( 8, false );
		operate.frames( film, 16, 17, 16, 17 );
		
		fly = new Animation( 1, true );
		fly.frames( film, 18 );

		read = new Animation( 20, false );
		read.frames( film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19 );

		TextureFilm arms = new TextureFilm( tiers(), 7, FRAME_WIDTH, FRAME_HEIGHT );
		int first = 3*Math.min( 6, Dungeon.hero.tier() );
		aim = new Animation( 8, false );
		aim.frames( arms, first, first+1, first+2 );
		aimed = new Animation( 1, true );
		aimed.frames( arms, first+2 );
		loose = new Animation( 10, false );
		loose.frames( arms, first+2, first+2, first );

		gunRaise = new Animation( 15, false );
		gunRaise.frames( film, 13, 14 );
		gunAimed = new Animation( 1, true );
		gunAimed.frames( film, 14 );
		gunKick = new Animation( 14, false );
		gunKick.frames( film, 15, 14 );
		
		if (Dungeon.hero.isAlive())
			idle();
		else
			die();
	}
	
	private static final int LEANS_SIDE = 5;

	//Extract Pixel Dungeon: up on a chest-high wall he stands higher (levels.Climb)
	@Override
	public com.watabou.utils.PointF worldToCamera( int cell ) {
		com.watabou.utils.PointF p = super.worldToCamera( cell );
		p.y -= com.shatteredpixel.shatteredpixeldungeon.levels.Climb.height( cell );
		//at a window he is seen in his room, leaning to it (BayLevel.WindowRoom)
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at = Dungeon.hero == null ? null : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( Dungeon.hero );
		if (at != null && cell == Dungeon.hero.pos){
			//(behind the furniture that stands before it, if any: AtWindow.spot)
			int in = Dungeon.level.groundOf( at.inside() );
			p = super.worldToCamera( in );
			if (in + at.out() == cell) p.x += at.out() == 1 ? LEANS_SIDE : at.out() == -1 ? -LEANS_SIDE : 0;
		}
		return p;
	}

	@Override
	public void place( int p ) {
		super.place( p );
		if (Game.scene() instanceof GameScene) Camera.main.panFollow(this, 5f);
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		if (ch != null && ch.flying) {
			play( fly );
		}
		Camera.main.panFollow(this, 20f);
	}

	@Override
	public void idle() {
		if (aiming()) {
			if (curAnim != aim && curAnim != aimed) play( aim );
			return;
		}
		if (gunUp()) {
			if (curAnim != gunRaise && curAnim != gunAimed) play( curAnim == gunKick ? gunAimed : gunRaise );
			return;
		}
		super.idle();
		if (ch != null && ch.flying) {
			play( fly );
		}
	}

	@Override
	public void jump( int from, int to, float height, float duration,  Callback callback ) {
		super.jump( from, to, height, duration, callback );
		play( fly );
		Camera.main.panFollow(this, 20f);
	}

	private static final float ROLL_TIME = 0.48f;
	private static final int ROLL_FRAMES = 8, ROLL_SIZE = 18;
	private Image rollPicture;
	private float rolling = -1;
	private int rollRows;

	public void roll( int from, int to, Callback callback ){
		rolling = 0;
		int w = Dungeon.level.width();
		rollRows = from % w != to % w ? 0 : to < from ? 4 : 8;
		jump( from, to, 0, ROLL_TIME, () -> {
			rolling = -1;
			callback.call();
		} );
	}

	private void drawRoll(){
		if (rollPicture == null) rollPicture = new Image( Assets.Sprites.HERO_ROLL );
		rollPicture.texture = VestLook.roll( vest(), helmet() );
		int row = sheet.equals( Assets.Sprites.HERO_ONYX ) ? 1 : sheet.equals( Assets.Sprites.HERO_RAVEN ) ? 2 : sheet.equals( Assets.Sprites.HERO_SILVER ) ? 3 : 0;
		rollPicture.frame( Math.min( ROLL_FRAMES - 1, (int) (rolling / ROLL_TIME * ROLL_FRAMES) ) * ROLL_SIZE, (rollRows + row) * ROLL_SIZE, ROLL_SIZE, ROLL_SIZE );
		overlay( rollPicture, (FRAME_WIDTH - ROLL_SIZE) / 2, FRAME_HEIGHT - ROLL_SIZE );
	}

	public synchronized void read() {
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
				ch.onOperateComplete();
			}
		};
		play( read );
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//Does nothing.

		/*
		 * This is both for visual clarity, and also for content ratings regarding violence
		 * towards human characters. The heroes are the only human or human-like characters which
		 * participate in combat, so removing all blood associated with them is a simple way to
		 * reduce the violence rating of the game.
		 */
	}

	@Override
	public void update() {
		sleeping = ch.isAlive() && ((Hero)ch).resting;

		//Extract Pixel Dungeon: the bow is drawn as soon as the hero aims, and lowered when that is over
		if (aiming() ? curAnim == idle : (curAnim == aim || curAnim == aimed)) idle();
		else if (gunUp() ? curAnim == idle : (curAnim == gunRaise || curAnim == gunAimed)) idle();

		//the same pictures with or without his own hands at his sides; same size, so the one he is in stays
		SmartTexture look = VestLook.of( held() != null ? sheet.replace( ".png", held().longGun() ? "_long.png" : "_armed.png" ) : sheet, vest(), helmet() );
		if (texture != look) texture = look;
		
		//his gun points where he aims it, and he looks that way
		if (ch == Dungeon.hero && held() != null){
			boolean out = !reaching && gunUp();
			swing.toward( this, out ? Tactics.aimX() : 0, out ? Tactics.aimY() : 0 );
		}

		super.update();
		if (rolling >= 0) rolling += Game.elapsed;
		if (staring && curAnim == idle) frame( idle.frames[0] );
	}

	private com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest vest(){
		return ch instanceof Hero && ((Hero) ch).belongings != null ? ((Hero) ch).belongings.vest : null;
	}

	private com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet(){
		return ch instanceof Hero ? VestLook.shown( (Hero) ch ) : null;
	}

	//the gun to be drawn in his hands, or null
	private TestGun held(){
		if (!(ch instanceof Hero) || !ch.isAlive() || ((Hero) ch).belongings == null || aiming()) return null;
		TestGun gun = ((Hero) ch).belongings.gunInHand();
		return gun != null && gun.heldRow() >= 0 ? gun : null;
	}

	//his arm out to take something, in a scene (BacklaneStory)
	private boolean reaching = false;

	public void reach( boolean out ){
		reaching = out;
	}

	//his eyes stay on whom he speaks with: he does not look about him meanwhile (BacklaneStory)
	private boolean staring = false;

	public void stare( boolean on ){
		staring = on;
	}

	private boolean gunUp(){
		return gunRaise != null && reaching || gunRaise != null && ch == Dungeon.hero && !ch.flying && held() != null && (RecoilAim.gunUp() || Tactics.watching() || Tactics.pointing());
	}

	//a round is fired: the muzzle jumps, with a flash
	public void kick(){
		if (held() != null) play( gunKick, true );
	}

	//where his hand on the gun is in the picture he is in, or null when no gun shows
	private PointF hand(){
		if (held() == null || curAnim == null || curAnim == die) return null;
		//which picture of the sheet he is in
		int k = Math.round( frame.left * texture.width / FRAME_WIDTH );
		int hx, hy;
		if (k >= 13 && k <= 17){
			//(the men are a pixel wider)
			hx = sheet.equals( Assets.Sprites.HERO_SILVER ) || sheet.equals( Assets.Sprites.HERO_RAVEN ) ? 11 : 10;
			hy = HAND_Y[k - 13];
			//a long gun is drawn in to the shoulder
			if (held().longGun()) hx -= 3;
		} else if (k < 8 || k == 18){
			hx = 8;
			hy = k == 4 || k == 7 ? 11 : 10;
		} else {
			//reading
			return null;
		}
		return new PointF( hx, hy );
	}

	//the muzzle of the gun in his hands, in the world, or null when no gun shows (TestGun.path)
	public PointF muzzle(){
		PointF hand = hand();
		if (hand == null) return null;
		int[] p = held().inHands();
		float mx = hand.x - p[4] + p[2];
		return swing.at( this, mx, hand.y - p[5] + p[6] + 0.5f, hand );
	}

	private void drawGun(){
		TestGun gun = held();
		PointF hand = hand();
		if (hand == null) return;
		int hx = (int) hand.x, hy = (int) hand.y;
		if (heldGun == null){
			heldGun = new Image( Assets.Sprites.GUNS_HELD );
			flash = new Image( Assets.Sprites.GUNS_HELD );
			flash.frame( 8, 0, 2, 3 );
		}
		int[] p = gun.inHands();
		heldGun.frame( p[0], p[1], p[2], p[3] );
		swing.place( heldGun, this, hx - p[4], hy - p[5], hand );
		lit( heldGun );
		//(what flares at the muzzle: MuzzleFlash)
	}

	//over him, at this pixel of his picture
	private void overlay( Image over, int px, int py ){
		over.flipHorizontal = flipHorizontal;
		over.frame( over.frame() );
		over.x = flipHorizontal ? x + width - px - over.width : x + px;
		over.y = y + py;
		lit( over );
	}

	//drawn in his own light
	private void lit( Image over ){
		over.rm = rm; over.gm = gm; over.bm = bm; over.am = am;
		over.ra = ra; over.ga = ga; over.ba = ba; over.aa = aa;
		over.camera = camera();
		over.draw();
	}

	private boolean aiming(){
		return aim != null && ch instanceof Hero && ch.isAlive() && !ch.flying && !((Hero) ch).resting && RaidBow.aiming( (Hero) ch );
	}

	//the next zap is a shot: the string is let go and the arrow is on its way
	public void shootNext(){
		shooting = true;
	}

	private boolean shooting = false;

	@Override
	public synchronized void zap( int cell, Callback callback ) {
		if (shooting) {
			shooting = false;
			turnTo( ch.pos, cell );
			play( loose, true );
		} else {
			super.zap( cell, callback );
		}
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		if (anim == aim)        play( aimed );
		else if (anim == loose) idle();
		else if (anim == gunRaise) play( gunAimed );
		else if (anim == gunKick)  idle();
		else                    super.onComplete( anim );
	}

	@Override
	public void draw() {
		if (rolling >= 0){
			drawRoll();
			return;
		}
		if (ch == Dungeon.hero){
			if (guard == null) guard = new GuardMarks();
			guard.draw( this, (Hero) ch );
		}
		boolean behind = held() != null && swing.behind();
		if (behind) drawGun();
		super.draw();
		if (!behind) drawGun();

		int stage;
		if (curAnim == null)       return;
		else if (curAnim == aim)   stage = curFrame;
		else if (curAnim == aimed) stage = 2;
		else if (curAnim == loose) stage = LOOSE_STAGES[curFrame];
		else                       return;

		if (ch instanceof Hero && ((Hero) ch).belongings.weapon() instanceof RaidBow){
			bowRow = ((RaidBow) ((Hero) ch).belongings.weapon()).model().ordinal() - RaidWeapon.Model.OLD_BOW.ordinal();
		}
		if (bow == null) bow = new Image( Assets.Sprites.BOW_DRAW );
		bow.flipHorizontal = flipHorizontal;
		bow.frame( stage*BOW_WIDTH, bowRow*BOW_HEIGHT, BOW_WIDTH, BOW_HEIGHT );
		bow.x = flipHorizontal ? x + width - BOW_WIDTH : x;
		bow.y = y;
		bow.rm = rm; bow.gm = gm; bow.bm = bm; bow.am = am;
		bow.ra = ra; bow.ga = ga; bow.ba = ba; bow.aa = aa;
		bow.camera = camera();
		bow.draw();
	}

	@Override
	public void destroy() {
		super.destroy();
		if (bow != null) bow.destroy();
		if (heldGun != null) heldGun.destroy();
		if (flash != null) flash.destroy();
		if (guard != null) guard.destroy();
		if (rollPicture != null) rollPicture.destroy();
	}
	
	public void sprint( float speed ) {
		run.delay = 1f / speed / RUN_FRAMERATE;
	}
	
	public static TextureFilm tiers() {
		if (tiers == null) {
			SmartTexture texture = TextureCache.get( Assets.Sprites.ROGUE );
			tiers = new TextureFilm( texture, texture.width, FRAME_HEIGHT );
		}
		
		return tiers;
	}

	public static Image avatar( Hero hero ){
		if (hero.buff(HeroDisguise.class) != null){
			return avatar(hero.buff(HeroDisguise.class).getDisguise(), hero.tier());
		} else {
			//(with his vest on, and his helmet)
			Image avatar = avatar(hero.heroClass, hero.tier());
			if (hero.belongings != null) avatar.texture = VestLook.of( hero.heroClass.spritesheet(), hero.belongings.vest, VestLook.shown( hero ) );
			return avatar;
		}
	}
	
	public static Image avatar( HeroClass cl, int armorTier ) {
		
		RectF patch = tiers().get( armorTier );
		Image avatar = new Image( cl.spritesheet() );
		RectF frame = avatar.texture.uvRect( 1, 0, FRAME_WIDTH, FRAME_HEIGHT );
		frame.shift( patch.left, patch.top );
		avatar.frame( frame );
		
		return avatar;
	}
}
