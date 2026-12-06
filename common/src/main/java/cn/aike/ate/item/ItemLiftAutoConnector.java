package cn.aike.ate.item;

import mtr.block.BlockLiftButtons;
import mtr.block.BlockLiftPanelBase;
import mtr.block.BlockLiftTrackFloor;
import mtr.item.ItemLiftButtonsLinkModifier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class ItemLiftAutoConnector extends ItemLiftButtonsLinkModifier {

    private static final Logger LOGGER = LogManager.getLogger("LiftAutoConnector");
    private static final int MAX_FLOORS = 512;

    public ItemLiftAutoConnector() {
        super(true);
    }

    @Override
    protected void onStartClick(UseOnContext context, CompoundTag compoundTag) {
        final Level world = context.getLevel();
        final BlockPos pos = context.getClickedPos();
        final BlockState state = world.getBlockState(pos);
        final ResourceLocation blockId = Registry.BLOCK.getKey(state.getBlock());

        if (world.isClientSide) return;

        String key;
        if (state.getBlock() instanceof BlockLiftTrackFloor) {
            key = "msg.ate.clicked_track";
        } else if (isConnectableBlock(state)) {
            key = "msg.ate.clicked_device";
        } else {
            key = "msg.ate.clicked_invalid";
        }

        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(
                    new TranslatableComponent(key, pos.getX(), pos.getY(), pos.getZ()),
                    false
            );
        }
    }

    @Override
    protected void onEndClick(UseOnContext context, BlockPos posEnd, CompoundTag compoundTag) {
        final Level world = context.getLevel();
        final BlockPos posCurrent = context.getClickedPos();

        if (world.isClientSide) return;

        BlockPos trackPos = null;
        BlockPos devicePos = null;

        BlockState stateEnd = world.getBlockState(posEnd);
        BlockState stateCurrent = world.getBlockState(posCurrent);

        boolean isEndTrack = stateEnd.getBlock() instanceof BlockLiftTrackFloor;
        boolean isCurrentTrack = stateCurrent.getBlock() instanceof BlockLiftTrackFloor;
        boolean isEndDevice = isConnectableBlock(stateEnd);
        boolean isCurrentDevice = isConnectableBlock(stateCurrent);

        if (isEndTrack && isCurrentDevice) {
            trackPos = posEnd;
            devicePos = posCurrent;
        } else if (isEndDevice && isCurrentTrack) {
            trackPos = posCurrent;
            devicePos = posEnd;
        } else {
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(
                        new TranslatableComponent("msg.ate.invalid_pair",
                                posEnd.getX(), posEnd.getY(), posEnd.getZ(),
                                posCurrent.getX(), posCurrent.getY(), posCurrent.getZ()),
                        false
                );
            }
            return;
        }

        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(
                    new TranslatableComponent("msg.ate.connecting_start",
                            trackPos.getX(), trackPos.getY(), trackPos.getZ(),
                            devicePos.getX(), devicePos.getY(), devicePos.getZ()),
                    false
            );
        }

        final BlockPos offset = devicePos.subtract(trackPos);
        LOGGER.info("偏移量计算: {}", offset);

        int connected = 0;
        if (connectDevice(world, trackPos, devicePos)) {
            connected++;
        }

        BlockPos currentTrack = trackPos;
        while (connected < MAX_FLOORS) {
            BlockPos nextTrack = findNextTrack(world, currentTrack);
            if (nextTrack == null) break;

            BlockPos targetDevice = nextTrack.offset(offset);
            if (connectDevice(world, nextTrack, targetDevice)) {
                connected++;
            }
            currentTrack = nextTrack;
        }

        if (context.getPlayer() != null) {
            context.getPlayer().displayClientMessage(
                    new TranslatableComponent("msg.ate.connection_complete", connected),
                    false
            );
        }
    }

    private BlockPos findNextTrack(Level world, BlockPos current) {
        for (int y = 1; y <= MAX_FLOORS; y++) {
            final BlockPos checkPos = current.above(y);
            if (world.getBlockState(checkPos).getBlock() instanceof BlockLiftTrackFloor) {
                return checkPos;
            }
        }
        return null;
    }

    private boolean connectDevice(Level world, BlockPos trackPos, BlockPos devicePos) {
        try {
            final BlockEntity be = world.getBlockEntity(devicePos);
            if (be == null) return false;
            // 到站灯、音效播放器、楼层显示器都继承 TileEntityLiftPanel1Base
            if (be instanceof BlockLiftButtons.TileEntityLiftButtons) {
                ((BlockLiftButtons.TileEntityLiftButtons) be).registerFloor(trackPos, true);
                return true;
            }
            if (be instanceof BlockLiftPanelBase.TileEntityLiftPanel1Base) {
                ((BlockLiftPanelBase.TileEntityLiftPanel1Base) be).registerFloor(trackPos, true);
                return true;
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("连接失败: {} → {}", trackPos, devicePos, e);
            return false;
        }
    }

    /**
     * 按方块类型判断可连接性：
     * BlockLiftButtons —— 富士达/日立/迅达外呼、到站音效播放器；
     * BlockLiftPanelBase —— 到站灯等面板类设备。
     * 不再维护 ID 白名单，新增品牌外呼自动可连。
     */
    private boolean isConnectableBlock(BlockState state) {
        return state.getBlock() instanceof BlockLiftButtons
                || state.getBlock() instanceof BlockLiftPanelBase;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level world, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(new TranslatableComponent("tooltip.ate.auto_connector.line1").setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
        tooltip.add(new TranslatableComponent("tooltip.ate.auto_connector.line2").setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY)));
        tooltip.add(new TranslatableComponent("tooltip.ate.auto_connector.shift_hint").setStyle(Style.EMPTY.withColor(ChatFormatting.RED)));
    }
}