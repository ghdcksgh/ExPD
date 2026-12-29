package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;

class ScopeGlass extends Group {

	private static final int S = DungeonTilemap.SIZE, SIDE = 256, MID = 128;
	private static final float DIM = .85f;
	private static final int RED = 0xFF3B2EFF, SPOT = 0xFF5A48FF, SOFT = 0xB8261EFF, AMBER = 0xFF7A3AFF;

	private Image glass = null;
	private GunPart.Scope shown = null;
	private String key = "";
	private final ColorBlock[] round = new ColorBlock[4];

	ScopeGlass(){
		for (int i = 0; i < 4; i++){
			round[i] = new ColorBlock( 1, 1, 0xFF000000 );
			round[i].alpha( DIM );
			add( round[i] );
		}
		visible = false;
	}

	void show( GunPart.Scope scope, float x, float y, boolean eye ){
		visible = scope != null;
		if (scope == null){
			eyeShown = false;
			return;
		}
		boolean dark = Sky.now() == Sky.NIGHT || Sky.now() == Sky.DAWN;
		String k = "ScopeGlass" + scope + dark + (scope == GunPart.Scope.NIGHT ? SPDSettings.nightColor() : 0);
		if (glass == null || !k.equals( key )){
			key = k;
			shown = scope;
			if (glass != null) glass.killAndErase();
			glass = new Image( picture( scope, dark, k ) );
			add( glass );
		}
		eye( eye ? scope : null, x, y );
		glass.x = Math.round( x ) - MID;
		glass.y = Math.round( y ) - MID;
		Camera cam = Camera.main;
		float l = cam.scroll.x - 8, t = cam.scroll.y - 8, r = l + cam.width + 16, b = t + cam.height + 16;
		float gx = Math.max( l, Math.min( r, glass.x ) ), gy = Math.max( t, Math.min( b, glass.y ) ), ex = Math.max( l, Math.min( r, glass.x + SIDE ) ), ey = Math.max( t, Math.min( b, glass.y + SIDE ) );
		set( 0, l, t, r - l, gy - t );
		set( 1, l, ey, r - l, b - ey );
		set( 2, l, gy, gx - l, ey - gy );
		set( 3, ex, gy, r - ex, ey - gy );
	}

	private void set( int i, float x, float y, float w, float h ){
		round[i].visible = w > 0 && h > 0;
		round[i].x = x;
		round[i].y = y;
		round[i].size( Math.max( 0, w ), Math.max( 0, h ) );
	}

	private static final float QUICK = 6.5f, DAMPED = .6f, LAG = .9f, MOST = .42f, SOFT_EDGE = 8f, BREATH = 1.7f, SHUT = .34f;

	private boolean eyeShown = false;
	private float headX, headY, headVx, headVy, shut = 0, breath = 0;
	private Image shadow = null;
	private SmartTexture dark = null;
	private int half = 0, was = Integer.MIN_VALUE;

	void jolt(){
		if (!eyeShown) return;
		shut = 1;
		headVy += 260;
	}

	private void eye( GunPart.Scope scope, float x, float y ){
		if (scope == null){
			if (shadow != null) shadow.visible = false;
			eyeShown = false;
			return;
		}
		float r = scope.glass * S;
		if (!eyeShown){
			headX = x;
			headY = y;
			headVx = headVy = shut = 0;
			was = Integer.MIN_VALUE;
			eyeShown = true;
		}
		float left = Math.min( .1f, com.watabou.noosa.Game.elapsed );
		breath += left;
		shut = Math.max( 0, shut - left / .9f );
		for (; left > 0; left -= .008f){
			float dt = Math.min( .008f, left );
			headVx += ((x - headX) * QUICK * QUICK - 2 * DAMPED * QUICK * headVx) * dt;
			headVy += ((y - headY) * QUICK * QUICK - 2 * DAMPED * QUICK * headVy) * dt;
			headX += headVx * dt;
			headY += headVy * dt;
		}
		//the farther it falls behind, the less more it shows
		float dx = (headX - x) * LAG, dy = (headY - y) * LAG, far = (float) Math.hypot( dx, dy ), most = r * MOST;
		float k = far < .01f ? 0 : most * (float) Math.tanh( far / most ) / far;
		dx = dx * k + BREATH * (float) Math.sin( breath * 1.35 );
		dy = dy * k + BREATH * .8f * (float) Math.sin( breath * .93 + 1 );
		paint( r, Math.round( dx * 4 ), Math.round( dy * 4 ), Math.round( shut * shut * 24 ) );
		shadow.visible = true;
		shadow.x = Math.round( x ) - half;
		shadow.y = Math.round( y ) - half;
		bringToFront( shadow );
	}

