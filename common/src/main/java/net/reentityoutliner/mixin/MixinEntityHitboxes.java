
package net.reentityoutliner.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.reentityoutliner.config.ConfigManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.reentityoutliner.util.Registries.HasNoGlowing;

@Mixin(LevelExtractor.class)
public abstract class MixinEntityHitboxes {

    @Shadow
    public abstract TemporaryCollection collectPerFrameMainThreadGizmos();

    @Inject(method = "extract", at = @At("TAIL"))
    private void renderCustomHitboxes(CallbackInfo ci) {

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null ||
                minecraft.player == null ||
                !ConfigManager.isOutliningEntities()) {
            return;
        }

        // Register the vanilla Gizmo collector
        try (TemporaryCollection ignored = this.collectPerFrameMainThreadGizmos()) {

            for (Entity entity : minecraft.level.entitiesForRendering()) {

                // Only render entities without glowing support
                if (!HasNoGlowing(EntityType.getKey(entity.getType()))) {
                    continue;
                }

                var settings = ConfigManager.getOrCreateEntityProperties(entity.getType());

                if (settings == null || !settings.outlined) {
                    continue;
                }

                // Get configured entity color
                int red = settings.color.red;
                int green = settings.color.green;
                int blue = settings.color.blue;

                int color = (255 << 24) | (red << 16) | (green << 8) | blue;

                // Get entity bounding box
                var boundingBox = entity.getBoundingBox();

                if (boundingBox.getXsize() == 0.0 && boundingBox.getYsize() == 0.0 && boundingBox.getZsize() == 0.0) {

                    Vec3 pos = entity.position();

                    double size = 0.25;

                    boundingBox = new AABB(
                            pos.x - size,
                            pos.y - size,
                            pos.z - size,
                            pos.x + size,
                            pos.y + size,
                            pos.z + size
                    );
                }

                // Draw the hitbox
                Gizmos.cuboid(boundingBox, GizmoStyle.stroke(color, 3.0F)).setAlwaysOnTop();
            }
        }
    }
}
