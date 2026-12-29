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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeadWound;
import com.shatteredpixel.shatteredpixeldungeon.effects.CircleArc;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameMath;

public class StatusPane extends Component {

	private NinePatch bg;
	private Image avatar;
	private Button heroInfo;
	public static float talentBlink;
	private float warning;

	public static final float FLASH_RATE = (float)(Math.PI*1.5f); //1.5 blinks per second

	private int lastTier = 0;

	private Image shieldHP;
	private Image hp;
	private Image Dot; //a visual darkening over HP and shield that shows total incoming DOT
	private BitmapText hpText;
	private Image headHP;
	private BitmapText headText;
	private int bodyW;
	private static final int HEAD_W_LARGE = 28, HEAD_W_SMALL = 11, HEAD_GAP = 2;
	private int oldHead = -1;
	private Button heroInfoOnBar;

	private Image exp;
	private BitmapText expText;

	private int lastLvl = -1;
	private LoadGauge load;

	private BitmapText level;

	private BuffIndicator buffs;
	private Compass compass;

	private BusyIndicator busy;
	private CircleArc counter;

	private boolean large;

	private static final int BUFF_ROW = 17, BOX_H = 30, HEAD_BAR = 32, BODY_BAR = 83, XP_BAR = 109;
	public static final int LARGE_HEIGHT = BUFF_ROW + BOX_H + 4;
	private RenderedTextBlock headName, bodyName, headNum, bodyNum, levelText;
	private ColorBlock[] troughs;
	private int buffsShown = 0;

	//where the messages end
	public float logBottom(){
		return large && buffsShown == 0 ? y + BUFF_ROW : top();
	}

	private void placeNumber( RenderedTextBlock t, float right ){
		t.setPos( right - t.width(), y + BUFF_ROW + 3 );
		PixelScene.align( t );
	}

	//potentially extends the hero portrait space to avoid some cutouts
	public static float heroPaneExtraWidth = 0;
	private NinePatch heroPaneCutout;
	//potentially shrinks and/or repositions the hp bar to avoid some cutouts
	public static int hpBarMaxWidth = 50;
	private Image hpCutout;
	//potentially adjusts the row(s) of the the buff indicator to avoid some cutouts
	public static float[] buffBarRowMaxWidths;
	public static float[] buffBarRowAdjusts;

	public StatusPane( boolean large ){
		super();

		String asset = Assets.Interfaces.STATUS;

		this.large = large;

		if (large)  bg = new NinePatch( asset, 0, 64, 41, BOX_H, 33, 0, 4, 0 );
		else        bg = new NinePatch( asset, 0,  0, 82, 38, 32, 0, 5, 0 );
		add( bg );

		heroPaneCutout = new NinePatch(asset, 0, 0, 5, 36, 4, 0, 0, 0);
		heroPaneCutout.visible = false;
		add(heroPaneCutout);

		hpCutout = new Image(asset, 90, 0, 12, 9);
		hpCutout.visible = false;
		add(hpCutout);

		heroInfo = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				bg.brightness(1.2f);
				heroPaneCutout.brightness(1.2f);
			}

			@Override
			protected void onPointerUp() {
				bg.resetColor();
				heroPaneCutout.resetColor();
			}

			@Override
			protected void onClick () {
				Camera.main.panTo( Dungeon.hero.sprite.center(), 5f );
				GameScene.show( new WndHero() );
			}
			
