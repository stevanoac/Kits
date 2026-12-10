package dev.stevanoac.kits.menu.editor;

import dev.stevanoac.kits.Kits;
import dev.stevanoac.kits.kit.Kit;
import dev.stevanoac.kits.menu.KitSelectorMenu;
import dev.stevanoac.kits.util.Messages;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashSet;

public class KitEditorListener implements Listener {

    private final Kits plugin;

    public KitEditorListener(Kits plugin) {
        this.plugin = plugin;
    }

    private void playSound(Player player, String soundName) {
        try {
            player.playSound(player.getLocation(), Sound.valueOf(soundName), 1.0F, 1.0F);
        } catch (Throwable ignored) {}
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        Inventory topInv = event.getView().getTopInventory();
        if (topInv == null) return;

        Messages messages = this.plugin.getMessages();

        if (topInv.getHolder() instanceof KitEditorHolder) {
            KitEditorHolder holder = (KitEditorHolder) topInv.getHolder();
            Kit kit = holder.getKit();

            if (event.getRawSlot() < KitEditorMenu.SIZE) {
                event.setCancelled(true);
                int slot = event.getRawSlot();

                if (slot == KitEditorMenu.SLOT_ARMOR) {
                    playSound(player, "CLICK");
                    KitArmorMenu.open(player, kit, this.plugin);
                } else if (slot == KitEditorMenu.SLOT_INFO_ICON) {
                    ItemStack inHand = player.getItemInHand();
                    ItemStack onCursor = event.getCursor();

                    if (onCursor != null && onCursor.getType() != Material.AIR) {
                        kit.setIcon(onCursor.clone());
                        playSound(player, "ORB_PICKUP");
                        KitEditorMenu.render(topInv, kit);
                        messages.send(player,
                                "messages.editor.icon-set-cursor",
                                "&aKit icon set to cursor item: &f{item}",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName(),
                                "{item}", onCursor.getType().name());
                    } else if (inHand != null && inHand.getType() != Material.AIR) {
                        kit.setIcon(inHand.clone());
                        playSound(player, "ORB_PICKUP");
                        KitEditorMenu.render(topInv, kit);
                        messages.send(player,
                                "messages.editor.icon-set-hand",
                                "&aKit icon set to hand item: &f{item}",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName(),
                                "{item}", inHand.getType().name());
                    } else {
                        playSound(player, "VILLAGER_NO");
                        messages.send(player,
                                "messages.editor.icon-need-item",
                                "&cHold an item in hand or on cursor to set the kit icon!",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName());
                    }
                } else if (slot == KitEditorMenu.SLOT_CONTENTS) {
                    playSound(player, "CHEST_OPEN");
                    KitContentsMenu.open(player, kit, this.plugin);
                } else if (slot == KitEditorMenu.SLOT_EFFECTS) {
                    if (event.isRightClick()) {
                        kit.setPotionEffects(new HashSet<>());
                        playSound(player, "SPLASH");
                        KitEditorMenu.render(topInv, kit);
                        messages.send(player,
                                "messages.editor.effects-cleared",
                                "&cCleared all potion effects for kit &f{kit}&c.",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName());
                    } else {
                        kit.setPotionEffects(new HashSet<>(player.getActivePotionEffects()));
                        playSound(player, "DRINK");
                        KitEditorMenu.render(topInv, kit);
                        messages.send(player,
                                "messages.editor.effects-copied",
                                "&aCopied {count} active potion effect(s) to kit &f{kit}&a!",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName(),
                                "{count}", String.valueOf(kit.getPotionEffects().size()));
                    }
                } else if (slot == KitEditorMenu.SLOT_IMPORT_ALL) {
                    kit.setArmor(player.getInventory().getArmorContents().clone());
                    kit.setContents(player.getInventory().getContents().clone());
                    kit.setPotionEffects(new HashSet<>(player.getActivePotionEffects()));
                    playSound(player, "LEVEL_UP");
                    KitEditorMenu.render(topInv, kit);
                    messages.send(player,
                            "messages.editor.imported-all",
                            "&aImported entire inventory loadout into kit &f{kit}&a!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                } else if (slot == KitEditorMenu.SLOT_TEST) {
                    kit.apply(player);
                    playSound(player, "LEVEL_UP");
                    messages.send(player,
                            "messages.editor.test-equipped",
                            "&aEquipped kit &f{kit} &afor testing!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                } else if (slot == KitEditorMenu.SLOT_CLOSE) {
                    playSound(player, "CHEST_CLOSE");
                    player.closeInventory();
                } else if (slot == KitEditorMenu.SLOT_SAVE) {
                    try {
                        this.plugin.getKitManager().saveKit(kit);
                        playSound(player, "LEVEL_UP");
                        messages.send(player,
                                "messages.editor.saved",
                                "&aSuccessfully saved kit &f{kit} &ato file!",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName());
                    } catch (Exception e) {
                        playSound(player, "VILLAGER_NO");
                        messages.send(player,
                                "messages.editor.save-failed",
                                "&cFailed to save kit: &f{error}",
                                "{kit}", kit.getName(),
                                "{displayName}", kit.getDisplayName(),
                                "{player}", player.getName(),
                                "{error}", e.getMessage());
                    }
                } else if (slot == KitEditorMenu.SLOT_PREVIEW) {
                    playSound(player, "CLICK");
                    new KitSelectorMenu(player, this.plugin).updateMenu();
                }
            }
            return;
        }

        if (topInv.getHolder() instanceof KitContentsHolder) {
            KitContentsHolder holder = (KitContentsHolder) topInv.getHolder();
            Kit kit = holder.getKit();
            int rawSlot = event.getRawSlot();

            if (rawSlot >= 0 && rawSlot < 36) {
                return;
            }

            if (rawSlot >= 36 && rawSlot < KitContentsMenu.SIZE) {
                event.setCancelled(true);

                if (rawSlot == KitContentsMenu.SLOT_BACK) {
                    playSound(player, "CLICK");
                    KitContentsMenu.saveContents(topInv, kit, this.plugin);
                    KitEditorMenu.open(player, kit, this.plugin);
                } else if (rawSlot == KitContentsMenu.SLOT_IMPORT) {
                    ItemStack[] playerItems = player.getInventory().getContents();
                    for (int i = 0; i < 36; i++) {
                        topInv.setItem(i, i < playerItems.length && playerItems[i] != null ? playerItems[i].clone() : null);
                    }
                    playSound(player, "ORB_PICKUP");
                    messages.send(player,
                            "messages.editor.contents-imported",
                            "&aImported current inventory items into slots 0-35!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                } else if (rawSlot == KitContentsMenu.SLOT_CLEAR) {
                    for (int i = 0; i < 36; i++) {
                        topInv.setItem(i, null);
                    }
                    playSound(player, "ITEM_BREAK");
                    messages.send(player,
                            "messages.editor.contents-cleared",
                            "&cCleared all 36 items!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                } else if (rawSlot == KitContentsMenu.SLOT_SAVE) {
                    KitContentsMenu.saveContents(topInv, kit, this.plugin);
                    playSound(player, "LEVEL_UP");
                    messages.send(player,
                            "messages.editor.contents-saved",
                            "&aSaved kit contents!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                    KitEditorMenu.open(player, kit, this.plugin);
                }
            }
            return;
        }

        if (topInv.getHolder() instanceof KitArmorHolder) {
            KitArmorHolder holder = (KitArmorHolder) topInv.getHolder();
            Kit kit = holder.getKit();
            int rawSlot = event.getRawSlot();

            if (rawSlot < KitArmorMenu.SIZE) {
                event.setCancelled(true);

                if (KitArmorMenu.isArmorSlot(rawSlot)) {
                    ItemStack onCursor = event.getCursor();
                    ItemStack current = topInv.getItem(rawSlot);

                    if (onCursor != null && onCursor.getType() != Material.AIR) {
                        topInv.setItem(rawSlot, onCursor.clone());
                        event.getView().setCursor(null);
                        playSound(player, "ITEM_PICKUP");
                    } else if (current != null && !KitArmorMenu.isPlaceholder(current)) {
                        event.getView().setCursor(current.clone());
                        topInv.setItem(rawSlot, null);
                        playSound(player, "ITEM_PICKUP");
                    }
                } else if (rawSlot == KitArmorMenu.SLOT_BACK) {
                    playSound(player, "CLICK");
                    KitArmorMenu.saveArmor(topInv, kit, this.plugin);
                    KitEditorMenu.open(player, kit, this.plugin);
                } else if (rawSlot == KitArmorMenu.SLOT_IMPORT) {
                    ItemStack[] playerArmor = player.getInventory().getArmorContents();
                    topInv.setItem(KitArmorMenu.SLOT_BOOTS, playerArmor != null && playerArmor.length > 0 ? playerArmor[0] : null);
                    topInv.setItem(KitArmorMenu.SLOT_LEGGINGS, playerArmor != null && playerArmor.length > 1 ? playerArmor[1] : null);
                    topInv.setItem(KitArmorMenu.SLOT_CHESTPLATE, playerArmor != null && playerArmor.length > 2 ? playerArmor[2] : null);
                    topInv.setItem(KitArmorMenu.SLOT_HELMET, playerArmor != null && playerArmor.length > 3 ? playerArmor[3] : null);
                    playSound(player, "ORB_PICKUP");
                    messages.send(player,
                            "messages.editor.armor-imported",
                            "&aImported currently equipped armor into kit!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                } else if (rawSlot == KitArmorMenu.SLOT_CLEAR) {
                    topInv.setItem(KitArmorMenu.SLOT_BOOTS, null);
                    topInv.setItem(KitArmorMenu.SLOT_LEGGINGS, null);
                    topInv.setItem(KitArmorMenu.SLOT_CHESTPLATE, null);
                    topInv.setItem(KitArmorMenu.SLOT_HELMET, null);
                    playSound(player, "ITEM_BREAK");
                    messages.send(player,
                            "messages.editor.armor-cleared",
                            "&cCleared kit armor!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                } else if (rawSlot == KitArmorMenu.SLOT_SAVE) {
                    KitArmorMenu.saveArmor(topInv, kit, this.plugin);
                    playSound(player, "LEVEL_UP");
                    messages.send(player,
                            "messages.editor.armor-saved",
                            "&aSaved kit armor!",
                            "{kit}", kit.getName(),
                            "{displayName}", kit.getDisplayName(),
                            "{player}", player.getName());
                    KitEditorMenu.open(player, kit, this.plugin);
                }
            }
            return;
        }

        if (topInv.getHolder() instanceof KitListEditorHolder) {
            KitListEditorHolder holder = (KitListEditorHolder) topInv.getHolder();
            int rawSlot = event.getRawSlot();

            if (rawSlot < KitListEditorMenu.SIZE) {
                event.setCancelled(true);

                if (rawSlot == 31) {
                    playSound(player, "CLICK");
                    player.closeInventory();
                    return;
                }

                Kit kit = holder.getKitAt(rawSlot);
                if (kit != null) {
                    playSound(player, "CLICK");
                    KitEditorMenu.open(player, kit, this.plugin);
                }
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        Inventory topInv = event.getView().getTopInventory();
        if (topInv == null) return;

        if (topInv.getHolder() instanceof KitEditorHolder || topInv.getHolder() instanceof KitListEditorHolder) {
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot < topInv.getSize()) {
                    event.setCancelled(true);
                    return;
                }
            }
        } else if (topInv.getHolder() instanceof KitContentsHolder) {
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot >= 36 && rawSlot < KitContentsMenu.SIZE) {
                    event.setCancelled(true);
                    return;
                }
            }
        } else if (topInv.getHolder() instanceof KitArmorHolder) {
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot < KitArmorMenu.SIZE && !KitArmorMenu.isArmorSlot(rawSlot)) {
                    event.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        Inventory inv = event.getInventory();
        if (inv == null) return;

        if (inv.getHolder() instanceof KitContentsHolder) {
            KitContentsHolder holder = (KitContentsHolder) inv.getHolder();
            KitContentsMenu.saveContents(inv, holder.getKit(), this.plugin);
        } else if (inv.getHolder() instanceof KitArmorHolder) {
            KitArmorHolder holder = (KitArmorHolder) inv.getHolder();
            KitArmorMenu.saveArmor(inv, holder.getKit(), this.plugin);
        }
    }
}
