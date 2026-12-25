package com.andrewparry.seamlessworldwrap.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import com.andrewparry.seamlessworldwrap.SeamlessWorldWrap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** "World Wrap" tab on the Create World screen: a column each for the Overworld, the Nether and the End. */
public class WorldWrapTab extends GridLayoutTab {

    private static final int COLUMNS = 3;
    private static final int COLUMN_SPACING = 10;
    /** Column width; narrower when the window is too small for three of these. */
    private static final int WIDGET_WIDTH = 140;
    private static final ResourceLocation ICON = SeamlessWorldWrap.id("textures/gui/icon.png");
    /** World sizes offered, in chunks. */
    private static final int[] SIZES = {1, 2, 4, 8, 16, 32, 48, 64, 96, 128, 192, 256, 384, 512, 1024, 2048};

    private final List<AbstractWidget> endCustomWidgets = new ArrayList<>();
    private final List<AbstractWidget> columnWidgets = new ArrayList<>();
    private final MultiLineTextWidget note;
    private final WorldWrapDraft draft = WorldWrapDraft.current();
    private CycleButton<Boolean> endEastWest;
    private CycleButton<Boolean> endNorthSouth;
    private SizeSlider endWidth;
    private SizeSlider endLength;
    private SizeSlider netherWidth;
    private SizeSlider netherLength;

    public WorldWrapTab() {
        super(Component.translatable("seamless_world_wrap.tab.title"));
        Font font = Minecraft.getInstance().font;
        GridLayout.RowHelper rows = layout.columnSpacing(COLUMN_SPACING).rowSpacing(4).createRowHelper(COLUMNS);

        // Pixel-art icon, drawn at its native 32 px so it stays crisp.
        rows.addChild(ImageWidget.texture(32, 32, ICON, 32, 32), COLUMNS, rows.newCellSettings().alignHorizontallyCenter());

        rows.addChild(new StringWidget(Component.translatable("seamless_world_wrap.overworld"), font));
        rows.addChild(new StringWidget(Component.translatable("seamless_world_wrap.nether"), font));
        rows.addChild(new StringWidget(Component.translatable("seamless_world_wrap.end"), font));

        // Row: east-west | Nether size mode | End mode
        rows.addChild(column(toggle("seamless_world_wrap.east_west", draft.overworld.wrapsX, v -> {
            draft.overworld.wrapsX = v;
            followOverworld();
        })));
        rows.addChild(column(CycleButton.<WorldWrapDraft.NetherMode>builder(WorldWrapDraft.NetherMode::label)
                .withValues(WorldWrapDraft.NetherMode.values())
                .withInitialValue(draft.netherMode)
                .create(0, 0, WIDGET_WIDTH, 20, Component.translatable("seamless_world_wrap.nether_mode"), (button, mode) -> {
                    draft.netherMode = mode;
                    updateNetherWidgets();
                })));
        rows.addChild(column(CycleButton.<WorldWrapDraft.EndMode>builder(WorldWrapDraft.EndMode::label)
                .withValues(WorldWrapDraft.EndMode.values())
                .withInitialValue(draft.endMode)
                .displayOnlyValue()
                .create(0, 0, WIDGET_WIDTH, 20, Component.translatable("seamless_world_wrap.end_mode"), (button, mode) -> {
                    draft.endMode = mode;
                    updateEndWidgets();
                })));

        // Row: north-south | Nether width | End east-west
        rows.addChild(column(toggle("seamless_world_wrap.north_south", draft.overworld.wrapsZ, v -> {
            draft.overworld.wrapsZ = v;
            followOverworld();
        })));
        netherWidth = rows.addChild(column(new SizeSlider("seamless_world_wrap.width", draft.netherWidthChunks, v -> draft.netherWidthChunks = v)));
        endEastWest = rows.addChild(endWidget(toggle("seamless_world_wrap.east_west", draft.end.wrapsX, v -> draft.end.wrapsX = v)));

        // Row: width | Nether length | End north-south
        rows.addChild(column(new SizeSlider("seamless_world_wrap.width", draft.overworld.widthChunks, v -> {
            draft.overworld.widthChunks = v;
            followOverworld();
        })));
        netherLength = rows.addChild(column(new SizeSlider("seamless_world_wrap.length", draft.netherLengthChunks, v -> draft.netherLengthChunks = v)));
        endNorthSouth = rows.addChild(endWidget(toggle("seamless_world_wrap.north_south", draft.end.wrapsZ, v -> draft.end.wrapsZ = v)));

        // Row: length | (empty) | End width
        rows.addChild(column(new SizeSlider("seamless_world_wrap.length", draft.overworld.lengthChunks, v -> {
            draft.overworld.lengthChunks = v;
            followOverworld();
        })));
        rows.addChild(SpacerElement.height(20));
        endWidth = rows.addChild(endWidget(new SizeSlider("seamless_world_wrap.width", draft.end.widthChunks, v -> draft.end.widthChunks = v)));

        // Row: start in a forest | (empty) | End length
        rows.addChild(column(toggle("seamless_world_wrap.start_in_forest", draft.startInForest, v -> draft.startInForest = v)));
        rows.addChild(SpacerElement.height(20));
        endLength = rows.addChild(endWidget(new SizeSlider("seamless_world_wrap.length", draft.end.lengthChunks, v -> draft.end.lengthChunks = v)));

        note = new MultiLineTextWidget(Component.translatable("seamless_world_wrap.note"), font);
        note.setMaxWidth(totalWidth(WIDGET_WIDTH));
        note.setCentered(true);
        rows.addChild(note, COLUMNS, rows.newCellSettings().alignHorizontallyCenter());

        updateNetherWidgets();
        updateEndWidgets();
    }

