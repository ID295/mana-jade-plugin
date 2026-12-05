package com.twinrails.manajade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import vazkii.botania.api.mana.ManaPool;
import vazkii.botania.api.mana.ManaReceiver;

/**
 * 在 Jade 提示框里显示 Botania 魔力池的魔力数值。
 *
 * v1.1.0：只依赖 Botania 的 API 包（vazkii.botania.api.mana.*），
 *         不再引用实现类；方块匹配改为按注册名判断（含 "mana_pool"）。
 *
 * 服务端：读 ManaReceiver#getCurrentMana() / ManaPool#getMaxMana()，写进 Jade serverData
 * 客户端：从 serverData 读出，输出文字行 + ▰▱ 进度条
 */
@WailaPlugin("manajade_neoforge")
public class ManaJadePlugin implements IWailaPlugin {
    public static final ResourceLocation MANA_TEXT = ResourceLocation.fromNamespaceAndPath("manajade_neoforge", "mana_text");
    public static final ResourceLocation MANA_BAR = ResourceLocation.fromNamespaceAndPath("manajade_neoforge", "mana_bar");

    private static final String TAG_MANA = "mana_jade_mana";
    private static final String TAG_CAP = "mana_jade_cap";

    /** 是否是 Botania 的魔力容器（按注册名判断，不引用实现类） */
    static boolean isManaContainer(BlockAccessor accessor) {
        Block block = accessor.getBlockState().getBlock();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        return id != null && "botania".equals(id.getNamespace()) && id.getPath().contains("mana_pool");
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new ManaServerData(), Block.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new ManaClientComponent(), Block.class);
        registration.registerBlockComponent(new ManaBarComponent(), Block.class);
    }

    // ── 服务端写数据 ───────────────────────────────────────────
    private static class ManaServerData implements IServerDataProvider<BlockAccessor> {
        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (!isManaContainer(accessor)) return;

            var be = accessor.getBlockEntity();
            if (!(be instanceof ManaReceiver receiver)) return;

            int mana = receiver.getCurrentMana();
            int cap = (be instanceof ManaPool pool) ? pool.getMaxMana() : Math.max(mana, 1);
            data.putInt(TAG_MANA, mana);
            data.putInt(TAG_CAP, cap);
        }

        @Override
        public ResourceLocation getUid() {
            return MANA_TEXT;
        }
    }

    // ── 客户端：文字 ───────────────────────────────────────────
    private static class ManaClientComponent implements IBlockComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (!data.contains(TAG_CAP)) return;

            int mana = data.getInt(TAG_MANA);
            int cap = Math.max(1, data.getInt(TAG_CAP));
            double pct = mana * 100.0D / cap;

            MutableComponent line = Component.literal("魔力 ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(fmt(mana)).withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(" / " + fmt(cap)).withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal("  " + String.format("%.1f%%", pct))
                            .withStyle(pct > 10.0D ? ChatFormatting.GREEN : ChatFormatting.RED));
            tooltip.add(line);
        }

        @Override
        public ResourceLocation getUid() {
            return MANA_TEXT;
        }
    }

    // ── 客户端：进度条 ─────────────────────────────────────────
    private static class ManaBarComponent implements IBlockComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (!data.contains(TAG_CAP)) return;

            int mana = data.getInt(TAG_MANA);
            int cap = Math.max(1, data.getInt(TAG_CAP));
            double ratio = Math.max(0.0D, Math.min(1.0D, (double) mana / cap));

            int slots = 20;
            int filled = (int) Math.round(ratio * slots);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < slots; i++) sb.append(i < filled ? '▰' : '▱');

            ChatFormatting color = ratio > 0.66D ? ChatFormatting.AQUA
                    : ratio > 0.33D ? ChatFormatting.BLUE : ChatFormatting.DARK_PURPLE;
            tooltip.add(Component.literal(sb.toString()).withStyle(color));
        }

        @Override
        public ResourceLocation getUid() {
            return MANA_BAR;
        }

        @Override
        public int getDefaultPriority() {
            return 10;
        }
    }

    private static String fmt(int v) {
        if (v >= 1_000_000) return String.format("%.2fM", v / 1_000_000.0D);
        if (v >= 1_000) return String.format("%,d", v);
        return String.valueOf(v);
    }
}
