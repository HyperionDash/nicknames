package net.hyper.nicknames;

import eu.midnightdust.lib.config.MidnightConfig;
import net.hyper.nicknames.config.NicknamesConfig;
import net.hyper.nicknames.registry.NicknameCommands;
import net.hyper.nicknames.registry.NicknameDataAttachments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

import java.util.regex.Pattern;

@Mod(Nicknames.MOD_ID)
public class Nicknames {
    public static final String MOD_ID = "nicknames";
    private static final Pattern HEX_PATTERN = Pattern.compile("^#?[a-fA-F0-9]{6}$");

    public Nicknames(IEventBus modEventBus, ModContainer modContainer) {
        NicknameDataAttachments.init(modEventBus);
        NeoForge.EVENT_BUS.addListener(NicknameCommands::regNickCommand);

        MidnightConfig.register(MOD_ID, NicknamesConfig.class);
    }

    public static boolean isValidHex(String str) {
        return str != null && HEX_PATTERN.matcher(str).matches();
    }
    public static int convertToHex(String hexString) {
        hexString = hexString.replace("#", "");
        return Integer.parseInt(hexString, 16);
    }
}
