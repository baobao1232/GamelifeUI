package vn.gamelife.ui.engine;

import vn.gamelife.ui.api.Screen;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.format.TextColor;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.bukkit.entity.Player;
import java.util.*;

/** A single multiline body, each row having the same exact logical advance. */
public final class CompiledScreenRenderer {
    private CompiledScreenRenderer(){}
    public static void show(Player p,CompiledScreenPack.Compiled compiled,String token){
        show(p,compiled,token,false);
    }
    public static void show(Player p,CompiledScreenPack.Compiled compiled,String token,boolean nativeHover){
        Screen screen=compiled.screen();
        Key font=Key.key("gamelifeui",compiled.font());
        Component body=Component.empty();
        for(int y=0;y<compiled.rows();y++){
            if(y>0)body=body.append(Component.newline());
            for(int x=0;x<compiled.columns();x++){
                int cp=CompiledScreenPack.FIRST+y*compiled.columns()+x;
                Component tile=Component.text(String.valueOf((char)cp),NamedTextColor.WHITE).font(font).decoration(TextDecoration.BOLD,false);
                var hit=screen.hit(x*CompiledScreenPack.CELL+4,y*CompiledScreenPack.CELL+4);
                if(!nativeHover&&hit.isPresent()){
                    Screen.Element el=hit.get();
                    tile=tile.clickEvent(ClickEvent.custom(Key.key("gamelifeui","dialog/"+token+"/"+el.action()),BinaryTagHolder.binaryTagHolder("{}")));
                }
                body=body.append(tile).append(Component.text(String.valueOf((char)CompiledScreenPack.BACK)).font(font));
            }
        }
        int width=compiled.columns()*CompiledScreenPack.CELL+8;
        final Component renderedBody=body;
        List<ActionButton> actions=new ArrayList<>();
        if(nativeHover)for(Screen.Element el:screen.elements())if(el.action()!=null){
            var key=Key.key("gamelifeui","dialog/"+token+"/"+el.action());
            actions.add(ActionButton.builder(Component.text(el.text(),TextColor.color(el.color())))
                .width(Math.max(40,Math.min(300,el.width())))
                .action(DialogAction.staticAction(ClickEvent.custom(key,BinaryTagHolder.binaryTagHolder("{}")))).build());
        }
        final DialogType type=actions.isEmpty()?DialogType.dialogList(RegistrySet.valueSet(RegistryKey.DIALOG,List.<Dialog>of()),null,1,100):DialogType.multiAction(actions,null,1);
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(List.of(DialogBody.plainMessage(renderedBody,width)))
                .canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(type)));
    }
}
