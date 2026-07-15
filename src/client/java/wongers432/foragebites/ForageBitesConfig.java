package wongers432.foragebites;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;

public class ForageBitesConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("foragebites.json").toFile();
	public int hudX = 50;
	public int hudY = 50;
	public int sessionHudX = 50;
	public int sessionHudY = 62;
	public int notifyHudX = 150;
	public int notifyHudY = 100;
	public float notifyScale = 1.0F;
	public boolean tpmEnabled = true;
	public boolean chatNotifyEnabled = true;
	private static ForageBitesConfig instance = new ForageBitesConfig();

	public static ForageBitesConfig getInstance() {
		return instance;
	}

	public static void load() {
		if (CONFIG_FILE.exists()) {
			try (FileReader reader = new FileReader(CONFIG_FILE)) {
				instance = GSON.fromJson(reader, ForageBitesConfig.class);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		TreesPerMinute.hudX = instance.hudX;
		TreesPerMinute.hudY = instance.hudY;
		TreesPerMinute.sessionHudX = instance.sessionHudX;
		TreesPerMinute.sessionHudY = instance.sessionHudY;
		TreesPerMinute.notifyHudX = instance.notifyHudX;
		TreesPerMinute.notifyHudY = instance.notifyHudY;
		TreesPerMinute.notifyScale = instance.notifyScale;
		TreesPerMinute.setEnabled(instance.tpmEnabled);
		TreesPerMinute.setChatNotifyEnabled(instance.chatNotifyEnabled);
	}

	public static void save() {
		instance.hudX = TreesPerMinute.hudX;
		instance.hudY = TreesPerMinute.hudY;
		instance.sessionHudX = TreesPerMinute.sessionHudX;
		instance.sessionHudY = TreesPerMinute.sessionHudY;
		instance.notifyHudX = TreesPerMinute.notifyHudX;
		instance.notifyHudY = TreesPerMinute.notifyHudY;
		instance.notifyScale = TreesPerMinute.notifyScale;
		instance.tpmEnabled = TreesPerMinute.isEnabled();
		instance.chatNotifyEnabled = TreesPerMinute.isChatNotifyEnabled();

		try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
			GSON.toJson(instance, writer);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
