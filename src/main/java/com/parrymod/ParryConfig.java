package com.parrymod;

/** Все настройки времени в одном месте. 20 тиков = 1 секунда. */
public final class ParryConfig {
	/** Длительность окна парирования: 10 тиков = 0,5 сек. */
	public static final int WINDOW_TICKS = 10;
	/** Перезарядка: 100 тиков = 5 сек. Считается с момента открытия окна. */
	public static final int COOLDOWN_TICKS = 100;
	/** Запас на задержку сети, чтобы на сервере парирование не «промахивалось» из-за пинга. */
	public static final int LATENCY_TOLERANCE_TICKS = 4;

	private ParryConfig() {}
}
