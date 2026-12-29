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
package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;

public class EchoArt {

	public static final int W = 30, H = 22, FRAMES = 38;

	private static final int HX = 9, HY = 6, FW = 12, FH = 15;
	private static final int[] T = { 0xF4FBF8, 0xC9F1EA, 0x8ED3D3, 0x5AA9B4, 0x38788A }, B = { 0xEEF7FA, 0xC6E0EC, 0x93BCD6, 0x6390B6, 0x3F6688 },
			L = { 0xF4EFFA, 0xD8CCEC, 0xB3A3D8, 0x8676B6, 0x5F5590 };
	private static final int LINE = 0x2F3765, WHITE = 0xFFFFFF;
	private static final double[] MORPH = { .2, .42, .6, .78, .92, 1 };
	private static final double[] FOOT = { 1, .95, .8, .6, .4 };

	public static SmartTexture sheet( String hero, int row ){
		String key = "echo:" + hero + ":" + row;
		if (TextureCache.contains( key )) return TextureCache.get( key );
		Pixmap from = TextureCache.get( hero ).bitmap;

		float[][] f = new float[FRAMES][];
		int n = 0;
		for (int i = 0; i < 4; i++) f[n++] = echo( from, 0, row, 0, i*1.57, 0, 0 );
		for (int i = 0; i < MORPH.length; i++) f[n++] = echo( from, 0, row, MORPH[i], i*.8, 0, MORPH[i] < 1 ? 7 : 0 );
		for (int hold = 0; hold <= 2; hold += 2){
			for (int i : new int[]{ 0, 1, 2, 3, 4, 5, 6, 7, 13, 14, 15 }) f[n++] = echo( from, i, row, 1, 0, hold, 0 );
		}
		for (int k = 1; k <= 3; k++) f[n++] = scatter( f[0], k );
		for (int k = 1; k <= 3; k++) f[n++] = scatter( f[10], k );

		SmartTexture tx = TextureCache.create( key, W*FRAMES, H );
		tx.filter( Texture.NEAREST, Texture.NEAREST );
		Pixmap pm = tx.bitmap;
		pm.setBlending( Pixmap.Blending.None );
		for (int i = 0; i < FRAMES; i++) for (int p = 0; p < W*H; p++){
			int c = 0;
			for (int k = 0; k < 3; k++) c = c << 8 | Math.max( 0, Math.min( 255, Math.round( f[i][p*4 + k] ) ) );
			pm.drawPixel( i*W + p%W, p/W, c << 8 | Math.round( f[i][p*4 + 3]*255 ) );
		}
		return tx;
	}

	//--- painting: r, g, b from 0 to 255 and alpha from 0 to 1

	private static void dot( float[] g, int x, int y, int color, double alpha ){
		if (x < 0 || y < 0 || x >= W || y >= H) return;
		int p = (y*W + x)*4;
		float a = (float) Math.max( 0, Math.min( 1, alpha ) ), under = g[p+3]*(1-a), all = a + under;
		if (all <= 0) return;
		for (int k = 0; k < 3; k++) g[p+k] = ((color >> 16 - 8*k & 255)*a + g[p+k]*under)/all;
		g[p+3] = all;
	}

	private static void mote( float[] g, int x, int y, int color, double alpha ){
		for (int j = 0; j < 2; j++) for (int i = 0; i < 2; i++) dot( g, x+i, y+j, color, alpha );
		dot( g, x, y, WHITE, alpha );
	}

	private static double hash( int a, int b ){
		int n = (int)(a*374761393L + b*668265263L);
		n = (n ^ n >>> 13)*1274126177;
		return ((n ^ n >>> 16) & 0xFFFFFFFFL)/4294967296.0;
	}

	//--- the two shapes: below 0 inside, above 0 outside

	private static double[] distances( boolean[] in ){
		double[] d = new double[W*H];
		for (int p = 0; p < d.length; p++){
			int best = 99*99;
			for (int q = 0; q < d.length; q++) if (in[q] != in[p]){
				int dx = q%W - p%W, dy = q/W - p/W;
				best = Math.min( best, dx*dx + dy*dy );
			}
			d[p] = in[p] ? .5 - Math.sqrt( best ) : Math.sqrt( best ) - .5;
		}
		return d;
	}

