/*
 * Hi-Res Screenshots - take Minecraft screenshots at any resolution.
 * Copyright (C) 2026 Kinggregv2
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.kinggregv.hiresscreenshots;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Size used by the key binding (Mod Menu's settings button opens this). */
public final class SettingsScreen extends Screen {
	private static final int[][] PRESETS = {{1920, 1080}, {2560, 1440}, {3840, 2160}, {7680, 4320}};
	private static final String[] PRESET_NAMES = {"1080p", "1440p", "4K", "8K"};
	private static final int W = 310;
	private static final int H = 20;

	private final Screen parent;
	private EditBox widthBox;
	private EditBox heightBox;
	private int samples = Config.samples;
	private StringWidget error;

	public SettingsScreen(Screen parent) {
		super(Component.translatable("hiresscreenshots.settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		String w = widthBox == null ? String.valueOf(Config.width) : widthBox.getValue();
		String h = heightBox == null ? String.valueOf(Config.height) : heightBox.getValue();
		int left = this.width / 2 - W / 2;
		int y = Math.max(6, this.height / 2 - 90);

		int titleWidth = font.width(getTitle());
		addRenderableWidget(new StringWidget((this.width - titleWidth) / 2, y, titleWidth, 12, getTitle(), font));
		y += 20;

		int half = (W - 30) / 2;
		addRenderableWidget(new StringWidget(left, y, half, 10, Component.translatable("hiresscreenshots.settings.width"), font));
		addRenderableWidget(new StringWidget(left + half + 30, y, half, 10, Component.translatable("hiresscreenshots.settings.height"), font));
		y += 12;
		widthBox = numberBox(left, y, half, w);
		Component times = Component.literal("×");
		addRenderableWidget(new StringWidget(left + half + (30 - font.width(times)) / 2, y, font.width(times), H, times, font));
		heightBox = numberBox(left + half + 30, y, half, h);
		y += H + 4;

		int pw = (W - 3 * 4) / PRESETS.length;
		for (int i = 0; i < PRESETS.length; i++) {
			int[] p = PRESETS[i];
			addRenderableWidget(Button.builder(Component.literal(PRESET_NAMES[i]), b -> {
				widthBox.setValue(String.valueOf(p[0]));
				heightBox.setValue(String.valueOf(p[1]));
			}).bounds(left + i * (pw + 4), y, pw, H).build());
		}
		y += H + 8;

		Integer[] factors = new Integer[HiResCapture.MAX_SAMPLES];
		for (int i = 0; i < factors.length; i++) factors[i] = i + 1;
		addRenderableWidget(CycleButton.<Integer>builder(n -> n == 1
				? Component.translatable("hiresscreenshots.settings.samples.off")
				: Component.literal("×" + n), samples)
			.withValues(factors)
			.create(left, y, W, H, Component.translatable("hiresscreenshots.settings.samples"), (b, v) -> samples = v));
		y += H + 4;

		addRenderableWidget(new StringWidget(left, y, W, 10, Component.translatable("hiresscreenshots.settings.hint"), font));
		y += 14;
		error = addRenderableWidget(new StringWidget(left, y, W, 10, Component.empty(), font));
		y += 16;

		addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> back())
			.bounds(left, y, (W - 4) / 2, H).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
			if (save()) back();
		}).bounds(left + (W - 4) / 2 + 4, y, (W - 4) / 2, H).build());
	}

	private EditBox numberBox(int x, int y, int w, String value) {
		EditBox box = new EditBox(font, x, y, w, H, Component.empty());
		box.setMaxLength(5);
		box.setValue(value);
		return addRenderableWidget(box);
	}

	/** Checks the size against the GPU and writes it to the config file; false (with the reason shown) if it doesn't fit. */
	private boolean save() {
		int w = parse(widthBox.getValue());
		int h = parse(heightBox.getValue());
		Component problem = HiResCapture.validate(w, h, samples);
		if (problem != null) {
			error.setMessage(problem.copy().withStyle(s -> s.withColor(0xFF5555)));
			return false;
		}
		Config.width = w;
		Config.height = h;
		Config.samples = samples;
		Config.save();
		return true;
	}

	private static int parse(String s) {
		try {
			return Integer.parseInt(s.strip());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	@Override
	public void onClose() {
		// Esc keeps the size if it's valid, like clicking Done
		save();
		back();
	}

	private void back() {
		Minecraft mc = Minecraft.getInstance();
		//? if >=26.2 {
		mc.gui.setScreen(parent);
		//?} else {
		/*mc.setScreen(parent);
		*///?}
	}
}
