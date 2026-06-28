package ui.reconnect.client.mixin;

import net.minecraft.client.MinecraftClient; // Đã sửa thành MinecraftClient
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ui.reconnect.client.ReconnectServerClient;

@Mixin(DisconnectedScreen.class)
public class ReconnectServerMixin extends Screen { // BẮT BUỘC PHẢI CÓ: extends Screen

	// Khởi tạo constructor đúng chuẩn của Screen
	protected ReconnectServerMixin(Text title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void addReconnectButton(CallbackInfo ci) {
		if (ReconnectServerClient.lastServer == null) return;

		MinecraftClient client = MinecraftClient.getInstance();

		// 1. Kiểm tra ngôn ngữ để chuẩn bị tên cho cả 2 nút
		String currentLanguage = client.options.language;

		Text reconnectText = currentLanguage.equals("vi_vn") ? Text.literal("Kết Nối Lại") : Text.literal("Reconnect");
		Text quitText = currentLanguage.equals("vi_vn") ? Text.literal("Thoát Game") : Text.literal("Quit Game");

		for (net.minecraft.client.gui.Element child : this.children()) {
			if (child instanceof ButtonWidget oldButton) {

				// Vô hiệu hóa nút "Quay Lại" mặc định
				oldButton.active = false;
				oldButton.visible = false;

				// 2. Tạo nút [KẾT NỐI LẠI] (Giữ nguyên tọa độ cũ)
				ButtonWidget reconnectBtn = ButtonWidget.builder(reconnectText, (btn) -> {
							ServerAddress address = ServerAddress.parse(ReconnectServerClient.lastServer.address);
							ConnectScreen.connect(
									new MultiplayerScreen(new TitleScreen()),
									client,
									address,
									ReconnectServerClient.lastServer,
									false,
									null
							);
						})
						.dimensions(oldButton.getX(), oldButton.getY(), oldButton.getWidth(), oldButton.getHeight())
						.build();

				// 3. Tạo nút [THOÁT GAME]
				// Tọa độ Y = Tọa độ Y của nút cũ + Chiều cao nút cũ + 4 pixel khoảng cách
				int spacingY = oldButton.getHeight() + 4;

				ButtonWidget quitBtn = ButtonWidget.builder(quitText, (btn) -> {
							// Lệnh scheduleStop() sẽ tắt game một cách an toàn, lưu lại các cài đặt trước khi thoát
							client.scheduleStop();
						})
						.dimensions(oldButton.getX(), oldButton.getY() + spacingY, oldButton.getWidth(), oldButton.getHeight())
						.build();

				// 4. Vẽ cả 2 nút lên màn hình
				this.addDrawableChild(reconnectBtn);
				this.addDrawableChild(quitBtn);

				break;
			}
		}
	}
}