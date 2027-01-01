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
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Draws a mob as a small 3D model inside a box, the way the game draws a horse in its inventory screen. A mob not yet
 * found is drawn with no light at all, so it shows as a dark shape. One model of each kind is made when first needed and
 * kept while the screen is open.
 */
final class MobPortraits {
	/** Full light, as the game uses for entities in screens. */
	private static final int FULL_LIGHT = 15728880;
	/** No light: the model shows as a dark outline. */
	private static final int NO_LIGHT = 0;
	/** Turned a little to the side, so the mob is seen from three quarters. */
	private static final float TURN = 25.0F;

	private final Map<EntityType<?>, Entity> entities = new HashMap<>();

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
			living.yRot = TURN;
			living.xRot = 0.0F;
			if (living.pose == Pose.FALL_FLYING) {
				living.xRot = 0.0F;
			}
		}
		// Fit the mob in the box, whether it is tall (an enderman) or wide (a dragon).
		float width = Math.max(0.3F, state.boundingBoxWidth);
		float height = Math.max(0.3F, state.boundingBoxHeight);
		float size = Math.min((x1 - x0) / (width * 1.4F), (y1 - y0) / (height * 1.15F));
		state.lightCoords = found ? FULL_LIGHT : NO_LIGHT;
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
		Vector3f translation = new Vector3f(0.0F, height / 2.0F + 0.0625F, 0.0F);
		// The same call as GuiGraphicsExtractor.entity, but keeping our light level (that method always sets full light).
		graphics.guiRenderState.addPicturesInPictureState(new GuiEntityRenderState(
			state, translation, rotation, null, x0, y0, x1, y1, size, graphics.scissorStack.peek()
		));
		return true;
	}

	private Entity entity(EntityType<?> type) {
		if (this.entities.containsKey(type)) {
			return this.entities.get(type);
		}
		Entity entity = null;
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null) {
			try {
				entity = type.create(minecraft.level, EntitySpawnReason.LOAD);
			} catch (RuntimeException e) {
				entity = null;
			}
		}
		this.entities.put(type, entity);
		return entity;
	}
}
