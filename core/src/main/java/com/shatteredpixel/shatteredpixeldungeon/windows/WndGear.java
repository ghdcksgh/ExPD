package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.shatteredpixel.shatteredpixeldungeon.items.InBox;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.GunPart;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.InnerGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.GearSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RimPatch;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

import java.util.ArrayList;

public class WndGear extends WndUseItem {

	private static final int MARGIN = 7, STRIP = 12, TOP = 10;

	public static boolean shows( Item item ){
		return (item instanceof TestGun || item instanceof Vest) && !item.hidden();
	}

	private final boolean wide;
	private int w;

	private final WndBag beside;
	private String drawn = "";
	private static com.watabou.utils.Point savedPlace;

	public WndGear( Window owner, Item item ){
		this( owner, item, null );
	}

	public WndGear( Window owner, Item item, WndBag beside ){
		super( owner, item, true );
		this.beside = beside;
		com.watabou.noosa.PointerArea all = null;
		if (beside != null){
			blocker.active = false;
			//what hits nothing else in it goes no further
			add( all = new com.watabou.noosa.PointerArea( 0, 0, 0, 0 ) );
			drawn = state();
		}
		wide = PixelScene.uiCamera.width >= 262;
		stage = Math.min( 144, (int)PixelScene.uiCamera.width - 2*MARGIN - 4 - 10 - NUMBERS );
		w = Math.min( 150, (int)PixelScene.uiCamera.width - 2*MARGIN - 4 );
		int h = item instanceof Vest ? vest( (Vest) item ) : gun( (TestGun) item );

		RimPatch.block( this, 1 - MARGIN, 1 - MARGIN, w + 2*MARGIN - 2, STRIP, RimPatch.HEAD );
		RimPatch.block( this, 1 - MARGIN, 1 - MARGIN + STRIP, w + 2*MARGIN - 2, 1, RimPatch.EDGE_DIM );
		RenderedTextBlock name = RimPatch.label( this, Messages.titleCase( item.name() ), 0, 0, TITLE_COLOR );
		GearSheet.at( name, 0, 1 - MARGIN + (STRIP - name.height()) / 2f );
		RenderedTextBlock kind = RimPatch.label( this, item.kindName(), 0, 0, RimPatch.LABEL );
		//a gun's calibre beside its kind; alone, where the name leaves no room for both
		if (item instanceof MagGun){
			String calibre = ((MagGun) item).calibreName();
			kind.text( item.kindName() + " · " + calibre );
			if (name.width() + 6 + kind.width() > w - 10) kind.text( calibre );
		}
		GearSheet.at( kind, w - 10 - kind.width(), 1 - MARGIN + (STRIP - kind.height()) / 2f );
		WndBag.placeClose( this, w + MARGIN - 1 - 12, 1 - MARGIN );
		resize( w, h );
		if (all != null){
			all.x = chrome.x;
			all.y = chrome.y;
			all.width = chrome.width;
			all.height = chrome.height;
		}
		add( new WndBag.WindowMover( this, 1 - MARGIN, 1 - MARGIN, w + 2*MARGIN - 2 - 14, STRIP, new Runnable() {
			@Override
			public void run() {
				if (WndGear.this.beside != null) savedPlace = getOffset();
			}
		} ) );
	}

	//where it stands beside the bag: where he last put it, or at the left (on an upright screen at the top), off what he carries
	void settle(){
		if (savedPlace != null) offset( savedPlace );
		else if (PixelScene.landscape()) offset( -9999, 0 );
		else offset( 0, -9999 );
		boundOffsetWithMargin( 2 );
	}

	//what it shows, to know when that has changed
	private String state(){
		StringBuilder s = new StringBuilder( actionsOf( item ).toString() );
		TestGun gun = (TestGun) item;
		for (int i = 0; i < GunPart.PLACES; i++) s.append( gun.part( i ) == null ? "-" : gun.part( i ).kind().name() ).append( ' ' );
		s.append( gun.folded() );
		if (gun instanceof MagGun) s.append( ((MagGun) gun).loaded() ).append( ' ' ).append( ((MagGun) gun).mag == null ? 0 : System.identityHashCode( ((MagGun) gun).mag ) );
		return s.toString();
	}

	boolean stale(){ return !drawn.equals( state() ); }

