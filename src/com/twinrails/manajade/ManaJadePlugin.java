package com.twinrails.manajade;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IJadeProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import vazkii.botania.common.block.mana.ManaPoolBlock;

/**
 * 在 Jade 提示框里显示 Botania 魔力池的魔力数值。
 *
 * 服务端：把 mana / manaCap 写进 Jade 的 serverData
 * 客户端：读 serverData，显示 "魔力 ▰▰▰▱▱ 62% (620,000 / 1,000,000)"
 */
@WailaPlugin("mana_jade")
public class ManaJadePlugin implements IWailaPlugin {
    public static final ResourceLocation MANA_TEXT = ResourceLocation.fromNamespaceAndPath("mana_jade", "mana_text");
    public static final ResourceLocation MANA_BAR = ResourceLocation.fromNamespaceAndPath("mana_jade", "mana_bar");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new ManaServerData(), ManaPoolBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new ManaClientComponent(), ManaPoolBlock.class);
        registration.registerBlockComponent(new ManaBarComponent(), ManaPoolBlock.class);
    }

    // ── 服务端写数据 ───────────────────────────────────────────
    private static class ManaServerData implements IServerDataProvider<BlockAccessor> {
        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            var be = accessor.getBlockEntity();
            if (be instanceof vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity pool) {
                data.putInt("mana_jade_mana", pool.getCurrentMana());
                data.putInt("mana_jade_cap", pool.getMaxMana());
            }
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
            if (!data.contains("mana_jade_cap")) return;

            int mana = data.getInt("mana_jade_mana");
            int cap = Math.max(1, data.getInt("mana_jade_cap"));
            double pct = mana * 100.0D / cap;

            MutableComponent line = Component.literal("魔力 ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(fmt(mana)).withStyle(ChatFormatting.AQUA))
                    .append(Component.literal(" / " + fmt(cap)).withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal("  " + String.format("%.1f%%", pct))
                            .withStyle(pct > 0.1 ? ChatFormatting.GREEN : ChatFormatting.RED));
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
            if (!data.contains("mana_jade_cap")) return;

            int mana = data.getInt("mana_jade_mana");
            int cap = Math.max(1, data.getInt("mana_jade_cap"));
            double ratio = Math.max(0.0D, Math.min(1.0D, (double) mana / cap));

            int slots = 20;
            int filled = (int) Math.round(ratio * slots);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < slots; i++) sb.append(i < filled ? '▰' : '▱');

            ChatFormatting color = ratio > 0.66 ? ChatFormatting.AQUA
                    : ratio > 0.33 ? ChatFormatting.BLUE : ChatFormatting.DARK_PURPLE;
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
