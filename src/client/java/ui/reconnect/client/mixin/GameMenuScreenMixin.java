package ui.reconnect.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public class GameMenuScreenMixin extends Screen {

    protected GameMenuScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void replaceDisconnectButton(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();

        // 1. Kiểm tra ngôn ngữ để đặt tên nút cho chuẩn
        String currentLanguage = client.options.language;
        Text quitText = currentLanguage.equals("vi_vn") ? Text.literal("Thoát Game") : Text.literal("Quit Game");

        // 2. Quét toàn bộ nút bấm trên màn hình Menu
        for (net.minecraft.client.gui.Element child : this.children()) {
            if (child instanceof ButtonWidget button) {

                // Móc vào lõi ngôn ngữ để xác định chính xác đâu là nút Disconnect
                if (button.getMessage().getContent() instanceof TranslatableTextContent translatable) {
                    String key = translatable.getKey();

                    // "menu.disconnect" là khi đang chơi Server
                    // "menu.returnToMenu" là khi đang chơi Singleplayer (Chơi đơn)
                    if (key.equals("menu.disconnect") || key.equals("menu.returnToMenu")) {

                        // 3. Phế võ công và tàng hình nút cũ
                        button.active = false;
                        button.visible = false;

                        // 4. Sinh ra nút Quit Game mới đè đúng vào tọa độ cũ
                        ButtonWidget quitBtn = ButtonWidget.builder(quitText, (btn) -> {
                                    client.scheduleStop(); // Đóng hẳn tiến trình game an toàn
                                })
                                .dimensions(button.getX(), button.getY(), button.getWidth(), button.getHeight())
                                .build();

                        this.addDrawableChild(quitBtn);
                        break;
                    }
                }
            }
        }
    }
}