package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Uniform;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.Visual;

import java.nio.FloatBuffer;
import java.util.ArrayList;

public class BayWater extends Visual {

	private static String picture(){ return BayLevel.D.pictures + "waves_"; }
	private static final int SHEETS = 4, PER_ROW = 64, BLOCK = 16;
	public static final int FRAMES = 16;
	public static final float FRAME = 0.24f;

	public static String[] pictures(){
		String[] all = new String[SHEETS + 1];
		for (int i = 0; i < SHEETS; i++) all[i] = picture() + i + ".png";
		all[SHEETS] = picture() + "colours.png";
		return all;
	}

	//for each cell the number of its piece, from 1; 0: no water. What rises over people (the top of a fountain) has HIGH added
	private static final int HIGH = 1 << 16;
	private static int[] pieces;
	private static CityMap of; //the map they are of

	private static synchronized int[] pieces(){
		if (pieces == null || of != BayLevel.D){
			of = BayLevel.D;
			Pixmap map = TextureCache.getBitmap( picture() + "map.png" );
			int[] p = new int[BayLevel.D.W * BayLevel.D.H];
			for (int i = 0; i < p.length; i++){
				//(the floors below the city: no water)
				if (i / BayLevel.D.W >= map.getHeight()) break;
				int c = map.getPixel( i % BayLevel.D.W, i / BayLevel.D.W );
				p[i] = (c >>> 16) + ((c >> 8 & 0xFF) > 0 ? HIGH : 0);
			}
			map.dispose();
			pieces = p;
		}
		return pieces;
	}

	//all that lies on the ground, a block of cells each
	public static void addTo( Group group ){
		int[] p = pieces();
		for (int by = 0; by < BayLevel.D.H; by += BLOCK) for (int bx = 0; bx < BayLevel.D.W; bx += BLOCK){
			ArrayList<Integer> cells = new ArrayList<>();
			for (int y = by; y < Math.min( by + BLOCK, BayLevel.D.H ); y++) for (int x = bx; x < Math.min( bx + BLOCK, BayLevel.D.W ); x++)
				if (p[x + y * BayLevel.D.W] > 0) cells.add( x + y * BayLevel.D.W );
			if (!cells.isEmpty()) group.add( new BayWater( bx, by, cells ) );
		}
	}

	//what belongs before a piece that is drawn over people: seen as that piece is
	public static void addTo( Group group, Image over, int left, int right, int bottom ){
		int[] p = pieces();
		for (int y = bottom - 2; y <= bottom; y++) for (int x = left; x <= right; x++) if (y >= 0 && (p[x + y * BayLevel.D.W] & HIGH) > 0){
			ArrayList<Integer> cell = new ArrayList<>();
			cell.add( x + y * BayLevel.D.W );
			BayWater w = new BayWater( x, y, cell );
			w.over = over;
			group.add( w );
		}
	}

	private final FloatBuffer vertices;
	private final int count;
	private Vertexbuffer buffer;
	private Image over;

	private BayWater( int col, int row, ArrayList<Integer> cells ){
		super( col * 16, row * 16, BLOCK * 16, BLOCK * 16 );
		if (cells.size() == 1) width = height = 16;
		int[] p = pieces();
		SmartTexture sheet = sheet( 0 );
		count = cells.size();
		vertices = Quad.createSet( count );
		float[] v = new float[16];
		for (int c : cells){
			int n = (p[c] & HIGH - 1) - 1, x = c % BayLevel.D.W * 16 - col * 16, y = c / BayLevel.D.W * 16 - row * 16;
			float u = n % PER_ROW * 16 / (float) sheet.width, t = n / PER_ROW * 16 / (float) sheet.height;
			Quad.fill( v, x, x + 16, y, y + 16, u, u + 16f / sheet.width, t, t + 16f / sheet.height );
			vertices.put( v );
		}
		((java.nio.Buffer) vertices).position( 0 );
	}

	private static SmartTexture sheet( int i ){
		return TextureCache.get( picture() + i + ".png" );
	}

	@Override
	public void draw() {
		if (over != null){
			if (!over.visible) return;
			rm = over.rm;
			gm = over.gm;
			bm = over.bm;
			am = over.am;
		}
		super.draw();
		if (buffer == null) buffer = new Vertexbuffer( vertices );
		int frame = (int) (Game.timeTotal / FRAME) % FRAMES;
		Waves script = Waves.get();
		Texture.activate( 1 );
		TextureCache.get( picture() + "colours.png" ).bind();
		Texture.activate( 0 );
		sheet( frame / 4 ).bind();
		script.uColours.value1i( 1 );
		script.uFrame.value4f( frame % 4 == 0 ? 1 : 0, frame % 4 == 1 ? 1 : 0, frame % 4 == 2 ? 1 : 0, frame % 4 == 3 ? 1 : 0 );
		script.resetCamera();
		script.camera( camera() );
		script.uModel.valueM4( matrix );
		script.lighting( rm, gm, bm, am, ra, ga, ba, aa );
		script.drawQuadSet( buffer, count, 0 );
	}

	@Override
	public void destroy() {
		super.destroy();
		if (buffer != null) buffer.delete();
		buffer = null;
	}

	//looks the colour up by its number, in the channel that holds the frame
	public static class Waves extends NoosaScript {

		public Uniform uFrame, uColours;

		public Waves(){
			super();
			uFrame = uniform( "uFrame" );
			uColours = uniform( "uColours" );
		}

		public static Waves get(){
			return com.watabou.glscripts.Script.use( Waves.class );
		}

		@Override
		protected String shader() {
			return SHADER;
		}

		private static final String SHADER =
			"uniform mat4 uCamera;\n" +
			"uniform mat4 uModel;\n" +
			"attribute vec4 aXYZW;\n" +
			"attribute vec2 aUV;\n" +
			"varying vec2 vUV;\n" +
			"void main() {\n" +
			"  gl_Position = uCamera * uModel * aXYZW;\n" +
			"  vUV = aUV;\n" +
			"}\n" +
			"//\n" +
			"#ifdef GL_ES\n" +
			"  precision mediump float;\n" +
			"#endif\n" +
			"varying vec2 vUV;\n" +
			"uniform sampler2D uTex;\n" +
			"uniform sampler2D uColours;\n" +
			"uniform vec4 uFrame;\n" +
			"uniform vec4 uColorM;\n" +
			"uniform vec4 uColorA;\n" +
			"void main() {\n" +
			"  float n = dot( texture2D( uTex, vUV ), uFrame );\n" +
			"  gl_FragColor = texture2D( uColours, vec2( (n * 255.0 + 0.5) / 256.0, 0.5 ) ) * uColorM + uColorA;\n" +
			"}\n";
	}
}
