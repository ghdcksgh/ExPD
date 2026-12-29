package com.shatteredpixel.shatteredpixeldungeon.items.guns;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.HashMap;

final class GunLook {

	private static final int LINE = 0x1C1A22FF;
	//the canvas, and where the gun's own 0, 0 lies in it
	private static final int W = 128, H = 56, X0 = 18, Y0 = 12;

	private static final HashMap<String, int[]> BOXES = new HashMap<>();

	//worn: in a place of the equipment or in its window, not in the cells of a bag
	static Image of( TestGun gun, boolean worn ){
		GunArt.Gun g = GunArt.gun( gun.art() );
		if (g == null) return null;
		String k = key( gun );
		int[] box = BOXES.get( k );
		if (!TextureCache.contains( k ) || box == null) BOXES.put( k, box = paint( k, gun, g ) );
		Image i = new Image( k, box[0], box[1], box[2], box[3] );
		//in its cells: as large as it is while it goes in, else a little smaller
		if (!worn) i.scale.set( Math.min( 1f, Math.min( gun.gridW() * 16f / box[2], gun.gridH() * 16f / box[3] ) ) );
		return i;
	}

	static String key( TestGun gun ){
		StringBuilder key = new StringBuilder( "GunLook " ).append( gun.art() );
		for (GunPart p : gun.parts) key.append( ' ' ).append( p == null ? "-" : p.kind().name() );
		GunPart under = gun.below( GunPart.STOCK );
		if (under != null) key.append( '/' ).append( under.kind().name() );
		return key.append( ' ' ).append( gun.magLook() ).append( gun.folded() ? " f" : "" ).toString();
	}

	//how large it is, in its own dots and with its outline
	static int[] size( TestGun gun ){
		GunArt.Gun g = GunArt.gun( gun.art() );
		int[] b = box( lay( gun, g ) );
		return new int[]{ b[2] + 2, b[3] + 2 };
	}

	//how far along the picture a place is, 0 to 1
	static float share( TestGun gun, int place ){
		if (place == GunPart.MUZZLE) return .985f;
		if (place == GunPart.STOCK) return .05f;
		if (place == GunPart.DEVICE2) return share( gun, GunPart.DEVICE ) - .06f;
		GunArt.Gun g = GunArt.gun( gun.art() );
		int at = place == GunPart.SIGHT ? 2 : place == GunPart.DEVICE ? 6 : place == GunPart.PISTOL ? 10 : 4;
		if (g == null || g.points[at] == -99) return place == GunPart.PISTOL ? .3f : .66f;
		int[] b = box( lay( gun, g ) );
		return Math.max( .05f, Math.min( .97f, (g.points[at] + X0 - b[0] + 1) / (float)(b[2] + 2) ) );
	}

	private static void clear( char[][] m ){ for (char[] r : m) java.util.Arrays.fill( r, '.' ); }

	private static void put( char[][] m, String[] rows, int x, int y ){
		for (int j = 0; j < rows.length; j++) for (int i = 0; i < rows[j].length(); i++){
			char c = rows[j].charAt( i );
			int tx = x + i + X0, ty = y + j + Y0;
			if (c != '.' && tx >= 0 && ty >= 0 && tx < W && ty < H) m[ty][tx] = c;
		}
	}

	private static void change( char[][][] l, ArrayList<GunArt.Rows> all ){
		if (all == null) return;
		for (GunArt.Rows r : all){
			if (!r.adds) clear( l[r.layer] );
			put( l[r.layer], r.rows, r.x, r.y );
		}
	}

