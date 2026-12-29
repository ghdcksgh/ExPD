/*
 * Extract Pixel Dungeon, a fork of Shattered Pixel Dungeon. GPL 3 or later, as the rest of the game.
 */
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;

class HeldAim {

	//how quickly it closes in on where it is to point; how far out his shoulder is (farther pointing up: a short gun would be lost behind his head); the round is flattened a little, as he is seen from above
	private static final float QUICK = 13f, SHOULDER = 4f, UP = 6f, FLAT = 0.55f;

	//where it points now, degrees clockwise from the right
	private float way = 0;
	private boolean wasFlipped = false;
	//which shoulder: -1 left, 1 right
	private float shoulder = 1;

	//toward the way (x, y); (0, 0): held level, the way he faces
	void toward( CharSprite of, float x, float y ){
		boolean out = x != 0 || y != 0;
		//(level, it goes over with him)
		if (of.flipHorizontal != wasFlipped && !out) way = 180 - way;
		float to = out ? (float)Math.toDegrees( Math.atan2( y, x ) ) : of.flipHorizontal ? 180 : 0;
		float left = turn( to - way );
		way = Math.abs( left ) < 0.7f ? to : way + left * (1 - (float)Math.exp( -QUICK * Game.elapsed ));
		way = turn( way );
		//past straight up or down he turns too (a little past: not back and forth there)
		float side = (float)Math.cos( Math.toRadians( way ) );
		if (out && Math.abs( side ) > 0.05f && of.flipHorizontal != side < 0){
			of.flipHorizontal = side < 0;
			of.frame( of.frame() );
		}
		wasFlipped = of.flipHorizontal;
		float on = wasFlipped ? -1 : 1;
		shoulder = out ? shoulder + (on - shoulder) * (1 - (float)Math.exp( -QUICK * Game.elapsed )) : on;
	}

	//-180 to 180
	private static float turn( float a ){
		a = (a % 360 + 540) % 360 - 180;
		return a;
	}

	//pointing up the screen: his body is before it
	boolean behind(){
		return Math.sin( Math.toRadians( way ) ) < -0.8f;
	}

	//where the hand holding it is, in the world. hand: where it is in his picture, level and facing right
	private PointF grip( CharSprite of, PointF hand ){
		double a = Math.toRadians( way );
		float reach = hand.x + 0.5f - of.width / 2;
		return new PointF( of.x + of.width / 2 + (float)(reach * Math.cos( a ) + (Math.sin( a ) < 0 ? -UP * Math.sin( a ) : SHOULDER) * shoulder * (1 - Math.abs( Math.cos( a ) ))), of.y + hand.y + 0.5f + (float)(reach * FLAT * Math.sin( a )) );
	}

	private boolean over(){
		return Math.abs( way ) > 90;
	}

	//(px, py): its upper left corner in his picture when level and facing right
	void place( Image what, CharSprite of, int px, int py, PointF hand ){
		boolean f = over();
		what.flipHorizontal = f;
		what.frame( what.frame() );
		float ox = hand.x + 0.5f - px, oy = hand.y + 0.5f - py;
		what.origin.set( f ? what.width - ox : ox, oy );
		what.angle = f ? way - 180 : way;
		PointF at = grip( of, hand );
		what.x = at.x - what.origin.x;
		what.y = at.y - what.origin.y;
	}

	//where (px, py) of his picture, level and facing right, comes to be in the world
	PointF at( CharSprite of, float px, float py, PointF hand ){
		boolean f = over();
		double a = Math.toRadians( f ? way - 180 : way );
		float dx = (px - hand.x - 0.5f) * (f ? -1 : 1), dy = py - hand.y - 0.5f;
		PointF at = grip( of, hand );
		return new PointF( at.x + (float)(dx * Math.cos( a ) - dy * Math.sin( a )), at.y + (float)(dx * Math.sin( a ) + dy * Math.cos( a )) );
	}
}
