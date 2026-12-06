package cn.aike.ate.screen;

import cn.aike.ate.AteSounds;
import cn.aike.ate.block.LiftArrivalSoundPlayerEntity;
import cn.aike.ate.network.SetSoundIndexPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.entity.BlockEntity;

public class LiftArrivalSoundPlayerScreen extends Screen {

    private static final SoundEvent[] SOUNDS = {
            AteSounds.LIFT_ARRIVAL_SOUND_1.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_2.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_3.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_4.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_5.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_6.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_7.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_8.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_9.get(),
            AteSounds.LIFT_ARRIVAL_SOUND_10.get()
    };

    private final BlockPos pos;
    private EditBox soundIndexInput;
    private int currentSoundIndex = 1;
    private Button minusButton;
    private Button plusButton;

    public LiftArrivalSoundPlayerScreen(BlockPos pos) {
        super(new TranslatableComponent("screen.ate.lift_arrival_sound_player.title"));
        this.pos = pos;
    }

    @Override
    protected void init() {
        super.init();

        if (minecraft != null && minecraft.level != null) {
            BlockEntity entity = minecraft.level.getBlockEntity(pos);
            if (entity instanceof LiftArrivalSoundPlayerEntity tile) {
                currentSoundIndex = tile.getSoundIndex();
            }
        }

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        int buttonWidth = 25;
        int inputWidth = 50;
        int spacing = 10;

        int totalWidth = buttonWidth * 2 + inputWidth + spacing * 2;
        int startX = centerX - totalWidth / 2;

        minusButton = new Button(
                startX,
                centerY - 30,
                buttonWidth, 20,
                new TextComponent("-"),
                button -> decrementSoundIndex()
        );
        addRenderableWidget(minusButton);

        soundIndexInput = new EditBox(
                this.font,
                startX + buttonWidth + spacing,
                centerY - 30,
                inputWidth, 20,
                new TranslatableComponent("screen.ate.lift_arrival_sound_player.input_label")
        );
        soundIndexInput.setMaxLength(2);
        soundIndexInput.setFilter(s -> {
            if (s.isEmpty()) return true;
            try {
                int value = Integer.parseInt(s);
                return value >= 1 && value <= 10;
            } catch (NumberFormatException e) {
                return false;
            }
        });
        soundIndexInput.setValue(String.valueOf(currentSoundIndex));
        soundIndexInput.setResponder(text -> updateButtonsState());
        addRenderableWidget(soundIndexInput);

        plusButton = new Button(
                startX + buttonWidth + spacing + inputWidth + spacing,
                centerY - 30,
                buttonWidth, 20,
                new TextComponent("+"),
                button -> incrementSoundIndex()
        );
        addRenderableWidget(plusButton);

        updateButtonsState();

        Button previewButton = new Button(
                centerX - 105,
                centerY + 10,
                100, 20,
                new TranslatableComponent("screen.ate.lift_arrival_sound_player.preview"),
                button -> previewSound()
        );
        addRenderableWidget(previewButton);

        Button confirmButton = new Button(
                centerX + 5,
                centerY + 10,
                100, 20,
                new TranslatableComponent("screen.ate.lift_arrival_sound_player.confirm"),
                button -> saveAndClose()
        );
        addRenderableWidget(confirmButton);
    }

    private void decrementSoundIndex() {
        try {
            int currentValue = Integer.parseInt(soundIndexInput.getValue());
            if (currentValue > 1) {
                soundIndexInput.setValue(String.valueOf(currentValue - 1));
                updateButtonsState();
            }
        } catch (NumberFormatException e) {
            soundIndexInput.setValue("1");
            updateButtonsState();
        }
    }

    private void incrementSoundIndex() {
        try {
            int currentValue = Integer.parseInt(soundIndexInput.getValue());
            if (currentValue < 10) {
                soundIndexInput.setValue(String.valueOf(currentValue + 1));
                updateButtonsState();
            }
        } catch (NumberFormatException e) {
            soundIndexInput.setValue("1");
            updateButtonsState();
        }
    }

    private void updateButtonsState() {
        try {
            int currentValue = Integer.parseInt(soundIndexInput.getValue());
            minusButton.active = currentValue > 1;
            plusButton.active = currentValue < 10;
        } catch (NumberFormatException e) {
            minusButton.active = false;
            plusButton.active = false;
        }
    }

    private void previewSound() {
        try {
            int soundIndex = Integer.parseInt(soundIndexInput.getValue());
            if (soundIndex >= 1 && soundIndex <= 10) {
                Minecraft.getInstance().getSoundManager().play(
                        SimpleSoundInstance.forUI(SOUNDS[soundIndex - 1], 1.0F));
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private void saveAndClose() {
        try {
            int soundIndex = Integer.parseInt(soundIndexInput.getValue());
            if (soundIndex >= 1 && soundIndex <= 10) {
                SetSoundIndexPacket.send(pos, soundIndex);
            }
        } catch (NumberFormatException e) {
            System.out.println("无效声音索引: " + soundIndexInput.getValue());
        }
        this.onClose();
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);

        drawCenteredString(
                poseStack,
                this.font,
                this.title,
                this.width / 2,
                40,
                0xFFFFFF
        );

        drawString(
                poseStack,
                this.font,
                new TranslatableComponent("screen.ate.lift_arrival_sound_player.desc"),
                this.width / 2 - 100,
                this.height / 2 - 40,
                0xAAAAAA
        );
    }
}