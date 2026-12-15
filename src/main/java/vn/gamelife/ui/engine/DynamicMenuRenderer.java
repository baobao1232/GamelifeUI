package vn.gamelife.ui.engine;
import vn.gamelife.ui.api.PlayerData;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import java.util.*;
/** Separate native dynamic mode, not a replacement for custom-coordinate canvas. */
public final class DynamicMenuRenderer {
    private DynamicMenuRenderer(){}
    public static Set<String> actions(YamlConfiguration c){
        Set<String> ids=new LinkedHashSet<>();
        for(var row:c.getMapList("buttons")){
            String id=Objects.toString(row.get("id"),"");
            if(!id.matches("[a-z0-9_-]{1,64}")||id.equals("close")||!ids.add(id))throw new IllegalArgumentException("Invalid action "+id);
        }return ids;
    }
    public static void show(Player p,YamlConfiguration c,PlayerData data,String token){
        List<DialogBody> body=new ArrayList<>();
        for(String line:c.getStringList("body"))body.add(DialogBody.plainMessage(Component.text(data.resolve(p,line)),Math.max(80,Math.min(360,c.getInt("width",300)))));
        List<ActionButton> buttons=new ArrayList<>();
        for(var row:c.getMapList("buttons")){
            String id=Objects.toString(row.get("id"),"");
            String label=data.resolve(p,Objects.toString(row.get("label"),id));
            int width=Integer.parseInt(Objects.toString(row.get("width"),"140"));
            buttons.add(ActionButton.builder(Component.text(label)).width(Math.max(40,Math.min(360,width))).action(DialogAction.staticAction(ClickEvent.custom(Key.key("gamelifeui","dialog/"+token+"/"+id),BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        if(buttons.isEmpty())throw new IllegalArgumentException("Dynamic menu requires a button");
        int cols=Math.max(1,Math.min(5,c.getInt("columns",1)));
        p.showDialog(Dialog.create(d->d.empty().base(DialogBase.builder(Component.text(data.resolve(p,c.getString("title","")))).body(body).canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build()).type(DialogType.multiAction(buttons,null,cols))));
    }
}
