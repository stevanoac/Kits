package dev.stevanoac.kits.command;

import dev.stevanoac.kits.Kits;
import dev.stevanoac.kits.kit.Kit;
import dev.stevanoac.kits.kit.KitManager;
import dev.stevanoac.kits.menu.KitSelectorMenu;
import dev.stevanoac.kits.menu.editor.KitEditorMenu;
import dev.stevanoac.kits.menu.editor.KitListEditorMenu;
import dev.stevanoac.kits.util.CC;
import dev.stevanoac.kits.util.Messages;
import dev.stevanoac.commando.annotation.Command;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public class KitCommand {

    private final Kits plugin;

    public KitCommand(Kits plugin) {
        this.plugin = plugin;
    }

    private KitManager getKitManager() {
        return this.plugin.getKitManager();
    }

    @Command(name = "kit", description = "Select or view kits", permission = "kit.command")
    public void kit(Player player, String[] args) {
        KitManager manager = getKitManager();
        Messages messages = this.plugin.getMessages();

        if (args.length == 0) {
            new KitSelectorMenu(player, this.plugin).updateMenu();
            return;
        }

        String kitName = args[0];
        Kit kit = manager.getKit(kitName);

        if (kit == null) {
            messages.send(player,
                    "messages.kit.not-found",
                    "&cKit '&f{kit}&c' does not exist! Use &e/kit &cto open the kit menu.",
                    "{kit}", kitName,
                    "{player}", player.getName());
            return;
        }

        String permission = kit.getPermission();
        if (permission != null && !permission.trim().isEmpty() && !player.hasPermission(permission)) {
            messages.send(player,
                    "messages.kit.no-permission",
                    "&cYou do not have permission to equip the &f{displayName} &ckit!",
                    "{kit}", kit.getName(),
                    "{displayName}", kit.getDisplayName(),
                    "{player}", player.getName());
            return;
        }

        kit.apply(player);
        messages.send(player,
                "messages.kit.equipped",
                "&aYou have successfully equipped the &f{displayName} &akit!",
                "{kit}", kit.getName(),
                "{displayName}", kit.getDisplayName(),
                "{player}", player.getName());
    }

    @Command(name = "kit list", description = "List all available kits", permission = "kit.command", console = true)
    public void list(CommandSender sender) {
        KitManager manager = getKitManager();
        Messages messages = this.plugin.getMessages();
        Collection<Kit> kits = manager.getKits();

        CC.sender(sender, CC.CHAT_BAR);
        messages.sendRaw(sender,
                "messages.list.header",
                "&b&lAvailable Kits &7({count}):",
                "{count}", String.valueOf(kits.size()),
                "{player}", sender.getName());

        if (kits.isEmpty()) {
            messages.sendRaw(sender,
                    "messages.list.empty",
                    " &cNo kits are currently loaded.",
                    "{player}", sender.getName());
        } else {
            String availableStatus = messages.getRaw("messages.list.status-available", "&a[Available]");
            String lockedStatus = messages.getRaw("messages.list.status-locked", "&c[Locked]");

            for (Kit kit : kits) {
                boolean hasPerm = kit.getPermission() == null || kit.getPermission().trim().isEmpty() || sender.hasPermission(kit.getPermission());
                String status = hasPerm ? availableStatus : lockedStatus;
                messages.sendRaw(sender,
                        "messages.list.entry",
                        " &7* {color}{kit} &7- &f{displayName} {status}",
                        "{color}", hasPerm ? "&a" : "&c",
                        "{kit}", kit.getName(),
                        "{displayName}", kit.getDisplayName(),
                        "{status}", status,
                        "{player}", sender.getName());
            }
        }

        messages.sendRaw(sender,
                "messages.list.footer",
                "&7Use &b/kit &7to open the GUI, or &b/kit <name> &7to equip.",
                "{count}", String.valueOf(kits.size()),
                "{player}", sender.getName());
        CC.sender(sender, CC.CHAT_BAR);
    }

    @Command(name = "kit create", description = "Create a new kit from your inventory", permission = "kit.admin")
    public void create(Player player, String kitName) {
        KitManager manager = getKitManager();

        Kit kit = new Kit(kitName);
        kit.setDisplayName("&a" + kitName.replace("_", " "));
        kit.setPermission("kit." + kitName.toLowerCase());
        kit.setDescription("Custom created kit");

        kit.setContents(player.getInventory().getContents().clone());
        kit.setArmor(player.getInventory().getArmorContents().clone());

        ItemStack inHand = player.getItemInHand();
        if (inHand != null && inHand.getType() != Material.AIR) {
            kit.setIcon(inHand.clone());
        } else {
            kit.setIcon(new ItemStack(Material.DIAMOND_SWORD, 1));
        }

        kit.setPotionEffects(new HashSet<>(player.getActivePotionEffects()));

        manager.registerKit(kit);
        manager.save(kit);

        this.plugin.getMessages().send(player,
                "messages.kit.created",
                "&aSuccessfully created and saved kit &f{kit} &a(&f{displayName}&a)!",
                "{kit}", kit.getName(),
                "{displayName}", kit.getDisplayName(),
                "{player}", player.getName());
    }

    @Command(name = "kit edit", description = "Edit an existing kit", permission = "kit.admin")
    public void edit(Player player, String[] args) {
        KitManager manager = getKitManager();

        if (args == null || args.length == 0) {
            KitListEditorMenu.open(player, this.plugin);
            return;
        }

        String kitName = args[0];
        Kit kit = manager.getKit(kitName);

        if (kit == null) {
            this.plugin.getMessages().send(player,
                    "messages.kit.not-found-edit",
                    "&cKit '&f{kit}&c' does not exist! Use &e/kit edit &cto select from existing kits.",
                    "{kit}", kitName,
                    "{player}", player.getName());
            return;
        }

        KitEditorMenu.open(player, kit, this.plugin);
    }

    @Command(name = "kit delete", description = "Delete an existing kit", permission = "kit.admin", console = true)
    public void delete(CommandSender sender, Kit kit) {
        KitManager manager = getKitManager();
        String kitName = kit.getName();
        boolean deleted = manager.deleteKit(kitName);

        if (deleted) {
            this.plugin.getMessages().send(sender,
                    "messages.kit.deleted",
                    "&aSuccessfully deleted kit &f{kit}&a.",
                    "{kit}", kitName,
                    "{player}", sender.getName());
        } else {
            this.plugin.getMessages().send(sender,
                    "messages.kit.not-found-delete",
                    "&cKit '&f{kit}&c' not found.",
                    "{kit}", kitName,
                    "{player}", sender.getName());
        }
    }

    @Command(name = "kit give", description = "Give a kit to a player", permission = "kit.admin", console = true)
    public void give(CommandSender sender, Player target, Kit kit) {
        Messages messages = this.plugin.getMessages();

        if (target == null || !target.isOnline()) {
            messages.send(sender,
                    "messages.kit.player-offline",
                    "&cTarget player is not online.",
                    "{kit}", kit.getName(),
                    "{sender}", sender.getName());
            return;
        }

        kit.apply(target);

        messages.send(target,
                "messages.kit.given-target",
                "&aYou were given the &f{displayName} &akit by &f{sender}&a!",
                "{kit}", kit.getName(),
                "{displayName}", kit.getDisplayName(),
                "{player}", target.getName(),
                "{sender}", sender.getName());
        messages.send(sender,
                "messages.kit.given-sender",
                "&aSuccessfully gave &f{displayName} &akit to &f{player}&a.",
                "{kit}", kit.getName(),
                "{displayName}", kit.getDisplayName(),
                "{player}", target.getName(),
                "{sender}", sender.getName());
    }

    @Command(name = "kit reload", description = "Reload config.yml, kits, and menus.yml", permission = "kit.admin", console = true)
    public void reload(CommandSender sender) {
        this.plugin.saveDefaultConfig();
        this.plugin.reloadConfig();

        KitManager manager = getKitManager();
        manager.load();

        if (this.plugin.getMenuManager() != null) {
            this.plugin.getMenuManager().reload();
        }

        this.plugin.getMessages().send(sender,
                "messages.kit.reloaded",
                "&aSuccessfully reloaded all kits, config.yml, and menus.yml configurations!",
                "{player}", sender.getName());
    }

    @Command(name = "kit help", description = "View kits command help", permission = "kit.command", console = true)
    public void help(CommandSender sender) {
        Messages messages = this.plugin.getMessages();

        CC.sender(sender, CC.CHAT_BAR);
        messages.sendRaw(sender, "messages.help.header", "&b&lKits Help & Commands:");

        List<String> playerLines = messages.getList("messages.help.player-lines", Arrays.asList(
                " &b/kit &7- Open kit selector GUI",
                " &b/kit <name> &7- Equip a kit directly",
                " &b/kit list &7- List all available kits"
        ));
        for (String line : playerLines) {
            CC.sender(sender, line);
        }

        if (sender.hasPermission("kit.admin")) {
            List<String> adminLines = messages.getList("messages.help.admin-lines", Arrays.asList(
                    " &e/kit edit [kit] &7- Open the interactive kit editor GUI",
                    " &e/kit create <name> &7- Create a kit from current inventory",
                    " &e/kit delete <name> &7- Delete an existing kit",
                    " &e/kit give <player> <kit> &7- Give a kit to a player",
                    " &e/kit reload &7- Reload all kits, config.yml, and menus.yml"
            ));
            for (String line : adminLines) {
                CC.sender(sender, line);
            }
        }

        CC.sender(sender, CC.CHAT_BAR);
    }
}
