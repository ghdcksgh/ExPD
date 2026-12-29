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
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Raid;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;

import com.badlogic.gdx.graphics.Pixmap;

import java.util.Arrays;
import java.util.Calendar;

public class CampLevel extends Level {

	public static final int BRANCH = 1;

	public static final String GROUND = "environment/camp_ground.png";
	public static final String UPPER  = "environment/camp_upper.png";
	public static final String THINGS = "environment/camp_things.png"; //fire 4 frames, broken gate 10 frames, circle

	private static final int T = 16;
	private static final int W = 48, H = 30;
	//the camp itself lies in the middle of a dark forest, so no edge of the map comes into view
	private static final int OX = 14, OY = 9;

	private static final String[] MAP = {
			"####################",
			"####################",
			"#.#..##.#...#.##.###",
			"#r.#.....TTT..r....#",
			"#..................#",
			"#..SSS.....b.......#",
			"#.............GGG..#",
			"#........F.ll......#",
			"#..rr.ll...........#",
			"#.C..r......P...C..#",
			"#CC...........r.CCC#",
			"#CCCC..CLCCC...CCCC#",
			"#CCCCCCCCCCCCCCCCCC#",
			"#CCCCCCCCCCCCCCCCCC#",
			"#CCCCCCCCCCCCCCCCCC#",
	};
	private static final int LADDER = cellOf( 8, 11 ), CIRCLE = cellOf( 12, 9 );
	//where the hero stands at first, and where they come out of the gate
	private static final int START = cellOf( 8, 9 ), GATE_FRONT = cellOf( 15, 7 );
	private static final int FIRE = cellOf( 9, 7 ), GATE = cellOf( 15, 6 );

	//x, y counted from the camp's own top-left corner
	private static int cellOf( int x, int y ){
		return (y + OY) * W + x + OX;
	}

	private static char at( int cell ){
		int x = cell % W - OX, y = cell / W - OY;
		if (x >= 0 && y >= 0 && y < MAP.length && x < MAP[y].length()) return MAP[y].charAt( x );
		return y < 11 ? '#' : 'C';
	}

	public static boolean isStorage( int cell ){
		return at( cell ) == 'S';
	}

	//does someone standing here reach the storage?
	public static boolean nearStorage( int pos ){
		for (int dy = -1; dy <= 1; dy++){
			for (int dx = -1; dx <= 1; dx++){
				if (isStorage( pos + dx + dy*W )) return true;
			}
		}
		return false;
	}

	{
		color1 = 0xB99A58;
		color2 = 0xE2C987;
	}

	private void lay(){
		for (int c = 0; c < length(); c++){
			switch (at( c )){
				case '.': case 'P': map[c] = Terrain.EMPTY; break;
				case 'L': map[c] = Terrain.EXIT; break;
				default:  map[c] = Terrain.CUSTOM_DECO; break; //solid, does not block sight
			}
		}
	}

