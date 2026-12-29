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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Raider;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;

public class RaiderSprite extends MobSprite {

	private static final int COLS = 256 / 12;
	//where in his sheet the guns are (guns_held.png, the hands in his own skin), and how much wider the pictures of his fall are to each side
	private static final int GUNS_X = 208, GUNS_Y = 64, FALL_SIDE = 3;
	private static final int[] HAND_Y = { 10, 9, 8, 10, 11 };

	private Animation raise, aimed, kick;
	private Image gun, flash;
	private final HeldAim swing = new HeldAim();
	private int[] held;
	private boolean lng = false;

	public RaiderSprite() {
		super();
		dress( sheet( 1 ) );
	}

	@Override
	public void link( Char ch ) {
		if (ch instanceof Raider){
			held = ((Raider) ch).gun().inHands();
			lng = ((Raider) ch).gun().longGun();
			dress( ((Raider) ch).sheet() );
		}
		super.link( ch );
		//as the hero and the people of the shelter
		renderShadow = false;
	}

	//at a window, seen from the street: his head under its lintel, his legs behind the wall below it (BayLevel.Sills); at a side one a little inside
	@Override
	public com.watabou.utils.PointF worldToCamera( int cell ) {
		com.watabou.utils.PointF p = super.worldToCamera( cell );
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow at = ch == null ? null : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AtWindow.of( ch );
		if (at != null && cell == ch.pos){
			if (at.out() == com.shatteredpixel.shatteredpixeldungeon.Dungeon.level.width()) p.y += 4;
			else if (at.out() == 1 || at.out() == -1) p.x -= at.out() * 3;
		}
		return p;
	}

	private void dress( String sheet ){
		texture( VestLook.get( sheet ) );
		rollPicture = null;
		TextureFilm f = new TextureFilm( texture, 12, 15 ), low = new TextureFilm( texture, 12 + 2 * FALL_SIDE, 15 );
		int o = lng ? COLS : 0, down = 2 * (256 / (12 + 2 * FALL_SIDE));

		idle = new Animation( 1, true );
		idle.frames( f, o, o, o, o + 1, o, o, o + 1, o + 1 );

		run = new Animation( 20, true );
		run.frames( f, o + 2, o + 3, o + 4, o + 5, o + 6, o + 7 );

		attack = new Animation( 15, false );
		attack.frames( f, o + 13, o + 14, o + 15, o );
		zap = attack.clone();

		raise = new Animation( 15, false );
		raise.frames( f, o + 13, o + 14 );
		aimed = new Animation( 1, true );
		aimed.frames( f, o + 14 );
		kick = new Animation( 14, false );
		kick.frames( f, o + 15, o + 14 );

		die = new Animation( 9, false );
		die.frames( low, down, down + 1, down + 2, down + 3 );

		if (held != null){
			com.watabou.gltextures.SmartTexture guns = guns( sheet );
			gun = new Image( guns, held[0], held[1], held[2], held[3] );
			flash = new Image( guns, 8, 0, 2, 3 );
		}
		play( idle );
	}

	// the guns as in the hero's hands, with this one's skin: read off the first of them, which his sheet has
	private static com.watabou.gltextures.SmartTexture guns( String sheet ){
		com.badlogic.gdx.graphics.Pixmap from = com.watabou.gltextures.TextureCache.get( com.shatteredpixel.shatteredpixeldungeon.Assets.Sprites.GUNS_HELD ).bitmap, his = VestLook.get( sheet ).bitmap;
		int skin = 0;
		for (int y = 0; y < 40 && skin == 0; y++) for (int x = 0; x < 16 && skin == 0; x++) if (from.getPixel( x, y ) == HAND) skin = his.getPixel( GUNS_X + x, GUNS_Y + y );
		String key = "guns_held " + Integer.toHexString( skin );
		if (com.watabou.gltextures.TextureCache.contains( key )) return com.watabou.gltextures.TextureCache.get( key );
		com.watabou.gltextures.SmartTexture t = com.watabou.gltextures.TextureCache.create( key, from.getWidth(), from.getHeight() );
		t.bitmap.setBlending( com.badlogic.gdx.graphics.Pixmap.Blending.None );
		for (int y = 0; y < from.getHeight(); y++) for (int x = 0; x < from.getWidth(); x++){
			int c = from.getPixel( x, y );
			t.bitmap.drawPixel( x, y, c == HAND ? skin : c );
		}
		t.filter( com.watabou.glwrap.Texture.NEAREST, com.watabou.glwrap.Texture.NEAREST );
		t.reload();
		return t;
	}
	private static final int HAND = 0xFFC9B4FF;

