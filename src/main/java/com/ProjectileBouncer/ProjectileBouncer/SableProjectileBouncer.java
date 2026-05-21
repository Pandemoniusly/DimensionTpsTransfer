package com.ProjectileBouncer;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(SableProjectileBouncer.MODID)
public class SableProjectileBouncer {
        // Define mod id in a common place for everything to reference
    public static final String MODID = "SableProjectileBouncer";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public SableProjectileBouncer(final IEventBus modBus) 
    {
        
        final IEventBus neoBus = NeoForge.EVENT_BUS;
        neoBus.register(this);
    }
    @SubscribeEvent
    public void onProjectileHitBlock(ProjectileImpactEvent event) {
        //arrow type projectile hits block
        if (event.getProjectile() instanceof AbstractArrow cleaver && event.getRayTraceResult().getType() == HitResult.Type.BLOCK)
        {
        Level level = event.getProjectile().level();
        
        // Only modify on the server side
        if (level.isClientSide()) {
            return;
        }

                    // check if in sublevel
                    final SubLevelAccess subLevel = SableCompanion.INSTANCE.getContaining(level, event.getRayTraceResult().getLocation());
                    if (subLevel != null) {
                    event.setCanceled(true);
                    // get out of sublevel
                    if (cleaver.getDeltaMovement().length() <= 2)
                    {
                        cleaver.kill();
                    }
                    Vec3 cleaverPos = SableCompanion.INSTANCE.projectOutOfSubLevel(level, cleaver.position());
                    cleaver.setPos(cleaverPos.x, cleaverPos.y, cleaverPos.z);
                    Vec3 movement = new Vec3(cleaver.getDeltaMovement().x*-0.9f,cleaver.getDeltaMovement().y*-0.9f,cleaver.getDeltaMovement().z*-0.9f);
                    cleaver.setDeltaMovement(cleaver.getDeltaMovement().reverse());
                    cleaver.hasImpulse = true;
                    LOGGER.info("Projectile bounced off sublevel");
            }
        }
    }
}
