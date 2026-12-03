package net.xivenestriealsilver.call_of_gaia.soul_gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingData;
import net.xivenestriealsilver.call_of_gaia.attachment.CastingType;
import net.xivenestriealsilver.call_of_gaia.attachment.ModAttachments;
import net.xivenestriealsilver.call_of_gaia.keymapping.ModKeyMappings;
import net.xivenestriealsilver.call_of_gaia.magic.AbstractSpell;
import net.xivenestriealsilver.call_of_gaia.magic.ModSpells;
import net.xivenestriealsilver.call_of_gaia.network.CastSpellPayload;
import net.xivenestriealsilver.call_of_gaia.network.SetSpellDefaultPayload;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Optional;

public class SpellWheelScreen extends Screen {
    private static final double DEADZONE_RADIUS = 28.0;
    private static final double INNER_RING_OUTER_EDGE = 72.0;
    private static final double SPELL_LABEL_RADIUS = 50.0;
    private static final double OUTER_RING_THICKNESS = 18.0;

    private final boolean isHoldMode;
    private final List<ResourceLocation> availableSpells;
    private final CastingType[] castingTypes = CastingType.values();

    private int selectedSpellIndex = -1;
    private int selectedTypeIndex = -1;

    private boolean spellLocked = false;
    private boolean typeLocked = false;

    public SpellWheelScreen(boolean isHoldMode, List<ResourceLocation> availableSpells) {
        super(Component.literal("Spell Wheel"));
        this.isHoldMode = isHoldMode;
        this.availableSpells = availableSpells;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        updateSelection(mouseX, mouseY, centerX, centerY, false);

        // 1. Draw Subtle Concentric Ring Outlines
        drawCircleOutline(graphics, centerX, centerY, (float) DEADZONE_RADIUS, 0x55FFFFFF);
        drawCircleOutline(graphics, centerX, centerY, (float) INNER_RING_OUTER_EDGE, 0x77FFFFFF);

        for (int layer = 0; layer < castingTypes.length; layer++) {
            boolean isOvertake = (castingTypes[layer] == CastingType.OVERTAKING_INCANTATION);
            if (selectedSpellIndex == -1 && !isOvertake) continue;

            float outerRadius = (float) (INNER_RING_OUTER_EDGE + (layer + 1) * OUTER_RING_THICKNESS);
            int ringColor = (layer == selectedTypeIndex) ? 0xAA55FFFF : 0x33FFFFFF;
            drawCircleOutline(graphics, centerX, centerY, outerRadius, ringColor);
        }

        // 2. Render Inner Ring (Spells)
        int spellCount = availableSpells.size();
        for (int i = 0; i < spellCount; i++) {
            double angle = getSpellAngle(i, spellCount);
            int x = centerX + (int) (Math.cos(angle) * SPELL_LABEL_RADIUS);
            int y = centerY + (int) (Math.sin(angle) * SPELL_LABEL_RADIUS);

            int color = (i == selectedSpellIndex)
                    ? (spellLocked ? 0xFFAA00 : 0xFFFF55)
                    : 0xFFFFFF;
            graphics.drawCenteredString(this.font, availableSpells.get(i).getPath(), x, y - 4, color);
        }

        // 3. Render Outer Concentric Layers (CastingTypes)
        double spokeAngle = (selectedSpellIndex >= 0 && selectedSpellIndex < spellCount)
                ? getSpellAngle(selectedSpellIndex, spellCount)
                : -Math.PI / 2;

        CastingData clientData = (this.minecraft != null && this.minecraft.player != null)
                ? this.minecraft.player.getData(ModAttachments.CASTING_DATA)
                : CastingData.DEFAULT;

        CastingType savedDefaultForSelected = (selectedSpellIndex >= 0 && selectedSpellIndex < spellCount)
                ? clientData.getDefaultForSpell(availableSpells.get(selectedSpellIndex))
                : null;

        for (int layer = 0; layer < castingTypes.length; layer++) {
            CastingType type = castingTypes[layer];
            boolean isOvertake = (type == CastingType.OVERTAKING_INCANTATION);
            if (selectedSpellIndex == -1 && !isOvertake) continue;

            double layerRadius = INNER_RING_OUTER_EDGE + (layer + 0.5) * OUTER_RING_THICKNESS;
            int x = centerX + (int) (Math.cos(spokeAngle) * layerRadius);
            int y = centerY + (int) (Math.sin(spokeAngle) * layerRadius);

            int color = (layer == selectedTypeIndex)
                    ? (typeLocked ? 0x00AAAA : 0x55FFFF)
                    : 0xCCCCCC;

            String label = formatCastingTypeName(type);
            if (type == savedDefaultForSelected) {
                label = "* " + label + " *"; // Marks the player's saved default!
            }
            graphics.drawCenteredString(this.font, label, x, y - 4, color);
        }

        // 4. Center Live Stat Preview
        renderCenterStats(graphics, centerX, centerY, clientData);
    }

