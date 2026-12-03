package net.hyper.nicknames.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.hyper.nicknames.Nicknames;
import net.hyper.nicknames.config.NicknamesConfig;
import net.hyper.nicknames.registry.NicknameDataAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public class PlayerMixin {
    @ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"))
    private Component changeNickname(Component original){
        Player player = ((Player) (Object) this);

        if(player.getData(NicknameDataAttachments.HAS_NICKNAME)) {
            if (player.getData(NicknameDataAttachments.HAS_COLOR) && NicknamesConfig.showColor) {
                return Component.literal(player.getData(NicknameDataAttachments.NICKNAME)).setStyle(Style.EMPTY.withColor(Nicknames.convertToHex(player.getData(NicknameDataAttachments.COLOR))));
            } else {
                return Component.literal(player.getData(NicknameDataAttachments.NICKNAME));
            }
        }
        return original;
    }
}
