package com.gunsmith.client;

import com.gunsmith.Attachment;
import com.gunsmith.GunData;
import com.gunsmith.GunItem;
import com.gunsmith.GunType;
import com.gunsmith.Gunsmith;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the gun's 3D body plus one 3D model for every installed part. */
public class GunRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer {
	private static ResourceLocation part(GunType gun, String name) {
		return Gunsmith.id("gun/" + gun.id + "/" + name);
	}

	public static List<ResourceLocation> partModels() {
		List<ResourceLocation> ids = new ArrayList<>();
		for (GunType gun : GunType.values()) {
			for (String name : List.of("body", "barrel", "mag", "grip", "stock")) ids.add(part(gun, name));
			for (Attachment a : Attachment.values()) {
				if (a.fits(gun)) ids.add(part(gun, a.id));
			}
		}
		return ids;
	}

	@Override
	public void render(ItemStack stack, ItemDisplayContext mode, PoseStack matrices,
			MultiBufferSource buffers, int light, int overlay) {
		if (!(stack.getItem() instanceof GunItem gun)) return;
		GunData data = GunItem.data(stack);
		boolean firstPerson = mode == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
		// The scope overlay replaces the gun model while looking through it.
		if (firstPerson && GunsmithClient.aiming && data.has(Attachment.SCOPE)) return;

		VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
		GunType type = gun.type;
		draw(part(type, "body"), matrices, buffer, light, overlay);
		// An installed part replaces the factory part in the same slot.
		slot(type, data, Attachment.Slot.BARREL, "barrel", matrices, buffer, light, overlay);
		slot(type, data, Attachment.Slot.MAGAZINE, "mag", matrices, buffer, light, overlay);
		slot(type, data, Attachment.Slot.GRIP, "grip", matrices, buffer, light, overlay);
		slot(type, data, Attachment.Slot.STOCK, "stock", matrices, buffer, light, overlay);
		Attachment sight = data.part(Attachment.Slot.SIGHT);
		if (sight != null) draw(part(type, sight.id), matrices, buffer, light, overlay);
	}

	private void slot(GunType type, GunData data, Attachment.Slot slot, String factory, PoseStack matrices,
			VertexConsumer buffer, int light, int overlay) {
		Attachment installed = data.part(slot);
		draw(part(type, installed == null ? factory : installed.id), matrices, buffer, light, overlay);
	}

	private void draw(ResourceLocation id, PoseStack matrices, VertexConsumer buffer, int light, int overlay) {
		BakedModel model = Minecraft.getInstance().getModelManager().getModel(id);
		if (model == null) return;
		RandomSource random = RandomSource.create(42);
		for (Direction direction : Direction.values()) {
			emit(model.getQuads(null, direction, random), matrices, buffer, light, overlay);
		}
		emit(model.getQuads(null, null, random), matrices, buffer, light, overlay);
	}

	private void emit(List<BakedQuad> quads, PoseStack matrices, VertexConsumer buffer, int light, int overlay) {
		for (BakedQuad quad : quads) {
			buffer.putBulkData(matrices.last(), quad, 1f, 1f, 1f, 1f, light, overlay);
		}
	}
}
