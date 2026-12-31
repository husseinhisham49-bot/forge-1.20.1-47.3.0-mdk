package net.ScarlJones.tutorialmod;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShieldItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(TutorialMod.MOD_ID)
public class TutorialMod {
    public static final String MOD_ID = "tutorialmod";

    public TutorialMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    // 1. منع لمس الشاشة أو الكليك يمين من بدء استخدام الشيلد
    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (event.getItemStack().getItem() instanceof ShieldItem && !player.isCrouching()) {
            event.setCanceled(true);
        }
    }

    // 2. الحاجز الحاسم: إلغاء أي محاولة لرفع الشيلد من أي مصدر إذا لم يكن اللاعب ضاغطاً Shift
    @SubscribeEvent
    public void onStartUsingItem(LivingEntityUseItemEvent.Start event) {
        if (event.getEntity() instanceof Player player) {
            if (event.getItem().getItem() instanceof ShieldItem && !player.isCrouching()) {
                event.setCanceled(true);
            }
        }
    }

    // 3. تفعيل الشيلد فور الضغط على Shift وإيقافه فور تركه
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;

        boolean hasMainShield = player.getMainHandItem().getItem() instanceof ShieldItem;
        boolean hasOffShield = player.getOffhandItem().getItem() instanceof ShieldItem;

        if (hasMainShield || hasOffShield) {
            if (player.isCrouching()) {
                if (!player.isUsingItem()) {
                    InteractionHand hand = hasMainShield ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                    player.startUsingItem(hand);
                }
            } else if (player.isUsingItem() && player.getUseItem().getItem() instanceof ShieldItem) {
                player.stopUsingItem();
            }
        }
    }
}
