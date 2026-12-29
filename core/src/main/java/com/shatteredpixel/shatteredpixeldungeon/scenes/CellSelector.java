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
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.MagGun;
import com.shatteredpixel.shatteredpixeldungeon.items.guns.TestGun;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.input.PointerEvent;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.ScrollArea;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Signal;

public class CellSelector extends ScrollArea {

	public Listener listener = null;
	
	public boolean enabled;
	
	private float dragThreshold;
	
	public CellSelector( DungeonTilemap map ) {
		super( map );
		camera = map.camera();
		
		dragThreshold = PixelScene.defaultZoom * DungeonTilemap.SIZE / 2;
		
		mouseZoom = camera.zoom;
		KeyEvent.addKeyListener( keyListener );
	}
	
	private float mouseZoom;
	
	@Override
	protected void onScroll( ScrollEvent event ) {
		float diff = event.amount/10f;
		
		//scale zoom difference so zooming is consistent
		diff /= ((camera.zoom+1)/camera.zoom)-1;
		diff = Math.min(1, diff);
		mouseZoom = GameMath.gate( PixelScene.minZoom, mouseZoom - diff, PixelScene.maxZoom );
		
		zoom( Math.round(mouseZoom) );
	}
	
	//Extract Pixel Dungeon: TEMPORARY while a gun is aimed or a grenade thrown (PointerAim), the press, the drag and the
	// letting go belong to it; the click that follows is swallowed
	private boolean aimTook = false;

	private PointerAim aim(){
		return listener instanceof PointerAim ? (PointerAim)listener : null;
	}

	private static PointerEvent rightHeld = null;
	//where the held right button was last seen (screen pixels)
	private static float rightX, rightY;
	private final AimView view = new AimView();
	//a left click made while he could not shoot yet, how long it has waited, and how long it may (seconds)
	private PointerEvent queuedShot = null;
	private float queuedFor = 0;
	private static final float QUEUE_TIME = 3f, QUEUE_UP = 3f;

	public static boolean rightHeld(){
		return rightHeld != null;
	}

	public static PointF rightAt(){
		return rightHeld == null ? null : new PointF( rightHeld.current.x, rightHeld.current.y );
	}

	@Override
	public boolean onSignal( PointerEvent event ) {
		if (event != null && event.button == PointerEvent.RIGHT && event.type != PointerEvent.Type.HOVER){
			if (event.type == PointerEvent.Type.DOWN){
				if (!isActive() || !target.overlapsScreenPoint( (int)event.current.x, (int)event.current.y )) return false;
				rightHeld = event;
				rightX = event.current.x;
				rightY = event.current.y;
				//a fresh press: the sight starts under the cursor, not where an earlier shot left it
				RecoilAim.letGo();
				if (listener instanceof RecoilAim) ((RecoilAim) listener).sight( rightX, rightY, false );
				//(a grenade in his hand follows the cursor already; letting go of the button puts it away)
				else if (!(listener instanceof GrenadeAim)) RecoilAim.rightAim( rightX, rightY, false );
				view.again();
				return true;
			} else if (event == rightHeld){
				rightHeld = null;
				queuedShot = null;
				RecoilAim.letGo();
				//a burst still going finishes; otherwise the gun comes down at once
				if (listener instanceof RecoilAim && !((RecoilAim) listener).busy() || listener instanceof GrenadeAim && !((GrenadeAim) listener).busy()) GameScene.ready();
				if (Dungeon.hero != null && Dungeon.hero.sprite != null) view.back( camera );
				return true;
			}
			return false;
		}
		return super.onSignal( event );
	}