    private static int totalWidth(int columnWidth) {
        return columnWidth * COLUMNS + COLUMN_SPACING * (COLUMNS - 1);
    }

    /** Fits the columns to the window: the smallest one Minecraft allows is only 320 wide. */
    @Override
    public void doLayout(ScreenRectangle area) {
        int width = Math.min(WIDGET_WIDTH, (area.width() - COLUMN_SPACING * (COLUMNS + 1)) / COLUMNS);
        for (AbstractWidget widget : columnWidgets) {
            widget.setWidth(width);
        }
        note.setMaxWidth(totalWidth(width));
        super.doLayout(area);
    }

    private <W extends AbstractWidget> W column(W widget) {
        columnWidgets.add(widget);
        return widget;
    }

    /** The Nether's size can only be changed when it's set to Custom. */
    private void updateNetherWidgets() {
        boolean custom = draft.netherMode == WorldWrapDraft.NetherMode.CUSTOM;
        netherWidth.setAuto(custom ? null : "seamless_world_wrap.width_auto");
        netherLength.setAuto(custom ? null : "seamless_world_wrap.length_auto");
    }

    private static CycleButton<Boolean> toggle(String key, boolean initial, java.util.function.Consumer<Boolean> onChange) {
        return CycleButton.onOffBuilder(initial)
                .create(0, 0, WIDGET_WIDTH, 20, Component.translatable(key), (button, value) -> onChange.accept(value));
    }

    private <W extends AbstractWidget> W endWidget(W widget) {
        endCustomWidgets.add(widget);
        return column(widget);
    }

    /** End settings can only be changed when the End has its own settings; otherwise they mirror the Overworld. */
    private void updateEndWidgets() {
        boolean custom = draft.endMode == WorldWrapDraft.EndMode.CUSTOM;
        for (AbstractWidget widget : endCustomWidgets) {
            widget.active = custom;
        }
        followOverworld();
    }

    /** While the End is "Same as Overworld", show (and keep) the Overworld's values in its controls. */
    private void followOverworld() {
        if (draft.endMode != WorldWrapDraft.EndMode.SAME || endEastWest == null || endLength == null) {
            return;
        }
        draft.end.wrapsX = draft.overworld.wrapsX;
        draft.end.wrapsZ = draft.overworld.wrapsZ;
        draft.end.widthChunks = draft.overworld.widthChunks;
        draft.end.lengthChunks = draft.overworld.lengthChunks;
        endEastWest.setValue(draft.end.wrapsX);
        endNorthSouth.setValue(draft.end.wrapsZ);
        endWidth.setChunks(draft.end.widthChunks);
        endLength.setChunks(draft.end.lengthChunks);
    }

    /** A slider that snaps to the offered world sizes, in chunks. */
    private static final class SizeSlider extends AbstractSliderButton {
        private final String key;
        private final IntConsumer onChange;
        /** Text shown instead of a size while the size is worked out for the player; null if they pick it. */
        @Nullable
        private String autoKey;

        SizeSlider(String key, int initialChunks, IntConsumer onChange) {
            super(0, 0, WIDGET_WIDTH, 20, Component.empty(), indexOf(initialChunks) / (double) (SIZES.length - 1));
            this.key = key;
            this.onChange = onChange;
            updateMessage();
        }

        private static int indexOf(int chunks) {
            for (int i = 0; i < SIZES.length; i++) {
                if (SIZES[i] >= chunks) {
                    return i;
                }
            }
            return SIZES.length - 1;
        }

        void setChunks(int chunks) {
            value = indexOf(chunks) / (double) (SIZES.length - 1);
            updateMessage();
        }

        void setAuto(@Nullable String autoKey) {
            this.autoKey = autoKey;
            active = autoKey == null;
            updateMessage();
        }

        private int chunks() {
            return SIZES[Mth.clamp((int) Math.round(value * (SIZES.length - 1)), 0, SIZES.length - 1)];
        }

        @Override
        protected void updateMessage() {
            setMessage(autoKey != null
                    ? Component.translatable(autoKey)
                    : Component.translatable(key, String.format("%,d", chunks())));
        }

        @Override
        protected void applyValue() {
            onChange.accept(chunks());
        }
    }
}
