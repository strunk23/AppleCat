package net.strunk.applecat.attachment.custom;

import io.netty.buffer.ByteBuf;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.StreamCodec;

public class CatActionAttachment {

    public static final Codec<CatActionAttachment> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("active").forGetter(CatActionAttachment::isActive),
            Codec.BOOL.fieldOf("no_ai_before_action").forGetter(CatActionAttachment::wasNoAiBeforeAction)
    ).apply(instance, CatActionAttachment::new));

    public static final StreamCodec<ByteBuf, CatActionAttachment> STREAM_CODEC =
            StreamCodec.of(
                    (buf, data) -> {
                        buf.writeBoolean(data.isActive());
                        buf.writeBoolean(data.wasNoAiBeforeAction());
                    },
                    buf -> {
                        CatActionAttachment data = new CatActionAttachment();
                        data.setActive(buf.readBoolean());
                        data.setNoAiBeforeAction(buf.readBoolean());
                        return data;
                    }
            );

    private boolean active;
    private boolean noAiBeforeAction;

    public CatActionAttachment() {
        this.active = false;
        this.noAiBeforeAction = false;
    }

    public CatActionAttachment(boolean active, boolean noAiBeforeAction) {
        this.active = active;
        this.noAiBeforeAction = noAiBeforeAction;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean wasNoAiBeforeAction() {
        return this.noAiBeforeAction;
    }

    public void setNoAiBeforeAction(boolean noAiBeforeAction) {
        this.noAiBeforeAction = noAiBeforeAction;
    }
}
