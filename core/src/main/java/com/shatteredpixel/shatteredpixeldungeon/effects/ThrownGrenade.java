/*
 * Extract Pixel Dungeon
 */
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class ThrownGrenade extends Group {

	//cells a second; how high it goes (pixels) for each cell of a leg, and at most
	private static final float SPEED = 8.5f, RISE = 3.2f, HIGHEST = 18f, HAND = 7f;
	private static final int TRAIL = 6;

	//told as it passes a point of its path, and when it is there
	public interface Way {
		void passed( int point );
		void there();
	}

	private final ArrayList<PointF> path;
	private final Way way;
	private final Image ball;
	private final Image shadow;
	private final Image[] trail = new Image[TRAIL];
	private final PointF[] was = new PointF[TRAIL * 2];
	private float gone = 0, since = 0;
	private int leg = 1;
	private boolean done = false;

	//as it lies on the floor, dark-edged so that it stands out on any ground
	public static Image look( com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind kind ){
		Image i = new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite( com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.onGround( kind.image() ) );
		i.origin.set( i.width / 2, i.height / 2 );
		return i;
	}

	public ThrownGrenade( ArrayList<PointF> path, com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGrenade.Kind kind, Way way ){
		this.path = new ArrayList<>( path );
		this.way = way;
		shadow = new Image( TextureCache.createSolid( 0xFF000000 ) );
		shadow.origin.set( 0.5f );
		add( shadow );
		for (int i = 0; i < TRAIL; i++){
			trail[i] = new Image( TextureCache.createSolid( 0xFFF2EEDD ) );
			trail[i].origin.set( 0.5f );
			trail[i].visible = false;
			add( trail[i] );
		}
		ball = look( kind );
		add( ball );
		place( path.get( 0 ), HAND );
	}

	//a round hand grenade, olive, its lever along one side: light from the upper left, a dark edge so that it stands out on any ground
	private static final String[] LOOK = {
			"...ooo...",
			"..olsso..",
			"..oosslo.",
			".obaccol.",
			"obaabcdo.",
			"oaabbcdo.",
			"obbbccdo.",
			"obcccddo.",
			".ocdddo..",
			"..oooo..." };
	private static final String LETTERS = "olsabcd";
	private static final int[] COLOURS = { 0x1A1E14FF, 0xE4E8E6FF, 0x9AA3A6FF, 0xB9C68AFF, 0x93A263FF, 0x6B7A44FF, 0x4A5630FF };

	private static Object picture(){
		String key = "thrown_grenade";
		if (!TextureCache.contains( key )){
			com.badlogic.gdx.graphics.Pixmap p = new com.badlogic.gdx.graphics.Pixmap( LOOK[0].length(), LOOK.length, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888 );
			p.setBlending( com.badlogic.gdx.graphics.Pixmap.Blending.None );
			for (int y = 0; y < LOOK.length; y++) for (int x = 0; x < LOOK[y].length(); x++){
				int c = LETTERS.indexOf( LOOK[y].charAt( x ) );
				p.drawPixel( x, y, c < 0 ? 0 : COLOURS[c] );
			}
			TextureCache.add( key, new SmartTexture( p ) );
		}
		return key;
	}

	//does he see any of the way it will go
	public static boolean seen( ArrayList<PointF> path ){
		for (int i = 1; i < path.size(); i++){
			PointF a = path.get( i - 1 ), b = path.get( i );
			int n = 1 + (int)(2 * Math.hypot( b.x - a.x, b.y - a.y ));
			for (int k = 0; k <= n; k++) if (seen( a.x + (b.x - a.x) * k / n, a.y + (b.y - a.y) * k / n )) return true;
		}
		return false;
	}

	private static boolean seen( float x, float y ){
		int w = Dungeon.level.width(), cx = Math.round( x ), cy = Math.round( y );
		return cx >= 0 && cy >= 0 && cx < w && cy < Dungeon.level.height() && Dungeon.level.heroFOV[cx + cy * w];
	}

	private void place( PointF at, float high ){
		int s = DungeonTilemap.SIZE;
		float x = (at.x + 0.5f) * s, y = (at.y + 0.6f) * s;
		boolean seen = seen( at.x, at.y );
		ball.visible = shadow.visible = seen;
		//(nearer the eye, a little larger)
		ball.scale.set( 0.72f + high / 60f );
		ball.x = x - ball.origin.x;
		ball.y = y - high - ball.origin.y;
		float wide = 7 - high * 0.12f;
		shadow.scale.set( wide, wide * 0.45f );
		shadow.x = x - 0.5f + high * 0.15f;
		shadow.y = y - 0.5f + 1;
		shadow.alpha( 0.45f - high * 0.01f );
		for (int i = was.length - 1; i > 0; i--) was[i] = was[i - 1];
		was[0] = seen ? new PointF( x, y - high ) : null;
		for (int i = 0; i < TRAIL; i++){
			PointF p = was[i * 2 + 1];
			trail[i].visible = p != null;
			if (p == null) continue;
			trail[i].scale.set( 2.4f - i * 0.3f );
			trail[i].x = p.x - 0.5f;
			trail[i].y = p.y - 0.5f;
			trail[i].alpha( 0.5f - i * 0.075f );
		}
	}

	@Override
	public synchronized void update(){
		super.update();
		if (done) return;
		since += Game.elapsed;
		gone += SPEED * Math.min( Game.elapsed, 0.05f );
		ball.angle = since * 540f;
		while (leg < path.size()){
			PointF a = path.get( leg - 1 ), b = path.get( leg );
			float len = (float)Math.hypot( b.x - a.x, b.y - a.y );
			if (gone < len){
				float t = gone / len, top = Math.min( HIGHEST, len * RISE );
				//(out of a hand, down to the ground)
				place( new PointF( a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t ), (leg == 1 ? HAND * (1 - t) : 0) + top * 4 * t * (1 - t) );
				return;
			}
			gone -= len;
			way.passed( leg );
			leg++;
		}
		done = true;
		killAndErase();
		way.there();
	}
}
