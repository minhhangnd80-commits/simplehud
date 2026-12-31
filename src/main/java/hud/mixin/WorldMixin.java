package hud.mixin;

import hud.Config;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class WorldMixin {
    @Inject(method = "render(IFJ)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/render/GameRenderer;renderItemInHand(FI)V"))
    private void waypoints(int pass, float delta, long time, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        Entity cam = mc.getCamera();
        if (cam == null || mc.world == null) return;
        double cx = cam.lastX + (cam.x - cam.lastX) * delta;
        double cy = cam.lastY + (cam.y - cam.lastY) * delta;
        double cz = cam.lastZ + (cam.z - cam.lastZ) * delta;

        if (Config.num("beams", 1) == 1) beams(mc, cx, cy, cz);
        if (Config.num("tulips", 0) == 1) tulip(mc, cam, cx, cy, cz);
        if (Config.num("hitboxes", 0) == 1) hitboxes(mc, cam, delta, cx, cy, cz);
        if (Config.num("points.on", 1) != 1) return;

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

    // a beam above every loaded beacon, with or without a pyramid
    @Unique
    private void beams(Minecraft mc, double cx, double cy, double cz) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glColor4f(0.8F, 1, 1, 0.4F);
        GL11.glBegin(GL11.GL_QUADS);
        for (Object o : mc.world.blockEntities) {
            if (!(o instanceof BeaconBlockEntity)) continue;
            BlockPos pos = ((BeaconBlockEntity) o).getPos();
            double x = pos.getX() + 0.5 - cx, y = pos.getY() + 1 - cy, z = pos.getZ() + 0.5 - cz;
            double top = y + 255;
            // two crossed planes
            GL11.glVertex3d(x - 0.2, y, z);
            GL11.glVertex3d(x + 0.2, y, z);
            GL11.glVertex3d(x + 0.2, top, z);
            GL11.glVertex3d(x - 0.2, top, z);
            GL11.glVertex3d(x, y, z - 0.2);
            GL11.glVertex3d(x, y, z + 0.2);
            GL11.glVertex3d(x, top, z + 0.2);
            GL11.glVertex3d(x, top, z - 0.2);
        }
        GL11.glEnd();
        GL11.glDepthMask(true);
        GL11.glPopAttrib();
    }

    // line to the nearest pink tulip lying on the ground
    @Unique
    private void tulip(Minecraft mc, Entity cam, double cx, double cy, double cz) {
        Entity best = null;
        double nearest = Double.MAX_VALUE;
        for (Object o : mc.world.entities) {
            if (!(o instanceof ItemEntity)) continue;
            ItemStack item = ((ItemEntity) o).getItem();
            if (item.getItem() != Item.byBlock(Blocks.RED_FLOWER) || item.getMetadata() != 7) continue;
            Entity e = (Entity) o;
            double d = (e.x - cx) * (e.x - cx) + (e.y - cy) * (e.y - cy) + (e.z - cz) * (e.z - cz);
            if (d < nearest) {
                nearest = d;
                best = e;
            }
        }
        if (best == null) return;

        double yaw = Math.toRadians(cam.yaw), pitch = Math.toRadians(cam.pitch);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glLineWidth(3);
        GL11.glColor4f(1, 0.4F, 0.8F, 1);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(-Math.sin(yaw) * Math.cos(pitch), cam.getEyeHeight() - Math.sin(pitch),
            Math.cos(yaw) * Math.cos(pitch));
        GL11.glVertex3d(best.x - cx, best.y - cy + 0.25, best.z - cz);
        GL11.glEnd();
        GL11.glPopAttrib();
    }

    // white boxes around entities; hidden behind walls like the normal F3+B view
    @Unique
    private void hitboxes(Minecraft mc, Entity cam, float delta, double cx, double cy, double cz) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glLineWidth(2);
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glBegin(GL11.GL_LINES);
        for (Object o : mc.world.entities) {
            Entity e = (Entity) o;
            if (e == cam) continue;
            double x = e.lastX + (e.x - e.lastX) * delta - cx;
            double y = e.lastY + (e.y - e.lastY) * delta - cy;
            double z = e.lastZ + (e.z - e.lastZ) * delta - cz;
            double r = e.width / 2, top = y + e.height;
            for (int i = 0; i < 4; i++) {
                double a = (i & 1) == 0 ? -r : r, b = (i & 2) == 0 ? -r : r;
                double h = (i & 2) == 0 ? y : top;
                GL11.glVertex3d(x + a, y, z + b); // upright edge
                GL11.glVertex3d(x + a, top, z + b);
                GL11.glVertex3d(x - r, h, z + a); // edge along x
                GL11.glVertex3d(x + r, h, z + a);
                GL11.glVertex3d(x + a, h, z - r); // edge along z
                GL11.glVertex3d(x + a, h, z + r);
            }
        }
        GL11.glEnd();
        GL11.glPopAttrib();
    }
}
