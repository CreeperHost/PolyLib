package net.creeperhost.polylib.client.modulargui;

import net.creeperhost.polylib.client.modulargui.elements.GuiElement;
import net.creeperhost.polylib.client.modulargui.lib.GuiRender;
import net.creeperhost.polylib.client.modulargui.lib.container.ContainerGuiProvider;
import net.creeperhost.polylib.client.modulargui.lib.container.ContainerScreenAccess;
import net.creeperhost.polylib.client.modulargui.lib.geometry.GeoParam;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * Container screen implementation for {@link ModularGui}.
 * <p>
 * Created by brandon3055 on 08/09/2023
 */
public class ModularGuiContainer<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> implements ContainerScreenAccess<T> {

    public final ModularGui modularGui;
    public ModularGuiContainer(T containerMenu, Inventory inventory, ContainerGuiProvider<T> provider) {
        super(containerMenu, inventory, Component.empty());
        provider.setMenuAccess(this);
        this.modularGui = new ModularGui(provider);
        this.modularGui.setScreen(this);
        renderables.add(this::renderModularGui);
    }

    @Override
    protected void clearWidgets() {
        super.clearWidgets();
        renderables.add(this::renderModularGui);
    }

    public ModularGui getModularGui() {
        return modularGui;
    }

    @NotNull
    @Override
    public Component getTitle() {
        return modularGui.getGuiTitle();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return modularGui.closeOnEscape();
    }

    @Override
    protected void init() {
        modularGui.onScreenInit(minecraft, font, width, height);
        updateSlotWidgets();
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : menu.slots) {
            widgets.add(new SlotWidget(slot, minecraft, imageWidth, leftPos, topPos, SlotWidget.defaultTooltip(minecraft)) {
                @Override
                public int getX() { return slot.x + leftPos - 1; }

                @Override
                public int getY() { return slot.y + topPos - 1; }

                @Override
                public boolean isMouseOver(double mouseX, double mouseY) {
                    GuiElement<?> handler = modularGui.getSlotHandler(slot);
                    return super.isMouseOver(mouseX, mouseY) && (handler == null ||
                            handler.isEnabled() && handler.isMouseOver() && !handler.blockMouseOver(handler, mouseX, mouseY));
                }

                @Override
                protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
                    if (modularGui.vanillaSlotRendering()) super.extractWidgetRenderState(graphics);
                }

                @Override
                protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
                    if (modularGui.vanillaSlotRendering()) super.extractTooltipForNextRenderPass(graphics);
                }
            });
        }
        setSlotWidgets(widgets);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        modularGui.onScreenInit(minecraft, font, width, height);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float partialTicks = graphics.partialTicks();
        GuiElement<?> root = modularGui.getRoot();
        topPos = (int) root.getValue(GeoParam.TOP);
        leftPos = (int) root.getValue(GeoParam.LEFT);
        imageWidth = (int) root.getValue(GeoParam.WIDTH);
        imageHeight = (int) root.getValue(GeoParam.HEIGHT);

        super.extractRenderState(graphics);

        GuiRender render = new GuiRender(graphics);
        if (!handleFloatingItemRender(render, mouseX, mouseY) && !renderHoveredStackToolTip(render, mouseX, mouseY)) {
            modularGui.renderOverlay(render, partialTicks);
        }
    }

    private void renderModularGui(GuiGraphicsExtractor graphics) {
        modularGui.render(new GuiRender(graphics), graphics.partialTicks());
    }


    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        if (modularGui.renderBackground()) {
            super.extractBackground(guiGraphics);
        }
    }

    protected boolean handleFloatingItemRender(GuiRender render, int mouseX, int mouseY) {
        if (modularGui.vanillaSlotRendering()) return false;
        boolean ret = false;

        ItemStack stack = menu.getCarried();
        if (!stack.isEmpty()) {
            String countOverride = null;
            if (isQuickCrafting && quickCraftSlots.size() > 1) {
                stack = stack.copyWithCount(this.quickCraftingRemainder);
                if (stack.isEmpty()) {
                    countOverride = ChatFormatting.YELLOW + "0";
                }
            }
            renderFloatingItem(render, stack, mouseX - 8, mouseY - 8, countOverride);
            ret = true;
        }

        return ret;
    }

    protected boolean renderHoveredStackToolTip(GuiRender guiGraphics, int mouseX, int mouseY) {
        SlotWidget hoveredWidget = getHoveredSlot();
        Slot hoveredSlot = hoveredWidget == null ? null : hoveredWidget.slot();
        if (this.menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.hasItem()) {
            GuiElement<?> handler = modularGui.getSlotHandler(hoveredSlot);
            if (handler != null && (handler.blockMouseOver(handler, mouseX, mouseY) || !handler.isMouseOver())) {
                return false;
            }
            ItemStack itemStack = hoveredSlot.getItem();
            guiGraphics.toolTipWithImage(Screen.getTooltipFromItem(minecraft, itemStack), itemStack.getTooltipImage(), itemStack, mouseX, mouseY, 0xf0100010, 0xf0100010, 0x505000ff, 0x5028007f);
            return true;
        }
        return false;
    }

    @Override
    protected void containerTick() {
        modularGui.tick();
    }

    @Override
    public void removed() {
        super.removed();
        modularGui.onGuiClose();
    }

    //=== Input Pass-though ===//

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        modularGui.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean bl) {
        return modularGui.mouseClicked(mouseButtonEvent, bl) || super.mouseClicked(mouseButtonEvent, bl);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        return modularGui.mouseReleased(mouseButtonEvent) || super.mouseReleased(mouseButtonEvent);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return modularGui.mouseScrolled(mouseX, mouseY, scrollX, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        return modularGui.keyPressed(keyEvent) || super.keyPressed(keyEvent);
    }

    @Override
    public boolean keyReleased(KeyEvent keyEvent) {
        return modularGui.keyReleased(keyEvent) || super.keyReleased(keyEvent);
    }

    @Override
    public boolean charTyped(CharacterEvent characterEvent) {
        return modularGui.charTyped(characterEvent) || super.charTyped(characterEvent);
    }

    //=== AbstractContainerMenu Overrides ===//

    @Override
    protected void extractMenuBackground(GuiGraphicsExtractor graphics, int x, int y, int width, int height)
    {

    }


    //TODO
//    @Override
//    protected void renderBg(GuiGraphics guiGraphics, float f, int i, int j) {
//    }
//
//    @Override
//    public void renderSlot(GuiGraphics guiGraphics, Slot slot, int i, int j) {
//        if (modularGui.vanillaSlotRendering()) {
//            super.renderSlot(guiGraphics, slot, i, j);
//        } else {
//            renderingSlots = true;
//        }
//    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor guiGraphics) {
        super.extractSlots(guiGraphics);
    }

    //Modular gui friendly version of the slot render
    @Override
    public void renderSlot(GuiRender render, Slot slot) {
        if (modularGui.vanillaSlotRendering()) return;
        int slotX = slot.x + leftPos;
        int slotY = slot.y + topPos;
        ItemStack slotStack = slot.getItem();
        boolean dragingToSlot = false;

        ItemStack carriedStack = this.menu.getCarried();
        String countString = null;
        if (this.isQuickCrafting && this.quickCraftSlots.stream().anyMatch(widget -> widget.slot() == slot) && !carriedStack.isEmpty()) {
            if (this.quickCraftSlots.size() == 1) {
                return;
            }

            if (AbstractContainerMenu.canItemQuickReplace(slot, carriedStack, true) && this.menu.canDragTo(slot)) {
                dragingToSlot = true;
                int k = Math.min(carriedStack.getMaxStackSize(), slot.getMaxStackSize(carriedStack));
                int l = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount();
                int m = AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots.size(), this.quickCraftingType, carriedStack) + l;
                if (m > k) {
                    m = k;
                    countString = ChatFormatting.YELLOW.toString() + k;
                }

                slotStack = carriedStack.copyWithCount(m);
            } else {
                this.quickCraftSlots.removeIf(widget -> widget.slot() == slot);
                this.recalculateQuickCraftRemaining();
            }
        }

        if (dragingToSlot) {
            //Highlights slots when doing a drag place operation.
            render.fill(slotX, slotY, slotX + 16, slotY + 16, 0x80ffffff);
        }
        render.renderItem(slotStack, slotX, slotY, 16, slot.x + (slot.y * this.imageWidth)); //TODO May want a random that does not change if the slot is moved.
        render.renderItemDecorations(slotStack, slotX, slotY, countString);
    }

    //TODO
