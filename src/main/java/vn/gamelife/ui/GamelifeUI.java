package vn.gamelife.ui;

import vn.gamelife.ui.engine.*;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import io.papermc.paper.connection.PlayerGameConnection;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;

/** Public entry point for independently owned dialog sessions. Main server thread only. */
public final class GamelifeUI extends JavaPlugin implements Listener {
    public record Choice(String label,String id) {
        public Choice {
            Objects.requireNonNull(label);
            if(id==null||!id.matches("[a-z0-9_/-]{1,64}")||id.equals("close"))throw new IllegalArgumentException("Invalid choice id");
        }
    }
    private record Session(Plugin owner,String token,Set<String> actions,Consumer<String> callback,long expires,boolean compiled){}
    private final Map<UUID,Session> sessions=new HashMap<>();
    private YamlConfiguration layout;
    private vn.gamelife.ui.menu.MenuManager menus;
    private boolean packReady;
    private final vn.gamelife.ui.api.PlayerData playerData=new vn.gamelife.ui.api.PlayerData();
    public vn.gamelife.ui.api.PlayerData playerData(){return playerData;}
    public void openDynamic(Player p,YamlConfiguration config,Consumer<String> callback){
        if(!Bukkit.isPrimaryThread())throw new IllegalStateException("Use main server thread");
        var ids=DynamicMenuRenderer.actions(config);String token=UUID.randomUUID().toString();
        sessions.put(p.getUniqueId(),new Session(this,token,ids,callback,System.currentTimeMillis()+120000,true));
        try{DynamicMenuRenderer.show(p,config,playerData,token);}catch(RuntimeException|LinkageError ex){sessions.remove(p.getUniqueId());throw ex;}
    }
    private Map<String,CompiledScreenPack.Compiled> compiledScreens=Map.of();
    @Override public void onEnable(){
        if(!new java.io.File(getDataFolder(),"screens/demo.yml").exists())saveResource("screens/demo.yml",false);
        for(String resource:List.of("screens/flow-demo.yml","screens/live-profile.yml"))if(!new java.io.File(getDataFolder(),resource).exists())saveResource(resource,false);
        // Studio is an application asset, not user data: update it on plugin upgrade.
        saveResource("studio/index.html",true);
        menus=new vn.gamelife.ui.menu.MenuManager(this);
        getConfig().addDefault("allow-console-actions",false);getConfig().addDefault("debug-click-timing",false);getConfig().options().copyDefaults(true);saveConfig();
        reloadEngine();
        Bukkit.getPluginManager().registerEvents(this,this);
        Bukkit.getScheduler().runTaskTimer(this,()->sessions.entrySet().removeIf(e->e.getValue().expires()<System.currentTimeMillis()),200L,200L);
    }
    private void reloadEngine(){
        layout=DialogConfig.load(this);
        packReady=false;
        compiledScreens=Map.of();
        try{
            compiledScreens=CompiledScreenPack.build(getDataFolder().toPath());
            menus.refreshPublished(compiledScreens);
            packReady=true;
            getLogger().info("Resource pack updated: dialog-engine/GamelifeUI.zip");
            getLogger().info("Compiled UI screens: "+compiledScreens.keySet());
        }catch(Exception ex){getLogger().log(Level.WARNING,"Resource pack compilation failed; previous ZIP retained",ex);}
    }
    public boolean publishMenus(){reloadEngine();return packReady;}
    public void open(Plugin owner,Player p,String name,String heading,String message,List<Choice> choices,Consumer<String> callback){
        if(!Bukkit.isPrimaryThread())throw new IllegalStateException("Use the main server thread");
        Objects.requireNonNull(owner);Objects.requireNonNull(callback);
        if(!owner.isEnabled()||!p.isOnline())return;
        if(choices.size()>12)throw new IllegalArgumentException("Maximum 12 choices");
        Set<String> ids=new HashSet<>();
        List<QuestLayout.Choice> rows=new ArrayList<>();
        for(Choice c:choices){if(!ids.add(c.id()))throw new IllegalArgumentException("Duplicate choice: "+c.id());rows.add(new QuestLayout.Choice(c.label(),c.id()));}
        rows.add(new QuestLayout.Choice("Rời đi","close"));ids.add("close");
        String token=UUID.randomUUID().toString();
        DialogLayout model=QuestLayout.create(name,heading,message,rows,layout.getInt("canvas.width",360),layout.getInt("canvas.top",12));
        sessions.put(p.getUniqueId(),new Session(owner,token,Set.copyOf(ids),callback,System.currentTimeMillis()+120000,false));
        int width=Math.max(160,Math.min(360,layout.getInt("text.width",300)));
        int top=Math.max(0,Math.min(4,layout.getInt("text.top-padding",0)));
        try{
            if(packReady&&layout.getBoolean("canvas.experimental-panel"))CanvasDialogRenderer.show(p,model,token,width,top);
            else if(packReady&&layout.getBoolean("canvas.experimental-bitmap"))BitmapDialogRenderer.show(p,model,token,width,top);
            else NativeDialogRenderer.show(p,model,token,width,top);
        }catch(RuntimeException|LinkageError ex){sessions.remove(p.getUniqueId());throw ex;}
    }
    public void close(Plugin owner,Player p){
        if(!Bukkit.isPrimaryThread())throw new IllegalStateException("Use the main server thread");
        Session s=sessions.get(p.getUniqueId());
        if(s!=null&&s.owner()==owner){sessions.remove(p.getUniqueId());p.closeDialog();}
    }
    @EventHandler public void click(PlayerCustomClickEvent event){
        var key=event.getIdentifier();
        if(!key.namespace().equals("gamelifeui")||!key.value().startsWith("dialog/"))return;
        if(!(event.getCommonConnection() instanceof PlayerGameConnection c))return;
        String[] parts=key.value().split("/",3);if(parts.length!=3)return;
        Player p=c.getPlayer();
        final long received=System.nanoTime();
        Runnable dispatch=()->{
            Session s=sessions.get(p.getUniqueId());
            if(!p.isOnline()||s==null||!s.owner().isEnabled()||s.expires()<System.currentTimeMillis()||!s.token().equals(parts[1])||!s.actions().contains(parts[2]))return;
            if(parts[2].equals("close")){sessions.remove(p.getUniqueId());p.closeDialog();return;}
            // Compiled layouts keep their session alive for repeated interaction.
            // Native callbacks retain one-shot semantics.
            if(!s.compiled())sessions.remove(p.getUniqueId());
            // A click that finishes the screen should close it rather than leave a
            // focused vanilla text widget visible. Callbacks may open the next screen.
            long started=System.nanoTime();
            try{s.callback().accept(parts[2]);}catch(RuntimeException ex){sessions.remove(p.getUniqueId());getLogger().log(Level.WARNING,"Dialog callback failed",ex);p.closeDialog();}
            finally{if(getConfig().getBoolean("debug-click-timing",false))getLogger().info("GLUI click "+parts[2]+" queue="+((started-received)/1_000_000.0)+"ms handler="+((System.nanoTime()-started)/1_000_000.0)+"ms");}
        };
        if(Bukkit.isPrimaryThread())dispatch.run();else Bukkit.getScheduler().runTask(this,dispatch);
    }
    @EventHandler public void quit(PlayerQuitEvent event){sessions.remove(event.getPlayer().getUniqueId());menus.forget(event.getPlayer());}
    @EventHandler public void disableOwner(PluginDisableEvent event){
        for(var entry:List.copyOf(sessions.entrySet()))if(entry.getValue().owner()==event.getPlugin()){
            sessions.remove(entry.getKey());Player p=Bukkit.getPlayer(entry.getKey());if(p!=null)p.closeDialog();
        }
    }
    @Override public void onDisable(){
        for(UUID id:List.copyOf(sessions.keySet())){Player p=Bukkit.getPlayer(id);if(p!=null)p.closeDialog();}
        sessions.clear();
    }
    /** Static declarative screen backend. Pack must match the compiled screen revision. */
    public void openScreen(Plugin owner,Player p,vn.gamelife.ui.api.Screen screen,Consumer<String> callback){
        if(!Bukkit.isPrimaryThread())throw new IllegalStateException("Use main server thread");
        Objects.requireNonNull(owner);Objects.requireNonNull(callback);
        if(!owner.isEnabled()||!p.isOnline())return;
        var compiled=compiledScreens.get(screen.id());
        if(compiled==null||!compiled.screen().equals(screen))
            throw new IllegalStateException("Screen chưa được compile hoặc đã thay đổi. Chạy /glui reload và nạp GamelifeUI.zip mới.");
        Set<String> ids=new HashSet<>();
        for(var el:screen.elements())if(el.action()!=null){
            if(el.action().equals("close")||!ids.add(el.action()))throw new IllegalArgumentException("Invalid or duplicate action: "+el.action());
        }
        String token=UUID.randomUUID().toString();
        sessions.put(p.getUniqueId(),new Session(owner,token,Set.copyOf(ids),callback,System.currentTimeMillis()+120000,true));
        try{CompiledScreenRenderer.show(p,compiled,token,value->playerData.resolve(p,value));}
        catch(RuntimeException|LinkageError ex){sessions.remove(p.getUniqueId());throw ex;}
    }
    private vn.gamelife.ui.api.Screen loadScreen(String id)throws Exception{
        if(!id.matches("[a-z0-9_-]{1,64}"))throw new IllegalArgumentException("Invalid screen id");
        return vn.gamelife.ui.api.ScreenLoader.load(new java.io.File(getDataFolder(),"screens/"+id+".yml"));
    }
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){
        try{if(menus.handle(sender,args))return true;}catch(Exception ex){sender.sendMessage("§c"+ex.getMessage());return true;}
        if(args.length==1&&args[0].equalsIgnoreCase("reload")){reloadConfig();sender.sendMessage(publishMenus()?"§aĐã tạo pack.":"§cBiên dịch thất bại; xem console.");return true;}
        if(args.length==2&&args[0].equalsIgnoreCase("preview")){
            try{
                var screen=loadScreen(args[1]);var root=getDataFolder().toPath();
                ScreenPreview.render(screen,root.resolve("dialog-engine"),root.resolve("previews/"+args[1]+".png"),"");
                sender.sendMessage("§aPreview: previews/"+args[1]+".png");
            }catch(Exception ex){sender.sendMessage("§c"+ex.getMessage());}return true;
        }
        if(!(sender instanceof Player p))return false;

        if(args.length==1&&args[0].equalsIgnoreCase("studio")){p.sendMessage("§aMở file plugins/GamelifeUI/studio/index.html trên máy quản trị.");return true;}
        if(args.length==2&&args[0].equalsIgnoreCase("open")){
            try{menus.open(p,args[1]);}
            catch(Exception ex){p.sendMessage("§c"+ex.getMessage());}return true;
        }
        if(args.length==1&&args[0].equalsIgnoreCase("close")){close(this,p);return true;}
        if(args.length==0||args[0].equalsIgnoreCase("test")){demo(p,false);return true;}
        return false;
    }
    private void demo(Player p,boolean next){
        open(this,p,"Thợ rèn",next?"Nhiệm vụ":"GamelifeUI",next?"Hãy mang về 10 quặng sắt.":"Chào "+p.getName()+"! Ta có thể giúp gì cho con?",
            List.of(new Choice(next?"Quay lại":"Nhận nhiệm vụ","next"),new Choice("Nói chuyện","talk")),id->{
                if(id.equals("next"))demo(p,!next);else{p.sendMessage("§aĐã chọn Nói chuyện");demo(p,next);}
            });
    }
}