	//while the right button is held: the sight stays under the cursor, every frame (the view may be moving)
	private void nudgeSight(){
		if (com.shatteredpixel.shatteredpixeldungeon.windows.WndBag.openChest != null){
			boolean up = listener instanceof RecoilAim && !((RecoilAim) listener).busy() || listener instanceof GrenadeAim && !((GrenadeAim) listener).busy();
			if (rightHeld != null || up){
				rightHeld = null;
				queuedShot = null;
				RecoilAim.letGo();
				if (up) GameScene.ready();
				if (Dungeon.hero != null && Dungeon.hero.sprite != null) view.back( camera );
			}
		}
		if (rightHeld == null){
			//the gun raised by its button (a phone): no finger is on the map yet, so whoever he sees is brought into view first
			view.button( camera, listener );
			return;
		}
		//after a shot, or a press made while he was busy: the gun comes up once he is ready (asked for from the
		// actor thread, done here)
		RecoilAim.raiseIfAsked();
		if (queuedShot != null){
			queuedFor += Game.elapsed;
			boolean held = queuedShot.type == PointerEvent.Type.DOWN;
			if (queuedFor > (held ? QUEUE_TIME : QUEUE_UP)) queuedShot = null;
		}
		if (!(listener instanceof RecoilAim)) return;
		//the gun is up: the view leans that far from him, wherever he is (his steps would pull it back onto him)
		RecoilAim r = (RecoilAim) listener;
		if (Dungeon.hero != null && Dungeon.hero.sprite != null) view.update( camera, r, rightHeld );
		r.follow( rightHeld.current.x, rightHeld.current.y );
		//a left click kept from while he could not shoot: fired now that he can (a still-held one goes on as a burst)
		if (queuedShot != null){
			if (r.sightingUp() && Dungeon.hero.ready){
				PointerEvent q = queuedShot;
				queuedShot = null;
				if (r.press( -1, q ) && q.type != PointerEvent.Type.DOWN) r.release( q );
			}
		}
	}

	@Override
	protected void onClick( PointerEvent event ) {
		if (aimTook) {
			aimTook = false;
			dragging = false;
			return;
		}
		if (dragging) {
			
			dragging = false;
			
		} else {
			
			PointF p = Camera.main.screenToCamera( (int) event.current.x, (int) event.current.y );

			//Prioritizes a sprite if it and a tile overlap, so long as that sprite isn't more than 4 pixels into another tile.
			//The extra check prevents large sprites from blocking the player from clicking adjacent tiles

			//hero first
			if (Dungeon.hero.sprite != null && Dungeon.hero.sprite.overlapsPoint( p.x, p.y )){
				PointF c = DungeonTilemap.tileCenterToWorld(Dungeon.hero.pos);
				if (Math.abs(p.x - c.x) <= 12 && Math.abs(p.y - c.y) <= 12) {
					select(Dungeon.hero.pos, event.button);
					return;
				}
			}

			//then mobs
			for (Char mob : Dungeon.level.mobs.toArray(new Mob[0])){
				if (mob.sprite != null && mob.sprite.overlapsPoint( p.x, p.y )){
					PointF c = DungeonTilemap.tileCenterToWorld(mob.pos);
					if (Math.abs(p.x - c.x) <= 12 && Math.abs(p.y - c.y) <= 12) {
						select(mob.pos, event.button);
						return;
					}
				}
			}

			//then heaps
			for (Heap heap : Dungeon.level.heaps.valueList()){
				if (heap.sprite != null && heap.sprite.overlapsPoint( p.x, p.y)){
					PointF c = DungeonTilemap.tileCenterToWorld(heap.pos);
					if (Math.abs(p.x - c.x) <= 12 && Math.abs(p.y - c.y) <= 12) {
						select(heap.pos, event.button);
						return;
					}
				}
			}
			
			select( ((DungeonTilemap)target).screenToTile(
				(int) event.current.x,
				(int) event.current.y,
					true ), event.button );
		}
	}

