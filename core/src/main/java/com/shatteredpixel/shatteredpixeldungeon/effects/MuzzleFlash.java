package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.SkyLayer;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RaiderSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class MuzzleFlash extends Group {

	private static final float FLAME = .05f, GLOW = .12f;
	private static final int W = 10, H = 7, KINDS = 3;

	private static final String[][] SHAPES = {
			{ "..o.......", ".oy.o.....", "oyywyo....", "wwwwwyyyo.", "oyywyo....", ".oy.o.....", "..o......." },
			{ "...o......", ".oy.......", "oywwyo.o..", "wwwwwwyyyo", "oyywyo....", ".oyo......", "....o....." },
			{ "..........", "..oy.o....", "oywwyyo...", "wwwwwyo...", "oywwyyo...", "..oy..o...", ".........." } };

	//one for all the pellets of a shell
	private static int lastId = -1;
	private static float lastAt = -1;

	//in tests: how many were lit, and how bright the last glow was
	public static int lit = 0;
	public static float lastPower = 0;

	private final Image flame;
	private final Glow glow;
	private final float bright;
	private float time = 0;

	//from: where the round starts; origin: the cell it is shot from. gun: null for one that is not known
	public static void of( Char ch, TestGun gun, int origin, PointF from, PointF to ){
		Level level = Dungeon.level;
		if (level == null || ch == null || ch.id() == lastId && Game.timeTotal == lastAt) return;
		lastId = ch.id();
		lastAt = Game.timeTotal;
		float power = gun == null ? 1f : gun.flash();
		//right at the muzzle where it is drawn, if it points that way (the round itself starts clear of his body: TestGun.path)
		if (origin == ch.pos){
			PointF m = ch.sprite instanceof HeroSprite ? ((HeroSprite) ch.sprite).muzzle() : ch.sprite instanceof RaiderSprite ? ((RaiderSprite) ch.sprite).muzzle() : null;
			if (m != null){
				PointF c = ch.sprite.center();
				if (Math.hypot( m.x - from.x, m.y - from.y ) < 7 && (m.x - c.x) * (to.x - from.x) + (m.y - c.y) * (to.y - from.y) > 0) from = m;
			}
		}
		float dark = level.farSight() ? level.roofed( origin ) ? Sky.now().darkIn : Sky.now().dark : 0;
		boolean seen = ch == Dungeon.hero || level.heroFOV[ch.pos];
		if (!seen && (dark < .5f || power < .3f || !Tactics.los( Dungeon.hero.pos, origin ))) return;
		lit++;
		lastPower = power * (.35f + .65f * Math.min( 1, dark / .8f ));
		GameScene.effectOverFog( new MuzzleFlash( from, to, power, dark, gun == null ? .7f : gun.flameSize(), seen ) );
		if (seen) SkyLayer.flash( origin, from, power );
	}

	private MuzzleFlash( PointF from, PointF to, float power, float dark, float size, boolean seen ){
		float night = Math.min( 1, dark / .8f );
		bright = (.25f + .75f * power) * (.28f + .37f * night);
		add( glow = new Glow( (9 + 17 * night) * (.5f + .5f * power) * (.6f + .5f * size), bright ) );
		glow.x = from.x - glow.width() / 2;
		glow.y = from.y - glow.height() / 2;
		//(a suppressor lets no flame out)
		if (seen && power >= .3f){
			flame = new Image( picture() );
			flame.frame( Random.Int( KINDS ) * W, 0, W, H );
			flame.origin.set( 0, H / 2f );
			flame.scale.set( size * (.45f + .55f * power) );
			flame.x = from.x;
			flame.y = from.y - H / 2f;
			flame.angle = (float) Math.toDegrees( Math.atan2( to.y - from.y, to.x - from.x ) );
			flame.alpha( .8f + .2f * night );
			add( flame );
		} else flame = null;
	}

	@Override
	public void update() {
		super.update();
		time += Game.elapsed;
		if (flame != null) flame.visible = time < FLAME;
		if (time >= GLOW) killAndErase();
		else glow.am = bright * (1 - time / GLOW);
	}

	private static SmartTexture picture(){
		String key = "MuzzleFlash";
		if (TextureCache.contains( key )) return TextureCache.get( key );
		SmartTexture t = TextureCache.create( key, 32, 8 );
		Pixmap map = t.bitmap;
		map.setBlending( Pixmap.Blending.None );
		map.setColor( 0 );
		map.fill();
		for (int k = 0; k < KINDS; k++) for (int y = 0; y < H; y++) for (int x = 0; x < W; x++){
			char c = SHAPES[k][y].charAt( x );
			if (c != '.') map.drawPixel( k * W + x, y, c == 'w' ? 0xFFF8DCFF : c == 'y' ? 0xFFD870FF : 0xF08A30E0 );
		}
		return t;
	}

	//bright in the middle, softly gone toward its edge
	private static class Glow extends Image {
		private Glow( float radius, float bright ){
			super( round() );
			texture.filter( Texture.LINEAR, Texture.LINEAR );
			hardlight( 0xFFC070 );
			am = bright;
			scale.set( radius * 2 / 64 );
		}
		private static SmartTexture round(){
			String key = "MuzzleGlow";
			if (TextureCache.contains( key )) return TextureCache.get( key );
			SmartTexture t = TextureCache.create( key, 64, 64 );
			t.bitmap.setBlending( Pixmap.Blending.None );
			for (int y = 0; y < 64; y++) for (int x = 0; x < 64; x++){
				double k = Math.max( 0, 1 - Math.hypot( x - 31.5, y - 31.5 ) / 31 );
				t.bitmap.drawPixel( x, y, 0xFFFFFF00 | (int) Math.round( 255 * k * k ) );
			}
			return t;
		}
		@Override
		public void draw() {
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	//(a cell of the map in the world, for the streak of a round over the dark)
	static boolean seenAt( float x, float y ){
		Level level = Dungeon.level;
		int cx = (int)(x / DungeonTilemap.SIZE), cy = (int)(y / DungeonTilemap.SIZE);
		return level != null && cx >= 0 && cy >= 0 && cx < level.width() && cy < level.height() && level.heroFOV[cx + cy * level.width()];
	}
}
