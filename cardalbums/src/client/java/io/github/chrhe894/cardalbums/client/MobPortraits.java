package io.github.chrhe894.cardalbums.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.world.entity.Entity;
import io.github.chrhe894.cardalbums.CardAlbums;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Draws a mob as a small 3D model inside a box, the way the game draws a horse in its inventory screen. A mob not yet
 * found is drawn in low light; the album washes it out with a grey layer on top. One model of each kind is made when first needed and
 * kept until the player changes world.
 */
final class MobPortraits {
	/** Full light, as the game uses for entities in screens. */
	private static final int FULL_LIGHT = 15728880;
	/** Low light (block and sky light 4) for a mob not found yet: dim, and the caller washes it out further. */
	private static final int DIM_LIGHT = (4 << 4) | (4 << 20);
	/** Turned to the side, so the mob is seen from three quarters and long mobs do not look like a square. */
	private static final float TURN = 40.0F;
	/** The share of the box the mob's bounding box fills, leaving room for heads, tails and spikes outside it. */
	private static final float FILL = 0.6F;
	/** Mobs whose model is much larger than their bounding box (tentacles, shells, spikes) are drawn smaller. */
	private static final Map<String, Float> SIZE_FIX = Map.of(
		"minecraft:squid", 0.5F,
		"minecraft:glow_squid", 0.5F,
		"minecraft:nautilus", 0.55F,
		"minecraft:zombie_nautilus", 0.55F,
		"minecraft:guardian", 0.75F,
		"minecraft:elder_guardian", 0.75F,
		"minecraft:camel", 0.8F,
		"minecraft:camel_husk", 0.8F
	);

	private static final MobPortraits SHARED = new MobPortraits();

	private final Map<EntityType<?>, Entity> entities = new HashMap<>();
	private Object level;
	private int nextId = -100_000;

	/** One set of models for the album screen and the card icons. */
	static MobPortraits shared() {
		return SHARED;
	}

	/** Draws the mob in the box. Returns false if the mob cannot be made, so the caller can draw something else. */
	boolean draw(GuiGraphicsExtractor graphics, EntityType<?> type, int x0, int y0, int x1, int y1, boolean found) {
		Entity entity = entity(type);
		if (entity == null) {
			return false;
		}
		EntityRenderState state;
		try {
			EntityRenderer<? super Entity, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
			state = renderer.createRenderState(entity, 1.0F);
		} catch (RuntimeException e) {
			CardAlbums.LOGGER.warn("Could not draw a {} in the album", type, e);
			this.entities.put(type, null);
			return false;
		}
		state.shadowPieces.clear();
		state.outlineColor = 0;
		if (state instanceof LivingEntityRenderState living) {
			living.boundingBoxWidth = living.boundingBoxWidth / living.scale;
			living.boundingBoxHeight = living.boundingBoxHeight / living.scale;
			living.eyeHeight = living.eyeHeight / living.scale;
			living.scale = 1.0F;
			living.bodyRot = 180.0F + TURN;
			// The head looks straight ahead, in line with the body.
			living.yRot = 0.0F;
			living.xRot = 0.0F;
			if (living.pose == Pose.FALL_FLYING) {
				living.xRot = 0.0F;
			}
		}
		// Fit the mob in the box, whether it is tall (an enderman) or wide (a dragon).
		float width = Math.max(0.3F, state.boundingBoxWidth);
		float height = Math.max(0.3F, state.boundingBoxHeight);
		String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
		float size = Math.min((x1 - x0) / width, (y1 - y0) / height) * FILL * SIZE_FIX.getOrDefault(id, 1.0F);
		state.lightCoords = found ? FULL_LIGHT : DIM_LIGHT;
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
		Vector3f translation = new Vector3f(0.0F, height / 2.0F + 0.0625F, 0.0F);
		// The same call as GuiGraphicsExtractor.entity, but keeping our light level (that method always sets full light).
		graphics.guiRenderState.addPicturesInPictureState(new GuiEntityRenderState(
			state, translation, rotation, null, x0, y0, x1, y1, size, graphics.scissorStack.peek()
		));
		return true;
	}

	private Entity entity(EntityType<?> type) {
		// The models belong to a world; make new ones after joining another world.
		if (this.level != Minecraft.getInstance().level) {
			this.entities.clear();
			this.level = Minecraft.getInstance().level;
		}
		if (this.entities.containsKey(type)) {
			return this.entities.get(type);
		}
		Entity entity = null;
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null) {
			try {
				// Checks ignored, so hostile mobs can be made in a peaceful world too.
				entity = type.create(minecraft.level, new EntitySpawnRequest(EntitySpawnReason.LOAD, true));
			} catch (RuntimeException e) {
				CardAlbums.LOGGER.warn("Could not make a {} for the album picture", type, e);
				entity = null;
			}
			if (entity != null) {
				// The renderer reads the entity id; a model that is not in the world gets a made-up negative one.
				entity.setId(this.nextId--);
			}
			if (entity == null) {
				CardAlbums.LOGGER.warn("No {} for the album picture; the spawn egg is shown instead", type);
			}
		}
		this.entities.put(type, entity);
		return entity;
	}
}