	private float zoom( float value ) {

		value = GameMath.gate( PixelScene.minZoom, value, PixelScene.maxZoom );
		SPDSettings.zoom((int) (value - PixelScene.defaultZoom));
		camera.zoom( value );

		//Resets char and item sprite positions with the new camera zoom
		//This is important as sprites are centered on a 16x16 tile, but may have any sprite size
		//This can lead to none-whole coordinate, which need to be aligned with the zoom
		for (Char c : Actor.chars()){
			if (c.sprite != null && !c.sprite.isMoving){
				c.sprite.point(c.sprite.worldToCamera(c.pos));
			}
		}
		for (Heap heap : Dungeon.level.heaps.valueList()){
			if (heap.sprite != null){
				heap.sprite.point(heap.sprite.worldToCamera(heap.pos));
			}
		}

		return value;
	}
	
	public void select( int cell, int button ) {
		if (enabled && Dungeon.hero.ready && !GameScene.interfaceBlockingHero()
				&& listener != null && cell != -1) {

			switch (button){
				default:
					listener.onSelect( cell );
					break;
				case PointerEvent.RIGHT:
					listener.onRightClick( cell );
					break;
			}
			GameScene.ready();
			
		} else {
			
			GameScene.cancel();
			
		}
	}
	
	private boolean pinching = false;
	private PointerEvent another;
	private float startZoom;
	private float startSpan;
	
	@Override
	protected void onPointerDown( PointerEvent event ) {
		if (rightHeld != null && event.button != PointerEvent.RIGHT && event == curEvent && another == null){
			PointerAim held = aim();
			int cell = ((DungeonTilemap)target).screenToTile( (int)event.current.x, (int)event.current.y, true );
			//a click while his own shots are still going off is not kept: that burst is the shot it was for
			boolean firing = listener instanceof RecoilAim && ((RecoilAim) listener).busy();
			if ((held == null || !enabled || !held.press( cell, event )) && !firing){
				queuedShot = event;
				queuedFor = 0;
			}
			aimTook = true;
			return;
		}
		PointerAim aim = aim();
		//(a right press never aims or fires: it only moves the view)
		if (aim != null && enabled && event == curEvent && another == null && event.button != PointerEvent.RIGHT){
			int cell = ((DungeonTilemap)target).screenToTile( (int)event.current.x, (int)event.current.y, true );
			if (aim.press( cell, event )){
				//fired on the press itself (RecoilAim, a gun of one round a turn): this finger has done its work. Moving it or
				// taking it off is neither a drag of the view nor a click on the cell under it
				if (!aim.holding()) spent = event;
				return;
			}
		}
		camera.edgeScroll.set(-1);
		if (event != curEvent && another == null) {
					
			if (curEvent.type == PointerEvent.Type.UP) {
				curEvent = event;
				onPointerDown( event );
				return;
			}
			
			pinching = true;
			
			another = event;
			startSpan = PointF.distance( curEvent.current, another.current );
			startZoom = camera.zoom;

			dragging = false;
		} else if (event != curEvent) {
			reset();
		}
	}
	
	//the press that already fired, until it is let go
	private PointerEvent spent = null;

	@Override
	protected void onPointerUp( PointerEvent event ) {
		if (spent != null){
			boolean its = spent == event;
			spent = null;
			if (its){
				aimTook = true;
				return;
			}
		}
		PointerAim aim = aim();
		if (aim != null && aim.holding() && event.button != PointerEvent.RIGHT){
			aim.release( event );
			aimTook = true;
			return;
		}
		camera.edgeScroll.set(1);
		if (pinching && (event == curEvent || event == another)) {
			
			pinching = false;
			
			zoom(Math.round( camera.zoom ));
			
			dragging = true;
			if (event == curEvent) {
				curEvent = another;
			}
			another = null;
			lastPos.set( curEvent.current );
		}
	}
	
	private boolean dragging = false;
	private PointF lastPos = new PointF();
	
