package net.xivenestriealsilver.call_of_gaia.item.custom.tarot_cards;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public abstract class AbstractTarotCardItem extends Item implements ICurioItem {

    // No Tarot card equipped
    public static final int NONE = -1;

    public static final int THE_FOOL = 0;
    public static final int THE_MAGICIAN = 1;
    public static final int THE_HIGH_PRIESTESS = 2;
    public static final int THE_EMPRESS = 3;
    public static final int THE_EMPEROR = 4;
    public static final int THE_HIEROPHANT = 5;
    public static final int THE_LOVERS = 6;
    public static final int THE_CHARIOT = 7;
    public static final int STRENGTH = 8;
    public static final int THE_HERMIT = 9;
    public static final int WHEEL_OF_FORTUNE = 10;
    public static final int JUSTICE = 11;
    public static final int THE_HANGED_MAN = 12;
    public static final int DEATH = 13;
    public static final int TEMPERANCE = 14;
    public static final int THE_DEVIL = 15;
    public static final int THE_TOWER = 16;
    public static final int THE_STAR = 17;
    public static final int THE_MOON = 18;
    public static final int THE_SUN = 19;
    public static final int JUDGEMENT = 20;
    public static final int THE_WORLD = 21;

    private final int cardId;

    public AbstractTarotCardItem(Properties properties, int cardId) {
        super(properties);
        this.cardId = cardId;
    }

    public int getCardId() {
        return this.cardId;
    }

    /**
     * Checks the entity's Curios inventory for any equipped Tarot card.
     *
     * @return The Major Arcana ID (0 - 21), or -1 (NONE) if no Tarot card is equipped.
     */
    public static int getEquippedCardId(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.findFirstCurio(stack -> stack.getItem() instanceof AbstractTarotCardItem))
                .map(slotResult -> ((AbstractTarotCardItem) slotResult.stack().getItem()).getCardId())
                .orElse(NONE);
    }


}