	//a head and shoulders, narrowing towards the ground and coming apart there
	private static double haze( int x, int y, double w ){
		double Y = y+.5, low = Math.max( 0, Y-13 ), X = x+.5 - 15 - Math.sin( w + Y*.38 )*(.25 + low*.1);
		double head = Math.hypot( X*.98, (Y-9)*.95 ) - 3.75;
		double half = Y < 14.5 ? 4.8 - Math.pow( (14.5-Y)*.62, 2 )*.9 : 4.8 - (Y-14.5)*.22;
		double hem = 19.4 + 1.5*Math.cos( X*1.5 + w*.5 ) - Math.abs( X )*.28;
		double body = Math.max( Math.max( Math.abs( X ) - half, 12.3 - Y ), Y - hem );
		double h = Math.max( 1.6 - Math.abs( head-body ), 0 )/1.6;
		return Math.min( head, body ) - h*h*1.6*.25;
	}

	private static boolean in( double[] d, int x, int y ){
		return at( d, x, y ) < 0;
	}

	private static double at( double[] d, int x, int y ){
		return x < 0 || y < 0 || x >= W || y >= H ? 5 : d[y*W + x];
	}

	private static double foot( int y ){
		return FOOT[Math.max( 0, Math.min( 4, y-16 ) )];
	}

	//t: 0 hazy, 1 the hero. w: how it wavers. hold: 2 with damage in its chest
	private static float[] echo( Pixmap from, int frame, int row, double t, double w, int hold, int motes ){
		float[] g = new float[W*H*4];
		double[] lum = new double[W*H], D = new double[W*H];
		double[] hero = null;
		if (t > 0){
			boolean[] m = new boolean[W*H];
			for (int y = 0; y < FH; y++) for (int x = 0; x < FW; x++){
				int c = from.getPixel( frame*FW + x, row*FH + y );
				if ((c & 255) <= 127) continue;
				int p = (y+HY)*W + x+HX;
				m[p] = true;
				lum[p] = ((c >>> 24)*.35 + (c >>> 16 & 255)*.5 + (c >>> 8 & 255)*.15)/255;
			}
			hero = distances( m );
		}
		boolean between = t > 0 && t < 1;
		for (int p = 0; p < D.length; p++){
			int x = p%W, y = p/W;
			D[p] = (t < 1 ? haze( x, y, w )*(1-t) : 0) + (hero != null ? hero[p]*t : 0);
			if (between) D[p] += Math.sin( x*.9 + w*2 )*Math.sin( y*.7 + w )*(1-t)*.6 - .45*Math.sin( t*Math.PI );
		}

		//its outline, twice over on both sides
		double out = 1-t;
		if (out > .03) for (int n = 2; n > 0; n--) for (int side = -1; side <= 1; side += 2){
			int dx = (int) Math.floor( side*n*(2.3 + .5*Math.sin( w+side ))*out + .5 );
			if (dx == 0) continue;
			for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) if (in( D, x-dx, y )){
				boolean edge = !in( D, x-dx-1, y ) || !in( D, x-dx+1, y ) || !in( D, x-dx, y-1 );
				dot( g, x, y, side < 0 ? T[1] : L[1], (n > 1 ? .17 : .36)*foot( y )*(edge ? 1.35 : .85) );
			}
		}