	public static String sheet( int look ){
		if (look > Raider.LOOKS) return "sprites/raiders/gov" + (look - Raider.LOOKS) + ".png";
		return "sprites/raiders/" + (look < 10 ? "0" : "") + look + ".png";
	}

	//--- as a body on the floor (LootChest.Kind.BODY)

	private static final int LYING_W = 12 + 2 * FALL_SIDE, LYING_H = 15, LYING_X = 3 * LYING_W, LYING_Y = 2 * LYING_H;
	private static final int MARK = 0xFFE9A8FF; //rgba, as round the boxes (bay_marks)

	//the last picture of his fall
	public static com.watabou.utils.RectF lying( com.watabou.gltextures.SmartTexture sheet ){
		return sheet.uvRectBySize( LYING_X, LYING_Y, LYING_W, LYING_H );
	}

	//the outline round it, a pixel wider all round
	public static Image lyingMark( String sheet ){
		String key = sheet + " mark";
		if (!com.watabou.gltextures.TextureCache.contains( key )){
			com.badlogic.gdx.graphics.Pixmap from = VestLook.get( sheet ).bitmap;
			com.badlogic.gdx.graphics.Pixmap to = new com.badlogic.gdx.graphics.Pixmap( LYING_W + 2, LYING_H + 2, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888 );
			to.setBlending( com.badlogic.gdx.graphics.Pixmap.Blending.None );
			for (int y = 0; y < LYING_H + 2; y++) for (int x = 0; x < LYING_W + 2; x++)
				if (!solid( from, x - 1, y - 1 ) && (solid( from, x - 2, y - 1 ) || solid( from, x, y - 1 ) || solid( from, x - 1, y - 2 ) || solid( from, x - 1, y ))) to.drawPixel( x, y, MARK );
			com.watabou.gltextures.TextureCache.add( key, new com.watabou.gltextures.SmartTexture( to ) );
		}
		return new Image( key );
	}

	private static boolean solid( com.badlogic.gdx.graphics.Pixmap p, int x, int y ){
		return x >= 0 && y >= 0 && x < LYING_W && y < LYING_H && (p.getPixel( LYING_X + x, LYING_Y + y ) & 0xFF) > 127;
	}

	//he is left lying there, not faded out. Falling onto the next cell if this one is taken
	private com.shatteredpixel.shatteredpixeldungeon.items.Heap body = null;
	private static final float FALL_TIME = 0.4f;

	public void leave( com.shatteredpixel.shatteredpixeldungeon.items.Heap body ){
		this.body = body;
		body.bodyFlipped = flipHorizontal;
		if (body.sprite != null) body.sprite.view( body );
		if (parent == null) return;
		body.bodyFrom = com.watabou.noosa.Game.timeTotal + 1;
		if (body.sprite != null) body.sprite.visible = false;
		PointF to = worldToCamera( body.pos );
		if (width() > 12) to.x += FALL_SIDE;
		parent.add( new com.watabou.noosa.tweeners.PosTweener( this, to, FALL_TIME ) );
	}

	//---- his roll: as the hero's (HeroSprite.roll), in his own colours (art/tools/RaiderRoll.java)
	private static final float ROLL_TIME = 0.48f;
	private static final int ROLL_FRAMES = 8, ROLL_SIZE = 18, ROLL_Y = 48;
	private Image rollPicture;
	private float rolling = -1;
	private int rollRow;

