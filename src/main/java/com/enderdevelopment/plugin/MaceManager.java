package com.enderdevelopment.plugin;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Tracks and manages mace items on the server: counting, unbreakability
 * and the persistent marker that identifies counted maces.
 */
public final class MaceManager {

    /** Maximum number of maces allowed per server. */
    public static final int MACE_LIMIT = 3;

    private final Plugin plugin;
    private final NamespacedKey markerKey;

    public MaceManager(Plugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "limited_mace");
    }

    /** True when the item stack is a mace. */
    public boolean isMace(ItemStack item) {
        return item != null && item.getType() == Material.MACE;
    }

    /** True when the mace has been counted by this plugin already. */
    public boolean isCountedMace(ItemStack item) {
        if (!isMace(item)) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        return meta.getPersistentDataContainer().has(markerKey, PersistentDataType.BYTE);
    }

    /**
     * Counts maces in all online players' inventories and ender chests.
     */
    public int countMaces() {
        int count = 0;
        for (var player : plugin.getServer().getOnlinePlayers()) {
            count += countInInventory(player.getInventory().getContents());
            count += countInInventory(player.getEnderChest().getContents());
        }
        return count;
    }

    private int countInInventory(ItemStack[] contents) {
        int count = 0;
        for (ItemStack item : contents) {
            if (isCountedMace(item)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Marks the mace as counted and makes it unbreakable.
     * Returns true on success, false if the item has no meta.
     */
    public boolean applyUnbreakable(ItemStack mace) {
        ItemMeta meta = mace.getItemMeta();
        if (meta == null) {
            return false;
        }
        meta.getPersistentDataContainer().set(markerKey, PersistentDataType.BYTE, (byte) 1);
        meta.setUnbreakable(true);
        mace.setItemMeta(meta);
        return true;
    }

    /** Enchantment lookup helper by vanilla key. */
    @SuppressWarnings("unused")
    private Enchantment enchantment(String key) {
        return org.bukkit.Registry.ENCHANTMENT.get(NamespacedKey.minecraft(key));
    }
}
