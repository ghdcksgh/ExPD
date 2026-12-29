package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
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

//Extract Pixel Dungeon: the light on the gun in his hands, on or off; there only while it has one (key L)
public class LightIndicator extends Tag {

	private static final int READY = 0xA3A695, ON = 0xF2E7B4;

	private Image icon;
	private RenderedTextBlock key;
	private String keyShown;
	private int color = READY;

	public LightIndicator() {
		super( READY );
		setSize( SIZE, SIZE );
		visible = false;
	}

	@Override
	public GameAction keyAction() {
		return SPDAction.GUN_LIGHT;
	}

	@Override
	protected void createChildren() {
		super.createChildren();
		icon = new Image( "interfaces/gun_light.png" );
		add( icon );
		if (DeviceCompat.isDesktop()) key = RimPatch.label( this, "", 0, 0, 0xC9C7B8 );
	}

	@Override
	protected void layout() {
		super.layout();
		if (!flipped)   icon.x = x + (SIZE - icon.width()) / 2f + 1;
		else            icon.x = x + width - (SIZE + icon.width()) / 2f - 1;
		icon.y = y + (height - icon.height()) / 2f;
		PixelScene.align( icon );
		if (key == null) return;
		key.setPos( flipped ? x + width + 2 : x - key.width() - 2, y + (height - key.height()) / 2f );
		PixelScene.align( key );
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
		TestGun gun = gun();
		if (visible && gun != null) gun.switchLight();
	}

	private static TestGun gun(){
		Hero hero = Dungeon.hero;
		return hero == null || !hero.isAlive() || Dungeon.level == null || Dungeon.level.noGuns() ? null : hero.belongings.gunInHand();
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase( Messages.get( WndKeyBindings.class, "gun_light" ) );
	}

	@Override
	public void update() {
		visible = gun() != null && gun().light() != null && !GameScene.interfaceHidden();
		if (visible){
			int now = gun().lightOn ? ON : READY;
			if (now != color) setColor( color = now );
		}
		if (key != null){
			int code = KeyBindings.getFirstKeyForAction( SPDAction.GUN_LIGHT, false );
			String name = code == 0 ? "" : KeyBindings.getKeyName( code );
			if (!name.equals( keyShown )){
				key.text( keyShown = name );
				layout();
			}
		}
		super.update();
	}
}
