package wongers432.foragebites;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class AgathaContestTracker {
	private static final List<Long> cutTimes = new ArrayList<>();
	private static long lastContestStartTime = -1L;

	public static void resetTracker() {
		lastContestStartTime = -1L;
		cutTimes.clear();
	}

	public static void addCut() {
		long now = System.currentTimeMillis();
		cutTimes.add(now);
		long twentyFiveMinutesAgo = now - 1500000L;
		cutTimes.removeIf(time -> time < twentyFiveMinutesAgo);
	}

	public static void triggerContestEnd() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return;
		}

		long now = System.currentTimeMillis();
		if (lastContestStartTime != -1L && now - lastContestStartTime >= 1140000L) {
			long twentyMinutesAgo = now - 1200000L;
			int[] minuteBuckets = new int[20];
			int totalCuts = 0;

			for (Long time : cutTimes) {
				if (time >= twentyMinutesAgo) {
					int bucketIndex = (int) ((time - twentyMinutesAgo) / 60000L);
					if (bucketIndex >= 0 && bucketIndex < 20) {
						minuteBuckets[bucketIndex]++;
						totalCuts++;
					}
				}
			}

			int peak = 0;
			int lowest = Integer.MAX_VALUE;

			for (int count : minuteBuckets) {
				if (count > peak) {
					peak = count;
				}
				if (count < lowest) {
					lowest = count;
				}
			}

			if (lowest == Integer.MAX_VALUE) {
				lowest = 0;
			}

			double avg = totalCuts / 20.0;
			mc.player.sendSystemMessage(
				Component.literal(
					"§6Agatha contest stats: §eAvg tpm = §f"
						+ String.format("%.1f", avg)
						+ "§e, lowest tpm = §f"
						+ lowest
						+ "§e, peak tpm = §f"
						+ peak
						+ "§e,"
				)
			);
			lastContestStartTime = now;
			cutTimes.clear();
		} else {
			mc.player.sendSystemMessage(
				Component.literal("§cInvalid contest: player was not present for the entire 20 minutes.")
			);
			lastContestStartTime = now;
			cutTimes.clear();
		}
	}
}
