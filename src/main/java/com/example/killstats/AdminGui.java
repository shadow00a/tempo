package com.example.killstats;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.example.killstats.Main;
import net.kyori.adventure.text.format.NamedTextColor;

public class AdminGui implements Listener {

    private final Main plugin;

    private final Set<UUID> authenticatedAdmins = new HashSet<>();

    private final Map<UUID, Integer> pageMap = new HashMap<>();
    private final Map<UUID, String> pendingAction = new HashMap<>();

    private final Map<UUID, String> giveTarget = new HashMap<>();
    private final Map<UUID, Integer> givePage = new HashMap<>();
    private final Map<UUID, Integer> giveCategory = new HashMap<>();
    private final Map<UUID, String[]> awaitingQuantity = new HashMap<>();

    private final Map<UUID, String> duplicateTarget = new HashMap<>();

    private static final int PAGE_SIZE = 21;
    private static final int GIVE_PAGE_SIZE = 45;

    private enum Category {
        COMBAT("⚔ Combat", NamedTextColor.RED),
        BLOCKS("🧱 Blocs", NamedTextColor.GREEN),
        TOOLS("⛏ Outils", NamedTextColor.YELLOW),
        ARMOR("🛡 Armures", NamedTextColor.AQUA),
        FOOD("🍖 Nourriture", NamedTextColor.GOLD),
        MISC("✦ Divers", NamedTextColor.GRAY);

        final String label;
        final NamedTextColor color;

        Category(String label, NamedTextColor color) {
        }
    }

    private static final Map<Category, List<Material>> CATEGORY_ITEMS = new EnumMap<>(Category.class);

    static {
        List<Material> combat = new ArrayList<>();
        combat.add(Material.DIAMOND_SWORD);
        combat.add(Material.IRON_SWORD);
        combat.add(Material.WOODEN_SWORD);
        CATEGORY_ITEMS.put(Category.COMBAT, combat);

        List<Material> blocks = new ArrayList<>();
        blocks.add(Material.DIAMOND_BLOCK);
        blocks.add(Material.STONE);
        blocks.add(Material.DIRT);
        CATEGORY_ITEMS.put(Category.BLOCKS, blocks);

        List<Material> tools = new ArrayList<>();
        tools.add(Material.DIAMOND_PICKAXE);
        tools.add(Material.IRON_PICKAXE);
        tools.add(Material.WOODEN_PICKAXE);
        CATEGORY_ITEMS.put(Category.TOOLS, tools);

        List<Material> armor = new ArrayList<>();
        armor.add(Material.DIAMOND_CHESTPLATE);
        armor.add(Material.IRON_CHESTPLATE);
        armor.add(Material.LEATHER_CHESTPLATE);
        CATEGORY_ITEMS.put(Category.ARMOR, armor);

        List<Material> food = new ArrayList<>();
        food.add(Material.COOKED_BEEF);
        food.add(Material.COOKED_CHICKEN);
        food.add(Material.BREAD);
        CATEGORY_ITEMS.put(Category.FOOD, food);

        List<Material> misc = new ArrayList<>();
        misc.add(Material.DIAMOND);
        misc.add(Material.GOLD_INGOT);
        misc.add(Material.IRON_INGOT);
        CATEGORY_ITEMS.put(Category.MISC, misc);
    }

    public AdminGui(Main plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        // Placeholder implementation
    }

    public void authenticate(UUID uuid) {
        authenticatedAdmins.add(uuid);
    }

    public boolean isAuthenticated(UUID uuid) {
        return authenticatedAdmins.contains(uuid);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        // Placeholder implementation
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        authenticatedAdmins.remove(uuid);
        pageMap.remove(uuid);
        pendingAction.remove(uuid);
        giveTarget.remove(uuid);
        givePage.remove(uuid);
        giveCategory.remove(uuid);
        awaitingQuantity.remove(uuid);
        duplicateTarget.remove(uuid);
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public boolean isAuthenticated() {
        return false;
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void open() {
    }

    /**
     * Auto-generated stub — implement this method.
     */
    public void authenticate() {
    }
}
