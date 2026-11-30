package com.parrymod.client;

import com.parrymod.ParryConfig;
import com.parrymod.net.ParryConfirmPayload;
import com.parrymod.net.ParryStartPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ParryModClient implements ClientModInitializer {
	/** Клавиша подтверждения парирования. Меняется в Настройки → Управление → «Парирование». */
	public static KeyBinding CONFIRM_KEY;

	// Состояние для HUD (в миллисекундах — так полоска идёт плавно).
	public static long windowEndMs = 0;
	public static long cooldownEndMs = 0;
	public static boolean confirmed = false;

	private static boolean wasBothPressed = false;

	@Override
	public void onInitializeClient() {
		CONFIRM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.parrymod.confirm", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_SPACE, "key.categories.parrymod"));

		ClientTickEvents.END_CLIENT_TICK.register(ParryModClient::tick);
		HudRenderCallback.EVENT.register(ParryHud::render);
	}

	private static void tick(MinecraftClient client) {
		if (client.player == null || client.currentScreen != null) {
			wasBothPressed = false;
			while (CONFIRM_KEY.wasPressed()) { /* сбрасываем накопленные нажатия */ }
			return;
		}

		long now = System.currentTimeMillis();

		// Открытие окна: ЛКМ и ПКМ нажаты одновременно (используем ванильные клавиши атаки и использования —
		// если их переназначить, парирование подстроится само).
		boolean both = client.options.attackKey.isPressed() && client.options.useKey.isPressed();
		// Мод клиентский: урон отменяет (встроенный) сервер, так что работает в одиночной игре и на
		// серверах/мирах, где сервер тоже понимает пакеты мода. Иначе просто ничего не делаем.
		boolean serverReady = ClientPlayNetworking.canSend(ParryStartPayload.ID);
		if (both && !wasBothPressed && serverReady && now >= cooldownEndMs) {
			windowEndMs = now + ParryConfig.WINDOW_TICKS * 50L;
			cooldownEndMs = now + ParryConfig.COOLDOWN_TICKS * 50L;
			confirmed = false;
			ClientPlayNetworking.send(new ParryStartPayload());
		}
		wasBothPressed = both;

		// Подтверждение: клавиша нажата, пока окно открыто.
		boolean pressed = false;
		while (CONFIRM_KEY.wasPressed()) pressed = true;
		if (pressed && now < windowEndMs && !confirmed && serverReady) {
			confirmed = true;
			ClientPlayNetworking.send(new ParryConfirmPayload());
		}
	}
}
