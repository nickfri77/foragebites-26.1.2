package wongers432.foragebites;

import java.util.ArrayList;
import java.util.List;

public class TreesPerMinute {
	private static final List<Long> cutTimes = new ArrayList<>();
	private static boolean enabled = true;
	public static int hudX = 50;
	public static int hudY = 50;
	public static int sessionHudX = 50;
	public static int sessionHudY = 62;
	public static int notifyHudX = 150;
	public static int notifyHudY = 100;
	public static float notifyScale = 1.0F;
	public static long lastTreeGiftTime = 0L;
	private static boolean chatNotifyEnabled = true;
	private static boolean sessionActive = false;
	private static boolean sessionPaused = false;
	private static long sessionElapsedMs = 0L;
	private static Long sessionResumeTime = null;
	private static int sessionCuts = 0;

	public static boolean toggle() {
		enabled = !enabled;
		ForageBitesConfig.save();
		return enabled;
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		enabled = value;
	}

	public static void addCut() {
		cutTimes.add(System.currentTimeMillis());
	}

	public static String getTPM() {
		long now = System.currentTimeMillis();
		cutTimes.removeIf(time -> now - time > 60000L);
		if (cutTimes.isEmpty()) {
			return "0.00";
		}

		double elapsedSeconds = (now - cutTimes.getFirst()) / 1000.0;
		double effectiveSeconds = Math.max(elapsedSeconds, 10.0);
		double tpm = cutTimes.size() / effectiveSeconds * 60.0;
		return String.format("%.2f", tpm);
	}

	public static void setNotifyScale(float scale) {
		notifyScale = scale;
		ForageBitesConfig.save();
	}

	public static boolean toggleChatNotify() {
		chatNotifyEnabled = !chatNotifyEnabled;
		ForageBitesConfig.save();
		return chatNotifyEnabled;
	}

	public static boolean isChatNotifyEnabled() {
		return chatNotifyEnabled;
	}

	public static void setChatNotifyEnabled(boolean value) {
		chatNotifyEnabled = value;
	}

	public static void triggerTreeGift() {
		lastTreeGiftTime = System.currentTimeMillis();
	}

	public static boolean isSessionActive() {
		return sessionActive;
	}

	public static boolean isSessionPaused() {
		return sessionPaused;
	}

	public static void sessionStart() {
		sessionActive = true;
		sessionPaused = false;
		sessionElapsedMs = 0L;
		sessionCuts = 0;
		sessionResumeTime = System.currentTimeMillis();
	}

	public static void sessionPause() {
		if (sessionActive && !sessionPaused) {
			sessionElapsedMs = sessionElapsedMs + (System.currentTimeMillis() - sessionResumeTime);
			sessionResumeTime = null;
			sessionPaused = true;
		}
	}

	public static void sessionUnpause() {
		if (sessionActive && sessionPaused) {
			sessionResumeTime = System.currentTimeMillis();
			sessionPaused = false;
		}
	}

	public static void sessionStop() {
		if (sessionActive) {
			if (!sessionPaused) {
				sessionElapsedMs = sessionElapsedMs + (System.currentTimeMillis() - sessionResumeTime);
				sessionResumeTime = null;
			}

			sessionActive = false;
			sessionPaused = false;
		}
	}

	public static void addSessionCut() {
		if (sessionActive && !sessionPaused) {
			sessionCuts++;
		}
	}

	public static String getSessionAvgTPM() {
		long totalMs = sessionElapsedMs;
		if (sessionActive && !sessionPaused && sessionResumeTime != null) {
			totalMs += System.currentTimeMillis() - sessionResumeTime;
		}

		double effectiveMs = Math.max(totalMs, 60000L);
		double minutes = effectiveMs / 60000.0;
		double avg = sessionCuts / minutes;
		return String.format("%.1f", avg);
	}

	public static int getSessionCuts() {
		return sessionCuts;
	}

	public static String getSessionDurationString() {
		long totalMs = sessionElapsedMs;
		if (sessionActive && !sessionPaused && sessionResumeTime != null) {
			totalMs += System.currentTimeMillis() - sessionResumeTime;
		}

		long totalSeconds = totalMs / 1000L;
		long minutes = totalSeconds / 60L;
		long hours = minutes / 60L;
		minutes %= 60L;
		long seconds = totalSeconds % 60L;
		if (hours > 0L) {
			return hours + "h " + minutes + "m";
		}
		return minutes > 0L ? minutes + "m " + seconds + "s" : seconds + "s";
	}
}
