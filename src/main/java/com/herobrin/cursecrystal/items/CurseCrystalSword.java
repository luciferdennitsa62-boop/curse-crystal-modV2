package com.herobrin.cursecrystal.items;

import com.herobrin.cursecrystal.CurseCrystalMod;
import com.herobrin.cursecrystal.items.armor.CurseCrystalArmor;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.item.equipment.ArmorMaterial;
import org.joml.Vector3f;

import java.util.List;

public class CurseCrystalSword extends SwordItem {

    private static final int COOLDOWN_TICKS = 200;
    private static final int MAX_KILLS = 666;

    public CurseCrystalSword() {
        super(net.minecraft.item.ToolMaterial.NETHERITE, new Item.Settings()
                .maxDamage(6666)
                .sword(net.minecraft.item.ToolMaterial.NETHERITE, 13f, -2.4f));
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof PlayerEntity player) || world.isClient) return;
        if (!selected) return;

        player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 40, 0, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 0, false, false));

        if (CurseCrystalArmor.hasFullSet(player) && stack.isDamaged()) {
            stack.setDamage(0);
        }
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;

        ItemStack stack = user.getMainHandStack();
        if (user.getItemCooldownManager().isCoolingDown(stack)) return ActionResult.FAIL;

        if (!world.isClient) {
            ServerWorld serverWorld = (ServerWorld) world;
            NbtCompound nbt = getNbt(stack);
            int kills = nbt.getInt("kills");

            spawnWings(serverWorld, user);

            if (kills >= MAX_KILLS) {
                fireBeam(serverWorld, user, true);
                // Титры победы = белый экран (это был кайф в прошлый раз 😄)
                if (user instanceof ServerPlayerEntity sp) {
                    sp.networkHandler.sendPacket(
                        new net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket(
                            net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket.GAME_WON, 0f));
                }
            } else {
                fireBeam(serverWorld, user, false);
            }

            user.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 100, 0, false, false));
        }

        user.getItemCooldownManager().set(stack, COOLDOWN_TICKS);
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 100, 1));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2));
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));

        if (!(attacker instanceof PlayerEntity player)) return super.postHit(stack, target, attacker);

        if (!target.isAlive()) {
            NbtCompound nbt = getNbt(stack);
            int kills = nbt.getInt("kills") + 1;
            nbt.putInt("kills", kills);
            saveNbt(stack, nbt);

            if (kills == MAX_KILLS) {
                player.sendMessage(Text.literal("§5☠ РЕЖИМ АПОКАЛИПСИСА АКТИВИРОВАН! ЛУЧ СМЕРТИ УСИЛЕН ☠"), true);
            }
        }

        return super.postHit(stack, target, attacker);
    }

    private void spawnWings(ServerWorld world, PlayerEntity player) {
        Vec3d pos = player.getPos().add(0, 1.2, 0);
        Vec3d look = player.getRotationVector();
        Vec3d right = new Vec3d(-look.z, 0, look.x).normalize();

        for (int side = -1; side <= 1; side += 2) {
            for (int feather = 0; feather < 6; feather++) {
                double spread = feather * 0.35;
                double upDown = feather * 0.3 * side;
                Vec3d wp = pos.add(right.multiply(side * (0.5 + spread))).add(0, upDown, 0);

                world.spawnParticles(new DustParticleEffect(new Vector3f(0.5f, 0f, 0.9f), 1.5f),
                        wp.x, wp.y, wp.z, 4, 0.05, 0.05, 0.05, 0);
                world.spawnParticles(ParticleTypes.DRAGON_BREATH,
                        wp.x, wp.y, wp.z, 2, 0.05, 0.05, 0.05, 0.01);
                world.spawnParticles(ParticleTypes.FLAME,
                        wp.x, wp.y, wp.z, 1, 0.02, 0.02, 0.02, 0.01);
            }
        }
    }

    private void fireBeam(ServerWorld world, PlayerEntity player, boolean apocalypse) {
        Vec3d start = player.getEyePos();
        Vec3d dir = player.getRotationVector().normalize();
        int range = 128;
        int size = apocalypse ? 2 : 1;

        for (int i = 1; i <= range; i++) {
            Vec3d point = start.add(dir.multiply(i));

            // Частицы луча - 3 слоя
            if (apocalypse) {
                world.spawnParticles(new DustParticleEffect(new Vector3f(1f, 1f, 1f), 2f),
                        point.x, point.y, point.z, 3, 0.05, 0.05, 0.05, 0);
                world.spawnParticles(new DustParticleEffect(new Vector3f(0.8f, 0f, 0f), 1.5f),
                        point.x, point.y, point.z, 2, 0.15, 0.15, 0.15, 0);
                world.spawnParticles(ParticleTypes.FLASH,
                        point.x, point.y, point.z, 1, 0.3, 0.3, 0.3, 0);
            } else {
                world.spawnParticles(new DustParticleEffect(new Vector3f(0.6f, 0f, 1f), 2f),
                        point.x, point.y, point.z, 3, 0.05, 0.05, 0.05, 0);
                world.spawnParticles(new DustParticleEffect(new Vector3f(0.3f, 0f, 0.6f), 1f),
                        point.x, point.y, point.z, 2, 0.15, 0.15, 0.15, 0);
                world.spawnParticles(ParticleTypes.DRAGON_BREATH,
                        point.x, point.y, point.z, 1, 0.2, 0.2, 0.2, 0.01);
            }

            // Урон существам
            List<LivingEntity> entities = world.getEntitiesByClass(LivingEntity.class,
                    new Box(point, point).expand(size + 0.5), e -> e != player);
            for (LivingEntity e : entities) {
                e.damage(world, world.getDamageSources().magic(), 99999999f);
            }

            // Ломаем блоки
            BlockPos center = BlockPos.ofFloored(point);
            for (int dx = -size; dx <= size; dx++) {
                for (int dy = -size; dy <= size; dy++) {
                    for (int dz = -size; dz <= size; dz++) {
                        BlockPos bp = center.add(dx, dy, dz);
                        BlockState state = world.getBlockState(bp);
                        if (!state.isAir()) {
                            if (apocalypse || state.getBlock() != Blocks.BEDROCK) {
                                world.setBlockState(bp, Blocks.AIR.getDefaultState());
                            }
                        }
                    }
                }
            }
        }

        // Взрыв в конце
        Vec3d end = start.add(dir.multiply(range));
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, end.x, end.y, end.z, 5, 3, 3, 3, 0);
        world.spawnParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 10, 2, 2, 2, 0);
        world.playSound(null, player.getBlockPos(),
                SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 5f, 0.5f);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        NbtCompound nbt = getNbt(stack);
        int kills = nbt.getInt("kills");
        float bonus = kills * 5f;
        tooltip.add(Text.literal("§5☠ Убийств: " + kills + " / 666"));
        if (bonus > 0) tooltip.add(Text.literal("§d⚔ Бонус урона: +" + bonus));
        if (kills >= MAX_KILLS) tooltip.add(Text.literal("§c⚡ РЕЖИМ АПОКАЛИПСИСА АКТИВЕН"));
        tooltip.add(Text.literal("§7ПКМ — Луч Апокалипсиса"));
    }

    private NbtCompound getNbt(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (comp == null) return new NbtCompound();
        return comp.copyNbt();
    }

    private void saveNbt(ItemStack stack, NbtCompound nbt) {
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }
}