	@Override
	protected void onDrag( PointerEvent event ) {

		if (spent != null && spent == event) return;
		PointerAim aim = aim();
		if (aim != null && aim.holding()){
			aim.drag( event );
			return;
		}
		//Extract Pixel Dungeon: while the right button holds a gun up, the view is never dragged (a left press that did not
		// fire, say during a step, used to drag the map)
		if (rightHeld != null){
			dragging = false;
			return;
		}

		if (pinching) {

			float curSpan = PointF.distance( curEvent.current, another.current );
			float zoom = (startZoom * curSpan / startSpan);
			camera.zoom( GameMath.gate(
				PixelScene.minZoom,
					zoom - (zoom % 0.1f),
				PixelScene.maxZoom ) );

		} else {
		
			if (!dragging && PointF.distance( event.current, event.start ) > dragThreshold) {
				
				dragging = true;
				lastPos.set( event.current );
				
			} else if (dragging) {
				view.leave();
				camera.shift( PointF.diff( lastPos, event.current ).invScale( camera.zoom ) );
				lastPos.set( event.current );
			}
		}
		
	}

	//used for movement
	private GameAction heldAction1 = SPDAction.NONE;
	private GameAction heldAction2 = SPDAction.NONE;
	//not used for movement, but helpful if the player holds 3 keys briefly
	private GameAction heldAction3 = SPDAction.NONE;

	private float heldDelay = 0f;
	private boolean delayingForRelease = false;

	private static float initialDelay(){
		switch (SPDSettings.movementHoldSensitivity()){
			case 0:
				return Float.POSITIVE_INFINITY;
			case 1:
				return 0.13f;
			case 2:
				return 0.09f;
			//note that delay starts ticking down on the frame it is processed
			// so in most cases the actual default wait is 50-58ms
			case 3: default:
				return 0.06f;
			case 4:
				return 0.03f;
		}
	}
	
	private Signal.Listener<KeyEvent> keyListener = new Signal.Listener<KeyEvent>() {
		@Override
		public boolean onSignal(KeyEvent event) {
			GameAction action = KeyBindings.getActionForKey( event );
			if (!event.pressed){

				if (action == SPDAction.ZOOM_IN){
					zoom( camera.zoom+1 );
					mouseZoom = camera.zoom;
					return true;

				} else if (action == SPDAction.ZOOM_OUT){
					zoom( camera.zoom-1 );
					mouseZoom = camera.zoom;
					return true;
				}
				
				if (heldAction1 != SPDAction.NONE && heldAction1 == action) {
					heldAction1 = SPDAction.NONE;
					if (heldAction2 != SPDAction.NONE){
						heldAction1 = heldAction2;
						heldAction2 = SPDAction.NONE;
						if (heldAction3 != SPDAction.NONE){
							heldAction2 = heldAction3;
							heldAction3 = SPDAction.NONE;
						}
					}
				} else if (heldAction2 != SPDAction.NONE && heldAction2 == action){
					heldAction2 = SPDAction.NONE;
					if (heldAction3 != SPDAction.NONE){
						heldAction2 = heldAction3;
						heldAction3 = SPDAction.NONE;
					}
				} else if (heldAction3 != SPDAction.NONE && heldAction3 == action){
					heldAction3 = SPDAction.NONE;
				}

				//move from the action immediately if it was being delayed
				// and another key wasn't recently released
				if (heldDelay > 0f && !delayingForRelease){
					heldDelay = 0f;
					moveFromActions(action, heldAction1, heldAction2);
				}

				if (heldAction1 == GameAction.NONE && heldAction2 == GameAction.NONE) {
					resetKeyHold();
					return true;
				} else {
					delayingForRelease = true;
					//in case more keys are being released
					//note that this delay can tick down while the hero is moving
					heldDelay = initialDelay();
				}

			} else if (action == SPDAction.RELOAD) {

				//Extract Pixel Dungeon: R reloads (MagGun.quickReload)
				if (!GameScene.interfaceBlockingHero()) MagGun.quickReload( Dungeon.hero );
				return true;

			} else if (action == SPDAction.GUN_1 || action == SPDAction.GUN_2 || action == SPDAction.GUN_3) {

				//Extract Pixel Dungeon: 1, 2, 3 bring a gun to hand (TestGun.drawFrom)
				if (!GameScene.interfaceBlockingHero()){
					TestGun.drawFrom( Dungeon.hero, action == SPDAction.GUN_1 ? Belongings.GUN1
							: action == SPDAction.GUN_2 ? Belongings.GUN2 : Belongings.HOLSTER );
				}
				return true;

			} else if (!directionFromAction(action).isZero()) {

				Dungeon.hero.resting = false;
				Dungeon.hero.holdOn = 0;
				lastCellMoved = -1;
				if (heldAction1 == SPDAction.NONE){
					heldAction1 = action;
					heldDelay = initialDelay();
					delayingForRelease = false;
				} else if (heldAction2 == SPDAction.NONE){
					heldAction2 = action;
				} else {
					heldAction3 = action;
				}

				return true;
			} else if (Dungeon.hero != null && (Dungeon.hero.resting || Dungeon.hero.holdOn > 0)){
				Dungeon.hero.resting = false;
				Dungeon.hero.holdOn = 0;
				return true;
			}
			
			return false;
		}
	};