			@Override
			public GameAction keyAction() {
				return SPDAction.HERO_INFO;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}
		};
		add(heroInfo);

		avatar = HeroSprite.avatar( Dungeon.hero );
		showPortrait();
		add( avatar );

		if (large){
			troughs = new ColorBlock[]{ new ColorBlock( HEAD_BAR + 2, 7, RimPatch.TROUGH ), new ColorBlock( BODY_BAR + 2, 7, RimPatch.TROUGH ), new ColorBlock( XP_BAR, 2, RimPatch.EDGE_DIM ) };
			for (ColorBlock t : troughs) add( t );
		}

		talentBlink = 0;

		compass = new Compass( Statistics.amuletObtained ? Dungeon.level.entrance() : Dungeon.level.exit() );
		add( compass );

		if (large)  shieldHP = new Image(asset, 0, 112, BODY_BAR, 5);
		else        shieldHP = new Image(asset, 0, 44, 50, 4);
		add(shieldHP);

		if (large)  hp = new Image(asset, 0, 103, BODY_BAR, 5);
		else        hp = new Image(asset, 0, 40, 50, 4);
		add( hp );

		if (large)  Dot = new Image(asset, 0, 103, BODY_BAR, 5);
		else        Dot = new Image(asset, 0, 40, 50, 4);
		Dot.hardlight(0, 0, 0);
		Dot.alpha(0.25f);
		add( Dot );

		if (large)  headHP = new Image(asset, 0, 103, HEAD_BAR, 5);
		else        headHP = new Image(asset, 0, 44, HEAD_W_SMALL, 4);
		//the pale shield bar coloured orange, so it is not taken for the body's (the large pane names them)
		if (!large) headHP.hardlight( 0.95f, 0.5f, 0.25f );
		add( headHP );

		if (large){
			headName  = RimPatch.label( this, Messages.get( this, "head" ), 0, 0, RimPatch.LABEL );
			bodyName  = RimPatch.label( this, Messages.get( this, "body" ), 0, 0, RimPatch.LABEL );
			headNum   = RimPatch.label( this, "", 0, 0, RimPatch.TEXT );
			bodyNum   = RimPatch.label( this, "", 0, 0, RimPatch.TEXT );
			levelText = RimPatch.label( this, "", 0, 0, RimPatch.LABEL );
		}

		hpText = new BitmapText(PixelScene.pixelFont);
		hpText.alpha(0.6f);
		add(hpText);

		headText = new BitmapText(PixelScene.pixelFont);
		headText.alpha(0.6f);
		add(headText);

		heroInfoOnBar = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				bg.brightness(1.2f);
				heroPaneCutout.brightness(1.2f);
			}

			@Override
			protected void onPointerUp() {
				bg.resetColor();
				heroPaneCutout.resetColor();
			}

			@Override
			protected void onClick () {
				Camera.main.panTo( Dungeon.hero.sprite.center(), 5f );
				GameScene.show( new WndHero() );
			}
		};
		add(heroInfoOnBar);

		if (large)  exp = new Image(asset, 0, 121, XP_BAR, 2);
		else        exp = new Image(asset, 0, 48, 17, 4);
		add( exp );

		expText = new BitmapText(PixelScene.pixelFont);
		expText.hardlight( 0xFFFFAA );
		expText.alpha(0.6f);
		add(expText);

		level = new BitmapText( PixelScene.pixelFont);
		level.hardlight( 0xFFFFAA );
		add( level );

		//the large pane has its own texts
		if (large) hpText.visible = headText.visible = expText.visible = level.visible = false;

		buffs = new BuffIndicator( Dungeon.hero, large );
		add( buffs );

		busy = new BusyIndicator();
		add( busy );

		//Extract Pixel Dungeon: what he carries
		load = new LoadGauge();
		add( load );

		counter = new CircleArc(18, 4.25f);
		counter.color( 0x808080, true );
		counter.show(this, busy.center(), 0f);
	}

	//the face, twice its size, without the legs
	private void showPortrait(){
		if (!large) return;
		com.watabou.utils.RectF f = avatar.frame();
		f.bottom = f.top + 11f / avatar.texture.height;
		avatar.frame( f );
		avatar.scale.set( 2 );
	}

	private void layoutLarge(){
		float top = y + BUFF_ROW;
		bg.x = x;
		bg.y = top;
		bg.size( 160, BOX_H );

		avatar.x = x + 3;
		avatar.y = top + 5;
		PixelScene.align( avatar );
		heroInfo.setRect( x, top, 30, BOX_H );
		heroInfoOnBar.setRect( x + 30, top, 130, BOX_H );
		compass.x = avatar.x + avatar.width() / 2f - compass.origin.x;
		compass.y = avatar.y + avatar.height() / 2f - compass.origin.y;
		PixelScene.align( compass );

		headHP.x = x + 32;
		hp.x = shieldHP.x = Dot.x = x + 73;
		headHP.y = hp.y = shieldHP.y = Dot.y = top + 13;
		exp.x = x + 48;
		exp.y = top + 23;
		troughs[0].x = headHP.x - 1;
		troughs[1].x = hp.x - 1;
		troughs[0].y = troughs[1].y = top + 12;
		troughs[2].x = exp.x;
		troughs[2].y = exp.y;

		headName.setPos( x + 32, top + 3 );
		bodyName.setPos( x + 73, top + 3 );
		levelText.setPos( x + 32, top + 24 - levelText.height() / 2f );
		PixelScene.align( headName );
		PixelScene.align( bodyName );
		PixelScene.align( levelText );
		placeNumber( headNum, x + 65 );
		placeNumber( bodyNum, x + 157 );

		buffs.setRect( x, y, 160, 16 );
		busy.x = x + 162;
		busy.y = top + BOX_H - 9;
		load.setPos( x + 163, top + 3 );
	}

	@Override
	protected void layout() {

		height = large ? LARGE_HEIGHT : 38;
		if (large){
			layoutLarge();
			counter.point( busy.center() );
			return;
		}

		float heroPaneWidth = 30 + heroPaneExtraWidth;

		bg.x = x + heroPaneExtraWidth;
		bg.y = y;
		if (large)  bg.size( 160, bg.height ); //HP bars must be 128px wide atm
		else        bg.size(hpBarMaxWidth+32, bg.height ); //default max right is 50px health bar + 32

		avatar.x = bg.x - avatar.width / 2f + 15;
		avatar.y = bg.y - avatar.height / 2f + 16;
		PixelScene.align(avatar);

		heroInfo.setRect( x, y, heroPaneWidth, large ? 40 : 36 );

		compass.x = avatar.x + avatar.width / 2f - compass.origin.x;
		compass.y = avatar.y + avatar.height / 2f - compass.origin.y;
		PixelScene.align(compass);

		if (large) {
			exp.x = x + 30;
			exp.y = y + 30;

			bodyW = 128 - HEAD_W_LARGE - HEAD_GAP;
			hp.frame( 128 - bodyW, 103, bodyW, 9 );
			Dot.frame( 128 - bodyW, 103, bodyW, 9 );
			shieldHP.frame( 128 - bodyW, 112, bodyW, 9 );
			headHP.x = x + 30;
			headHP.y = y + 19;
			hp.x = shieldHP.x = Dot.x = x + 30 + HEAD_W_LARGE + HEAD_GAP;
			hp.y = shieldHP.y = Dot.y = y + 19;

			headText.x = headHP.x + (HEAD_W_LARGE - headText.width())/2f;
			headText.y = headHP.y + 1;
			PixelScene.align(headText);

			hpText.x = hp.x + (bodyW - hpText.width())/2f;
			hpText.y = hp.y + 1;
			PixelScene.align(hpText);

			expText.x = exp.x + (128 - expText.width())/2f;
			expText.y = exp.y;
			PixelScene.align(expText);

			heroInfoOnBar.setRect(heroInfo.right(), y + 19, 130, 20);

			//little extra for 14th buff
			buffs.setRect(x + 31, y, 142, 16);

			busy.x = x + bg.width + 1;
			busy.y = y + bg.height - 9;
		} else {
			exp.x = x+2;
			exp.y = y+30;

			if (heroPaneExtraWidth > 0){
				heroPaneCutout.visible = true;
				heroPaneCutout.x = x;
				heroPaneCutout.y = y;
				heroPaneCutout.size(heroPaneExtraWidth+4, heroPaneCutout.height);
			}

			float hpleft = x + heroPaneWidth;
			if (hpBarMaxWidth < 82){
				//the class variable assumes the left of the bar can't move, but we can inset it 9px
				int hpWidth = (int)hpBarMaxWidth;
				if (hpWidth <= 41){
					hpleft -= 9;
					hpWidth += 9;
					hpCutout.visible = true;
					hpCutout.x = hpleft - 2;
					hpCutout.y = y;
				}
				hp.frame(50-hpWidth, 40, 50, 4);
				shieldHP.frame(50-hpWidth, 44, 50, 4);
			}

			//the head's bar first, the body's the rest
			int barW = 50;
			if (hpBarMaxWidth < 82) barW = Math.min( 50, hpBarMaxWidth <= 41 ? hpBarMaxWidth + 9 : hpBarMaxWidth );
			bodyW = barW - HEAD_W_SMALL - 1;
			hp.frame( 50 - bodyW, 40, bodyW, 4 );
			Dot.frame( 50 - bodyW, 40, bodyW, 4 );
			shieldHP.frame( 50 - bodyW, 44, bodyW, 4 );
			headHP.x = hpleft;
			headHP.y = y + 2;
			hp.x = shieldHP.x = Dot.x = hpleft + HEAD_W_SMALL + 1;
			hp.y = shieldHP.y = Dot.y = y + 2;

			headText.scale.set(PixelScene.align(0.5f));
			headText.x = headHP.x + 1;
			headText.y = headHP.y + (headHP.height - (headText.baseLine()+headText.scale.y))/2f;
			headText.y -= 0.001f;
			PixelScene.align(headText);

			hpText.scale.set(PixelScene.align(0.5f));
			hpText.x = hp.x + 1;
			hpText.y = hp.y + (hp.height - (hpText.baseLine()+hpText.scale.y))/2f;
			hpText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(hpText);

			expText.scale.set(PixelScene.align(0.5f));
			expText.x = exp.x + 1;
			expText.y = exp.y + (exp.height - (expText.baseLine()+expText.scale.y))/2f;
			expText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(expText);

			heroInfoOnBar.setRect(heroInfo.right(), y, 50, 9);

			if (buffBarRowMaxWidths != null){
				buffs.rowWidthLimits = buffBarRowMaxWidths;
			}
			if (buffBarRowAdjusts != null){
				buffs.rowHeightAdjusts = buffBarRowAdjusts;
			}
			buffs.setRect( x + heroPaneWidth + 1, y + 8, 55, 16 );

			busy.x = x + 1;
			busy.y = y + 37;
			load.setPos( x + 12, y + 38 );
		}

		counter.point(busy.center());
	}
	
	private static final int[] warningColors = new int[]{0x660000, 0xCC0000, 0x660000};

	private int oldHP = 0;
	private int oldShield = 0;
	private int oldMax = 0;

	@Override
	public void update() {
		super.update();
		
		int health = Dungeon.hero.HP;
		int shield = Dungeon.hero.shielding();
		int incomingDOT = Dungeon.hero.incomingDOT();
		int max = Dungeon.hero.HT;

		if (!Dungeon.hero.isAlive()) {
			avatar.tint(0x000000, 0.5f);
		} else if ((health/(float)max) < 0.334f) {
			warning += Game.elapsed * 5f *(0.4f - (health/(float)max));
			warning %= 1f;
			avatar.tint(ColorMath.interpolate(warning, warningColors), 0.5f );
		} else if (talentBlink > 0.33f){ //stops early so it doesn't end in the middle of a blink
			talentBlink -= Game.elapsed;
			avatar.tint(1, 1, 0, (float)Math.abs(Math.cos(talentBlink*FLASH_RATE))/2f);
		} else {
			avatar.resetColor();
		}

		float healthPercent = health/(float)max;
		float shieldPercent = shield/(float)max;
		float DOTPercent    = incomingDOT/(float)max;

		if (healthPercent + shieldPercent > 1f){
			float excess = healthPercent + shieldPercent;
			healthPercent /= excess;
			shieldPercent /= excess;
			DOTPercent    /= excess;
		}

		int head = HeadWound.left( Dungeon.hero );
		headHP.scale.x = Math.max( 0, head ) / (float)HeadWound.MAX;
		if (head != oldHead){
			headText.text( head + "/" + HeadWound.MAX );
			headText.measure();
			if (large){
				headNum.text( headText.text() );
				placeNumber( headNum, x + 65 );
			}
			oldHead = head;
		}

		hp.scale.x = healthPercent;
		shieldHP.scale.x = healthPercent + shieldPercent;
		Dot.scale.x = Math.min(DOTPercent, shieldHP.scale.x);
		Dot.x = shieldHP.x + shieldHP.width() - Dot.width();

		if (oldHP != health || oldShield != shield || oldMax != max){
			if (com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.down( Dungeon.hero )) {
				//Extract Pixel Dungeon: the body blacked out: it says so
				hpText.text( Messages.get( com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blackout.class, "bar", health, max ) );
			} else 			if (shield <= 0) {
				hpText.text(health + "/" + max);
			} else {
				hpText.text(health + "+" + shield + "/" + max);
			}
			oldHP = health;
			oldShield = shield;
			oldMax = max;
		}

		if (large) {
			exp.scale.x = Dungeon.hero.exp / (float)Dungeon.hero.maxExp();

			if (!hpText.text().equals( bodyNum.text() )){
				bodyNum.text( hpText.text() );
				placeNumber( bodyNum, x + 157 );
			}

			int shown = 0;
			for (Buff b : Dungeon.hero.buffs()) if (b.icon() != BuffIndicator.NONE) shown++;
			if ((shown == 0) != (buffsShown == 0)){
				buffsShown = shown;
				GameScene.layoutTags();
			}
			buffsShown = shown;

		} else {
			exp.scale.x = ((17 + heroPaneExtraWidth) / exp.width) * Dungeon.hero.exp / Dungeon.hero.maxExp();
			expText.text(Dungeon.hero.exp + "/" + Dungeon.hero.maxExp());
		}

		if (Dungeon.hero.lvl != lastLvl) {

			if (lastLvl != -1) {
				showStarParticles();
			}

			lastLvl = Dungeon.hero.lvl;

			if (large){
				levelText.text( "Lv." + lastLvl );
				levelText.setPos( x + 32, y + BUFF_ROW + 24 - levelText.height() / 2f );
				PixelScene.align( levelText );
			} else {
				level.text( Integer.toString( lastLvl ) );
				level.measure();
				level.x = x + heroPaneExtraWidth + 25.5f - level.width() / 2f;
				level.y = y + 31.0f - level.baseLine() / 2f;
			}
			PixelScene.align(level);
		}

		int tier = Dungeon.hero.tier();
		if (tier != lastTier) {
			lastTier = tier;
			avatar.copy( HeroSprite.avatar( Dungeon.hero ) );
			showPortrait();
		}

		counter.setSweep((1f - Actor.now()%1f)%1f);
	}

	public void updateAvatar(){
		avatar.copy( HeroSprite.avatar( Dungeon.hero ) );
		showPortrait();
	}

	public void alpha( float value ){
		value = GameMath.gate(0, value, 1f);
		bg.alpha(value);
		heroPaneCutout.alpha(value);
		hpCutout.alpha(value);
		avatar.alpha(value);
		shieldHP.alpha(value);
		hp.alpha(value);
		hpText.alpha(0.6f*value);
		headHP.alpha(value);
		headText.alpha(0.6f*value);
		exp.alpha(value);
		if (expText != null) expText.alpha(0.6f*value);
		if (large){
			for (ColorBlock t : troughs) t.alpha( value );
			for (RenderedTextBlock t : new RenderedTextBlock[]{ headName, bodyName, headNum, bodyNum, levelText }) t.alpha( value );
		}
		level.alpha(value);
		compass.alpha(value);
		busy.alpha(value);
		counter.alpha(value);
	}

	public void showStarParticles(){
		Emitter emitter = (Emitter)recycle( Emitter.class );
		emitter.revive();
		emitter.pos( avatar.center() );
		emitter.burst( Speck.factory( Speck.STAR ), 12 );
	}

}
