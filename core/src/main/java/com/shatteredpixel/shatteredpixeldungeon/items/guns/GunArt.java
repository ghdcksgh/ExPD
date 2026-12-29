package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.badlogic.gdx.Gdx;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.HashMap;

//Extract Pixel Dungeon: how the guns, the parts on them and the magazines are drawn. The guns are there as letters, layer by layer, so that a stock folds and a handguard, a grip or a magazine is changed while
// the rest stays (sprites/guns.txt, made by art/tools/GunsPut.java from GunsTrue, MagsTrue and PartsTrue). GunLook lays them together.
final class GunArt {

	static final String[] LAYERS = { "stock", "mag", "grip", "body", "guard", "muzzle", "extra" };

	//some rows of letters, and where their upper left lies: in the gun's own dots, or for a part which of its dots lies on the gun's point
	static final class Rows {
		final int layer, x, y;
		final boolean adds;
		final String[] rows;

		private Rows( int layer, int x, int y, boolean adds, String[] rows ){
			this.layer = layer;
			this.x = x;
			this.y = y;
			this.adds = adds;
			this.rows = rows;
		}
	}

	static final class Gun {
		int w, h;
		//where its muzzle, sight, fore grip, device, stock and pistol grip go: x, y each
		int[] points;
		final ArrayList<Rows> own = new ArrayList<>();
		final HashMap<String, ArrayList<Rows>> with = new HashMap<>();
		final boolean[] tall = new boolean[3];
	}

	//a magazine in the bag: its cells, where its pictures begin in sprites/magazines.png, and which round lies on top in each of them
	static final class Mag {
		int w, h, x, y, index;
		String tops;
	}

	private static final HashMap<String, Gun> GUNS = new HashMap<>();
	private static final HashMap<String, Rows> PARTS = new HashMap<>();
	private static final HashMap<String, Mag> MAGS = new HashMap<>();
	private static final int[] COLOURS = new int[128];

	private static int n( String s ){ return Integer.parseInt( s ); }

	private static String[] from( String[] all, int first ){
		String[] r = new String[Math.max( 0, all.length - first )];
		System.arraycopy( all, first, r, 0, r.length );
		return r;
	}

	private static int layer( String name ){
		for (int i = 0; i < LAYERS.length; i++) if (LAYERS[i].equals( name )) return i;
		throw new IllegalArgumentException( name );
	}

	static {
		Gun g = null;
		for (String line : Gdx.files.internal( "sprites/guns.txt" ).readString( "UTF-8" ).split( "\n" )){
			String[] q = line.trim().split( "\t" );
			char c = line.charAt( 0 );
			if (c == '.'){
				g.own.add( new Rows( layer( q[0].substring( 1 ) ), n( q[1] ), n( q[2] ), false, from( q, 3 ) ) );
			} else if (c == '=' || c == '+'){
				String key = q[0].substring( 1 );
				ArrayList<Rows> all = g.with.get( key );
				if (all == null) g.with.put( key, all = new ArrayList<>() );
				all.add( new Rows( layer( q[1] ), n( q[2] ), n( q[3] ), c == '+', from( q, 4 ) ) );
			} else if (q[0].equals( "gun" )){
				GUNS.put( q[1], g = new Gun() );
				g.w = n( q[2] );
				g.h = n( q[3] );
				g.points = new int[12];
				for (int i = 0; i < 12; i++) g.points[i] = n( q[4 + i] );
			} else if (q[0].equals( "part" )){
				PARTS.put( q[1], new Rows( n( q[2] ), n( q[3] ), n( q[4] ), true, from( q, 5 ) ) );
			} else if (q[0].equals( "mag" )){
				Mag m = new Mag();
				m.w = n( q[2] );
				m.h = n( q[3] );
				m.x = n( q[4] );
				m.y = n( q[5] );
				m.tops = q[6];
				m.index = n( q[7] );
				MAGS.put( q[1], m );
			} else if (q[0].equals( "tall" )){
				GUNS.get( q[1] ).tall[n( q[2] )] = true;
			} else if (q[0].equals( "colours" )){
				for (int i = 1; i < q.length; i++) COLOURS[q[i].charAt( 0 )] = (Integer.parseInt( q[i].substring( 1 ), 16 ) << 8) | 0xFF;
			}
		}
	}

	static Gun gun( String id ){ return id == null ? null : GUNS.get( id ); }
	static Rows part( String id ){ return PARTS.get( id ); }
	static Mag mag( String id ){ return id == null ? null : MAGS.get( id ); }
	static int colour( char c ){ return COLOURS[c]; }

	//top: the letter of the round that lies uppermost, '0' for an empty one
	static Image picture( Mag m, char top ){
		int i = Math.max( 0, m.tops.indexOf( top ) );
		return new Image( "sprites/magazines.png", m.x + i * (m.w * 16 + 1), m.y, m.w * 16, m.h * 16 );
	}
}
