package dev.niceduck.villager_refugees.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class Refugee extends Item {
    public Refugee(Properties properties) {
        super(properties);
    }

    private static void ensureRolled(ItemStack stack, ServerLevel level) {
        if (!stack.has(DataComponents.VILLAGER_VARIANT)) {
            BuiltInRegistries.VILLAGER_TYPE.getRandom(level.getRandom())
                    .ifPresent(type -> stack.set(DataComponents.VILLAGER_VARIANT, type));
        }
    }

    @Override
    public void inventoryTick(@NonNull ItemStack stack, @NonNull ServerLevel level, @NonNull Entity owner, @Nullable EquipmentSlot slot) {
        ensureRolled(stack, level);
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = context.getItemInHand();
        ensureRolled(stack, serverLevel);

        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockState state = level.getBlockState(clickedPos);

        BlockPos spawnPos = state.getCollisionShape(level, clickedPos).isEmpty()
                ? clickedPos
                : clickedPos.relative(face);

        Villager villager = EntityTypes.VILLAGER.spawn(
                serverLevel, stack, context.getPlayer(), spawnPos,
                EntitySpawnReason.SPAWN_ITEM_USE, true,
                !Objects.equals(clickedPos, spawnPos) && face == Direction.UP);

        if (villager == null) {
            return InteractionResult.FAIL;
        }

        Holder<VillagerType> variant = stack.get(DataComponents.VILLAGER_VARIANT);
        if (variant != null) {
            villager.setVillagerData(villager.getVillagerData().withType(variant));
            villager.setVillagerDataFinalized(true);
        }

        stack.consume(1, context.getPlayer());
        level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, spawnPos);
        level.playSound(null, spawnPos, SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1.0f, 1.0f);
        return InteractionResult.SUCCESS;
    }
}