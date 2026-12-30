package hud.mixin;

import hud.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class WorldMixin {
    @Inject(method = "render(IFJ)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/render/GameRenderer;renderItemInHand(FI)V"))
    private void waypoints(int pass, float delta, long time, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Entity cam = mc.getCamera();
        if (cam == null || Config.num("points.on", 1) != 1) return;
        double cx = cam.lastX + (cam.x - cam.lastX) * delta;
        double cy = cam.lastY + (cam.y - cam.lastY) * delta;
        double cz = cam.lastZ + (cam.z - cam.lastZ) * delta;

        for (String[] p : Config.points()) {
            if (!p[0].equals("1")) continue;
            double x = Integer.parseInt(p[1]) + 0.5 - cx;
            double y = Integer.parseInt(p[2]) - cy;
            double z = Integer.parseInt(p[3]) + 0.5 - cz;

            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glLineWidth(3);
            GL11.glColor4f(0.3F, 0.9F, 1, 1);
            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex3d(x, y, z);
            GL11.glVertex3d(x, y + 64, z);
            GL11.glEnd();
            GL11.glPopAttrib();

            // name and distance, pulled closer so far points stay readable
            double eye = y + 1 - cam.getEyeHeight();
            double dist = Math.sqrt(x * x + eye * eye + z * z);
            double pull = Math.min(1, 8 / dist);
            String label = p[4] + " (" + (int) dist + "m)";
            GL11.glPushMatrix();
            GL11.glTranslated(x * pull, cam.getEyeHeight() + eye * pull, z * pull);
            GL11.glRotatef(-cam.yaw, 0, 1, 0);
            GL11.glRotatef(cam.pitch, 1, 0, 0);
            GL11.glScalef(-0.025F, -0.025F, 0.025F);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            mc.textRenderer.drawWithShadow(label, -mc.textRenderer.getWidth(label) / 2, 0, 0xFFFFFF);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glPopMatrix();
        }
    }
}
