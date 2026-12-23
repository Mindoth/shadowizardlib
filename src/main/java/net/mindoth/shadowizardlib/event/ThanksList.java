package net.mindoth.shadowizardlib.event;

import net.mindoth.shadowizardlib.network.ShadowNetwork;
import net.mindoth.shadowizardlib.network.SyncEnabledListPacket;
import net.mindoth.shadowizardlib.network.ToggleClientEffectsPacket;
import net.mindoth.shadowizardlib.registries.KeyBinds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.*;
import java.util.function.Supplier;

public class ThanksList {

    static Map<UUID, SupporterParticleType> PARTICLES = new HashMap<>();
    public static final Set<UUID> SERVER_ENABLED = new HashSet<>();
    public static Set<UUID> ENABLED = new HashSet<>();

    //public static final Set<UUID> DISABLED = new HashSet<>();

    public enum SupporterParticleType {
        ASH(() -> ParticleTypes.ASH),
        CAMPFIRE_SMOKE(() -> ParticleTypes.CAMPFIRE_COSY_SMOKE),
        CLOUD(() -> ParticleTypes.CLOUD),
        DMG_HEART(() -> ParticleTypes.DAMAGE_INDICATOR),
        DRAGON_BREATH(() -> ParticleTypes.DRAGON_BREATH),
        ENCHANT(() -> ParticleTypes.ENCHANT),
        END_ROD(() -> ParticleTypes.END_ROD),
        FIRE(() -> ParticleTypes.FLAME),
        FIREWORK(() -> ParticleTypes.FIREWORK),
        GROWTH(() -> ParticleTypes.HAPPY_VILLAGER),
        HEART(() -> ParticleTypes.HEART),
        LAVA(() -> ParticleTypes.LAVA),
        POOF(() -> ParticleTypes.POOF),
        RAIN(() -> ParticleTypes.RAIN),
        SLIME(() -> ParticleTypes.ITEM_SLIME),
        SNEEZE(() -> ParticleTypes.SNEEZE),
        SNOW(() -> ParticleTypes.ITEM_SNOWBALL),
        SOUL(() -> ParticleTypes.SOUL),
        SOUL_FIRE(() -> ParticleTypes.SOUL_FIRE_FLAME),
        WITCH(() -> ParticleTypes.WITCH);

        public final Supplier<IParticleData> type;

        SupporterParticleType(Supplier<IParticleData> type) {
            this.type = type;
        }
    }

    public static void init() {
        new Thread(() -> {
            try {
                URL url = new URL("https://raw.githubusercontent.com/Mindoth/shadowizardlib/main/thanks.txt");
                try ( BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream())) ) {
                    String s;
                    while ( (s = reader.readLine()) != null ) {
                        String[] split = s.split(" ", 2);
                        if ( split.length != 2 ) {
                            continue;
                        }
                        PARTICLES.put(UUID.fromString(split[0]), SupporterParticleType.valueOf(split[1]));
                    }
                }
                catch ( IOException exception ) {
                    exception.printStackTrace();
                }
            }
            catch ( Exception k ) {
                //not possible
            }
            if ( !PARTICLES.isEmpty() ) {
                MinecraftForge.EVENT_BUS.addListener(ThanksList::clientTick);
                MinecraftForge.EVENT_BUS.addListener(ThanksList::onClientJoin);
            }
        }, "ShadowizardLib Supporter Effect Loader").start();
    }

    public static void onClientJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if ( event.getPlayer() instanceof ServerPlayerEntity ) {
            ServerPlayerEntity player = (ServerPlayerEntity)event.getPlayer();
            SERVER_ENABLED.remove(player.getUUID());
            SyncEnabledListPacket message = new SyncEnabledListPacket(SERVER_ENABLED);
            ShadowNetwork.sendToAll(message);
            ShadowNetwork.sendToPlayer(message, player);
        }
    }

    public static void clientTick(TickEvent.ClientTickEvent event) {
        if ( KeyBinds.TOGGLE.consumeClick() ) ShadowNetwork.sendToServer(new ToggleClientEffectsPacket());
        SupporterParticleType t = null;
        if ( Minecraft.getInstance().level != null ) {
            for ( PlayerEntity player : Minecraft.getInstance().level.players() ) {
                if ( !player.isInvisible() && player.tickCount * 3 % 2 == 0 && ENABLED.contains(player.getUUID()) ) {
                    if ( (t = PARTICLES.get(player.getUUID())) != null ) {
                        ClientWorld world = (ClientWorld)player.level;
                        Random rand = world.getRandom();
                        IParticleData type = t.type.get();
                        world.addParticle(type, player.getX() + rand.nextDouble() * 0.4 - 0.2, player.getY() + 0.1, player.getZ() + rand.nextDouble() * 0.4 - 0.2, 0, 0, 0);
                    }
                    else {
                        t = SupporterParticleType.FIRE;
                        ClientWorld world = (ClientWorld)player.level;
                        Random rand = world.getRandom();
                        IParticleData type = t.type.get();
                        world.addParticle(type, player.getX() + rand.nextDouble() * 0.4 - 0.2, player.getY() + 0.1, player.getZ() + rand.nextDouble() * 0.4 - 0.2, 0, 0, 0);
                    }
                }
            }
        }
    }
}
