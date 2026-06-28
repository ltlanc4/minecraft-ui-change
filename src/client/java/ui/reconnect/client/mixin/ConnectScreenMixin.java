package ui.reconnect.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ui.reconnect.client.ReconnectServerClient;

// CHÚ Ý 1: Phải trỏ đúng vào màn hình ConnectScreen
@Mixin(ConnectScreen.class)
// CHÚ Ý 2: Tên class phải là ConnectScreenMixin và BẮT BUỘC có "extends Screen"
public class ConnectScreenMixin extends Screen {

    protected ConnectScreenMixin(Text title) {
        super(title);
    }

    @Inject(
            method = "connect(Lnet/minecraft/client/gui/screen/Screen;Lnet/minecraft/client/MinecraftClient;Lnet/minecraft/client/network/ServerAddress;Lnet/minecraft/client/network/ServerInfo;ZLnet/minecraft/client/network/CookieStorage;)V",
            at = @At("HEAD")
    )
    private static void onConnect(Screen screen, MinecraftClient client, ServerAddress address, ServerInfo info, boolean quickPlay, CookieStorage cookieStorage, CallbackInfo ci) {
        if (info != null) {
            ReconnectServerClient.lastServer = info;
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void hideCancelButton(CallbackInfo ci) {
        // Nhờ có extends Screen ở trên, hàm children() này mới sáng đèn và hoạt động
        for (net.minecraft.client.gui.Element child : this.children()) {
            if (child instanceof ButtonWidget button) {
                button.active = false;
                button.visible = false;
            }
        }
    }
}