	boolean over( com.watabou.utils.PointF p ){
		return p.x >= chrome.x && p.x < chrome.x + chrome.width && p.y >= chrome.y && p.y < chrome.y + chrome.height;
	}

	//the places on the gun: x, y, width; the last is the magazine's
	private static final int MAG = GunPart.PLACES;
	private final float[][] spots = new float[MAG + 1][];
	private com.watabou.noosa.ColorBlock mark;

	//its numbers, and what they would be with what is held over it: looked at once a frame, when that has changed
	private final ArrayList<GearSheet.Stat> numbers = new ArrayList<>();
	private float[] aside;
	private com.watabou.noosa.Group told;
	private Item wanted, shown;
	private int offPlace = -1, offShown = -1;

	@Override
	public synchronized void update(){
		super.update();
		if (wanted == shown && offPlace == offShown) return;
		shown = wanted;
		offShown = offPlace;
		TestGun gun = (TestGun) item;
		String[][] then = null;
		float[] to = null;
		if (shown != null || offShown >= 0){
			int place = shown == null ? offShown : shown instanceof GunPart ? gun.placeFor( (GunPart) shown ) : MAG;
			Item old = gun.swapped( place, shown == null ? gun.below( place ) : shown );
			then = gun.stats();
			to = gun.statShares();
			gun.swapped( place, old );
		}
		for (int i = 0; i < numbers.size(); i++) numbers.get( i ).show( then == null ? null : then[i][1], to == null ? 0 : to[i] );
		//what a part does that is no number of the gun: a scope's power...
		if (told != null) told.killAndErase();
		told = null;
		if (shown instanceof GunPart && aside != null){
			add( told = new com.watabou.noosa.Group() );
			int n = 0;
			for (String[] s : own( gun, (GunPart) shown )) if (n < 2) GearSheet.line( told, s[0], s[1], aside[0], aside[1] + 9 * n++, aside[2] );
		}
	}

	//the lines of a part that the gun's own numbers do not say
	private static ArrayList<String[]> own( TestGun gun, GunPart p ){
		ArrayList<String[]> all = new ArrayList<>();
		String fits = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get( GunPart.class, "stat_for" );
		next:
		for (String[] s : p.stats()){
			if (s[0].equals( fits )) continue;
			for (String[] g : gun.stats()) if (g[0].equals( s[0] )) continue next;
			all.add( s );
		}
		return all;
	}

	//something is held over the window: the place it would go to is lit. null: nothing is
	void light( Item held, boolean ok ){
		if (mark != null) mark.killAndErase();
		mark = null;
		wanted = ok && (held instanceof GunPart || held instanceof com.shatteredpixel.shatteredpixeldungeon.items.guns.Magazine && item instanceof MagGun && !(item instanceof InnerGun)) ? held : null;
		if (held == null) return;
		float[] s = spots[held instanceof GunPart ? ((TestGun) item).placeFor( (GunPart) held ) : MAG];
		if (s == null) return;
		mark = new com.watabou.noosa.ColorBlock( s[2], GearSheet.PLACE_H, ok ? 0x6644DD66 : 0x66DD4444 );
		mark.x = s[0];
		mark.y = s[1];
		add( mark );
	}

	@Override
	public boolean onSignal( com.watabou.input.KeyEvent event ){
		if (beside != null && beside.dragging() && event.code == com.badlogic.gdx.Input.Keys.R){
			if (event.pressed) beside.rotateDrag();
			return true;
		}
		return super.onSignal( event );
	}

	//the part or magazine in this place is held by the pointer (-1: none): the numbers without it
	void lifted( int place ){ offPlace = place; }

	@Override
	public void onBackPressed(){
		if (beside != null) WndBag.openGun = null;
		else super.onBackPressed();
	}

	@Override
	protected void act( String action ){
		if (beside == null || !item.keepsBagOpen( action )){
			super.act( action );
			return;
		}
		InBox.keep();
		if (Dungeon.hero.isAlive() && InBox.atHand( item )) item.execute( Dungeon.hero, action );
		Item.updateQuickslot();
	}

	//a place of the gun: a tap (choose), or what is in it dragged off the window: back into his bag
	private abstract class Place extends com.watabou.noosa.PointerArea {
		private com.watabou.utils.PointF from;
		private Image held;

		Place( float x, float y, float w ){
			super( x, y, w, GearSheet.PLACE_H );
		}

