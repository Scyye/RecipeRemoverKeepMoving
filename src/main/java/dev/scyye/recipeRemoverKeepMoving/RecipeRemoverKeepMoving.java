package dev.scyye.recipeRemoverKeepMoving;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public final class RecipeRemoverKeepMoving extends JavaPlugin implements Listener {
	HashMap<UUID, Long> lastMove = new HashMap<>();

	@Override
	public void onEnable() {
		// Plugin startup logic
		getServer().getPluginManager().registerEvents(this, this);
		Bukkit.getScheduler().runTaskTimer(this, $ -> {
					lastMove.replaceAll((u, v) -> lastMove.get(u) + 1L);
					for (var entry : lastMove.entrySet()) {
						if (entry.getValue() > 8L) {
							UUID id = entry.getKey();
							Player player = Bukkit.getPlayer(id);
							if (player != null) {
								player.addPotionEffect(new PotionEffect(
										PotionEffectType.BLINDNESS, 20 * 5, 2, true, false
								));
								player.addPotionEffect(new PotionEffect(
										PotionEffectType.POISON, 20 * 5, 0, true, false
								));
								player.addPotionEffect(new PotionEffect(
										PotionEffectType.HUNGER, 20 * 5, 0, true, false
								));
								player.sendMessage(Component.text("You have been standing still for too long! " +
										"Move around to remove the effects.", Style.style(TextColor.color(255, 10, 10))));
							}
						}
					}
				}, 0L, 20L); // every second
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		lastMove.put(event.getPlayer().getUniqueId(), 0L);
	}

	// You can only craft recipes once
	@EventHandler
	public void onCraft(CraftItemEvent event) {
		NamespacedKey key = new NamespacedKey("minecraft",
				event.getRecipe().getResult().getType().name().toLowerCase());
		System.out.println("Removing recipe: " + key);
		Bukkit.getServer().removeRecipe(key);
		for (Player p : Bukkit.getOnlinePlayers()) {
			p.sendMessage(Component.text("You can no longer craft " +
					event.getRecipe().getResult() + "!", Style.style(TextColor.color(10, 255, 10))));
		}
	}

	@EventHandler
	public void onMove(PlayerMoveEvent event) {
		// Reset the last move time for the player, unless they moved less than 1 block, or jumped without moving
		if (event.getFrom().getX() == event.getTo().getX() &&
				event.getFrom().getZ() == event.getTo().getZ()) {
			return; // Player did not move
		}

		// Make sure the player isnt just sitting in flowing water
		if (event.getPlayer().isInsideVehicle() || event.getPlayer().isGliding()
		|| (event.getPlayer().isInWater() && event.getPlayer().getLocation().getBlock().getData() > 0)) {
			return; // Player is in a vehicle or gliding or in moving water
		}

		lastMove.put(event.getPlayer().getUniqueId(), 0L);
	}
}
