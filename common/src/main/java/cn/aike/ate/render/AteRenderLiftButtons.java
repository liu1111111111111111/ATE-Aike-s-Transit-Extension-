package cn.aike.ate.render;

import cn.aike.ate.block.AteLiftCallButton;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import mtr.block.BlockLiftButtons;
import mtr.block.IBlock;
import mtr.client.ClientData;
import mtr.client.IDrawing;
import mtr.data.IGui;
import mtr.data.Lift;
import mtr.data.RailwayData;
import mtr.item.ItemLiftButtonsLinkModifier;
import mtr.mappings.BlockEntityRendererMapper;
import mtr.mappings.Utilities;
import mtr.mappings.UtilitiesClient;
import mtr.render.MoreRenderLayers;
import mtr.render.RenderLiftButtons;
import mtr.render.RenderTrains;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class AteRenderLiftButtons extends BlockEntityRendererMapper<AteLiftCallButton.TileEntityAteLiftCallButton> implements IGui, IBlock {

	private static final int HOVER_COLOR = 0xFFFFAAAA;
	private static final ResourceLocation BUTTON_TEXTURE = new ResourceLocation("ate:textures/block/fujitec_mic400_1_button.png");
	private static final ResourceLocation ARROW_TEXTURE = new ResourceLocation("mtr:textures/block/lift_arrow.png");

	public AteRenderLiftButtons(BlockEntityRenderDispatcher dispatcher) {
		super(dispatcher);
	}

	@Override
	public void render(AteLiftCallButton.TileEntityAteLiftCallButton entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		final Level world = entity.getLevel();
		if (world == null) {
			return;
		}

		final Player player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}

		final BlockPos pos = entity.getBlockPos();
		if (RenderTrains.shouldNotRender(pos, RenderTrains.maxTrainRenderDistance, null)) {
			return;
		}

		final BlockState state = world.getBlockState(pos);
		final Direction facing = IBlock.getStatePropertySafe(state, HorizontalDirectionalBlock.FACING);
		final boolean holdingLinker = Utilities.isHolding(player, item -> item instanceof ItemLiftButtonsLinkModifier || Block.byItem(item) instanceof BlockLiftButtons || Block.byItem(item) instanceof AteLiftCallButton);

		matrices.pushPose();
		matrices.translate(0.5, 0, 0.5);

		final boolean[] buttonStates = {false, false, false, false};
		final Map<BlockPos, Tuple<String, Lift.LiftDirection>> liftDisplays = new HashMap<>();
		final List<BlockPos> liftPositions = new ArrayList<>();
		entity.forEachTrackPosition(world, (trackPosition, trackFloorTileEntity) -> {
			RenderLiftButtons.renderLiftObjectLink(matrices, vertexConsumers, world, pos, trackPosition, facing, holdingLinker);

			ClientData.LIFTS.forEach(lift -> {
				if (lift.hasFloor(trackPosition)) {
					lift.hasUpDownButtonForFloor(trackPosition.getY(), buttonStates);
					if (lift.liftInstructions.containsInstruction(trackPosition.getY(), true)) {
						buttonStates[2] = true;
					}
					if (lift.liftInstructions.containsInstruction(trackPosition.getY(), false)) {
						buttonStates[3] = true;
					}

					final BlockPos liftPos = RailwayData.newBlockPos(lift.getPositionX(), 0, lift.getPositionZ());
					liftPositions.add(liftPos);
					liftDisplays.put(liftPos, new Tuple<>(ClientData.DATA_CACHE.requestLiftFloorText(lift.getCurrentFloorBlockPos())[0], lift.getLiftDirection()));
				}
			});
		});
		liftPositions.sort(Comparator.comparingInt(checkPos -> facing.getStepX() * (checkPos.getZ() - pos.getZ()) - facing.getStepZ() * (checkPos.getX() - pos.getX())));

		final HitResult hitResult = Minecraft.getInstance().hitResult;
		final boolean lookingAtTopHalf;
		final boolean lookingAtBottomHalf;
		if (hitResult == null || !IBlock.getStatePropertySafe(state, BlockLiftButtons.UNLOCKED)) {
			lookingAtTopHalf = false;
			lookingAtBottomHalf = false;
		} else {
			final Vec3 hitLocation = hitResult.getLocation();
			final double hitX = hitLocation.x - Math.floor(hitLocation.x);
			final double hitY = hitLocation.y - Math.floor(hitLocation.y);
			final double hitZ = hitLocation.z - Math.floor(hitLocation.z);
			final boolean inBlock = hitX > 0 && hitY > 0 && hitZ > 0 && RailwayData.newBlockPos(hitLocation).equals(pos);
			lookingAtTopHalf = inBlock && (!buttonStates[1] || hitY > 0.25 && hitY < 0.5);
			lookingAtBottomHalf = inBlock && (!buttonStates[0] || hitY < 0.25);
		}

		UtilitiesClient.rotateYDegrees(matrices, -facing.toYRot());
		matrices.translate(0, 0, 0.4375 - SMALL_OFFSET);

		if (buttonStates[0]) {
			final VertexConsumer vertexConsumer = vertexConsumers.getBuffer(buttonStates[2] || lookingAtTopHalf ? MoreRenderLayers.getLight(BUTTON_TEXTURE, true) : MoreRenderLayers.getExterior(BUTTON_TEXTURE));
			IDrawing.drawTexture(matrices, vertexConsumer, -1.5F / 16, (buttonStates[1] ? 4.5F : 2.5F) / 16, 3F / 16, 3F / 16, 0, 1, 1, 0, facing, buttonStates[2] ? RenderTrains.LIFT_LIGHT_COLOR : lookingAtTopHalf ? HOVER_COLOR : ARGB_GRAY, light);
		}
		if (buttonStates[1]) {
			final VertexConsumer vertexConsumer = vertexConsumers.getBuffer(buttonStates[3] || lookingAtBottomHalf ? MoreRenderLayers.getLight(BUTTON_TEXTURE, true) : MoreRenderLayers.getExterior(BUTTON_TEXTURE));
			IDrawing.drawTexture(matrices, vertexConsumer, -1.5F / 16, (buttonStates[0] ? 0.5F : 2.5F) / 16, 3F / 16, 3F / 16, 0, 0, 1, 1, facing, buttonStates[3] ? RenderTrains.LIFT_LIGHT_COLOR : lookingAtBottomHalf ? HOVER_COLOR : ARGB_GRAY, light);
		}

		final float maxWidth = Math.min(0.25F, 0.375F / liftPositions.size());
		UtilitiesClient.rotateZDegrees(matrices, 180);
		matrices.translate(maxWidth * (0.5 - liftPositions.size() / 2F), 0, 0);
		IDrawing.drawTexture(matrices, vertexConsumers.getBuffer(MoreRenderLayers.getExterior(new ResourceLocation("mtr:textures/block/black.png"))), -maxWidth / 2, -0.9375F, maxWidth * liftPositions.size(), 0.40625F, Direction.UP, light);
		matrices.translate(0, -0.875, -SMALL_OFFSET);

		liftPositions.forEach(liftPosition -> {
			final Tuple<String, Lift.LiftDirection> liftDisplay = liftDisplays.get(liftPosition);
			if (liftDisplay != null) {
				AteTextRenderer.drawText(matrices, vertexConsumers, liftDisplay.getA(), -maxWidth / 2, 0.1875F, maxWidth, 0.125F, RenderTrains.LIFT_LIGHT_COLOR, light);

				if (liftDisplay.getB() != Lift.LiftDirection.NONE) {
					final VertexConsumer arrowConsumer = vertexConsumers.getBuffer(MoreRenderLayers.getLight(ARROW_TEXTURE, true));
					IDrawing.drawTexture(matrices, arrowConsumer, -maxWidth / 6, 0, maxWidth / 3, maxWidth / 3, 0, liftDisplay.getB() == Lift.LiftDirection.UP ? 0 : 1, 1, liftDisplay.getB() == Lift.LiftDirection.UP ? 1 : 0, Direction.UP, RenderTrains.LIFT_LIGHT_COLOR, MAX_LIGHT_GLOWING);
				}
			}
			matrices.translate(maxWidth, 0, 0);
		});

		matrices.popPose();
	}
}
