package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.actors.Tactics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.Vest;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Image;

public class GuardMarks {

	private static final int W = 21, H = 13;
	private static final int[] COLOR = { 0, 0xD05A48, 0xE0B458, 0xE4E8E4 };

	//eight pictures side by side, the first to the right (east), then clockwise on the screen
	private static SmartTexture arcs(){
		String key = "guard_marks";
		if (TextureCache.contains( key )) return TextureCache.get( key );
		SmartTexture tx = TextureCache.create( key, W * 8, H );
		Pixmap p = tx.bitmap;
		p.setBlending( Pixmap.Blending.None );
		p.setColor( 0 );
		p.fill();
		for (int k = 0; k < 8; k++){
			double mid = k * Math.PI / 4;
			for (double a = -0.95; a <= 0.95; a += 0.01){
				int x = (int) Math.round( 10 + 9.3 * Math.cos( mid + a ) ), y = (int) Math.round( 6 + 5.3 * Math.sin( mid + a ) );
				//thinner towards its ends
				p.drawPixel( k * W + x, y, Math.abs( a ) > 0.72 ? 0xFFFFFF66 : 0xFFFFFFC8 );
			}
		}
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		tx.reload();
		return tx;
	}

	private final Image mark = new Image( arcs() );

	void draw( HeroSprite of, Hero hero ){
		Vest vest = hero.belongings.vest;
		if (vest == null || !hero.isAlive() || hero.visibleEnemies() == 0) return;
		int fx = Tactics.facingX(), fy = Tactics.facingY();
		if (fx == 0 && fy == 0) return;
		int way = (int) Math.round( Math.atan2( fy, fx ) / (Math.PI / 4) ) & 7;
		for (int side = 0; side < 2; side++){
			boolean behind = side == 1;
			if (vest.level( behind ) == 0) continue;
			float left = vest.kind().carrier() ? vest.plate( behind ).left() / vest.plate( behind ).kind().most : vest.left( behind ) / vest.most( behind );
			mark.frame( ((way + side * 4) & 7) * W, 0, W, H );
			mark.hardlight( COLOR[left < 0.34f ? 1 : left < 0.67f ? 2 : 3] );
			mark.am = of.am;
			mark.x = of.x + of.width / 2 - W / 2f;
			mark.y = of.y + of.height - 1 - H / 2f;
			mark.camera = of.camera();
			mark.draw();
		}
	}

	void destroy(){
		mark.destroy();
	}
}