	private static char[][] lay( TestGun gun, GunArt.Gun g ){
		char[][][] l = new char[GunArt.LAYERS.length][H][W];
		for (char[][] m : l) clear( m );
		change( l, g.own );
		if (gun.magLook() >= 0) change( l, g.with.get( "mag" + gun.magLook() ) );

		GunPart stock = gun.parts[GunPart.STOCK], pad = null;
		if (stock != null && stock.kind().pad()){
			pad = stock;
			stock = gun.below( GunPart.STOCK );
		}
		boolean chassis = stock != null && stock.kind().chassis();

		GunPart p = gun.parts[GunPart.HANDGUARD];
		if (p != null) change( l, g.with.get( p.kind().art() ) );

		if (gun.stockless()) clear( l[0] );
		else if (chassis) change( l, g.with.get( "chassis" ) );
		else if (stock != null && stock.kind() != gun.ownStock()){
			GunArt.Rows r = GunArt.part( stock.kind().art() );
			if (r != null){
				clear( l[0] );
				put( l[0], r.rows, g.points[8] - r.x, g.points[9] - r.y );
				neck( l, g );
			}
		}
		if (gun.folded()){
			if (chassis) change( l, g.with.get( "chfold" ) );
			else if (stock != null && stock.kind() == gun.ownStock() && g.with.containsKey( "fold" )) change( l, g.with.get( "fold" ) );
			else {
				//folded away to the far side: only its hinge is seen
				clear( l[0] );
				if (gun.ownStock() != null) put( l[3], new String[]{ "db", "bd", "db" }, g.points[8] + 1, g.points[9] - 1 );
			}
		}

		p = gun.parts[GunPart.PISTOL];
		if (p != null){
			GunArt.Rows r = GunArt.part( p.kind().art() );
			if (r == null) change( l, g.with.get( p.kind().art() ) );
			else {
				clear( l[2] );
				put( l[2], r.rows, g.points[10] - r.x, g.points[11] - r.y );
			}
		}

		p = gun.parts[GunPart.MUZZLE];
		if (p != null){
			GunArt.Rows r = GunArt.part( p.kind().art() );
			if (!gun.art().equals( "mp5" )) clear( l[5] );
			put( l[5], r.rows, g.points[0] - r.x, g.points[1] - r.y );
		}
		//a rubber pad at the end of whatever stock there is
		if (pad != null){
			GunArt.Rows r = GunArt.part( pad.kind().art() );
			int left = -1, top = 0;
			for (int x = 0; x < W && left < 0; x++) for (int y = 0; y < H; y++) if (l[0][y][x] != '.') left = x;
			if (left >= 0){
				for (int y = H - 1; y >= 0; y--) if (l[0][y][left + 1] != '.') top = y;
				put( l[0], r.rows, left - X0 - 1, top - Y0 );
			}
		}
		GunPart below = gun.parts[GunPart.DEVICE], more = gun.parts[GunPart.DEVICE2];
		if (below == null || (more != null && below.kind().laser() && !more.kind().laser())){
			GunPart was = below;
			below = more;
			more = was;
		}
		for (int place : new int[]{ GunPart.SIGHT, GunPart.GRIP, GunPart.DEVICE }){
			p = place == GunPart.DEVICE ? below : gun.parts[place];
			if (p == null) continue;
			GunArt.Rows r = GunArt.part( p.kind().art() );
			int at = place == GunPart.SIGHT ? 2 : place == GunPart.GRIP ? 4 : 6;
			if (place == GunPart.SIGHT) change( l, g.with.get( "rail" ) );
			if (r != null && g.points[at] != -99) put( l[6], r.rows, g.points[at] - r.x, g.points[at + 1] - r.y );
		}

		if (more != null){
			GunArt.Rows r = GunArt.part( more.kind().art() );
			if (more.kind().laser() || g.points[6] == -99) onTop( l, g, r );
			else if (r != null){
				//(where the first one is right under the barrel, the other goes behind it at the side, not over the top)
				int up = g.points[7] - r.y - r.rows.length;
				put( l[6], r.rows, g.points[6] - r.x - (up < 0 ? 7 : 1), Math.max( up, 0 ) );
			}
		}

		char[][] m = new char[H][W];
		clear( m );
		for (char[][] layer : l) for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (layer[y][x] != '.') m[y][x] = layer[y][x];
		//a thin line round a hole; a gap of one dot between two pieces is closed
		for (int y = 1; y < H - 1; y++) for (int x = 1; x < W - 1; x++) if (m[y][x] == '~'){
			if (".BCDcdofQUT]".indexOf( m[y][x + 1] ) >= 0) m[y][x + 1] = '#';
			if (".BCDcdofQUT]".indexOf( m[y][x - 1] ) >= 0) m[y][x - 1] = '#';
			if ("BCDcdofQUT]".indexOf( m[y + 1][x] ) >= 0) m[y + 1][x] = '#';
		}
		for (int y = 1; y < H - 1; y++) for (int x = 2; x < W - 2; x++)
			if (m[y][x] == '.' && full( m[y][x - 1] ) && full( m[y][x + 1] ) && full( m[y][x - 2] ) && full( m[y][x + 2] ) && (full( m[y + 1][x] ) || full( m[y - 1][x] ))) m[y][x] = m[y][x + 1];
		return m;
	}

