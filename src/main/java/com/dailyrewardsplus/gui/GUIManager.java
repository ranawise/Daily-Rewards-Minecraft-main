package com.dailyrewardsplus.gui;

import com.dailyrewardsplus.DailyRewardsPlus;
import com.dailyrewardsplus.data.PlayerData;
import com.dailyrewardsplus.manager.MessageManager;
import com.dailyrewardsplus.reward.Reward;
import com.dailyrewardsplus.reward.RewardManager;
import com.dailyrewardsplus.util.TimeUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class GUIManager {

    public static final String TITLE = ChatColor.DARK_GRAY + "Daily Rewards " + ChatColor.DARK_AQUA + "Dashboard";

    public static final int CLAIM_SLOT = 22;
    public static final int INFO_SLOT = 4;

    private final DailyRewardsPlus plugin;
    private final RewardManager rewardManager;
    private final MessageManager messages;

    public GUIManager(DailyRewardsPlus plugin, RewardManager rewardManager, MessageManager messages) {
        this.plugin = plugin;
        this.rewardManager = rewardManager;
        this.messages = messages;
    }

    public void open(Player player) {
        Inventory inv = Bukkit.createInventory(new RewardsHolder(), 54, TITLE);
        render(player, inv);
        player.openInventory(inv);
    }

    public void render(Player player, Inventory inv) {
        inv.clear();
        PlayerData data = rewardManager.getData(player);
        boolean canClaim = rewardManager.canClaim(player, data);
        int currentStreak = data.getStreak();
        int nextStreak = rewardManager.computeNextStreak(data);

        ItemStack info = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName(ChatColor.AQUA + "" + ChatColor.BOLD + "Your Progress");
        List<String> infoLore = new ArrayList<>();
        infoLore.add(ChatColor.GRAY + "Current streak: " + ChatColor.YELLOW + currentStreak + ChatColor.GRAY + " day(s)");
        infoLore.add(ChatColor.GRAY + "Next reward tier: " + ChatColor.YELLOW + "Day " + nextStreak);
        infoLore.add(ChatColor.DARK_GRAY + "------------------------");
        if (!canClaim) {
            infoLore.add(ChatColor.GRAY + "Available in: " + ChatColor.WHITE + TimeUtil.format(rewardManager.getMillisUntilClaim(data)));
        } else {
            infoLore.add(ChatColor.GREEN + "Reward is ready to claim now");
        }
        infoMeta.setLore(infoLore);
        info.setItemMeta(infoMeta);
        inv.setItem(INFO_SLOT, info);

        decorateFrame(inv, canClaim);

        ItemStack claim = new ItemStack(canClaim ? Material.EMERALD : Material.CLOCK);
        ItemMeta claimMeta = claim.getItemMeta();
        if (canClaim) {
            claimMeta.setDisplayName(ChatColor.GREEN + "" + ChatColor.BOLD + "Claim Reward");
            claimMeta.setLore(List.of(
                    ChatColor.GRAY + "Click to claim your " + ChatColor.YELLOW + "Day " + nextStreak + ChatColor.GRAY + " reward.",
                    ChatColor.DARK_GRAY + "Instantly adds items and XP."
            ));
        } else {
            claimMeta.setDisplayName(ChatColor.RED + "" + ChatColor.BOLD + "On Cooldown");
            claimMeta.setLore(List.of(
                    ChatColor.GRAY + "Come back in " + ChatColor.WHITE + TimeUtil.format(rewardManager.getMillisUntilClaim(data)),
                    ChatColor.DARK_GRAY + "Keep your streak alive."
            ));
        }
        claim.setItemMeta(claimMeta);
        inv.setItem(CLAIM_SLOT, claim);

        renderPreview(inv, currentStreak, nextStreak);
    }

    private void renderPreview(Inventory inv, int currentStreak, int nextStreak) {
        int previewDays = rewardManager.getPreviewDays();
        int[] slots = previewSlots();
        int firstDay = Math.max(1, currentStreak + 1 - 3);
        for (int i = 0; i < Math.min(previewDays, slots.length); i++) {
            int day = firstDay + i;
            Reward reward = rewardManager.getRewardForStreak(day);
            if (reward == null) continue;
            ItemStack icon;
            if (!reward.getItems().isEmpty()) {
                icon = reward.getItems().get(0).clone();
                icon.setAmount(1);
            } else if (reward.getXp() > 0) {
                icon = new ItemStack(Material.EXPERIENCE_BOTTLE);
            } else {
                icon = new ItemStack(Material.PAPER);
            }
            ItemMeta meta = icon.getItemMeta();
            String prefix;
            if (day == nextStreak) prefix = ChatColor.GREEN + "" + ChatColor.BOLD + "Next Reward - Day " + day;
            else if (rewardManager.isMilestone(day)) prefix = ChatColor.GOLD + "" + ChatColor.BOLD + "Milestone - Day " + day;
            else prefix = ChatColor.YELLOW + "Day " + day;
            meta.setDisplayName(prefix);
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.DARK_GRAY + "------------------------");
            if (!reward.getCommands().isEmpty()) lore.add(ChatColor.GRAY + "- " + reward.getCommands().size() + " command reward(s)");
            if (!reward.getItems().isEmpty()) lore.add(ChatColor.GRAY + "- " + reward.getItems().size() + " item(s)");
            if (reward.getXp() > 0) lore.add(ChatColor.GRAY + "- " + reward.getXp() + " XP");
            lore.add(ChatColor.DARK_GRAY + "------------------------");
            if (day < nextStreak) lore.add(ChatColor.DARK_GRAY + "Status: Claimed");
            else if (day == nextStreak) lore.add(ChatColor.GREEN + "Status: Up next");
            else lore.add(ChatColor.GRAY + "Status: In " + (day - nextStreak) + " day(s)");
            meta.setLore(lore);
            icon.setItemMeta(meta);
            inv.setItem(slots[i], icon);
        }
    }

    private void decorateFrame(Inventory inv, boolean canClaim) {
        Material border = canClaim ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;
        Material accent = canClaim ? Material.CYAN_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE;
        int[] borderSlots = {0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 36, 44, 45, 46, 47, 48, 50, 51, 52, 53};
        int[] accentSlots = {18, 26, 27, 35, 49};
        for (int slot : borderSlots) {
            inv.setItem(slot, pane(border));
        }
        for (int slot : accentSlots) {
            inv.setItem(slot, pane(accent));
        }
    }

    private int[] previewSlots() {
        return new int[]{
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43
        };
    }

    private ItemStack pane(Material material) {
        ItemStack pane = new ItemStack(material);
        ItemMeta meta = pane.getItemMeta();
        meta.setDisplayName(" ");
        pane.setItemMeta(meta);
        return pane;
    }

    public static class RewardsHolder implements InventoryHolder {
        @Override
        public Inventory getInventory() { return null; }
    }
}