//    @Override
//    public boolean isHovering(Slot pSlot, double pMouseX, double pMouseY) {
//        boolean ret = super.isHovering(pSlot, pMouseX, pMouseY);
//        //Override the isHovering check before renderSlotHighlight is called.
//        if (ret && renderingSlots && pSlot.isActive()) {
//            //This breaks the default hoveredSlot assignment, so we need to handle that here.
//            hoveredSlot = pSlot;
//            return false;
//        }
//        return ret;
//    }

    @Override //Disable vanilla title and inventory name rendering
    protected void extractLabels(GuiGraphicsExtractor guiGraphics) {

    }

    @Override
    public void extractCarriedItem(GuiGraphicsExtractor graphics) {
        if (modularGui.vanillaSlotRendering()) super.extractCarriedItem(graphics);
    }


    public void renderFloatingItem(GuiRender render, ItemStack itemStack, int x, int y, String string) {
        render.renderItem(itemStack, x, y);
        render.renderItemDecorations(itemStack, x, y, string);
    }

    @Override
    protected void slotClicked(SlotWidget widget, int i, int j, ContainerInput clickType) {
        Slot slot = widget == null ? null : widget.slot();
        if (slot != null) {
            GuiElement<?> handler = modularGui.getSlotHandler(slot);
            if (handler != null && !handler.isEnabled()) return;
        }
        super.slotClicked(widget, i, j, clickType);
    }

    //TODO
//    @Override
//    public void renderSlotHighlightBack(GuiGraphics guiGraphics) {
//        if (modularGui.vanillaSlotRendering()) {
//            super.renderSlotHighlightBack(guiGraphics);
//        }
//    }
//
//    @Override
//    public void renderSlotHighlightFront(GuiGraphics guiGraphics) {
//        if (modularGui.vanillaSlotRendering()) {
//            super.renderSlotHighlightFront(guiGraphics);
//        }
//        renderingSlots = false;
//    }
}
