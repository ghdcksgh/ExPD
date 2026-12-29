package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;

public class VestLook {

	//in the order of Vest.Kind: colour, shoulder pads or none | rows for men (x 4-9, y 8-12) | rows for women (y 8 is x 4-9, the others x 4-8)
	// 1 light 3 plain 4 shade 5 line, k K black, m M D steel, w W white band, b brass, e E grey, . nothing
	private static final String[][] V = {
			{ "47566C", "13..34 133334 1kkkK4 344445", "13..34 13334 1kkK4 34445" },
			{ "69743F", "13..34 135354 535355 344445", "13..34 13534 53535 34445" },
			{ "31497A", "511115 133334 wwwwWW 344445", "511115 13334 wwwWW 34445" },
			{ "30343B", "13..34 1mmMM4 1DDDD4 1mMMD5", "13..34 1mMM4 1DDD4 1mMD5" },
			{ "A08A58", "511115 133334 144444 133334 .4445.", "511115 13334 14444 13334 .445." },
			{ "4C5546", "13..34 1kkkk4 1kkkK4 344445", "13..34 1kkk4 1kkK4 34445" },
			{ "4C6A92", "13..34 133334 144444 353535", "13..34 13334 14444 35355" },
			{ "C06C2C", "13..34 133334 144444 eEeEeE", "13..34 13334 14444 eEeEE" },
			{ "667850", "13..34 144444 133334 353535 344445", "13..34 14444 13334 35355 34445" },
			{ "3F444C", "13..34 133334 1bbbb4 353535 344445", "13..34 13334 1bbb4 35355 34445" },
			{ "BC9E63", "511115 133334 144444 353535 344445", "511115 13334 14444 35355 34445" } };

	private static final int W = 12, H = 15;

	private static int mix( int a, int b, float t ){
		int r = 0;
		for (int s = 16; s >= 0; s -= 8) r |= Math.round( ((a >> s) & 255) * (1 - t) + ((b >> s) & 255) * t ) << s;
		return r;
	}

	private static int color( char c, int base ){
		switch (c){
			case '1': return mix( base, 0xF2ECDC, .30f );
			case '4': return mix( base, 0x14171B, .26f );
			case '5': return mix( base, 0x14171B, .52f );
			case 'k': return 0x2B2F36;
			case 'K': return 0x1D2025;
			case 'm': return 0xA9B0B6;
			case 'M': return 0x868E95;
			case 'D': return 0x5E666E;
			case 'w': return 0xE4E6E4;
			case 'W': return 0xB9BEC2;
			case 'b': return 0xB08F4E;
			case 'e': return 0x646A72;
			case 'E': return 0x4A4F56;
			default:  return base;
		}
	}

	//the hand is before the vest, never under it
	private static boolean skin( int rgba ){
		int c = rgba >>> 8;
		return c == 0xffc9b4 || c == 0xffd9c4 || c == 0xdcb2a2 || c == 0xe0967c;
	}

	public static com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet shown( com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero ){
		return hero != null && hero.belongings != null && com.shatteredpixel.shatteredpixeldungeon.SPDSettings.heroHelmet() ? hero.belongings.helmet : null;
	}

	private static String key( Vest vest, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet ){
		return "vest" + (vest == null ? -1 : vest.kind().ordinal()) + "," + (helmet == null ? -1 : helmet.kind().ordinal()) + ":";
	}

	//the sheet (HeroClass.spritesheet, or its _armed or _long one) with these on; the sheet itself for none
	public static SmartTexture of( String sheet, Vest vest, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet ){
		if (vest == null && helmet == null) return TextureCache.get( sheet );
		String key = key( vest, helmet ) + sheet;
		if (TextureCache.contains( key )) return TextureCache.get( key );

		SmartTexture bare = TextureCache.get( sheet );
		SmartTexture tx = TextureCache.create( key, bare.width, bare.height );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.drawPixmap( bare.bitmap, 0, 0 );
		boolean woman = sheet.contains( "hero_gold" ) || sheet.contains( "hero_onyx" );
		if (helmet != null) for (int frame = 0; (frame + 1) * W <= p.getWidth(); frame++){
			if (frame >= 8 && frame <= 12) continue;
			Place o = new Place( frame * W, frame == 4 || frame == 7 ? 1 : 0, frame == 1, false, false );
			if (o.mirrored) o.turned = turned( bare.bitmap );
			helm( p, bare.bitmap, 0, 0, o, helmet.kind().ordinal(), woman );
		}
		if (vest != null) vest( p, vest, woman );
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		tx.reload();
		return tx;
	}

