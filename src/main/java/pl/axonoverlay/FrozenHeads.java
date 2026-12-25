package pl.axonoverlay;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityHeadLook;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMoveAndRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Inni gracze nie widzą, jak gracz w oknie rusza głową. Głowa steruje kursorem okna, więc bez tego
 * gracz w menu kręcił głową na wszystkie strony.
 *
 * <p>Gracz jest „w oknie”, gdy siedzi na fotelu ze znacznikiem {@link #SEAT_TAG} (fotele AxonOverlay
 * i AxonMap). Pakiety obrotu jego encji do innych graczy są wtedy odrzucane; sam gracz takich pakietów
 * o sobie nie dostaje, więc jego kursor działa jak wcześniej.</p>
 */
final class FrozenHeads extends PacketListenerAbstract {

    static final String SEAT_TAG = "axon_gui_seat";

    private final Plugin plugin;
    /** Identyfikatory encji graczy w oknie (zapis z głównego wątku, odczyt z wątków sieci). */
    private final Set<Integer> frozen = ConcurrentHashMap.newKeySet();
    private BukkitTask task;

    FrozenHeads(Plugin plugin) {
        super(PacketListenerPriority.NORMAL);
        this.plugin = plugin;
    }

    void start() {
        if (task == null) task = Bukkit.getScheduler().runTaskTimer(plugin, this::refresh, 1L, 1L);
    }

    void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        frozen.clear();
    }

    private void refresh() {
        Set<Integer> now = new java.util.HashSet<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            Entity vehicle = player.getVehicle();
            if (vehicle != null && vehicle.getScoreboardTags().contains(SEAT_TAG)) now.add(player.getEntityId());
        }
        frozen.retainAll(now);
        frozen.addAll(now);
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (frozen.isEmpty()) return;
        int id;
        if (event.getPacketType() == PacketType.Play.Server.ENTITY_HEAD_LOOK) {
            id = new WrapperPlayServerEntityHeadLook(event).getEntityId();
        } else if (event.getPacketType() == PacketType.Play.Server.ENTITY_ROTATION) {
            id = new WrapperPlayServerEntityRotation(event).getEntityId();
        } else if (event.getPacketType() == PacketType.Play.Server.ENTITY_RELATIVE_MOVE_AND_ROTATION) {
            id = new WrapperPlayServerEntityRelativeMoveAndRotation(event).getEntityId();
        } else {
            return;
        }
        if (frozen.contains(id)) event.setCancelled(true);
    }
}
