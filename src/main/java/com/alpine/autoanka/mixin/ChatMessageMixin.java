package com.alpine.autoanka.mixin;

import com.alpine.autoanka.AnkaProcessor;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.jetbrains.annotations.Nullable;

@Mixin(ChatHud.class)
public class ChatMessageMixin {

    @Inject(
        method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onAddMessage(Text message, @Nullable MessageSignatureData signatureData,
                              @Nullable MessageIndicator indicator, CallbackInfo ci) {
        String text = message.getString();
        boolean shouldHide = AnkaProcessor.processMessage(text);
        if (shouldHide) {
            ci.cancel();
        }
    }
}