    private void renderCenterStats(GuiGraphics graphics, int centerX, int centerY, CastingData data) {
        if (isOvertakeSelected()) {
            graphics.drawCenteredString(this.font, "Overtake", centerX, centerY - 4, 0xFF55FF);
            return;
        }

        if (selectedSpellIndex >= 0 && selectedSpellIndex < availableSpells.size()) {
            ResourceLocation spellId = availableSpells.get(selectedSpellIndex);
            AbstractSpell spell = ModSpells.SPELL_REGISTRY.get(spellId);

            CastingType effectiveType = (selectedTypeIndex >= 0)
                    ? castingTypes[selectedTypeIndex]
                    : data.getDefaultForSpell(spellId);

            String title = spellId.getPath() + " [" + formatCastingTypeName(effectiveType) + "]";
            graphics.drawCenteredString(this.font, title, centerX, centerY - 12, 0x55FF55);

            if (spell != null) {
                int mana = spell.getModifiedManaCost(effectiveType);
                float seconds = spell.getModifiedCastTime(effectiveType) / 20.0f;
                float dmg = spell.getModifiedDamage(effectiveType);

                String stats = String.format("%d MP | %.1fs | %.1f Dmg", mana, seconds, dmg);
                graphics.drawCenteredString(this.font, stats, centerX, centerY + 2, 0xDDDDDD);
            }
        } else {
            graphics.drawCenteredString(this.font, "Cancel", centerX, centerY - 4, 0x777777);
        }
    }

