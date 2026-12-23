package com.samy0f.createbetterfilters.client;

import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsScreen;
import net.minecraft.core.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

public class ClipboardValueSettingsScreen extends ValueSettingsScreen {
    private final Consumer<ValueSettings> onConfirm;
    private final Runnable onCancel;

    // The position and net id are only used by the block packet that saveAndClose no longer sends.
    public ClipboardValueSettingsScreen(ValueSettingsBoard board, ValueSettings current,
                                        Consumer<ValueSettings> onConfirm, Runnable onCancel) {
        super(BlockPos.ZERO, board, current, settings -> {}, 0);
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
    }

    // Create confirms only when the use key is released, but the panel opens this screen with a left click.
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            saveAndClose(mouseX, mouseY);
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    protected void saveAndClose(double mouseX, double mouseY) {
        onConfirm.accept(getClosestCoordinate((int) mouseX, (int) mouseY));
    }

    @Override
    public void onClose() {
        onCancel.run();
    }
}