	//round what the second picture is turned
	private static int turned( Pixmap p ){
		for (int m = 10; m < 14; m++){
			boolean same = true;
			for (int y = 0; y < 3 && same; y++) for (int x = 3; x < 10; x++) if (p.getPixel( W + m - x, y ) != p.getPixel( x, y )) same = false;
			if (same) return m;
		}
		return 12;
	}

	private static void vest( Pixmap p, Vest vest, boolean woman ){
		String[] v = V[vest.kind().ordinal()];
		int base = Integer.parseInt( v[0], 16 );
		String[] rows = v[woman ? 2 : 1].split( " " );
		for (int frame = 0; (frame + 1) * W <= p.getWidth(); frame++){
			if (frame >= 8 && frame <= 12) continue;
			boolean low = frame == 4 || frame == 7;
			for (int i = 0; i < rows.length; i++){
				if (low && i == 1) continue;
				int y = i == 0 ? (low ? 9 : 8) : 8 + i;
				for (int j = 0; j < rows[i].length(); j++){
					char c = rows[i].charAt( j );
					if (c == '.') continue;
					int x = frame * W + 4 + j, old = p.getPixel( x, y );
					if ((old & 255) == 0 || i > 0 && skin( old )) continue;
					p.drawPixel( x, y, color( c, base ) << 8 | 255 );
				}
			}
		}
	}


	//in the order of Helmet.Kind: colour, rows from the crown down over x 3-10 of the picture (he looks to the right): _ his hat or hair goes, . as it was, g glass before the face
	private static final String[][] HELMET_ROWS = {
			{ "8A5E3C", "__3543__ _135354_ 13535345 11133334 335..... 345..... .45....." },
			{ "3E485C", "__1334__ _133334_ 11333344 kkkkkkkk 34..gggG 34..gggG .4..gggG" },
			{ "6E7F4E", "__1134__ _111334_ 11133345 44444445 .s...... .s...... ..s....." },
			{ "B7995F", "__1134__ _113334_ 11333345 555555kk 33...... 4......." },
			{ "5A626C", "__1334__ _113534_ 11335344 444444kk s....... .s......" },
			{ "5B7A50", "__1134__ _113334_ 1133kkkk kkkkoooO 34...... 4......." },
			{ "6B6152", "__1134__ _113334_ 11333344 444444kk 34...... 34...... 13333345 _444445_" },
			{ "6C7065", "__1134__ _113334_ 11333344 33344445 1333gggG 3333gggG 33333345 _444445_" } };

	private static int headColor( char c, int base, int old ){
		switch (c){
			case 's': return 0x7A5A3C;
			case 'o': return 0xD9952F;
			case 'O': return 0xB87A22;
			case 'g': return mix( old, 0x8FA9B4, .45f );
			case 'G': return 0xAFC2CA;
			default:  return color( c, base );
		}
	}

	//the name of his sheet with these on (Raider.sheet); drawn when first asked for (get)
	public static String worn( String sheet, Vest vest, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet ){
		return vest == null && helmet == null ? sheet : sheet + "|" + (vest == null ? -1 : vest.kind().ordinal()) + "|" + (helmet == null ? -1 : helmet.kind().ordinal());
	}

	//where a picture of him is: x and y of a pixel of the first one in it
	private static class Place {
		final int x, y;
		final boolean mirrored, lying, exact;

		Place( int x, int y, boolean mirrored, boolean lying, boolean exact ){
			this.x = x;
			this.y = y;
			this.mirrored = mirrored;
			this.lying = lying;
			this.exact = exact;
		}

		//(the picture in which he looks about is not turned round the middle)
		int turned = 12;

		int x( int px, int py ){ return lying ? x + 16 - py : x + (mirrored ? turned - px : px); }
		int y( int px, int py ){ return lying ? y + px + 3 : y + py; }
	}

