package dev.stevanoac.kits;

import dev.stevanoac.kits.command.KitArgumentAdapter;
import dev.stevanoac.kits.command.KitCommand;
import dev.stevanoac.kits.kit.Kit;
import dev.stevanoac.kits.kit.KitManager;
import dev.stevanoac.kits.menu.MenuManager;
import dev.stevanoac.kits.menu.editor.KitEditorListener;
import dev.stevanoac.kits.util.Messages;
import dev.stevanoac.commando.Commando;
import dev.stevanoac.commando.adapter.ArgumentAdapter;
import io.github.nosequel.menu.MenuHandler;
import lombok.Getter;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

@Getter
public final class Kits extends JavaPlugin {
    private Commando commando;
    private Messages messages;
    private KitManager kitManager;
    private MenuManager menuManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        new MenuHandler(this);
        this.commando = new Commando(this);
        load();
    }

    @Override
    public void onDisable() {
        if (this.kitManager != null) {
            this.kitManager.save();
        }
    }

    private void load() {
        registerManagers();
        registerListeners();
        registerCommands();
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new KitEditorListener(this), this);
    }

    private void registerManagers() {
        this.messages = new Messages(this);
        this.kitManager = new KitManager(this);
        this.kitManager.load();
        this.menuManager = new MenuManager(this);
    }

    private void registerCommands() {
        KitArgumentAdapter kitAdapter = new KitArgumentAdapter(this);
        this.commando.registerAdapter(Kit.class, kitAdapter);
        this.commando.registerAdapter(String[].class, new ArgumentAdapter<String[]>() {
            @Override
            public String[] parse(CommandSender sender, String arg) {
                return new String[]{arg};
            }

            @Override
            public List<String> suggest(CommandSender sender, String current) {
                return kitAdapter.suggest(sender, current);
            }
        });
        this.commando.register(new KitCommand(this));
    }

    public Commando getCommando() {
        return this.commando;
    }

    public Messages getMessages() {
        return this.messages;
    }

    public KitManager getKitManager() {
        return this.kitManager;
    }

    public MenuManager getMenuManager() {
        return this.menuManager;
    }
}
