package com.github.thesilentpro.headdb.core.menu.gui;

import com.github.thesilentpro.grim.button.SimpleButton;
import com.github.thesilentpro.grim.gui.PaginatedGUI;
import com.github.thesilentpro.grim.util.ItemUtils;
import com.github.thesilentpro.headdb.api.model.Head;
import com.github.thesilentpro.headdb.core.HeadDB;
import com.github.thesilentpro.headdb.core.menu.HeadsMenu;
import com.github.thesilentpro.headdb.core.util.Compatibility;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.stream.IntStream;

public class HeadsGUI extends PaginatedGUI {

    private final HeadDB plugin;
    private final Component title;
    private final HeadPages catalog;
    private final List<Integer> slots;
    private final int back, info, next, dividerStart;
    private final ItemStack backItem, pageInfoItem, nextItem, helpItem;

    public HeadsGUI(HeadDB plugin, String key, Component title, List<Head> heads) {
        super(new NamespacedKey(plugin, "gui_" + key));
        this.plugin = plugin;
        this.title = title;
        var menu = plugin.getMenuConfig();
        int size = menu.getSize("category", 6) * 9;
        back = menu.getButtonSlot("category", "controls.back", size - 6);
        info = menu.getButtonSlot("category", "controls.info", size - 5);
        next = menu.getButtonSlot("category", "controls.next", size - 4);
        dividerStart = (plugin.getCfg().getDividerRow() - 1) * 9;
        slots = IntStream.range(0, size)
                .filter(i -> i != back && i != info && i != next)
                .filter(i -> !plugin.getCfg().isHeadsMenuDividerEnabled() || i < dividerStart || i >= dividerStart + 9)
                .filter(i -> !plugin.getCfg().isShowInfoItem() || i != 53)
                .limit(Math.clamp(plugin.getCfg().getHeadsMenuRows(), 1, 6) * 9L)
                .boxed().toList();
        catalog = new HeadPages(heads, slots.size());

        // Back button
        this.backItem = plugin.getHeadApi()
                .findByTexture(plugin.getCfg().getBackTexture())
                .join()
                .map(head -> Compatibility.setItemDetails(
                        head.getItem(),
                        plugin.getLocalization().getConsoleMessage("menu.controls.back.name").orElseGet(() -> Component.text("◀ Back")),
                        plugin.getLocalization().getConsoleMessage("menu.controls.back.lore").orElseGet(() -> Component.text("Takes you to the previous page: ${{BACK}}"))
                ))
                .orElseGet(() -> Compatibility.newItem(
                        plugin.getCfg().getBackItem(),
                        plugin.getLocalization().getConsoleMessage("menu.controls.back.name").orElseGet(() -> Component.text("◀ Back")),
                        plugin.getLocalization().getConsoleMessage("menu.controls.back.lore").orElseGet(() -> Component.text("Takes you to the previous page: ${{BACK}}"))
                ));

        // Page‐info button
        this.pageInfoItem = plugin.getHeadApi()
                .findByTexture(plugin.getCfg().getInfoTexture())
                .join()
                .map(head -> Compatibility.setItemDetails(
                        head.getItem(),
                        plugin.getLocalization().getConsoleMessage("menu.controls.info.name").orElseGet(() ->
                                Component.text("ℹ Page ")
                                        .append(Component.text("${{CURRENT}}").color(NamedTextColor.GREEN))
                                        .append(Component.text("/").color(NamedTextColor.GRAY))
                                        .append(Component.text("${{MAX}}").color(NamedTextColor.RED))
                        ),
                        plugin.getLocalization().getConsoleMessage("menu.controls.info.lore").orElseGet(() ->
                                Component.text("Click here to go to the main menu.")
                        )
                ))
                .orElseGet(() -> Compatibility.newItem(
                        plugin.getCfg().getInfoItem(),
                        plugin.getLocalization().getConsoleMessage("menu.controls.info.name").orElseGet(() ->
                                Component.text("ℹ Page ")
                                        .append(Component.text("${{CURRENT}}").color(NamedTextColor.GREEN))
                                        .append(Component.text("/").color(NamedTextColor.GRAY))
                                        .append(Component.text("${{MAX}}").color(NamedTextColor.RED))
                        ),
                        plugin.getLocalization().getConsoleMessage("menu.controls.info.lore").orElseGet(() ->
                                Component.text("Click here to go to the main menu.")
                        )
                ));

        // Next button
        this.nextItem = plugin.getHeadApi()
                .findByTexture(plugin.getCfg().getNextTexture())
                .join()
                .map(head -> Compatibility.setItemDetails(
                        head.getItem(),
                        plugin.getLocalization().getConsoleMessage("menu.controls.next.name").orElseGet(() -> Component.text("Next ▶")),
                        plugin.getLocalization().getConsoleMessage("menu.controls.next.lore").orElseGet(() -> Component.text("Takes you to the next page: ${{NEXT}}"))
                ))
                .orElseGet(() -> Compatibility.newItem(
                        plugin.getCfg().getNextItem(),
                        plugin.getLocalization().getConsoleMessage("menu.controls.next.name").orElseGet(() -> Component.text("Next ▶")),
                        plugin.getLocalization().getConsoleMessage("menu.controls.next.lore").orElseGet(() -> Component.text("Takes you to the next page: ${{NEXT}}"))
                ));

        // Info item
        if (plugin.getCfg().isShowInfoItem() && size > 53 && next != 53 && back != 53 && info != 53) {
            Component[] infoLore = new Component[]{
                    Component.text("❓ Didn't spot the perfect head in our collection?")
                            .decoration(TextDecoration.ITALIC, false)
                            .color(NamedTextColor.YELLOW),
                    Component.text("🎯 We're always adding more — and you can help!")
                            .decoration(TextDecoration.ITALIC, false)
                            .color(NamedTextColor.YELLOW),
                    Component.text(""),
                    Component.text("📥 Submit your favorite or original heads")
                            .decoration(TextDecoration.ITALIC, false)
                            .color(NamedTextColor.YELLOW),
                    Component.text("✨ Directly through our community Discord!")
                            .decoration(TextDecoration.ITALIC, false)
                            .color(NamedTextColor.YELLOW),
                    Component.text(""),
                    Component.text("🔗 Discord > https://discord.gg/RJsVvVd")
                            .decoration(TextDecoration.ITALIC, false)
                            .color(NamedTextColor.YELLOW)
            };

            helpItem = plugin.getHeadApi()
                    .findByTexture("16439d2e306b225516aa9a6d007a7e75edd2d5015d113b42f44be62a517e574f")
                    .join()
                    .map(head -> Compatibility.setItemDetails(
                            head.getItem(),
                            Component.text("Can't find the head you're looking for?").color(NamedTextColor.RED),
                            infoLore
                    ))
                    .orElseGet(() -> Compatibility.newItem(
                            Material.WRITABLE_BOOK,
                            Component.text("Can't find the head you're looking for?").color(NamedTextColor.RED),
                            infoLore
                    ));
        } else {
            helpItem = null;
        }
    }