    private void drawCircleOutline(GuiGraphics graphics, int centerX, int centerY, float radius, int argbColor) {
        float a = ((argbColor >> 24) & 0xFF) / 255.0f;
        float r = ((argbColor >> 16) & 0xFF) / 255.0f;
        float g = ((argbColor >> 8) & 0xFF) / 255.0f;
        float b = (argbColor & 0xFF) / 255.0f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        int segments = 64;
        for (int i = 0; i <= segments; i++) {
            double theta = (2.0 * Math.PI * i) / segments;
            float x = centerX + (float) (Math.cos(theta) * radius);
            float y = centerY + (float) (Math.sin(theta) * radius);
            buffer.addVertex(matrix, x, y, 0).setColor(r, g, b, a);
        }

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // Left-click locks selection
            updateSelection((int) mouseX, (int) mouseY, this.width / 2, this.height / 2, true);
            return true;
        }
        if (button == 1) { // Right-click saves the selected CastingType as default for the selected spell
            if (selectedSpellIndex >= 0 && selectedSpellIndex < availableSpells.size()
                    && selectedTypeIndex >= 0 && selectedTypeIndex < castingTypes.length) {
                CastingType chosenType = castingTypes[selectedTypeIndex];
                if (chosenType != CastingType.OVERTAKING_INCANTATION) {
                    ResourceLocation spellId = availableSpells.get(selectedSpellIndex);
                    PacketDistributor.sendToServer(new SetSpellDefaultPayload(spellId, chosenType));

                    // Optimistically update client attachment so the '*' marker appears immediately
                    if (this.minecraft != null && this.minecraft.player != null) {
                        CastingData current = this.minecraft.player.getData(ModAttachments.CASTING_DATA);
                        this.minecraft.player.setData(ModAttachments.CASTING_DATA, current.withSpellDefault(spellId, chosenType));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // ... keep updateSelection, getSpellAngle, isOvertakeSelected, getSliceIndex, formatCastingTypeName, confirmAndClose, keyPressed, keyReleased identical to before


    private void updateSelection(int mouseX, int mouseY, int centerX, int centerY, boolean isClick) {
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distance = Math.hypot(dx, dy);

        // 1. Center Deadzone
        if (distance < DEADZONE_RADIUS) {
            if (isClick) {
                selectedSpellIndex = -1;
                selectedTypeIndex = -1;
                spellLocked = false;
                typeLocked = false;
            } else {
                if (!spellLocked) selectedSpellIndex = -1;
                if (!typeLocked) selectedTypeIndex = -1;
            }
            return;
        }

        double angle = Math.atan2(dy, dx) + (Math.PI / 2);
        if (angle < 0) angle += 2 * Math.PI;

        // 2. Inner Ring (Spells)
        if (distance <= INNER_RING_OUTER_EDGE) {
            if (!availableSpells.isEmpty() && (isClick || !spellLocked)) {
                selectedSpellIndex = getSliceIndex(angle, availableSpells.size());
                if (isClick) {
                    spellLocked = true;
                }
                if (!typeLocked) {
                    selectedTypeIndex = -1;
                }
            }
            return;
        }

        // 3. Concentric Outer Rings (2nd, 3rd, 4th... layers based on radial distance!)
        if (isClick || !typeLocked) {
            int layerIndex = (int) ((distance - INNER_RING_OUTER_EDGE) / OUTER_RING_THICKNESS);
            // Clamp to outermost layer if mouse moves past the edge of the screen
            layerIndex = Math.min(layerIndex, castingTypes.length - 1);

            CastingType hoveredType = castingTypes[layerIndex];

            if (hoveredType == CastingType.OVERTAKING_INCANTATION) {
                // Overtaking works whether or not a spell is selected
                selectedSpellIndex = -1;
                spellLocked = false;
                selectedTypeIndex = layerIndex;
                if (isClick) {
                    typeLocked = true;
                }
            } else if (selectedSpellIndex != -1) {
                // Any other CastingType applies to the currently hovered/locked spell
                selectedTypeIndex = layerIndex;
                if (isClick) {
                    typeLocked = true;
                }
            }
        }
    }

    private double getSpellAngle(int index, int count) {
        return (2 * Math.PI * index / count) - (Math.PI / 2);
    }

    private boolean isOvertakeSelected() {
        return selectedTypeIndex >= 0
                && selectedTypeIndex < castingTypes.length
                && castingTypes[selectedTypeIndex] == CastingType.OVERTAKING_INCANTATION;
    }

    private int getSliceIndex(double angle, int sliceCount) {
        double sliceSize = (2 * Math.PI) / sliceCount;
        double shiftedAngle = (angle + sliceSize / 2.0) % (2 * Math.PI);
        return (int) (shiftedAngle / sliceSize);
    }

    private String formatCastingTypeName(CastingType type) {
        String raw = type.name().replace("_INCANTATION", "").replace("MAGIC_CIRCLE_", "MC ");
        return raw.charAt(0) + raw.substring(1).toLowerCase().replace('_', ' ');
    }

    private void confirmAndClose() {
        if (isOvertakeSelected()) {
            PacketDistributor.sendToServer(new CastSpellPayload(
                    Optional.empty(),
                    Optional.of(CastingType.OVERTAKING_INCANTATION)
            ));
        } else if (selectedSpellIndex >= 0 && selectedSpellIndex < availableSpells.size()) {
            ResourceLocation chosenSpell = availableSpells.get(selectedSpellIndex);
            Optional<CastingType> chosenType = (selectedTypeIndex >= 0 && selectedTypeIndex < castingTypes.length)
                    ? Optional.of(castingTypes[selectedTypeIndex])
                    : Optional.empty();

            PacketDistributor.sendToServer(new CastSpellPayload(Optional.of(chosenSpell), chosenType));
        }
        this.onClose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isHoldMode && keyCode == ModKeyMappings.OPEN_SPELL_WHEEL_TOGGLE.get().getKey().getValue()) {
            confirmAndClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (isHoldMode && keyCode == ModKeyMappings.OPEN_SPELL_WHEEL_HOLD.get().getKey().getValue()) {
            confirmAndClose();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }
}
