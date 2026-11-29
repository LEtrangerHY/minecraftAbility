package org.core.models.coresObj;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.core.models.absModelSystem.absCoreModel;
import org.joml.Quaternionf;

public class carpHookModel extends absCoreModel {

    public static final String TAG = "carpenter_hook";

    private final LivingEntity anchor;
    private final ItemDisplay hook;

    public carpHookModel(World world, Player owner, Location location) {
        this.anchor = addPart(world.spawn(location, Chicken.class, chicken -> {
            chicken.setInvisible(true);
            chicken.setAI(false);
            chicken.setGravity(false);
            chicken.setSilent(true);
            chicken.setInvulnerable(true);
            chicken.setCollidable(false);
            chicken.setAdult();
            chicken.addScoreboardTag(TAG);
        }));
        anchor.setLeashHolder(owner);

        this.hook = addPart(world.spawn(location, ItemDisplay.class, display -> {
            display.setItemStack(new ItemStack(Material.IRON_HOE));
            display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            display.setTeleportDuration(1);
            Transformation transform = display.getTransformation();
            transform.getScale().set(1.3f, 1.3f, 1.3f);
            transform.getLeftRotation().set(new Quaternionf()
                    .rotateY((float) Math.toRadians(-90))
                    .rotateZ((float) Math.toRadians(-45)));
            transform.getTranslation().set(0f, 0f, -0.6f);
            display.setTransformation(transform);
        }));
    }

    public void move(Location tip, Vector direction) {
        Location at = tip.clone();
        if (direction.lengthSquared() > 1e-6) at.setDirection(direction);
        hook.teleport(at);
        anchor.teleport(tip.clone().subtract(0, 0.35, 0));
    }
}