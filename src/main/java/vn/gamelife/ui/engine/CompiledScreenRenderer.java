package vn.gamelife.ui.engine;

import vn.gamelife.ui.api.Screen;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.data.dialog.DialogBase;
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
        show(p,compiled,token,java.util.function.UnaryOperator.identity());
    }
    public static void show(Player p,CompiledScreenPack.Compiled compiled,String token,java.util.function.UnaryOperator<String> resolve){
        Screen screen=compiled.screen();
        Map<Integer,Component> overlays=new HashMap<>();
        for(Screen.Element el:screen.elements()){
            if(el.kind()!=Screen.Kind.TEXT||!el.text().contains("{"))continue;
            int left=(el.x()+8)/9,top=(el.y()+8)/9,right=(el.x()+el.width())/9,bottom=(el.y()+el.height())/9;
            int capacity=right-left;if(capacity<1)continue;
            String value=java.text.Normalizer.normalize(resolve.apply(el.text()),java.text.Normalizer.Form.NFC);
            int row=top;
            for(String line:value.split("\\R",-1)){
                int[] points=line.codePoints().toArray();
                for(int start=0;start<Math.max(1,points.length)&&row<bottom;start+=capacity,row++){
                    int len=Math.min(capacity,points.length-start);int shift=switch(el.align()){case LEFT->0;case CENTER->(capacity-len)/2;case RIGHT->capacity-len;};
                    for(int i=0;i<len;i++)overlays.put(row*compiled.columns()+left+shift+i,RuntimeGlyphs.overlay(points[start+i],el.color()));
                }
            }
        }
        Key font=Key.key("gamelifeui",compiled.font());
        Component body=Component.empty();
        for(int y=0;y<compiled.rows();y++){
            if(y>0)body=body.append(Component.newline());
            for(int x=0;x<compiled.columns();x++){
                int cp=CompiledScreenPack.FIRST+y*compiled.columns()+x;
                Component tile=Component.text(String.valueOf((char)cp),NamedTextColor.WHITE).font(font).decoration(TextDecoration.BOLD,false);
                var hit=screen.hit(x*CompiledScreenPack.CELL+4,y*CompiledScreenPack.CELL+4);
                if(hit.isPresent()){
                    Screen.Element el=hit.get();
                    tile=tile.clickEvent(ClickEvent.custom(Key.key("gamelifeui","dialog/"+token+"/"+el.action()),BinaryTagHolder.binaryTagHolder("{}")));
                }
                body=body.append(tile).append(Component.text(String.valueOf((char)CompiledScreenPack.BACK)).font(font));
                Component overlay=overlays.get(y*compiled.columns()+x);if(overlay!=null)body=body.append(overlay);
            }
        }
        int width=compiled.columns()*CompiledScreenPack.CELL+8;
        final Component renderedBody=body;
        p.showDialog(Dialog.create(d->d.empty()
            .base(DialogBase.builder(Component.empty()).body(List.of(DialogBody.plainMessage(renderedBody,width)))
                .canCloseWithEscape(true).pause(false).afterAction(DialogBase.DialogAfterAction.NONE).build())
            .type(DialogType.dialogList(RegistrySet.valueSet(RegistryKey.DIALOG,List.<Dialog>of()),null,1,100))));
    }
}
