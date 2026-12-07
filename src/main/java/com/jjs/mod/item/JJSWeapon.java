package com.jjs.mod.item;

import com.jjs.mod.PlayerData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The three special-grade weapons. */
public class JJSWeapon extends SwordItem {
    public enum Kind { SPEAR, KATANA, CLOUD }

    private final Kind kind;

    public JJSWeapon(Kind kind, Tier tier, int dmg, float speed, Properties props) {
        super(tier, dmg, speed, props);
        this.kind = kind;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        switch (kind) {
            case SPEAR -> {
                // Inverted Spear of Heaven: cancels active techniques and effects
                target.removeAllEffects();
                if (target instanceof ServerPlayer sp) {
                    PlayerData d = PlayerData.get(sp);
                    long now = sp.serverLevel().getGameTime();
                    d.infinityUntil = 0;
                    d.sealedUntil = now + 100;
                }
            }
            case KATANA -> {
                // Split Soul Katana: cuts the soul, extra damage that ignores armor
                target.invulnerableTime = 0;
                target.hurt(attacker.damageSources().magic(), 4.0f);
            }
            case CLOUD -> {
                // Playful Cloud: heavy knockback
                target.knockback(1.6, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        switch (kind) {
            case SPEAR -> tooltip.add(Component.literal("Cancels the target's effects and seals their technique for 5s"));
            case KATANA -> tooltip.add(Component.literal("Cuts the soul: +4 armor-piercing damage"));
            case CLOUD -> tooltip.add(Component.literal("Heavy knockback and slowness"));
        }
    }
}
