package cn.aike.ate.item;

import cn.aike.ate.AteItemGroups;
import cn.aike.ate.block.GroupDispatchPanelBlock;
import cn.aike.ate.block.GroupDispatchPanelEntity;
import mtr.block.BlockLiftTrackFloor;
import mtr.mappings.RegistryUtilities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 面板连接器 —— 智能分配面板专用（v27 全新实现）。
 *
 * 先点电梯楼层轨道（记住位置），再点智能分配面板（完成连接）。
 * 潜行点面板 = 清空该面板的所有连接。
 * 不依赖 MTR 的连接器链路，连接数据直接写进面板实体自己的 NBT。
 */
public class ItemDispatchPanelLinker extends Item {

	private static final String KEY_PENDING_TRACK = "pending_track";

	public ItemDispatchPanelLinker() {
		super(RegistryUtilities.createItemProperties(AteItemGroups.TOOL_GROUP::get).stacksTo(1));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		final Level world = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final BlockState state = world.getBlockState(pos);
		final Player player = context.getPlayer();
		if (player == null) return InteractionResult.FAIL;

		if (!world.isClientSide) {
			final ItemStack stack = context.getItemInHand();
			final CompoundTag tag = stack.getOrCreateTag();

			// 点面板：完成连接或清空
			if (state.getBlock() instanceof GroupDispatchPanelBlock) {
				final BlockEntity be = world.getBlockEntity(pos);
				if (be instanceof GroupDispatchPanelEntity panel) {
					if (player.isShiftKeyDown()) {
						panel.clearTracks();
					} else if (tag.contains(KEY_PENDING_TRACK)) {
						panel.connectTrack(BlockPos.of(tag.getLong(KEY_PENDING_TRACK)));
						tag.remove(KEY_PENDING_TRACK);
					} else {
						message(player, "先点一条电梯楼层轨道，再点面板连接");
					}
				}
				return InteractionResult.SUCCESS;
			}

			// 点楼层轨道：记住位置
			if (world.getBlockEntity(pos) instanceof BlockLiftTrackFloor.TileEntityLiftTrackFloor) {
				tag.putLong(KEY_PENDING_TRACK, pos.asLong());
				message(player, "已选择楼层轨道（" + pos.getX() + " " + pos.getY() + " " + pos.getZ() + "），再点面板完成连接");
				return InteractionResult.SUCCESS;
			}

			message(player, "请点电梯楼层轨道或智能分配面板");
		}
		return InteractionResult.SUCCESS;
	}

	private static void message(Player player, String text) {
		player.displayClientMessage(new TextComponent(text).withStyle(ChatFormatting.GOLD), false);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(new TextComponent("先点楼层轨道再点面板：连接").withStyle(ChatFormatting.GRAY));
		tooltip.add(new TextComponent("潜行点面板：清空连接").withStyle(ChatFormatting.GRAY));
	}
}
