package vn.gamelife.ui.engine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
/** Encodes a small signed pixel offset in a reserved RGB range. */
public final class ShaderMarkers {
    private ShaderMarkers(){}
    public static int encode(int x,int y){
        if(x<-128||x>127||y<-128||y>127)throw new IllegalArgumentException("Offset must be -128..127");
        return 0xFD0000|((x+128)<<8)|(y+128);
    }
    public static Component move(Component component,int x,int y){return component.color(TextColor.color(encode(x,y)));}
}