		abstract Image picture();
		abstract Item in();
		abstract void tapped();
		abstract void off();

		@Override
		protected void onPointerDown( com.watabou.input.PointerEvent event ){
			from = new com.watabou.utils.PointF( event.current.x, event.current.y );
			if (beside != null && in() != null) beside.partPressed( event, (TestGun) item, spot(), in() );
		}

		@Override
		protected void onDrag( com.watabou.input.PointerEvent event ){
			if (from == null) return;
			if (beside != null){
				if (in() != null) beside.dragMoved( event );
				return;
			}
			if (held == null){
				if (com.watabou.utils.PointF.distance( from, event.current ) < 5 * WndGear.this.camera.zoom || (held = picture()) == null) return;
				held.originToCenter();
				held.camera = PixelScene.uiCamera;
				WndGear.this.add( held );
			}
			com.watabou.utils.PointF u = PixelScene.uiCamera.screenToCamera( (int) event.current.x, (int) event.current.y );
			held.x = u.x - held.width / 2f;
			held.y = u.y - held.height / 2f;
			PixelScene.align( held );
			offPlace = over( WndGear.this.camera.screenToCamera( (int) event.current.x, (int) event.current.y ) ) ? -1 : spot();
		}

		abstract int spot();

		@Override
		protected void onPointerUp( com.watabou.input.PointerEvent event ){
			if (beside != null && beside.dragging()){
				from = null;
				offPlace = -1;
				beside.dragReleased( event );
				return;
			}
			boolean dragged = held != null, far = !over( WndGear.this.camera.screenToCamera( (int) event.current.x, (int) event.current.y ) );
			if (dragged) held.killAndErase();
			offPlace = -1;
			held = null;
			if (from == null) return;
			from = null;
			if (event.type == com.watabou.input.PointerEvent.Type.CANCEL) return;
			if (dragged && far) off();
			else if (!dragged && overlapsScreenPoint( (int) event.current.x, (int) event.current.y )) tapped();
		}
	}

	private static String word( String key ){ return Messages.get( WndGear.class, key ); }

	//---- a gun

	private static final int STAGE_H = 46, NUMBERS = 104, STEP = 13, STEP_WIDE = 12, ASIDE = 20;
	private final int stage;

	private int gun( TestGun gun ){
		if (wide) w = stage + 10 + NUMBERS;
		int g = wide ? stage : w;
		float slot = TOP + 8, from = slot + GearSheet.PLACE_H + 7, bottom = from + STAGE_H + 7;
		boolean pistol = gun.family() == TestGun.Family.PISTOL;

		GearSheet.box( this, 0, slot + 10, g, bottom - slot + 1, GearSheet.STAGE_EDGE, GearSheet.STAGE );
		Image look = gun.wornIcon();
		if (look == null) look = new ItemSprite( gun );
		GearSheet.enlarge( look, g - 10, STAGE_H, pistol ? 2.5f : 2f );
		look.x = (g - look.width()) / 2f;
		look.y = from + (STAGE_H - look.height()) / 2f;
		PixelScene.align( look );

		row( gun, look, g, slot, false, new int[]{ MAG, GunPart.SIGHT, GunPart.HANDGUARD, GunPart.DEVICE2, GunPart.MUZZLE }, new int[]{ 34, 34, 34, 34, 36 } );
		row( gun, look, g, bottom, true, new int[]{ GunPart.STOCK, GunPart.PISTOL, GunPart.GRIP, GunPart.DEVICE }, new int[]{ 36, 28, 28, 34 } );
		add( look );

		float under = bottom + GearSheet.PLACE_H + 11, x = wide ? g + 10 : 0, y = wide ? TOP : under + 2, full = wide ? NUMBERS : w, half = (full - 9) / 2f;
		String[][] stats = gun.stats();
		float[] shares = gun.statShares();
		for (int i = 0; i < stats.length; i++){
			numbers.add( new GearSheet.Stat( !wide && i == HASTY ? Messages.get( WndGear.class, "hasty" ) : stats[i][0], stats[i][1], shares[i], TestGun.LESS_IS_BETTER[i], wide ? x : x + i % 2 * (half + 9), wide ? y + i * STEP_WIDE : y + i / 2 * STEP, wide ? full : half ) );
			add( numbers.get( i ) );
		}
		if (wide) aside = new float[]{ x, y + stats.length * STEP_WIDE + 2, full };
		float end = wide ? Math.max( under, y + stats.length * STEP_WIDE + ASIDE ) : y + (stats.length + 1) / 2 * STEP;

		if (gun.held( Dungeon.hero ))            return buttons( end, null, TestGun.AC_LIGHT, TestGun.AC_FOLD, MagGun.AC_CHECK, MagGun.AC_UNLOAD, TestGun.AC_OFF );
		if (gun.isEquipped( Dungeon.hero ))      return buttons( end, null, TestGun.AC_FOLD, MagGun.AC_CHECK, MagGun.AC_UNLOAD, TestGun.AC_OFF );
		return buttons( end, null, TestGun.AC_FOLD, MagGun.AC_CHECK, MagGun.AC_UNLOAD );
	}

