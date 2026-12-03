package net.hyper.nicknames.mixin;

import net.hyper.nicknames.Nicknames;
import net.hyper.nicknames.config.NicknamesConfig;
import net.hyper.nicknames.registry.NicknameDataAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "initInventoryMenu", at = @At("TAIL"))
    private void nicknames$injectInitInventoryMenu(CallbackInfo ci){
        ServerPlayer player = (ServerPlayer) (Object) this;
        nicknames$updateTabList(player);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void nicknames$injectTick(CallbackInfo ci){
        ServerPlayer player = (ServerPlayer) (Object) this;
        nicknames$updateTabList(player);
    }

    @Inject(method = "getTabListDisplayName", at = @At("TAIL"), cancellable = true)
    private void nicknames$injectGetTabListDisplayName(CallbackInfoReturnable<Component> cir){
        ServerPlayer player = (ServerPlayer) (Object) this;
        if(player.getData(NicknameDataAttachments.HAS_NICKNAME)){
            if (player.getData(NicknameDataAttachments.HAS_COLOR) && NicknamesConfig.showColor) {
                cir.setReturnValue(Component.literal(player.getData(NicknameDataAttachments.NICKNAME)).setStyle(Style.EMPTY.withColor(Nicknames.convertToHex(player.getData(NicknameDataAttachments.COLOR)))));
            } else {
                cir.setReturnValue(Component.literal(player.getData(NicknameDataAttachments.NICKNAME)));
            }
        }
    }

    @Unique
    private static void nicknames$updateTabList(ServerPlayer player){
        MinecraftServer server = player.getServer();
        if(server != null){
            ServerPlayer playerEntity = server.getPlayerList().getPlayer(player.getUUID());
            if(playerEntity != null){
                server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, playerEntity));
            }
        }
    }
}
