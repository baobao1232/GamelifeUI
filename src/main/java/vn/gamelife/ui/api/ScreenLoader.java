package vn.gamelife.ui.api;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.util.*;
public final class ScreenLoader {
    private ScreenLoader(){}
    public static Screen load(File file)throws Exception{
        YamlConfiguration c=new YamlConfiguration();c.load(file);
        ConfigurationSection list=c.getConfigurationSection("elements");if(list==null)throw new IllegalArgumentException("Missing elements");
        List<Screen.Element> elements=new ArrayList<>();
        for(String id:list.getKeys(false)){
            ConfigurationSection v=list.getConfigurationSection(id);if(v==null)throw new IllegalArgumentException("Invalid "+id);
            elements.add(new Screen.Element(id,Screen.Kind.valueOf(v.getString("type","TEXT").toUpperCase(Locale.ROOT)),
                v.getInt("x"),v.getInt("y"),v.getInt("width",100),v.getInt("height",16),v.getInt("layer"),
                v.getString("text",""),v.getString("image",""),color(v.getString("color","#ffffff")),color(v.getString("hover-color","#e8c66a")),
                Screen.Align.valueOf(v.getString("align","LEFT").toUpperCase(Locale.ROOT)),v.getString("action"),v.getDouble("progress")));
        }
        return new Screen(c.getString("id",file.getName().replace(".yml","")),c.getInt("width",360),c.getInt("height",200),elements);
    }
    private static int color(String v){return Integer.parseInt(v.replace("#",""),16)&0xffffff;}
}
