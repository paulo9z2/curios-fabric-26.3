/*
 * Copyright (c) 2026 uParis (Fabric port of Curios API)
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package top.theillusivec4.curiostest.ingame.mixin;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// In-game test runs only: the game window stays hidden.
// 26.3: GLFW was replaced by SDL and Minecraft no longer calls glfwShowWindow, so the window is
// hidden right after its construction instead of redirecting the show call.
@Mixin(Window.class)
public class HiddenWindow {

  @Inject(method = "<init>", at = @At("RETURN"))
  private void curiostest$keepHidden(CallbackInfo ci) {

    if (Boolean.getBoolean("curiostest.ingame") && Boolean.getBoolean("curiostest.hidden")) {
      SDLVideo.SDL_HideWindow(((Window) (Object) this).handle());
    }
  }
}
