package net.shune.hh.maozinha;

import net.shune.hh.Constants;
import net.shune.hh.maozinha.config.Descricao;
import net.shune.hh.maozinha.config.TomlSimples;
import net.shune.hh.platform.Services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

public final class ConfigMaozinha {

    public static final class Servidor {
        @Descricao("Offers, reach and feedback of holding hands")
        public Maozinha handHolding = new Maozinha();
        @Descricao("What the player being carried is allowed to do")
        public Seguidor follower = new Seguidor();
        @Descricao("Teleporting while holding hands")
        public Teleporte teleport = new Teleporte();
        @Descricao("Flying with an elytra while carrying someone")
        public Elytra elytra = new Elytra();
        @Descricao("Swimming while carrying someone")
        public Natacao swimming = new Natacao();
        @Descricao("Fine tuning of where the follower stands")
        public Formacao formation = new Formacao();
    }

    public static final class Maozinha {
        @Descricao("Turns the whole hand holding system on or off")
        public boolean enabled = true;
        @Descricao("How close (in blocks) you must be to reach out your hand to someone")
        public double offerRange = 3.5;
        @Descricao("Maximum distance (in blocks) at which an offer can still be accepted")
        public double acceptRange = 6.0;
        @Descricao("Hands are released when the two players get farther apart than this")
        public double maxDistance = 9.0;
        @Descricao("How long an offer stays open")
        public double offerDurationSeconds = 10.0;
        @Descricao("Seconds between reminders about a pending offer (0 disables them)")
        public double offerReminderIntervalSeconds = 1.0;
        @Descricao("Turning away from the other player beyond this angle cancels the offer (180 disables it)")
        public float turnAwayAngleDegrees = 100.0F;
    }

    public static final class Seguidor {
        @Descricao("Follower can interact with, place and break blocks (including waystone blocks)")
        public boolean canUseBlocks = false;
        @Descricao("Follower can use items from the inventory (food, warp stone, ender pearl...)")
        public boolean canUseItems = true;
        @Descricao("Follower swims and flies in the same pose as the leader")
        public boolean mimicLeaderPose = true;
        @Descricao("Follower takes no fall damage while holding hands")
        public boolean noFallDamage = true;
        @Descricao("Gently pulls the follower's camera back when looking too far behind")
        public boolean limitView = true;
        @Descricao("How far the follower can look away from the leader's direction")
        public float viewLimitDegrees = 90.0F;
    }

    public static final class Teleporte {
        @Descricao("If false, waystones, ender pearls, chorus fruit and commands do not work while holding hands")
        public boolean allowWhileHoldingHands = true;
        @Descricao("When allowWhileHoldingHands is false, also block the /tp command")
        public boolean blockCommandsToo = true;
        @Descricao("/tp takes the partner along")
        public boolean bringPartnerOnCommand = true;
        @Descricao("Waystones take the partner along (requires the Waystones mod)")
        public boolean bringPartnerOnWaystone = true;
        @Descricao("XP cost multiplier for whoever teleports with a partner, who pays nothing (1.0 disables it)")
        public double waystoneXpMultiplier = 2.0;
    }

    public static final class Elytra {
        @Descricao("If false, taking off releases the hands")
        public boolean allowFlight = true;
        @Descricao("Flight speed multiplier (0.6 = 40% slower, 1.0 disables it)")
        public double speedMultiplier = 0.6;
        @Descricao("Descent speed multiplier (1.3 = 30% faster, 1.0 disables it)")
        public double descentMultiplier = 1.3;
    }

    public static final class Natacao {
        @Descricao("Swimming speed multiplier (0.7 = 30% slower, 1.0 disables it)")
        public double speedMultiplier = 0.7;
    }

    public static final class Formacao {
        @Descricao("Distance to the side of the leader")
        public double sideOffset = 0.95;
        @Descricao("Distance behind the leader")
        public double backOffset = 0.6;
        @Descricao("Follower goes behind the leader when there is no room at the side")
        public boolean moveBehindWhenBlocked = true;
    }