	//(TestGun.stats: the one whose name is too long for half a narrow window)
	private static final int HASTY = 3;

	private static final String[] WORDS = { "muzzle", "sight", "grip", "stock", "device", "handguard", "pistol", "device", "magazine" };

	//places in a row, those the gun has: the first at the left end, the last at the right, the others over or under where they sit on it
	private void row( TestGun gun, Image look, int g, float y, boolean under, int[] places, int[] widths ){
		//(a tube or a box that never comes out has no place of its own)
		ArrayList<float[]> all = new ArrayList<>();
		float full = -2;
		for (int i = 0; i < places.length; i++){
			boolean has = places[i] == MAG ? gun instanceof MagGun && !(gun instanceof InnerGun) : gun.hasPlace( places[i] );
			if (!has) continue;
			float at = places[i] == MAG ? -1 : look.x + look.width() * gun.at( places[i] );
			all.add( new float[]{ places[i], i == 0 ? 0 : i == places.length - 1 ? g - widths[i] : at - widths[i] / 2f, widths[i], at } );
			full += widths[i] + 2;
		}
		if (full > g) for (float[] p : all) p[2] = (int)(p[2] * (g - 2 * (all.size() - 1)) / (full - 2 * (all.size() - 1)));
		for (int i = 0; i < all.size(); i++) all.get( i )[1] = Math.round( Math.max( all.get( i )[1], i == 0 ? 0 : all.get( i - 1 )[1] + all.get( i - 1 )[2] + 2 ) );
		for (int i = all.size() - 1; i >= 0; i--) all.get( i )[1] = Math.min( all.get( i )[1], i == all.size() - 1 ? g - all.get( i )[2] : all.get( i + 1 )[1] - all.get( i )[2] - 2 );
		for (float[] p : all){
			int place = (int) p[0];
			if (place == MAG) magazine( (MagGun) gun, p[1], y, p[2] );
			else place( gun, place, place == GunPart.STOCK && gun.part( place ) != null && gun.part( place ).kind().chassis() ? "chassis" : WORDS[place], p[1], y, p[2], under, p[3], GearSheet.edge( look, (p[3] - look.x) / look.width(), under ) );
		}
	}

	//a magazine lies on its side in its place
	private static Image lying( Item mag ){
		Image in = mag.gridIcon();
		if (in == null) in = new ItemSprite( mag );
		if (in.height > in.width) in.angle = 90;
		return in;
	}

	private void magazine( final MagGun gun, float x, float y, float w ){
		GearSheet.place( this, word( "magazine" ), gun.mag == null ? null : lying( gun.mag ), false, x, y, w, false, -1, 0 );
		spots[MAG] = new float[]{ x, y, w };
		add( new Place( x, y, w ) {
			@Override
			Image picture(){ return gun.mag == null ? null : lying( gun.mag ); }
			@Override
			Item in(){ return gun.mag; }
			@Override
			int spot(){ return MAG; }
			@Override
			void tapped(){}
			@Override
			void off(){ if (actionsOf( gun ).contains( MagGun.AC_UNLOAD )) act( MagGun.AC_UNLOAD ); }
		} );
	}