	private GameAction leftStickAction = SPDAction.NONE;

	@Override
	public void update() {
		super.update();

		nudgeSight();

		GameAction newLeftStick = actionFromStick(ControllerHandler.leftStickPosition.x,
				ControllerHandler.leftStickPosition.y);

		//skip logic here if there's no input, or if input is blocked
		if ((newLeftStick == leftStickAction
				&& leftStickAction == GameAction.NONE
					&& heldAction1 == SPDAction.NONE)
					|| GameScene.interfaceBlockingHero()){
			return;
		}

		if (newLeftStick != leftStickAction){
			if (leftStickAction == SPDAction.NONE){
				heldDelay = initialDelay();
				Dungeon.hero.resting = false;
			} else if (newLeftStick == SPDAction.NONE && heldDelay > 0f){
				heldDelay = 0f;
				moveFromActions(leftStickAction);
			}
			leftStickAction = newLeftStick;
		}

		if (heldDelay > 0){
			heldDelay -= Game.elapsed;
		}

		if ((heldAction1 == SPDAction.NONE && leftStickAction == SPDAction.NONE)){
			lastCellMoved = -1;
		} else if (Dungeon.hero.ready){
			processKeyHold();
		}
	}

	//prevents repeated inputs when the hero isn't moving
	private int lastCellMoved = 0;

	//Extract Pixel Dungeon: true while the hero is told to take another step because a direction is still held down, not newly pressed.
	// What should only be done on purpose looks at this (levels.MineFalls)
	public static boolean walkingOn = false;
	//Extract Pixel Dungeon: true while he is told to go one step by a key or the stick, not to a cell that was tapped (BayLevel.openedAt)
	public static boolean byKey = false;

	private boolean moveFromActions(GameAction... actions){
		if (Dungeon.hero == null || !Dungeon.hero.ready){
			return false;
		}

		//Extract Pixel Dungeon: which way to roll? A direction key answers it as a tap does
		if (listener == com.shatteredpixel.shatteredpixeldungeon.ui.RollIndicator.WHERE){
			Point p = new Point();
			for (GameAction action : actions) p.offset( directionFromAction( action ) );
			if (p.isZero()) return false;
			resetKeyHold();
			select( Dungeon.hero.pos + (int) GameMath.gate( -1, p.x, +1 ) + (int) GameMath.gate( -1, p.y, +1 ) * Dungeon.level.width(), com.watabou.input.PointerEvent.LEFT );
			return false;
		}

		//Extract Pixel Dungeon: a gun held up (right button) is not lowered by stepping: the step is taken at once, aiming on
		if (!(listener instanceof RecoilAim && ((RecoilAim) listener).sightingUp() && rightHeld())
				&& GameScene.cancelCellSelector()){
			return false;
		}

		Point direction = new Point();
		for (GameAction action : actions) {
			direction.offset(directionFromAction(action));
		}
		int cell = Dungeon.hero.pos;
		//clamp to adjacent values (-1 to +1)
		cell += GameMath.gate(-1, direction.x, +1);
		cell += GameMath.gate(-1, direction.y, +1) * Dungeon.level.width();

		if (cell != Dungeon.hero.pos && cell != lastCellMoved){
			walkingOn = lastCellMoved != -1;
			lastCellMoved = cell;
			byKey = true;
			boolean acts = Dungeon.hero.handle( cell );
			walkingOn = byKey = false;
			if (acts) {
				Dungeon.hero.next();
			}
			return true;

		} else {
			return false;
		}

	}

