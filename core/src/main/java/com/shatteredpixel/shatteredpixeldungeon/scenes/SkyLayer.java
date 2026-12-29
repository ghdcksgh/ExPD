package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Eyes;
import com.shatteredpixel.shatteredpixeldungeon.actors.Sky;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GunnerDummy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class SkyLayer extends Image {

	private static final int S = DungeonTilemap.SIZE, SIDE = 128;
	private static final int WARM = 0xFFE4B0, COLD = 0xEAF2FF;

	private final Pixmap map;
	private int per = 2, ox = Integer.MIN_VALUE, oy;
	private Sky shown = null;
	private float hx, hy, way;
	private boolean[] field = null;
	private int fieldPos = -1;
	private long stamp = 0;
	private float wait = 0;
	//what the whole costs, for the checks (nanoseconds, pictures painted)
	public static long spent = 0, painted = 0;

	public SkyLayer(){
		super();
		String key = "SkyLayer";
		SmartTexture t = TextureCache.contains( key ) ? TextureCache.get( key ) : TextureCache.create( key, SIDE, SIDE );
		map = t.bitmap;
		map.setBlending( Pixmap.Blending.None );
		texture( t );
		t.filter( Texture.LINEAR, Texture.LINEAR );
		visible = false;
	}

	//where the light in his hands points; true if it moved
	private boolean turn(){
		Hero hero = Dungeon.hero;
		if (hero.sprite == null) return false;
		PointF c = hero.sprite.center();
		float to = Eyes.heroWay;
		PointF aim = RecoilAim.aimsAt();
		if (aim != null) to = (float) Math.atan2( (aim.y + .5f) * S - c.y, (aim.x + .5f) * S - c.x );
		else if (DeviceCompat.isDesktop()){
			PointF p = PointerEvent.currentHoverPos();
			PointF w = Camera.main.screenToCamera( (int) p.x, (int) p.y );
			if (Math.hypot( w.x - c.x, w.y - c.y ) > 4) to = (float) Math.atan2( w.y - c.y, w.x - c.x );
		} else {
			int f = Tactics.facing(), w = Dungeon.level.width();
			if (f != 0) to = (float) Math.atan2( f > 1 ? 1 : f < -1 ? -1 : 0, Math.abs( f ) == 1 ? f : f == w + 1 || f == 1 - w ? 1 : f == w - 1 || f == -w - 1 ? -1 : 0 );
		}
		float d = to - Eyes.heroWay;
		while (d > Math.PI) d -= 2 * Math.PI;
		while (d < -Math.PI) d += 2 * Math.PI;
		if (Math.abs( d ) < .004f) return false;
		Eyes.heroWay += d * Math.min( 1f, Game.elapsed * 22f );
		return true;
	}

	@Override
	public void update() {
		super.update();
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		Sky sky = Sky.now();
		visible = sky != Sky.DAY && hero != null && level != null && level.farSight() && hero.sprite != null;
		if (hero == null || level == null || !level.farSight()) return;
		boolean lamp = Eyes.lamp( hero ) != null;
		boolean moved = lamp && turn();
		if (!visible) return;
		long at = System.nanoTime();

		//whom his light falls on now (only while nobody else is moving)
		wait -= Game.elapsed;
		if (lamp && moved && hero.ready && wait <= 0){
			wait = .06f;
			if (Eyes.again( level )) GameScene.afterObserve();
		}

		Camera cam = Camera.main;
		int cells = (int) Math.ceil( Math.max( cam.width, cam.height ) / S ) + 3;
		int p = cells * 2 <= SIDE ? 2 : 1;
		int x0 = (int) Math.floor( cam.scroll.x / S ) - 1, y0 = (int) Math.floor( cam.scroll.y / S ) - 1;
		PointF c = hero.sprite.center();
		long now = stamp( level );
		boolean scoped = RecoilAim.glass() == GunPart.Scope.NIGHT;
		//(while only his light turns, thirty times a second are enough: half the work on a phone)
		since += Game.elapsed;
		if (flashLeft > 0) flashLeft -= Game.elapsed;
		boolean flares = flashLeft > 0 && flashFrom >= 0 && flashFrom < level.length();
		if ((flares || hadFlash) && since >= .03f || sky != shown || p != per || x0 != ox || y0 != oy || lamp && since >= .03f && (Math.abs( c.x - hx ) + Math.abs( c.y - hy ) > .5f || Math.abs( Eyes.heroWay - way ) > .006f) || now != stamp || scoped || hadGlass){
			since = 0;
			shown = sky;
			per = p;
			ox = x0;
			oy = y0;
			hx = c.x;
			hy = c.y;
			way = Eyes.heroWay;
			stamp = now;
			hadGlass = scoped;
			hadFlash = flares;
			paint( level, hero, sky, scoped );
			painted++;
		}
		spent += System.nanoTime() - at;
	}
	private boolean hadGlass = false, hadFlash = false;

	private int fogs = -1;

	@Override
	public void draw() {
		if (fogs != com.shatteredpixel.shatteredpixeldungeon.tiles.FogOfWar.changes && ox != Integer.MIN_VALUE && Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.sprite != null && shown != null){
			long at = System.nanoTime();
			paint( Dungeon.level, Dungeon.hero, shown, hadGlass );
			painted++;
			spent += System.nanoTime() - at;
		}
		super.draw();
	}

	//a gun's muzzle lights what is near for a moment (MuzzleFlash): the last one only, at (x, y) cells, seen from the cell it was fired from
	private static final float FLASH = .14f;
	private static int flashFrom = -1;
	private static float flashX, flashY, flashPower, flashLeft = 0;
	private boolean[] flashField = null;
	private int flashFieldAt = -1;

	public static void flash( int from, PointF at, float power ){
		flashFrom = from;
		flashX = at.x / S - .5f;
		flashY = at.y / S - .5f;
		flashPower = power;
		flashLeft = FLASH;
	}

	private void flare( Level level ){
		int w = level.width(), h = level.height(), r = 5, way = 2 * r + 1;
		if (flashField == null || flashFieldAt != flashFrom){
			flashField = new boolean[way * way];
			flashFieldAt = flashFrom;
			for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++){
				int cx = flashFrom % w + x, cy = flashFrom / w + y;
				if (cx >= 0 && cy >= 0 && cx < w && cy < h) flashField[x + r + (y + r) * way] = reached( level, flashFrom, cx + cy * w );
			}
		}
		float reach = 1.5f + 3f * flashPower, bright = .62f * (.35f + .65f * flashPower) * flashLeft / FLASH;
		for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++){
			if (!flashField[x + r + (y + r) * way]) continue;
			int cx = flashFrom % w + x, cy = flashFrom / w + y;
			for (int py = 0; py < per; py++) for (int px = 0; px < per; px++){
				double d = Math.hypot( cx + (px + .5f) / per - .5f - flashX, cy + (py + .5f) / per - .5f - flashY );
				if (d < reach) put( (cx - ox) * per + px, (cy - oy) * per + py, smooth( (float) (1 - d / reach) ) * bright );
			}
		}
	}
	private float since = 0;

	//changes whenever a light other than his does, or what he can see
	private long stamp( Level level ){
		long s = Dungeon.hero.pos * 31L + (Eyes.lamp( Dungeon.hero ) == null ? 0 : Eyes.lamp( Dungeon.hero ).ordinal() + 1);
		for (Mob mob : level.mobs) if (mob instanceof GunnerDummy && Eyes.lamp( mob ) != null && near( mob.pos, level )) s = s * 131 + mob.pos * 64L + Math.round( ((GunnerDummy) mob).lookWay() * 8 );
		return s;
	}

	private boolean near( int cell, Level level ){
		int w = level.width(), h = Dungeon.hero.pos;
		return Math.abs( cell % w - h % w ) < 34 && Math.abs( cell / w - h / w ) < 26;
	}

	private final float[] light = new float[SIDE * SIDE];

	private static float smooth( float v ){ return v * v * (3 - 2 * v); }

	private void paint( Level level, Hero hero, Sky sky, boolean scoped ){
		fogs = com.shatteredpixel.shatteredpixeldungeon.tiles.FogOfWar.changes;
		int w = level.width(), h = level.height(), side = SIDE / per;
		java.util.Arrays.fill( light, 0 );
		//the street lamps that still burn
		for (int y = 0; y < side; y++) for (int x = 0; x < side; x++){
			int cx = ox + x, cy = oy + y;
			if (cx < 0 || cy < 0 || cx >= w || cy >= h) continue;
			float[] l = level.lampAt( cx + cy * w );
			if (l == null) continue;
			for (int py = 0; py < per; py++) for (int px = 0; px < per; px++){
				double d = Math.hypot( cx + (px + .5f) / per - l[0], cy + (py + .5f) / per - l[1] );
				put( x * per + px, y * per + py, smooth( (float) Math.max( 0, 1 - d / l[2] ) ) * .85f );
			}
		}
		for (Mob mob : level.mobs) if (mob instanceof GunnerDummy && Eyes.lamp( mob ) != null && near( mob.pos, level )) cone( level, Eyes.lamp( mob ), mob.pos, mob.pos % w, mob.pos / w, ((GunnerDummy) mob).lookWay(), false );
		GunPart.Kind lamp = Eyes.lamp( hero );
		if (lamp != null) cone( level, lamp, hero.pos, hx / S - .5f, hy / S - .5f, Eyes.heroWay, true );
		if (hadFlash) flare( level );
		if (scoped){
			PointF g = RecoilAim.aimsAt();
			float r = GunPart.Scope.NIGHT.glass;
			if (g != null) for (int y = 0; y < SIDE; y++) for (int x = 0; x < SIDE; x++) if (Math.hypot( ox + (x + .5f) / per - .5f - g.x, oy + (y + .5f) / per - .5f - g.y ) < r + .8f) light[x + y * SIDE] = 2;
		}

		int cr = sky.color >> 16 & 255, cg = sky.color >> 8 & 255, cb = sky.color & 255;
		int lit = lamp != null && lamp.glare() > 0 ? COLD : WARM;
		int lr = lit >> 16 & 255, lg = lit >> 8 & 255, lb = lit & 255;
		for (int y = 0; y < side; y++) for (int x = 0; x < side; x++){
			int cx = ox + x, cy = oy + y;
			boolean out = cx < 0 || cy < 0 || cx >= w || cy >= h;
			//(it lies over the fog: what he has never seen stays black)
			boolean known = !out && known( level, cx, cy, w, h );
			float dark = !known ? 0 : level.roofed( cx + cy * w ) ? sky.darkIn : sky.dark;
			for (int py = 0; py < per; py++) for (int px = 0; px < per; px++){
				float l = light[x * per + px + (y * per + py) * SIDE];
				if (l >= 2){
					map.drawPixel( x * per + px, y * per + py, 0 );
					continue;
				}
				//(the lit part keeps a little of the light's colour)
				float a = dark * (1 - l) + .07f * l * Math.min( 1f, dark * 2 );
				float k = a <= 0 ? 0 : .07f * l * Math.min( 1f, dark * 2 ) / a;
				int r = Math.round( cr + (lr - cr) * k ), g = Math.round( cg + (lg - cg) * k ), b = Math.round( cb + (lb - cb) * k );
				map.drawPixel( x * per + px, y * per + py, r << 24 | g << 16 | b << 8 | Math.round( a * 255 ) );
			}
		}
		if (texture.id == -1) texture.bitmap( map );
		else texture.rows( map, 0, SIDE );
		texture.filter( Texture.LINEAR, Texture.LINEAR );
		frame( 0, 0, SIDE, SIDE );
		x = ox * S;
		y = oy * S;
		scale.set( S / (float) per );
	}

	//seen, or what stands high there may be of something seen (its foot up to three cells below)
	private static boolean known( Level level, int cx, int cy, int w, int h ){
		for (int y = cy; y <= Math.min( h - 1, cy + 3 ); y++) for (int x = Math.max( 0, cx - 1 ); x <= Math.min( w - 1, cx + 1 ); x++) if (level.visited[x + y * w] || level.mapped[x + y * w]) return true;
		return false;
	}

	private void put( int x, int y, float v ){
		if (x < 0 || y < 0 || x >= SIDE || y >= SIDE) return;
		int i = x + y * SIDE;
		//(two lights on one spot: brighter, never past full)
		light[i] = 1 - (1 - light[i]) * (1 - v);
	}

	//what a light on somebody's gun reaches: where he could see to
	private void cone( Level level, GunPart.Kind lamp, int pos, float fx, float fy, float to, boolean his ){
		int w = level.width(), h = level.height(), r = lamp.light() + 1;
		int x0 = Math.max( Math.max( 0, ox ), pos % w - r ), x1 = Math.min( Math.min( w - 1, ox + SIDE / per - 1 ), pos % w + r );
		int y0 = Math.max( Math.max( 0, oy ), pos / w - r ), y1 = Math.min( Math.min( h - 1, oy + SIDE / per - 1 ), pos / w + r );
		int way = 2 * r + 1;
		if (his && (field == null || fieldPos != pos || field.length != way * way)){
			//(worked out once for each cell he stands in)
			field = new boolean[way * way];
			fieldPos = pos;
			for (int y = -r; y <= r; y++) for (int x = -r; x <= r; x++){
				int cx = pos % w + x, cy = pos / w + y;
				if (cx >= 0 && cy >= 0 && cx < w && cy < h) field[x + r + (y + r) * way] = reached( level, pos, cx + cy * w );
			}
		}
		double half = Math.toRadians( lamp.beam() ), cos = Math.cos( half + .12 ), ux = Math.cos( to ), uy = Math.sin( to );
		for (int cy = y0; cy <= y1; cy++) for (int cx = x0; cx <= x1; cx++){
			double dx = cx - fx, dy = cy - fy, d = Math.hypot( dx, dy );
			if (d > r || d > 3 && (dx * ux + dy * uy) / d < cos - .08) continue;
			if (his ? !field[cx - pos % w + r + (cy - pos / w + r) * way] : !reached( level, pos, cx + cy * w )) continue;
			for (int py = 0; py < per; py++) for (int px = 0; px < per; px++){
				float x = cx + (px + .5f) / per - .5f, y = cy + (py + .5f) / per - .5f;
				float v = beam( lamp, x - fx, y - fy, to );
				if (v > .004f) put( (cx - ox) * per + px, (cy - oy) * per + py, v );
			}
		}
	}

	private static boolean reached( Level level, int from, int cell ){
		if (from == cell || Tactics.los( from, cell )) return true;
		//a wall is lit by what falls on the cell before it
		if (!level.losBlocking[cell]) return false;
		int w = level.width();
		for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int c = cell + n;
			if (c < 0 || c >= level.length() || Math.abs( c % w - cell % w ) > 1 || level.losBlocking[c]) continue;
			if (Tactics.los( from, c ) && Math.hypot( c % w - from % w, c / w - from / w ) < Math.hypot( cell % w - from % w, cell / w - from / w )) return true;
		}
		return false;
	}

	//soft at its edge and toward its end, brighter in the middle, and a little round his feet
	private static float beam( GunPart.Kind lamp, float dx, float dy, float way ){
		double d = Math.hypot( dx, dy );
		float spill = smooth( (float) Math.max( 0, 1 - d / 2.4 ) ) * .55f;
		if (d >= lamp.light()) return spill;
		double off = Math.abs( Math.atan2( dy, dx ) - way ) % (2 * Math.PI);
		if (off > Math.PI) off = 2 * Math.PI - off;
		float side = smooth( (float) Math.max( 0, Math.min( 1, (Math.toRadians( lamp.beam() ) - off) / Math.toRadians( lamp.beam() * .55 ) ) ) );
		float end = smooth( (float) Math.min( 1, (lamp.light() - d) / (lamp.light() * .6) ) );
		return Math.max( spill, side * end * (lamp.glare() > 0 ? 1f : .92f) );
	}

	//---- the rain, out in the open only

	public static class Rain extends Dots {

		private static final int DROPS = 54;
		private final float[] x = new float[DROPS], y = new float[DROPS], t = new float[DROPS], life = new float[DROPS];

		@Override
		public void update() {
			super.update();
			clear();
			Level level = Dungeon.level;
			if (Sky.now() != Sky.RAIN || level == null || !level.farSight()) return;
			Camera cam = Camera.main;
			int w = level.width();
			for (int i = 0; i < DROPS; i++){
				if ((t[i] += Game.elapsed) >= life[i]){
					t[i] = 0;
					life[i] = Random.Float( .26f, .42f );
					x[i] = cam.scroll.x + Random.Float( cam.width );
					y[i] = cam.scroll.y + Random.Float( cam.height );
					int cx = (int)(x[i] / S), cy = (int)(y[i] / S), cell = cx + cy * w;
					if (cx < 0 || cy < 0 || cx >= w || cy >= level.height() || level.roofed( cell ) || !level.visited[cell]) life[i] = 0;
				}
				if (life[i] == 0) continue;
				float k = t[i] / life[i];
				//falling onto that spot, then a small splash
				if (k < .7f){
					float up = (.7f - k) / .7f * 34;
					block( x[i] + up * .16f, y[i] - up - 5, .5f, 5.5f, 0xD5DEE8, .34f );
				} else {
					float o = (k - .7f) / .3f * 2.2f;
					block( x[i] - o - .5f, y[i], 1f, .5f, 0xD5DEE8, .38f );
					block( x[i] + o, y[i], 1f, .5f, 0xD5DEE8, .38f );
				}
			}
		}
	}
}
