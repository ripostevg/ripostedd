package com.parrymod.client;

import com.parrymod.ParryConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

public final class ParryHud {
	private ParryHud() {}

	public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden) return;

		long now = System.currentTimeMillis();
		int w = ctx.getScaledWindowWidth();
		int h = ctx.getScaledWindowHeight();

		// 1) Окно парирования. Пока вместо своей картинки — ванильный щит (потом заменим).
		if (now < ParryModClient.windowEndMs) {
			float scale = 4f;
			ctx.getMatrices().push();
			ctx.getMatrices().translate(w / 2f - 8 * scale, h / 2f - 8 * scale - 40, 0);
			ctx.getMatrices().scale(scale, scale, 1f);
			ctx.drawItem(new ItemStack(Items.SHIELD), 0, 0);
			ctx.getMatrices().pop();
		}

		// 2) Полоска перезарядки под прицелом.
		long remaining = ParryModClient.cooldownEndMs - now;
		if (remaining > 0) {
			float total = ParryConfig.COOLDOWN_TICKS * 50f;
			float filled = 1f - remaining / total;

			int barW = 60, barH = 5;
			int x = w / 2 - barW / 2;
			int y = h / 2 + 18;

			ctx.fill(x - 1, y - 1, x + barW + 1, y + barH + 1, 0xAA000000);
			ctx.fill(x, y, x + (int) (barW * filled), y + barH, 0xFFE0A030);

			String seconds = String.format("%.1f", remaining / 1000f);
			ctx.drawCenteredTextWithShadow(mc.textRenderer,
					Text.translatable("hud.parrymod.cooldown").append(" " + seconds),
					w / 2, y + 9, 0xFFFFFF);
		}
	}
}