	//(quarters of a pixel; painted again only when it has moved)
	private void paint( float r, int qx, int qy, int qs ){
		int h = (int) Math.ceil( r ) + 2;
		if (shadow == null || h != half){
			half = h;
			if (shadow != null) shadow.killAndErase();
			String of = "ScopeShadow" + h;
			dark = TextureCache.contains( of ) ? TextureCache.get( of ) : TextureCache.create( of, h * 2, h * 2 );
			dark.bitmap.setBlending( Pixmap.Blending.None );
			dark.filter( com.watabou.glwrap.Texture.NEAREST, com.watabou.glwrap.Texture.NEAREST );
			shadow = new Image( dark );
			add( shadow );
			was = Integer.MIN_VALUE;
		}
		int now = (qx + 400) * 100000 + (qy + 400) * 100 + qs;
		if (now == was) return;
		was = now;
		float cx = qx / 4f, cy = qy / 4f, disc = r + 1.5f - qs / 24f * SHUT * r;
		for (int y = 0; y < h * 2; y++) for (int x = 0; x < h * 2; x++){
			int a = 0;
			if (Math.hypot( x - h, y - h ) < r){
				float t = (float) (Math.hypot( x - h - cx, y - h - cy ) - disc) / SOFT_EDGE + .4f;
				t = Math.max( 0, Math.min( 1, t ) );
				a = Math.round( t * t * (3 - 2 * t) * 12 ) * 20;
			}
			dark.bitmap.drawPixel( x, y, 0x06080A00 | a );
		}
		dark.reload();
	}

	//---- its picture

	private Pixmap p;
	private double lim;