	//the second device lies on top of the handguard, as near the muzzle as it is level there and clear of the sights
	private static void onTop( char[][][] l, GunArt.Gun g, GunArt.Rows r ){
		if (r == null) return;
		int w = 0, from = (g.points[6] != -99 ? g.points[6] : g.points[0] - 12) - r.x + X0;
		for (String s : r.rows) w = Math.max( w, s.length() );
		int[] top = new int[W];
		for (int x = 0; x < W; x++){
			top[x] = H;
			for (int k = 0; k < 6; k++) for (int y = 0; y < top[x]; y++) if (l[k][y][x] != '.') top[x] = y;
		}
		for (int d = 0; d < 28; d++){
			int x0 = d < 16 ? from - d : from + d - 15, high = H, low = 0;
			if (x0 < 1 || x0 + w >= W) continue;
			boolean clear = true;
			for (int x = x0; x < x0 + w; x++){
				high = Math.min( high, top[x] );
				low = Math.max( low, top[x] );
			}
			if (low - high > 1) continue;
			for (int x = x0 - 1; x <= x0 + w; x++) for (int y = 0; y < high; y++) clear &= l[6][y][x] == '.' && (top[x] > high - 2);
			if (!clear) continue;
			put( l[6], r.rows, x0 - X0, high - r.rows.length - Y0 );
			return;
		}
	}

	//what a new stock is screwed to: a short neck up to the body, and where the old one was the grip too, a grip
	private static void neck( char[][][] l, GunArt.Gun g ){
		int x = g.points[8] + 1 + X0, y = g.points[9] + Y0, to = -1;
		for (int i = x; i < x + 12 && to < 0; i++) for (int j = y; j < y + 3; j++) if (l[3][j][i] != '.' || l[4][j][i] != '.') to = i;
		if (to < 0) return;
		boolean gripless = true;
		for (char[] r : l[2]) for (char c : r) gripless &= c == '.';
		gripless &= g.points[10] != -99;
		if (to == x && !gripless) return;
		for (int i = x; i <= to; i++) for (int j = 0; j < 3; j++) if (l[3][y + j][i] == '.' && l[4][y + j][i] == '.') l[2][y + j][i] = "BCD".charAt( j );
		if (!gripless) return;
		GunArt.Rows r = GunArt.part( "moegrip" );
		put( l[2], r.rows, g.points[10] - r.x, g.points[11] - r.y );
	}

	private static boolean full( char c ){ return c != '.' && c != '~' && c != '#'; }

	private static int[] box( char[][] m ){
		int l = W, r = -1, u = H, d = -1;
		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (m[y][x] != '.'){
			l = Math.min( l, x );
			r = Math.max( r, x );
			u = Math.min( u, y );
			d = Math.max( d, y );
		}
		return new int[]{ l, u, r - l + 1, d - u + 1 };
	}

	//into a new picture; where in it the gun is {x, y, w, h}
	private static int[] paint( String key, TestGun gun, GunArt.Gun g ){
		char[][] m = lay( gun, g );
		SmartTexture t = TextureCache.create( key, W, H );
		Pixmap to = t.bitmap;
		to.setBlending( Pixmap.Blending.None );
		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++){
			char c = m[y][x];
			int v = c == '#' ? LINE : c == '~' ? 0 : c != '.' ? GunArt.colour( c ) : line( m, x - 1, y ) || line( m, x + 1, y ) || line( m, x, y - 1 ) || line( m, x, y + 1 ) ? LINE : 0;
			to.drawPixel( x, y, v );
		}
		t.filter( com.watabou.glwrap.Texture.NEAREST, com.watabou.glwrap.Texture.NEAREST );
		t.reload();
		int[] b = box( m );
		return new int[]{ b[0] - 1, b[1] - 1, b[2] + 2, b[3] + 2 };
	}

	private static boolean line( char[][] m, int x, int y ){
		return x >= 0 && y >= 0 && x < W && y < H && full( m[y][x] );
	}
}
