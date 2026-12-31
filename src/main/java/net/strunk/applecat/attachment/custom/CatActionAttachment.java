package net.strunk.applecat.attachment.custom;

import io.netty.buffer.ByteBuf;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.StreamCodec;

public class CatActionAttachment {

    public static final MapCodec<CatActionAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("active").forGetter(CatActionAttachment::isActive)
    ).apply(instance, CatActionAttachment::new));

    public static final StreamCodec<ByteBuf, CatActionAttachment> STREAM_CODEC =
            StreamCodec.of(
                    (buf, data) -> buf.writeBoolean(data.isActive()),
                    buf -> new CatActionAttachment(buf.readBoolean())
            );

    private boolean active;

    public CatActionAttachment() {
        this(false);
    }

    public CatActionAttachment(boolean active) {
        this.active = active;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