	//Extract Pixel Dungeon: see GameScene.heldWay
	int heldWay(){
		Point p = directionFromAction( leftStickAction );
		if (p.isZero()) p = directionFromAction( heldAction1 ).offset( directionFromAction( heldAction2 ) );
		return (int) GameMath.gate( -1, p.x, +1 ) + (int) GameMath.gate( -1, p.y, +1 ) * Dungeon.level.width();
	}

	private Point directionFromAction(GameAction action){
		if (action == SPDAction.N)  return new Point( 0, -1);
		if (action == SPDAction.NE) return new Point(+1, -1);
		if (action == SPDAction.E)  return new Point(+1,  0);
		if (action == SPDAction.SE) return new Point(+1, +1);
		if (action == SPDAction.S)  return new Point( 0, +1);
		if (action == SPDAction.SW) return new Point(-1, +1);;
		if (action == SPDAction.W)  return new Point(-1,  0);
		if (action == SPDAction.NW) return new Point(-1, -1);
		else                        return new Point();
	}

	//~80% deadzone
	private GameAction actionFromStick(float x, float y){
		if (x > 0.5f){
			if (y < -0.5f){
				return SPDAction.NE;
			} else if (y > 0.5f){
				return SPDAction.SE;
			} else if (x > 0.8f){
				return SPDAction.E;
			}
		} else if (x < -0.5f){
			if (y < -0.5f){
				return SPDAction.NW;
			} else if (y > 0.5f){
				return SPDAction.SW;
			} else if (x < -0.8f){
				return SPDAction.W;
			}
		} else if (y > 0.8f){
			return SPDAction.S;
		} else if (y < -0.8f){
			return SPDAction.N;
		}
		return SPDAction.NONE;
	}

	public void processKeyHold() {
		//prioritize moving by controller stick over moving via keys
		if (!directionFromAction(leftStickAction).isZero() && heldDelay < 0) {
			enabled = Dungeon.hero.ready = true;
			Dungeon.observe();
			if (moveFromActions(leftStickAction)) {
				Dungeon.hero.ready = false;
			}
		} else if (!(directionFromAction(heldAction1).offset(directionFromAction(heldAction2)).isZero())
				&& heldDelay <= 0){
			enabled = Dungeon.hero.ready = true;
			Dungeon.observe();
			if (moveFromActions(heldAction1, heldAction2)) {
				Dungeon.hero.ready = false;
			}
		}
	}
	
	public void resetKeyHold(){
		heldAction1 = heldAction2 = heldAction3 = SPDAction.NONE;
	}
	
	public void cancel() {
		
		if (listener != null) {
			listener.onSelect( null );
		}
		
		GameScene.ready();
	}

	@Override
	public void reset() {
		super.reset();
		another = null;
		if (pinching){
			pinching = false;

			zoom( Math.round( camera.zoom ) );
		}
	}

	public void enable(boolean value){
		if (enabled != value){
			enabled = value;
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		KeyEvent.removeKeyListener( keyListener );
	}
	
	public static abstract class Listener {
		public abstract void onSelect( Integer cell );

		public void onRightClick( Integer cell ){} //do nothing by default

		public abstract String prompt();
	}
}
