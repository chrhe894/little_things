package io.github.chrhe894.dangerindicator.snapshot;

import io.github.chrhe894.dangerindicator.engine.MobPerimeter;
import io.github.chrhe894.dangerindicator.engine.SpecialMobs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;

/** Finds the hostile mobs the player could see or feel: in the line of sight, or within 8 blocks. */
final class MobScanner {
	private MobScanner() {
	}

	static List<MobPerimeter.Sighting> scan(Level level, LocalPlayer player) {
		List<MobPerimeter.Sighting> result = new ArrayList<>();
		double box = SpecialMobs.MAX_RANGE;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(box), m -> m instanceof Enemy)) {
			if (!mob.isAlive()) {
				continue;
			}
			String type = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
			double distance = player.distanceTo(mob);
			if (distance > rangeOf(type)) {
				continue;
			}
			boolean lineOfSight = player.hasLineOfSight(mob);
			if (distance > MobPerimeter.NEAR_RANGE && !lineOfSight) {
				continue;
			}
			boolean fusing = mob instanceof Creeper creeper && (creeper.getSwellDir() > 0 || creeper.isIgnited());
			boolean creepy = mob instanceof Enderman enderman && enderman.isCreepy();
			boolean staredAt = mob instanceof Enderman enderman2 && enderman2.hasBeenStaredAt();
			int anger = mob instanceof Warden warden ? warden.getClientAngerLevel() : 0;
			result.add(new MobPerimeter.Sighting(
				type, distance, mob.isAggressive(), fusing, creepy, staredAt, anger, mob.isUsingItem(), lineOfSight
			));
		}
		return result;
	}

	/** How far a kind is looked for. */
	private static double rangeOf(String type) {
		return switch (type) {
			case "enderman" -> SpecialMobs.ENDERMAN_STARE_RANGE;
			case "warden", "skeleton", "stray", "bogged", "pillager", "blaze" -> SpecialMobs.WARDEN_RANGE;
			default -> MobPerimeter.RANGE;
		};
	}

	/** A solid block within a few blocks above the player's head. Phantoms dive from above, so a roof helps. */
	static boolean roofAbove(Level level, LocalPlayer player) {
		BlockPos head = player.blockPosition().above(2);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dy = 0; dy < 4; dy++) {
			pos.set(head.getX(), head.getY() + dy, head.getZ());
			if (LightSampler.isSolid(level, pos)) {
				return true;
			}
		}
		return false;
	}
}