	private void place( final TestGun gun, final int place, String word, float x, float y, float w, boolean under, float toX, float toY ){
		if (!gun.hasPlace( place )) return;
		GunPart in = gun.part( place );
		boolean fixed = TestGun.fixedHere( place );
		GearSheet.place( this, word( word ), in == null ? null : in.gridIcon(), fixed, x, y, w, under, toX, toY );
		if (fixed) return;
		spots[place] = new float[]{ x, y, w };
		add( new Place( x, y, w ) {
			@Override
			Image picture(){ return gun.part( place ) == null ? null : gun.part( place ).gridIcon(); }
			@Override
			Item in(){ return gun.part( place ); }
			@Override
			int spot(){ return place; }
			@Override
			void tapped(){ choose( gun, place ); }
			@Override
			void off(){
				if (!Dungeon.hero.hands() || !InBox.atHand( gun )) return;
				if (beside == null) hide();
				gun.unfit( Dungeon.hero, place );
			}
		} );
	}

	private void choose( final TestGun gun, final int place ){
		final GunPart in = gun.part( place );
		final ArrayList<GunPart> can = new ArrayList<>();
		for (Item i : Dungeon.hero.belongings) if (i instanceof GunPart) can.add( (GunPart) i );
		can.addAll( InBox.all( GunPart.class ) );
		for (int i = can.size() - 1; i >= 0; i--) if (can.get( i ).kind().place != GunPart.sort( place ) || !can.get( i ).fits( gun )) can.remove( i );
		if (can.isEmpty() && in == null){
			com.shatteredpixel.shatteredpixeldungeon.utils.GLog.i( word( "none_fits" ) );
			return;
		}
		InBox.keep();
		com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show( new PartList( gun, place, can ) );
	}

	//what can go on a place, each with what it would change in the gun, better in green, worse in red; the last row takes off what is there
	private class PartList extends Window {

		private final ArrayList<float[]> rows = new ArrayList<>();

		PartList( final TestGun gun, final int place, final ArrayList<GunPart> can ){
			super();
			final GunPart in = gun.part( place );
			final int wide = PixelScene.landscape() ? 190 : 124;
			RenderedTextBlock title = PixelScene.renderTextBlock( in == null ? GunPart.placeName( place ) : GunPart.placeName( place ) + ": " + in.name(), 7 );
			title.maxWidth( wide );
			title.hardlight( RimPatch.BRIGHT );
			add( title );
			GearSheet.at( title, 0, 0 );
			float top = title.bottom() + 4;

			com.watabou.noosa.ui.Component all = new com.watabou.noosa.ui.Component();
			float y = 0;
			for (GunPart p : can) y = row( all, gun, place, p, p.name(), y, wide ) + 2;
			if (in != null) y = row( all, gun, place, gun.below( place ), word( "take_off" ), y, wide ) + 2;
			y -= 2;
			all.setSize( wide, y );
			float shows = Math.min( y, (int)PixelScene.uiCamera.height - 30 - top );
			resize( wide, (int)Math.ceil( top + shows ) );
			com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane pane = new com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane( all ){
				@Override
				public void onClick( float px, float py ){
					for (int i = 0; i < rows.size(); i++) if (py >= rows.get( i )[0] && py < rows.get( i )[1]){
						com.watabou.noosa.audio.Sample.INSTANCE.play( com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.CLICK );
						Window bag = owner;
						PartList.this.hide();
						if (beside == null) WndGear.this.hide();
						if (i < can.size()) gun.fit( Dungeon.hero, can.get( i ), place );
						else gun.unfit( Dungeon.hero, place );
						if (beside == null && Dungeon.hero.hands() && bag != null && bag.parent != null) com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.show( new WndGear( bag, gun ) );
						return;
					}
				}
			};
			add( pane );
			pane.setRect( 0, top, wide, shows );
		}