	public void roll( int from, int to ){
		int w = Dungeon.level.width();
		rollRow = from % w != to % w ? 0 : to < from ? 1 : 2;
		rolling = 0;
		turnTo( from, to );
		jump( from, to, 0, ROLL_TIME, () -> rolling = -1 );
	}

	private void drawRoll(){
		if (rollPicture == null) rollPicture = new Image( texture );
		rollPicture.frame( Math.min( ROLL_FRAMES - 1, (int) (rolling / ROLL_TIME * ROLL_FRAMES) ) * ROLL_SIZE, ROLL_Y + rollRow * ROLL_SIZE, ROLL_SIZE, ROLL_SIZE );
		rollPicture.flipHorizontal = flipHorizontal;
		rollPicture.frame( rollPicture.frame() );
		rollPicture.x = x + (12 - ROLL_SIZE) / 2f;
		rollPicture.y = y + 15 - ROLL_SIZE;
		rollPicture.rm = rm; rollPicture.gm = gm; rollPicture.bm = bm; rollPicture.am = am;
		rollPicture.ra = ra; rollPicture.ga = ga; rollPicture.ba = ba; rollPicture.aa = aa;
		rollPicture.camera = camera();
		rollPicture.draw();
	}

	private boolean up(){
		return ch instanceof Raider && ch.isAlive() && ((Raider) ch).gunUp();
	}

	public void kick(){
		play( kick, true );
	}

	@Override
	public void idle() {
		if (up()){
			if (curAnim != raise && curAnim != aimed && curAnim != kick) play( raise );
		} else super.idle();
	}

	@Override
	public synchronized void onComplete( Animation anim ) {
		if (anim == raise || anim == kick) play( aimed );
		else if (anim == die && body != null){
			body.bodyFrom = 0;
			killAndErase();
		}
		else super.onComplete( anim );
	}

	@Override
	public void update() {
		if (rolling >= 0) rolling += com.watabou.noosa.Game.elapsed;
		super.update();
		if (up() ? curAnim == idle : curAnim == raise || curAnim == aimed) idle();
		if (ch instanceof Raider){
			Raider r = (Raider) ch;
			swing.toward( this, up() ? r.aimX() : 0, up() ? r.aimY() : 0 );
		}
	}

	//(no blood from people, as from the hero)
	@Override
	public void bloodBurstA( PointF from, int damage ) {}

	//where his hand on the gun is in the picture he is in; null while he falls
	private PointF hand(){
		if (held == null || curAnim == null || curAnim == die) return null;
		int k = Math.round( frame.left * texture.width / 12 );
		if (k >= 13 && k <= 17) return new PointF( 11 - (lng ? 3 : 0), HAND_Y[k - 13] );
		return new PointF( 8, k == 4 || k == 7 ? 11 : 10 );
	}

	//the muzzle, in the world (TestGun.path)
	public PointF muzzle(){
		PointF hand = hand();
		if (hand == null) return null;
		float mx = hand.x - held[4] + held[2];
		return swing.at( this, mx, hand.y - held[5] + held[6] + 0.5f, hand );
	}

	@Override
	protected void drawSeen() {
		if (rolling >= 0 && curAnim != die){
			drawRoll();
			return;
		}
		if (curAnim == die){
			x -= FALL_SIDE;
			super.drawSeen();
			x += FALL_SIDE;
			return;
		}
		boolean behind = swing.behind();
		if (behind) drawGun();
		super.drawSeen();
		if (!behind) drawGun();
	}

	private void drawGun(){
		PointF hand = hand();
		if (hand == null || gun == null) return;
		over( gun, (int) hand.x - held[4], (int) hand.y - held[5], hand );
		//(what flares at the muzzle: MuzzleFlash)
	}

	private void over( Image what, int px, int py, PointF hand ){
		swing.place( what, this, px, py, hand );
		what.rm = rm; what.gm = gm; what.bm = bm; what.am = am;
		what.ra = ra; what.ga = ga; what.ba = ba; what.aa = aa;
		what.camera = camera();
		what.draw();
	}
}
