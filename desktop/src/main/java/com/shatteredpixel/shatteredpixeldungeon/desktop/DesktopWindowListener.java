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

package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowListener;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.noosa.audio.Music;

import org.lwjgl.glfw.GLFWNativeWin32;
import org.lwjgl.system.JNI;
import org.lwjgl.system.windows.WindowsLibrary;

import java.util.Locale;

public class DesktopWindowListener implements Lwjgl3WindowListener {

	private long windowHandle = 0;
	
	@Override
	public void created ( Lwjgl3Window lwjgl3Window ) {
		windowHandle = lwjgl3Window.getWindowHandle();
		disableIme();
	}
	
	@Override
	public void maximized ( boolean b ) {
		SPDSettings.windowMaximized( b );
		if (b){
			SPDSettings.windowResolution(DesktopPlatformSupport.previousSizes[1]);
		}
	}
	
	@Override
	public void iconified ( boolean b ) { }
	public void focusLost () {
		if (!SPDSettings.playMusicInBackground()) {
			Music.INSTANCE.pause();
		}
	}
	public void focusGained () {
		if (!SPDSettings.playMusicInBackground()){
			Music.INSTANCE.resume();
		}
		disableIme();
	}
	public boolean closeRequested () { return true; }
	public void filesDropped ( String[] strings ) { }
	public void refreshRequested () { }

	private static WindowsLibrary imm32;
	private static long immAssociateContext = 0;

	private void disableIme(){
		if (windowHandle == 0) return;
		if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) return;
		try {
			if (imm32 == null){
				imm32 = new WindowsLibrary("imm32.dll");
				immAssociateContext = imm32.getFunctionAddress("ImmAssociateContext");
			}
			long hwnd = GLFWNativeWin32.glfwGetWin32Window( windowHandle );
			if (hwnd != 0 && immAssociateContext != 0){
				//ImmAssociateContext(hwnd, NULL): the window gets no input method context
				JNI.callPPP( hwnd, 0L, immAssociateContext );
			}
		} catch (Throwable t){
			//if this fails, the game simply keeps the old behaviour
		}
	}
}
