package wongers432.foragebites;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class ModGui extends Screen {
	private int draggingElement = 0;

	public ModGui() {
		super(Component.literal("ForageBites Editor"));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		int mx = (int) click.x();
		int my = (int) click.y();
		boolean hitTpm = mx >= TreesPerMinute.hudX && mx <= TreesPerMinute.hudX + 80
			&& my >= TreesPerMinute.hudY && my <= TreesPerMinute.hudY + 9;
		boolean hitSession = mx >= TreesPerMinute.sessionHudX && mx <= TreesPerMinute.sessionHudX + 170
			&& my >= TreesPerMinute.sessionHudY && my <= TreesPerMinute.sessionHudY + 9;
		boolean hitNotify = mx >= TreesPerMinute.notifyHudX
			&& mx <= TreesPerMinute.notifyHudX + 60.0F * TreesPerMinute.notifyScale
			&& my >= TreesPerMinute.notifyHudY
			&& my <= TreesPerMinute.notifyHudY + 9.0F * TreesPerMinute.notifyScale;

		if (hitTpm) {
			this.draggingElement = 1;
		} else if (hitSession) {
			this.draggingElement = 2;
		} else if (hitNotify) {
			this.draggingElement = 3;
		} else {
			this.draggingElement = 0;
		}

		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent click, double offsetX, double offsetY) {
		int mx = (int) click.x();
		int my = (int) click.y();
		if (this.draggingElement == 1) {
			TreesPerMinute.hudX = mx;
			TreesPerMinute.hudY = my;
		} else if (this.draggingElement == 2) {
			TreesPerMinute.sessionHudX = mx;
			TreesPerMinute.sessionHudY = my;
		} else if (this.draggingElement == 3) {
			TreesPerMinute.notifyHudX = mx;
			TreesPerMinute.notifyHudY = my;
		}

		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float deltaTicks) {
		super.extractRenderState(context, mouseX, mouseY, deltaTicks);
		context.text(this.font, "§7Click and drag each label to reposition it. Press §fEsc §7to save.", 10, 10, 0xFFFFFFFF, false);

		int tx = Math.max(TreesPerMinute.hudX, 1);
		int ty = Math.max(TreesPerMinute.hudY, 1);
		context.text(this.font, "§6TPM: §f" + TreesPerMinute.getTPM(), tx, ty, 0xFFFFFFFF, true);

		int sx = Math.max(TreesPerMinute.sessionHudX, 1);
		int sy = Math.max(TreesPerMinute.sessionHudY, 1);
		String sessionLabel = TreesPerMinute.isSessionPaused() ? "§eAvg session TPM (paused): §f" : "§aAvg session TPM: §f";
		context.text(this.font, sessionLabel + TreesPerMinute.getSessionAvgTPM(), sx, sy, 0xFFFFFFFF, true);

		int nx = Math.max(TreesPerMinute.notifyHudX, 1);
		int ny = Math.max(TreesPerMinute.notifyHudY, 1);
		context.pose().pushMatrix();
		context.pose().scale(TreesPerMinute.notifyScale, TreesPerMinute.notifyScale);
		context.text(
			this.font,
			"§aTree Gift!",
			(int) (nx / TreesPerMinute.notifyScale),
			(int) (ny / TreesPerMinute.notifyScale),
			0xFFFFFFFF,
			true
		);
		context.pose().popMatrix();
	}

	@Override
	public void onClose() {
		ForageBitesConfig.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
