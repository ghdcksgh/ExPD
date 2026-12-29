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

package com.watabou.glwrap;

import com.badlogic.gdx.Gdx;

import java.nio.Buffer;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashSet;

public class Vertexbuffer {

	private int id;
	private FloatBuffer vertices;
	private int updateStart, updateEnd;

	//Extract Pixel Dungeon: what is dropped without being destroyed (Group.clear, killAndErase) left its buffer on the graphics card for good: 970 000 of
	// them after half an hour of play, and the game stood still for minutes giving them back one by one on the way to the menu. Now each is only held
	// weakly, and one nobody holds any more is given back by itself
	private static final HashSet<Held> buffers = new HashSet<>();
	private static final ReferenceQueue<Vertexbuffer> dropped = new ReferenceQueue<>();
	//given back by a thread that may not speak with the graphics card: done by the next one that may
	private static final ArrayList<Integer> later = new ArrayList<>();

	private static class Held extends WeakReference<Vertexbuffer> {
		private final int id;
		Held( Vertexbuffer b, int id ){
			super( b, dropped );
			this.id = id;
		}
	}

	private final Held held;
	private static Thread drawing;

	private static void tidy(){
		drawing = Thread.currentThread();
		for (Object h = dropped.poll(); h != null; h = dropped.poll()){
			if (buffers.remove( h )) Gdx.gl.glDeleteBuffer( ((Held) h).id );
		}
		for (int i = 0; i < later.size(); i++) Gdx.gl.glDeleteBuffer( later.get( i ) );
		later.clear();
	}

	//how many there are now (HeldShot)
	public static int count(){
		synchronized (buffers) {
			return buffers.size();
		}
	}

	public Vertexbuffer( FloatBuffer vertices ) {
		synchronized (buffers) {
			tidy();
			id = Gdx.gl.glGenBuffer();

			this.vertices = vertices;
			buffers.add( held = new Held( this, id ) );

			updateStart = 0;
			updateEnd = vertices.limit();
		}
	}

	//For flagging the buffer for a full update without changing anything
	public void updateVertices(){
		updateVertices(vertices);
	}

	//For flagging an update with a full set of new data
	public void updateVertices( FloatBuffer vertices ){
		updateVertices(vertices, 0, vertices.limit());
	}

	//For flagging an update with a subset of data changed
	public void updateVertices( FloatBuffer vertices, int start, int end){
		this.vertices = vertices;

		if (updateStart == -1)
			updateStart = start;
		else
			updateStart = Math.min(start, updateStart);

		if (updateEnd == -1)
			updateEnd = end;
		else
			updateEnd = Math.max(end, updateEnd);
	}

	public void updateGLData(){
		if (updateStart == -1) return;

		((Buffer)vertices).position(updateStart);
		bind();

		if (updateStart == 0 && updateEnd == vertices.limit()){
			Gdx.gl.glBufferData(Gdx.gl.GL_ARRAY_BUFFER, vertices.limit()*4, vertices, Gdx.gl.GL_DYNAMIC_DRAW);
		} else {
			Gdx.gl.glBufferSubData(Gdx.gl.GL_ARRAY_BUFFER, updateStart*4, (updateEnd - updateStart)*4, vertices);
		}

		release();
		updateStart = updateEnd = -1;
	}

	public void bind(){
		Gdx.gl.glBindBuffer(Gdx.gl.GL_ARRAY_BUFFER, id);
	}

	public void release(){
		Gdx.gl.glBindBuffer(Gdx.gl.GL_ARRAY_BUFFER, 0);
	}

	public void delete(){
		synchronized (buffers) {
			//(not twice: its number may belong to another by then)
			if (!buffers.remove( held )) return;
			if (Thread.currentThread() == drawing) Gdx.gl.glDeleteBuffer( id );
			else later.add( id );
		}
	}

	public static void clear(){
		synchronized (buffers) {
			tidy();
			for (Held h : buffers) Gdx.gl.glDeleteBuffer( h.id );
			buffers.clear();
		}
	}

	public static void reload(){
		synchronized (buffers) {
			for (Held h : buffers) {
				Vertexbuffer buf = h.get();
				if (buf == null) continue;
				buf.updateVertices();
				buf.updateGLData();
			}
		}
	}

}