    public static final class Cliente {
        @Descricao("Animates the arms reaching out and holding hands")
        public boolean armAnimation = true;
        @Descricao("Plays sounds on offer, accept and release")
        public boolean sounds = true;
        @Descricao("Shows hand holding messages above the hotbar")
        public boolean messages = true;
        @Descricao("Hides the \"press shift to dismount\" message while being led")
        public boolean hideMountMessage = true;
    }

    public static final String ARQUIVO_SERVIDOR = "server.toml";
    public static final String ARQUIVO_CLIENTE = "client.toml";

    private static volatile Servidor servidor = new Servidor();
    private static volatile Cliente cliente = new Cliente();

    private ConfigMaozinha() {
    }

    public static Servidor servidor() {
        return servidor;
    }

    public static Cliente cliente() {
        return cliente;
    }

    public static Path pasta() {
        return Services.PLATFORM.getConfigDir().resolve(Constants.MOD_ID);
    }

    public static boolean carregarServidor() {
        return carregarServidor(true);
    }

    public static boolean recarregarServidor() {
        return carregarServidor(false);
    }

    private static boolean carregarServidor(boolean completar) {
        Servidor lida = carregar(ARQUIVO_SERVIDOR, Servidor::new, completar);
        if (lida == null) return false;
        servidor = normalizar(lida);
        return true;
    }

    public static void carregarCliente() {
        carregarCliente(true);
    }

    public static void recarregarCliente() {
        carregarCliente(false);
    }

    private static void carregarCliente(boolean completar) {
        Cliente lida = carregar(ARQUIVO_CLIENTE, Cliente::new, completar);
        if (lida != null) cliente = lida;
    }

    public static String servidorComoTexto() {
        return TomlSimples.escrever(servidor);
    }

    public static void receberServidor(String texto) {
        servidor = normalizar(TomlSimples.ler(texto, Servidor::new));
    }

    private static <T> T carregar(String nome, Supplier<T> padrao, boolean completar) {
        Path arquivo = pasta().resolve(nome);
        try {
            if (!Files.exists(arquivo)) {
                T nova = padrao.get();
                gravar(arquivo, TomlSimples.escrever(nova));
                return nova;
            }
            String texto = Files.readString(arquivo, StandardCharsets.UTF_8);
            if (texto.isBlank()) return null;
            T lida = TomlSimples.ler(texto, padrao);
            if (completar) {
                String completo = TomlSimples.escrever(lida);
                if (!completo.equals(texto.replace("\r\n", "\n"))) gravar(arquivo, completo);
            }
            return lida;
        } catch (IOException | IllegalArgumentException e) {
            Constants.LOG.warn("Config {} invalida, mantendo os valores atuais: {}", arquivo, e.getMessage());
            return null;
        }
    }

    private static void gravar(Path arquivo, String texto) throws IOException {
        Files.createDirectories(arquivo.getParent());
        Files.writeString(arquivo, texto, StandardCharsets.UTF_8);
    }
    private static Servidor normalizar(Servidor config) {
        if (config.handHolding == null) config.handHolding = new Maozinha();
        if (config.follower == null) config.follower = new Seguidor();
        if (config.teleport == null) config.teleport = new Teleporte();
        if (config.elytra == null) config.elytra = new Elytra();
        if (config.swimming == null) config.swimming = new Natacao();
        if (config.formation == null) config.formation = new Formacao();
        config.teleport.waystoneXpMultiplier = Math.max(0.0, config.teleport.waystoneXpMultiplier);
        config.elytra.speedMultiplier = Math.max(0.0, config.elytra.speedMultiplier);
        config.elytra.descentMultiplier = Math.max(0.0, config.elytra.descentMultiplier);
        config.swimming.speedMultiplier = Math.max(0.0, config.swimming.speedMultiplier);
        return config;
    }
}
