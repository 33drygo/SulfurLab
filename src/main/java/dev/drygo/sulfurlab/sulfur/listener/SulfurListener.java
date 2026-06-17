package dev.drygo.sulfurlab.sulfur.listener;

import dev.drygo.sulfurlab.sulfur.manager.SulfurManager;
import org.bukkit.entity.SulfurCube;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;
import java.util.List;

public class SulfurListener implements Listener {

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof SulfurCube cube)) return;

        EntityEquipment equipment = cube.getEquipment();
        ItemStack absorbed = equipment.getItem(EquipmentSlot.BODY);

        boolean managed = SulfurManager.removeByUuid(cube.getUniqueId());

        if (managed && !absorbed.getType().isAir()) {
            List<ItemStack> drops = event.getDrops();
            for (Iterator<ItemStack> it = drops.iterator(); it.hasNext(); ) {
                if (it.next().getType() == absorbed.getType()) {
                    it.remove();
                    break;
                }
            }
        }
    }
}
