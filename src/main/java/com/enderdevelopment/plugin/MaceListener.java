package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

/**
 * Listens for mace crafting. When a mace is crafted, the plugin checks the
 * server-wide count: up to the limit of 3 the crafted mace is marked as
 * counted and made unbreakable; beyond the limit the result slot is cleared
 * and everyone is notified that no more maces can be crafted.
 */
public final class MaceListener implements Listener {

    private final Main plugin;
    private final MaceManager manager;

    public MaceListener(Main plugin, MaceManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack result = inventory.getResult();
        if (!manager.isMace(result)) {
            return;
        }
        int current = manager.countMaces();
        if (current >= MaceManager.MACE_LIMIT) {
            inventory.setResult(null);
            if (event.getView().getPlayer() instanceof Player player) {
                player.sendMessage(Component.text(
                        "The server mace limit (" + MaceManager.MACE_LIMIT + ") has been reached; you cannot craft another mace.")
                        .color(NamedTextColor.RED));
            }
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        CraftingInventory inventory = event.getInventory();
        ItemStack result = inventory.getResult();
        if (!manager.isMace(result)) {
            return;
        }
        int current = manager.countMaces();
        if (current >= MaceManager.MACE_LIMIT) {
            event.setCancelled(true);
            inventory.setResult(null);
            notifyLimitReached();
            if (event.getWhoClicked() instanceof Player player) {
                player.sendMessage(Component.text(
                        "Crafting cancelled: the server mace limit (" + MaceManager.MACE_LIMIT + ") has been reached.")
                        .color(NamedTextColor.RED));
            }
            return;
        }

        // One of the allowed maces is being taken: mark and protect it.
        ItemStack mace = result.clone();
        manager.applyUnbreakable(mace);
        inventory.setResult(mace);
        notifyCrafted(current + 1, event.getWhoClicked() instanceof Player p ? p : null);
    }

    /**
     * Safety net for maces that bypass the crafting handler (for example
     * shift-click crafting that produced several at once): any uncounted
     * mace picked up is marked and made unbreakable while the limit allows
     * it, otherwise the pickup is cancelled.
     */
    @EventHandler
    public void onPickup(EntityPickupItemEvent event) {
        Item itemEntity = event.getItem();
        ItemStack item = itemEntity.getItemStack();
        if (!manager.isMace(item) || manager.isCountedMace(item)) {
            return;
        }
        int current = manager.countMaces();
        int amount = item.getAmount();
        if (current >= MaceManager.MACE_LIMIT) {
            event.setCancelled(true);
            return;
        }
        manager.applyUnbreakable(item);
        itemEntity.setItemStack(item);
        if (current + amount > MaceManager.MACE_LIMIT) {
            // Keep only the maces still allowed by the limit.
            item.setAmount(MaceManager.MACE_LIMIT - current);
            itemEntity.setItemStack(item);
        }
        notifyCrafted(Math.min(current + amount, MaceManager.MACE_LIMIT),
                event.getEntity() instanceof Player p ? p : null);
    }

    private void notifyCrafted(int count, Player crafter) {
        Component message = Component.text(
                crafter != null ? crafter.getName() + " has crafted a mace! Server mace count: " + count + "/" + MaceManager.MACE_LIMIT
                        : "A mace has been crafted! Server mace count: " + count + "/" + MaceManager.MACE_LIMIT)
                .color(NamedTextColor.GOLD);
        Bukkit.getServer().sendMessage(message);
    }

    private void notifyLimitReached() {
        Component message = Component.text(
                "The server mace limit of " + MaceManager.MACE_LIMIT + " has been reached; no more maces can be crafted.")
                .color(NamedTextColor.RED);
        Bukkit.getServer().sendMessage(message);
    }
}