	//a saved camp follows the present map, too
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		lay();
		buildFlagMaps();
	}

	@Override
	protected boolean build() {
		setSize( W, H );
		lay();
		transitions.add( new LevelTransition( this, LADDER, LevelTransition.Type.REGULAR_EXIT,
				2, 0, LevelTransition.Type.REGULAR_ENTRANCE ) );
		transitions.add( new LevelTransition( this, CIRCLE, LevelTransition.Type.BRANCH_ENTRANCE,
				1, 0, LevelTransition.Type.BRANCH_EXIT ) );
		customTiles.add( new Things() );
		//the player's own place: there is nothing to discover
		Arrays.fill( visited, true );
		Arrays.fill( mapped, true );
		return true;
	}

	//these two are only places to arrive at, not ways out
	@Override
	public LevelTransition getTransition( LevelTransition.Type type ) {
		if (type == null || type == LevelTransition.Type.REGULAR_ENTRANCE){
			return new LevelTransition( this, type == null || (Raid.returning() && !Raid.returningByGate()) ? START : GATE_FRONT,
					LevelTransition.Type.REGULAR_ENTRANCE, 1, 0, null );
		}
		return super.getTransition( type );
	}

	@Override
	public void cleanWalls() {
		discoverable = new boolean[length()];
		Arrays.fill( discoverable, true );
	}

	//all of it is open and well known, so the hero sees all of it
	@Override
	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		super.updateFieldOfView( c, fieldOfView );
		if (c == Dungeon.hero && c.isAlive()) Arrays.fill( fieldOfView, true );
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS; //all of it lies under the picture
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	//--- what is drawn

	@Override
	public Group addVisuals() {
		Group g = super.addVisuals();
		flashStart = Raid.returningByGate() ? 0 : -1;
		g.add( new Image( GROUND ) );
		g.add( new Circle() );
		g.add( new HeroShadow() );
		g.add( new Moving( false, true ) );
		g.add( new Moving( true, true ) );
		return g;
	}

	@Override
	public Group addWallVisuals() {
		Group g = super.addWallVisuals();
		g.add( new Image( UPPER ) );
		g.add( new Moving( false, false ) );
		g.add( new Moving( true, false ) );
		g.add( new Smoke() );
		g.add( new Daylight() );
		g.add( new Firelight() );
		if (flashStart >= 0){
			g.add( new Glow( GATE, -6, 78, 0x6ED6D6, 0.35f ){
				@Override
				float strength() {
					float t = flashTime();
					return t < FLASH ? 1 : Math.max( 0, 1 - (t - FLASH) / FADE );
				}
			} );
			g.add( new Homecoming() );
		}
		return g;
	}

	//the broken gate lights up for a moment as the hero comes out of it, then goes out again. Seconds
	private static final float FLASH = 1.0f, FADE = 0.7f;
	private static float flashStart = -1; //-1 no flash, 0 about to begin, then the time it began

	private static float flashTime(){
		if (flashStart < 0) return FLASH + FADE;
		return flashStart == 0 ? 0 : Game.timeTotal - flashStart;
	}

	private static int gateFrame(){
		float t = flashTime();
		if (t < FLASH) return 6 + (int)(t * 8) % 4;
		if (t < FLASH + FADE) return 5 - Math.min( 4, (int)((t - FLASH) / FADE * 5) );
		return 0;
	}

	//starts the flash once the camp is on screen, and tells how the raid went when it is over
	private static class Homecoming extends Group {
		@Override
		public void update() {
			super.update();
			if (flashStart == 0){
				flashStart = Game.timeTotal;
				CellEmitter.center( GATE ).burst( Speck.factory( Speck.LIGHT ), 12 );
			} else if (flashTime() >= FLASH + FADE){
				flashStart = -1;
				Raid.showReport();
				killAndErase();
			}
		}
	}

	//the fire or the gate: the whole of it under characters, the part above its own cells once more over them
	private static class Moving extends Image {
		private final boolean gate, lower;
		private int shown = -1;

		Moving( boolean gate, boolean lower ){
			super( THINGS );
			this.gate = gate;
			this.lower = lower;
			int cell = gate ? GATE : FIRE;
			x = (cell % W) * T + 8 - (gate ? 24 : 12);
			y = (cell / W) * T + (gate ? -30 : -7);
			show();
		}

		private void show(){
			int f = gate ? gateFrame() : fireFrame();
			if (f == shown) return;
			shown = f;
			if (gate) frame( f * 48, 0, 48, lower ? 48 : 30 );
			else      frame( f * 24, 48, 24, lower ? 26 : 7 );
		}

		@Override
		public void update() {
			super.update();
			show();
		}
	}

	private static class Circle extends Image {
		Circle(){
			super( THINGS, 96, 48, T, T );
			x = (CIRCLE % W) * T;
			y = (CIRCLE / W) * T;
		}
		@Override
		public void update() {
			super.update();
			alpha( 0.8f + 0.2f * (float)Math.sin( Game.timeTotal * 2 ) );
		}
	}

	private static final float[][] SKY = {
			{ 0,     84,  96, 160, 1f },
			{ 4.8f,  88, 100, 166, 1f },
			{ 6.3f, 242, 194, 188, .65f },
			{ 8,    255, 244, 222, 0 },
			{ 12,   255, 255, 255, 0 },
			{ 15.5f,255, 242, 212, 0 },
			{ 17,   255, 212, 165, 0 },
			{ 17.8f,255, 196, 140, .60f },
			{ 19,   198, 140, 160, .90f },
			{ 20.5f,104, 100, 160, 1f },
			{ 24,    84,  96, 160, 1f } };

	//red, green and blue from 0 to 1, and the strength of the fire
	static float[] sky( float hour ){
		int i = 0;
		while (i < SKY.length - 2 && SKY[i+1][0] < hour) i++;
		float t = Math.max( 0, Math.min( 1, (hour - SKY[i][0]) / (SKY[i+1][0] - SKY[i][0]) ) );
		float[] s = new float[4];
		for (int k = 0; k < 4; k++){
			s[k] = SKY[i][k+1] + (SKY[i+1][k+1] - SKY[i][k+1]) * t;
			if (k < 3) s[k] = Math.round( s[k] ) / 255f;
		}
		return s;
	}

	private static float[] sky;
	private static float skyUntil;

	private static float[] skyNow(){
		//looks at the clock every few seconds
		if (sky == null || Game.timeTotal >= skyUntil || Game.timeTotal < skyUntil - 5){
			skyUntil = Game.timeTotal + 5;
			Calendar now = Calendar.getInstance();
			sky = sky( now.get( Calendar.HOUR_OF_DAY ) + now.get( Calendar.MINUTE ) / 60f );
		}
		return sky;
	}

	private static boolean burns(){
		return skyNow()[3] > 0;
	}

	//1 in the middle of the gate's light, 0 at its edge, in a few steps
	private static float reach( float dx, float dy, int radius ){
		float d = (float)Math.hypot( dx, dy * 1.12f ) / radius;
		return d >= 1 ? 0 : Math.round( (1-d)*(1-d)*(1 + 2*d) * 12 ) / 12f;
	}

	private static class Daylight extends Image {
		private float[] painted;

		Daylight(){
			texture( TextureCache.create( "campDaylight", W*T, H*T ) );
			texture.filter( Texture.NEAREST, Texture.NEAREST );
			paint();
		}

		private void paint(){
			float[] s = skyNow();
			if (Arrays.equals( painted, s )) return;
			painted = s;
			Pixmap pm = texture.bitmap;
			pm.setBlending( Pixmap.Blending.None );
			pm.setColor( s[0], s[1], s[2], 1 );
			pm.fill();
			//round the fire it is left out: Firelight does that part
			pm.setColor( 1, 1, 1, 1 );
			if (s[3] > 0) pm.fillRectangle( FIRE_X - around(), FIRE_Y - around(), around()*2, around()*2 );
			texture.bitmap( pm );
		}

		@Override
		public void update() {
			super.update();
			paint();
		}

		@Override
		public void draw() {
			Blending.setMultiplyMode();
			super.draw();
			Blending.setNormalMode();
		}
	}


	public static final String LIGHT = "environment/camp_light.png";

	private static final int FIRE_X = (FIRE % W) * T + 8, FIRE_Y = (FIRE / W) * T + 9;
	//half the square the light is drawn in, and how far it reaches
	private static int around(){
		return TextureCache.get( LIGHT ).width / 2;
	}
	private static int reach(){
		return around() - 13;
	}
	//the light is painted this many times a second
	private static final float RATE = 15;

	//smooth noise, -1 to 1: about one swell for each step of t
	private static float noise( float t, int seed ){
		int i = (int)Math.floor( t );
		float f = t - i, s = f*f*(3 - 2*f);
		return hash( i, seed )*(1 - s) + hash( i + 1, seed )*s;
	}

	private static float hash( int i, int seed ){
		int h = i*374761393 + seed*668265263;
		h = (h ^ (h >>> 13)) * 1274126177;
		return ((h ^ (h >>> 16)) & 0xFFFF) / 32767.5f - 1;
	}

	//the flames change their shape now sooner, now later, and sometimes fall back into the last one
	private static int flame;
	private static float flameUntil;

	private static final int OUT = 5;

	private static int fireFrame(){
		if (!burns()) return OUT;
		float t = Game.timeTotal;
		if (t >= flameUntil || t < flameUntil - 1){
			flameUntil = t + 0.2f + 0.08f * hash( (int)(t * 100), 31 );
			flame = (flame + (hash( (int)(t * 100), 32 ) > 0.5f ? 3 : 1)) % 4;
		}
		return flame;
	}

	//how strong the fire burns now, about 1
	private static float burning(){
		float t = Game.timeTotal;
		return 1 + 0.10f*noise( t * 0.45f, 1 ) + 0.05f*noise( t * 1.1f, 2 ) + 0.02f*noise( t * 3f, 3 );
	}

	//how far it reaches each way
	private static final int WAYS = 256;
	private static float[] reaches( float[] to ){
		float t = Game.timeTotal, all = 1 + 0.05f*noise( t * 0.35f, 4 );
		float[] a = new float[6];
		int reach = reach();
		for (int k = 0; k < 6; k++) a[k] = (0.085f - 0.011f*k) * noise( t * (0.3f + 0.05f*k), 5 + k );
		for (int i = 0; i < WAYS; i++){
			double w = i * 2*Math.PI / WAYS;
			float r = all;
			for (int k = 0; k < 3; k++) r += a[k*2]*Math.cos( w*(k+1) ) + a[k*2+1]*Math.sin( w*(k+1) );
			to[i] = r * reach;
		}
		return to;
	}

	//the hour's light around the fire, which holds it back, with the warm colour of the fire in it
	private static class Firelight extends Image {
		//how far each pixel is from the fire, which way, and how much of the fire it sees
		private final int side = around()*2;
		private final float[] far = new float[side*side];
		private final short[] way = new short[side*side];
		private final int[] sees = new int[side*side];

		private final float[] light = new float[side*side], reaches = new float[WAYS];
		private final int[] dark = new int[side*side], glow = new int[side*side];
		private final Image warm;
		private float next;

		Firelight(){
			Pixmap pm = TextureCache.get( LIGHT ).bitmap;
			for (int j = 0, i = 0; j < side; j++) for (int x = 0; x < side; x++, i++){
				float dx = x - side/2 + 0.5f, dy = (j - side/2 + 0.5f) * 1.12f;
				far[i] = (float)Math.hypot( dx, dy );
				way[i] = (short)(Math.round( Math.atan2( dy, dx ) / (2*Math.PI) * WAYS ) & (WAYS-1));
				sees[i] = pm.getPixel( x, j );
			}
			picture( this, "campFire" );
			warm = new Image();
			picture( warm, "campWarm" );
			paint();
		}

		private static void picture( Image image, String key ){
			SmartTexture tex = TextureCache.create( key + around(), around()*2, around()*2 );
			tex.filter( Texture.NEAREST, Texture.NEAREST );
			tex.bitmap.setBlending( Pixmap.Blending.None );
			image.texture( tex );
			image.x = FIRE_X - around();
			image.y = FIRE_Y - around();
		}

		private void paint(){
			float[] s = skyNow();
			visible = s[3] > 0;
			if (!visible) return;
			float burning = burning(), lean = noise( Game.timeTotal * 0.6f, 20 );
			reaches( reaches );
			//the picture leaves room for walls that face the fire: 1/1.6 is the ground in full light
			float left = 1.6f*(1 - lean)/4/255, right = 1.6f*(1 + lean)/4/255, mid = 1.6f*0.5f/255;
			for (int i = 0; i < light.length; i++){
				float d = far[i] / reaches[way[i]];
				if (d >= 1){
					light[i] = 0;
				} else {
					int c = sees[i];
					light[i] = Math.min( 1, Math.min( 1, (1-d)*(1-d)*(1 + 2*d) * burning ) * ((c >>> 24)*left + (c >> 16 & 0xFF)*mid + (c >> 8 & 0xFF)*right) );
				}
				float a = 1 - light[i] * s[3] * 0.95f;
				dark[i] = (int)(255*(1 - (1 - s[0])*a) + 0.5f) << 24 | (int)(255*(1 - (1 - s[1])*a) + 0.5f) << 16
						| (int)(255*(1 - (1 - s[2])*a) + 0.5f) << 8 | 0xFF;
				glow[i] = 0xFF9646 << 8 | (int)(255 * 0.22f * s[3] * light[i] + 0.5f);
			}
			fill( texture, dark );
			fill( warm.texture, glow );
		}

		private static void fill( SmartTexture tex, int[] pixels ){
			tex.bitmap.getPixels().asIntBuffer().put( pixels );
			tex.bitmap( tex.bitmap );
		}

		@Override
		public void update() {
			super.update();
			if (Game.timeTotal >= next || Game.timeTotal < next - 1){
				next = Game.timeTotal + 1/RATE;
				paint();
			}
		}

		@Override
		public void draw() {
			Blending.setMultiplyMode();
			super.draw();
			Blending.setNormalMode();
			warm.camera = camera();
			warm.draw();
		}
	}

	//a thread of smoke over the ashes while the fire is out: one unbroken ribbon, a row of pixels at each height. Its bends
	// climb with it, and it grows wider and thinner the higher it gets
	private static class Smoke extends Group {
		private static final int HIGH = 40;

		Smoke(){
			for (int h = 0; h < HIGH; h++) add( new ColorBlock( 2, 1, 0xFFEDEAE6 ) );
			update();
		}

		@Override
		public void update() {
			super.update();
			visible = !burns();
			if (!visible) return;
			float time = Game.timeTotal, wind = 4 + 4*noise( time * 0.2f, 40 );
			for (int h = 0; h < HIGH; h++){
				ColorBlock b = (ColorBlock) members.get( h );
				float up = h / (float)HIGH, climbs = time * 0.55f - h * 0.085f;
				float bend = wind * up*up + 3.2f*(float)Math.sqrt( up ) * noise( climbs, 41 ) * Math.min( 1, h/5f );
				float wide = 2 + 2.4f*up + 0.8f * noise( climbs * 1.3f, 42 ) * up;
				int w = Math.round( wide );
				b.size( w, 1 );
				b.x = FIRE_X - 1 + Math.round( bend - (wide - 2)/2 );
				b.y = FIRE_Y - 2 - h;
				b.am = 0.55f * Math.min( 1, (h + 1)/4f ) * (1 - up) * (0.85f + 0.15f * noise( climbs, 43 ));
			}
		}
	}

	//the shadow the hero casts, away from the fire. It lies on the ground, under whoever stands there
	private static class HeroShadow extends Image {
		private static final int LONG = 72, SIZE = LONG*2;
		private final int[] pixels = new int[SIZE*SIZE];
		private float next;

		HeroShadow(){
			SmartTexture tex = TextureCache.create( "campShadow", SIZE, SIZE );
			tex.filter( Texture.NEAREST, Texture.NEAREST );
			tex.bitmap.setBlending( Pixmap.Blending.None );
			texture( tex );
			visible = false;
		}

		@Override
		public void update() {
			super.update();
			CharSprite hero = Dungeon.hero == null ? null : Dungeon.hero.sprite;
			if (hero == null || !hero.visible){
				visible = false;
				return;
			}
			//their feet
			int fx = Math.round( hero.x + hero.width()/2 ), fy = Math.round( hero.y + hero.height() ) - 2;
			boolean moved = fx - LONG != x || fy - LONG != y;
			if (!moved && Game.timeTotal < next && Game.timeTotal >= next - 1) return;
			next = Game.timeTotal + 1/RATE;
			x = fx - LONG;
			y = fy - LONG;

			float[] s = skyNow();
			float gone = (float)Math.hypot( fx - FIRE_X, (fy - FIRE_Y) * 1.12f );
			visible = s[3] > 0 && gone > 4 && gone < reach();
			if (!visible) return;
			float fireX = FIRE_X + 4*noise( Game.timeTotal * 0.6f, 20 );
			float ux = (fx - fireX), uy = (fy - FIRE_Y), len = Math.max( 1, (float)Math.hypot( ux, uy ) );
			ux /= len;
			uy /= len;
			//it begins as a flat oval under the feet: 9 wide, but seen from above only 4 deep
			float root = (float)Math.hypot( 4.5f*uy, 2f*ux );
			float burning = burning();
			int reach = reach();
			for (int j = 0, i = 0; j < SIZE; j++) for (int c = 0; c < SIZE; c++, i++){
				float dx = c - LONG + 0.5f, dy = j - LONG + 0.5f;
				float along = dx*ux + dy*uy, off = Math.abs( dx*uy - dy*ux );
				pixels[i] = 0xFFFFFFFF;
				if (along < 0 || along > LONG) continue;
				//nothing in front of the feet, unless the fire is behind the hero
				if (uy < 0.2f && dy > 1 + Math.max( 0, along - 5 ) * 0.2f) continue;
				//it widens and grows soft the farther it falls
				float wider = 1 + 0.8f * along/Math.max( 24, len ), half = root * wider, soft = 1 + root * (wider - 1);
				float v = Math.max( 0, Math.min( 1, (half + soft/2 - off)/soft ) ) * Math.min( 1, (LONG - along)/(LONG*0.6f) ) * 0.8f;
				if (v <= 0) continue;
				float d = (float)Math.hypot( x + c - FIRE_X, (y + j - FIRE_Y) * 1.12f ) / reach;
				float l = d >= 1 ? 0 : Math.min( 1, (1-d)*(1-d)*(1 + 2*d) * burning ) * s[3] * 0.95f;
				int p = 0xFF;
				for (int k = 0; k < 3; k++){
					float lit = 1 - (1 - s[k])*(1 - l), shade = 1 - (1 - s[k])*(1 - l*(1 - v));
					p |= (int)(255 * shade/lit + 0.5f) << (24 - 8*k);
				}
				pixels[i] = p;
			}
			Firelight.fill( texture, pixels );
		}

		@Override
		public void draw() {
			Blending.setMultiplyMode();
			super.draw();
			Blending.setNormalMode();
		}
	}

	//the colour a light lays on what is around it
	private abstract static class Glow extends Image {
		Glow( int cell, int dy, int radius, int color, float tint ){
			texture( TextureCache.create( "campGlow" + cell, radius*2, radius*2 ) );
			texture.filter( Texture.NEAREST, Texture.NEAREST );
			Pixmap pm = texture.bitmap;
			pm.setBlending( Pixmap.Blending.None );
			for (int j = 0; j < radius*2; j++) for (int i = 0; i < radius*2; i++){
				pm.drawPixel( i, j, (color << 8) | Math.round( 255 * tint * reach( i - radius, j - radius, radius ) ) );
			}
			texture.bitmap( pm );
			x = (cell % W) * T + 8 - radius;
			y = (cell / W) * T + dy - radius;
			alpha( strength() );
		}

		abstract float strength();

		@Override
		public void update() {
			super.update();
			alpha( strength() );
		}
	}

	//names and describes what stands in the camp. Draws nothing: it is all in the picture
	public static class Things extends CustomTilemap {

		public Things(){
			texture = THINGS;
			setRect( 0, 0, W, H );
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] none = new int[tileW * tileH];
			Arrays.fill( none, -1 );
			v.map( none, tileW );
			return v;
		}

		private static String key( int cell ){
			switch (at( cell )){
				case '#': return "trees";
				case 'C': return "cliff";
				case 'S': return "storage";
				case 'T': return "tent";
				case 'F': return burns() ? "fire" : "fire_out";
				case 'l': return "log";
				case 'b': return "bedroll";
				case 'r': return "rock";
				case 'G': return "gate";
				case 'L': return "ladder";
				case 'P': return "circle";
				default:  return "grass";
			}
		}

		@Override
		public Image image( int tileX, int tileY ) {
			int cell = tileY * W + tileX;
			switch (at( cell )){
				case 'G': return new Image( THINGS, 0, 0, 48, 48 );
				case 'F': return new Image( THINGS, burns() ? 0 : OUT*24, 48, 24, 26 );
				case 'P': return new Image( THINGS, 96, 48, T, T );
				case 'S': return new Image( GROUND, (OX + 3)*T - 3, (OY + 3)*T + 5, 54, 46 );
				case 'T': return new Image( GROUND, (OX + 9)*T + 1, (OY + 1)*T + 10, 46, 40 );
				default:  return new Image( GROUND, tileX*T, tileY*T, T, T );
			}
		}

		@Override
		public String name( int tileX, int tileY ) {
			return Messages.get( CampLevel.class, key( tileY * W + tileX ) + "_name" );
		}

		@Override
		public String desc( int tileX, int tileY ) {
			return Messages.get( CampLevel.class, key( tileY * W + tileX ) + "_desc" );
		}
	}
}
