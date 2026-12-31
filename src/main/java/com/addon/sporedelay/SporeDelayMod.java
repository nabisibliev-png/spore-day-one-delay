package com.addon.sporedelay;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

@Mod("sporedelay")
public class SporeDelayMod {

    private static final String TARGET_MOD_ID = "spore";
    private static final long ONE_DAY_TICKS = 24000L;

    public SporeDelayMod() {
        NeoForge.EVENT_BUS.register(this);
    }

    private boolean isFirstDay(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getDayTime() < ONE_DAY_TICKS;
        }
        return false;
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        if (!isFirstDay(event.getLevel())) return;

        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        if (entityId != null && TARGET_MOD_ID.equals(entityId.getNamespace())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!isFirstDay(event.getEntity().level())) return;

        ResourceLocation effectId = BuiltInRegistries.MOB_EFFECT.getKey(event.getEffectInstance().getEffect().value());
        if (effectId != null && TARGET_MOD_ID.equals(effectId.getNamespace())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof Level level) || !isFirstDay(level)) return;

        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock());
        if (blockId != null && TARGET_MOD_ID.equals(blockId.getNamespace())) {
            event.setCanceled(true);
        }
    }
}