		int cx = (int) Math.floor( 15.5*(1-t) + (HX+6.5)*t + .5 ) - 1, cy = (int) Math.floor( 14.5*(1-t) + (HY+10)*t + .5 );
		int q = hold > 1 ? 3 : hold > 0 || (t > .1 && t < .7) ? 2 : 1;
		double core = new double[]{ 0, 1.2, 1.95, 2.4 }[q], glow = new double[]{ 0, 1.95, 2.6, 3.3 }[q];
		for (int y = 0; y < H; y++) for (int x = 0; x < W; x++){
			if (in( D, x, y )){
				double d = at( D, x, y ), gx = at( D, x+1, y ) - at( D, x-1, y ), gy = at( D, x, y+1 ) - at( D, x, y-1 ), len = Math.hypot( gx, gy );
				double lit = -(gx*.55 + gy*.83)/(len == 0 ? 1 : len), s = (x-HX+4)*.75 + y*.6;
				int[] R = s < 11.5 ? T : s > 18.5 ? L : B;
				int i = d > -1.05 ? (lit > .35 ? 0 : lit > -.25 ? 1 : lit > -.7 ? 2 : 3) : d > -2.1 ? (lit > .2 ? 1 : 2) : t > .8 ? 1 : t < .5 && y < 13 ? 1 : 2;
				if (t > .8){
					//of the hero only the edges of head, face and body are left
					int X = x-HX, Y = y-HY;
					if (Y >= 3 && Y <= 7 && X >= 4 && X <= 9) i = Y == 3 || X == 4 || Y == 7 ? 1 : 0;
					else {
						int j = lum[y*W + x] > .62 ? 1 : lum[y*W + x] > .4 ? 2 : 3;
						i = d > -1.05 && lit > .35 ? Math.max( 0, j-1 ) : d > -1.05 && lit < -.25 ? Math.min( 4, j+1 ) : j;
					}
				}
				if (t < .5){
					//no face yet
					double fx = (x+.5 - 15.9 - Math.sin( w + y*.38 )*.25)/2.5, fy = (y+.5 - 9.3)/2.1;
					if (fx*fx + fy*fy < 1) i = fy < -.35 ? 3 : 2;
				}
				int v = R[i];
				double r = Math.hypot( x+.5 - cx - 1, y+.5 - cy );
				if (r < core) v = WHITE;
				else if (r < glow) v = T[0];
				else if (hold > 1 && r < 4) v = T[1];
				dot( g, x, y, v, foot( y )*(t < .5 && y > 15 ? 1 - (y-15)*.11*(1 - t*2) : 1) );
			} else if (in( D, x-1, y ) || in( D, x+1, y ) || in( D, x, y-1 ) || in( D, x, y+1 )){
				dot( g, x, y, t >= 1 ? LINE : B[4], foot( y )*(.3 + .7*Math.min( 1, t*1.3 )) );
			}
		}

		//light that gathers into the body while it changes
		for (int i = 0; i < motes; i++){
			double a = hash( i, 7 )*6.28 + w*.3, r = 8.2 - t*2.5;
			int x = (int) Math.floor( 15 + Math.cos( a )*r + .5 ), y = (int) Math.floor( 12 + Math.sin( a )*r + .5 );
			if (x < 0 || y < 0 || x > W-2 || y > H-2 || in( D, x, y )) continue;
			mote( g, x, y, new int[]{ T[1], L[1], B[1] }[i%3], 1 );
		}
		return g;
	}

	//no body stays: it turns white, pales and rises in motes. k: 1 to 3
	private static float[] scatter( float[] s, int k ){
		float[] g = new float[s.length];
		double white = new double[]{ .45, .8, 1 }[k-1], alpha = new double[]{ .85, .45, 0 }[k-1];
		int[] to = { 214, 242, 240 };
		for (int p = 0; p < W*H; p++){
			float a = s[p*4 + 3];
			if (a == 0 || (k > 1 && s[p*4] + s[p*4+1] + s[p*4+2] < 230)) continue;
			int c = 0;
			for (int i = 0; i < 3; i++) c = c << 8 | (int) Math.round( s[p*4+i] + (to[i] - s[p*4+i])*white );
			dot( g, p%W, p/W, c, a*alpha );
		}
		int n = 0;
		for (int i = 0; i < 200 && n < new int[]{ 3, 6, 7 }[k-1]; i++){
			int x = 1 + (int) Math.floor( hash( i, 9 )*(W-3) ), y = (int) Math.floor( hash( i, 10 )*(H-3) );
			if (s[(y*W + x)*4 + 3] == 0) continue;
			n++;
			mote( g, x, Math.max( 0, y - new int[]{ 1, 3, 5 }[k-1] ), new int[]{ T[1], L[1], B[1], T[2] }[n%4], k == 3 ? .8 : 1 );
		}
		return g;
	}
}