		//one of them; returns its lower edge
		private float row( com.watabou.noosa.ui.Component all, TestGun gun, int place, GunPart p, String name, float y, float wide ){
			String[][] now = gun.stats();
			float[] is = gun.statShares();
			Item old = gun.swapped( place, p );
			String[][] then = gun.stats();
			float[] to = gun.statShares();
			gun.swapped( place, old );
			com.watabou.noosa.Group words = new com.watabou.noosa.Group();
			float x = 40, ty = y + 4;
			RimPatch.label( words, name, x, ty, RimPatch.BRIGHT );
			ty += 10;
			for (int i = 0; i < now.length; i++) if (!now[i][1].equals( then[i][1] )){
				RimPatch.label( words, now[i][0], x, ty, RimPatch.LABEL );
				RenderedTextBlock v = RimPatch.label( words, GearSheet.change( now[i][1], then[i][1] ), x, ty, to[i] < is[i] == TestGun.LESS_IS_BETTER[i] ? GearSheet.BETTER : GearSheet.WORSE );
				GearSheet.at( v, wide - 5 - v.width(), ty );
				ty += 8;
			}
			if (p != null && p != gun.below( place )) for (String[] s : own( gun, p )){
				GearSheet.line( words, s[0], s[1], x, ty, wide - 5 - x );
				ty += 8;
			}
			float h = Math.max( 22, ty + 2 - y );
			GearSheet.box( all, 0, y, wide, h, RimPatch.EDGE, RimPatch.TROUGH );
			GunPart look = p != null ? p : gun.part( place );
			if (look != null){
				Image i = look.gridIcon();
				GearSheet.enlarge( i, 32, 18, 1 );
				if (p == null || p == gun.below( place )) i.alpha( 0.35f );
				GearSheet.middle( all, i, 2, y, 36, h );
			}
			all.add( words );
			rows.add( new float[]{ y, y + h } );
			return y + h;
		}
	}

	//---- a vest

	private int vest( Vest vest ){
		if (wide) w = 236;
		boolean carrier = vest.kind().carrier();
		Image look = vest.gridIcon();
		float ph = look.height() + 6, pw = wide ? 92 : w;
		GearSheet.box( this, 0, TOP, pw, ph, GearSheet.STAGE_EDGE, GearSheet.STAGE );
		GearSheet.middle( this, look, 0, TOP, pw, ph );

		float x = wide ? pw + 10 : 0, y = wide ? TOP : TOP + ph + 5, full = wide ? w - x : w, half = (full - 10) / 2f;
		for (boolean behind : new boolean[]{ false, true }){
			float sx = behind ? x + half + 10 : x, sy = y;
			RimPatch.label( this, word( behind ? "back" : "front" ), sx, sy, RimPatch.LABEL );
			sy += 9;
			if (carrier){
				Item plate = vest.plate( behind );
				float px = sx + (half - 43) / 2f;
				GearSheet.box( this, px, sy, 43, 43, RimPatch.EDGE, RimPatch.TROUGH );
				if (plate != null) GearSheet.middle( this, plate.gridIcon(), px, sy, 43, 43 );
				sy += 45;
			}
			GearSheet.side( this, vest, behind, sx, sy, half );
		}
		y += 9 + (carrier ? 45 : 0) + GearSheet.SIDE + 2;

		RimPatch.block( this, x, y, full, 1, RimPatch.EDGE_DIM );
		y += 4;
		for (String[] s : vest.sheetLines()){
			GearSheet.line( this, s[0], s[1], x, y, full );
			y += 9;
		}
		float end = Math.max( y, TOP + ph );
		return vest.isEquipped( Dungeon.hero ) ? buttons( end, null, EquipableItem.AC_UNEQUIP ) : buttons( end, EquipableItem.AC_EQUIP );
	}

	//---- the row at the bottom, of what can be done now. Returns the window's height

	private int buttons( float y, String main, String... rest ){
		ArrayList<String> can = actionsOf( item );
		GearSheet.Flat first = main != null && can.contains( main ) ? button( main, true ) : null;
		ArrayList<GearSheet.Flat> others = new ArrayList<>();
		for (String a : rest) if (can.contains( a )) others.add( button( a, false ) );
		if (first == null && others.isEmpty()) return (int)Math.ceil( y );
		//(too many beside the one that matters: under it)
		if (first != null && others.size() > (wide ? 5 : 3)){
			GearSheet.row( this, first, new ArrayList<GearSheet.Flat>(), 0, y + 3, w );
			y += GearSheet.FLAT_H + 2;
			first = null;
		}
		GearSheet.row( this, first, others, 0, y + 3, w );
		return (int)Math.ceil( y + 3 + GearSheet.FLAT_H );
	}

	private GearSheet.Flat button( final String action, boolean main ){
		return new GearSheet.Flat( words( action ), main, new Runnable() {
			@Override
			public void run() {
				act( action );
			}
		} );
	}

	private String words( String action ){
		if (action.equals( TestGun.AC_WEAR ) && item instanceof TestGun) return word( "wear" );
		if (action.equals( MagGun.AC_CHECK ))  return word( "count" );
		if (action.equals( MagGun.AC_UNLOAD )) return word( "out" );
		return item.actionName( action, Dungeon.hero );
	}
}
