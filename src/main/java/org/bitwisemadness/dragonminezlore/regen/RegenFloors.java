package org.bitwisemadness.dragonminezlore.regen;

//? if forge {
import com.dragonminez.common.events.DMZEvent.EnergyRegenEvent;
import com.dragonminez.common.events.DMZEvent.HealthRegenEvent;
import com.dragonminez.common.events.DMZEvent.ResourceRegenEvent;
import com.dragonminez.common.events.DMZEvent.StaminaRegenEvent;
import com.dragonminez.common.stats.StatsData;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bitwisemadness.dragonminezlore.DragonMineZLore;
import org.bitwisemadness.dragonminezlore.config.ServerConfig;
//?}

/**
 * The passive-regen floors (issue #28, mechanism ruling: event listeners
 * preferred): health, ki and stamina regeneration is capped at
 * {@code pool / regenFillSeconds} per second - a stated fraction of the
 * pool, so passive throughput is a trickle players supplement with skills
 * and items instead of a pool refill. {@code 0} disables each floor
 * (stock behaviour).
 *
 * <p>Guarded by DMZ's own event bus contract: the events are
 * {@code @Cancelable} with a mutable amount, posted once per 20 ticks from
 * {@code TickHandler.regenerateHealth / regenerateEnergy /
 * regenerateStamina}. The ki floor explicitly exempts the <em>active</em>
 * charge path (charging ki is an action, not passive regeneration);
 * poise - which has no event - is capped in {@code PoiseRegenMixin}.</p>
 */
//? if forge {
@Mod.EventBusSubscriber(modid = DragonMineZLore.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RegenFloors {

    private RegenFloors() {
    }

    /**
     * The health floor.
     *
     * @param event the posted health-regen event
     */
    @SubscribeEvent
    public static void onHealthRegen(HealthRegenEvent event) {
        StatsData stats = event.getStatsData();
        if (stats != null) {
            applyFloor(event, ServerConfig.regenFillSeconds(),
                    stats.getMaxHealth());
        }
    }

    /**
     * The stamina floor.
     *
     * @param event the posted stamina-regen event
     */
    @SubscribeEvent
    public static void onStaminaRegen(StaminaRegenEvent event) {
        StatsData stats = event.getStatsData();
        if (stats != null) {
            applyFloor(event, ServerConfig.regenFillSeconds(),
                    stats.getMaxStamina());
        }
    }

    /**
     * The ki floor - skipped while charging ki, which is active spend
     * recovery rather than the passive trickle this knob floors.
     *
     * @param event the posted energy-regen event
     */
    @SubscribeEvent
    public static void onEnergyRegen(EnergyRegenEvent event) {
        StatsData stats = event.getStatsData();
        if (stats == null || stats.getStatus().isChargingKi()) {
            return;
        }
        applyFloor(event, ServerConfig.regenFillSeconds(),
                stats.getMaxEnergy());
    }

    /**
     * The shared cap: never more than {@code pool / fillSeconds} in one
     * regen step; non-positive fill disables (stock).
     *
     * @param event       the regen event to clamp in place
     * @param fillSeconds the knob: seconds to fill the pool passively
     * @param pool        the resource pool the step belongs to
     */
    static void applyFloor(ResourceRegenEvent event, double fillSeconds,
            double pool) {
        if (fillSeconds <= 0.0D || pool <= 0.0D) {
            return;
        }
        double cap = pool / fillSeconds;
        if (event.getAmount() > cap) {
            event.setAmount(cap);
        }
    }
}
//?}
