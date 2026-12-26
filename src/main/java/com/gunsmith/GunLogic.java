package com.gunsmith;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class GunLogic {
	private record Reload(int slot, ItemStack stack, long finishTick) {}

	private static final Map<UUID, Reload> RELOADS = new HashMap<>();
	private static final Map<UUID, Long> NEXT_SHOT = new HashMap<>();

	public static void forget(UUID id) {
		RELOADS.remove(id);
		NEXT_SHOT.remove(id);
	}

	public static void handle(ServerPlayer player, int action) {
		ItemStack stack = player.getMainHandItem();
		if (!(stack.getItem() instanceof GunItem gun) || !player.isAlive() || player.isSpectator()) return;
		switch (action) {
			case GunActionPayload.FIRE_HIP -> fire(player, stack, gun, false);
			case GunActionPayload.FIRE_AIMED -> fire(player, stack, gun, true);
			case GunActionPayload.RELOAD -> startReload(player, stack, gun);
			case GunActionPayload.SWITCH_AMMO -> switchAmmo(player, stack);
			case GunActionPayload.CYCLE_RETICLE -> {
				GunData data = GunItem.data(stack);
				GunItem.setData(stack, data.withReticle((data.reticle() + 1) % 4));
			}
			default -> {
			}
		}
	}

	private static void fire(ServerPlayer player, ItemStack stack, GunItem gun, boolean aiming) {
		if (RELOADS.containsKey(player.getUUID())) return;
		ServerLevel level = player.serverLevel();
		long now = level.getServer().getTickCount();
		long next = NEXT_SHOT.getOrDefault(player.getUUID(), 0L);
		// Allow two ticks of network jitter without raising the average fire rate.
		if (now < next - 2) return;

		GunData data = GunItem.data(stack);
		if (data.ammo() <= 0) {
			sound(player, SoundEvents.DISPENSER_FAIL, 0.6f, 1.5f);
			startReload(player, stack, gun);
			return;
		}
		NEXT_SHOT.put(player.getUUID(), Math.max(next, now) + gun.type.fireDelay);
		GunItem.setData(stack, data.withAmmo(data.ammo() - 1));

		Map<LivingEntity, Float> hits = new HashMap<>();
		for (int i = 0; i < gun.type.pellets; i++) {
			trace(player, gun, data, aiming, hits);
		}

		AmmoType ammo = data.type();
		ResourceKey<DamageType> key = ammo == AmmoType.ARMOR_PIERCING ? ModContent.PIERCING : ModContent.BULLET;
		DamageSource source = new DamageSource(
				level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), player);
		hits.forEach((target, damage) -> {
			target.invulnerableTime = 0; // otherwise fast guns lose most of their shots
			if (target.hurt(source, damage) && ammo == AmmoType.INCENDIARY) {
				target.igniteForSeconds(5);
			}
		});

		boolean quiet = data.has(Attachment.SUPPRESSOR);
		float pitch = gun.type.category == GunType.Category.SHOTGUN ? 0.6f
				: gun.type.category == GunType.Category.PISTOL ? 1.4f : 1.0f;
		sound(player, SoundEvents.FIREWORK_ROCKET_BLAST, quiet ? 0.25f : 2.0f, quiet ? pitch + 0.6f : pitch);
	}

	private static void trace(ServerPlayer player, GunItem gun, GunData data, boolean aiming, Map<LivingEntity, Float> hits) {
		ServerLevel level = player.serverLevel();
		RandomSource random = player.getRandom();
		double spread = Math.toRadians(gun.spread(data, aiming));
		Vec3 direction = player.getLookAngle().add(
				random.triangle(0, spread), random.triangle(0, spread), random.triangle(0, spread)).normalize();
		Vec3 start = player.getEyePosition();
		Vec3 end = start.add(direction.scale(gun.range(data)));

		HitResult block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (block.getType() != HitResult.Type.MISS) end = block.getLocation();

		AABB search = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0);
		EntityHitResult entity = ProjectileUtil.getEntityHitResult(player, start, end, search,
				(Entity e) -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e.isPickable(),
				start.distanceToSqr(end));
		if (entity != null) {
			end = entity.getLocation();
			hits.merge((LivingEntity) entity.getEntity(), gun.damage(data), Float::sum);
		}

		AmmoType ammo = data.type();
		double length = start.distanceTo(end);
		for (double d = 2; d < length; d += 2.5) {
			Vec3 p = start.add(direction.scale(d));
			level.sendParticles(ammo == AmmoType.INCENDIARY ? ParticleTypes.FLAME : ParticleTypes.CRIT,
					p.x, p.y - 0.15, p.z, 1, 0, 0, 0, 0);
		}
		if (entity != null || block.getType() != HitResult.Type.MISS) {
			level.sendParticles(ParticleTypes.SMOKE, end.x, end.y, end.z, 3, 0.05, 0.05, 0.05, 0.01);
			if (ammo == AmmoType.EXPLOSIVE) {
				// Hurts entities but never breaks blocks. Smaller per pellet so shotguns stay sane.
				float power = gun.type.pellets > 1 ? 0.7f : 1.6f;
				level.explode(null, end.x, end.y, end.z, power, Level.ExplosionInteraction.NONE);
			}
		}
	}

	private static void startReload(ServerPlayer player, ItemStack stack, GunItem gun) {
		if (RELOADS.containsKey(player.getUUID())) return;
		GunData data = GunItem.data(stack);
		if (data.ammo() >= gun.capacity(data)) return;
		if (!player.isCreative() && count(player, ModContent.AMMO.get(data.type())) == 0) {
			player.displayClientMessage(Component.literal("No " + data.type().displayName), true);
			return;
		}
		int ticks = gun.reloadTicks(data);
		long finish = player.server.getTickCount() + ticks;
		RELOADS.put(player.getUUID(), new Reload(player.getInventory().selected, stack, finish));
		player.getCooldowns().addCooldown(gun, ticks);
		sound(player, SoundEvents.LEVER_CLICK, 0.8f, 0.8f);
	}

	public static void tick(MinecraftServer server) {
		Iterator<Map.Entry<UUID, Reload>> it = RELOADS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, Reload> entry = it.next();
			Reload reload = entry.getValue();
			ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
			if (player == null || !player.isAlive() || player.getInventory().selected != reload.slot()
					|| player.getMainHandItem() != reload.stack()) {
				if (player != null) player.getCooldowns().removeCooldown(reload.stack().getItem());
				it.remove();
				continue;
			}
			if (server.getTickCount() < reload.finishTick()) continue;
			it.remove();
			GunItem gun = (GunItem) reload.stack().getItem();
			GunData data = GunItem.data(reload.stack());
			int wanted = gun.capacity(data) - data.ammo();
			int loaded = player.isCreative() ? wanted : take(player, ModContent.AMMO.get(data.type()), wanted);
			GunItem.setData(reload.stack(), data.withAmmo(data.ammo() + loaded));
			sound(player, SoundEvents.LEVER_CLICK, 0.8f, 1.6f);
		}
	}

	private static void switchAmmo(ServerPlayer player, ItemStack stack) {
		if (RELOADS.containsKey(player.getUUID())) return;
		GunData data = GunItem.data(stack);
		AmmoType[] types = AmmoType.values();
		for (int i = 1; i < types.length; i++) {
			AmmoType next = types[(data.type().ordinal() + i) % types.length];
			if (player.isCreative() || count(player, ModContent.AMMO.get(next)) > 0) {
				giveAmmo(player, data.type(), data.ammo());
				GunItem.setData(stack, data.withType(next));
				player.displayClientMessage(Component.literal("Loaded: " + next.displayName + " (press reload)"), true);
				return;
			}
		}
		player.displayClientMessage(Component.literal("No other ammo types in inventory"), true);
	}

	/** Returns unloaded rounds. Creative players never get items back, since reloading was free. */
	static void giveAmmo(ServerPlayer player, AmmoType type, int amount) {
		if (player.isCreative()) return;
		while (amount > 0) {
			int n = Math.min(amount, 64);
			player.getInventory().placeItemBackInInventory(new ItemStack(ModContent.AMMO.get(type), n));
			amount -= n;
		}
	}

	public static int count(net.minecraft.world.entity.player.Player player, Item item) {
		Inventory inventory = player.getInventory();
		int total = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (inventory.getItem(i).is(item)) total += inventory.getItem(i).getCount();
		}
		return total;
	}

	/** Removes up to {@code amount} of an item and returns how many were removed. */
	static int take(ServerPlayer player, Item item, int amount) {
		Inventory inventory = player.getInventory();
		int taken = 0;
		for (int i = 0; i < inventory.getContainerSize() && taken < amount; i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(item)) {
				int n = Math.min(stack.getCount(), amount - taken);
				stack.shrink(n);
				taken += n;
			}
		}
		return taken;
	}

	private static void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent event, float volume, float pitch) {
		player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(), event, SoundSource.PLAYERS, volume, pitch);
	}
}
