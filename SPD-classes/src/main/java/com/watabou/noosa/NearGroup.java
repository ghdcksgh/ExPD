package com.watabou.noosa;

import java.util.ArrayList;

public class NearGroup extends Group {

	private static final float PAD = 64; //how far past the edge they are kept going, and how far the camera goes before they are picked anew

	private final ArrayList<Visual> near = new ArrayList<>();
	private float left, top, right, bottom;
	private int picked = -1; //how many there were in all when they were picked

	private boolean pick(){
		Camera c = camera();
		if (c == null) return false;
		float l = c.scroll.x, t = c.scroll.y, r = l + c.width, b = t + c.height;
		if (picked == length && l >= left && t >= top && r <= right && b <= bottom
				&& right - left <= c.width + 4 * PAD && bottom - top <= c.height + 4 * PAD) return false;
		left = l - PAD;
		top = t - PAD;
		right = r + PAD;
		bottom = b + PAD;
		picked = length;
		near.clear();
		for (int i = 0; i < length; i++){
			Gizmo g = members.get( i );
			if (!(g instanceof Visual)) continue;
			Visual v = (Visual) g;
			if (v.x <= right && v.y <= bottom && v.x + v.width() >= left && v.y + v.height() >= top) near.add( v );
		}
		return true;
	}

	@Override
	public synchronized void update() {
		pick();
		for (int i = 0; i < near.size(); i++){
			Visual v = near.get( i );
			if (v.exists && v.active) v.update();
		}
	}

	@Override
	public synchronized void draw() {
		//the camera has jumped: those now near have not looked round yet
		if (pick()) update();
		for (int i = 0; i < near.size(); i++){
			Visual v = near.get( i );
			if (v.exists && v.isVisible()) v.draw();
		}
	}

	@Override
	public synchronized void clear() {
		super.clear();
		near.clear();
		picked = -1;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		near.clear();
	}
}