	public static SmartTexture get( String name ){
		if (name.indexOf( '|' ) < 0 || TextureCache.contains( name )) return TextureCache.get( name );
		String[] n = name.split( "\\|" );
		int vest = Integer.parseInt( n[1] ), helmet = Integer.parseInt( n[2] );
		SmartTexture bare = TextureCache.get( n[0] );
		SmartTexture tx = TextureCache.create( name, bare.width, bare.height );
		Pixmap from = bare.bitmap, p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.drawPixmap( from, 0, 0 );

		java.util.ArrayList<Place> places = new java.util.ArrayList<>();
		for (int row = 0; row < 2; row++) for (int f = 0; f < 18; f++){
			if (f >= 8 && f <= 12) continue;
			places.add( new Place( f * W, row * H_ROW + (f == 4 || f == 7 ? 1 : 0), f == 1, false, false ) );
		}
		//the fall, art/tools/Raiders.java: sunk twice, then lying
		places.add( new Place( 3, 2 * H_ROW + 1, false, false, true ) );
		places.add( new Place( 18 + 3, 2 * H_ROW + 3, false, false, true ) );
		places.add( new Place( 36, 2 * H_ROW, false, true, true ) );
		places.add( new Place( 54, 2 * H_ROW, false, true, true ) );
		//the pictures of the roll in which he is upright: wherever his hat or hair is found as in the first one
		boolean[] upright = new boolean[24];
		for (int cell = 0; cell < 24; cell++){
			int cx = cell % 8 * 18, cy = 48 + cell / 8 * 18;
			for (int dy = 0; dy < 12 && !upright[cell]; dy++) for (int dx = 0; dx <= 6; dx++)
				if (sameHead( from, 0, 0, cx + dx, cy + dy )){
					places.add( new Place( cx + dx, cy + dy, false, false, true ) );
					upright[cell] = true;
					break;
				}
		}

		int hand = from.getPixel( 10, 10 ) | from.getPixel( 3, 10 );
		if ((from.getPixel( 10, 10 ) & 255) != 0) hand = from.getPixel( 10, 10 );
		if (vest >= 0){
			int base = Integer.parseInt( V[vest][0], 16 );
			String[] rows = V[vest][1].split( " " );
			for (Place o : places) for (int i = 0; i < rows.length; i++) for (int j = 0; j < rows[i].length(); j++){
				char c = rows[i].charAt( j );
				if (c == '.') continue;
				int x = o.x( 4 + j, 8 + i ), y = o.y( 4 + j, 8 + i ), old = p.getPixel( x, y );
				if ((old & 255) == 0 || old == hand || o.exact && old != from.getPixel( 4 + j, 8 + i )) continue;
				//(sunk as he runs: the last row is his belt's)
				if (!o.exact && !o.mirrored && y % H_ROW > 12) continue;
				p.drawPixel( x, y, color( c, base ) << 8 | 255 );
			}
		}
		if (helmet >= 0){
			for (Place o : places) helm( p, from, 0, 0, o, helmet, false );
		}
		//the others of the roll: what is there of the colours of his top and hat
		for (int cell = 0; cell < 24; cell++){
			if (upright[cell]) continue;
			int cx = cell % 8 * 18, cy = 48 + cell / 8 * 18;
			if (helmet >= 0) recolor( p, cx, cy, tones( from, 0, 4, hand ), Integer.parseInt( HELMET_ROWS[helmet][0], 16 ), true );
			if (helmet >= 0) edge( p, from, cx, cy, helmet );
			if (vest >= 0){
				Pixmap was = new Pixmap( p.getWidth(), p.getHeight(), p.getFormat() );
				was.setBlending( Pixmap.Blending.None );
				was.drawPixmap( p, 0, 0 );
				recolor( p, cx, cy, tones( from, 8, 11, hand ), Integer.parseInt( V[vest][0], 16 ), false );
				band( p, was, cx, cy, vest, cell == 2 );
				was.dispose();
			}
		}
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		tx.reload();
		return tx;
	}

	private static final int H_ROW = 15;

	//the helmet onto one upright picture. Women's heads are a pixel wider and begin a pixel farther back: a column of the crown is drawn twice
	private static void helm( Pixmap p, Pixmap from, int rx, int ry, Place o, int helmet, boolean woman ){
		int base = Integer.parseInt( HELMET_ROWS[helmet][0], 16 ), left = woman ? 2 : 3;
		String[] rows = HELMET_ROWS[helmet][1].split( " " );
		//all of the hat goes, its peak as well (a tail tied up at the back stays)
		for (int y = 0; y < 4; y++) for (int x = woman ? 2 : 1; x < W; x++) if ((from.getPixel( rx + x, ry + y ) & 255) != 0) p.drawPixel( o.x( x, y ), o.y( x, y ), 0 );
		for (int i = 0; i < rows.length; i++){
			String row = woman ? rows[i].substring( 0, 4 ) + rows[i].charAt( 3 ) + rows[i].substring( 4 ) : rows[i];
			for (int j = 0; j < row.length(); j++){
				char c = row.charAt( j );
				if (c == '.' || c == '_') continue;
				int x = o.x( left + j, i ), y = o.y( left + j, i ), old = p.getPixel( x, y );
				if (c == 'g' && (old & 255) == 0) continue;
				p.drawPixel( x, y, headColor( c, base, old >>> 8 ) << 8 | 255 );
			}
		}
	}

