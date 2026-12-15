package vn.gamelife.ui.engine;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import java.util.*;
/** Isolated probe for the client-side shader; no gameplay callbacks. */
public final class ShaderDemo {
    private ShaderDemo(){}
    public static void show(Player p){
        Component body=Component.text("GamelifeUI shader probe")
            .append(Component.newline()).append(Component.newline())
            .append(ShaderMarkers.move(Component.text("LEFT"),-60,0))
            .append(Component.text("   CENTER   "))
            .append(ShaderMarkers.move(Component.text("RIGHT"),60,0))
            .append(Component.newline()).append(Component.newline())
            .append(Component.text("ESC: đóng"));
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(List.of(DialogBody.plainMessage(body,300))).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.dialogList(RegistrySet.valueSet(RegistryKey.DIALOG,List.<Dialog>of()),null,1,100))));
    }
}
