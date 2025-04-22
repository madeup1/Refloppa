package net.refloppa.modules.misc;

import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelException;
import io.netty.channel.epoll.EpollSocketChannelConfig;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.SocketChannelConfig;
import net.refloppa.ReFloppaClient;
import net.refloppa.modules.Module;
import org.jetbrains.annotations.NotNull;

import java.util.function.BooleanSupplier;

public class BetterPing extends Module
{
    private static final int IPTOS_LOWDELAY = 0x10;
    private static final int IPTOS_THROUGHPUT = 0x08;
    private static final int IPTOS_RELIABILITY = 0x04;
    private static final int IPTOS_MINCOST = 0x02;

    public BetterPing()
    {
        super("Better Ping", Category.Misc);

        ReFloppaClient.betterPing = this;
    }

    public void configureChannel(@NotNull final ChannelConfig config)
    {
        configureChannel(config, () -> false);
    }

    public void configureChannel(@NotNull final ChannelConfig config, @NotNull final BooleanSupplier allocatorOnly)
    {
        if (!this.isToggled())
            return;
        try
        {
            if (config instanceof SocketChannelConfig && !allocatorOnly.getAsBoolean())
            {
                SocketChannelConfig socketChannelConfig = (SocketChannelConfig) config;

                if (!socketChannelConfig.isTcpNoDelay())
                    socketChannelConfig.setTcpNoDelay(true);

                if (socketChannelConfig.getTrafficClass() != IPTOS_LOWDELAY)
                {
                    if (config instanceof EpollSocketChannelConfig)
                    {
                        socketChannelConfig.setSoLinger(IPTOS_LOWDELAY);
                    }
                    else
                    {
                        socketChannelConfig.setTrafficClass(IPTOS_LOWDELAY);
                    }
                }
            }

            if (config.getAllocator() != PooledByteBufAllocator.DEFAULT)
                config.setAllocator(PooledByteBufAllocator.DEFAULT);
        }
        catch (final ChannelException ignored)
        {
            // ignore, target OS likely doesn't support one of the options (i.e., Windows XP doesn't support IP_TOS, for example)
        }
    }
}
