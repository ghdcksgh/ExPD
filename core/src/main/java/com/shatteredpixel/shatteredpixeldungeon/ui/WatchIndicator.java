package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.Image;
import com.watabou.utils.DeviceCompat;

public class WatchIndicator extends Tag {

	private static final int READY = 0xA3A695, WATCHES = 0xD9C98A;

	private Image icon;
	private RenderedTextBlock key;
	private String keyShown;
	private RenderedTextBlock state;
	private String stateShown = "";
	private int color = READY;
	//is the mouse on it? (Tactics.wouldWatch)
	public static boolean pointedAt = false;

	public WatchIndicator() {
		super( READY );
		setSize( SIZE, SIZE );
		visible = false;
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.WATCH;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = new Image( "interfaces/watch.png" );
		add( icon );
		state = RimPatch.label( this, "", 0, 0, 0xF0B93C );
		if (DeviceCompat.isDesktop()) key = RimPatch.label( this, "", 0, 0, 0xC9C7B8 );
	}

	@Override
	protected void layout() {
		super.layout();
		if (!flipped)   icon.x = x + (SIZE - icon.width()) / 2f + 1;
		else            icon.x = x + width - (SIZE + icon.width()) / 2f - 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align( icon );
		float off = 2;
		if (key != null){
			key.setPos( flipped ? x + width + off : x - key.width() - off, y + (height - key.height()) / 2f );
			PixelScene.align( key );
			off += key.width() + 4;
		}
		if (state == null) return;
		state.setPos( flipped ? x + width + off : x - state.width() - off, y + (height - state.height()) / 2f );
		PixelScene.align( state );
	}

	@Override
	protected void onPointerDown() {
		if (Dungeon.hero.ready) brightnessWithColor( 1.5f );
	}

	@Override
	protected void onPointerUp() {
		if (Dungeon.hero.ready) brightnessWithColor( 1f );
	}

	@Override
	protected void onClick() {
		super.onClick();
		Hero hero = Dungeon.hero;
		TestGun gun = gun();
		if (!visible || !hero.ready || gun == null) return;
		if (TestGun.asksWatch()){
			//(once more: the way that is drawn)
			float[] to = Tactics.wouldWatch();
			GameScene.cancelCellSelector();
			gun.watch( to[0], to[1] );
		} else {
			gun.execute( hero, TestGun.AC_WATCH );
		}
	}

	private static TestGun gun(){
		Hero hero = Dungeon.hero;
		return hero == null || !hero.isAlive() || Dungeon.level == null || Dungeon.level.noGuns() ? null : hero.belongings.gunInHand();
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( WndKeyBindings.class, "watch" ) );
	}

	@Override
	public void update() {
		visible = gun() != null && !GameScene.interfaceHidden();
		if (visible){
			int now = Tactics.watching() ? WATCHES : READY;
			if (now != color) setColor( color = now );
		}
		if (state != null){
			Hero hero = Dungeon.hero;
			boolean on = visible && Tactics.watching();
			String s = visible && TestGun.asksWatch() ? Messages.get( this, "this_way" ) : !on ? "" : hero.holdOn > 0 ? Messages.get( this, "on_turns", hero.holdOn ) : Messages.get( this, "on" );
			if (!s.equals( stateShown )){
				state.text( stateShown = s );
				state.hardlight( TestGun.asksWatch() ? 0xF2F2EC : 0xF0B93C );
				layout();
			}
		}
		if (key != null){
			int code = KeyBindings.getFirstKeyForAction( SPDAction.WATCH, false );
			String name = code == 0 ? "" : KeyBindings.getKeyName( code );
			pointedAt = false;
			if (visible && camera() != null){
				com.watabou.utils.PointF at = com.watabou.input.PointerEvent.currentHoverPos(), p = camera().screenToCamera( (int) at.x, (int) at.y );
				pointedAt = p.x >= left() && p.x < right() && p.y >= top() && p.y < bottom();
			}
			if (!name.equals( keyShown )){
				key.text( keyShown = name );
				layout();
			}
		}
		super.update();
	}
}
