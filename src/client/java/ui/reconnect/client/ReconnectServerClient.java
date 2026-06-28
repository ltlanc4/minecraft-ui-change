package ui.reconnect.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.network.ServerInfo;

public class ReconnectServerClient implements ClientModInitializer {
	// Biến tĩnh lưu lại IP Server
	public static ServerInfo lastServer = null;

	@Override
	public void onInitializeClient() {
		System.out.println("Auto Reconnect Client Loaded!");
	}
}