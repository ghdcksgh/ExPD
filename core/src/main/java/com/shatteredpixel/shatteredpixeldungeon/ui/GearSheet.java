package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Plate;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.gltextures.SmartTexture;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.RectF;

public class GearSheet {

	public static final int BAR = 0xFF8E9698, LOCKED = 0xFF17191A, STAGE = 0xFF0E1010, STAGE_EDGE = 0xFF202425, NONE = 0x6A6F71;

	public static void at( RenderedTextBlock t, float x, float y ){
		t.setPos( x, y );
		PixelScene.align( t );
	}

	public static void box( Group g, float x, float y, float w, float h, int edge, int in ){
		RimPatch.block( g, x, y, w, h, edge );
		RimPatch.block( g, x + 1, y + 1, w - 2, h - 2, in );
	}

	//a picture in the middle of a place
	public static void middle( Group g, Image i, float x, float y, float w, float h ){
		i.x = x + (w - i.width()) / 2f;
		i.y = y + (h - i.height()) / 2f;
		PixelScene.align( i );
		g.add( i );
	}

	//as large as fits, up to `most` times. Each of its pixels covers the same whole number of the screen's, or it looks broken
	public static void enlarge( Image i, float w, float h, float most ){
		int zoom = Math.round( PixelScene.uiCamera.zoom );
		boolean lies = i.angle != 0;
		float fit = Math.min( Math.min( w / (lies ? i.height : i.width), h / (lies ? i.width : i.height) ), most );
		i.scale.set( Math.max( 1, (int)(fit * zoom + 0.01f) ) / (float)zoom );
	}

	//its name at the left, the value at the right
	public static void line( Group g, String name, String value, float x, float y, float w ){
		RimPatch.label( g, name, x, y, RimPatch.LABEL );
		RenderedTextBlock v = RimPatch.label( g, value, x, y, RimPatch.TEXT );
		at( v, x + w - v.width(), y );
	}

	//and a bar under both; share: how much of it is filled
	public static void stat( Group g, String name, String value, float share, float x, float y, float w ){
		line( g, name, value, x, y, w );
		bar( g, share, BAR, x, y + 7, w );
	}

	public static final int BETTER = 0x8CC26E, WORSE = 0xD9705F;

	public static class Stat extends Group {
		private final String name, value;
		private final float share, x, y, w;
		private final boolean lessIsBetter;

		public Stat( String name, String value, float share, boolean lessIsBetter, float x, float y, float w ){
			this.name = name;
			this.value = value;
			this.share = share;
			this.lessIsBetter = lessIsBetter;
			this.x = x;
			this.y = y;
			this.w = w;
			stat( this, name, value, share, x, y, w );
		}

		//null: as it is
		public void show( String then, float to ){
			clear();
			if (then == null || then.equals( value )){
				stat( this, name, value, share, x, y, w );
				return;
			}
			int color = to < share == lessIsBetter ? BETTER : WORSE;
			RenderedTextBlock n = RimPatch.label( this, name, x, y, RimPatch.LABEL );
			RenderedTextBlock v = RimPatch.label( this, change( value, then ), x, y, color );
			//(no room for both numbers: only what it becomes, in its colour)
			if (n.width() + 2 + v.width() > w){
				remove( v );
				v.destroy();
				v = RimPatch.label( this, then, x, y, color );
			}
			at( v, x + w - v.width(), y );
			bar( this, Math.min( share, to ), BAR, x, y + 7, w );
			float from = Math.round( w * Math.min( 1, Math.min( share, to ) ) ), end = Math.round( w * Math.min( 1, Math.max( share, to ) ) );
			if (from >= w) from = w - 1;
			RimPatch.block( this, x + from, y + 7, Math.max( 1, end - from ), 2, 0xFF000000 | color );
		}
	}

	public static String change( String a, String b ){
		int same = 0;
		while (same < a.length() && same < b.length() && a.charAt( a.length() - 1 - same ) == b.charAt( b.length() - 1 - same ) && !Character.isDigit( a.charAt( a.length() - 1 - same ) )) same++;
		return a.substring( 0, a.length() - same ) + " → " + b;
	}

	private static void bar( Group g, float share, int color, float x, float y, float w ){
		RimPatch.block( g, x, y, w, 2, RimPatch.TROUGH );
		if (share > 0) RimPatch.block( g, x, y, Math.max( 1, Math.round( w * Math.min( 1, share ) ) ), 2, color );
	}

	//the class: six small places, filled up to it
	public static void pips( Group g, int n, float x, float y, int each ){
		for (int i = 0; i < 6; i++) RimPatch.block( g, x + i * (each + 1), y, each, 3, i < n ? 0xFFC9C3A4 : 0xFF2C2F31 );
	}

	//of one side of a vest: the class of what stops rounds there, and what is left of it. Two lines and a bar, SIDE high
	public static final int SIDE = 20;
	public static void side( Group g, Vest vest, boolean behind, float x, float y, float w ){
		Plate p = vest.plate( behind );
		if (vest.kind().carrier() && p == null){
			RimPatch.label( g, Messages.get( GearSheet.class, "empty" ), x, y, NONE );
			return;
		}
		int level = p != null ? p.kind().level : vest.kind().level;
		float left = p != null ? p.left() : vest.left( behind ), most = p != null ? p.kind().most : vest.most( behind );
		int each = w < 50 ? 2 : 4;
		RimPatch.label( g, Messages.get( Plate.class, "value_level", level ), x, y, RimPatch.TEXT );
		pips( g, level, x + w - 6 * (each + 1) + 1, y + 1, each );
		line( g, Messages.get( GearSheet.class, "left" ), (int)Math.ceil( left ) + "/" + (int)most, x, y + 9, w );
		bar( g, left / most, left < most * .34f ? 0xFFD05A48 : left < most * .67f ? 0xFFE0B458 : BAR, x, y + 16, w );
	}

