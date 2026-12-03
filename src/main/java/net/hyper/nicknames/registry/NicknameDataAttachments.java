package net.hyper.nicknames.registry;

import com.mojang.serialization.Codec;
import net.hyper.nicknames.Nicknames;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public interface NicknameDataAttachments {
    DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Nicknames.MOD_ID);

    Supplier<AttachmentType<String>> NICKNAME = ATTACHMENT_TYPES.register("nickname", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());
    Supplier<AttachmentType<Boolean>> HAS_NICKNAME = ATTACHMENT_TYPES.register("has_nickname", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());
    Supplier<AttachmentType<String>> COLOR = ATTACHMENT_TYPES.register("color", () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).build());
    Supplier<AttachmentType<Boolean>> HAS_COLOR = ATTACHMENT_TYPES.register("has_color", () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

    static void init(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
