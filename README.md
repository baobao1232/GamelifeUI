# GamelifeUI 0.1.0
Plugin UI độc lập, Java 21 / Paper 1.21.8. Không phụ thuộc GameUI, RPGSkillMG hay Citizens.
## Build và test
`mvn clean package`, cài target/GamelifeUI-0.1.0.jar vào plugins, restart, chạy `/glui test`.
`/glui reload` cập nhật config và tạo pack. `/glui close` đóng phiên test.
Config tự migrate và backup. Asset PNG tại plugins/GamelifeUI/dialog-engine; pack rpg-dialog-assets.zip. Có thể chép PNG cũ từ RPGTest/dialog-engine sang nếu muốn.
Native renderer mặc định. Bật canvas.experimental-panel sau khi nạp pack để thử panel ảnh. Đây là renderer thử nghiệm cũ được chuyển sang repo riêng: chưa hỗ trợ shader, nền phía sau text, hover riêng, tọa độ chính xác hay cập nhật không chớp.
## API
Plugin khác khai báo softdepend: [GamelifeUI], compile against JAR provided. Lấy instance từ Bukkit PluginManager, gọi open(owner, player, name, heading, message, choices, callback) trên main thread. Choice id là lowercase ASCII [a-z0-9_/-], không trùng và không dùng close. Callback nhận id, phiên một lần; gọi open để chuyển trang. close(owner,player) chỉ đóng phiên do owner quản lý. Không tự xử lý nhiệm vụ hoặc phần thưởng.
Chưa chạy Maven/client test.