	private SmartTexture picture( GunPart.Scope scope, boolean dark, String key ){
		if (TextureCache.contains( key )) return TextureCache.get( key );
		SmartTexture t = TextureCache.create( key, SIDE, SIDE );
		p = t.bitmap;
		p.setBlending( Pixmap.Blending.None );
		double r = scope.glass * S;
		int tint = scope == GunPart.Scope.NIGHT ? SPDSettings.NIGHT_COLORS[SPDSettings.nightColor()] : 0;
		for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++){
			double d = Math.hypot( x - MID, y - MID );
			int c;
			if (d >= r + 2.4) c = Math.round( DIM * 255 );
			else if (d >= r) c = 0x101214FF;
			//(the glass darkens a little right at its rim)
			else if (d >= r - 3) c = 0x0A0C0E00 | (int)( 90 * (d - r + 3) / 3 + (tint == 0 ? 0 : 60) );
			else c = tint == 0 ? 0 : tint << 8 | 0x4C;
			p.drawPixel( x, y, c );
		}
		lim = r - 1;
		mark( scope, dark ? 0xA4ACB4FF : 0x14161AFF );
		t.filter( com.watabou.glwrap.Texture.NEAREST, com.watabou.glwrap.Texture.NEAREST );
		t.reload();
		return t;
	}

	private void px( int x, int y, int c ){
		if (Math.hypot( x, y ) < lim) p.drawPixel( MID + x, MID + y, c );
	}
	private void h( int a, int b, int y, int c ){ for (int x = a; x <= b; x++) px( x, y, c ); }
	private void v( int x, int a, int b, int c ){ for (int y = a; y <= b; y++) px( x, y, c ); }
	private void spot(){
		px( 0, 0, SPOT );
		px( 1, 0, SOFT ); px( -1, 0, SOFT ); px( 0, 1, SOFT ); px( 0, -1, SOFT );
	}

	private void mark( GunPart.Scope scope, int ink ){
		int e = (int) lim;
		int[] both = { -1, 1 };
		switch (scope){
			case TWO:
				h( -e, -21, 0, ink ); h( 21, e, 0, ink ); v( 0, 21, e, ink );
				arcs( 14, ink );
				px( 0, 0, RED );
				break;
			case THREE:
				h( -e, -14, 0, ink ); h( 14, e, 0, ink ); v( 0, 14, e, ink );
				for (int k : both){ h( -e, -28, k, ink ); h( 28, e, k, ink ); v( k, 28, e, ink ); }
				arcs( 8, RED );
				spot();
				break;
			case FOUR:
				h( -e, -4, 0, ink ); h( 4, e, 0, ink ); v( 0, -e, -4, ink ); v( 0, 4, e, ink );
				for (int k : both){ h( -e, -26, k, ink ); h( 26, e, k, ink ); v( k, -e, -26, ink ); }
				h( -4, 4, 9, ink ); h( -3, 3, 15, ink ); h( -2, 2, 21, ink ); h( -1, 1, 27, ink );
				for (int i = -3; i <= 3; i++) if (i != 0){ px( i, 0, RED ); px( 0, i, RED ); }
				break;
			case PSO:
				for (int i = 0; i <= 4; i++){ px( -i, i, ink ); px( i, i, ink ); }
				for (int k = 1; k < 4; k++) for (int i = 0; i <= 2; i++){ px( -i, 4 + k * 7 + i, ink ); px( i, 4 + k * 7 + i, ink ); }
				for (int i = 10; i < 40; i += 6) for (int k : both) v( i * k, i % 12 == 4 ? -3 : -1, 0, ink );
				h( -40, -8, 0, ink ); h( 8, 40, 0, ink );
				break;
			case SIX:
				h( -e, -5, 0, ink ); h( 5, e, 0, ink ); v( 0, 5, e, ink );
				for (int i = 10; i < e; i += 6){
					int t = (i - 10) / 6 % 2 == 0 ? 2 : 1;
					v( i, -t, t, ink ); v( -i, -t, t, ink ); h( -t - 1, t + 1, i, ink );
				}
				for (int k : both){ h( -e, -32, k, ink ); h( 32, e, k, ink ); }
				spot();
				break;
			case TEN:
				h( -e, -2, 0, ink ); h( 2, e, 0, ink ); v( 0, -e, -2, ink ); v( 0, 2, e, ink );
				for (int i = 6; i <= 24; i += 6) for (int k : both){
					px( i, k, ink ); px( -i, k, ink ); px( k, i, ink ); px( k, -i, ink );
					px( i + 1, k, ink ); px( -i - 1, k, ink ); px( k, i + 1, ink ); px( k, -i - 1, ink );
				}
				for (int k : both){ h( -e, -30, k, ink ); h( 30, e, k, ink ); v( k, -e, -30, ink ); v( k, 30, e, ink ); }
				break;
			case NIGHT:
				for (int i = 0; i <= 4; i++){ px( -i, i, AMBER ); px( i, i, AMBER ); }
				for (int i = 0; i < 3; i++){ px( -10 - i, 0, AMBER ); px( 10 + i, 0, AMBER ); px( -18 - i, 0, AMBER ); px( 18 + i, 0, AMBER ); }
				for (int k = 0; k < 2; k++) for (int i = 0; i <= 2; i++){ px( -i, 10 + k * 7 + i, AMBER ); px( i, 10 + k * 7 + i, AMBER ); }
				break;
		}
	}

	//a ring open above, below and on both sides
	private void arcs( int r, int c ){
		for (int q = 0; q < 360; q += 3) if (q % 90 > 18 && q % 90 < 72) px( (int) Math.round( Math.cos( Math.toRadians( q ) ) * r ), (int) Math.round( Math.sin( Math.toRadians( q ) ) * r ), c );
	}
}