	//rx, ry: where the first picture of him is
	private static boolean sameHead( Pixmap p, int rx, int ry, int x0, int y0 ){
		for (int y = 0; y < 3; y++) for (int x = 2; x < 11; x++) if (p.getPixel( x0 + x, y0 + y ) != p.getPixel( rx + x, ry + y )) return false;
		return true;
	}

	private static int light( int c ){ return (c >>> 24 & 255) * 3 + (c >>> 16 & 255) * 6 + (c >>> 8 & 255); }

	//the colours between two rows of the first picture, dark to light, without his skin
	private static java.util.ArrayList<Integer> tones( Pixmap p, int top, int bottom, int hand ){
		java.util.ArrayList<Integer> all = new java.util.ArrayList<>();
		int cheek = p.getPixel( 9, 6 ), shade = p.getPixel( 9, 5 );
		for (int y = top; y < bottom; y++) for (int x = 4; x < 9; x++){
			int c = p.getPixel( x, y );
			if ((c & 255) != 0 && c != hand && c != cheek && c != shade && !all.contains( c )) all.add( c );
		}
		java.util.Collections.sort( all, (a, b) -> light( a ) - light( b ) );
		return all;
	}

	private static void recolor( Pixmap p, int cx, int cy, java.util.ArrayList<Integer> tones, int base, boolean head ){
		boolean bald = head && tones.size() < 3;
		for (int y = cy; y < cy + 18; y++) for (int x = cx; x < cx + 18; x++){
			int c0 = p.getPixel( x, y );
			int at = tones.indexOf( p.getPixel( x, y ) );
			//(a bald crown is of his skin: what lies just over its shaded part)
			if (bald && at < 0 && (c0 & 255) != 0 && light( c0 ) > 1800) for (int d = 1; d <= 2 && at < 0; d++) if (y + d < cy + 18 && tones.contains( p.getPixel( x, y + d ) )) at = tones.size();
			if (at < 0) continue;
			//(the lightest of the top is the sleeves': those stay his own)
			if (!head && at == tones.size() - 1 && tones.size() > 2) continue;
			char c = at == 0 && tones.size() > 1 ? '5' : at == tones.size() - 1 && tones.size() > 2 ? '3' : '4';
			p.drawPixel( x, y, color( c, base ) << 8 | 255 );
		}
	}

	private static final String[] BAND = { "51", "51", "w2", "M2", "51", "k1", "51", "E1", "51", "b1", "51" };

	//`from`: the sheet before the vest was on it. sideways: he lies along the picture there, so the line stands upright
	private static void band( Pixmap p, Pixmap from, int cx, int cy, int vest, boolean sideways ){
		int least = 99, most = -1, base = Integer.parseInt( V[vest][0], 16 );
		for (int y = 0; y < 18; y++) for (int x = 0; x < 18; x++) if (p.getPixel( cx + x, cy + y ) != from.getPixel( cx + x, cy + y )){
			least = Math.min( least, sideways ? x : y );
			most = Math.max( most, sideways ? x : y );
		}
		if (most - least < 2) return;
		int at = least + Math.round( (most - least) * (sideways ? .45f : .5f) ), wide = Math.min( BAND[vest].charAt( 1 ) - '0', (most - least) / 2 );
		for (int y = 0; y < 18; y++) for (int x = 0; x < 18; x++){
			int k = sideways ? x : y;
			if (k >= at && k < at + wide && p.getPixel( cx + x, cy + y ) != from.getPixel( cx + x, cy + y )) p.drawPixel( cx + x, cy + y, color( BAND[vest].charAt( 0 ), base ) << 8 | 255 );
		}
	}

	//the front edge of the helmet, or its goggles or glass, where it meets the face
	private static final char[] FRONT = { '1', 'G', '5', 'k', 'k', 'o', 'k', 'G' };

