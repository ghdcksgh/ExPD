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
package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShelterPerson;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.ShelterLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public abstract class ShelterPlay extends InputHold {

	//a step takes longer than in play: he walks, he does not hurry
	private static final float STEP = 0.24f;
	private static final float SLIDE = 0.4f, LINE_FADE = 0.2f;
	private static final float TOP = 16, BOTTOM = 52;
	//should he not get somewhere, the scene goes on without
	private static final float WALK_LIMIT = 12f;
	private static final float FADE = 0.8f, NEXT_LINE = 1.3f, PAGE_OUT = 0.45f;

	protected interface Beat {
		void start();
		//t: seconds since it began
		boolean over( float t );
	}

	protected final Level level;
	protected final ArrayList<Beat> beats = new ArrayList<>();
	private int at = -1;
	private float since = 0, shown = 0;
	private boolean ending = false, tapped = false;

	private final ColorBlock top, bottom, dark;
	private float darkness = 0;
	private final ArrayList<RenderedTextBlock> page = new ArrayList<>();
	private final float topHeight, bottomHeight;
	private RenderedTextBlock who = null, line = null;
	private float lineTime = 0;

	public ShelterPlay( Level level ){
		this.level = level;

		RectF insets = ((PixelScene) Game.scene()).getCommonInsets();
		topHeight = TOP + insets.top;
		bottomHeight = BOTTOM + insets.bottom;
		top = new ColorBlock( camera.width, topHeight, 0xFF000000 );
		bottom = new ColorBlock( camera.width, bottomHeight, 0xFF000000 );
		for (ColorBlock b : new ColorBlock[]{ top, bottom }){
			b.camera = camera;
			Game.scene().add( b );
		}
		bands();

		dark = new ColorBlock( camera.width, camera.height, 0xFF000000 );
		dark.camera = camera;
		dark.alpha( 0 );
		Game.scene().add( dark );

		CharSprite.setMoveInterval( STEP );
	}

	//whose texts its lines are: the shelter's, or another map's (AlleyStory)
	protected Class<?> texts(){
		return ShelterLevel.class;
	}

	//lays out the beats
	protected abstract void script();

	//after the last of them, while the bands draw back
	protected void played(){}

	//--- the kinds of beats

	protected void pause( float seconds ){
		beats.add( new Beat() {
			@Override public void start() {}
			@Override public boolean over( float t ) { return t >= seconds; }
		} );
	}

	protected void walk( int x, int y ){
		int cell = x + level.width() * y;
		beats.add( new Beat() {
			@Override public void start() {}
			@Override public boolean over( float t ) {
				Hero hero = Dungeon.hero;
				if (t > WALK_LIMIT) return true;
				if (!hero.ready || hero.sprite.isMoving) return false;
				if (hero.pos == cell) return true;
				if (hero.handle( cell )) hero.next();
				return false;
			}
		} );
	}

	//who: null for the hero
	protected void say( String speaker, String key ){
		tell( speaker, Messages.get( texts(), key ) );
	}

	//the words themselves
	protected void tell( String speaker, String text ){
		beats.add( new Beat() {
			@Override public void start() {
				Hero hero = Dungeon.hero;
				ShelterPerson p = speaker == null ? null : person( speaker );
				if (p != null && p.sprite != null){
					p.sprite.turnTo( p.pos, hero.pos );
					hero.sprite.turnTo( hero.pos, p.pos );
				}
				String name = p == null ? Messages.get( ShelterLevel.class, "arrive_me" ) : p.name();
				show( name, p == null ? 0x9FD0FF : 0xF6C27E, text, 0xFFFFFF );
				//to be read again afterwards
				GLog.i( Messages.get( ShelterPerson.class, "says", name, text ) );
			}
			@Override public boolean over( float t ) { return read( t, text ); }
		} );
	}

	//not said aloud
	protected void think( String key ){
		String text = Messages.get( texts(), key );
		beats.add( new Beat() {
			@Override public void start() { show( null, 0, text, 0xB4BCC6 ); }
			@Override public boolean over( float t ) { return read( t, text ); }
		} );
	}

	//begun, and gone in the middle of it: what he says is not heard any more (Hush). atLoss: what is done as it goes
	protected void sayLost( String speaker, String key, Runnable atLoss ){
		say( speaker, key );
		Beat said = beats.remove( beats.size() - 1 );
		beats.add( new Beat() {
			private float gone = -1;
			@Override public void start() { said.start(); }
			@Override public boolean over( float t ) {
				if (gone < 0){
					if (t < 1.5f) return false;
					gone = t;
					fadeFrom = lineTime;
					atLoss.run();
				}
				if (t - gone < LOST + 0.5f) return false;
				clearLine();
				return true;
			}
		} );
	}

	private static final float LOST = 1.1f;
	private float fadeFrom = -1;

	private boolean read( float t, String text ){
		if (!tapped && t < 1.4f + 0.085f * text.length()) return false;
		clearLine();
		return true;
	}

	//something done at once
	protected void act( Runnable what ){
		beats.add( new Beat() {
			@Override public void start() { what.run(); }
			@Override public boolean over( float t ) { return true; }
		} );
	}

	//somebody else walks, cell by cell: x, y, x, y ..
	protected void walk( String somebody, int... way ){
		beats.add( new Beat() {
			private int k = 0;
			@Override public void start() {}
			@Override public boolean over( float t ) {
				ShelterPerson p = person( somebody );
				if (p == null || p.sprite == null || t > WALK_LIMIT) return true;
				if (p.sprite.isMoving) return false;
				if (k >= way.length) {
					p.sprite.idle();
					return true;
				}
				p.stepTo( way[k] + level.width() * way[k + 1] );
				k += 2;
				return false;
			}
		} );
	}

	protected void goesOut( String somebody ){
		ShelterPerson p = person( somebody );
		if (p == null || p.sprite == null) return;
		CharSprite s = p.sprite;
		p.destroy();
		s.parent.add( new AlphaTweener( s, 0, 0.25f ) {
			@Override
			protected void onComplete() {
				super.onComplete();
				s.killAndErase();
			}
		} );
	}

	//several one behind another, each where the one before was; the way is the first one's
	protected void walk( String[] line, int... way ){
		beats.add( new Beat() {
			private int k = 0;
			@Override public void start() {}
			@Override public boolean over( float t ) {
				if (t > WALK_LIMIT) return true;
				for (String s : line){
					ShelterPerson p = person( s );
					if (p == null || p.sprite == null) return true;
					if (p.sprite.isMoving) return false;
				}
				if (k >= way.length) {
					for (String s : line) person( s ).sprite.idle();
					return true;
				}
				int to = way[k] + level.width() * way[k + 1];
				for (String s : line){
					ShelterPerson p = person( s );
					int was = p.pos;
					p.stepTo( to );
					to = was;
				}
				k += 2;
				return false;
			}
		} );
	}

	//until something on the map has come to its end
	protected void until( java.util.function.BooleanSupplier done ){
		beats.add( new Beat() {
			@Override public void start() {}
			@Override public boolean over( float t ) { return done.getAsBoolean() || t > WALK_LIMIT; }
		} );
	}

	//the whole screen into the dark, or out of it
	protected void fade( boolean toDark ){
		beats.add( new Beat() {
			@Override public void start() {}
			@Override public boolean over( float t ) {
				darkness = Math.max( 0, Math.min( 1, toDark ? t / FADE : 1 - t / FADE ) );
				dark.alpha( darkness );
				return t >= FADE;
			}
		} );
	}

	//dark at once: a scene that begins with it
	protected void dark(){
		act( () -> dark.alpha( darkness = 1 ) );
	}

	//words in the dark, its lines one after another, as in CutsceneScene: a tap shows what is still to come, the next one goes on
	protected void page( String key ){
		String[] lines = Messages.get( texts(), key ).split( "\n\n" );
		beats.add( new Beat() {
			private float skipped = 0, going = -1;
			private RenderedTextBlock hint;

			@Override
			public void start() {
				float gap = 8, height = -gap;
				for (String l : lines){
					RenderedTextBlock b = PixelScene.renderTextBlock( l, 9 );
					b.maxWidth( (int) Math.min( camera.width - 24, 280 ) );
					b.align( RenderedTextBlock.CENTER_ALIGN );
					height += b.height() + gap;
					page.add( b );
				}
				float y = (camera.height - height) / 2f;
				for (RenderedTextBlock b : page){
					b.setPos( (camera.width - b.width()) / 2f, y );
					y += b.height() + gap;
				}
				hint = PixelScene.renderTextBlock( Messages.get( CutsceneScene.class, "tap" ), 6 );
				hint.hardlight( 0x777777 );
				hint.setPos( (camera.width - hint.width()) / 2f, camera.height - hint.height() - 8 );
				page.add( hint );
				for (RenderedTextBlock b : page){
					PixelScene.align( b );
					b.camera = camera;
					b.alpha( 0 );
					Game.scene().add( b );
				}
			}

			@Override
			public boolean over( float t ) {
				float now = t + skipped, all = (lines.length - 1) * NEXT_LINE + FADE;
				if (tapped && going < 0){
					if (now < all) skipped += all - now;
					else going = t;
				}
				float stay = going < 0 ? 1 : Math.max( 0, 1 - (t - going) / PAGE_OUT );
				for (int i = 0; i < page.size(); i++){
					float from = i < lines.length ? i * NEXT_LINE : all + 0.4f;
					page.get( i ).alpha( stay * Math.max( 0, Math.min( 1, (now - from) / FADE ) ) );
				}
				if (going < 0 || t - going < PAGE_OUT) return false;
				clearPage();
				return true;
			}
		} );
	}

	private void clearPage(){
		for (RenderedTextBlock b : page) b.killAndErase();
		page.clear();
	}

	protected ShelterPerson person( String who ){
		ShelterPerson near = null;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m : level.mobs){
			if (!(m instanceof ShelterPerson) || !((ShelterPerson) m).who().equals( who )) continue;
			//(of the two soldiers the one at the desk)
			if (near == null || level.distance( m.pos, Dungeon.hero.pos ) < level.distance( near.pos, Dungeon.hero.pos )) near = (ShelterPerson) m;
		}
		return near;
	}

	//--- what stands in the lower band

	private void show( String name, int nameColor, String text, int color ){
		clearLine();
		float width = Math.min( camera.width - 16, 260 );
		line = PixelScene.renderTextBlock( text, 8 );
		line.maxWidth( (int) width );
		line.align( RenderedTextBlock.CENTER_ALIGN );
		line.hardlight( color );
		float height = line.height();
		if (name != null){
			who = PixelScene.renderTextBlock( name, 6 );
			who.hardlight( nameColor );
			height += who.height() + 4;
		}
		float y = camera.height - bottomHeight + (BOTTOM - height) / 2f;
		if (who != null){
			who.setPos( (camera.width - who.width()) / 2f, y );
			y = who.bottom() + 4;
		}
		line.setPos( (camera.width - line.width()) / 2f, y );
		lineTime = 0;
		fadeFrom = -1;
		for (RenderedTextBlock t : new RenderedTextBlock[]{ who, line }) if (t != null){
			PixelScene.align( t );
			t.camera = camera;
			t.alpha( 0 );
			Game.scene().add( t );
		}
	}

	private void clearLine(){
		if (who != null) who.killAndErase();
		if (line != null) line.killAndErase();
		who = line = null;
	}

	private void bands(){
		top.y = -topHeight * (1 - shown);
		bottom.y = camera.height - bottomHeight * shown;
	}

	//---

	@Override
	public boolean onSignal( PointerEvent event ) {
		if (event != null && event.type == PointerEvent.Type.DOWN) tapped = true;
		return super.onSignal( event );
	}

	@Override
	protected boolean over() {
		return ending && shown <= 0;
	}

	@Override
	public void update() {
		GameScene.hideInterface( true );
		since += Game.elapsed;
		lineTime += Game.elapsed;

		shown = Math.max( 0, Math.min( 1, shown + (ending ? -1 : 1) * Game.elapsed / SLIDE ) );
		bands();
		for (RenderedTextBlock t : new RenderedTextBlock[]{ who, line }) if (t != null) t.alpha( Math.min( 1, lineTime / LINE_FADE ) );
		if (line != null && fadeFrom >= 0) line.alpha( Math.max( 0, 1 - (lineTime - fadeFrom) / LOST ) );

		if (!ending && Dungeon.hero != null && Dungeon.hero.sprite != null){
			if (at < 0) script();
			if (at < 0 || beats.get( at ).over( since )) next();
		}
		tapped = false;

		super.update();
	}

	private void next(){
		at++;
		since = 0;
		if (at < beats.size()) beats.get( at ).start();
		else {
			ending = true;
			played();
		}
	}

	@Override
	public void destroy() {
		super.destroy();
		clearLine();
		clearPage();
		dark.killAndErase();
		top.killAndErase();
		bottom.killAndErase();
		CharSprite.setMoveInterval( CharSprite.DEFAULT_MOVE_INTERVAL );
		GameScene.hideInterface( false );
	}
}
