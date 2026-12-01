package com.estuario.registro;

import com.estuario.Estuario;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Dados guardados no jogador. */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Estuario.MODID);

    /** Se o jogador ja ganhou o guia neste mundo (continua valendo depois de morrer). */
    public static final Supplier<AttachmentType<Boolean>> GANHOU_GUIA = ATTACHMENTS.register("ganhou_guia",
            () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    private ModAttachments() {}
}