	private static void padlock( Group g, float x, float y ){
		int c = 0xFF7C8284;
		RimPatch.block( g, x + 1, y, 3, 1, c );
		RimPatch.block( g, x, y + 1, 1, 2, c );
		RimPatch.block( g, x + 4, y + 1, 1, 2, c );
		RimPatch.block( g, x - 1, y + 3, 7, 5, c );
		RimPatch.block( g, x + 2, y + 5, 1, 1, LOCKED );
	}

	public static final int PLACE_H = 21;
	public static void place( Group g, String name, Image in, boolean locked, float x, float y, float w, boolean under, float toX, float toY ){
		int edge = locked ? RimPatch.EDGE_DIM : RimPatch.EDGE, line = 0xFF34393B;
		if (toX >= 0){
			float cx = Math.round( x + w / 2 ), bend = under ? y - 4 : y + PLACE_H + 4;
			toX = Math.round( toX );
			RimPatch.block( g, cx, Math.min( bend, under ? y : y + PLACE_H ), 1, 4, line );
			RimPatch.block( g, Math.min( cx, toX ), bend, Math.abs( toX - cx ) + 1, 1, line );
			if (under ? toY < bend : toY > bend) RimPatch.block( g, toX, Math.min( bend, toY ), 1, Math.abs( bend - toY ), line );
		}
		box( g, x, y, w, PLACE_H, edge, locked ? LOCKED : RimPatch.TROUGH );
		if (in != null){
			enlarge( in, w - 2, PLACE_H - 2, 1 );
			if (in.angle != 0){
				//(turned round its middle)
				in.originToCenter();
				in.x = x + (w - in.width) / 2f;
				in.y = y + (PLACE_H - in.height) / 2f;
				PixelScene.align( in );
				g.add( in );
			} else middle( g, in, x, y, w, PLACE_H );
		}
		//(over the corner of what is in it, not over it)
		if (locked) padlock( g, in == null ? x + w / 2 - 2 : x + w - 8, in == null ? y + 6 : y + 2 );
		RenderedTextBlock t = RimPatch.label( g, name, 0, 0, locked ? NONE : RimPatch.LABEL );
		if (t.width() > w + 1 && name.indexOf( ' ' ) > 0){
			g.remove( t );
			t.destroy();
			t = RimPatch.label( g, name.substring( name.lastIndexOf( ' ' ) + 1 ), 0, 0, locked ? NONE : RimPatch.LABEL );
		}
		at( t, x + (w - t.width()) / 2f, under ? y + PLACE_H + 1 : y - 8 );
	}

	//where the picture begins (or, from below, ends) in this column of it: share 0 to 1 of its width. In the coordinates it is drawn in
	public static float edge( Image i, float share, boolean below ){
		if (!(i.texture instanceof SmartTexture) || ((SmartTexture) i.texture).bitmap == null) return i.y + (below ? i.height() : 0);
		SmartTexture tx = (SmartTexture) i.texture;
		RectF f = i.frame();
		int left = Math.round( f.left * tx.width ), top = Math.round( f.top * tx.height ), w = Math.round( i.width ), h = Math.round( i.height );
		int x = left + Math.max( 0, Math.min( w - 1, (int)(share * w) ) );
		for (int n = 0; n < h; n++){
			int y = below ? h - 1 - n : n;
			if ((tx.getPixel( x, top + y ) >>> 24) > 100) return i.y + (below ? y + 1 : y) * i.scale.y;
		}
		return i.y + i.height() / 2f;
	}

	//a flat button: the one that matters is wide, with a pale edge
	public static class Flat extends Button {

		private final Runnable does;
		private final ColorBlock edge, in;
		private final RenderedTextBlock text;

		public Flat( String words, boolean main, Runnable does ){
			super();
			this.does = does;
			add( edge = new ColorBlock( 1, 1, main ? 0xFFB9B49A : RimPatch.EDGE ) );
			add( in = new ColorBlock( 1, 1, main ? 0xFF454C4B : 0xFF1A1C1D ) );
			text = PixelScene.renderTextBlock( words, main ? 7 : 6 );
			text.setHightlighting( false );
			text.hardlight( main ? RimPatch.BRIGHT : RimPatch.TEXT );
			add( text );
		}

		@Override
		protected void layout() {
			super.layout();
			edge.x = x;
			edge.y = y;
			edge.size( width, height );
			in.x = x + 1;
			in.y = y + 1;
			in.size( width - 2, height - 2 );
			at( text, x + (width - text.width()) / 2f, y + (height - text.height()) / 2f );
		}

		@Override
		protected void onPointerDown() {
			in.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			in.resetColor();
			in.hardlight( 1f, 1f, 1f );
		}

		@Override
		protected void onClick() {
			does.run();
		}
	}

	//a row of them, FLAT_H high: the first one that matters (or null), the others at the right, as wide as their words
	public static final int FLAT_H = 17;
	public static void row( Group g, Flat main, java.util.List<Flat> rest, float x, float y, float w ){
		float right = x + w;
		for (int i = rest.size() - 1; i >= 0; i--){
			Flat b = rest.get( i );
			float each = main == null && rest.size() == 1 ? w : Math.max( 24, b.text.width() + 8 );
			right -= each;
			b.setRect( right, y, each, FLAT_H );
			g.add( b );
			right -= 2;
		}
		if (main != null){
			main.setRect( x, y, right - x, FLAT_H );
			g.add( main );
		}
	}
}