	private static void edge( Pixmap p, Pixmap from, int cx, int cy, int helmet ){
		int base = Integer.parseInt( HELMET_ROWS[helmet][0], 16 );
		java.util.ArrayList<Integer> front = new java.util.ArrayList<>();
		for (int y = 1; y < 17; y++) for (int x = 1; x < 17; x++){
			if (p.getPixel( cx + x, cy + y ) == from.getPixel( cx + x, cy + y )) continue;
			for (int[] d : new int[][]{ { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }){
				int n = p.getPixel( cx + x + d[0], cy + y + d[1] );
				if ((n & 255) != 0 && n == from.getPixel( cx + x + d[0], cy + y + d[1] ) && light( n ) > 1500 && (n >>> 24 & 255) > (n >>> 8 & 255) + 30){
					front.add( y * 18 + x );
					break;
				}
			}
		}
		for (int c : front) p.drawPixel( cx + c % 18, cy + c / 18, headColor( FRONT[helmet], base, 0 ) << 8 | 255 );
	}

	//--- the roll: the strip of eight pictures by three ways by four heroes (art/tools/RollMotion.java); what is of the top's colours there takes the vest's

	public static SmartTexture roll( Vest vest, com.shatteredpixel.shatteredpixeldungeon.items.gear.Helmet helmet ){
		if (vest == null && helmet == null) return TextureCache.get( Assets.Sprites.HERO_ROLL );
		String key = key( vest, helmet ) + "roll";
		if (TextureCache.contains( key )) return TextureCache.get( key );

		SmartTexture bare = TextureCache.get( Assets.Sprites.HERO_ROLL );
		SmartTexture tx = TextureCache.create( key, bare.width, bare.height );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.drawPixmap( bare.bitmap, 0, 0 );
		if (helmet != null) for (int cell = 0; cell < p.getHeight() / 18 * 8; cell++){
			//(the last of each row is the hero as he stands)
			int who = cell / 8 % 4, cx = cell % 8 * 18, cy = cell / 8 * 18, rx = 7 * 18 + 3, ry = cy + 3, h = helmet.kind().ordinal();
			boolean upright = false;
			for (int dy = 0; dy < 12 && !upright; dy++) for (int dx = 0; dx <= 6; dx++)
				if (sameHead( bare.bitmap, rx, ry, cx + dx, cy + dy )){
					helm( p, bare.bitmap, rx, ry, new Place( cx + dx, cy + dy, false, false, true ), h, who < 2 );
					upright = true;
					break;
				}
			if (upright) continue;
			java.util.ArrayList<Integer> hair = new java.util.ArrayList<>();
			for (int c : HAIR[who]) hair.add( c << 8 | 255 );
			recolor( p, cx, cy, hair, Integer.parseInt( HELMET_ROWS[h][0], 16 ), true );
			//(her tail, which the one in the row under hers does not have, stays as it is)
			if (who == 0) for (int y = 0; y < 18; y++) for (int x = 0; x < 18; x++)
				if ((bare.bitmap.getPixel( cx + x, cy + 18 + y ) & 255) == 0) p.drawPixel( cx + x, cy + y, bare.bitmap.getPixel( cx + x, cy + y ) );
			edge( p, bare.bitmap, cx, cy, h );
		}
		if (vest == null){
			tx.filter( Texture.NEAREST, Texture.NEAREST );
			tx.reload();
			return tx;
		}
		Pixmap was = new Pixmap( p.getWidth(), p.getHeight(), p.getFormat() );
		was.setBlending( Pixmap.Blending.None );
		was.drawPixmap( p, 0, 0 );
		int base = Integer.parseInt( V[vest.kind().ordinal()][0], 16 );
		for (int y = 0; y < p.getHeight(); y++){
			int[] top = TOPS[y / 18 % 4];
			for (int x = 0; x < p.getWidth(); x++){
				int c = p.getPixel( x, y );
				if ((c & 255) == 0) continue;
				//(the lightest tone is the sleeves': those stay his own)
				if (c >>> 8 == top[0])      p.drawPixel( x, y, base << 8 | 255 );
				else if (c >>> 8 == top[1]) p.drawPixel( x, y, color( '4', base ) << 8 | 255 );
			}
		}
		for (int y = 0; y + 18 <= p.getHeight(); y += 18) for (int x = 0; x + 18 <= p.getWidth(); x += 18) band( p, was, x, y, vest.kind().ordinal(), y / 72 == 0 && x == 2 * 18 );
		was.dispose();
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		tx.reload();
		return tx;
	}

	//dark, middle and light of the hair in the strip (art/tools/RollMotion.java)
	private static final int[][] HAIR = { { 0xbfa06e, 0xe0c996, 0xf1e3be }, { 0x1c1c2c, 0x2e2e44, 0x44445a }, { 0x181824, 0x262636, 0x38384c }, { 0xb6c2d4, 0xdce4f0, 0xf2f6fc } };

	//middle and dark of the four tops in the strip: gold, onyx, raven, silver
	private static final int[][] TOPS = { { 0xdcdce4, 0xb2b4c2 }, { 0x64646e, 0x484852 }, { 0x9a9aa2, 0x727278 }, { 0xe6ebf4, 0x96a2bc } };
}