    @Override
    public void open(Player player) {
        open(player, 0);
    }

    // Grim normally owns all pages. Keep only the catalog and let the view own its page.
    @Override
    public void open(Player player, Integer requested) {
        int index = catalog.clamp(requested);
        HeadsMenu headsMenu = new HeadsMenu(plugin, title, catalog.at(index), slots);

        if (plugin.getCfg().isHeadsMenuDividerEnabled()) {
            ItemStack dividerItem = Compatibility.newItem(
                    plugin.getCfg().getHeadsMenuDividerMaterial(),
                    MiniMessage.miniMessage().deserialize(plugin.getCfg().getHeadsMenuDividerName())
            );
            for (int i = Math.max(0, dividerStart); i < Math.min(dividerStart + 9, headsMenu.getSize()); i++) {
                headsMenu.setButton(i, new SimpleButton(dividerItem));
            }
        }

        if (helpItem != null) {
            headsMenu.setButton(53, new SimpleButton(helpItem.clone(), ctx -> {
                Compatibility.sendMessage(
                        ctx.event().getWhoClicked(),
                        Component.text("Click to join: https://discord.gg/RJsVvVd").color(NamedTextColor.AQUA)
                );
            }));
        }

        if (index > 0) {
            headsMenu.setButton(back, new SimpleButton(control(backItem, index), ctx ->
                    navigate((Player) ctx.event().getWhoClicked(), index - 1, "control.back")));
        }
        headsMenu.setButton(info, new SimpleButton(control(pageInfoItem, index), ctx -> {
            Player viewer = (Player) ctx.event().getWhoClicked();
            plugin.getMenuManager().getMainMenu().open(viewer);
            Compatibility.playSound(viewer, plugin.getSoundConfig().get("control.info"));
        }));
        if (index + 1 < catalog.count()) {
            headsMenu.setButton(next, new SimpleButton(control(nextItem, index), ctx ->
                    navigate((Player) ctx.event().getWhoClicked(), index + 1, "control.next")));
        }
        headsMenu.open(player);
        if (plugin.getCfg().isTrackPage() && !getKey().getKey().startsWith("gui_search_")) {
            getGuiRegistry().setCurrentPage(player.getUniqueId(), getKey(), index);
        }
    }

    private ItemStack control(ItemStack prototype, int index) {
        return ItemUtils.translateItem(prototype.clone(), index, catalog.count());
    }

    private void navigate(Player player, int index, String sound) {
        Compatibility.playSound(player, plugin.getSoundConfig().get(sound));
        var source = player.getOpenInventory().getTopInventory();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && player.getOpenInventory().getTopInventory().equals(source)) {
                open(player, index);
            }
        });
    }
}
